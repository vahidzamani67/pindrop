package com.example.core.common

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class AudioEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var soundEnabled = true
    private var musicEnabled = true
    private var appInForeground = true
    private var musicJob: Job? = null

    private val sampleRate = 22050

    private val launchBuffer: ShortArray by lazy { synthesizeLaunch() }
    private val attachBuffer: ShortArray by lazy { synthesizeAttach() }
    private val collisionBuffer: ShortArray by lazy { synthesizeCollision() }
    private val completeBuffer: ShortArray by lazy { synthesizeLevelComplete() }
    private val ambientLoopBuffer: ShortArray by lazy { synthesizeAmbientLoop() }

    @Synchronized
    fun updatePreferences(soundEnabled: Boolean, musicEnabled: Boolean) {
        this.soundEnabled = soundEnabled
        this.musicEnabled = musicEnabled
        syncMusicPlayback()
    }

    @Synchronized
    fun setForegroundState(inForeground: Boolean) {
        appInForeground = inForeground
        syncMusicPlayback()
    }

    fun playLaunch() {
        if (!soundEnabled) return
        playOneShot(launchBuffer)
    }

    fun playAttach() {
        if (!soundEnabled) return
        playOneShot(attachBuffer)
    }

    fun playCollision() {
        if (!soundEnabled) return
        playOneShot(collisionBuffer)
    }

    fun playLevelComplete() {
        if (!soundEnabled) return
        playOneShot(completeBuffer)
    }

    @Synchronized
    private fun syncMusicPlayback() {
        val shouldPlay = musicEnabled && appInForeground
        if (shouldPlay && musicJob?.isActive != true) {
            musicJob = scope.launch {
                runAmbientMusicLoop()
            }
        } else if (!shouldPlay) {
            musicJob?.cancel()
            musicJob = null
        }
    }

    private fun playOneShot(samples: ShortArray) {
        scope.launch {
            var track: AudioTrack? = null
            try {
                val byteSize = samples.size * 2
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                ).coerceAtLeast(byteSize)

                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(maxOf(byteSize, minBuf))
                    .build()

                if (track.state == AudioTrack.STATE_INITIALIZED) {
                    track.write(samples, 0, samples.size)
                    track.play()
                    val durationMs = (samples.size * 1000L) / sampleRate + 60L
                    kotlinx.coroutines.delay(durationMs)
                }
            } catch (_: Throwable) {
                // Audio device unavailable (e.g. unit test environment).
            } finally {
                runCatching {
                    if (track?.playState == AudioTrack.PLAYSTATE_PLAYING) {
                        track.stop()
                    }
                    track?.release()
                }
            }
        }
    }

    private suspend fun runAmbientMusicLoop() {
        var track: AudioTrack? = null
        try {
            val byteSize = ambientLoopBuffer.size * 2
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            ).coerceAtLeast(byteSize)

            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(maxOf(byteSize, minBuf))
                .build()

            if (track.state == AudioTrack.STATE_INITIALIZED) {
                track.write(ambientLoopBuffer, 0, ambientLoopBuffer.size)
                track.setLoopPoints(0, ambientLoopBuffer.size, -1)
                track.play()
            }
            kotlinx.coroutines.awaitCancellation()
        } catch (_: Throwable) {
            // Audio device unavailable (e.g. unit test environment) or cancelled.
        } finally {
            runCatching {
                if (track?.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.stop()
                }
                track?.release()
            }
        }
    }

    private fun synthesizeLaunch(): ShortArray {
        val count = (sampleRate * 0.05).toInt()
        return ShortArray(count) { i ->
            val t = i.toDouble() / sampleRate
            val progress = i.toDouble() / count
            val freq = 380.0 + 260.0 * progress
            val env = sin(PI * progress) * 0.35
            (sin(2.0 * PI * freq * t) * env * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun synthesizeAttach(): ShortArray {
        val count = (sampleRate * 0.08).toInt()
        return ShortArray(count) { i ->
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 42.0) * 0.45
            val fundamental = sin(2.0 * PI * 784.0 * t)
            val overtone = 0.3 * sin(2.0 * PI * 1176.0 * t)
            ((fundamental + overtone) * env * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    private fun synthesizeCollision(): ShortArray {
        val count = (sampleRate * 0.22).toInt()
        return ShortArray(count) { i ->
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 14.0) * 0.5
            val low = sin(2.0 * PI * 138.0 * t) + 0.7 * sin(2.0 * PI * 147.0 * t)
            (low * env * Short.MAX_VALUE * 0.6).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    private fun synthesizeLevelComplete(): ShortArray {
        val notes = doubleArrayOf(523.25, 659.25, 783.99, 987.77) // C5 E5 G5 B5
        val noteDur = 0.095
        val totalSamples = (sampleRate * (notes.size * noteDur + 0.14)).toInt()
        val out = ShortArray(totalSamples)
        for (nIdx in notes.indices) {
            val startSample = (nIdx * noteDur * sampleRate).toInt()
            val len = (sampleRate * 0.22).toInt()
            val freq = notes[nIdx]
            for (j in 0 until len) {
                val idx = startSample + j
                if (idx >= totalSamples) break
                val t = j.toDouble() / sampleRate
                val env = (1.0 - exp(-t * 120.0)) * exp(-t * 14.0) * 0.32
                val sample = sin(2.0 * PI * freq * t) + 0.25 * sin(2.0 * PI * freq * 2.0 * t)
                val mixed = out[idx] + (sample * env * Short.MAX_VALUE).toInt()
                out[idx] = mixed.coerceIn(-32767, 32767).toShort()
            }
        }
        return out
    }

    private fun synthesizeAmbientLoop(): ShortArray {
        // 4.0-second seamless ambient drone in Cmaj9 pentatonic at gentle volume.
        val durationSec = 4.0
        val count = (sampleRate * durationSec).toInt()
        val freqs = doubleArrayOf(130.81, 196.00, 246.94, 329.63) // C3 G3 B3 E4 (integer-ish cycle approx)
        return ShortArray(count) { i ->
            val t = i.toDouble() / sampleRate
            // Smooth 0.25Hz breathing LFO aligned cleanly with 4.0s loop.
            val breath = 0.55 + 0.45 * sin(2.0 * PI * 0.25 * t)
            var sum = 0.0
            for (f in freqs) {
                // Snap frequency to exact integer cycles over 4.0s for click-free seamless looping.
                val cycles = kotlin.math.round(f * durationSec)
                val exactFreq = cycles / durationSec
                sum += sin(2.0 * PI * exactFreq * t)
            }
            val normalized = (sum / freqs.size) * breath * 0.09
            (normalized * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    fun release() {
        musicJob?.cancel()
        scope.cancel()
    }
}
