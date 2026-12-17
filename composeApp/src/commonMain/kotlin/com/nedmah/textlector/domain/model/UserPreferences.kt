package com.nedmah.textlector.domain.model

import com.nedmah.textlector.data.repository.PreferenceDefaults

data class UserPreferences(
    val speechSpeed: Float = PreferenceDefaults.PLAYBACK_SPEED, // 0.5f..2f
    val fontSize: Int = PreferenceDefaults.FONT_SIZE,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val language: String = PreferenceDefaults.LANGUAGE,
    val voice: VoiceChoice = VoiceChoice.System,
    val preferredGender: VoiceGender = VoiceGender.MALE, // last voice gender user chose
    val paragraphPauseMs: Int = PreferenceDefaults.PARAGRAPH_PAUSE_MS,
    val followText: Boolean = PreferenceDefaults.FOLLOW_TEXT,
    val keepScreenOn: Boolean = PreferenceDefaults.KEEP_SCREEN_ON,
) {
    fun voiceRequest(): VoiceRequest = VoiceRequest(
        language = language,
        piperVoice = (voice as? VoiceChoice.Piper)?.let { PiperVoices.findById(it.modelId) }
            ?: PiperVoices.resolve(language, preferredGender),
        supertonicStyle = (voice as? VoiceChoice.Supertonic)?.style
            ?: SupertonicModel.defaultStyle(preferredGender),
    )

}