package com.nedmah.textlector.common.platform.tts

import com.nedmah.textlector.domain.model.voice.VoiceRequest

/** A single speech engine. The app talks to [ParagraphSpeaker] instead. */
interface TtsEngine {
    suspend fun loadVoice(request: VoiceRequest)
    fun stop()
    fun shutdown()
}