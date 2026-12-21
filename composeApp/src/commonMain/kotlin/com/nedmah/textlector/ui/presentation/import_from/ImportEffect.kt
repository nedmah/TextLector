package com.nedmah.textlector.ui.presentation.import_from

interface ImportEffect {
    data class NavigateToReader(val documentId: String) : ImportEffect
    data class ShowError(val message: String) : ImportEffect
    data object UnsupportedFile : ImportEffect
}