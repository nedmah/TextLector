package com.nedmah.textlector.ui.presentation.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nedmah.textlector.common.platform.logging.CrashReporter
import com.nedmah.textlector.common.platform.tts.TtsEngine
import com.nedmah.textlector.domain.usecase.GetDocumentUseCase
import com.nedmah.textlector.domain.usecase.GetParagraphsUseCase
import com.nedmah.textlector.domain.usecase.GetPreferencesUseCase
import com.nedmah.textlector.domain.usecase.RequestReviewIfEligibleUseCase
import com.nedmah.textlector.domain.usecase.SaveProgressUseCase
import com.nedmah.textlector.domain.usecase.UpdateLastOpenedUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.milliseconds

private const val PLAYER_LOGS = true

private fun playerLog(message: String) {
    if (PLAYER_LOGS) println("[PlayerVM] $message")
}

class PlayerViewModel(
    private val getDocumentUseCase: GetDocumentUseCase,
    private val getParagraphsUseCase: GetParagraphsUseCase,
    private val saveProgressUseCase: SaveProgressUseCase,
    private val updateLastOpenedUseCase: UpdateLastOpenedUseCase,
    private val getPreferencesUseCase: GetPreferencesUseCase,
    private val requestReviewIfEligibleUseCase: RequestReviewIfEligibleUseCase,
    private val ttsEngine: TtsEngine,
    private val isBufferingFlow: Flow<Boolean>,
) : ViewModel() {

    private val _state = MutableStateFlow(PlayerState())
    val state = _state.asStateFlow()

    private val _effect = Channel<PlayerEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private var saveProgressJob: Job? = null
    private var playbackJob: Job? = null
    private var loadDocumentJob: Job? = null

    private var currentUtteranceId: Int = 0

    init {
        observePreferences()
    }

    fun onIntent(intent: PlayerIntent) {
        when (intent) {
            is PlayerIntent.LoadDocument -> loadDocument(intent.documentId)
            PlayerIntent.Play -> play()
            PlayerIntent.Pause -> pause()
            PlayerIntent.NextParagraph -> navigateParagraph(+1)
            PlayerIntent.PreviousParagraph -> navigateParagraph(-1)
            is PlayerIntent.SeekToParagraph -> seekTo(intent.index)
            is PlayerIntent.ChangeSpeed -> changeSpeed(intent.speed)
            PlayerIntent.Stop -> stop()
        }
    }

    private fun observePreferences() {
        viewModelScope.launch {
            getPreferencesUseCase().collect { prefs ->
                _state.update { it.copy(playbackSpeed = prefs.speechSpeed) }
            }
        }

        viewModelScope.launch {
            isBufferingFlow.collect { buffering ->
                playerLog("[PlayerVM] isBuffering=$buffering")
                _state.update { it.copy(isBuffering = buffering) }
            }
        }

        viewModelScope.launch {
            ttsEngine.engineChanged.collect {
                val wasPlaying = _state.value.isPlaying
                if (wasPlaying) {
                    currentUtteranceId++
                    playbackJob?.cancel()
                    ttsEngine.stop()
                    _state.update { it.copy(isPlaying = false, isBuffering = false) }
                }
                if (wasPlaying) play()
            }
        }
    }

    private fun loadDocument(documentId: String) {
        if (_state.value.document?.id == documentId) return

        CrashReporter.setKey("document_id", documentId)
        CrashReporter.log("loadDocument: $documentId", tag = "PlayerViewModel")

        loadDocumentJob?.cancel()
        pause()

        loadDocumentJob = viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            updateLastOpenedUseCase(documentId)

            launch {
                getDocumentUseCase(documentId).collect { document ->
                    if (document == null) {
                        _effect.send(PlayerEffect.ShowError("Document not found"))
                        return@collect
                    }
                    _state.update {
                        it.copy(
                            document = document,
                            currentParagraphIndex = document.lastParagraphIndex
                        )
                    }
                }
            }

            launch {
                getParagraphsUseCase(documentId)
                    .first()
                    .let { paragraphs ->
                        playerLog("[DEBUG] setPlaylist called with ${paragraphs.size} paragraphs")
                        ttsEngine.setPlaylist(paragraphs)
                        _state.update { it.copy(paragraphs = paragraphs, isLoading = false) }
                    }
            }
        }
    }

    private fun play(stopCurrent: Boolean = true) {

        if (!_state.value.isLoaded) {
            playerLog("[DEBUG] play() aborted: isLoaded=false, paragraphs=${_state.value.paragraphs.size}, document=${_state.value.document?.id}")
            return
        }
        if (_state.value.isLoading) {
            playerLog("[DEBUG] play() aborted: isLoading=true")
            return
        }
        playerLog("[DEBUG] play() started: index=${_state.value.currentParagraphIndex}, paragraphs=${_state.value.paragraphs.size}")

        if (!_state.value.isLoaded) return
        if (_state.value.isLoading) return
        val currentIndex = _state.value.currentParagraphIndex

        CrashReporter.log("play: index=$currentIndex", tag = "PlayerViewModel")

        val utteranceId = ++currentUtteranceId
        playbackJob?.cancel()
        if (stopCurrent) ttsEngine.stop() // natural advance keeps the queue: next paragraph may be prefetched
        _state.update { it.copy(isPlaying = true) }

        playbackJob = viewModelScope.launch {
            try {
                ttsEngine.speak(currentIndex, _state.value.playbackSpeed)
            } catch (e: Exception) {
                // every intentional cancel bumps currentUtteranceId; anything else is a failed speak
                if (e is CancellationException && utteranceId != currentUtteranceId) return@launch
                CrashReporter.recordException(e, "speak failed at index=$currentIndex")
                _state.update { it.copy(isPlaying = false) }
                return@launch
            }

            if (utteranceId == currentUtteranceId) {
                navigateParagraph(+1, fromPlayback = true)
            }
        }
    }

    private fun pause() {
        playerLog("pause() utterance=$currentUtteranceId")
        currentUtteranceId++
        playbackJob?.cancel()
        ttsEngine.stop()
        _state.update { it.copy(isPlaying = false, isBuffering = false) }
    }

    private fun stop() {
        pause()
        scheduleSaveProgress(_state.value.currentParagraphIndex)
    }

    private fun navigateParagraph(delta: Int, fromPlayback: Boolean = false) {
        val current = _state.value
        if (current.paragraphs.isEmpty()) return

        val newIndex = current.currentParagraphIndex + delta
        val wasPlaying = _state.value.isPlaying

        if (newIndex > current.paragraphs.lastIndex) {
            pause()
            viewModelScope.launch {
                _effect.send(PlayerEffect.PlaybackFinished)
            }
            return
        }

        val safeIndex = newIndex.coerceIn(0, current.paragraphs.lastIndex)
        currentUtteranceId++
        playbackJob?.cancel()

        _state.update { it.copy(currentParagraphIndex = safeIndex) }
        scheduleSaveProgress(safeIndex)

        if (wasPlaying) play(stopCurrent = !fromPlayback)

        if (newIndex > current.paragraphs.lastIndex) {
            requestReview(fromPlayback)
        }
    }

    private fun seekTo(index: Int) {
        if (_state.value.paragraphs.isEmpty()) return
        val safeIndex = index.coerceIn(0, _state.value.paragraphs.lastIndex)
        val wasPlaying = _state.value.isPlaying

        currentUtteranceId++
        _state.update { it.copy(currentParagraphIndex = safeIndex) }
        scheduleSaveProgress(safeIndex)

        playerLog("seekTo($safeIndex): clear queue")

        if (wasPlaying) play()
    }

    private fun changeSpeed(speed: Float) {
        _state.update { it.copy(playbackSpeed = speed) }
        if (_state.value.isPlaying) {
            pause()
            play()
        }
    }

    private fun scheduleSaveProgress(index: Int) {
        saveProgressJob?.cancel()
        saveProgressJob = viewModelScope.launch {
            delay(3000.milliseconds)
            val documentId = _state.value.document?.id ?: return@launch
            saveProgressUseCase(documentId, index)
        }
    }

    private fun requestReview(fromPlayback: Boolean) {
        pause()
        viewModelScope.launch {
            _effect.send(PlayerEffect.PlaybackFinished)
            if (fromPlayback) requestReviewIfEligibleUseCase()
        }
        return
    }

    override fun onCleared() {
        super.onCleared()
        ttsEngine.shutdown()
    }
}