package com.nedmah.textlector.common.platform.tts

import android.media.AudioTrack
import com.k2fsa.sherpa.onnx.OfflineTts
import com.k2fsa.sherpa.onnx.OfflineTtsConfig
import com.k2fsa.sherpa.onnx.OfflineTtsModelConfig
import com.k2fsa.sherpa.onnx.OfflineTtsVitsModelConfig
import com.nedmah.textlector.common.platform.logging.CrashReporter
import com.nedmah.textlector.common.platfrom.tts.WavCodec
import com.nedmah.textlector.domain.model.Paragraph
import com.nedmah.textlector.domain.model.PiperModelPaths
import com.nedmah.textlector.domain.model.VoiceRequest
import com.nedmah.textlector.domain.repository.PiperVoiceRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File

class AndroidSherpaOnnxTtsEngine(
    private val modelRepository: PiperVoiceRepository
) : SherpaOnnxTtsEngine {

    private var tts: OfflineTts? = null
    private val ttsMutex = Mutex() // guards tts: native object must not be released while generating
    private var audioTrack: AudioTrack? = null
    private var currentVoiceId: String? = null
    private var loadedModelStamp = 0L // onnx lastModified: a re-downloaded voice must be rebuilt
    @Volatile
    private var requestedVoiceId: String? = null

    private var loadingJob: Job? = null  // we need to read model and build a session before playing
    private val engineScope = CoroutineScope(SynthesisDispatcher + SupervisorJob())

    private var paragraphs: List<Paragraph> = emptyList()

    override suspend fun loadVoice(request: VoiceRequest) {
        val model = request.piperVoice ?: return
        requestedVoiceId = model.id
        loadingJob = engineScope.launch { ttsMutex.withLock { ensureTts(model.id) } }
    }

    override fun setPlaylist(paragraphs: List<Paragraph>) {
        this.paragraphs = paragraphs
    }

    override suspend fun speak(index: Int, speed: Float) {
        loadingJob?.join()
        val id = requestedVoiceId ?: return
        val text = paragraphs.getOrNull(index)?.text ?: return

        withContext(Dispatchers.IO) {
            val audio = ttsMutex.withLock {
                ensureTts(id)?.generate(text = text, sid = 0, speed = speed)
            } ?: return@withContext
            if (coroutineContext.isActive) {
                AndroidTrackPlayer.play(audio.samples, audio.sampleRate) { track ->
                    audioTrack?.release()
                    audioTrack = track
                }
            }
        }
    }

    override suspend fun generate(text: String, speed: Float): ByteArray {
        loadingJob?.join()
        val id = requestedVoiceId ?: return ByteArray(0)
        return withContext(SynthesisDispatcher) {
            try {
                val audio = ttsMutex.withLock {
                    ensureTts(id)?.generate(text = text, sid = 0, speed = speed)
                } ?: return@withContext ByteArray(0)
                WavCodec.fromSamples(audio.samples, audio.sampleRate)
            } catch (e: Exception) {
                CrashReporter.recordException(e, "generate failed")
                ByteArray(0)
            }
        }
    }

    override suspend fun playAudio(audio: ByteArray) {
        withContext(AudioOutputDispatcher) {
            AndroidTrackPlayer.play(audio) { track ->
                audioTrack?.release()
                audioTrack = track
            }
        }
    }

    override fun stop() {
        audioTrack?.apply {
            pause()
            flush()
        }
    }

    override fun shutdown() {
        engineScope.coroutineContext[Job]?.cancel()
        audioTrack?.release()
        audioTrack = null
        tts?.release()
        tts = null
        currentVoiceId = null
    }

    // must be called under ttsMutex. Rebuilds the model when voice was changed, deleted or redownloaded.
    private fun ensureTts(id: String): OfflineTts? {
        val path = modelRepository.getModelPath(id)
        val stamp = path?.let { File(it.onnxPath).lastModified() } ?: 0L
        if (tts != null && id == currentVoiceId && stamp == loadedModelStamp) return tts

        tts?.release()
        tts = null
        currentVoiceId = null
        loadedModelStamp = 0L
        if (path == null) return null

        tts = runCatching { buildOfflineTts(path) }.getOrNull() ?: return null
        currentVoiceId = id
        loadedModelStamp = stamp
        CrashReporter.log("loadVoice: $id", tag = "SherpaEngine")
        return tts
    }

    private fun buildOfflineTts(path: PiperModelPaths): OfflineTts {
        val vitsConfig = OfflineTtsVitsModelConfig(
            model = path.onnxPath,
            lexicon = "",
            tokens = path.tokensPath,
            dataDir = path.espeakDataPath,
            noiseScale = 0.667f,
            noiseScaleW = 0.8f,
            lengthScale = 1.0f
        )
        val modelConfig = OfflineTtsModelConfig(
            vits = vitsConfig,
            numThreads = 4,
            debug = false,
            provider = "cpu"
        )
        val config = OfflineTtsConfig(
            model = modelConfig,
            maxNumSentences = 1
        )
        CrashReporter.log("buildOfflineTts: onnx=${path.onnxPath}", tag = "SherpaEngine")
        return try {
            OfflineTts(config = config)
        } catch (e: Exception) {
            CrashReporter.recordException(e, "buildOfflineTts failed")
            throw e
        }
    }

}