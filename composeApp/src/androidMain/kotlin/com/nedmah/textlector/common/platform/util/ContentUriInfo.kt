package com.nedmah.textlector.common.platform.util

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns

internal const val FB2_MIME = "application/x-fictionbook+xml"

// most providers don't know .fb2 and report it as application/octet-stream or xml, so the name wins
internal fun Context.resolveMimeType(uri: Uri, displayName: String?): String {
    val name = displayName?.lowercase().orEmpty()
    return when {
        name.endsWith(".fb2") || name.endsWith(".fb2.zip") -> FB2_MIME
        name.endsWith(".epub") -> "application/epub+zip"
        name.endsWith(".pdf") -> "application/pdf"
        name.endsWith(".txt") -> "text/plain"
        else -> contentResolver.getType(uri).orEmpty()
    }
}

internal fun Context.displayName(uri: Uri): String? = runCatching {
    contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
        ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
}.getOrNull()