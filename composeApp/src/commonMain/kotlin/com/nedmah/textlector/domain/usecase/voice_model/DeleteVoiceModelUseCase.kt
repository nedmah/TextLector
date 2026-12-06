package com.nedmah.textlector.domain.usecase.voice_model

import com.nedmah.textlector.domain.repository.VoiceModelRepository

class DeleteVoiceModelUseCase(
    private val repository: VoiceModelRepository
) {
    suspend operator fun invoke(id: String): Result<Unit> =
        repository.deleteModel(id)
}