package com.nedmah.textlector.domain.usecase.document

import com.nedmah.textlector.domain.repository.ParagraphRepository

class GetParagraphCountUseCase(
    private val repository: ParagraphRepository
) {
    suspend operator fun invoke(documentId: String): Int = repository.countParagraphs(documentId)
}