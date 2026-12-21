package com.nedmah.textlector.domain.usecase.importing

import com.benasher44.uuid.uuid4
import com.nedmah.textlector.domain.model.document.Document
import com.nedmah.textlector.domain.model.document.Paragraph
import com.nedmah.textlector.domain.model.document.ProcessedDocument
import com.nedmah.textlector.domain.model.document.SourceType
import com.nedmah.textlector.domain.parser.TextSegmenter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class InputTextManuallyUseCase(
) {

    @OptIn(ExperimentalTime::class)
    suspend operator fun invoke(
        title: String,
        text: String,
        sourceType: SourceType = SourceType.Manual,
    ): Result<ProcessedDocument> =
        withContext(Dispatchers.IO) {
            runCatching {
                val segments = TextSegmenter.segment(text)
                val documentId = uuid4().toString()

                val document = Document(
                    id = documentId,
                    title = title,
                    sourceType = sourceType,
                    createdAt = Clock.System.now().toEpochMilliseconds(),
                    lastOpenedAt = Clock.System.now().toEpochMilliseconds(),
                    isFavorite = false,
                    wordCount = text.split(Regex("\\s+")).size,
                    estimatedReadingMinutes = text.split(Regex("\\s+")).size / 200,
                    totalParagraphs = segments.size,
                    lastParagraphIndex = 0
                )

                val paragraphs = segments.mapIndexed { index, paragraphText ->
                    Paragraph(
                        id = uuid4().toString(),
                        documentId = documentId,
                        index = index,
                        text = paragraphText.trim()
                    )
                }
                ProcessedDocument(document, paragraphs)
            }
        }
}