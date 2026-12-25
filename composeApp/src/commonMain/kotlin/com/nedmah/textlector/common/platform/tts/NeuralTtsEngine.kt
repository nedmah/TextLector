package com.nedmah.textlector.common.platform.tts

import com.nedmah.textlector.domain.model.voice.VoiceRequest

interface NeuralTtsEngine : TtsEngine {
    override suspend fun loadVoice(request: VoiceRequest)
    suspend fun generate(text: String, speed: Float): ByteArray
    suspend fun playAudio(audio: ByteArray)
}