package com.nedmah.textlector

import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.nedmah.textlector.common.platform.playback.PlaybackService
import com.nedmah.textlector.common.platform.share.IncomingShares
import com.nedmah.textlector.common.platform.share.toSharedContent
import com.nedmah.textlector.common.platform.update.AndroidAppUpdater
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {

    private var mediaControllerFuture: ListenableFuture<MediaController>? = null
    private val appUpdater: AndroidAppUpdater by inject()
    private val incomingShares: IncomingShares by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            App()
        }

        if (savedInstanceState == null) {
            appUpdater.checkForUpdate(this)
            receiveShare(intent)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        receiveShare(intent)
    }

    override fun onStart() {
        super.onStart()
        val token = SessionToken(this, ComponentName(this, PlaybackService::class.java))
        mediaControllerFuture = MediaController.Builder(this, token).buildAsync()
    }

    override fun onStop() {
        mediaControllerFuture?.let(MediaController::releaseFuture)
        mediaControllerFuture = null
        super.onStop()
    }

    private fun receiveShare(intent: Intent) {
        intent.toSharedContent(this)?.let(incomingShares::offer)
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}