package com.nedmah.textlector.domain.model

data class UserPreferences(
    val speechSpeed: Float,  // 0,5f - 2f
    val speechVoice: VoiceGender,
    val fontSize: Int,
    val isDarkMode: Boolean?,
    val language: String,
    val engineType: TtsEngineType = TtsEngineType.SYSTEM,
    val voice: VoiceChoice = VoiceChoice.resolve(language, null, engineType, speechVoice),
) {
    fun resolveVoiceId(): String =
        (voice as? VoiceChoice.Piper)?.modelId ?: PiperVoices.resolve(language, speechVoice).id

    fun voiceRequest(): VoiceRequest = VoiceRequest(
        language = language,
        piperVoice = PiperVoices.findById(resolveVoiceId()),
        supertonicStyle = (voice as? VoiceChoice.Supertonic)?.style
            ?: SupertonicModel.defaultStyle(speechVoice),
    )

    val useSherpaEngine get() = engineType == TtsEngineType.PIPER
    val useSupertonicEngine get() = engineType == TtsEngineType.SUPERTONIC
}