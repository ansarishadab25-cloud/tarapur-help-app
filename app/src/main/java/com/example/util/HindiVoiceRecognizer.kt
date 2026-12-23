package com.example.util

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log

/**
 * Wraps Android's native SpeechRecognizer configured for Hindi / Hinglish ("hi-IN")
 * with main-thread safety, EXTRA_CALLING_PACKAGE (required on Android 11+), partial-text
 * preservation, RMS audio-level feedback, fresh instance recovery, and automatic fallback
 * to Android's system voice dialog when background recognition is unavailable or blocked.
 */
class HindiVoiceRecognizer(
    private val context: Context,
    private val onListeningChanged: (Boolean) -> Unit,
    private val onPartialText: (String) -> Unit,
    private val onFinalText: (String) -> Unit,
    private val onError: (String) -> Unit,
    private val onRmsLevelChanged: (Float) -> Unit = {},
    private val onFallbackToSystemDialog: (() -> Unit)? = null
) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private var speechRecognizer: SpeechRecognizer? = null
    private var isCurrentlyListening = false
    private var isReadyForSpeech = false
    private var lastPartialText = ""
    private var deliveredFinalForSession = false
    private var needsRecreate = false
    private var consecutiveNoAudioFailures = 0
    private var triedLocaleFallbackThisSession = false
    private var languageTag: String = "hi-IN"
    private var readyWatchdog: Runnable? = null

    fun setLanguageTag(tag: String) {
        val raw = tag.trim()
        val clean = if (raw.isBlank() || raw.startsWith("ur", ignoreCase = true)) "hi-IN" else raw
        languageTag = clean
    }

    fun getLanguageTag(): String = languageTag

    val isAvailable: Boolean
        get() = isInAppRecognitionAvailable || canLaunchSystemVoiceDialog(context)

    val isInAppRecognitionAvailable: Boolean
        get() {
            val standardAvailable = runCatching {
                SpeechRecognizer.isRecognitionAvailable(appContext)
            }.getOrDefault(false)
            val onDeviceAvailable = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                runCatching {
                    SpeechRecognizer.isOnDeviceRecognitionAvailable(appContext)
                }.getOrDefault(false)
            } else {
                false
            }
            return standardAvailable || onDeviceAvailable
        }

    fun startListening() {
        runOnMain {
            cancelReadyWatchdog()
            if (!isInAppRecognitionAvailable) {
                if (onFallbackToSystemDialog != null && canLaunchSystemVoiceDialog(context)) {
                    onFallbackToSystemDialog.invoke()
                } else {
                    onError("Is device par voice recognition service uplabdh nahi hai. Kripya Hindi ya Hinglish me type karein.")
                }
                return@runOnMain
            }

            // If in-app background speech service failed to pick up audio twice in a row on this device,
            // open Android's native Google Voice popup directly so the user is heard immediately.
            if (consecutiveNoAudioFailures >= 2 &&
                onFallbackToSystemDialog != null &&
                canLaunchSystemVoiceDialog(context)
            ) {
                consecutiveNoAudioFailures = 0
                onFallbackToSystemDialog.invoke()
                return@runOnMain
            }

            try {
                // Recreate cleanly on every new session to avoid stale OEM binder states
                destroyInternal()
                speechRecognizer = createRecognizerInstance().apply {
                    setRecognitionListener(createListener())
                }
                needsRecreate = false

                lastPartialText = ""
                deliveredFinalForSession = false
                isReadyForSpeech = false
                triedLocaleFallbackThisSession = false

                val intent = buildRecognitionIntent(
                    callingPackage = appContext.packageName,
                    languageTag = languageTag
                )

                isCurrentlyListening = true
                onListeningChanged(true)
                onPartialText("")
                onRmsLevelChanged(0f)
                scheduleReadyWatchdog()
                speechRecognizer?.startListening(intent)
            } catch (e: Throwable) {
                Log.e(TAG, "Failed to start Hindi SpeechRecognizer", e)
                cancelReadyWatchdog()
                isCurrentlyListening = false
                isReadyForSpeech = false
                needsRecreate = true
                onListeningChanged(false)
                onRmsLevelChanged(0f)
                if (onFallbackToSystemDialog != null && canLaunchSystemVoiceDialog(context)) {
                    onFallbackToSystemDialog.invoke()
                } else {
                    onError("Voice input shuru nahi ho paya. Kripya Hindi ya Hinglish me type karein.")
                }
            }
        }
    }

    fun stopListening(deliverPartial: Boolean = false) {
        runOnMain {
            cancelReadyWatchdog()
            try {
                if (isCurrentlyListening) {
                    if (deliverPartial) {
                        speechRecognizer?.stopListening()
                    } else {
                        speechRecognizer?.cancel()
                    }
                }
            } catch (e: Throwable) {
                Log.w(TAG, "Error stopping SpeechRecognizer", e)
            } finally {
                isCurrentlyListening = false
                isReadyForSpeech = false
                onListeningChanged(false)
                onRmsLevelChanged(0f)
                val captured = lastPartialText.trim()
                lastPartialText = ""
                onPartialText("")
                if (deliverPartial && captured.isNotBlank() && !deliveredFinalForSession) {
                    deliveredFinalForSession = true
                    consecutiveNoAudioFailures = 0
                    onFinalText(captured)
                }
            }
        }
    }

    fun destroy() {
        runOnMain {
            cancelReadyWatchdog()
            destroyInternal()
        }
    }

    private fun scheduleReadyWatchdog() {
        cancelReadyWatchdog()
        val runnable = Runnable {
            if (isCurrentlyListening && !isReadyForSpeech) {
                Log.w(TAG, "SpeechRecognizer did not become ready within ${READY_TIMEOUT_MS}ms; falling back")
                destroyInternal()
                onListeningChanged(false)
                onRmsLevelChanged(0f)
                if (onFallbackToSystemDialog != null && canLaunchSystemVoiceDialog(context)) {
                    onFallbackToSystemDialog.invoke()
                } else {
                    onError("Mic shuru hone me samay lag raha hai. Google Mic Popup ya typing use karein.")
                }
            }
        }
        readyWatchdog = runnable
        mainHandler.postDelayed(runnable, READY_TIMEOUT_MS)
    }

    private fun cancelReadyWatchdog() {
        readyWatchdog?.let { mainHandler.removeCallbacks(it) }
        readyWatchdog = null
    }

    private fun destroyInternal() {
        try {
            isCurrentlyListening = false
            isReadyForSpeech = false
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        } catch (e: Throwable) {
            Log.w(TAG, "Error destroying SpeechRecognizer", e)
        } finally {
            speechRecognizer = null
        }
    }

    private fun createRecognizerInstance(): SpeechRecognizer {
        return if (SpeechRecognizer.isRecognitionAvailable(appContext)) {
            SpeechRecognizer.createSpeechRecognizer(appContext)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            SpeechRecognizer.isOnDeviceRecognitionAvailable(appContext)
        ) {
            SpeechRecognizer.createOnDeviceSpeechRecognizer(appContext)
        } else {
            SpeechRecognizer.createSpeechRecognizer(appContext)
        }
    }

    private fun createListener(): RecognitionListener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            cancelReadyWatchdog()
            isReadyForSpeech = true
            isCurrentlyListening = true
            onListeningChanged(true)
        }

        override fun onBeginningOfSpeech() {
            cancelReadyWatchdog()
            isReadyForSpeech = true
            isCurrentlyListening = true
            onListeningChanged(true)
        }

        override fun onRmsChanged(rmsdB: Float) {
            val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
            onRmsLevelChanged(normalized)
        }

        override fun onBufferReceived(buffer: ByteArray?) = Unit

        override fun onEndOfSpeech() {
            cancelReadyWatchdog()
            isCurrentlyListening = false
            onListeningChanged(false)
            onRmsLevelChanged(0f)
        }

        override fun onError(error: Int) {
            cancelReadyWatchdog()
            isCurrentlyListening = false
            isReadyForSpeech = false
            onListeningChanged(false)
            onRmsLevelChanged(0f)

            val salvagedPartial = lastPartialText.trim()
            lastPartialText = ""
            onPartialText("")

            if (salvagedPartial.isNotBlank() && !deliveredFinalForSession &&
                (error == SpeechRecognizer.ERROR_NO_MATCH || error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT)
            ) {
                deliveredFinalForSession = true
                consecutiveNoAudioFailures = 0
                onFinalText(salvagedPartial)
                return
            }

            if (error == SpeechRecognizer.ERROR_NO_MATCH ||
                error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT
            ) {
                consecutiveNoAudioFailures += 1
            }

            needsRecreate = true

            // If hi-IN isn't available locally, retry once silently with en-IN before popup fallback
            if ((error == SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED ||
                    error == SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE) &&
                !triedLocaleFallbackThisSession &&
                !languageTag.equals("en-IN", ignoreCase = true)
            ) {
                triedLocaleFallbackThisSession = true
                Log.w(TAG, "Voice locale $languageTag unavailable (error=$error); retrying with en-IN")
                runOnMain {
                    try {
                        destroyInternal()
                        speechRecognizer = createRecognizerInstance().apply {
                            setRecognitionListener(createListener())
                        }
                        val fallbackIntent = buildRecognitionIntent(
                            callingPackage = appContext.packageName,
                            languageTag = "en-IN"
                        )
                        isCurrentlyListening = true
                        onListeningChanged(true)
                        scheduleReadyWatchdog()
                        speechRecognizer?.startListening(fallbackIntent)
                    } catch (_: Throwable) {
                        if (onFallbackToSystemDialog != null && canLaunchSystemVoiceDialog(context)) {
                            onFallbackToSystemDialog.invoke()
                        }
                    }
                }
                return
            }

            val shouldOfferSystemFallback = error == SpeechRecognizer.ERROR_CLIENT ||
                error == SpeechRecognizer.ERROR_SERVER ||
                error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY ||
                error == SpeechRecognizer.ERROR_AUDIO ||
                error == SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED ||
                error == SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE ||
                ((error == SpeechRecognizer.ERROR_NO_MATCH || error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT) &&
                    consecutiveNoAudioFailures >= 2)

            if (shouldOfferSystemFallback &&
                onFallbackToSystemDialog != null &&
                canLaunchSystemVoiceDialog(context)
            ) {
                consecutiveNoAudioFailures = 0
                Log.w(TAG, "In-app SpeechRecognizer error=$error; falling back to system voice dialog")
                onFallbackToSystemDialog.invoke()
                return
            }

            val message = when (error) {
                SpeechRecognizer.ERROR_AUDIO ->
                    "Mic audio record nahi ho paya. Neeche 'Google Mic Popup से बोलें' try karein ya type karein."
                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                    "Mic permission nahi mili. Settings se mic allow karein ya Hindi/Hinglish me type karein."
                SpeechRecognizer.ERROR_NETWORK,
                SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                    "Voice input ke liye internet zaroori hai. Kripya network check karein ya type karein."
                SpeechRecognizer.ERROR_NO_MATCH,
                SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
                    "Aawaz clear nahi sunai di. Dobara mic dabayein ya 'Google Mic Popup से बोलें' use karein."
                SpeechRecognizer.ERROR_RECOGNIZER_BUSY ->
                    "Voice service abhi busy hai. 1 second baad dobara koshish karein."
                SpeechRecognizer.ERROR_SERVER ->
                    "Voice server se sampark nahi ho paya. Kripya dobara try karein ya type karein."
                SpeechRecognizer.ERROR_CLIENT ->
                    "Voice service reset ho rahi hai. Dobara Mic button dabayein."
                else ->
                    "Voice input uplabdh nahi ho paya (Code $error). Kripya Hindi ya Hinglish me type karein."
            }
            onError(message)
        }

        override fun onResults(results: Bundle?) {
            cancelReadyWatchdog()
            isCurrentlyListening = false
            isReadyForSpeech = false
            onListeningChanged(false)
            onRmsLevelChanged(0f)
            onPartialText("")
            val spoken = results
                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
                .ifBlank { lastPartialText.trim() }
            lastPartialText = ""
            if (spoken.isNotBlank() && !deliveredFinalForSession) {
                deliveredFinalForSession = true
                consecutiveNoAudioFailures = 0
                onFinalText(spoken)
            } else if (!deliveredFinalForSession) {
                consecutiveNoAudioFailures += 1
                onError("Aawaz samajh nahi aayi. Kripya dobara bolein ya 'Google Mic Popup से बोलें' use karein.")
            }
        }

        override fun onPartialResults(partialResults: Bundle?) {
            val partial = partialResults
                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
            if (partial.isNotBlank()) {
                lastPartialText = partial
                onPartialText(partial)
            }
        }

        override fun onEvent(eventType: Int, params: Bundle?) = Unit
    }

    private fun runOnMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
        }
    }

    companion object {
        private const val TAG = "HindiVoiceRecognizer"
        private const val READY_TIMEOUT_MS = 5_000L

        fun buildRecognitionIntent(
            callingPackage: String,
            promptHindi: String = "Hindi ya Hinglish me apni samasya bolein...",
            languageTag: String = "hi-IN"
        ): Intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            val raw = languageTag.trim()
            val resolvedTag = if (raw.isBlank() || raw.startsWith("ur", ignoreCase = true)) "hi-IN" else raw
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, callingPackage)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, resolvedTag)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, resolvedTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            putExtra(RecognizerIntent.EXTRA_PROMPT, promptHindi)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 1200L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 1500L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 1100L)
        }

        fun canLaunchSystemVoiceDialog(context: Context): Boolean {
            return try {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                intent.resolveActivity(context.packageManager) != null
            } catch (_: Throwable) {
                false
            }
        }
    }
}
