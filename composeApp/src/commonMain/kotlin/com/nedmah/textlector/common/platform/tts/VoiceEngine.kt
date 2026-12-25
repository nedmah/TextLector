package com.nedmah.textlector.common.platform.tts

import com.nedmah.textlector.domain.model.voice.VoiceRequest

/** A single engine behind [ParagraphSpeakerImpl]. Knows nothing about documents and paragraphs. */
interface VoiceEngine {
    suspend fun loadVoice(request: VoiceRequest)
    fun stop()
    fun shutdown()
}