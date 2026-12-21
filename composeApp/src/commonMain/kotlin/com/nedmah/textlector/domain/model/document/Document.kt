package com.nedmah.textlector.domain.model.document

data class ProcessedDocument(
    val document: Document,
    val paragraphs: List<Paragraph>
)

data class Document(
    val id: String,           // UUID
    val title: String,
    val sourceType: SourceType,
    val createdAt: Long,
    val isFavorite: Boolean,
    val wordCount: Int,
    val estimatedReadingMinutes: Int,
    val lastOpenedAt: Long,
    val totalParagraphs: Int,
    val lastParagraphIndex: Int // for progress
)

sealed class SourceType{
    data object Manual : SourceType()
    data object Txt : SourceType()
    data object Pdf : SourceType()

    data object Epub : SourceType()

    data object Fb2 : SourceType()
    data class Url(val url : String) : SourceType()
    data object Docx : SourceType() // v2
    data object Camera : SourceType() // v2
}

enum class DocumentSortOrder { LAST_OPENED, CREATED_AT}
