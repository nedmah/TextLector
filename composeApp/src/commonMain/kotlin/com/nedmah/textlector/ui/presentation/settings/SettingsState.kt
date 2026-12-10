package com.nedmah.textlector.ui.presentation.settings

import com.nedmah.textlector.domain.model.UserPreferences
import com.nedmah.textlector.domain.model.VoiceChoice

data class SettingsState(
    val preferences: UserPreferences = UserPreferences(
        speechSpeed = 1f,
        fontSize = 16,
        isDarkMode = null,
        language = "en",
        voice = VoiceChoice.System,
    )
)