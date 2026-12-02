package com.example.engine

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.domain.model.SystemAudioState
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class SystemAudioController(private val context: Context) {

    private val audioManager: AudioManager? =
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    fun readCurrentState(): SystemAudioState {
        val am = audioManager ?: return SystemAudioState()
        val minVol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            runCatching { am.getStreamMinVolume(AudioManager.STREAM_MUSIC) }.getOrDefault(0)
        } else {
            0
        }
        val maxVol = runCatching { am.getStreamMaxVolume(AudioManager.STREAM_MUSIC) }
            .getOrDefault(15)
            .coerceAtLeast(minVol + 1)
        val curVol = runCatching { am.getStreamVolume(AudioManager.STREAM_MUSIC) }
            .getOrDefault(maxVol / 2)
            .coerceIn(minVol, maxVol)
        val ringer = runCatching { am.ringerMode }.getOrDefault(AudioManager.RINGER_MODE_NORMAL)
        val muted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            runCatching { am.isStreamMute(AudioManager.STREAM_MUSIC) }.getOrDefault(curVol <= minVol)
        } else {
            curVol <= minVol
        }
        return SystemAudioState(
            currentVolume = curVol,
            minVolume = minVol,
            maxVolume = maxVol,
            ringerMode = ringer,
            isMuted = muted || curVol <= minVol
        )
    }

    fun observeSystemAudio(): Flow<SystemAudioState> = callbackFlow {
        trySend(readCurrentState())

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                trySend(readCurrentState())
            }
        }
        val filter = IntentFilter().apply {
            addAction("android.media.VOLUME_CHANGED_ACTION")
            addAction(AudioManager.RINGER_MODE_CHANGED_ACTION)
        }
        runCatching {
            ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_EXPORTED)
        }

        awaitClose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    fun setVolumeStep(step: Int, showSystemUi: Boolean = true): SystemAudioState {
        val am = audioManager ?: return SystemAudioState()
        val state = readCurrentState()
        val target = step.coerceIn(state.minVolume, state.maxVolume)
        val flags = if (showSystemUi) AudioManager.FLAG_SHOW_UI else 0
        runCatching {
            am.setStreamVolume(AudioManager.STREAM_MUSIC, target, flags)
        }
        return readCurrentState()
    }

    fun adjustVolume(raise: Boolean, showSystemUi: Boolean = true): SystemAudioState {
        val am = audioManager ?: return SystemAudioState()
        val direction = if (raise) AudioManager.ADJUST_RAISE else AudioManager.ADJUST_LOWER
        val flags = if (showSystemUi) AudioManager.FLAG_SHOW_UI else 0
        runCatching {
            am.adjustStreamVolume(AudioManager.STREAM_MUSIC, direction, flags)
        }
        return readCurrentState()
    }

    fun toggleMute(showSystemUi: Boolean = true): SystemAudioState {
        val am = audioManager ?: return SystemAudioState()
        val state = readCurrentState()
        val flags = if (showSystemUi) AudioManager.FLAG_SHOW_UI else 0
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                val dir = if (state.isMuted) AudioManager.ADJUST_UNMUTE else AudioManager.ADJUST_MUTE
                am.adjustStreamVolume(AudioManager.STREAM_MUSIC, dir, flags)
                if (state.isMuted && readCurrentState().currentVolume <= state.minVolume) {
                    val fallbackVol = ((state.maxVolume - state.minVolume) / 2).coerceAtLeast(state.minVolume + 1)
                    am.setStreamVolume(AudioManager.STREAM_MUSIC, fallbackVol, flags)
                }
            } else {
                val nextVol = if (state.isMuted) ((state.maxVolume) / 2).coerceAtLeast(1) else state.minVolume
                am.setStreamVolume(AudioManager.STREAM_MUSIC, nextVol, flags)
            }
        }
        return readCurrentState()
    }

    companion object {
        fun shouldPlaySound(followSystemAudio: Boolean, state: SystemAudioState): Boolean {
            if (state.isMuted || state.currentVolume <= state.minVolume) return false
            if (followSystemAudio && state.ringerMode != AudioManager.RINGER_MODE_NORMAL) return false
            return true
        }

        fun createCountdownToneGenerator(): ToneGenerator? = runCatching {
            ToneGenerator(AudioManager.STREAM_MUSIC, 85)
        }.getOrNull()

        fun playCountdownTone(generator: ToneGenerator?, finalTick: Boolean) {
            runCatching {
                generator?.startTone(
                    if (finalTick) ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_PROP_BEEP,
                    110
                )
            }
        }
    }
}
