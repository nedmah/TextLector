package com.nedmah.textlector.common.platform.update

import android.app.Activity
import android.content.Context
import com.google.android.gms.tasks.Task
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import com.google.android.play.core.ktx.requestAppUpdateInfo
import com.google.android.play.core.ktx.requestCompleteUpdate
import com.russhwolf.settings.ObservableSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class StoreAppUpdater(
    context: Context,
    settings: ObservableSettings,
) : AndroidAppUpdater {

    private val manager = AppUpdateManagerFactory.create(context)
    private val declines = UpdateDeclines(settings)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _updateReady = MutableStateFlow(false)
    override val updateReady: StateFlow<Boolean> = _updateReady.asStateFlow()

    init {
        // app-lifetime single: the listener never needs to be unregistered
        manager.registerListener { state ->
            if (state.installStatus() == InstallStatus.DOWNLOADED) _updateReady.value = true
        }
    }

    override fun checkForUpdate(activity: Activity) {
        scope.launch {
            runStoreCall("Play update check") {
                val info = manager.requestAppUpdateInfo()
                when {
                    // downloaded earlier but not installed yet
                    info.installStatus() == InstallStatus.DOWNLOADED -> _updateReady.value = true
                    info.canOfferFlexibleUpdate() && !declines.recently() -> offerUpdate(info, activity)
                }
            }
        }
    }

    override fun completeUpdate() {
        scope.launch {
            runStoreCall("Play update install") { manager.requestCompleteUpdate() }
        }
    }

    private suspend fun offerUpdate(info: AppUpdateInfo, activity: Activity) {
        // the activity may be gone while the info was loading (rotation, back)
        if (activity.isFinishing || activity.isDestroyed) return
        val options = AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build()
        val resultCode = manager.startUpdateFlow(info, activity, options).awaitResult()
        if (resultCode == Activity.RESULT_CANCELED) declines.remember()
    }

    private fun AppUpdateInfo.canOfferFlexibleUpdate(): Boolean =
        updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)
}

private suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { result -> if (cont.isActive) cont.resume(result) }
    addOnFailureListener { error -> if (cont.isActive) cont.resumeWithException(error) }
}