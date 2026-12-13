package com.nedmah.textlector.common.platform.util

internal expect fun platformLanguageName(code: String, inLanguage: String): String?

fun languageName(code: String, inLanguage: String = code): String =
    platformLanguageName(code, inLanguage)
        ?.takeIf { it.isNotBlank() && !it.equals(code, ignoreCase = true) }
        ?.replaceFirstChar { it.titlecase() }
        ?: code