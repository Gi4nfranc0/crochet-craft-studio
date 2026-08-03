package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.SoundPool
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
    private var soundPool: SoundPool? = null
    private val loadedSounds = mutableMapOf<String, Int>()

    init {
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 60)
            
            val attributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            
            soundPool = SoundPool.Builder()
                .setMaxStreams(5)
                .setAudioAttributes(attributes)
                .build()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Attempts to load a sound from res/raw by its filename (no extension).
     * If found, it plays it. If not, it executes the provided synthetic fallback.
     */
    private fun playWithFallback(context: Context?, soundName: String, fallback: () -> Unit) {
        if (context == null || soundPool == null) {
            fallback()
            return
        }

        scope.launch {
            val resId = context.resources.getIdentifier(soundName, "raw", context.packageName)
            if (resId != 0) {
                val sId = loadedSounds.getOrPut(soundName) {
                    soundPool!!.load(context, resId, 1)
                }
                
                // Try to play. SoundPool.play returns 0 if it fails (not loaded yet)
                var streamId = soundPool!!.play(sId, 1f, 1f, 1, 0, 1f)
                if (streamId == 0) {
                    // Wait a bit and retry once
                    delay(150)
                    streamId = soundPool!!.play(sId, 1f, 1f, 1, 0, 1f)
                    if (streamId == 0) fallback()
                }
            } else {
                fallback()
            }
        }
    }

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

    fun playHover(context: Context? = null) {
        playWithFallback(context, "snd_hover") {
            playWoodenClick()
        }
    }

    fun playConfirm(context: Context? = null) {
        playWithFallback(context, "snd_confirm") {
            playCozyPop()
        }
    }

    fun playBack(context: Context? = null) {
        playWithFallback(context, "snd_back") {
            try {
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_NACK, 50)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun playPositive(context: Context? = null) {
        playWithFallback(context, "snd_positive") {
            playCozyPop()
        }
    }

    fun playCounterClick(context: Context? = null) {
        playWithFallback(context, "snd_counter") {
            playWoodenClick()
        }
    }

    /**
     * Public access to the synthetic sounds for internal UI needs or explicit use
     */
    fun playCozyPop() {
        playCozyPopInternal()
    }

    fun playWoodenClick() {
        playWoodenClickInternal()
    }

    fun playMarimbaIntro(context: Context? = null) {
        playWithFallback(context, "snd_intro") {
            scope.launch {
                val notes = listOf(659.25, 783.99, 880.00, 1046.50)
                notes.forEachIndexed { i, freq ->
                    delay(i * 120L)
                    playTone(freq, 350)
                }
            }
        }
    }

    private fun playWoodenClickInternal() {
        scope.launch {
            try {
                val sampleRate = 22050
                val durationMs = 40
                val numSamples = (sampleRate * durationMs) / 1000
                val buffer = ShortArray(numSamples)
                val freq = 340.0
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val envelope = exp(-90.0 * t)
                    val sineVal = sin(2.0 * Math.PI * freq * t) + 0.35 * sin(2.0 * Math.PI * freq * 2.1 * t)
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

    private fun playCozyPopInternal() {
        scope.launch {
            try {
                val sampleRate = 22050
                val durationMs = 45
                val numSamples = (sampleRate * durationMs) / 1000
                val buffer = ShortArray(numSamples)
                for (i in 0 until numSamples) {
                    val progress = i.toDouble() / numSamples
                    val t = i.toDouble() / sampleRate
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

    private fun playTone(freq: Double, durationMs: Int) {
        scope.launch {
            try {
                val sampleRate = 22050
                val numSamples = (sampleRate * durationMs) / 1000
                val buffer = ShortArray(numSamples)
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val envelope = exp(-12.0 * t)
                    val sampleVal = sin(2.0 * Math.PI * freq * t) * envelope * 0.5 * Short.MAX_VALUE
                    buffer[i] = sampleVal.coerceIn(Short.MIN_VALUE.toDouble(), Short.MAX_VALUE.toDouble()).toInt().toShort()
                }
                playPcmBuffer(buffer, sampleRate)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
