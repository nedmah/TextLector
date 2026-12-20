package com.nedmah.textlector.common.platform.share

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.IntentCompat
import com.nedmah.textlector.common.platform.util.displayName
import com.nedmah.textlector.common.platform.util.resolveMimeType

/** "Share" (ACTION_SEND) and "Open with" (ACTION_VIEW) */
internal fun Intent.toSharedContent(context: Context): SharedContent? = when (action) {
    Intent.ACTION_SEND -> streamUri()?.let(context::sharedFile)
        ?: getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()?.let(SharedContent::fromSharedText)
    Intent.ACTION_VIEW -> data?.let(context::sharedFile)
    else -> null
}

private fun Intent.streamUri(): Uri? =
    IntentCompat.getParcelableExtra(this, Intent.EXTRA_STREAM, Uri::class.java)

private fun Context.sharedFile(uri: Uri): SharedContent.File {
    val name = displayName(uri)
    return SharedContent.File(uri = uri.toString(), mimeType = resolveMimeType(uri, name), fileName = name)
}