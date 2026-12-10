package com.nedmah.textlector.domain.usecase.voice_model

import com.nedmah.textlector.domain.repository.PiperVoiceRepository

class DeletePiperVoiceUseCase(
    private val repository: PiperVoiceRepository
) {
    operator fun invoke(id: String) = repository.deleteModel(id)
}