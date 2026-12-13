package com.nedmah.textlector.data.download

import com.nedmah.textlector.common.platform.logging.CrashReporter
import java.io.EOFException
import java.net.SocketException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

internal fun Throwable.isNetworkError(): Boolean = when (this) {
    is SocketTimeoutException,
    is SocketException,
    is UnknownHostException,
    is SSLException,
    is EOFException -> true
    else -> false
}

internal fun reportDownloadFailure(e: Throwable, message: String) {
    if (e.isNetworkError()) {
        CrashReporter.log("$message: ${e::class.simpleName}", tag = "Download")
    } else {
        CrashReporter.recordException(e, message)
    }
}