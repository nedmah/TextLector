package com.nedmah.textlector.common.platform.tts

import com.nedmah.textlector.common.platform.logging.CrashReporter
import com.nedmah.textlector.common.platform.logging.debugLog
import com.nedmah.textlector.domain.model.DownloadState
import com.nedmah.textlector.domain.model.document.Paragraph
import com.nedmah.textlector.domain.model.voice.PiperVoices
import com.nedmah.textlector.domain.model.voice.TtsEngineType
import com.nedmah.textlector.domain.model.preferences.UserPreferences
import com.nedmah.textlector.domain.model.voice.VoiceChoice
import com.nedmah.textlector.domain.model.voice.VoiceRequest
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

private fun log(message: String) = debugLog("SwitchableTtsEngine", message)

/**
 * Single entry point for TTS in the app.
 *
 * Switches between three engines depending on the selected voice ([UserPreferences.voice]):
 * - [TtsEngineType.SYSTEM] — Android system TTS, no buffering
 * - [TtsEngineType.PIPER] — offline VITS via sherpa-onnx, with [TtsQueue]
 * - [TtsEngineType.SUPERTONIC] — offline neural TTS via sherpa-onnx (Supertonic 3), with [TtsQueue]
 *
 * Both ONNX engines implement [SherpaOnnxTtsEngine] and work through the same
 * [TtsQueue] — prefetches the next paragraph while the current one is playing.
 *
 * Switching occurs reactively by subscribing to [PreferencesRepository.getPreferences].
 * When the engine changes, [engineChanged] is emitted — [com.nedmah.textlector.ui.presentation.player.PlayerViewModel] restarts playback.
 */
class SwitchableTtsEngine(
    private val nativeEngine: TtsEngine,
    private val sherpaEngine: SherpaOnnxTtsEngine,
    private val supertonicEngine: SherpaOnnxTtsEngine,
    private val preferencesRepository: PreferencesRepository,
    private val piperVoiceRepository: PiperVoiceRepository,
) : TtsEngine {

    private val _engineChanged = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    override val engineChanged: Flow<Unit> = _engineChanged

    private val _isBuffering = MutableStateFlow(false)
    val isBuffering: Flow<Boolean> = _isBuffering.asStateFlow()

    @Volatile
    private var active: TtsEngine = nativeEngine
    private var ttsQueue: TtsQueue? = null
    private var paragraphs: List<Paragraph> = emptyList()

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

    /**
     * Delegates only to the active engine if it is a [SherpaOnnxTtsEngine].
     * Voice changes and finished Piper downloads are handled internally, see [loadPiperVoiceWhenDownloaded].
     */
    override suspend fun loadVoice(request: VoiceRequest) {
        log("loadVoice: $request")
        (active as? SherpaOnnxTtsEngine)?.loadVoice(request)
    }

    override fun setPlaylist(paragraphs: List<Paragraph>) {
        log("setPlaylist: ${paragraphs.size} paragraphs")
        this.paragraphs = paragraphs
        nativeEngine.setPlaylist(paragraphs)
        sherpaEngine.setPlaylist(paragraphs)
        supertonicEngine.setPlaylist(paragraphs)
    }

    /**
     * Plays paragraph [index].
     *
     * If the ONNX engine is active, it takes audio from the [TtsQueue] (cache or generated),
     * then runs a prefetch of the next paragraph in the background.
     * If the SYSTEM engine is active, it delegates directly without buffering.
     */
    override suspend fun speak(index: Int, speed: Float) {
        val queue = ttsQueue
        log("speak: index=$index, speed=$speed, queue=${when {
            queue != null && active === supertonicEngine -> "Supertonic"
            queue != null -> "Piper"
            else -> "Native"
        }}, paragraphs=${paragraphs.size}")

        val text = paragraphs.getOrNull(index)?.text
        if (text != null && !text.hasSpeakableText()) {
            log("speak: nothing to speak at index=$index, skip")
            queue?.prefetchAhead(index, paragraphs, speed)
            return
        }

        if (queue != null) {
            if (text == null) {
                log("speak: index out of bounds! index=$index, size=${paragraphs.size}")
                return
            }

            val cached = queue.getCachedAudio(index)
            log("speak: cache ${if (cached != null) "HIT" else "MISS"} for index=$index")
            if (cached == null) _isBuffering.emit(true)

            val audio = try {
                queue.getAudio(index, paragraphs[index].text, speed)
            } catch (e: Exception) {
                log("speak: getAudio failed — ${e.message}")
                withContext(NonCancellable) { _isBuffering.emit(false) }
                throw e
            } finally {
                withContext(NonCancellable) { _isBuffering.emit(false) }
            }

            log("speak: audio ready, size=${audio.size}b, starting prefetch and playback")
            queue.prefetchAhead(index, paragraphs, speed)
            (active as SherpaOnnxTtsEngine).playAudio(audio)
            log("speak: playAudio finished for index=$index")
        } else {
            log("speak: native path for index=$index")
            nativeEngine.speak(index, speed)
            log("speak: native finished for index=$index")
        }
    }

    override fun stop() {
        log("stop() called, active=${when (active) {
            sherpaEngine -> "Piper"
            supertonicEngine -> "Supertonic"
            else -> "Native"
        }}")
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
            if (targetEngine is SherpaOnnxTtsEngine && ttsQueue == null) ttsQueue = TtsQueue(targetEngine)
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
        ttsQueue = if (targetEngine is SherpaOnnxTtsEngine) TtsQueue(targetEngine) else null

        CrashReporter.log("Engine switched to $engine", tag = "SwitchableTtsEngine")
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
}