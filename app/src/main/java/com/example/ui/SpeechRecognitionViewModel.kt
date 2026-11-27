package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.util.HindiTextToSpeechManager
import com.example.util.HindiVoiceRecognizer
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private val Context.aiVoiceSettingsDataStore by preferencesDataStore(name = "tarapur_ai_voice_settings")
private val KEY_TTS_SPEECH_RATE = floatPreferencesKey("tts_speech_rate")
private val KEY_AUTO_SPEAK = booleanPreferencesKey("auto_speak_enabled")
private val KEY_RECOGNITION_LANG = stringPreferencesKey("recognition_language_tag")
private val KEY_TTS_LANG = stringPreferencesKey("tts_language_tag")

enum class VoiceLanguageOption(
    val tag: String,
    val displayLabel: String,
    val subtitle: String,
    val samplePreviewText: String
) {
    HINDI_IN(
        tag = "hi-IN",
        displayLabel = "हिन्दी (भारत)",
        subtitle = "Hindi / Hinglish — Tarapur & Bihar (Recommended)",
        samplePreviewText = "नमस्ते, मैं ए आई तारापुर सहायक हूँ। आप बोलकर या लिखकर अपनी सरकारी सेवा की जानकारी ले सकते हैं।"
    ),
    ENGLISH_IN(
        tag = "en-IN",
        displayLabel = "English (India)",
        subtitle = "Indian English & Hinglish queries",
        samplePreviewText = "Hello, I am AI Tarapur Sahayak. Speak or type any Tarapur or Bihar citizen service question."
    ),
    BENGALI_IN(
        tag = "bn-IN",
        displayLabel = "বাংলা (भारत)",
        subtitle = "Bengali (India)",
        samplePreviewText = "নমস্কার, আমি এ আই তারাপুর সহায়ক। আপনি বলে বা লিখে আপনার প্রশ্ন করতে পারেন।"
    ),
    ENGLISH_US(
        tag = "en-US",
        displayLabel = "English (US)",
        subtitle = "Standard Global English",
        samplePreviewText = "Hello, I am AI Tarapur Sahayak, ready to assist you with local public services."
    );

    companion object {
        fun fromTag(tag: String?): VoiceLanguageOption {
            val clean = tag?.trim().orEmpty()
            if (clean.isBlank() || clean.startsWith("ur", ignoreCase = true)) {
                return HINDI_IN
            }
            return entries.firstOrNull { it.tag.equals(clean, ignoreCase = true) } ?: HINDI_IN
        }
    }
}

data class SpeechRecognitionUiState(
    val queryText: String = "",
    val isListening: Boolean = false,
    val partialTranscript: String = "",
    val micRmsLevel: Float = 0f,
    val voiceError: String? = null,
    val isVoiceAvailable: Boolean = false,
    val canUseSystemVoiceDialog: Boolean = false,
    val micPermissionDenied: Boolean = false,
    val pendingSystemVoiceDialog: Boolean = false,
    val isTtsReady: Boolean = false,
    val isSpeaking: Boolean = false,
    val autoSpeakEnabled: Boolean = true,
    val ttsSpeechRate: Float = 0.95f,
    val recognitionLanguageTag: String = VoiceLanguageOption.HINDI_IN.tag,
    val ttsLanguageTag: String = VoiceLanguageOption.HINDI_IN.tag,
    val ttsError: String? = null
)

/**
 * ViewModel dedicated to Android SpeechRecognizer events (converting voice input into text commands
 * injected directly into the AI chatbot query state), Android TextToSpeech playback, and persistent
 * AI Voice Settings (speech recognition language, TTS language, and speech rate).
 */
class SpeechRecognitionViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext

    private val _uiState = MutableStateFlow(
        SpeechRecognitionUiState(
            canUseSystemVoiceDialog = HindiVoiceRecognizer.canLaunchSystemVoiceDialog(appContext)
        )
    )
    val uiState: StateFlow<SpeechRecognitionUiState> = _uiState.asStateFlow()

    // Emits finalized spoken commands so the UI/chatbot triggers AI search immediately
    private val _spokenCommandEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val spokenCommandEvents: SharedFlow<String> = _spokenCommandEvents.asSharedFlow()

    private var lastSpokenResultKey: String? = null
    private var pendingListenJob: Job? = null

    private val ttsManager = HindiTextToSpeechManager(
        context = appContext,
        onReadyChanged = { ready ->
            _uiState.update { it.copy(isTtsReady = ready) }
        },
        onSpeakingChanged = { speaking ->
            _uiState.update { it.copy(isSpeaking = speaking) }
        },
        onError = { err ->
            _uiState.update { it.copy(ttsError = err) }
        }
    )

    private val voiceRecognizer = HindiVoiceRecognizer(
        context = appContext,
        onListeningChanged = { listening ->
            _uiState.update {
                it.copy(
                    isListening = listening,
                    micRmsLevel = if (listening) it.micRmsLevel else 0f
                )
            }
        },
        onPartialText = { partial ->
            _uiState.update { it.copy(partialTranscript = partial) }
        },
        onFinalText = { spokenText ->
            handleRecognizedCommand(spokenText)
        },
        onError = { errMsg ->
            _uiState.update {
                it.copy(
                    isListening = false,
                    micRmsLevel = 0f,
                    voiceError = errMsg
                )
            }
        },
        onRmsLevelChanged = { rms ->
            _uiState.update { it.copy(micRmsLevel = rms) }
        },
        onFallbackToSystemDialog = {
            _uiState.update {
                it.copy(
                    isListening = false,
                    micRmsLevel = 0f,
                    voiceError = null,
                    pendingSystemVoiceDialog = true
                )
            }
        }
    )

    init {
        _uiState.update {
            it.copy(
                isVoiceAvailable = voiceRecognizer.isAvailable,
                canUseSystemVoiceDialog = HindiVoiceRecognizer.canLaunchSystemVoiceDialog(appContext)
            )
        }
        viewModelScope.launch {
            val prefs = runCatching { appContext.aiVoiceSettingsDataStore.data.first() }.getOrNull()
            val savedRate = (prefs?.get(KEY_TTS_SPEECH_RATE) ?: 0.95f).coerceIn(0.5f, 1.75f)
            val savedAutoSpeak = prefs?.get(KEY_AUTO_SPEAK) ?: true
            val rawSttLang = prefs?.get(KEY_RECOGNITION_LANG)
            val rawTtsLang = prefs?.get(KEY_TTS_LANG)
            val savedSttLang = VoiceLanguageOption.fromTag(rawSttLang).tag
            val savedTtsLang = VoiceLanguageOption.fromTag(rawTtsLang).tag

            if ((rawSttLang != null && !rawSttLang.equals(savedSttLang, ignoreCase = true)) ||
                (rawTtsLang != null && !rawTtsLang.equals(savedTtsLang, ignoreCase = true))
            ) {
                runCatching {
                    appContext.aiVoiceSettingsDataStore.edit { mutablePrefs ->
                        mutablePrefs[KEY_RECOGNITION_LANG] = savedSttLang
                        mutablePrefs[KEY_TTS_LANG] = savedTtsLang
                    }
                }
            }

            ttsManager.setSpeechRate(savedRate)
            ttsManager.setLanguageTag(savedTtsLang)
            voiceRecognizer.setLanguageTag(savedSttLang)

            _uiState.update {
                it.copy(
                    ttsSpeechRate = savedRate,
                    autoSpeakEnabled = savedAutoSpeak,
                    recognitionLanguageTag = savedSttLang,
                    ttsLanguageTag = savedTtsLang
                )
            }
        }
    }

    fun updateQueryText(text: String) {
        _uiState.update {
            it.copy(
                queryText = text.take(400),
                voiceError = null
            )
        }
    }

    fun clearQueryAndStopAudio() {
        pendingListenJob?.cancel()
        pendingListenJob = null
        voiceRecognizer.stopListening(deliverPartial = false)
        ttsManager.stop()
        lastSpokenResultKey = null
        _uiState.update {
            it.copy(
                queryText = "",
                partialTranscript = "",
                voiceError = null,
                ttsError = null
            )
        }
    }

    fun startListeningWithPermissionGranted() {
        val wasSpeaking = _uiState.value.isSpeaking
        ttsManager.stop()
        voiceRecognizer.setLanguageTag(_uiState.value.recognitionLanguageTag)
        _uiState.update {
            it.copy(
                voiceError = null,
                micPermissionDenied = false,
                partialTranscript = ""
            )
        }
        pendingListenJob?.cancel()
        pendingListenJob = viewModelScope.launch {
            if (wasSpeaking) {
                delay(180L)
            }
            voiceRecognizer.startListening()
        }
    }

    fun stopListening(deliverPartial: Boolean = false) {
        pendingListenJob?.cancel()
        pendingListenJob = null
        voiceRecognizer.stopListening(deliverPartial = deliverPartial)
    }

    fun onMicPermissionDenied() {
        pendingListenJob?.cancel()
        pendingListenJob = null
        _uiState.update {
            it.copy(
                isListening = false,
                micPermissionDenied = true,
                voiceError = "Mic permission nahi mili. Settings se Microphone allow karein ya neeche Hindi/Hinglish me likhein."
            )
        }
    }

    fun requestSystemVoiceDialogFallback() {
        pendingListenJob?.cancel()
        pendingListenJob = null
        ttsManager.stop()
        voiceRecognizer.stopListening(deliverPartial = false)
        if (!_uiState.value.canUseSystemVoiceDialog) {
            _uiState.update {
                it.copy(
                    voiceError = "Is device par Google Voice service uplabdh nahi hai. Kripya neeche Hindi/Hinglish me likhein."
                )
            }
            return
        }
        _uiState.update { it.copy(voiceError = null, pendingSystemVoiceDialog = true) }
    }

    fun consumeSystemVoiceDialogRequest(): Intent {
        val activeLang = _uiState.value.recognitionLanguageTag
        _uiState.update { it.copy(pendingSystemVoiceDialog = false) }
        return HindiVoiceRecognizer.buildRecognitionIntent(
            callingPackage = appContext.packageName,
            promptHindi = "AI तारापुर सहायक से बोलकर पूछें...",
            languageTag = activeLang
        )
    }

    fun onSystemVoiceDialogResult(spokenText: String?) {
        _uiState.update { it.copy(isListening = false, micRmsLevel = 0f) }
        val clean = spokenText?.trim().orEmpty()
        if (clean.isNotBlank()) {
            handleRecognizedCommand(clean)
        } else {
            _uiState.update {
                it.copy(voiceError = "Aawaz samajh nahi aayi. Dobara mic dabakar saaf bolein ya likhein.")
            }
        }
    }

    fun onSystemVoiceDialogFailed() {
        _uiState.update {
            it.copy(
                isListening = false,
                micRmsLevel = 0f,
                voiceError = "Voice popup khul nahi paya. Kripya Hindi ya Hinglish me likhein."
            )
        }
    }

    private fun handleRecognizedCommand(rawText: String) {
        val clean = rawText.trim().take(400)
        if (clean.isBlank()) return
        _uiState.update {
            it.copy(
                queryText = clean,
                partialTranscript = "",
                isListening = false,
                micRmsLevel = 0f,
                voiceError = null
            )
        }
        _spokenCommandEvents.tryEmit(clean)
    }

    fun speakText(text: String) {
        if (_uiState.value.isListening) {
            voiceRecognizer.stopListening()
        }
        ttsManager.speak(text)
    }

    fun stopSpeaking() {
        ttsManager.stop()
    }

    fun speakAiAnswerIfAutoEnabled(resultKey: String, spokenSummary: String) {
        if (_uiState.value.autoSpeakEnabled && lastSpokenResultKey != resultKey) {
            lastSpokenResultKey = resultKey
            ttsManager.speak(spokenSummary)
        }
    }

    fun resetLastSpokenKey() {
        lastSpokenResultKey = null
    }

    fun toggleAutoSpeak(currentAnswerToSpeak: String? = null) {
        val nextEnabled = !_uiState.value.autoSpeakEnabled
        setAutoSpeakEnabled(nextEnabled)
        if (!nextEnabled) {
            ttsManager.stop()
        } else if (!currentAnswerToSpeak.isNullOrBlank()) {
            ttsManager.speak(currentAnswerToSpeak)
        }
    }

    fun setAutoSpeakEnabled(enabled: Boolean) {
        _uiState.update { it.copy(autoSpeakEnabled = enabled) }
        if (!enabled) ttsManager.stop()
        viewModelScope.launch {
            runCatching {
                appContext.aiVoiceSettingsDataStore.edit { prefs ->
                    prefs[KEY_AUTO_SPEAK] = enabled
                }
            }
        }
    }

    fun setSpeechRate(rate: Float) {
        val clamped = rate.coerceIn(0.5f, 1.75f)
        ttsManager.setSpeechRate(clamped)
        _uiState.update { it.copy(ttsSpeechRate = clamped) }
        viewModelScope.launch {
            runCatching {
                appContext.aiVoiceSettingsDataStore.edit { prefs ->
                    prefs[KEY_TTS_SPEECH_RATE] = clamped
                }
            }
        }
    }

    fun setRecognitionLanguage(tag: String) {
        val resolved = VoiceLanguageOption.fromTag(tag).tag
        voiceRecognizer.setLanguageTag(resolved)
        _uiState.update { it.copy(recognitionLanguageTag = resolved) }
        viewModelScope.launch {
            runCatching {
                appContext.aiVoiceSettingsDataStore.edit { prefs ->
                    prefs[KEY_RECOGNITION_LANG] = resolved
                }
            }
        }
    }

    fun setTtsLanguage(tag: String) {
        val resolved = VoiceLanguageOption.fromTag(tag).tag
        ttsManager.setLanguageTag(resolved)
        _uiState.update { it.copy(ttsLanguageTag = resolved, ttsError = null) }
        viewModelScope.launch {
            runCatching {
                appContext.aiVoiceSettingsDataStore.edit { prefs ->
                    prefs[KEY_TTS_LANG] = resolved
                }
            }
        }
    }

    fun syncTtsLanguageToRecognition() {
        setTtsLanguage(_uiState.value.recognitionLanguageTag)
    }

    fun resetVoiceDefaults() {
        val defaultLang = VoiceLanguageOption.HINDI_IN.tag
        ttsManager.stop()
        ttsManager.setSpeechRate(0.95f)
        ttsManager.setLanguageTag(defaultLang)
        voiceRecognizer.setLanguageTag(defaultLang)
        _uiState.update {
            it.copy(
                ttsSpeechRate = 0.95f,
                autoSpeakEnabled = true,
                recognitionLanguageTag = defaultLang,
                ttsLanguageTag = defaultLang,
                ttsError = null
            )
        }
        viewModelScope.launch {
            runCatching {
                appContext.aiVoiceSettingsDataStore.edit { prefs ->
                    prefs[KEY_TTS_SPEECH_RATE] = 0.95f
                    prefs[KEY_AUTO_SPEAK] = true
                    prefs[KEY_RECOGNITION_LANG] = defaultLang
                    prefs[KEY_TTS_LANG] = defaultLang
                }
            }
        }
    }

    fun speakVoiceTest() {
        val activeOption = VoiceLanguageOption.fromTag(_uiState.value.ttsLanguageTag)
        ttsManager.speak(activeOption.samplePreviewText)
    }

    override fun onCleared() {
        super.onCleared()
        voiceRecognizer.destroy()
        ttsManager.destroy()
    }
}
