package com.nedmah.textlector.ui.presentation.reader

import com.nedmah.textlector.domain.model.document.Document
import com.nedmah.textlector.domain.model.document.Paragraph
import com.nedmah.textlector.domain.model.preferences.PreferenceDefaults

data class ReaderState(
    val document: Document? = null,
    val paragraphCount: Int = 0,
    val loadedParagraphs: LoadedParagraphs = LoadedParagraphs(),
    val fontSize: Int = PreferenceDefaults.FONT_SIZE,
    val followText: Boolean = PreferenceDefaults.FOLLOW_TEXT,
    val keepScreenOn: Boolean = PreferenceDefaults.KEEP_SCREEN_ON,
    val speechSpeed: Float = PreferenceDefaults.PLAYBACK_SPEED,
    val paragraphPauseMs: Int = PreferenceDefaults.PARAGRAPH_PAUSE_MS,
    val isLoading: Boolean = false,
)
