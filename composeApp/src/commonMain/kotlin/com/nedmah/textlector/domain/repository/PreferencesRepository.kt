package com.nedmah.textlector.domain.repository

import com.nedmah.textlector.domain.model.preferences.ThemeMode
import com.nedmah.textlector.domain.model.preferences.UserPreferences
import com.nedmah.textlector.domain.model.voice.VoiceChoice
import kotlinx.coroutines.flow.Flow

interface PreferencesRepository {

    suspend fun setPlaybackSpeed(speed : Float)

    suspend fun setParagraphPause(pauseMs: Int)

    suspend fun setFollowText(enabled: Boolean)

    suspend fun setKeepScreenOn(enabled: Boolean)

    suspend fun setFontSize(size: Int)

    suspend fun setThemeMode(mode: ThemeMode)

    suspend fun setVoiceLanguage(language : String)

    suspend fun setVoiceForLanguage(language: String, voice: VoiceChoice)

    suspend fun incrementFinishedDocumentsCount(): Int

    suspend fun claimWelcomeDocument(): Boolean

    fun getPreferences(): Flow<UserPreferences>

}