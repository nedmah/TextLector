package com.nedmah.textlector.di

import com.nedmah.textlector.common.platform.ocr.OcrEngine
import com.nedmah.textlector.common.platform.tts.SystemTtsEngine
import com.nedmah.textlector.domain.model.DownloadState
import com.nedmah.textlector.domain.model.document.Paragraph
import com.nedmah.textlector.domain.model.voice.VoiceRequest
import com.nedmah.textlector.domain.repository.OcrDataRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf


private const val NOT_YET = "Not available on desktop yet"

internal class StubOcrDataRepository : OcrDataRepository {
    override fun getState(): Flow<DownloadState> = flowOf(DownloadState.NotDownloaded)
    override suspend fun download(): Flow<DownloadState> = flowOf(DownloadState.Error(NOT_YET))
    override suspend fun delete() = Unit
    override fun isReady(): Boolean = false
}

internal class StubOcrEngine : OcrEngine {
    override suspend fun recognize(imageUri: String): String =
        throw UnsupportedOperationException("OCR is not available on desktop")
}

internal class SilentTtsEngine : SystemTtsEngine {
    override suspend fun loadVoice(request: VoiceRequest) = Unit
    override suspend fun availableLanguages(): Set<String> = emptySet()
    override fun setPlaylist(paragraphs: List<Paragraph>) = Unit
    override suspend fun speak(index: Int, speed: Float) = Unit
    override fun stop() = Unit
    override fun shutdown() = Unit
}