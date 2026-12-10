package com.nedmah.textlector.ui.presentation.settings

sealed interface SettingsIntent {
    data class SetSpeed(val speed: Float) : SettingsIntent
    data class SetFontSize(val size: Int) : SettingsIntent
    data class SetDarkMode(val enabled: Boolean) : SettingsIntent
}