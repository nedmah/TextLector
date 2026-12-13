package com.nedmah.textlector.common.platform.util

import java.util.Locale

actual fun systemLanguageCode(): String =
    Locale.getDefault().toLanguageTag().substringBefore('-').ifEmpty { "en" }