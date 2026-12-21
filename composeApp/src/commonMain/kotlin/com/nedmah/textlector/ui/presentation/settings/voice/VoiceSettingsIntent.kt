package com.nedmah.textlector.ui.presentation.settings.voice

import com.nedmah.textlector.domain.model.voice.VoiceChoice

sealed interface VoiceSettingsIntent {
    data class SelectVoice(val voice: VoiceChoice) : VoiceSettingsIntent
    data class SetLanguage(val language: String) : VoiceSettingsIntent
    data class Download(val voice: VoiceChoice) : VoiceSettingsIntent
    data class Delete(val voice: VoiceChoice) : VoiceSettingsIntent
    data class PlayPreview(val voice: VoiceChoice) : VoiceSettingsIntent
    data object StopPreview : VoiceSettingsIntent
}