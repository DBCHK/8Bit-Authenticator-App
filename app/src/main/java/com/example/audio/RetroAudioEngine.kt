package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.sin

object RetroAudioEngine {

    var soundEnabled: Boolean = true
    private val scope = CoroutineScope(Dispatchers.Default)

    /**
     * Plays a classic 8-bit square wave beep.
     */
    fun playBeep(freq: Float = 440f, durationMs: Int = 60) {
        if (!soundEnabled) return
        scope.launch {
            try {
                generateSquareTone(freq, durationMs)
            } catch (_: Exception) {}
        }
    }

    /**
     * Plays an 8-bit level up / success arpeggio sequence!
     */
    fun playSuccess() {
        if (!soundEnabled) return
        scope.launch {
            try {
                // C5 -> E5 -> G5 -> C6 arpeggio
                val notes = floatArrayOf(523.25f, 659.25f, 783.99f, 1046.50f)
                for (note in notes) {
                    generateSquareTone(note, 60)
                }
            } catch (_: Exception) {}
        }
    }

    /**
     * Plays a sci-fi retro scan chime.
     */
    fun playScan() {
        if (!soundEnabled) return
        scope.launch {
            try {
                val freqs = floatArrayOf(800f, 1200f, 1600f, 2000f)
                for (f in freqs) {
                    generateSquareTone(f, 40)
                }
            } catch (_: Exception) {}
        }
    }

    /**
     * Plays subtle low 8-bit tick for 5s warning countdown.
     */
    fun playTick() {
        if (!soundEnabled) return
        scope.launch {
            try {
                generateSquareTone(880f, 30)
            } catch (_: Exception) {}
        }
    }

    /**
     * Synthesizes retro square wave audio buffer on Android AudioTrack.
     */
    private fun generateSquareTone(frequency: Float, durationMs: Int) {
        val sampleRate = 22050
        val numSamples = (sampleRate * (durationMs / 1000f)).toInt().coerceAtLeast(1)
        val buffer = ShortArray(numSamples)

        val periodSamples = sampleRate / frequency
        val dutyCycle = 0.5f

        for (i in 0 until numSamples) {
            val phase = (i % periodSamples) / periodSamples
            val sample = if (phase < dutyCycle) 16000 else -16000
            buffer[i] = sample.toShort()
        }

        val track = AudioTrack.Builder()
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
            .setBufferSizeInBytes(buffer.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.write(buffer, 0, buffer.size)
        track.play()

        // Release track after playback completes
        Thread.sleep((durationMs + 20).toLong())
        track.release()
    }
}
