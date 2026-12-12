package com.nedmah.textlector.ui.presentation.settings

import com.nedmah.textlector.domain.model.ThemeMode

sealed interface SettingsIntent {
    data class SetSpeed(val speed: Float) : SettingsIntent
    data class SetFontSize(val size: Int) : SettingsIntent
    data class SetThemeMode(val mode: ThemeMode) : SettingsIntent
}