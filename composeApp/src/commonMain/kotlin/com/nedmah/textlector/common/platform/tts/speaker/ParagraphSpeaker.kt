package com.nedmah.textlector.common.platform.tts.speaker

import kotlinx.coroutines.flow.Flow

/** Reads paragraphs of a document aloud and picks the engine for the selected voice. */
interface ParagraphSpeaker {

    val engineChanged: Flow<Unit>

    suspend fun availableLanguages(): Set<String>

    /** Also drops the audio prepared for the previous document */
    fun setDocument(documentId: String)
    suspend fun speak(index: Int, speed: Float)

    fun stop()
    /** Stops the sound but keeps pregenerated audio */
    fun stopPlayback()
    fun shutdown()
}