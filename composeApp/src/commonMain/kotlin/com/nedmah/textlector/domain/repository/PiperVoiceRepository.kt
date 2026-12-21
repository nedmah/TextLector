package com.nedmah.textlector.domain.repository

import com.nedmah.textlector.domain.model.DownloadState
import com.nedmah.textlector.domain.model.voice.PiperModelPaths
import com.nedmah.textlector.domain.model.voice.PiperStorageUsage
import kotlinx.coroutines.flow.Flow

interface PiperVoiceRepository {

    fun getModelState(id: String): Flow<DownloadState>

    fun download(id: String)

    // null if not downloaded
    fun getModelPath(id: String): PiperModelPaths?

    // also removes the shared espeak-ng-data when no other voice needs it
    fun deleteModel(id: String)

    suspend fun storageUsage(): PiperStorageUsage

    fun isEspeakDataReady(): Boolean

}