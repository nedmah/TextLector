package com.nedmah.textlector.common.platform.tts.speaker

import com.nedmah.textlector.common.platform.logging.CrashReporter
import com.nedmah.textlector.common.platform.logging.debugLog
import com.nedmah.textlector.common.platform.tts.engine.NeuralTtsEngine
import com.nedmah.textlector.common.platform.tts.engine.SystemTtsEngine
import com.nedmah.textlector.common.platform.tts.engine.TtsEngine
import com.nedmah.textlector.domain.model.DownloadState
import com.nedmah.textlector.domain.model.preferences.UserPreferences
import com.nedmah.textlector.domain.model.voice.PiperVoices
import com.nedmah.textlector.domain.model.voice.TtsEngineType
import com.nedmah.textlector.domain.model.voice.VoiceChoice
import com.nedmah.textlector.domain.model.voice.VoiceRequest
import com.nedmah.textlector.domain.repository.ParagraphRepository
import com.nedmah.textlector.domain.repository.PiperVoiceRepository
import com.nedmah.textlector.domain.repository.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.IO
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.concurrent.Volatile

private fun log(message: String) = debugLog("ParagraphSpeaker", message)

/**
 * Single entry point for TTS in the app.
 *
 * Switches between three engines depending on the selected voice ([UserPreferences.voice]):
 * - [TtsEngineType.SYSTEM] — Android system TTS, no buffering
 * - [TtsEngineType.PIPER] — offline VITS via sherpa-onnx, with [com.nedmah.textlector.common.platform.tts.speaker.TtsQueue]
 * - [TtsEngineType.SUPERTONIC] — offline neural TTS via sherpa-onnx (Supertonic 3), with [com.nedmah.textlector.common.platform.tts.speaker.TtsQueue]
 *
 * Both ONNX engines implement [com.nedmah.textlector.common.platform.tts.engine.NeuralTtsEngine] and work through the same
 * [com.nedmah.textlector.common.platform.tts.speaker.TtsQueue] — prefetches the next paragraph while the current one is playing.
 *
 * Switching occurs reactively by subscribing to [PreferencesRepository.getPreferences].
 * When the engine changes, [engineChanged] is emitted — [com.nedmah.textlector.ui.presentation.player.PlayerViewModel] restarts playback.
 */
class ParagraphSpeakerImpl(
    private val nativeEngine: SystemTtsEngine,
    private val sherpaEngine: NeuralTtsEngine,
    private val supertonicEngine: NeuralTtsEngine,
    private val preferencesRepository: PreferencesRepository,
    private val piperVoiceRepository: PiperVoiceRepository,
    private val paragraphRepository: ParagraphRepository,
) : ParagraphSpeaker {

    private val _engineChanged = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    override val engineChanged: Flow<Unit> = _engineChanged

    private val _isBuffering = MutableStateFlow(false)
    val isBuffering: Flow<Boolean> = _isBuffering.asStateFlow()

    @Volatile
    private var active: TtsEngine = nativeEngine
    private var ttsQueue: TtsQueue? = null
    private var documentId: String? = null

    @Volatile
    private var lastRequest: VoiceRequest? = null

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    init {

        scope.launch(Dispatchers.IO) {
            preferencesRepository.getPreferences().collect { prefs ->
                handleEngineSwitch(prefs)
            }
        }
        scope.launch(Dispatchers.IO) { loadPiperVoiceWhenDownloaded() }
    }

    /**
     * Languages of the system voice installed on the device.
     * Neural engines are not asked: their languages come from [PiperVoices] and [SupertonicModel].
     */
    override suspend fun availableLanguages(): Set<String> = nativeEngine.availableLanguages()


    override fun setDocument(documentId: String) {
        log("setDocument: $documentId")
        this.documentId = documentId
        stop()
    }

    /**
     * Plays paragraph [index] of the current document.
     *
     * Neural engines go through the [TtsQueue], the system engine speaks the text directly.
     */
    override suspend fun speak(index: Int, speed: Float) {
        val documentId = documentId ?: return
        val textAt: suspend (Int) -> String? = { index ->
            paragraphRepository.getParagraphText(documentId, index)
        }

        val text = textAt(index)
        val queue = ttsQueue
        log(
            "speak: index=$index, speed=$speed, queue=${
                when {
                    queue != null && active === supertonicEngine -> "Supertonic"
                    queue != null -> "Piper"
                    else -> "Native"
                }}")


        when {
            text == null -> log("speak: no paragraph at index=$index")
            !text.hasSpeakableText() -> {
                log("speak: nothing to speak at index=$index, skip")
                queue?.prefetchAhead(index, speed, textAt)
            }

            queue != null -> {
                val audio = audioFromQueue(queue, index, text, speed)
                log("speak: audio ready, size=${audio.size}b, starting prefetch and playback")
                queue.prefetchAhead(index, speed, textAt)
                (active as NeuralTtsEngine).playAudio(audio)
            }
            else -> nativeEngine.speak(text, speed)
        }
        log("speak: finished for index=$index")
    }

    override fun stop() {
        log(
            "stop() called, active=${
                when (active) {
                    sherpaEngine -> "Piper"
                    supertonicEngine -> "Supertonic"
                    else -> "Native"
                }
            }"
        )
        ttsQueue?.clear()
        active.stop()
        // don't emit buffering false here because it interrupts, pause() in playerVM already cancels loading
    }

    override fun stopPlayback() {
        log("stopPlayback() called")
        active.stop()
    }

    override fun shutdown() {
        log("shutdown()")
        active.stop()
        scope.coroutineContext[Job]?.cancel()
        nativeEngine.shutdown()
        sherpaEngine.shutdown()
        supertonicEngine.shutdown()
    }

    private suspend fun audioFromQueue(queue: TtsQueue, index: Int, text: String, speed: Float): ByteArray {
        val cached = queue.getCachedAudio(index)
        log("speak: cache ${if (cached != null) "HIT" else "MISS"} for index=$index")
        if (cached == null) _isBuffering.emit(true)
        return try {
            queue.getAudio(index, text, speed)
        } catch (e: Exception) {
            log("speak: getAudio failed — ${e.message}")
            throw e
        } finally {
            withContext(NonCancellable) { _isBuffering.emit(false) }
        }
    }

    private suspend fun handleEngineSwitch(prefs: UserPreferences) {
        val engine = prefs.voice.engine
        val targetEngine = when (engine) {
            TtsEngineType.SYSTEM -> nativeEngine
            TtsEngineType.PIPER -> sherpaEngine
            TtsEngineType.SUPERTONIC -> supertonicEngine
        }
        val request = prefs.voiceRequest()

        CrashReporter.setKey("tts_engine", engine.name)
        CrashReporter.setKey("tts_voice", prefs.voice.toString())

        val voiceChanged = lastRequest != null && request != lastRequest
        lastRequest = request

        if (active === targetEngine) {
            targetEngine.loadVoice(request)
            if (targetEngine is NeuralTtsEngine && ttsQueue == null) ttsQueue =
                TtsQueue(targetEngine)
            if (voiceChanged) {
                log("voice changed within $engine")
                ttsQueue?.clear()
                _engineChanged.tryEmit(Unit)
            }
            return
        }

        log("switching to $engine...")
        active.stop()
        active = targetEngine
        targetEngine.loadVoice(request)

        ttsQueue?.shutdown()
        ttsQueue = if (targetEngine is NeuralTtsEngine) TtsQueue(targetEngine) else null

        CrashReporter.log("Engine switched to $engine", tag = "ParagraphSpeakerImpl")
        _engineChanged.tryEmit(Unit)
    }

    /**
     * Downloads live in the repository and may finish while no screen is open.
     * Loads the selected Piper voice as soon as it becomes ready.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    private suspend fun loadPiperVoiceWhenDownloaded() {
        preferencesRepository.getPreferences()
            .map { prefs ->
                (prefs.voice as? VoiceChoice.Piper)?.modelId
            }
            .distinctUntilChanged()
            .flatMapLatest { id -> id?.let(piperVoiceRepository::getModelState) ?: emptyFlow() }
            .filterIsInstance<DownloadState.Ready>()
            .collect {
                val request = lastRequest ?: return@collect
                if (active === sherpaEngine) {
                    log("piper voice ready, loading ${request.piperVoice?.id}")
                    sherpaEngine.loadVoice(request)
                }
            }
    }

    // "* * *", "—", "...": engines produce no audio for these, so playback skips them
    private fun String.hasSpeakableText(): Boolean = any { it.isLetterOrDigit() }
}