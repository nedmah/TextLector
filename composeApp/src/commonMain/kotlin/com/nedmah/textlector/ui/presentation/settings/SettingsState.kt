package com.nedmah.textlector.ui.presentation.settings

import com.nedmah.textlector.domain.model.UserPreferences

data class SettingsState(
    val preferences: UserPreferences = UserPreferences()
)