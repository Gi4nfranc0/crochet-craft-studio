package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

object SoundManager {
    private var toneGenerator: ToneGenerator? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    init {
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 60)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Triggers cozy haptic vibration feedback for physical tap confirmation.
     */
    fun triggerHapticVibration(context: Context, durationMs: Long = 25L, amplitude: Int = VibrationEffect.DEFAULT_AMPLITUDE) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                val vibrator = vibratorManager?.defaultVibrator
                vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(durationMs)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Low-Fidelity ASMR Wooden Hook Click:
     * Simulates a warm wooden crochet hook tapping against yarn or a wooden bead.
     */
    fun playWoodenClick() {
        scope.launch {
            try {
                val sampleRate = 22050
                val durationMs = 40
                val numSamples = (sampleRate * durationMs) / 1000
                val buffer = ShortArray(numSamples)

                val freq = 340.0 // Warm wooden resonant frequency
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    // Rapid exponential envelope for wood tap decay
                    val envelope = exp(-90.0 * t)
                    // Harmonic blend for body resonance
                    val sineVal = sin(2.0 * Math.PI * freq * t) + 0.35 * sin(2.0 * Math.PI * freq * 2.1 * t)
                    // Initial click transient noise
                    val clickNoise = if (i < 60) (Random.nextDouble() * 2.0 - 1.0) * (1.0 - i / 60.0) else 0.0
                    val sample = ((sineVal + clickNoise) * envelope * 0.65 * Short.MAX_VALUE)
                    buffer[i] = sample.coerceIn(Short.MIN_VALUE.toDouble(), Short.MAX_VALUE.toDouble()).toInt().toShort()
                }

                playPcmBuffer(buffer, sampleRate)
            } catch (e: Exception) {
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 30)
            }
        }
    }

    /**
     * Low-Fidelity ASMR Soft Yarn Texture:
     * Simulates the cozy tactile sound of wool / yarn being pulled softly.
     */
    fun playSoftYarnSound() {
        scope.launch {
            try {
                val sampleRate = 22050
                val durationMs = 55
                val numSamples = (sampleRate * durationMs) / 1000
                val buffer = ShortArray(numSamples)

                var lastNoise = 0.0
                for (i in 0 until numSamples) {
                    val envelope = sin(Math.PI * (i.toDouble() / numSamples))
                    val rawNoise = Random.nextDouble() * 2.0 - 1.0
                    // Low-pass filter for cozy warm texture
                    lastNoise = lastNoise * 0.78 + rawNoise * 0.22
                    val sample = (lastNoise * envelope * 0.5 * Short.MAX_VALUE)
                    buffer[i] = sample.coerceIn(Short.MIN_VALUE.toDouble(), Short.MAX_VALUE.toDouble()).toInt().toShort()
                }

                playPcmBuffer(buffer, sampleRate)
            } catch (e: Exception) {
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 40)
            }
        }
    }

    /**
     * Low-Fidelity ASMR Soft Pop:
     * A cozy bubble/pop tone for action resets and celebrations.
     */
    fun playCozyPop() {
        scope.launch {
            try {
                val sampleRate = 22050
                val durationMs = 45
                val numSamples = (sampleRate * durationMs) / 1000
                val buffer = ShortArray(numSamples)

                for (i in 0 until numSamples) {
                    val progress = i.toDouble() / numSamples
                    val t = i.toDouble() / sampleRate
                    // Frequency drop sweep
                    val currentFreq = 500.0 - (320.0 * progress)
                    val envelope = exp(-45.0 * t) * (1.0 - progress)
                    val sampleVal = sin(2.0 * Math.PI * currentFreq * t) * envelope * 0.55 * Short.MAX_VALUE
                    buffer[i] = sampleVal.coerceIn(Short.MIN_VALUE.toDouble(), Short.MAX_VALUE.toDouble()).toInt().toShort()
                }

                playPcmBuffer(buffer, sampleRate)
            } catch (e: Exception) {
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_PROMPT, 50)
            }
        }
    }

    private fun playPcmBuffer(buffer: ShortArray, sampleRate: Int) {
        val bufferSize = buffer.size * 2
        val audioTrack = AudioTrack.Builder()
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
            .setBufferSizeInBytes(bufferSize)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        audioTrack.write(buffer, 0, buffer.size)
        audioTrack.play()

        scope.launch {
            delay(120)
            try {
                audioTrack.stop()
                audioTrack.release()
            } catch (_: Exception) {}
        }
    }

    fun playHover() {
        playWoodenClick()
    }

    fun playConfirm() {
        playCozyPop()
    }

    fun playBack() {
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_NACK, 50)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun playPositive() {
        playCozyPop()
    }

    fun playCounterClick() {
        playWoodenClick()
    }
}
