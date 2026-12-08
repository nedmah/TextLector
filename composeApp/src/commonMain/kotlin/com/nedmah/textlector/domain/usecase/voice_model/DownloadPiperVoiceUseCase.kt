package com.nedmah.textlector.domain.usecase.voice_model

import com.nedmah.textlector.domain.model.DownloadState
import com.nedmah.textlector.domain.model.PiperVoices
import com.nedmah.textlector.domain.repository.PiperVoiceRepository
import kotlinx.coroutines.flow.Flow

class DownloadPiperVoiceUseCase(
    private val repository: PiperVoiceRepository
) {
    operator fun invoke(id: String): Flow<DownloadState> =
        repository.downloadModel(PiperVoices.getById(id))
}