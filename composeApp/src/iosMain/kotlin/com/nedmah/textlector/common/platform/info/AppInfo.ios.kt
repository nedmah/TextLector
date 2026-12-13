package com.nedmah.textlector.common.platform.info

import com.nedmah.textlector.domain.model.AppInfo
import platform.Foundation.NSBundle
import platform.UIKit.UIDevice

internal fun iosAppInfo(): AppInfo {
    val bundle = NSBundle.mainBundle
    val device = UIDevice.currentDevice
    return AppInfo(
        versionName = bundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String ?: "",
        buildNumber = bundle.objectForInfoDictionaryKey("CFBundleVersion") as? String ?: "",
        device = "${device.systemName} ${device.systemVersion}, ${device.model}",
        rateTarget = null, // not on the App Store yet
    )
}