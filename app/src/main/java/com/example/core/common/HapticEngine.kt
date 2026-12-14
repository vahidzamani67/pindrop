package com.example.core.common

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.domain.model.VibrationStrength

class HapticEngine(context: Context) {

    private val vibrator: Vibrator? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }.getOrNull()

    private var enabled: Boolean = true
    private var strength: VibrationStrength = VibrationStrength.MEDIUM

    fun updatePreferences(enabled: Boolean, strength: VibrationStrength) {
        this.enabled = enabled
        this.strength = strength
    }

    fun tickLaunch() {
        vibrateOneShot(durationMs = 10L, baseAmplitude = 90)
    }

    fun pulseAttach() {
        vibrateOneShot(durationMs = 18L, baseAmplitude = 165)
    }

    fun pulseCollision() {
        val vib = vibrator ?: return
        if (!enabled || !vib.hasVibrator()) return
        val amp = (240 * strength.scale).toInt().coerceIn(1, 255)
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val timings = longArrayOf(0L, 45L, 45L, 80L)
                val amplitudes = intArrayOf(0, amp, 0, amp)
                vib.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(longArrayOf(0L, 45L, 45L, 80L), -1)
            }
        }
    }

    fun pulseLevelComplete() {
        val vib = vibrator ?: return
        if (!enabled || !vib.hasVibrator()) return
        val amp = (150 * strength.scale).toInt().coerceIn(1, 255)
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val timings = longArrayOf(0L, 18L, 55L, 26L)
                val amplitudes = intArrayOf(0, amp, 0, (amp * 1.2f).toInt().coerceAtMost(255))
                vib.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(longArrayOf(0L, 18L, 55L, 26L), -1)
            }
        }
    }

    private fun vibrateOneShot(durationMs: Long, baseAmplitude: Int) {
        val vib = vibrator ?: return
        if (!enabled || !vib.hasVibrator()) return
        val amplitude = (baseAmplitude * strength.scale).toInt().coerceIn(1, 255)
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(durationMs)
            }
        }
    }
}
