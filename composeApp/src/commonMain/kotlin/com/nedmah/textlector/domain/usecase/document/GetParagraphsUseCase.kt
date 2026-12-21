package com.nedmah.textlector.domain.usecase.document

import com.nedmah.textlector.domain.model.document.Paragraph
import com.nedmah.textlector.domain.repository.ParagraphRepository
import kotlinx.coroutines.flow.Flow

class GetParagraphsUseCase(
    private val repository: ParagraphRepository
) {
    operator fun invoke(documentId: String): Flow<List<Paragraph>> =
        repository.getParagraphsByDocumentId(documentId)
}