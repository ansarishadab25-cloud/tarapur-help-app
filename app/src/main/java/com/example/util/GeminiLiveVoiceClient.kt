package com.example.util

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Base64
import android.util.Log
import com.example.data.GeminiRestClient
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

enum class LiveVoiceConnectionState {
    IDLE,
    CONNECTING,
    CONNECTED_LIVE,
    FALLBACK_SPEECH_TTS
}

/**
 * Real-time Gemini Multimodal Live API WebSocket client (16kHz PCM16 mic upload -> 24kHz PCM16 audio output)
 * with graceful fallback signaling whenever API key, WebSocket, or emulator AudioRecord is unavailable.
 */
class GeminiLiveVoiceClient(
    private val onStateChanged: (LiveVoiceConnectionState) -> Unit,
    private val onUserTranscript: (String) -> Unit,
    private val onAiTranscriptChunk: (String, Boolean) -> Unit,
    private val onAiSpeakingChanged: (Boolean) -> Unit,
    private val onFallbackToSpeechTts: (String) -> Unit,
    context: Context? = null
) {
    private val audioManager: AudioManager? =
        context?.applicationContext?.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    companion object {
        private const val TAG = "GeminiLiveVoiceClient"
        private const val INPUT_SAMPLE_RATE = 16000
        private const val OUTPUT_SAMPLE_RATE = 24000
        private const val LIVE_WS_ENDPOINT =
            "wss://generativelanguage.googleapis.com/ws/google.ai.generativelanguage.v1beta.BidiGenerateContent"
        private const val LIVE_MODEL = "models/gemini-2.5-flash-native-audio-preview-09-2025"

        fun isLikelyEmulator(): Boolean {
            return Build.FINGERPRINT.startsWith("generic") ||
                Build.FINGERPRINT.startsWith("unknown") ||
                Build.MODEL.contains("google_sdk") ||
                Build.MODEL.contains("Emulator") ||
                Build.MODEL.contains("Android SDK built for") ||
                Build.MANUFACTURER.contains("Genymotion") ||
                (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic")) ||
                Build.PRODUCT.contains("sdk") ||
                Build.PRODUCT.contains("emulator")
        }

        fun getMediaVolumePercent(context: Context): Int {
            return runCatching {
                val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return 100
                val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                val current = am.getStreamVolume(AudioManager.STREAM_MUSIC)
                ((current * 100f) / max).toInt().coerceIn(0, 100)
            }.getOrDefault(100)
        }

        fun boostMediaVolume(context: Context): Int {
            return runCatching {
                val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return 100
                val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                val target = (max * 0.85f).toInt().coerceAtLeast(1)
                am.setStreamVolume(AudioManager.STREAM_MUSIC, target, AudioManager.FLAG_SHOW_UI)
                ((target * 100f) / max).toInt().coerceIn(0, 100)
            }.getOrDefault(85)
        }
    }

    private val mainHandler = Handler(Looper.getMainLooper())
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .pingInterval(20, TimeUnit.SECONDS)
        .build()

    private var webSocket: WebSocket? = null
    private var audioRecord: AudioRecord? = null
    private var audioTrack: AudioTrack? = null
    private var micThread: Thread? = null

    private val isSessionActive = AtomicBoolean(false)
    private val isMicStreaming = AtomicBoolean(false)
    private val isSetupComplete = AtomicBoolean(false)

    private val connectWatchdog = Runnable {
        if (isSessionActive.get() && !isSetupComplete.get()) {
            Log.w(TAG, "Gemini Live WebSocket setup timed out — switching to Hindi Voice + TTS mode")
            triggerFallback("Gemini Live connect timeout — Hindi Voice + TTS mode चालू किया गया।")
        }
    }

    private val speakingSilenceWatchdog = Runnable {
        postMain { onAiSpeakingChanged(false) }
    }

    fun startLiveSession() {
        val apiKey = GeminiRestClient.getConfiguredApiKeyOrNull()
        if (apiKey.isNullOrBlank()) {
            triggerFallback("Hindi Voice + TTS mode active (Gemini Live ke liye Secrets me GEMINI_API_KEY set karein).")
            return
        }

        stopSession()
        isSessionActive.set(true)
        isSetupComplete.set(false)
        postMain { onStateChanged(LiveVoiceConnectionState.CONNECTING) }
        mainHandler.postDelayed(connectWatchdog, 3_500L)

        try {
            val encodedKey = URLEncoder.encode(apiKey, "UTF-8")
            val request = Request.Builder()
                .url("$LIVE_WS_ENDPOINT?key=$encodedKey")
                .build()

            webSocket = httpClient.newWebSocket(request, object : WebSocketListener() {
                override fun onOpen(ws: WebSocket, response: Response) {
                    sendSetupFrame(ws)
                }

                override fun onMessage(ws: WebSocket, text: String) {
                    handleServerMessage(text)
                }

                override fun onFailure(ws: WebSocket, t: Throwable, response: Response?) {
                    Log.w(TAG, "Gemini Live WebSocket error: ${t.message}")
                    if (isSessionActive.get()) {
                        triggerFallback("Gemini Live server unavailable — Hindi Voice + TTS fallback चालू है।")
                    }
                }

                override fun onClosed(ws: WebSocket, code: Int, reason: String) {
                    if (isSessionActive.get() && !isSetupComplete.get()) {
                        triggerFallback("Gemini Live closed ($code) — Hindi Voice + TTS fallback चालू है।")
                    } else {
                        stopAudioHardware()
                        isSessionActive.set(false)
                        postMain {
                            onAiSpeakingChanged(false)
                            onStateChanged(LiveVoiceConnectionState.IDLE)
                        }
                    }
                }
            })
        } catch (t: Throwable) {
            Log.w(TAG, "Failed to initiate Gemini Live WebSocket", t)
            triggerFallback("Hindi Voice + TTS mode चालू है।")
        }
    }

    private fun sendSetupFrame(ws: WebSocket) {
        val setup = JSONObject().put(
            "setup",
            JSONObject().apply {
                put("model", LIVE_MODEL)
                put(
                    "generationConfig",
                    JSONObject().apply {
                        put("responseModalities", JSONArray().put("AUDIO"))
                        put(
                            "speechConfig",
                            JSONObject().put(
                                "voiceConfig",
                                JSONObject().put(
                                    "prebuiltVoiceConfig",
                                    JSONObject().put("voiceName", "Aoede")
                                )
                            )
                        )
                    }
                )
                put(
                    "systemInstruction",
                    JSONObject().put(
                        "parts",
                        JSONArray().put(
                            JSONObject().put(
                                "text",
                                "You are AI तारापुर सहायक for Tarapur, Munger, Bihar (PIN 813221). " +
                                    "Always speak clearly in warm, simple Hindi (हिन्दी - Devanagari script only, hi-IN, never Urdu). Keep answers concise (2-3 short sentences) " +
                                    "with verified Tarapur helplines (Police 112, Ambulance 102, Health 104, Bijli 1912, Ration 1967, " +
                                    "SDO 9473191395, BDO 9031071641, CO 9031671394, Nagar Panchayat 9401674074)."
                            )
                        )
                    )
                )
                put("inputAudioTranscription", JSONObject())
                put("outputAudioTranscription", JSONObject())
            }
        )
        ws.send(setup.toString())
    }

    private fun handleServerMessage(rawJson: String) {
        try {
            val json = JSONObject(rawJson)
            if (json.has("setupComplete")) {
                isSetupComplete.set(true)
                mainHandler.removeCallbacks(connectWatchdog)
                initAudioTrack()
                postMain { onStateChanged(LiveVoiceConnectionState.CONNECTED_LIVE) }
                startMicCapture()
                return
            }

            val serverContent = json.optJSONObject("serverContent") ?: return

            serverContent.optJSONObject("inputTranscription")?.optString("text")?.trim()?.let { spoken ->
                if (spoken.isNotBlank()) {
                    postMain { onUserTranscript(spoken) }
                }
            }

            val turnComplete = serverContent.optBoolean("turnComplete", false)
            serverContent.optJSONObject("outputTranscription")?.optString("text")?.let { aiText ->
                if (aiText.isNotBlank() || turnComplete) {
                    postMain { onAiTranscriptChunk(aiText, turnComplete) }
                }
            }

            val parts = serverContent.optJSONObject("modelTurn")?.optJSONArray("parts")
            if (parts != null) {
                for (i in 0 until parts.length()) {
                    val part = parts.optJSONObject(i) ?: continue
                    val inlineData = part.optJSONObject("inlineData")
                    val mime = inlineData?.optString("mimeType", "").orEmpty()
                    val b64 = inlineData?.optString("data", "").orEmpty()
                    if (mime.startsWith("audio/pcm") && b64.isNotBlank()) {
                        val pcm = Base64.decode(b64, Base64.DEFAULT)
                        playPcmChunk(pcm)
                    }
                    val textChunk = part.optString("text", "")
                    if (textChunk.isNotBlank()) {
                        postMain { onAiTranscriptChunk(textChunk, false) }
                    }
                }
            }

            if (turnComplete) {
                postMain { onAiTranscriptChunk("", true) }
            }
        } catch (t: Throwable) {
            Log.w(TAG, "Error parsing Gemini Live frame", t)
        }
    }

    fun sendTextTurn(prompt: String) {
        val ws = webSocket ?: return
        if (!isSetupComplete.get()) return
        val frame = JSONObject().put(
            "clientContent",
            JSONObject().apply {
                put(
                    "turns",
                    JSONArray().put(
                        JSONObject().apply {
                            put("role", "user")
                            put("parts", JSONArray().put(JSONObject().put("text", prompt)))
                        }
                    )
                )
                put("turnComplete", true)
            }
        )
        ws.send(frame.toString())
    }

    @SuppressLint("MissingPermission")
    fun startMicCapture() {
        if (!isSetupComplete.get() || isMicStreaming.get()) return
        try {
            val minBuf = AudioRecord.getMinBufferSize(
                INPUT_SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(3200)

            val preferredSources = if (isLikelyEmulator()) {
                listOf(MediaRecorder.AudioSource.MIC, MediaRecorder.AudioSource.DEFAULT)
            } else {
                listOf(MediaRecorder.AudioSource.MIC, MediaRecorder.AudioSource.VOICE_COMMUNICATION)
            }

            var initializedRecord: AudioRecord? = null
            for (source in preferredSources) {
                val candidate = runCatching {
                    AudioRecord(
                        source,
                        INPUT_SAMPLE_RATE,
                        AudioFormat.CHANNEL_IN_MONO,
                        AudioFormat.ENCODING_PCM_16BIT,
                        minBuf * 2
                    )
                }.getOrNull()
                if (candidate != null && candidate.state == AudioRecord.STATE_INITIALIZED) {
                    initializedRecord = candidate
                    break
                }
                runCatching { candidate?.release() }
            }

            val record = initializedRecord
            if (record == null) {
                triggerFallback("Microphone hardware busy — Hindi Voice + TTS चालू है।")
                return
            }

            audioRecord = record
            isMicStreaming.set(true)
            record.startRecording()

            micThread = Thread {
                val buffer = ByteArray(3200) // ~100ms of 16kHz mono PCM16
                while (isMicStreaming.get() && isSessionActive.get()) {
                    val bytesRead = runCatching { record.read(buffer, 0, buffer.size) }.getOrDefault(-1)
                    if (bytesRead > 0) {
                        val b64 = Base64.encodeToString(buffer, 0, bytesRead, Base64.NO_WRAP)
                        val chunkFrame = JSONObject().put(
                            "realtimeInput",
                            JSONObject().put(
                                "mediaChunks",
                                JSONArray().put(
                                    JSONObject().apply {
                                        put("mimeType", "audio/pcm;rate=16000")
                                        put("data", b64)
                                    }
                                )
                            )
                        )
                        webSocket?.send(chunkFrame.toString())
                    }
                }
            }.apply {
                name = "GeminiLiveMicThread"
                start()
            }
        } catch (t: Throwable) {
            Log.w(TAG, "AudioRecord capture failed", t)
            triggerFallback("Mic start nahi hua — Hindi Voice + TTS fallback चालू है।")
        }
    }

    fun stopMicCapture() {
        isMicStreaming.set(false)
        runCatching { audioRecord?.stop() }
        runCatching { audioRecord?.release() }
        audioRecord = null
        micThread = null
    }

    private fun initAudioTrack() {
        runCatching {
            audioManager?.let { am ->
                if (am.mode != AudioManager.MODE_NORMAL) {
                    am.mode = AudioManager.MODE_NORMAL
                }
            }
            val minBuf = AudioTrack.getMinBufferSize(
                OUTPUT_SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(4800)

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
                        .setSampleRate(OUTPUT_SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuf * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            if (track.state == AudioTrack.STATE_INITIALIZED) {
                track.setVolume(AudioTrack.getMaxVolume())
                track.play()
                audioTrack = track
            } else {
                track.release()
                Log.w(TAG, "AudioTrack failed to initialize")
            }
        }.onFailure { Log.w(TAG, "AudioTrack init error", it) }
    }

    private fun playPcmChunk(pcm: ByteArray) {
        val track = audioTrack ?: return
        postMain { onAiSpeakingChanged(true) }
        mainHandler.removeCallbacks(speakingSilenceWatchdog)
        mainHandler.postDelayed(speakingSilenceWatchdog, 900L)
        runCatching { track.write(pcm, 0, pcm.size) }
    }

    fun stopAiPlayback() {
        mainHandler.removeCallbacks(speakingSilenceWatchdog)
        runCatching {
            audioTrack?.pause()
            audioTrack?.flush()
            audioTrack?.play()
        }
        postMain { onAiSpeakingChanged(false) }
    }

    private fun triggerFallback(reason: String) {
        stopSession()
        postMain {
            onStateChanged(LiveVoiceConnectionState.FALLBACK_SPEECH_TTS)
            onFallbackToSpeechTts(reason)
        }
    }

    private fun stopAudioHardware() {
        stopMicCapture()
        mainHandler.removeCallbacks(speakingSilenceWatchdog)
        runCatching { audioTrack?.stop() }
        runCatching { audioTrack?.release() }
        audioTrack = null
        runCatching {
            audioManager?.let { am ->
                if (am.mode != AudioManager.MODE_NORMAL) {
                    am.mode = AudioManager.MODE_NORMAL
                }
            }
        }
    }

    fun stopSession() {
        mainHandler.removeCallbacks(connectWatchdog)
        isSessionActive.set(false)
        isSetupComplete.set(false)
        stopAudioHardware()
        runCatching { webSocket?.close(1000, "User stopped") }
        webSocket = null
        postMain {
            onAiSpeakingChanged(false)
        }
    }

    private fun postMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
        }
    }
}
