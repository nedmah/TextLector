package com.nedmah.textlector.common.platform.info

import android.os.Build
import com.nedmah.textlector.BuildConfig
import com.nedmah.textlector.common.platform.review.storeRateTarget
import com.nedmah.textlector.domain.model.AppInfo

internal fun androidAppInfo() = AppInfo(
    versionName = BuildConfig.VERSION_NAME,
    buildNumber = BuildConfig.VERSION_CODE.toString(),
    device = "Android ${Build.VERSION.RELEASE}, ${Build.MODEL}",
    rateTarget = storeRateTarget,
)