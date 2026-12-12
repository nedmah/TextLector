package com.nedmah.textlector.data.repository

import com.nedmah.textlector.common.platform.util.systemLanguageCode
import com.nedmah.textlector.domain.model.ThemeMode
import com.nedmah.textlector.domain.model.TtsEngineType
import com.nedmah.textlector.domain.model.UserPreferences
import com.nedmah.textlector.domain.model.VoiceChoice
import com.nedmah.textlector.domain.model.VoiceGender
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

    companion object {
        const val KEY_VOICE_GENDER = "voice_gender"
        const val KEY_PLAYBACK_SPEED = "playback_speed"
        const val KEY_PARAGRAPH_PAUSE_MS = "paragraph_pause_ms"
        const val KEY_FOLLOW_TEXT = "follow_text"
        const val KEY_KEEP_SCREEN_ON = "keep_screen_on"
        const val KEY_FONT_SIZE = "font_size"
        const val KEY_DARK_MODE = "dark_mode"
        const val KEY_THEME_MODE = "theme_mode"
        const val KEY_LANGUAGE = "language"
        const val KEY_ENGINE_TYPE = "engine_type"
        const val KEY_FINISHED_DOCUMENTS = "finished_documents_count"
        const val KEY_VOICE_PREFIX = "voice."
        const val DEFAULT_LANGUAGE = "en"
    }

    private val hasSystemTts = getPlatform().hasSystemTts
    private val defaultEngine = if (hasSystemTts) TtsEngineType.SYSTEM else TtsEngineType.PIPER

    init {
        pinInitialLanguage()
    }


    override suspend fun setPlaybackSpeed(speed: Float) =
        withContext(Dispatchers.IO) {
            settings.putFloat(KEY_PLAYBACK_SPEED, speed)
        }

    override suspend fun setParagraphPause(pauseMs: Int) =
        withContext(Dispatchers.IO) {
            settings.putInt(KEY_PARAGRAPH_PAUSE_MS, pauseMs.coerceAtLeast(0))
        }

    override suspend fun setFollowText(enabled: Boolean) =
        withContext(Dispatchers.IO) {
            settings.putBoolean(KEY_FOLLOW_TEXT, enabled)
        }

    override suspend fun setKeepScreenOn(enabled: Boolean) =
        withContext(Dispatchers.IO) {
            settings.putBoolean(KEY_KEEP_SCREEN_ON, enabled)
        }

    override suspend fun setFontSize(size: Int) =
        withContext(Dispatchers.IO) {
            settings.putInt(KEY_FONT_SIZE, size)
        }

    override suspend fun setThemeMode(mode: ThemeMode) =
        withContext(Dispatchers.IO) {
            settings.putString(KEY_THEME_MODE, mode.key)
            // the legacy key keeps a rollback to older versions on the same theme
            when (mode) {
                ThemeMode.SYSTEM -> settings.remove(KEY_DARK_MODE)
                ThemeMode.LIGHT -> settings.putBoolean(KEY_DARK_MODE, false)
                ThemeMode.DARK -> settings.putBoolean(KEY_DARK_MODE, true)
            }
        }

    override suspend fun setVoiceLanguage(language: String) =
        withContext(Dispatchers.IO) {
            settings.putString(KEY_LANGUAGE, language)
        }

    override suspend fun setVoiceForLanguage(language: String, voice: VoiceChoice): Unit =
        withContext(Dispatchers.IO) {
            settings.putString(KEY_VOICE_PREFIX + language, voice.encode())
            settings.putString(KEY_ENGINE_TYPE, voice.engine.name)
            voice.gender?.let { settings.putString(KEY_VOICE_GENDER, it.name) }
        }

    override suspend fun incrementFinishedDocumentsCount(): Int =
        withContext(Dispatchers.IO) {
            val count = settings.getInt(KEY_FINISHED_DOCUMENTS, 0) + 1
            settings.putInt(KEY_FINISHED_DOCUMENTS, count)
            count
        }

    @OptIn(ExperimentalSettingsApi::class, ExperimentalCoroutinesApi::class)
    override fun getPreferences(): Flow<UserPreferences> {
        val themeFlow = combine(
            settings.getStringOrNullFlow(KEY_THEME_MODE),
            settings.getBooleanOrNullFlow(KEY_DARK_MODE),
            ::themeModeOf
        )

        val basicFlow = combine(
            settings.getStringFlow(KEY_VOICE_GENDER, VoiceGender.MALE.name),
            settings.getFloatFlow(KEY_PLAYBACK_SPEED, 1f),
            settings.getIntFlow(KEY_FONT_SIZE, 16),
            themeFlow,
            settings.getStringFlow(KEY_LANGUAGE, DEFAULT_LANGUAGE)
        ) { gender, speed, fontSize, themeMode, language ->
            listOf(gender, speed.toString(), fontSize.toString(), themeMode.key, language)
        }

        val readingBehaviorFlow = combine(
            settings.getIntFlow(KEY_PARAGRAPH_PAUSE_MS, 0),
            settings.getBooleanFlow(KEY_FOLLOW_TEXT, true),
            settings.getBooleanFlow(KEY_KEEP_SCREEN_ON, false),
            ::ReadingBehavior
        )

        // legacy keys: the last chosen engine and gender, used when a language has no saved voice
        val engineTypeFlow = settings.getStringFlow(KEY_ENGINE_TYPE, defaultEngine.name)

        val savedVoiceFlow = settings.getStringFlow(KEY_LANGUAGE, DEFAULT_LANGUAGE)
            .flatMapLatest { language ->
                settings.getStringOrNullFlow(KEY_VOICE_PREFIX + language).map { language to it }
            }

        return combine(
            basicFlow,
            readingBehaviorFlow,
            engineTypeFlow,
            savedVoiceFlow
        ) { basic, reading, engineTypeName, (voiceLanguage, savedVoice) ->
            val gender = VoiceGender.valueOf(basic[0])
            val language = basic[4]
            val lastEngine = runCatching { TtsEngineType.valueOf(engineTypeName) }
                .getOrDefault(TtsEngineType.SYSTEM)
                .takeIf { it != TtsEngineType.SYSTEM || hasSystemTts } ?: TtsEngineType.PIPER
            val saved = VoiceChoice.decode(savedVoice.takeIf { voiceLanguage == language })
                ?.takeIf { it != VoiceChoice.System || hasSystemTts }

            UserPreferences(
                preferredGender = gender,
                speechSpeed = basic[1].toFloatOrNull()?.takeIf { !it.isNaN() } ?: 1f,
                fontSize = basic[2].toInt(),
                themeMode = ThemeMode.fromKey(basic[3]) ?: ThemeMode.SYSTEM,
                language = language,
                voice = VoiceChoice.resolve(language, saved, lastEngine, gender),
                paragraphPauseMs = reading.paragraphPauseMs.coerceAtLeast(0),
                followText = reading.followText,
                keepScreenOn = reading.keepScreenOn,
            )
        }
    }

    private fun pinInitialLanguage() {
        if (settings.hasKey(KEY_LANGUAGE)) return
        val isExistingUser = listOf(
            KEY_VOICE_GENDER, KEY_PLAYBACK_SPEED, KEY_FONT_SIZE,
            KEY_DARK_MODE, KEY_ENGINE_TYPE, KEY_FINISHED_DOCUMENTS,
        ).any(settings::hasKey)
        val engine = settings.getStringOrNull(KEY_ENGINE_TYPE)
            ?.let { runCatching { TtsEngineType.valueOf(it) }.getOrNull() }
            ?: defaultEngine
        settings.putString(KEY_LANGUAGE, initialLanguage(isExistingUser, engine, systemLanguageCode()))
    }
}

private data class ReadingBehavior(
    val paragraphPauseMs: Int,
    val followText: Boolean,
    val keepScreenOn: Boolean,
)

internal fun initialLanguage(
    isExistingUser: Boolean,
    engine: TtsEngineType,
    systemLanguage: String,
): String =
    if (isExistingUser && engine != TtsEngineType.SYSTEM) PreferencesRepositoryImpl.DEFAULT_LANGUAGE
    else systemLanguage

internal fun themeModeOf(savedKey: String?, legacyDarkMode: Boolean?): ThemeMode =
    ThemeMode.fromKey(savedKey) ?: when (legacyDarkMode) {
        null -> ThemeMode.SYSTEM
        true -> ThemeMode.DARK
        false -> ThemeMode.LIGHT
    }