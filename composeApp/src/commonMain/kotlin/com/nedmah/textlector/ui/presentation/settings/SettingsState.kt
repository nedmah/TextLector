package com.nedmah.textlector.ui.presentation.settings

import com.nedmah.textlector.domain.model.preferences.UserPreferences

data class SettingsState(
    val preferences: UserPreferences = UserPreferences()
)