package com.nedmah.textlector.data.repository

import com.nedmah.textlector.common.platform.util.systemLanguageCode
import com.nedmah.textlector.domain.model.TtsEngineType
import com.nedmah.textlector.domain.model.UserPreferences
import com.nedmah.textlector.domain.model.VoiceChoice
import com.nedmah.textlector.domain.model.VoiceGender
import com.nedmah.textlector.domain.repository.PreferencesRepository
import com.nedmah.textlector.getPlatform
import com.russhwolf.settings.ExperimentalSettingsApi
import com.russhwolf.settings.ObservableSettings
import com.russhwolf.settings.coroutines.getBooleanFlow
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
        const val KEY_FONT_SIZE = "font_size"
        const val KEY_DARK_MODE = "dark_mode"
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

    override suspend fun setVoiceProfile(type: VoiceGender) =
        withContext(Dispatchers.IO) {
            settings.putString(KEY_VOICE_GENDER, type.name)
        }

    override suspend fun setPlaybackSpeed(speed: Float) =
        withContext(Dispatchers.IO) {
            settings.putFloat(KEY_PLAYBACK_SPEED, speed)
        }

    override suspend fun setFontSize(size: Int) =
        withContext(Dispatchers.IO) {
            settings.putInt(KEY_FONT_SIZE, size)
        }

    override suspend fun setDarkMode(mode: Boolean) =
        withContext(Dispatchers.IO) {
            settings.putBoolean(KEY_DARK_MODE, mode)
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

    override suspend fun setEngineType(type: TtsEngineType) =
        withContext(Dispatchers.IO) { settings.putString(KEY_ENGINE_TYPE, type.name) }

    override suspend fun incrementFinishedDocumentsCount(): Int =
        withContext(Dispatchers.IO) {
            val count = settings.getInt(KEY_FINISHED_DOCUMENTS, 0) + 1
            settings.putInt(KEY_FINISHED_DOCUMENTS, count)
            count
        }

    @OptIn(ExperimentalSettingsApi::class, ExperimentalCoroutinesApi::class)
    override fun getPreferences(): Flow<UserPreferences> {
        val basicFlow = combine(
            settings.getStringFlow(KEY_VOICE_GENDER, VoiceGender.MALE.name),
            settings.getFloatFlow(KEY_PLAYBACK_SPEED, 1f),
            settings.getIntFlow(KEY_FONT_SIZE, 16),
            settings.getBooleanFlow(KEY_DARK_MODE, false),
            settings.getStringFlow(KEY_LANGUAGE, DEFAULT_LANGUAGE)
        ) { gender, speed, fontSize, darkMode, language ->
            listOf(gender, speed.toString(), fontSize.toString(), darkMode.toString(), language)
        }

        val engineTypeFlow = settings.getStringFlow(KEY_ENGINE_TYPE, defaultEngine.name)

        val savedVoiceFlow = settings.getStringFlow(KEY_LANGUAGE, DEFAULT_LANGUAGE)
            .flatMapLatest { language ->
                settings.getStringOrNullFlow(KEY_VOICE_PREFIX + language).map { language to it }
            }

        return combine(
            basicFlow,
            engineTypeFlow,
            savedVoiceFlow
        ) { basic, engineTypeName, (voiceLanguage, savedVoice) ->
            val gender = VoiceGender.valueOf(basic[0])
            val language = basic[4]
            val engineType = runCatching { TtsEngineType.valueOf(engineTypeName) }
                .getOrDefault(TtsEngineType.SYSTEM)
                .takeIf { it != TtsEngineType.SYSTEM || hasSystemTts } ?: TtsEngineType.PIPER
            val saved = VoiceChoice.decode(savedVoice.takeIf { voiceLanguage == language })
                ?.takeIf { it != VoiceChoice.System || hasSystemTts }

            UserPreferences(
                speechVoice = gender,
                speechSpeed = basic[1].toFloatOrNull()?.takeIf { !it.isNaN() } ?: 1f,
                fontSize = basic[2].toInt(),
                isDarkMode = basic[3].toBooleanStrictOrNull(),
                language = language,
                engineType = engineType,
                voice = VoiceChoice.resolve(language, saved, engineType, gender),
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

internal fun initialLanguage(
    isExistingUser: Boolean,
    engine: TtsEngineType,
    systemLanguage: String,
): String =
    if (isExistingUser && engine != TtsEngineType.SYSTEM) PreferencesRepositoryImpl.DEFAULT_LANGUAGE
    else systemLanguage