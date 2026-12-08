package com.nedmah.textlector.ui.presentation.settings.voice

import androidx.compose.runtime.Immutable
import com.nedmah.textlector.domain.model.DownloadState
import com.nedmah.textlector.domain.model.VoiceChoice

@Immutable
data class VoiceSettingsState(
    val language: String = "",
    val selected: VoiceChoice? = null,
    val voices: List<VoiceItem> = emptyList(),
    val languages: List<String> = emptyList(),
    val needsVoice: Boolean = false,
)

data class VoiceItem(
    val voice: VoiceChoice,
    val downloadState: DownloadState,
    val sizeBytes: Long?, // null for the system voice
)