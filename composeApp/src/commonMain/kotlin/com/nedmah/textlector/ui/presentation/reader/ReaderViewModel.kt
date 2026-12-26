package com.nedmah.textlector.ui.presentation.reader

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nedmah.textlector.domain.usecase.document.GetDocumentUseCase
import com.nedmah.textlector.domain.usecase.document.GetParagraphCountUseCase
import com.nedmah.textlector.domain.usecase.document.GetParagraphsUseCase
import com.nedmah.textlector.domain.usecase.document.ToggleFavoriteUseCase
import com.nedmah.textlector.domain.usecase.preferences.GetPreferencesUseCase
import com.nedmah.textlector.domain.usecase.preferences.UpdatePreferencesUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ReaderViewModel(
    private val getDocumentUseCase: GetDocumentUseCase,
    private val getParagraphsUseCase: GetParagraphsUseCase,
    private val getParagraphCountUseCase: GetParagraphCountUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val getPreferencesUseCase: GetPreferencesUseCase,
    private val updatePreferencesUseCase: UpdatePreferencesUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(ReaderState())
    val state = _state.asStateFlow()

    private val _effect = Channel<ReaderEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private var loadDocumentJob: Job? = null
    private var loadParagraphsJob: Job? = null
    private var documentId: String? = null
    private var neededPages: Set<Int> = emptySet()

    init {
        observePreferences()
    }

    fun onIntent(intent: ReaderIntent) {
        when (intent) {
            ReaderIntent.NavigateBack -> {
                viewModelScope.launch {
                    _effect.send(ReaderEffect.NavigateBack)
                }
            }

            is ReaderIntent.LoadDocument -> loadDocument(intent.docId)
            is ReaderIntent.ShowParagraphs -> loadParagraphs(intent.visible, intent.currentIndex)
            is ReaderIntent.ToggleFavorite -> toggleFavorite(intent.docId, intent.isFavorite)

            is ReaderIntent.SetSpeed -> updatePreference { setSpeed(intent.speed) }
            is ReaderIntent.SetFontSize -> updatePreference { setFontSize(intent.size) }
            is ReaderIntent.SetParagraphPause -> updatePreference { setParagraphPause(intent.pauseMs) }
            is ReaderIntent.SetFollowText -> updatePreference { setFollowText(intent.enabled) }
        }
    }

    private fun loadDocument(documentId: String) {
        if (this.documentId == documentId) return
        this.documentId = documentId

        neededPages = emptySet()
        loadParagraphsJob?.cancel()
        loadDocumentJob?.cancel()

        loadDocumentJob = viewModelScope.launch {
            _state.update { it.copy(isLoading = true, loadedParagraphs = LoadedParagraphs()) }
            val paragraphCount = getParagraphCountUseCase(documentId)

            getDocumentUseCase(documentId).collect { document ->
                _state.update {
                    it.copy(document = document, paragraphCount = paragraphCount, isLoading = false)
                }
            }
        }
    }

    private fun loadParagraphs(visible: IntRange, currentIndex: Int) {
        val documentId = documentId ?: return
        val needed = LoadedParagraphs.neededPages(visible, currentIndex, _state.value.paragraphCount)
        if (needed == neededPages) return
        neededPages = needed

        loadParagraphsJob?.cancel()
        loadParagraphsJob = viewModelScope.launch {
            val loaded = _state.value.loadedParagraphs.missingPages(needed).associateWith { page ->
                getParagraphsUseCase(documentId, LoadedParagraphs.paragraphsOf(page))
            }
            _state.update { it.copy(loadedParagraphs = it.loadedParagraphs.update(needed, loaded)) }
        }
    }

    private fun observePreferences() {
        viewModelScope.launch {
            getPreferencesUseCase().collect { prefs ->
                _state.update {
                    it.copy(
                        fontSize = prefs.fontSize,
                        followText = prefs.followText,
                        keepScreenOn = prefs.keepScreenOn,
                        speechSpeed = prefs.speechSpeed,
                        paragraphPauseMs = prefs.paragraphPauseMs,
                    )
                }
            }
        }
    }

    private fun updatePreference(update: suspend UpdatePreferencesUseCase.() -> Unit) {
        viewModelScope.launch { updatePreferencesUseCase.update() }
    }

    private fun toggleFavorite(id: String, isFavorite: Boolean) = viewModelScope.launch {
        toggleFavoriteUseCase.invoke(id, isFavorite)
            .onFailure { sendEffect(ReaderEffect.ShowError(it.message ?: "Error")) }
    }

    private fun sendEffect(effect: ReaderEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}