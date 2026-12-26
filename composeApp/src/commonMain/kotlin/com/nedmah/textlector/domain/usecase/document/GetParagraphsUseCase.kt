package com.nedmah.textlector.domain.usecase.document

import com.nedmah.textlector.domain.model.document.Paragraph
import com.nedmah.textlector.domain.repository.ParagraphRepository
import kotlinx.coroutines.flow.Flow

class GetParagraphsUseCase(
    private val repository: ParagraphRepository
) {
    suspend operator fun invoke(documentId: String, range: IntRange): List<Paragraph> =
        repository.getParagraphs(documentId, range)
}