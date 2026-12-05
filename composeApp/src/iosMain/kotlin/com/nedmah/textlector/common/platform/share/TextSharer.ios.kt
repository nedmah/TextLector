package com.nedmah.textlector.common.platform.share

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.popoverPresentationController

@Composable
actual fun rememberTextSharer(): ((String) -> Unit)? = remember { ::shareText }

private fun shareText(text: String) {
    var presenter = UIApplication.sharedApplication.keyWindow?.rootViewController ?: return
    while (true) {
        presenter = presenter.presentedViewController ?: break
    }
    val controller = UIActivityViewController(
        activityItems = listOf(text),
        applicationActivities = null
    )
    controller.popoverPresentationController?.sourceView = presenter.view
    presenter.presentViewController(controller, animated = true, completion = null)
}