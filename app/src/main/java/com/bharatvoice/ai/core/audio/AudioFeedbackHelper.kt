package com.bharatvoice.ai.core.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

interface HapticAndAudioController {
    fun requestVoiceAudioFocus()
    fun abandonVoiceAudioFocus()
    fun vibrateGentleConfirm()
    fun vibrateFraudAlert()
    fun stopVibration()
}

class AndroidAudioFeedbackHelper(
    private val context: Context
) : HapticAndAudioController {

    private val audioManager: AudioManager? =
        runCatching { context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager }.getOrNull()

    private val vibrator: Vibrator? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }.getOrNull()

    private var focusRequest: AudioFocusRequest? = null

    override fun requestVoiceAudioFocus() {
        val manager = audioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
                val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                    .setAudioAttributes(attrs)
                    .build()
                focusRequest = req
                manager.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                manager.requestAudioFocus(
                    null,
                    AudioManager.STREAM_MUSIC,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
                )
            }
        }
    }

    override fun abandonVoiceAudioFocus() {
        val manager = audioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                focusRequest?.let { manager.abandonAudioFocusRequest(it) }
            } else {
                @Suppress("DEPRECATION")
                manager.abandonAudioFocus(null)
            }
        }
    }

    override fun vibrateGentleConfirm() {
        val vib = vibrator ?: return
        runCatching {
            if (!vib.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createOneShot(60L, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(60L)
            }
        }
    }

    override fun vibrateFraudAlert() {
        val vib = vibrator ?: return
        runCatching {
            if (!vib.hasVibrator()) return
            val pattern = longArrayOf(0L, 260L, 140L, 260L, 140L, 380L)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createWaveform(pattern, -1))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(pattern, -1)
            }
        }
    }

    override fun stopVibration() {
        runCatching { vibrator?.cancel() }
    }
}

class NoOpAudioFeedbackHelper : HapticAndAudioController {
    var fraudAlertTriggeredCount = 0
        private set
    var stopVibrationCount = 0
        private set

    override fun requestVoiceAudioFocus() = Unit
    override fun abandonVoiceAudioFocus() = Unit
    override fun vibrateGentleConfirm() = Unit
    override fun vibrateFraudAlert() {
        fraudAlertTriggeredCount++
    }

    override fun stopVibration() {
        stopVibrationCount++
    }
}
