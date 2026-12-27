package com.nedmah.textlector.common.platform.update

import com.russhwolf.settings.ObservableSettings

private const val KEY_CHECKED_AT = "update_checked_at"
private const val CHECK_AGAIN_AFTER_MS = 24L * 60 * 60 * 1000

// store SDK can block the main thread, so dont call it on every start
internal class UpdateChecks(private val settings: ObservableSettings) {

    fun recently(): Boolean =
        System.currentTimeMillis() - settings.getLong(KEY_CHECKED_AT, 0L) < CHECK_AGAIN_AFTER_MS

    fun remember() = settings.putLong(KEY_CHECKED_AT, System.currentTimeMillis())

    fun forget() = settings.remove(KEY_CHECKED_AT)
}