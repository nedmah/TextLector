package com.nedmah.textlector.domain.model.document

import kotlin.experimental.ExperimentalObjCName
import kotlin.native.ObjCName

@OptIn(ExperimentalObjCName::class)
@ObjCName("LectorParagraph")
data class Paragraph(
    val id : String,
    val documentId : String,
    val index : Int,
    val text : String,
)