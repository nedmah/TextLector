package com.nedmah.textlector.domain.model

data class UserPreferences(
    val speechSpeed: Float,  // 0,5f - 2f
    val fontSize: Int,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val language: String,
    val voice: VoiceChoice,
    val preferredGender: VoiceGender = VoiceGender.MALE, // last voice gender user chose
    val paragraphPauseMs: Int = 0,
    val followText: Boolean = true,
    val keepScreenOn: Boolean = false,
) {
    fun voiceRequest(): VoiceRequest = VoiceRequest(
        language = language,
        piperVoice = (voice as? VoiceChoice.Piper)?.let { PiperVoices.findById(it.modelId) }
            ?: PiperVoices.resolve(language, preferredGender),
        supertonicStyle = (voice as? VoiceChoice.Supertonic)?.style
            ?: SupertonicModel.defaultStyle(preferredGender),
    )

}