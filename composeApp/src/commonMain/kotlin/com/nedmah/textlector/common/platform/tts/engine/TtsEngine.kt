package com.nedmah.textlector.common.platform.tts.engine

import com.nedmah.textlector.domain.model.voice.VoiceRequest

/** A single speech engine. The app talks to [com.nedmah.textlector.common.platform.tts.speaker.ParagraphSpeaker] instead. */
interface TtsEngine {
    suspend fun loadVoice(request: VoiceRequest)
    fun stop()
    fun shutdown()
}