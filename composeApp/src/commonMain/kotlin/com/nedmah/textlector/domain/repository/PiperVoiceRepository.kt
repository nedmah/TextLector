package com.nedmah.textlector.domain.repository

import com.nedmah.textlector.domain.model.DownloadState
import com.nedmah.textlector.domain.model.PiperModelPaths
import com.nedmah.textlector.domain.model.PiperVoice
import kotlinx.coroutines.flow.Flow

interface PiperVoiceRepository {

    fun getModelState(id: String): Flow<DownloadState>

    fun downloadModel(model: PiperVoice): Flow<DownloadState>

    // null if not downloaded
    fun getModelPath(id: String): PiperModelPaths?

    suspend fun deleteModel(id: String): Result<Unit>

    fun isEspeakDataReady(): Boolean

}