package com.nedmah.textlector.domain.repository

import com.nedmah.textlector.domain.model.document.Paragraph
import kotlinx.coroutines.flow.Flow

interface ParagraphRepository {

    fun getParagraphsByDocumentId(documentId: String): Flow<List<Paragraph>>
    suspend fun countParagraphs(documentId: String): Int
    suspend fun getParagraphText(documentId: String, index: Int): String?
    suspend fun getParagraphs(documentId: String, range: IntRange): List<Paragraph>
    suspend fun saveParagraphs(paragraphs: List<Paragraph>): Result<Unit>

}