package com.nedmah.textlector.domain.repository

import com.nedmah.textlector.domain.model.document.WebPage

interface WebPageRepository {
    suspend fun fetch(url: String): Result<WebPage>
}