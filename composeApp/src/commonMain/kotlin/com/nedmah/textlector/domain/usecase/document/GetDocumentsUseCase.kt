package com.nedmah.textlector.domain.usecase.document

import com.nedmah.textlector.domain.model.document.Document
import com.nedmah.textlector.domain.repository.DocumentRepository
import kotlinx.coroutines.flow.Flow

class GetDocumentsUseCase(
    private val repository: DocumentRepository
) {
    operator fun invoke(): Flow<List<Document>> =
        repository.getAllDocuments()
}