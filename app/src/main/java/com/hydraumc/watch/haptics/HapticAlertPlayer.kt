// =============================================================================
// HYDRA-UMC-WATCH - Wear OS haptic-alert playback service
// Copyright (C) 2026 JuanenRac (Electro Hobby 3D) <electrohobby3d@gmail.com>
// GPL-3.0 - see LICENSE
// =============================================================================
package com.hydraumc.watch.haptics

import android.content.Context
import android.media.AudioAttributes
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Plays the already-tested severity waveforms through the watch's real
 * vibration hardware. Calling this is harmless on a device without a
 * vibrator: the request is ignored. The caller decides when an alert is
 * legitimate; this class never creates an E-STOP or sends a robot command.
 */
class HapticAlertPlayer(context: Context) {
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        context.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun play(severity: AlertSeverity) {
        val target = vibrator ?: return
        if (!target.hasVibrator()) return
        val waveform = patternFor(severity)
        // A vibration that does not say what it is for is ignored while the app is not in view (Android 10 on).
        val usage = if (severity == AlertSeverity.CRITICAL) AudioAttributes.USAGE_ALARM else AudioAttributes.USAGE_NOTIFICATION
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            target.vibrate(
                VibrationEffect.createWaveform(waveform, -1),
                VibrationAttributes.createForUsage(if (severity == AlertSeverity.CRITICAL) VibrationAttributes.USAGE_ALARM else VibrationAttributes.USAGE_NOTIFICATION),
            )
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            @Suppress("DEPRECATION")
            target.vibrate(VibrationEffect.createWaveform(waveform, -1), AudioAttributes.Builder().setUsage(usage).build())
        } else {
            @Suppress("DEPRECATION")
            target.vibrate(waveform, -1)
        }
    }

    fun cancel() {
        vibrator?.cancel()
    }
}
