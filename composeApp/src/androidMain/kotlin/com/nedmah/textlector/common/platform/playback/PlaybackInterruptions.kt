package com.nedmah.textlector.common.platform.playback

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import com.nedmah.textlector.common.playback.PlaybackController

/** Audio focus (calls, other players) and headphones unplugged. Works on main thread. */
internal class PlaybackInterruptions(
    private val context: Context,
    private val controller: PlaybackController
) {

    private val audioManager = context.getSystemService(AudioManager::class.java)
    private var hasFocus = false
    private var resumeOnFocusGain = false
    private var isNoisyReceiverRegistered = false

    private val focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
        )
        .setWillPauseWhenDucked(true)
        .setOnAudioFocusChangeListener(::onFocusChange, Handler(Looper.getMainLooper()))
        .build()

    private val noisyReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY) {
                resumeOnFocusGain = false
                controller.pause()
            }
        }
    }

    fun onPlayingChanged(isPlaying: Boolean) {
        if (isPlaying) {
            resumeOnFocusGain = false
            registerNoisyReceiver()
            if (!hasFocus) {
                hasFocus = audioManager.requestAudioFocus(focusRequest) ==
                        AudioManager.AUDIOFOCUS_REQUEST_GRANTED
                if (!hasFocus) controller.pause()
            }
        } else {
            unregisterNoisyReceiver()
            if (!resumeOnFocusGain) abandonFocus()
        }
    }

    fun release() {
        resumeOnFocusGain = false
        unregisterNoisyReceiver()
        abandonFocus()
    }

    private fun onFocusChange(change: Int) {
        when (change) {
            AudioManager.AUDIOFOCUS_GAIN -> {
                if (resumeOnFocusGain) {
                    resumeOnFocusGain = false
                    controller.play()
                }
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT,
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                if (controller.state.value.isPlaying) {
                    resumeOnFocusGain = true
                    controller.pause()
                }
            }
            AudioManager.AUDIOFOCUS_LOSS -> {
                resumeOnFocusGain = false
                controller.pause()
                abandonFocus()
            }
        }
    }

    private fun abandonFocus() {
        if (!hasFocus) return
        audioManager.abandonAudioFocusRequest(focusRequest)
        hasFocus = false
    }

    private fun registerNoisyReceiver() {
        if (isNoisyReceiverRegistered) return
        ContextCompat.registerReceiver(
            context,
            noisyReceiver,
            IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        isNoisyReceiverRegistered = true
    }

    private fun unregisterNoisyReceiver() {
        if (!isNoisyReceiverRegistered) return
        context.unregisterReceiver(noisyReceiver)
        isNoisyReceiverRegistered = false
    }
}