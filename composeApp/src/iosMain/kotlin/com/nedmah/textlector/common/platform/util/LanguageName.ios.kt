package com.nedmah.textlector.common.platform.util

import platform.Foundation.NSLocale
import platform.Foundation.localizedStringForLanguageCode

internal actual fun platformLanguageName(code: String, inLanguage: String): String? =
    NSLocale(localeIdentifier = inLanguage).localizedStringForLanguageCode(code)