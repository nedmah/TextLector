package com.nedmah.textlector.data.repository

import com.nedmah.textlector.common.platform.util.systemLanguageCode
import com.nedmah.textlector.domain.model.preferences.PreferenceDefaults
import com.nedmah.textlector.domain.model.preferences.ThemeMode
import com.nedmah.textlector.domain.model.voice.TtsEngineType
import com.russhwolf.settings.Settings

private val existingUserKeys = listOf(
    PreferenceKeys.VOICE_GENDER,
    PreferenceKeys.PLAYBACK_SPEED,
    PreferenceKeys.FONT_SIZE,
    PreferenceKeys.DARK_MODE,
    PreferenceKeys.ENGINE_TYPE,
    PreferenceKeys.FINISHED_DOCUMENTS,
)

// the reading language became a stored setting; pin it once so existing users keep their voices
internal fun Settings.pinInitialLanguage(defaultEngine: TtsEngineType) {
    if (hasKey(PreferenceKeys.LANGUAGE)) return
    val isExistingUser = existingUserKeys.any(::hasKey)
    val engine = getStringOrNull(PreferenceKeys.ENGINE_TYPE)
        ?.let { enumValueOrNull<TtsEngineType>(it) }
        ?: defaultEngine
    putString(PreferenceKeys.LANGUAGE, initialLanguage(isExistingUser, engine, systemLanguageCode()))
}

// the welcome document is for new installs only
internal fun Settings.skipWelcomeForExistingUsers() {
    if (hasKey(PreferenceKeys.WELCOME_DOCUMENT_ADDED)) return
    val isExistingUser = hasKey(PreferenceKeys.LANGUAGE) || existingUserKeys.any(::hasKey)
    if (isExistingUser) putBoolean(PreferenceKeys.WELCOME_DOCUMENT_ADDED, true)
}

internal fun initialLanguage(
    isExistingUser: Boolean,
    engine: TtsEngineType,
    systemLanguage: String,
): String =
    if (isExistingUser && engine != TtsEngineType.SYSTEM) PreferenceDefaults.LANGUAGE
    else systemLanguage

internal fun themeModeOf(savedKey: String?, legacyDarkMode: Boolean?): ThemeMode =
    ThemeMode.fromKey(savedKey) ?: when (legacyDarkMode) {
        null -> ThemeMode.SYSTEM
        true -> ThemeMode.DARK
        false -> ThemeMode.LIGHT
    }

internal inline fun <reified T : Enum<T>> enumValueOrNull(name: String?): T? =
    enumValues<T>().firstOrNull { it.name == name }