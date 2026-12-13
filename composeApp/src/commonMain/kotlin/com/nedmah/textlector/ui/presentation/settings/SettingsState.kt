package com.nedmah.textlector.ui.presentation.settings

import com.nedmah.textlector.domain.model.ThemeMode
import com.nedmah.textlector.domain.model.UserPreferences
import com.nedmah.textlector.domain.model.VoiceChoice

data class SettingsState(
    val preferences: UserPreferences = UserPreferences(
        speechSpeed = 1f,
        fontSize = 16,
        themeMode = ThemeMode.SYSTEM,
        language = "en",
        voice = VoiceChoice.System,
    )
)