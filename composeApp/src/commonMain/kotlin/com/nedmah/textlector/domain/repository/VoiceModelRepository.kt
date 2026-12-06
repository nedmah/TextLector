package com.nedmah.textlector.domain.repository

import com.nedmah.textlector.domain.model.ModelState
import com.nedmah.textlector.domain.model.PiperModelPaths
import com.nedmah.textlector.domain.model.PiperVoice
import kotlinx.coroutines.flow.Flow

interface VoiceModelRepository {

    fun getModelState(id: String): Flow<ModelState>

    fun downloadModel(model: PiperVoice): Flow<ModelState>

    // null if not downloaded
    fun getModelPath(id: String): PiperModelPaths?

    suspend fun deleteModel(id: String): Result<Unit>

    fun isEspeakDataReady(): Boolean

}