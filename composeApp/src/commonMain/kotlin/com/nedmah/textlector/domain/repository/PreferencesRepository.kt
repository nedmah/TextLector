package com.nedmah.textlector.domain.repository

import com.nedmah.textlector.domain.model.TtsEngineType
import com.nedmah.textlector.domain.model.UserPreferences
import com.nedmah.textlector.domain.model.VoiceChoice
import com.nedmah.textlector.domain.model.VoiceGender
import kotlinx.coroutines.flow.Flow

interface PreferencesRepository {

    suspend fun setVoiceProfile(type: VoiceGender)

    suspend fun setPlaybackSpeed(speed : Float)

    suspend fun setFontSize(size: Int)

    suspend fun setDarkMode(mode : Boolean)

    suspend fun setVoiceLanguage(language : String)

    suspend fun setVoiceForLanguage(language: String, voice: VoiceChoice)

    suspend fun setEngineType(type: TtsEngineType)

    suspend fun incrementFinishedDocumentsCount(): Int

    fun getPreferences(): Flow<UserPreferences>

}