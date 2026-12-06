package com.nedmah.textlector.domain.repository

import com.nedmah.textlector.domain.model.ModelState
import com.nedmah.textlector.domain.model.PiperModelPath
import com.nedmah.textlector.domain.model.VoiceModel
import kotlinx.coroutines.flow.Flow

interface VoiceModelRepository {

    fun getModelState(id: String): Flow<ModelState>

    fun downloadModel(model: VoiceModel): Flow<ModelState>

    // null if not downloaded
    fun getModelPath(id: String): PiperModelPath?

    suspend fun deleteModel(id: String): Result<Unit>

    fun isEspeakDataReady(): Boolean

}