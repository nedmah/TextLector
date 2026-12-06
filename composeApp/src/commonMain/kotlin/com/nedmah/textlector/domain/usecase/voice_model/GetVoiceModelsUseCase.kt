package com.nedmah.textlector.domain.usecase.voice_model

import com.nedmah.textlector.domain.model.ModelState
import com.nedmah.textlector.domain.model.PiperVoice
import com.nedmah.textlector.domain.model.PiperVoices
import com.nedmah.textlector.domain.repository.VoiceModelRepository
import kotlinx.coroutines.flow.Flow

class GetVoiceModelsUseCase(
    private val repository: VoiceModelRepository
) {

    operator fun invoke(): List<VoiceModelWithState> =
        PiperVoices.all.map { model ->
            VoiceModelWithState(
                model = model,
                state = repository.getModelState(model.id)
            )
        }

}

data class VoiceModelWithState(
    val model: PiperVoice,
    val state: Flow<ModelState>
)