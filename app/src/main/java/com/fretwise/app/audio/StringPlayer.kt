package com.fretwise.app.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import com.fretwise.app.music.Instrument
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

/** Each gesture replaces the previous preview. Called on the UI thread. */
internal class StringPlayer(private val scope: CoroutineScope) {
    private var playback: Job? = null

    fun stop() {
        playback?.cancel()
    }

    fun play(notes: List<Int>, instrument: Instrument) {
        stop()
        if (notes.isEmpty()) return
        playback = scope.launch(Dispatchers.Default) {
            val pcm = PluckedStrings.render(notes, instrument)
            ensureActive()
            try {
                val track = AudioTrack.Builder()
                    .setAudioAttributes(AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build())
                    .setAudioFormat(AudioFormat.Builder()
                        .setSampleRate(PluckedStrings.RATE)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build())
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(pcm.size * Short.SIZE_BYTES)
                    .build()
                try {
                    check(track.write(pcm, 0, pcm.size) == pcm.size)
                    ensureActive()
                    track.play()
                    delay(pcm.size * 1000L / PluckedStrings.RATE + 100)
                } finally {
                    track.release()
                }
            } catch (e: UnsupportedOperationException) {
                Log.w("StringPlayer", "Audio output unavailable", e)
            } catch (e: IllegalStateException) {
                Log.w("StringPlayer", "Playback failed", e)
            }
        }
    }
}
