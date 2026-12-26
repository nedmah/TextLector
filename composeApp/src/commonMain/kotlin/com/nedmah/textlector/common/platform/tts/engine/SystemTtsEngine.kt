package com.nedmah.textlector.common.platform.tts.engine

/** The voice built into the OS: speaks right away and doesn't give the audio back. */
interface SystemTtsEngine : TtsEngine {
    suspend fun availableLanguages(): Set<String>
    suspend fun speak(text: String, speed: Float)
}