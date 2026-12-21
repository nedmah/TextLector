package com.nedmah.textlector.common.platform.update

import android.app.Activity

interface AndroidAppUpdater : AppUpdater {
    // once per cold start
    fun checkForUpdate(activity: Activity)
}