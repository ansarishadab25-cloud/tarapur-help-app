package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.AudioTrack
import android.media.AudioFormat
import android.media.PlaybackParams
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.util.LruCache
import com.example.data.GeminiTtsAudio
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

/**
 * Plays 16-bit mono PCM speech audio (e.g. from Gemini Neural TTS) directly via AudioTrack
 * on USAGE_MEDIA so Hindi speech is audible on EVERY Android device and emulator, even when
 * Google Text-to-Speech or offline Hindi voice packs are missing or silent.
 */
class GeminiPcmAudioPlayer(context: Context) {
    private val audioManager =
        context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val mainHandler = Handler(Looper.getMainLooper())
    private val playToken = AtomicInteger(0)
    private val isStopping = AtomicBoolean(false)

    @Volatile
    private var activeTrack: AudioTrack? = null
    private var playbackThread: Thread? = null
    private var focusRequest: AudioFocusRequest? = null

    private val audioCache = object : LruCache<String, GeminiTtsAudio>(12) {}

    fun getCached(key: String): GeminiTtsAudio? = synchronized(audioCache) {
        audioCache.get(key)
    }

    fun putCached(key: String, audio: GeminiTtsAudio) {
        // Skip caching huge clips (> ~2.5MB) to keep memory light on budget devices
        if (audio.pcmBytes.size <= 2_500_000) {
            synchronized(audioCache) {
                audioCache.put(key, audio)
            }
        }
    }

    fun play(
        audio: GeminiTtsAudio,
        speechRate: Float = 1.0f,
        onStarted: () -> Unit,
        onCompleted: () -> Unit,
        onError: (String) -> Unit
    ) {
        stop()
        val token = playToken.incrementAndGet()
        isStopping.set(false)

        playbackThread = Thread {
            var localTrack: AudioTrack? = null
            try {
                if (audio.pcmBytes.isEmpty()) {
                    if (token == playToken.get()) postMain { onError("Khali audio data mila.") }
                    return@Thread
                }

                // Ensure loudspeaker/media routing (never stuck on earpiece from VOICE_COMMUNICATION)
                runCatching {
                    audioManager?.let { am ->
                        if (am.mode != AudioManager.MODE_NORMAL) {
                            am.mode = AudioManager.MODE_NORMAL
                        }
                    }
                }
                requestAudioFocus()

                val sampleRate = audio.sampleRateHz.coerceIn(8_000, 48_000)
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(4096)

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(maxOf(minBuf * 2, 16_384))
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                if (track.state != AudioTrack.STATE_INITIALIZED) {
                    runCatching { track.release() }
                    if (token == playToken.get()) {
                        abandonAudioFocus()
                        postMain { onError("AudioTrack start nahi ho paya.") }
                    }
                    return@Thread
                }

                localTrack = track
                activeTrack = track
                runCatching { track.setVolume(AudioTrack.getMaxVolume()) }

                val clampedRate = speechRate.coerceIn(0.65f, 1.5f)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && clampedRate != 1.0f) {
                    runCatching {
                        track.playbackParams = PlaybackParams().setSpeed(clampedRate).setPitch(1.0f)
                    }
                }

                if (token != playToken.get() || isStopping.get()) {
                    return@Thread
                }

                track.play()
                postMain {
                    if (token == playToken.get()) onStarted()
                }

                val data = audio.pcmBytes
                var offset = 0
                val chunkSize = 4096
                while (offset < data.size && token == playToken.get() && !isStopping.get()) {
                    val toWrite = minOf(chunkSize, data.size - offset)
                    val written = track.write(data, offset, toWrite, AudioTrack.WRITE_BLOCKING)
                    if (written < 0) {
                        Log.w(TAG, "AudioTrack write error=$written")
                        break
                    }
                    offset += written
                }

                // Wait briefly so the final buffered tail finishes playing cleanly
                if (token == playToken.get() && !isStopping.get()) {
                    val bytesPerSec = (sampleRate * 2).coerceAtLeast(16_000)
                    val tailMs = ((track.bufferSizeInFrames.toLong() * 1000L) / sampleRate).coerceIn(120L, 450L)
                    runCatching {
                        Thread.sleep((tailMs / clampedRate).toLong().coerceIn(80L, 500L))
                    }
                }

                if (token == playToken.get()) {
                    postMain { onCompleted() }
                }
            } catch (t: Throwable) {
                Log.w(TAG, "PCM audio playback failed: ${t.message}")
                if (token == playToken.get()) {
                    postMain { onError(t.message ?: "Audio playback fail ho gaya.") }
                }
            } finally {
                runCatching { localTrack?.stop() }
                runCatching { localTrack?.release() }
                if (activeTrack === localTrack) activeTrack = null
                if (token == playToken.get()) abandonAudioFocus()
            }
        }.apply {
            name = "GeminiPcmAudioThread"
            start()
        }
    }

    fun stop() {
        isStopping.set(true)
        playToken.incrementAndGet()
        val track = activeTrack
        activeTrack = null
        runCatching {
            track?.pause()
            track?.flush()
            track?.stop()
        }
        playbackThread = null
        abandonAudioFocus()
    }

    fun destroy() {
        stop()
        synchronized(audioCache) {
            audioCache.evictAll()
        }
    }

    private fun requestAudioFocus() {
        val am = audioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    .build()
                focusRequest = req
                am.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                am.requestAudioFocus(
                    null,
                    AudioManager.STREAM_MUSIC,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
                )
            }
        }
    }

    private fun abandonAudioFocus() {
        val am = audioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                focusRequest?.let { am.abandonAudioFocusRequest(it) }
                focusRequest = null
            } else {
                @Suppress("DEPRECATION")
                am.abandonAudioFocus(null)
            }
        }
    }

    private fun postMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
        }
    }

    companion object {
        private const val TAG = "GeminiPcmAudioPlayer"
    }
}
