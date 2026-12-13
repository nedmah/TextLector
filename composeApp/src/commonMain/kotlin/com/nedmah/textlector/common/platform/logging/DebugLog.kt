package com.nedmah.textlector.common.platform.logging

import com.nedmah.textlector.common.platform.util.isDebug

// release logs go through CrashReporter
fun debugLog(tag: String, message: String) {
    if (isDebug) println("[$tag] $message")
}