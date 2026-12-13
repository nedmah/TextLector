package com.nedmah.textlector.common.platform.logging

import com.google.firebase.crashlytics.FirebaseCrashlytics
import kotlin.coroutines.cancellation.CancellationException

actual object CrashReporter {

    actual fun log(message: String, tag: String) {
        val prefix = if (tag.isNotEmpty()) "[$tag] " else ""
        FirebaseCrashlytics.getInstance().log("$prefix$message")
    }

    actual fun recordException(e: Throwable, message: String) {
        if (e is CancellationException) return
        if (message.isNotEmpty()) {
            FirebaseCrashlytics.getInstance().log("[ERROR] $message")
        }
        FirebaseCrashlytics.getInstance().recordException(e)
    }

    actual fun setKey(key: String, value: String) {
        FirebaseCrashlytics.getInstance().setCustomKey(key, value)
    }
}