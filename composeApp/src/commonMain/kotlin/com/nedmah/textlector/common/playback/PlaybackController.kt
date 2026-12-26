package com.nedmah.textlector.common.playback

import com.nedmah.textlector.common.platform.logging.CrashReporter
import com.nedmah.textlector.common.platform.logging.debugLog
import com.nedmah.textlector.common.platform.tts.speaker.ParagraphSpeaker
import com.nedmah.textlector.common.platform.tts.engine.VoiceNotReadyException
import com.nedmah.textlector.domain.model.document.Document
import com.nedmah.textlector.domain.usecase.document.GetDocumentUseCase
import com.nedmah.textlector.domain.usecase.document.GetParagraphsUseCase
import com.nedmah.textlector.domain.usecase.document.SaveProgressUseCase
import com.nedmah.textlector.domain.usecase.document.UpdateLastOpenedUseCase
import com.nedmah.textlector.domain.usecase.preferences.GetPreferencesUseCase
import com.nedmah.textlector.domain.usecase.review.RequestReviewIfEligibleUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

private fun playerLog(message: String) = debugLog("Playback", message)

class PlaybackController(
    private val getDocumentUseCase: GetDocumentUseCase,
    private val getParagraphsUseCase: GetParagraphsUseCase,
    private val saveProgressUseCase: SaveProgressUseCase,
    private val updateLastOpenedUseCase: UpdateLastOpenedUseCase,
    private val getPreferencesUseCase: GetPreferencesUseCase,
    private val requestReviewIfEligibleUseCase: RequestReviewIfEligibleUseCase,
    private val paragraphSpeaker: ParagraphSpeaker,
    private val isBufferingFlow: Flow<Boolean>,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
) {
    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<PlaybackEvent>(extraBufferCapacity = 8)
    val events: Flow<PlaybackEvent> = _events.asSharedFlow()

    private var saveProgressJob: Job? = null
    private var playbackJob: Job? = null
    private var loadDocumentJob: Job? = null
    private var sleepTimerJob: Job? = null

    private var currentUtteranceId: Int = 0

    private var paragraphPauseMs: Long = 0L

    init {
        observePreferences()
    }

    fun load(documentId: String) {
        if (_state.value.document?.id == documentId) return

        CrashReporter.setKey("document_id", documentId)
        CrashReporter.log("loadDocument: $documentId", tag = "PlaybackController")

        loadDocumentJob?.cancel()
        pause()
        paragraphSpeaker.stop() // buffered audio belongs to the previous document

        loadDocumentJob = scope.launch {
            _state.update { it.copy(isLoading = true) }
            updateLastOpenedUseCase(documentId)

            launch {
                getDocumentUseCase(documentId).collect { document ->
                    if (document == null) onDocumentMissing() else onDocumentChanged(document)
                }
            }

            launch {
                getParagraphsUseCase(documentId)
                    .first()
                    .let { paragraphs ->
                        playerLog("setPlaylist called with ${paragraphs.size} paragraphs")
                        paragraphSpeaker.setPlaylist(paragraphs)
                        _state.update { it.copy(paragraphs = paragraphs, isLoading = false) }
                    }
            }
        }
    }

    fun play() {
        resyncSleepTimer()
        play(stopCurrent = true)
    }

    fun pause() {
        playerLog("pause() utterance=$currentUtteranceId")
        currentUtteranceId++
        playbackJob?.cancel()
        paragraphSpeaker.stopPlayback()
        _state.update { it.copy(isPlaying = false, isBuffering = false) }
    }

    fun togglePlayPause() {
        if (_state.value.isPlaying) pause() else play()
    }

    fun stop() {
        pause()
        paragraphSpeaker.stop()
        cancelSleepTimer()
        scheduleSaveProgress(_state.value.currentParagraphIndex)
    }

    fun next() = navigateParagraph(+1)

    fun previous() = navigateParagraph(-1)

    fun seekTo(index: Int) {
        if (_state.value.paragraphs.isEmpty()) return
        val safeIndex = index.coerceIn(0, _state.value.paragraphs.lastIndex)
        val wasPlaying = _state.value.isPlaying

        currentUtteranceId++
        _state.update { it.copy(currentParagraphIndex = safeIndex) }
        scheduleSaveProgress(safeIndex)

        playerLog("seekTo($safeIndex): clear queue")

        if (wasPlaying) play()
    }

    fun setSpeed(speed: Float) {
        if (speed == _state.value.playbackSpeed) return
        val wasPlaying = _state.value.isPlaying
        if (wasPlaying) pause()
        _state.update { it.copy(playbackSpeed = speed) }
        paragraphSpeaker.stop() // buffered audio was generated at the old speed
        if (wasPlaying) play()
    }

    fun setSleepTimer(duration: Duration) {
        scheduleSleepTimer(currentTimeMs() + duration.inWholeMilliseconds)
    }

    fun setSleepTimerToEndOfParagraph() {
        sleepTimerJob?.cancel()
        _state.update { it.copy(sleepTimer = SleepTimer.EndOfParagraph) }
    }

    fun extendSleepTimer(by: Duration) {
        val timer = _state.value.sleepTimer as? SleepTimer.At ?: return
        scheduleSleepTimer(maxOf(timer.endsAtMs, currentTimeMs()) + by.inWholeMilliseconds)
    }

    fun cancelSleepTimer() {
        sleepTimerJob?.cancel()
        _state.update { it.copy(sleepTimer = SleepTimer.Off) }
    }

    private fun observePreferences() {
        scope.launch {
            getPreferencesUseCase().collect { prefs ->
                paragraphPauseMs = prefs.paragraphPauseMs.toLong()
                setSpeed(prefs.speechSpeed)
            }
        }

        scope.launch {
            isBufferingFlow.collect { buffering ->
                playerLog("isBuffering=$buffering")
                _state.update { it.copy(isBuffering = buffering) }
            }
        }

        scope.launch {
            paragraphSpeaker.engineChanged.collect {
                val wasPlaying = _state.value.isPlaying
                if (wasPlaying) {
                    currentUtteranceId++
                    playbackJob?.cancel()
                    paragraphSpeaker.stop()
                    _state.update { it.copy(isPlaying = false, isBuffering = false) }
                }
                if (wasPlaying) play()
            }
        }
    }

    // pauseMs is part of playbackJob, so every cancel path also cancels it
    private fun play(stopCurrent: Boolean, pauseMs: Long = 0L) {
        if (!_state.value.isLoaded) {
            playerLog("play() aborted: isLoaded=false, paragraphs=${_state.value.paragraphs.size}, document=${_state.value.document?.id}")
            return
        }
        if (_state.value.isLoading) {
            playerLog("play() aborted: isLoading=true")
            return
        }
        val currentIndex = _state.value.currentParagraphIndex
        playerLog("play() started: index=$currentIndex, pauseMs=${pauseMs}ms, paragraphs=${_state.value.paragraphs.size}")

        CrashReporter.log("play: index=$currentIndex", tag = "PlaybackController")

        val utteranceId = ++currentUtteranceId
        playbackJob?.cancel()
        if (stopCurrent) paragraphSpeaker.stopPlayback() // natural advance keeps the queue: next paragraph may be prefetched
        _state.update { it.copy(isPlaying = true) }

        playbackJob = scope.launch {
            if (pauseMs > 0) delay(pauseMs.milliseconds)

            try {
                paragraphSpeaker.speak(currentIndex, _state.value.playbackSpeed)
            } catch (e: VoiceNotReadyException) {
                CrashReporter.log("voice not ready at index=$currentIndex", tag = "PlaybackController")
                _state.update { it.copy(isPlaying = false) }
                _events.emit(PlaybackEvent.VoiceNotReady)
                return@launch
            } catch (e: Exception) {
                // every intentional cancel bumps currentUtteranceId; anything else is a failed speak
                if (e is CancellationException && utteranceId != currentUtteranceId) return@launch
                CrashReporter.recordException(e, "speak failed at index=$currentIndex")
                _state.update { it.copy(isPlaying = false) }
                _events.emit(PlaybackEvent.SpeakFailed)
                return@launch
            }

            if (utteranceId == currentUtteranceId) {
                if (_state.value.sleepTimer == SleepTimer.EndOfParagraph) stopAfterParagraph()
                else navigateParagraph(+1, fromPlayback = true)
            }
        }
    }

    private fun navigateParagraph(delta: Int, fromPlayback: Boolean = false) {
        val current = _state.value
        if (current.paragraphs.isEmpty()) return

        val newIndex = current.currentParagraphIndex + delta
        val wasPlaying = _state.value.isPlaying

        if (newIndex > current.paragraphs.lastIndex) {
            finishPlayback(fromPlayback)
            return
        }

        val safeIndex = newIndex.coerceIn(0, current.paragraphs.lastIndex)
        currentUtteranceId++
        playbackJob?.cancel()

        _state.update { it.copy(currentParagraphIndex = safeIndex) }
        scheduleSaveProgress(safeIndex)

        if (wasPlaying) {
            play(
                stopCurrent = !fromPlayback,
                pauseMs = if (fromPlayback) paragraphPauseMs else 0L
            )
        }
    }

    private fun finishPlayback(fromPlayback: Boolean) {
        pause()
        scope.launch {
            _events.emit(PlaybackEvent.PlaybackFinished)
            if (fromPlayback) requestReviewIfEligibleUseCase()
        }
    }

    private fun scheduleSaveProgress(index: Int) {
        saveProgressJob?.cancel()
        saveProgressJob = scope.launch {
            delay(3_000L)
            val documentId = _state.value.document?.id ?: return@launch
            saveProgressUseCase(documentId, index)
        }
    }

    private fun scheduleSleepTimer(endsAtMs: Long) {
        sleepTimerJob?.cancel()
        _state.update { it.copy(sleepTimer = SleepTimer.At(endsAtMs)) }
        sleepTimerJob = scope.launch {
            delay((endsAtMs - currentTimeMs()).milliseconds)
            playerLog("sleep timer fired")
            pause()
            _state.update { it.copy(sleepTimer = SleepTimer.Off) }
        }
    }

    // delay() doesn't count deep sleep, so a timer that ran out while paused is re-checked by wall clock
    private fun resyncSleepTimer() {
        val timer = _state.value.sleepTimer as? SleepTimer.At ?: return
        if (timer.endsAtMs <= currentTimeMs()) cancelSleepTimer() else scheduleSleepTimer(timer.endsAtMs)
    }

    private fun stopAfterParagraph() {
        playerLog("sleep timer: end of paragraph")
        pause()
        _state.update { it.copy(sleepTimer = SleepTimer.Off) }
        navigateParagraph(+1) // not playing anymore: only moves the index, so Play resumes with the next paragraph
    }

    // emits on every change of the documents table, and the saved index lags behind the current one
    private fun onDocumentChanged(document: Document) {
        _state.update {
            val isJustOpened = it.document?.id != document.id
            it.copy(
                document = document,
                currentParagraphIndex = if (isJustOpened) document.lastParagraphIndex else it.currentParagraphIndex
            )
        }
    }

    // the document was deleted, maybe while it was playing
    private suspend fun onDocumentMissing() {
        pause()
        paragraphSpeaker.stop()
        cancelSleepTimer()
        saveProgressJob?.cancel()
        _state.update {
            it.copy(document = null, paragraphs = emptyList(), currentParagraphIndex = 0, isLoading = false)
        }
        _events.emit(PlaybackEvent.DocumentNotFound)
    }
}