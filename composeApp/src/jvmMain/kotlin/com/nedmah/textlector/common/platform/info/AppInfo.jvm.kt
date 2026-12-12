package com.nedmah.textlector.common.platform.info

import com.nedmah.textlector.domain.model.AppInfo
import com.nedmah.textlector.domain.model.RateTarget

internal fun desktopAppInfo() = AppInfo(
    versionName = System.getProperty("jpackage.app-version") ?: "dev",
    buildNumber = "",
    device = "${System.getProperty("os.name")} ${System.getProperty("os.version")}",
    rateTarget = RateTarget.GitHubStar,
)