package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.sin

class ToneGeneratorEngine {

    private val sampleRate = 44100
    private var audioTrack: AudioTrack? = null
    private var playbackJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    @Volatile
    private var currentFrequency: Double = 440.0

    @Volatile
    private var currentWaveType: String = "SINE"

    @Volatile
    private var durationEndTimestamp: Long = Long.MAX_VALUE

    fun playTone(
        frequencyHz: Double,
        waveType: String = "SINE", // "SINE", "TRIANGLE", "SOFT"
        durationMs: Long = 3000
    ) {
        if (frequencyHz <= 10.0 || frequencyHz > 10000.0) return

        currentFrequency = frequencyHz
        currentWaveType = waveType
        durationEndTimestamp = if (durationMs in 1..599999L) {
            System.currentTimeMillis() + durationMs
        } else {
            Long.MAX_VALUE
        }

        if (_isPlaying.value && audioTrack != null && playbackJob?.isActive == true) {
            // Already running, smoothly adapt frequency and waveType in real time
            return
        }

        stopToneInternal()

        playbackJob = scope.launch {
            try {
                val minBufferSize = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                val chunkSamples = 1024
                val bufferSizeBytes = (chunkSamples * 2).coerceAtLeast(minBufferSize * 2)

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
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
                    .setBufferSizeInBytes(bufferSizeBytes)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                audioTrack = track
                track.play()
                _isPlaying.value = true

                val buffer = ShortArray(chunkSamples)
                var phase = 0.0
                val fadeInSamples = (sampleRate * 0.02).toInt() // 20ms fade in
                var totalSamplesRendered = 0L

                while (isActive && _isPlaying.value) {
                    val now = System.currentTimeMillis()
                    if (now >= durationEndTimestamp) {
                        break
                    }

                    val freq = currentFrequency
                    val wave = currentWaveType.uppercase()
                    val phaseIncrement = 2.0 * Math.PI * freq / sampleRate

                    for (i in 0 until chunkSamples) {
                        val rawSample = when (wave) {
                            "TRIANGLE" -> {
                                val cycle = (phase / (2.0 * Math.PI)) % 1.0
                                val normCycle = if (cycle < 0) cycle + 1.0 else cycle
                                if (normCycle < 0.5) 4.0 * normCycle - 1.0 else 3.0 - 4.0 * normCycle
                            }
                            "SOFT" -> {
                                0.8 * sin(phase) + 0.2 * sin(2.0 * phase)
                            }
                            else -> sin(phase)
                        }

                        // Apply soft attack envelope
                        val envelope = if (totalSamplesRendered < fadeInSamples) {
                            totalSamplesRendered.toDouble() / fadeInSamples
                        } else {
                            1.0
                        }

                        val sampleValue = (rawSample * envelope * 24000.0).toInt().coerceIn(-32768, 32767)
                        buffer[i] = sampleValue.toShort()

                        phase += phaseIncrement
                        if (phase >= 2.0 * Math.PI) {
                            phase -= 2.0 * Math.PI
                        }
                        totalSamplesRendered++
                    }

                    track.write(buffer, 0, chunkSamples)
                }

                // Fade out softly
                val fadeOutSamples = 512
                val fadeBuffer = ShortArray(fadeOutSamples)
                val freq = currentFrequency
                val phaseIncrement = 2.0 * Math.PI * freq / sampleRate
                for (i in 0 until fadeOutSamples) {
                    val env = 1.0 - (i.toDouble() / fadeOutSamples)
                    val s = (sin(phase) * env * 24000.0).toInt().coerceIn(-32768, 32767)
                    fadeBuffer[i] = s.toShort()
                    phase = (phase + phaseIncrement) % (2.0 * Math.PI)
                }
                track.write(fadeBuffer, 0, fadeOutSamples)
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                stopToneInternal()
            }
        }
    }

    private fun stopToneInternal() {
        _isPlaying.value = false
        try {
            audioTrack?.apply {
                if (playState == AudioTrack.PLAYSTATE_PLAYING) {
                    stop()
                }
                release()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        audioTrack = null
    }

    fun stopTone() {
        durationEndTimestamp = 0L
        _isPlaying.value = false
        playbackJob?.cancel()
        playbackJob = null
        stopToneInternal()
    }
}
