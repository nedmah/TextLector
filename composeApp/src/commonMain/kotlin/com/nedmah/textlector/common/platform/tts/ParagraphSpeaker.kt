package com.nedmah.textlector.common.platform.tts

import com.nedmah.textlector.domain.model.document.Paragraph
import com.nedmah.textlector.domain.model.voice.VoiceRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlin.experimental.ExperimentalObjCRefinement
import kotlin.native.HiddenFromObjC

/** Reads paragraphs of a document aloud and picks the engine for the selected voice. */
interface ParagraphSpeaker {

    @OptIn(ExperimentalObjCRefinement::class)
    @HiddenFromObjC
    val engineChanged: Flow<Unit> get() = emptyFlow()

    @OptIn(ExperimentalObjCRefinement::class)
    @HiddenFromObjC
    suspend fun availableLanguages(): Set<String> = emptySet()

    suspend fun loadVoice(request: VoiceRequest) {}
    fun setPlaylist(paragraphs: List<Paragraph>)
    suspend fun speak(index: Int, speed: Float)

    fun stop()
    @OptIn(ExperimentalObjCRefinement::class)
    @HiddenFromObjC
    fun stopPlayback() = stop() // stops the sound but keeps pregenerated audio

    fun shutdown()
}