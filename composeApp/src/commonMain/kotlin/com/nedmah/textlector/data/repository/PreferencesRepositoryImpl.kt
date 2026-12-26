package com.nedmah.textlector.data.repository

import com.nedmah.textlector.domain.model.preferences.PreferenceDefaults
import com.nedmah.textlector.domain.model.preferences.ThemeMode
import com.nedmah.textlector.domain.model.preferences.UserPreferences
import com.nedmah.textlector.domain.model.voice.TtsEngineType
import com.nedmah.textlector.domain.model.voice.VoiceChoice
import com.nedmah.textlector.domain.model.voice.VoiceGender
import com.nedmah.textlector.domain.repository.PreferencesRepository
import com.nedmah.textlector.getPlatform
import com.russhwolf.settings.ExperimentalSettingsApi
import com.russhwolf.settings.ObservableSettings
import com.russhwolf.settings.coroutines.getBooleanFlow
import com.russhwolf.settings.coroutines.getBooleanOrNullFlow
import com.russhwolf.settings.coroutines.getFloatFlow
import com.russhwolf.settings.coroutines.getIntFlow
import com.russhwolf.settings.coroutines.getStringFlow
import com.russhwolf.settings.coroutines.getStringOrNullFlow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class PreferencesRepositoryImpl(
    private val settings: ObservableSettings
) : PreferencesRepository {


    private val hasSystemTts = getPlatform().hasSystemTts
    private val defaultEngine = if (hasSystemTts) TtsEngineType.SYSTEM else TtsEngineType.PIPER

    init {
        settings.skipWelcomeForExistingUsers()
        settings.pinInitialLanguage(defaultEngine)
    }


    override suspend fun setPlaybackSpeed(speed: Float) =
        write { putFloat(PreferenceKeys.PLAYBACK_SPEED, speed) }

    override suspend fun setParagraphPause(pauseMs: Int) =
        write { putInt(PreferenceKeys.PARAGRAPH_PAUSE_MS, pauseMs.coerceAtLeast(0)) }

    override suspend fun setFollowText(enabled: Boolean) =
        write { putBoolean(PreferenceKeys.FOLLOW_TEXT, enabled) }

    override suspend fun setKeepScreenOn(enabled: Boolean) =
        write { putBoolean(PreferenceKeys.KEEP_SCREEN_ON, enabled) }

    override suspend fun setFontSize(size: Int) =
        write { putInt(PreferenceKeys.FONT_SIZE, size) }

    override suspend fun setThemeMode(mode: ThemeMode) = write {
        putString(PreferenceKeys.THEME_MODE, mode.key)
        when (mode) {
            ThemeMode.SYSTEM -> remove(PreferenceKeys.DARK_MODE)
            ThemeMode.LIGHT -> putBoolean(PreferenceKeys.DARK_MODE, false)
            ThemeMode.DARK -> putBoolean(PreferenceKeys.DARK_MODE, true)
        }
    }

    override suspend fun setVoiceLanguage(language: String) =
        write { putString(PreferenceKeys.LANGUAGE, language) }

    override suspend fun setVoiceForLanguage(language: String, voice: VoiceChoice): Unit = write {
        putString(PreferenceKeys.voiceFor(language), voice.encode())
        putString(PreferenceKeys.ENGINE_TYPE, voice.engine.name)
        voice.gender?.let { putString(PreferenceKeys.VOICE_GENDER, it.name) }
    }

    override suspend fun incrementFinishedDocumentsCount(): Int = write {
        val count = getInt(PreferenceKeys.FINISHED_DOCUMENTS, 0) + 1
        putInt(PreferenceKeys.FINISHED_DOCUMENTS, count)
        count
    }

    override suspend fun claimWelcomeDocument(): Boolean = write {
        val alreadyAdded = getBoolean(PreferenceKeys.WELCOME_DOCUMENT_ADDED, false)
        if (!alreadyAdded) putBoolean(PreferenceKeys.WELCOME_DOCUMENT_ADDED, true)
        !alreadyAdded
    }

    override fun getPreferences(): Flow<UserPreferences> =
        combine(voiceFlow(), appearanceFlow(), readingFlow()) { voice, appearance, reading ->
            UserPreferences(
                speechSpeed = reading.speed,
                fontSize = appearance.fontSize,
                themeMode = appearance.themeMode,
                language = voice.language,
                voice = voice.choice,
                preferredGender = voice.gender,
                paragraphPauseMs = reading.paragraphPauseMs,
                followText = reading.followText,
                keepScreenOn = reading.keepScreenOn,
            )
        }

    @OptIn(ExperimentalCoroutinesApi::class, ExperimentalSettingsApi::class)
    private fun voiceFlow(): Flow<VoicePrefs> {
        val savedVoiceFlow = settings.getStringFlow(PreferenceKeys.LANGUAGE, PreferenceDefaults.LANGUAGE)
            .flatMapLatest { language ->
                settings.getStringOrNullFlow(PreferenceKeys.voiceFor(language))
                    .map { encoded -> SavedVoice(language, encoded) }
            }

        // engine type and gender are the last user choice, used when a language has no saved voice
        return combine(
            savedVoiceFlow,
            settings.getStringFlow(PreferenceKeys.ENGINE_TYPE, defaultEngine.name),
            settings.getStringFlow(PreferenceKeys.VOICE_GENDER, VoiceGender.MALE.name),
        ) { saved, engineName, genderName ->
            val gender = enumValueOrNull<VoiceGender>(genderName) ?: VoiceGender.MALE
            val savedChoice = VoiceChoice.decode(saved.encoded)
                ?.takeIf { it != VoiceChoice.System || hasSystemTts }
            VoicePrefs(
                language = saved.language,
                choice = VoiceChoice.resolve(saved.language, savedChoice, lastEngineOf(engineName), gender),
                gender = gender,
            )
        }
    }

    @OptIn(ExperimentalSettingsApi::class)
    private fun appearanceFlow(): Flow<AppearancePrefs> {
        val themeFlow = combine(
            settings.getStringOrNullFlow(PreferenceKeys.THEME_MODE),
            settings.getBooleanOrNullFlow(PreferenceKeys.DARK_MODE),
            ::themeModeOf
        )
        return combine(
            settings.getIntFlow(PreferenceKeys.FONT_SIZE, PreferenceDefaults.FONT_SIZE),
            themeFlow,
            ::AppearancePrefs
        )
    }

    @OptIn(ExperimentalSettingsApi::class)
    private fun readingFlow(): Flow<ReadingPrefs> = combine(
        settings.getFloatFlow(PreferenceKeys.PLAYBACK_SPEED, PreferenceDefaults.PLAYBACK_SPEED),
        settings.getIntFlow(PreferenceKeys.PARAGRAPH_PAUSE_MS, PreferenceDefaults.PARAGRAPH_PAUSE_MS),
        settings.getBooleanFlow(PreferenceKeys.FOLLOW_TEXT, PreferenceDefaults.FOLLOW_TEXT),
        settings.getBooleanFlow(PreferenceKeys.KEEP_SCREEN_ON, PreferenceDefaults.KEEP_SCREEN_ON),
    ) { speed, pauseMs, followText, keepScreenOn ->
        ReadingPrefs(
            speed = speed.takeUnless { it.isNaN() } ?: PreferenceDefaults.PLAYBACK_SPEED,
            paragraphPauseMs = pauseMs.coerceAtLeast(0),
            followText = followText,
            keepScreenOn = keepScreenOn,
        )
    }

    private fun lastEngineOf(name: String): TtsEngineType {
        val engine = enumValueOrNull<TtsEngineType>(name) ?: TtsEngineType.SYSTEM
        return if (engine == TtsEngineType.SYSTEM && !hasSystemTts) TtsEngineType.PIPER else engine
    }

    private suspend fun <T> write(block: ObservableSettings.() -> T): T =
        withContext(Dispatchers.IO) { settings.block() }
}

private data class SavedVoice(val language: String, val encoded: String?)

private data class VoicePrefs(
    val language: String,
    val choice: VoiceChoice,
    val gender: VoiceGender,
)

private data class AppearancePrefs(
    val fontSize: Int,
    val themeMode: ThemeMode,
)

private data class ReadingPrefs(
    val speed: Float,
    val paragraphPauseMs: Int,
    val followText: Boolean,
    val keepScreenOn: Boolean,
)