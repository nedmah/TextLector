package com.nedmah.textlector.common.platform.tts.engine

/** Generates audio first and plays it separately, so the next paragraph can be prepared in advance. */
interface NeuralTtsEngine : TtsEngine {
    suspend fun generate(text: String, speed: Float): ByteArray
    suspend fun playAudio(audio: ByteArray)
}