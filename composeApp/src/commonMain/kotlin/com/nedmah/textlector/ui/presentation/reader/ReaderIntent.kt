package com.nedmah.textlector.ui.presentation.reader


sealed interface ReaderIntent {
    data object NavigateBack : ReaderIntent

    data class LoadDocument(val docId : String) : ReaderIntent
    data class ShowParagraphs(val visible: IntRange, val currentIndex: Int) : ReaderIntent
    data class ToggleFavorite(val docId : String, val isFavorite: Boolean) : ReaderIntent

    data class SetSpeed(val speed: Float) : ReaderIntent
    data class SetFontSize(val size: Int) : ReaderIntent
    data class SetParagraphPause(val pauseMs: Int) : ReaderIntent
    data class SetFollowText(val enabled: Boolean) : ReaderIntent
}