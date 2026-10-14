package com.example.audio

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Basic AudioEngine class using Android AudioRecord API to capture
 * real-time raw audio PCM data for processing by the tuner's FFT
 * and pitch detection algorithms.
 */
class AudioEngine(
    val sampleRate: Int = 44100,
    val bufferSize: Int = 2048
) {
    private var audioRecord: AudioRecord? = null
    private var recordingJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _rawAudioFlow = MutableStateFlow(ShortArray(0))
    val rawAudioFlow: StateFlow<ShortArray> = _rawAudioFlow.asStateFlow()

    var onAudioFrameListener: ((ShortArray, Int) -> Unit)? = null

    @SuppressLint("MissingPermission")
    fun startCapture() {
        stopCapture()
        try {
            val minBufferSize = AudioRecord.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val actualBufferSize = minBufferSize.coerceAtLeast(bufferSize * 2)

            audioRecord = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                actualBufferSize
            )

            if (audioRecord?.state == AudioRecord.STATE_INITIALIZED) {
                audioRecord?.startRecording()
                _isRecording.value = true

                recordingJob = scope.launch {
                    val pcmBuffer = ShortArray(bufferSize)
                    while (isActive && _isRecording.value) {
                        val readSize = audioRecord?.read(pcmBuffer, 0, bufferSize) ?: 0
                        if (readSize > 0) {
                            _rawAudioFlow.value = pcmBuffer.copyOf(readSize)
                            onAudioFrameListener?.invoke(pcmBuffer, readSize)
                        } else {
                            delay(10)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            _isRecording.value = false
        }
    }

    fun stopCapture() {
        _isRecording.value = false
        recordingJob?.cancel()
        recordingJob = null
        try {
            audioRecord?.apply {
                if (recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                    stop()
                }
                release()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        audioRecord = null
    }
}
