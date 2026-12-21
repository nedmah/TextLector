package com.nedmah.textlector.domain.model.voice

import com.nedmah.textlector.domain.model.voice.SupertonicModel

data class VoiceRequest(
    val language: String,
    val piperVoice: PiperVoice?,
    val supertonicStyle: String,
) {
    val supertonicLanguage: String
        get() = language.takeIf { it in SupertonicModel.languages } ?: "en"

    val supertonicSpeakerId: Int
        get() = SupertonicModel.speakerId(supertonicStyle)
}