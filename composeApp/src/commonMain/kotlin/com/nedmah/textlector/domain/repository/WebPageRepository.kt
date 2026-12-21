package com.nedmah.textlector.domain.repository

import com.nedmah.textlector.domain.model.WebPage

interface WebPageRepository {
    suspend fun fetch(url: String): Result<WebPage>
}