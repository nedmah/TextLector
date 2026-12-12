package com.nedmah.textlector.domain.usecase.importing

import com.nedmah.textlector.domain.model.DownloadState
import com.nedmah.textlector.domain.repository.OcrDataRepository
import kotlinx.coroutines.flow.Flow

class DownloadOcrDataUseCase(
    private val repository: OcrDataRepository
) {
    suspend operator fun invoke(): Flow<DownloadState> = repository.download()
}