package com.example.util

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log

/**
 * Wraps Android's native SpeechRecognizer configured for Hindi / Hinglish ("hi-IN")
 * with live partial results and safe lifecycle management.
 */
class HindiVoiceRecognizer(
    private val context: Context,
    private val onListeningChanged: (Boolean) -> Unit,
    private val onPartialText: (String) -> Unit,
    private val onFinalText: (String) -> Unit,
    private val onError: (String) -> Unit
) {
    private var speechRecognizer: SpeechRecognizer? = null
    private var isCurrentlyListening = false

    val isAvailable: Boolean
        get() = SpeechRecognizer.isRecognitionAvailable(context)

    fun startListening() {
        if (!isAvailable) {
            onError("Is device par voice recognition uplabdh nahi hai. Kripya Hindi ya Hinglish me type karein.")
            return
        }

        try {
            if (speechRecognizer == null) {
                speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                    setRecognitionListener(createListener())
                }
            } else if (isCurrentlyListening) {
                speechRecognizer?.cancel()
            }

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "hi-IN")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 2200L)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 1800L)
            }

            isCurrentlyListening = true
            onListeningChanged(true)
            onPartialText("")
            speechRecognizer?.startListening(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start Hindi SpeechRecognizer", e)
            isCurrentlyListening = false
            onListeningChanged(false)
            onError("Voice input shuru nahi ho paya. Kripya Hindi ya Hinglish me type karein.")
        }
    }

    fun stopListening() {
        try {
            if (isCurrentlyListening) {
                speechRecognizer?.stopListening()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error stopping SpeechRecognizer", e)
        } finally {
            isCurrentlyListening = false
            onListeningChanged(false)
        }
    }

    fun destroy() {
        try {
            isCurrentlyListening = false
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        } catch (e: Exception) {
            Log.w(TAG, "Error destroying SpeechRecognizer", e)
        } finally {
            speechRecognizer = null
        }
    }

    private fun createListener(): RecognitionListener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            isCurrentlyListening = true
            onListeningChanged(true)
        }

        override fun onBeginningOfSpeech() {
            isCurrentlyListening = true
            onListeningChanged(true)
        }

        override fun onRmsChanged(rmsdB: Float) = Unit

        override fun onBufferReceived(buffer: ByteArray?) = Unit

        override fun onEndOfSpeech() {
            isCurrentlyListening = false
            onListeningChanged(false)
        }

        override fun onError(error: Int) {
            isCurrentlyListening = false
            onListeningChanged(false)
            onPartialText("")
            val message = when (error) {
                SpeechRecognizer.ERROR_AUDIO ->
                    "Mic audio record nahi ho paya. Kripya dobara try karein ya type karein."
                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                    "Mic permission nahi mili. Settings se mic allow karein ya Hindi/Hinglish me type karein."
                SpeechRecognizer.ERROR_NETWORK,
                SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                    "Voice input ke liye internet zaroori hai. Kripya network check karein ya type karein."
                SpeechRecognizer.ERROR_NO_MATCH,
                SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
                    "Aawaz clear nahi sunai di. Kripya mic dabakar thoda saaf bolein ya type karein."
                SpeechRecognizer.ERROR_RECOGNIZER_BUSY ->
                    "Voice service abhi busy hai. 2 second baad dobara koshish karein."
                SpeechRecognizer.ERROR_SERVER ->
                    "Voice server se sampark nahi ho paya. Kripya Hindi ya Hinglish me type karein."
                SpeechRecognizer.ERROR_CLIENT -> return
                else ->
                    "Voice input uplabdh nahi ho paya. Kripya Hindi ya Hinglish me type karein."
            }
            onError(message)
        }

        override fun onResults(results: Bundle?) {
            isCurrentlyListening = false
            onListeningChanged(false)
            onPartialText("")
            val spoken = results
                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
            if (spoken.isNotBlank()) {
                onFinalText(spoken)
            } else {
                onError("Aawaz samajh nahi aayi. Kripya dobara bolein ya type karein.")
            }
        }

        override fun onPartialResults(partialResults: Bundle?) {
            val partial = partialResults
                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
            if (partial.isNotBlank()) {
                onPartialText(partial)
            }
        }

        override fun onEvent(eventType: Int, params: Bundle?) = Unit
    }

    private companion object {
        const val TAG = "HindiVoiceRecognizer"
    }
}
