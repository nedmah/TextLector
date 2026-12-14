package com.nedmah.textlector.common.platform.update

import com.nedmah.textlector.common.platform.logging.CrashReporter
import com.russhwolf.settings.ObservableSettings
import kotlin.coroutines.cancellation.CancellationException

private const val KEY_DECLINED_AT = "update_declined_at"
private const val ASK_AGAIN_AFTER_MS = 3L * 24 * 60 * 60 * 1000

// user said not now
internal class UpdateDeclines(private val settings: ObservableSettings) {

    fun recently(): Boolean =
        System.currentTimeMillis() - settings.getLong(KEY_DECLINED_AT, 0L) < ASK_AGAIN_AFTER_MS

    fun remember() = settings.putLong(KEY_DECLINED_AT, System.currentTimeMillis())
}

// store app missing / outdated / not signed in / not installed from the store
internal suspend fun runStoreCall(description: String, block: suspend () -> Unit) {
    try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        CrashReporter.log("$description skipped: ${e::class.simpleName}", tag = "Update")
    }
}