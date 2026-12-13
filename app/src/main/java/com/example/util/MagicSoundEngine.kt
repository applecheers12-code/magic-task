package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class MagicSoundEngine(context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var tts: TextToSpeech? = null
    @Volatile
    private var ttsReady = false
    @Volatile
    private var pendingSpeech: String? = null

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    tts?.let { engine ->
                        val res = engine.setLanguage(Locale.UK)
                        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                            engine.setLanguage(Locale.ENGLISH)
                        }
                        engine.setPitch(1.12f)
                        engine.setSpeechRate(0.92f)
                        ttsReady = true
                        pendingSpeech?.let { text ->
                            pendingSpeech = null
                            speakText(text)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.w("MagicSound", "TTS initialization skipped: ${e.message}")
        }
    }

    fun playSparkleChime() {
        scope.launch {
            playMelody(
                notesHz = listOf(1046.5, 1318.5, 1568.0), // C6, E6, G6
                noteDurationMs = 130,
                volume = 0.28,
            )
        }
    }

    /**
     * Upbeat, joyful dance melody played when all daily tasks are completed.
     */
    fun playDanceMelody() {
        scope.launch {
            playMelody(
                notesHz = listOf(
                    523.25, // C5
                    659.25, // E5
                    783.99, // G5
                    1046.5, // C6
                    880.0,  // A5
                    1046.5, // C6
                    783.99, // G5
                    659.25, // E5
                    783.99, // G5
                    1046.5, // C6
                    1318.5, // E6
                    1046.5, // C6
                ),
                noteDurationMs = 145,
                volume = 0.30,
            )
        }
    }

    fun playWeeklyEvolutionFanfare() {
        scope.launch {
            playMelody(
                notesHz = listOf(523.25, 659.25, 783.99, 1046.5, 1318.5, 1568.0),
                noteDurationMs = 150,
                volume = 0.30,
            )
        }
    }

    fun playFeedingReminder() {
        scope.launch {
            playMelody(
                notesHz = listOf(880.0, 1108.7, 1318.5), // A5, C#6, E6 magical bell
                noteDurationMs = 200,
                volume = 0.30,
            )
            delay(180)
            speakText("Your owl needs feeding.")
        }
    }

    /**
     * 9:50 PM UK Bedtime: soft descending lullaby chime ONLY (no spoken voice).
     */
    fun playBedtimeLullaby() {
        scope.launch {
            playMelody(
                notesHz = listOf(783.99, 659.25, 587.33, 523.25), // G5, E5, D5, C5 soft lullaby chime
                noteDurationMs = 300,
                volume = 0.24,
            )
        }
    }

    private fun speakText(text: String) {
        try {
            if (ttsReady) {
                tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "magic_task_${System.currentTimeMillis()}")
            } else {
                pendingSpeech = text
            }
        } catch (e: Exception) {
            Log.w("MagicSound", "TTS speak failed: ${e.message}")
        }
    }

    private fun playMelody(
        notesHz: List<Double>,
        noteDurationMs: Int,
        volume: Double,
    ) {
        val sampleRate = 22050
        val samplesPerNote = (sampleRate * noteDurationMs) / 1000
        val totalSamples = samplesPerNote * notesHz.size
        val pcm = ShortArray(totalSamples)

        for (noteIndex in notesHz.indices) {
            val freq = notesHz[noteIndex]
            val offset = noteIndex * samplesPerNote
            for (i in 0 until samplesPerNote) {
                val t = i.toDouble() / sampleRate
                val attack = if (i < 160) i / 160.0 else 1.0
                val decay = exp(-6.2 * t)
                val wave = 0.72 * sin(2.0 * PI * freq * t) +
                    0.28 * sin(2.0 * PI * (freq * 2.0) * t)
                val sample = (wave * attack * decay * volume * Short.MAX_VALUE)
                    .toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                pcm[offset + i] = sample.toShort()
            }
        }

        var audioTrack: AudioTrack? = null
        try {
            val bufferBytes = pcm.size * 2
            audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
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
                .setBufferSizeInBytes(bufferBytes)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            audioTrack.write(pcm, 0, pcm.size)
            audioTrack.play()
            Thread.sleep((noteDurationMs * notesHz.size + 120).toLong())
        } catch (e: Exception) {
            Log.w("MagicSound", "Chime playback skipped: ${e.message}")
        } finally {
            try {
                audioTrack?.stop()
                audioTrack?.release()
            } catch (_: Exception) {
            }
        }
    }

    fun release() {
        scope.cancel()
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
    }
}
