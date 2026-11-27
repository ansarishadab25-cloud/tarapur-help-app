package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import java.util.Locale
import java.util.UUID

/**
 * Lifecycle-safe Android TextToSpeech wrapper tuned for Hindi ("hi-IN") and Indian Hinglish.
 * - Selects an installed local Hindi ("hi-IN") voice whenever available.
 * - If a device/emulator only has an English TTS voice installed, automatically transliterates
 *   Devanagari Hindi into phonetic Hinglish so the engine reads every response aloud clearly
 *   instead of silently skipping Devanagari characters.
 * - Requests transient AudioFocus so speech routes reliably to the speaker.
 */
class HindiTextToSpeechManager(
    context: Context,
    private val onReadyChanged: (Boolean) -> Unit = {},
    private val onSpeakingChanged: (Boolean) -> Unit = {},
    private val onError: (String?) -> Unit = {}
) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private var focusRequest: AudioFocusRequest? = null

    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private var isInitializing = false
    private var isDestroyed = false
    private var isActiveVoiceHindi = false
    private var triedGoogleEngineFallback = false
    private var preferredLanguageTag: String = "hi-IN"
    private var speechRate: Float = 0.95f
    private var pendingSpeechText: String? = null
    private var lastAttemptedRawText: String? = null
    private var retriedCurrentUtterance = false
    private var activeUtteranceId: String? = null
    private var speakingWatchdog: Runnable? = null

    init {
        initializeTts(enginePackage = null)
    }

    private fun initializeTts(enginePackage: String? = null) {
        if (isDestroyed || isInitializing) return
        isInitializing = true
        try {
            tts?.shutdown()
        } catch (_: Throwable) {
        }
        val initListener = TextToSpeech.OnInitListener { status ->
            isInitializing = false
            if (isDestroyed) return@OnInitListener
            if (status == TextToSpeech.SUCCESS) {
                try {
                    configureEngine()
                    isInitialized = true
                    postMain {
                        onReadyChanged(true)
                        onError(null)
                        val queued = pendingSpeechText
                        if (!queued.isNullOrBlank()) {
                            pendingSpeechText = null
                            speak(queued)
                        }
                    }
                } catch (e: Throwable) {
                    Log.e(TAG, "Error configuring TTS engine", e)
                    isInitialized = false
                    retryGoogleTtsOrFail(enginePackage)
                }
            } else {
                isInitialized = false
                Log.e(TAG, "TextToSpeech init failed with status=$status (engine=$enginePackage)")
                retryGoogleTtsOrFail(enginePackage)
            }
        }

        try {
            tts = if (enginePackage.isNullOrBlank()) {
                TextToSpeech(appContext, initListener)
            } else {
                TextToSpeech(appContext, initListener, enginePackage)
            }
        } catch (e: Throwable) {
            isInitializing = false
            Log.e(TAG, "Failed to create TextToSpeech instance (engine=$enginePackage)", e)
            retryGoogleTtsOrFail(enginePackage)
        }
    }

    private fun retryGoogleTtsOrFail(failedEngine: String?) {
        if (failedEngine == null && !triedGoogleEngineFallback) {
            triedGoogleEngineFallback = true
            postMain { initializeTts(enginePackage = GOOGLE_TTS_PACKAGE) }
            return
        }
        postMain {
            onReadyChanged(false)
            onSpeakingChanged(false)
            onError("Phone me Text-to-Speech (TTS) engine uplabdh nahi hai. Settings -> Accessibility -> Text-to-speech check karein.")
        }
    }

    private fun configureEngine() {
        val engine = tts ?: return
        try {
            engine.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
        } catch (e: Throwable) {
            Log.w(TAG, "Unable to set TTS AudioAttributes", e)
        }

        applyLanguageSelection(engine)
        runCatching { engine.setSpeechRate(speechRate) }
        runCatching { engine.setPitch(1.0f) }

        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                postMain {
                    onSpeakingChanged(true)
                    onError(null)
                }
            }

            override fun onDone(utteranceId: String?) {
                if (utteranceId == activeUtteranceId || activeUtteranceId == null) {
                    cancelSpeakingWatchdog()
                    abandonAudioFocus()
                    postMain {
                        onSpeakingChanged(false)
                    }
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                handleUtteranceFailure(utteranceId, -1)
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                Log.e(TAG, "TTS utterance error code=$errorCode")
                handleUtteranceFailure(utteranceId, errorCode)
            }

            override fun onStop(utteranceId: String?, interrupted: Boolean) {
                if (!interrupted) {
                    cancelSpeakingWatchdog()
                    abandonAudioFocus()
                    postMain { onSpeakingChanged(false) }
                }
            }
        })
    }

    private fun handleUtteranceFailure(utteranceId: String?, errorCode: Int) {
        cancelSpeakingWatchdog()
        val retryText = lastAttemptedRawText
        if (!retriedCurrentUtterance && !retryText.isNullOrBlank() && tts != null && !isDestroyed) {
            retriedCurrentUtterance = true
            postMain {
                tts?.let { engine ->
                    selectFallbackLanguage(engine, Locale("en", "IN"))
                    speakInternal(engine, retryText, forcePhoneticFallback = !isActiveVoiceHindi)
                }
            }
            return
        }
        abandonAudioFocus()
        postMain {
            onSpeakingChanged(false)
            onError(
                if (errorCode >= 0) {
                    "Awaaz bolne me dikkat aayi (Code $errorCode). Phone ka media volume aur Google Speech Services check karein."
                } else {
                    "Awaaz bolne me dikkat aayi. Phone ka media volume check karein."
                }
            )
        }
    }

    private fun applyLanguageSelection(engine: TextToSpeech) {
        val safeTag = if (preferredLanguageTag.isBlank() || preferredLanguageTag.startsWith("ur", ignoreCase = true)) {
            "hi-IN"
        } else {
            preferredLanguageTag
        }
        val targetLocale = Locale.forLanguageTag(safeTag)
        // First try standard setLanguage — most reliable across Indian OEM ROMs & Google Speech Services
        val directLangResult = runCatching { engine.setLanguage(targetLocale) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
        if (directLangResult != TextToSpeech.LANG_MISSING_DATA && directLangResult != TextToSpeech.LANG_NOT_SUPPORTED) {
            val bestVoice = pickBestInstalledVoice(engine, targetLocale)
            if (bestVoice != null) {
                val voiceResult = runCatching { engine.setVoice(bestVoice) }.getOrDefault(TextToSpeech.ERROR)
                if (voiceResult == TextToSpeech.SUCCESS) {
                    isActiveVoiceHindi = bestVoice.locale.language.equals("hi", ignoreCase = true)
                    Log.d(TAG, "Selected TTS voice: ${bestVoice.name} (${bestVoice.locale}), hindi=$isActiveVoiceHindi")
                    return
                }
            }
            isActiveVoiceHindi = targetLocale.language.equals("hi", ignoreCase = true)
            Log.d(TAG, "Selected TTS language directly: $targetLocale (hindi=$isActiveVoiceHindi)")
            return
        }

        // Otherwise probe installed local voices before falling back to safe English/Hindi locales
        val selectedVoice = pickBestInstalledVoice(engine, targetLocale)
        if (selectedVoice != null) {
            val voiceResult = runCatching { engine.setVoice(selectedVoice) }.getOrDefault(TextToSpeech.ERROR)
            if (voiceResult == TextToSpeech.SUCCESS) {
                isActiveVoiceHindi = selectedVoice.locale.language.equals("hi", ignoreCase = true)
                Log.d(TAG, "Selected fallback TTS voice: ${selectedVoice.name} (${selectedVoice.locale}), hindi=$isActiveVoiceHindi")
                return
            }
        }
        selectFallbackLanguage(engine, targetLocale)
    }

    private fun pickBestInstalledVoice(engine: TextToSpeech, targetLocale: Locale): Voice? {
        val voices = try {
            engine.voices.orEmpty()
        } catch (_: Throwable) {
            emptySet()
        }
        if (voices.isEmpty()) return null

        val usable = voices.filter { voice ->
            val features = voice.features.orEmpty()
            TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED !in features &&
                !voice.isNetworkConnectionRequired &&
                !voice.locale.language.equals("ur", ignoreCase = true)
        }
        if (usable.isEmpty()) return null

        val targetLang = targetLocale.language
        val targetCountry = targetLocale.country

        return usable.firstOrNull {
            it.locale.language.equals(targetLang, ignoreCase = true) &&
                (targetCountry.isBlank() || it.locale.country.equals(targetCountry, ignoreCase = true))
        } ?: usable.firstOrNull {
            it.locale.language.equals(targetLang, ignoreCase = true)
        } ?: usable.firstOrNull {
            it.locale.language.equals("hi", ignoreCase = true)
        } ?: usable.firstOrNull {
            it.locale.language.equals("en", ignoreCase = true) &&
                it.locale.country.equals("IN", ignoreCase = true)
        } ?: usable.firstOrNull {
            it.locale.language.equals("en", ignoreCase = true)
        } ?: usable.firstOrNull()
    }

    private fun selectFallbackLanguage(engine: TextToSpeech, targetLocale: Locale) {
        val preferredLocales = listOf(
            targetLocale,
            Locale("hi", "IN"),
            Locale("en", "IN"),
            Locale.getDefault(),
            Locale.US
        )
            .filterNot { it.language.equals("ur", ignoreCase = true) }
            .distinct()
        isActiveVoiceHindi = false
        for (locale in preferredLocales) {
            val result = try {
                engine.setLanguage(locale)
            } catch (_: Throwable) {
                TextToSpeech.LANG_NOT_SUPPORTED
            }
            if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                isActiveVoiceHindi = locale.language.equals("hi", ignoreCase = true)
                Log.d(TAG, "Selected TTS locale: $locale (hindi=$isActiveVoiceHindi)")
                break
            }
        }
    }

    fun setLanguageTag(languageTag: String) {
        val raw = languageTag.trim()
        val clean = if (raw.isBlank() || raw.startsWith("ur", ignoreCase = true)) "hi-IN" else raw
        preferredLanguageTag = clean
        if (isInitialized) {
            tts?.let { runCatching { applyLanguageSelection(it) } }
        }
    }

    fun setSpeechRate(rate: Float) {
        val clamped = rate.coerceIn(0.5f, 1.75f)
        speechRate = clamped
        if (isInitialized) {
            try {
                tts?.setSpeechRate(clamped)
            } catch (e: Throwable) {
                Log.w(TAG, "Failed to update TTS speech rate", e)
            }
        }
    }

    fun speak(rawText: String) {
        if (isDestroyed) return
        val cleaned = sanitizeForSpeech(rawText)
        if (cleaned.isBlank()) return
        lastAttemptedRawText = cleaned
        retriedCurrentUtterance = false

        if (!isInitialized || tts == null) {
            pendingSpeechText = cleaned
            if (!isInitializing) {
                initializeTts(enginePackage = null)
            }
            return
        }

        val engine = tts ?: return
        speakInternal(engine, cleaned, forcePhoneticFallback = false)
    }

    private fun speakInternal(
        engine: TextToSpeech,
        cleaned: String,
        forcePhoneticFallback: Boolean
    ) {
        try {
            val currentVolume = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: -1
            if (currentVolume == 0) {
                postMain {
                    onError("Phone ka Media Volume 0 (Mute) hai — awaaz sunne ke liye volume badhayein.")
                }
            } else {
                postMain { onError(null) }
            }

            requestAudioFocus()
            runCatching { engine.setSpeechRate(speechRate) }

            val speakableText = if (isActiveVoiceHindi && !forcePhoneticFallback) {
                cleaned
            } else {
                transliterateDevanagariToPhonetic(cleaned)
            }

            val maxLen = TextToSpeech.getMaxSpeechInputLength().coerceAtLeast(1000)
            val chunks = splitIntoChunks(speakableText, maxLen - 50)
            val params = Bundle().apply {
                putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_MUSIC)
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
            }

            chunks.forEachIndexed { index, chunk ->
                val utteranceId = "tarapur_ai_${UUID.randomUUID()}"
                if (index == chunks.lastIndex) {
                    activeUtteranceId = utteranceId
                }
                val queueMode = if (index == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
                val result = engine.speak(chunk, queueMode, params, utteranceId)
                if (result == TextToSpeech.ERROR) {
                    Log.e(TAG, "TTS speak() returned ERROR on chunk $index")
                    if (!forcePhoneticFallback) {
                        selectFallbackLanguage(engine, Locale("en", "IN"))
                        speakInternal(engine, cleaned, forcePhoneticFallback = true)
                        return
                    }
                    abandonAudioFocus()
                    postMain {
                        onSpeakingChanged(false)
                        onError("Awaaz play nahi ho payi. Kripya phone me Google Speech Services enable karein.")
                    }
                    return
                }
            }
            scheduleSpeakingWatchdog(speakableText.length)
            postMain { onSpeakingChanged(true) }
        } catch (e: Throwable) {
            Log.e(TAG, "Exception while speaking TTS", e)
            cancelSpeakingWatchdog()
            abandonAudioFocus()
            postMain {
                onSpeakingChanged(false)
                onError("Awaaz bolne me takniki samasya aayi.")
            }
        }
    }

    private fun scheduleSpeakingWatchdog(charCount: Int) {
        cancelSpeakingWatchdog()
        val estimatedMs = ((charCount * 95L) / speechRate.coerceAtLeast(0.5f)).toLong().coerceIn(8_000L, 45_000L)
        val runnable = Runnable {
            if (!isDestroyed) {
                abandonAudioFocus()
                onSpeakingChanged(false)
            }
        }
        speakingWatchdog = runnable
        mainHandler.postDelayed(runnable, estimatedMs)
    }

    private fun cancelSpeakingWatchdog() {
        speakingWatchdog?.let { mainHandler.removeCallbacks(it) }
        speakingWatchdog = null
    }

    fun stop() {
        cancelSpeakingWatchdog()
        pendingSpeechText = null
        activeUtteranceId = null
        try {
            tts?.stop()
        } catch (e: Throwable) {
            Log.w(TAG, "Error stopping TTS", e)
        } finally {
            abandonAudioFocus()
            postMain { onSpeakingChanged(false) }
        }
    }

    fun destroy() {
        isDestroyed = true
        cancelSpeakingWatchdog()
        pendingSpeechText = null
        activeUtteranceId = null
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (e: Throwable) {
            Log.w(TAG, "Error shutting down TTS", e)
        } finally {
            abandonAudioFocus()
            tts = null
            isInitialized = false
            isInitializing = false
        }
    }

    private fun requestAudioFocus() {
        val am = audioManager ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    .build()
                focusRequest = request
                am.requestAudioFocus(request)
            } else {
                @Suppress("DEPRECATION")
                am.requestAudioFocus(
                    null,
                    AudioManager.STREAM_MUSIC,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
                )
            }
        } catch (e: Exception) {
            Log.w(TAG, "Audio focus request skipped", e)
        }
    }

    private fun abandonAudioFocus() {
        val am = audioManager ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                focusRequest?.let { am.abandonAudioFocusRequest(it) }
                focusRequest = null
            } else {
                @Suppress("DEPRECATION")
                am.abandonAudioFocus(null)
            }
        } catch (_: Exception) {
        }
    }

    private fun sanitizeForSpeech(text: String): String {
        return text
            .replace(Regex("https?://\\S+"), "")
            .replace(Regex("[*_`#~•|]+"), " ")
            .replace("\n", ". ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun transliterateDevanagariToPhonetic(input: String): String {
        if (input.none { it in '\u0900'..'\u097F' }) return input
        val sb = StringBuilder(input.length + 32)
        var i = 0
        while (i < input.length) {
            val ch = input[i]
            val consonant = DEVANAGARI_CONSONANTS[ch]
            if (consonant != null) {
                sb.append(consonant)
                val next = input.getOrNull(i + 1)
                when {
                    next == '\u094D' -> {
                        // Halant/virama suppresses inherent 'a'
                        i += 2
                        continue
                    }
                    next != null && DEVANAGARI_MATRAS.containsKey(next) -> {
                        sb.append(DEVANAGARI_MATRAS[next])
                        i += 2
                        continue
                    }
                    next == '\u093C' -> {
                        // Nukta
                        val afterNukta = input.getOrNull(i + 2)
                        if (afterNukta != null && DEVANAGARI_MATRAS.containsKey(afterNukta)) {
                            sb.append(DEVANAGARI_MATRAS[afterNukta])
                            i += 3
                            continue
                        } else if (afterNukta == '\u094D') {
                            i += 3
                            continue
                        } else {
                            sb.append('a')
                            i += 2
                            continue
                        }
                    }
                    else -> {
                        // Append inherent 'a' unless at end of word
                        val isWordEnd = next == null || next.isWhitespace() || next in ".,!?;:।-()/\""
                        if (!isWordEnd) {
                            sb.append('a')
                        }
                    }
                }
                i += 1
            } else {
                val mapped = DEVANAGARI_VOWELS_AND_SIGNS[ch]
                if (mapped != null) {
                    sb.append(mapped)
                } else {
                    sb.append(ch)
                }
                i += 1
            }
        }
        return sb.toString().replace(Regex("\\s+"), " ").trim()
    }

    private fun splitIntoChunks(text: String, maxChunkLen: Int): List<String> {
        if (text.length <= maxChunkLen) return listOf(text)
        val result = mutableListOf<String>()
        var remaining = text
        while (remaining.length > maxChunkLen) {
            var splitIdx = remaining.lastIndexOf('.', maxChunkLen)
            if (splitIdx < maxChunkLen / 2) {
                splitIdx = remaining.lastIndexOf('।', maxChunkLen)
            }
            if (splitIdx < maxChunkLen / 2) {
                splitIdx = remaining.lastIndexOf(' ', maxChunkLen)
            }
            if (splitIdx <= 0) splitIdx = maxChunkLen
            result.add(remaining.substring(0, splitIdx).trim())
            remaining = remaining.substring(splitIdx).trim()
        }
        if (remaining.isNotBlank()) {
            result.add(remaining)
        }
        return result
    }

    private fun postMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
        }
    }

    private companion object {
        const val TAG = "HindiTextToSpeech"
        const val GOOGLE_TTS_PACKAGE = "com.google.android.tts"

        val DEVANAGARI_CONSONANTS = mapOf(
            'क' to "k", 'ख' to "kh", 'ग' to "g", 'घ' to "gh", 'ङ' to "ng",
            'च' to "ch", 'छ' to "chh", 'ज' to "j", 'झ' to "jh", 'ञ' to "ny",
            'ट' to "t", 'ठ' to "th", 'ड' to "d", 'ढ' to "dh", 'ण' to "n",
            'त' to "t", 'थ' to "th", 'द' to "d", 'ध' to "dh", 'न' to "n",
            'प' to "p", 'फ' to "ph", 'ब' to "b", 'भ' to "bh", 'म' to "m",
            'य' to "y", 'र' to "r", 'ल' to "l", 'व' to "v",
            'श' to "sh", 'ष' to "sh", 'स' to "s", 'ह' to "h",
            '\u095C' to "r", '\u095D' to "rh", '\u0958' to "k", '\u0959' to "kh",
            '\u095A' to "g", '\u095B' to "z", '\u095E' to "f"
        )

        val DEVANAGARI_MATRAS = mapOf(
            'ा' to "aa", 'ि' to "i", 'ी' to "ee", 'ु' to "u", 'ू' to "oo",
            'ृ' to "ri", 'े' to "e", 'ै' to "ai", 'ो' to "o", 'ौ' to "au",
            'ॅ' to "e", 'ॉ' to "o"
        )

        val DEVANAGARI_VOWELS_AND_SIGNS = mapOf(
            'अ' to "a", 'आ' to "aa", 'इ' to "i", 'ई' to "ee", 'उ' to "u", 'ऊ' to "oo",
            'ऋ' to "ri", 'ए' to "e", 'ऐ' to "ai", 'ओ' to "o", 'औ' to "au",
            'ं' to "n", 'ँ' to "n", 'ः' to "h", '।' to ". ", '॥' to ". ",
            '०' to "0", '१' to "1", '२' to "2", '३' to "3", '४' to "4",
            '५' to "5", '६' to "6", '७' to "7", '८' to "8", '९' to "9"
        )
    }
}
