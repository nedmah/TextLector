package com.nedmah.textlector.domain.usecase.preferences

import com.nedmah.textlector.domain.model.preferences.ThemeMode
import com.nedmah.textlector.domain.model.voice.VoiceChoice
import com.nedmah.textlector.domain.repository.PreferencesRepository

class UpdatePreferencesUseCase(
    private val repository: PreferencesRepository
) {
    suspend fun setSpeed(speed: Float) = repository.setPlaybackSpeed(speed)
    suspend fun setParagraphPause(pauseMs: Int) = repository.setParagraphPause(pauseMs)
    suspend fun setFollowText(enabled: Boolean) = repository.setFollowText(enabled)
    suspend fun setKeepScreenOn(enabled: Boolean) = repository.setKeepScreenOn(enabled)
    suspend fun setFontSize(size: Int) = repository.setFontSize(size)
    suspend fun setThemeMode(mode: ThemeMode) = repository.setThemeMode(mode)
    suspend fun setLanguage(language: String) = repository.setVoiceLanguage(language)
    suspend fun setVoiceChoice(language: String, voice: VoiceChoice) =
        repository.setVoiceForLanguage(language, voice)
}