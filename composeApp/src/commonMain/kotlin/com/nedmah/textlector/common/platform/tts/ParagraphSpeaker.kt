package com.nedmah.textlector.common.platform.tts

import com.nedmah.textlector.domain.model.document.Paragraph
import com.nedmah.textlector.domain.model.voice.VoiceRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlin.experimental.ExperimentalObjCRefinement
import kotlin.native.HiddenFromObjC

/** Reads paragraphs of a document aloud and picks the engine for the selected voice. */
interface ParagraphSpeaker {

    val engineChanged: Flow<Unit>

    suspend fun availableLanguages(): Set<String>

    fun setPlaylist(paragraphs: List<Paragraph>)
    suspend fun speak(index: Int, speed: Float)

    fun stop()
    fun stopPlayback()// stops the sound but keeps pregenerated audio
    fun shutdown()
}