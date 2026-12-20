package com.nedmah.textlector.ui.presentation.reader

import com.nedmah.textlector.data.repository.PreferenceDefaults
import com.nedmah.textlector.domain.model.Document
import com.nedmah.textlector.domain.model.Paragraph

data class ReaderState(
    val document: Document? = null,
    val paragraphs: List<Paragraph> = emptyList(),
    val fontSize: Int = PreferenceDefaults.FONT_SIZE,
    val followText: Boolean = PreferenceDefaults.FOLLOW_TEXT,
    val keepScreenOn: Boolean = PreferenceDefaults.KEEP_SCREEN_ON,
    val speechSpeed: Float = PreferenceDefaults.PLAYBACK_SPEED,
    val paragraphPauseMs: Int = PreferenceDefaults.PARAGRAPH_PAUSE_MS,
    val isLoading: Boolean = false,
    val error: String? = null
)
