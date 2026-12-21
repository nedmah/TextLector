package com.nedmah.textlector.ui.presentation.library

import com.nedmah.textlector.domain.model.document.Document
import com.nedmah.textlector.domain.model.document.DocumentSortOrder

data class LibraryState(
    val favoriteDocs : List<Document> = emptyList(),
    val recentDocs : List<Document> = emptyList(),
    val pendingDeleteDocumentId: String? = null,
    val documentToRename: Document? = null,
    val sortOrder: DocumentSortOrder = DocumentSortOrder.LAST_OPENED,
    val isLoading: Boolean = true,
    val error: String? = null
)
