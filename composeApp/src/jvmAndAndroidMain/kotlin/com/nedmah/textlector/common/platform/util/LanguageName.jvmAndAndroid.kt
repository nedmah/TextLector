package com.nedmah.textlector.common.platform.util

import java.util.Locale

internal actual fun platformLanguageName(code: String, inLanguage: String): String? =
    Locale.forLanguageTag(code).getDisplayLanguage(Locale.forLanguageTag(inLanguage))