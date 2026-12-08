package com.nedmah.textlector.domain.repository

import com.nedmah.textlector.domain.model.DownloadState
import kotlinx.coroutines.flow.Flow

interface OcrDataRepository {

    fun getState(): Flow<DownloadState>
    suspend fun download() : Flow<DownloadState>
    suspend fun delete()
    fun isReady(): Boolean
}