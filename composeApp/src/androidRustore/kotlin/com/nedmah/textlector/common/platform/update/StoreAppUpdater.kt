package com.nedmah.textlector.common.platform.update

import android.app.Activity
import android.content.Context
import com.nedmah.textlector.common.platform.review.awaitResult
import com.russhwolf.settings.ObservableSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.rustore.sdk.appupdate.manager.factory.RuStoreAppUpdateManagerFactory
import ru.rustore.sdk.appupdate.model.AppUpdateInfo
import ru.rustore.sdk.appupdate.model.AppUpdateOptions
import ru.rustore.sdk.appupdate.model.AppUpdateType
import ru.rustore.sdk.appupdate.model.InstallStatus
import ru.rustore.sdk.appupdate.model.UpdateAvailability


// downloads in the background, offer a restart
class StoreAppUpdater(
    context: Context,
    private val settings: ObservableSettings,
) : AndroidAppUpdater {

    private val manager = RuStoreAppUpdateManagerFactory.create(context)
    private val declines = UpdateDeclines(settings)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _updateReady = MutableStateFlow(false)
    override val updateReady: StateFlow<Boolean> = _updateReady.asStateFlow()

    init {
        // app-lifetime single: the listener never needs to be unregistered
        manager.registerListener { state ->
            if (state.installStatus == InstallStatus.DOWNLOADED) _updateReady.value = true
        }
    }

    override fun checkForUpdate(activity: Activity) {
        scope.launch {
            runStoreCall("RuStore update check") {
                val info = manager.getAppUpdateInfo().awaitResult()
                when {
                    // downloaded earlier but not installed yet
                    info.installStatus == InstallStatus.DOWNLOADED -> _updateReady.value = true
                    info.updateAvailability == UpdateAvailability.UPDATE_AVAILABLE && !declines.recently() ->
                        offerUpdate(info)
                }
            }
        }
    }

    override fun completeUpdate() {
        scope.launch {
            runStoreCall("RuStore update install") {
                val options =
                    AppUpdateOptions.Builder().appUpdateType(AppUpdateType.FLEXIBLE).build()
                manager.completeUpdate(options).awaitResult()
            }
        }
    }

    private suspend fun offerUpdate(info: AppUpdateInfo) {
        val resultCode =
            manager.startUpdateFlow(info, AppUpdateOptions.Builder().build()).awaitResult()
        if (resultCode == Activity.RESULT_CANCELED) declines.remember()
    }

}