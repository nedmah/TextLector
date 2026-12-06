package com.nedmah.textlector.domain.model

data class VoiceRequest(
    val language: String,
    val piperModel: VoiceModel?,
    val supertonicStyle: String,
) {
    val supertonicLanguage: String
        get() = language.takeIf { it in SupertonicModel.languages } ?: "en"

    val supertonicSpeakerId: Int
        get() = SupertonicModel.speakerId(supertonicStyle)
}