package com.nedmah.textlector.common.platform.update

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// in-app updates through the store the app was installed from
interface AppUpdater {
    val updateReady: StateFlow<Boolean>

    fun completeUpdate()
}

// ios and desktop
class NoAppUpdater : AppUpdater {
    override val updateReady: StateFlow<Boolean> = MutableStateFlow(false).asStateFlow()
    override fun completeUpdate() = Unit
}