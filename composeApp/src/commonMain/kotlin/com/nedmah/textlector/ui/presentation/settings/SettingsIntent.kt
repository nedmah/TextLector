package com.nedmah.textlector.ui.presentation.settings

import com.nedmah.textlector.domain.model.preferences.ThemeMode

sealed interface SettingsIntent {
    data class SetSpeed(val speed: Float) : SettingsIntent
    data class SetParagraphPause(val pauseMs: Int) : SettingsIntent
    data class SetFollowText(val enabled: Boolean) : SettingsIntent
    data class SetKeepScreenOn(val enabled: Boolean) : SettingsIntent
    data class SetFontSize(val size: Int) : SettingsIntent
    data class SetThemeMode(val mode: ThemeMode) : SettingsIntent
}