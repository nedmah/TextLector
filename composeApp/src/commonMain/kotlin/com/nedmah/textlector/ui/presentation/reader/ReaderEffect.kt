package com.nedmah.textlector.ui.presentation.reader

sealed interface ReaderEffect {
    data object NavigateBack : ReaderEffect
    data class ShowError(val message: String) : ReaderEffect
}