package com.nedmah.textlector.domain.usecase.importing

import com.nedmah.textlector.domain.model.document.ProcessedDocument
import com.nedmah.textlector.domain.model.document.SourceType
import com.nedmah.textlector.domain.repository.WebPageRepository

class ImportFromUrlUseCase(
    private val webPageRepository: WebPageRepository,
    private val inputTextManuallyUseCase: InputTextManuallyUseCase,
) {
    suspend operator fun invoke(url: String): Result<ProcessedDocument> =
        webPageRepository.fetch(url).mapCatching { page ->
            inputTextManuallyUseCase(
                title = page.title,
                text = page.text,
                sourceType = SourceType.Url(url),
            ).getOrThrow()
        }
}