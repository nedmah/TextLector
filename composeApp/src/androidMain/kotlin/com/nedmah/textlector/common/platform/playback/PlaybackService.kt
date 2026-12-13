package com.nedmah.textlector.common.platform.playback

import android.app.PendingIntent
import android.content.Intent
import android.os.Bundle
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.CommandButton
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionError
import androidx.media3.session.SessionResult
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.nedmah.textlector.R
import com.nedmah.textlector.common.playback.PlaybackController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import org.koin.android.ext.android.inject

@OptIn(UnstableApi::class)
class PlaybackService : MediaSessionService() {

    private companion object {
        const val ACTION_PREVIOUS_PARAGRAPH = "com.nedmah.textlector.PREVIOUS_PARAGRAPH"
        const val ACTION_NEXT_PARAGRAPH = "com.nedmah.textlector.NEXT_PARAGRAPH"
        val PREVIOUS_PARAGRAPH = SessionCommand(ACTION_PREVIOUS_PARAGRAPH, Bundle.EMPTY)
        val NEXT_PARAGRAPH = SessionCommand(ACTION_NEXT_PARAGRAPH, Bundle.EMPTY)
    }

    private val controller: PlaybackController by inject()
    private var mediaSession: MediaSession? = null

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var wakeLock: PlaybackWakeLock
    private lateinit var interruptions: PlaybackInterruptions

    override fun onCreate() {
        super.onCreate()
        mediaSession = MediaSession.Builder(this, LectorPlayer(controller))
            .setCallback(ParagraphNavigationCallback(controller))
            .setMediaButtonPreferences(paragraphButtons())
            .apply { sessionActivity()?.let(::setSessionActivity) }
            .build()

        wakeLock = PlaybackWakeLock(this)
        interruptions = PlaybackInterruptions(this, controller)
        controller.state
            .onEach { wakeLock.update(it.isPlaying) }
            .launchIn(serviceScope)
        controller.state
            .map { it.isPlaying }
            .distinctUntilChanged()
            .onEach(interruptions::onPlayingChanged)
            .launchIn(serviceScope)
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        wakeLock.release()
        interruptions.release()
        mediaSession?.run {
            player.release()
            release()
        }
        mediaSession = null
        super.onDestroy()
    }

    private fun paragraphButtons(): List<CommandButton> = listOf(
        CommandButton.Builder(CommandButton.ICON_PREVIOUS)
            .setDisplayName(getString(R.string.notification_previous_paragraph))
            .setSessionCommand(PREVIOUS_PARAGRAPH)
            .setSlots(CommandButton.SLOT_BACK)
            .build(),
        CommandButton.Builder(CommandButton.ICON_NEXT)
            .setDisplayName(getString(R.string.notification_next_paragraph))
            .setSessionCommand(NEXT_PARAGRAPH)
            .setSlots(CommandButton.SLOT_FORWARD)
            .build()
    )

    private fun sessionActivity(): PendingIntent? {
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName) ?: return null
        return PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private class ParagraphNavigationCallback(
        private val playback: PlaybackController
    ) : MediaSession.Callback {

        override fun onConnect(
            session: MediaSession,
            controller: MediaSession.ControllerInfo
        ): MediaSession.ConnectionResult =
            MediaSession.ConnectionResult.AcceptedResultBuilder(session)
                .setAvailableSessionCommands(
                    MediaSession.ConnectionResult.DEFAULT_SESSION_COMMANDS.buildUpon()
                        .add(PREVIOUS_PARAGRAPH)
                        .add(NEXT_PARAGRAPH)
                        .build()
                )
                .build()

        override fun onCustomCommand(
            session: MediaSession,
            controller: MediaSession.ControllerInfo,
            customCommand: SessionCommand,
            args: Bundle
        ): ListenableFuture<SessionResult> {
            when (customCommand.customAction) {
                ACTION_PREVIOUS_PARAGRAPH -> playback.previous()
                ACTION_NEXT_PARAGRAPH -> playback.next()
                else -> return Futures.immediateFuture(SessionResult(SessionError.ERROR_NOT_SUPPORTED))
            }
            return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
        }
    }

}