package com.example.audio

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import kotlin.math.sqrt

/**
 * Reads live microphone RMS amplitude via Android AudioRecord when RECORD_AUDIO is granted.
 * Emits a normalized level in [0f..1f] and a speaking boolean threshold.
 */
object LiveMicMonitor {
    private const val SAMPLE_RATE = 16000
    private const val CHANNEL = AudioFormat.CHANNEL_IN_MONO
    private const val ENCODING = AudioFormat.ENCODING_PCM_16BIT

    @SuppressLint("MissingPermission")
    fun observeMicLevel(hasPermission: Boolean): Flow<Float> = flow {
        if (!hasPermission) {
            emit(0f)
            return@flow
        }
        val minBuffer = AudioRecord.getMinBufferSize(SAMPLE_RATE, CHANNEL, ENCODING)
        if (minBuffer <= 0) {
            emit(0f)
            return@flow
        }
        val recorder = try {
            AudioRecord(
                MediaRecorder.AudioSource.MIC,
                SAMPLE_RATE,
                CHANNEL,
                ENCODING,
                minBuffer * 2
            )
        } catch (_: Exception) {
            emit(0f)
            return@flow
        }

        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder.release()
            emit(0f)
            return@flow
        }

        val buffer = ShortArray(minBuffer.coerceAtLeast(1024))
        try {
            recorder.startRecording()
            while (currentCoroutineContext().isActive) {
                val read = recorder.read(buffer, 0, buffer.size)
                if (read > 0) {
                    var sum = 0.0
                    for (i in 0 until read) {
                        val sample = buffer[i].toDouble()
                        sum += sample * sample
                    }
                    val rms = sqrt(sum / read)
                    val normalized = (rms / 6000.0).toFloat().coerceIn(0f, 1f)
                    emit(normalized)
                }
                delay(120)
            }
        } catch (_: Exception) {
            emit(0f)
        } finally {
            try {
                if (recorder.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                    recorder.stop()
                }
            } catch (_: Exception) {
            }
            recorder.release()
        }
    }.flowOn(Dispatchers.IO)
}
