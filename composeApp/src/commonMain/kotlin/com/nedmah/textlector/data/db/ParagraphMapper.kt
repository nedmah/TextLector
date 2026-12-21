package com.nedmah.textlector.data.db

import com.nedmah.textlector.db.Paragraph

fun Paragraph.toDomain() : com.nedmah.textlector.domain.model.document.Paragraph =
    com.nedmah.textlector.domain.model.document.Paragraph(
        id = id,
        documentId = document_id,
        index = index_in_doc.toInt(),
        text = text
    )