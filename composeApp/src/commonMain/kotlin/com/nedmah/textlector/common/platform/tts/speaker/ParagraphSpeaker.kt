package com.nedmah.textlector.common.platform.tts.speaker

import com.nedmah.textlector.domain.model.document.Paragraph
import kotlinx.coroutines.flow.Flow

/** Reads paragraphs of a document aloud and picks the engine for the selected voice. */
interface ParagraphSpeaker {

    val engineChanged: Flow<Unit>

    suspend fun availableLanguages(): Set<String>

    fun setPlaylist(paragraphs: List<Paragraph>)
    suspend fun speak(index: Int, speed: Float)

    fun stop()
    fun stopPlayback()  // stops the sound but keeps pregenerated audio
    fun shutdown()
}