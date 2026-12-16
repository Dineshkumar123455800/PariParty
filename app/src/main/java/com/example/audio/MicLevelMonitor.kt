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
 * Samples live microphone RMS amplitude [0f..1f] while active on a Voice Room stage.
 * Call only after RECORD_AUDIO permission has been granted. Falls back gracefully if
 * audio hardware is unavailable on the host device or emulator.
 */
object MicLevelMonitor {
    @SuppressLint("MissingPermission")
    fun observeMicLevel(enabled: Boolean): Flow<Float> = flow {
        if (!enabled) {
            emit(0f)
            return@flow
        }

        val sampleRate = 16000
        val minBuf = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        if (minBuf <= 0) {
            emit(0.25f)
            return@flow
        }

        var recorder: AudioRecord? = null
        try {
            recorder = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                minBuf * 2
            )
            if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                emit(0.2f)
                return@flow
            }
            recorder.startRecording()
            val buffer = ShortArray(minBuf / 2)
            while (currentCoroutineContext().isActive) {
                val read = recorder.read(buffer, 0, buffer.size)
                if (read > 0) {
                    var sumSquares = 0.0
                    for (i in 0 until read) {
                        val s = buffer[i].toDouble()
                        sumSquares += s * s
                    }
                    val rms = sqrt(sumSquares / read)
                    val normalized = (rms / 6000.0).toFloat().coerceIn(0.08f, 1f)
                    emit(normalized)
                } else {
                    emit(0.12f)
                }
                delay(90L)
            }
        } catch (_: SecurityException) {
            emit(0f)
        } catch (_: Exception) {
            emit(0.18f)
        } finally {
            try {
                recorder?.stop()
            } catch (_: Exception) {
            }
            try {
                recorder?.release()
            } catch (_: Exception) {
            }
        }
    }.flowOn(Dispatchers.IO)
}
