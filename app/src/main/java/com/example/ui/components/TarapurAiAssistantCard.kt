package com.example.ui.components

import android.Manifest
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.OfficialDomainValidator
import com.example.data.ShikayatTarget
import com.example.data.TarapurAiAssistantService
import com.example.data.cache.AiQueryCacheEntity
import com.example.ui.AiAssistantUiState
import com.example.ui.SpeechRecognitionViewModel
import com.example.ui.VoiceLanguageOption
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestCardDark
import com.example.ui.theme.ForestElevated
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import com.example.util.ExternalIntentHelper
import com.example.util.GeminiLiveVoiceClient
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

private data class TrendingTopic(
    val categoryTag: String,
    val titleHindi: String,
    val query: String
)

private val TRENDING_LOCAL_TOPICS = listOf(
    TrendingTopic("बिहार भूमि / सर्वे", "दाखिल-खारिज, परिमार्जन व DLRS सर्वे अपडेट", "Bihar Bhumi Dakhil-Kharij Parimarjan Plus Bhu-Abhilekh aur DLRS Special Land Survey latest update"),
    TrendingTopic("नगर पंचायत / मुंगेर", "तारापुर NP व मुंगेर जिला नोटिस", "Tarapur Nagar Panchayat aur Munger District latest official notice update"),
    TrendingTopic("मुंगेर विश्वविद्यालय", "Munger Univ Exam Form & Result", "Munger University latest exam form admit card aur result notice"),
    TrendingTopic("छात्रवृत्ति", "बिहार स्कॉलरशिप / मेधासॉफ्ट लास्ट डेट", "Bihar post matric scholarship PMS aur MedhaSoft latest deadline status"),
    TrendingTopic("सरकारी भर्ती", "BPSC / BSSC / BTSC / Police भर्ती", "Bihar latest sarkari bharti BPSC BSSC BTSC CSBC official update"),
    TrendingTopic("नगर पंचायत", "Ward 5 में स्ट्रीट लाइट खराब है", "Ward 5 me street light kharab hai"),
    TrendingTopic("स्वास्थ्य", "अस्पताल में दवाई नहीं मिली", "Hospital me dawai nahi mili"),
    TrendingTopic("बिजली (SBPDCL)", "बिजली कटी है / ट्रांसफार्मर शिकायत", "Bijli kati hai kya karein?"),
    TrendingTopic("RTPS / प्रमाण पत्र", "जाति, आय, निवास प्रमाण पत्र बनवाएं", "Jaati aay niwas certificate kaise banega?"),
    TrendingTopic("इमरजेंसी ब्लड", "अर्जेंट ब्लड डोनर चाहिए (₹0 Free)", "Urgent blood donor chahiye")
)

@Composable
fun TarapurAiAssistantCard(
    assistantState: AiAssistantUiState,
    isOnline: Boolean = true,
    frequentCachedQueries: List<String> = emptyList(),
    recentSearches: List<AiQueryCacheEntity> = emptyList(),
    onAskAssistant: (String) -> Unit,
    onRefreshAssistant: (String) -> Unit = onAskAssistant,
    onResetAssistant: () -> Unit,
    onDeleteRecentSearch: (String) -> Unit = {},
    onClearRecentSearches: () -> Unit = {},
    onOpenVoiceSettings: () -> Unit = {},
    onOpenLiveVoiceChat: () -> Unit = {},
    onOpenPrefilledShikayat: (ShikayatTarget) -> Unit,
    onOpenUrgentBloodTask: () -> Unit,
    onShowMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier,
    speechViewModel: SpeechRecognitionViewModel = viewModel()
) {
    val context = LocalContext.current
    val colors = LocalTarapurColors.current
    val speechState by speechViewModel.uiState.collectAsStateWithLifecycle()
    val latestOnAskAssistant by rememberUpdatedState(onAskAssistant)

    // 1. Collect finalized spoken commands from SpeechRecognitionViewModel and inject into AI chatbot search
    LaunchedEffect(speechViewModel) {
        speechViewModel.spokenCommandEvents.collect { spokenCommand ->
            latestOnAskAssistant(spokenCommand)
        }
    }

    // 2. Runtime RECORD_AUDIO permission request launcher
    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            speechViewModel.startListeningWithPermissionGranted()
        } else {
            speechViewModel.onMicPermissionDenied()
        }
    }

    // 3. System Google Voice Dialog fallback launcher (ACTION_RECOGNIZE_SPEECH)
    val systemVoiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { activityResult ->
        if (activityResult.resultCode == Activity.RESULT_OK) {
            val spoken = activityResult.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            speechViewModel.onSystemVoiceDialogResult(spoken)
        } else {
            speechViewModel.stopListening()
        }
    }

    LaunchedEffect(speechState.pendingSystemVoiceDialog) {
        if (speechState.pendingSystemVoiceDialog) {
            val intent = speechViewModel.consumeSystemVoiceDialogRequest()
            try {
                systemVoiceLauncher.launch(intent)
            } catch (_: Exception) {
                speechViewModel.onSystemVoiceDialogFailed()
            }
        }
    }

    fun startOrToggleVoice() {
        if (speechState.isListening) {
            speechViewModel.stopListening(deliverPartial = true)
            return
        }
        val hasMicPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasMicPermission) {
            speechViewModel.startListeningWithPermissionGranted()
        } else {
            runCatching { micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO) }
                .onFailure { speechViewModel.requestSystemVoiceDialogFallback() }
        }
    }

    // 4. Automatically speak AI answer aloud when a fresh reply arrives (if Auto-Speak is ON)
    LaunchedEffect(assistantState, speechState.autoSpeakEnabled) {
        when (assistantState) {
            is AiAssistantUiState.Success -> {
                val res = assistantState.result
                val resultKey = "${res.userQuery}|${res.department.id}|${res.shortHindiAnswer}"
                speechViewModel.speakAiAnswerIfAutoEnabled(
                    resultKey = resultKey,
                    spokenSummary = "${res.department.displayTitleHindi}. ${res.shortHindiAnswer}"
                )
            }
            is AiAssistantUiState.Idle -> {
                speechViewModel.resetLastSpokenKey()
                speechViewModel.stopSpeaking()
            }
            is AiAssistantUiState.Loading -> {
                speechViewModel.stopSpeaking()
            }
            is AiAssistantUiState.Error -> Unit
        }
    }

    val currentAnswerSpeechText = (assistantState as? AiAssistantUiState.Success)?.let {
        "${it.result.department.displayTitleHindi}. ${it.result.shortHindiAnswer}"
    }

    Surface(
        color = DeepForestGreen,
        shape = RoundedCornerShape(24.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, BrightLimeGreen.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
            .testTag("ai_tarapur_sahayak_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(BrightLimeGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = "AI Tarapur Sahayak",
                            tint = DeepForestGreen,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "AI तारापुर सहायक",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Bolkar ya Likhkar Sabhi Seva Ek Jagah",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrightLimeGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenVoiceSettings,
                        modifier = Modifier.testTag("ai_assistant_voice_settings_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = "Open AI Voice Settings",
                            tint = PureWhite.copy(alpha = 0.85f),
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            speechViewModel.toggleAutoSpeak(
                                currentAnswerToSpeak = currentAnswerSpeechText
                                    ?: "नमस्ते, मैं ए आई तारापुर सहायक हूँ। कृपया अपनी समस्या बोलकर या लिखकर पूछें।"
                            )
                        },
                        modifier = Modifier.testTag("ai_assistant_tts_toggle_btn")
                    ) {
                        Icon(
                            imageVector = if (speechState.autoSpeakEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = if (speechState.autoSpeakEnabled) "Auto-speak enabled, tap to mute" else "Auto-speak muted, tap to unmute",
                            tint = if (speechState.autoSpeakEnabled) BrightLimeGreen else PureWhite.copy(alpha = 0.55f),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    if (assistantState !is AiAssistantUiState.Idle || speechState.queryText.isNotBlank()) {
                        IconButton(
                            onClick = {
                                speechViewModel.clearQueryAndStopAudio()
                                onResetAssistant()
                            },
                            modifier = Modifier.testTag("ai_assistant_clear_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Clear AI answer",
                                tint = PureWhite.copy(alpha = 0.8f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Live Voice & Search Input Area with 'No Internet Connection' Visual State Overlay when offline
            Box(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Prominent Voice Button with pulsing mic ring while listening
                    Button(
                        onClick = { startOrToggleVoice() },
                        enabled = isOnline,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (speechState.isListening) Color(0xFFD32F2F) else BrightLimeGreen,
                            contentColor = if (speechState.isListening) PureWhite else DeepForestGreen,
                            disabledContainerColor = ForestElevated,
                            disabledContentColor = PureWhite.copy(alpha = 0.45f)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("ai_assistant_voice_btn")
                    ) {
                        if (speechState.isListening) {
                            PulsingVoiceBadge(
                                icon = Icons.Filled.Stop,
                                contentDescription = "Stop Listening",
                                ringColor = PureWhite,
                                iconTint = PureWhite
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Mic,
                                contentDescription = "Speak in Hindi",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (speechState.isListening) {
                                "सुन रहा हूँ... बोलिए (Tap to Stop)"
                            } else {
                                val activeLang = VoiceLanguageOption.fromTag(speechState.recognitionLanguageTag)
                                "Bolkar Batayein (${activeLang.displayLabel})"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    // Gemini Live Voice Conversation Mode Button + Quick Volume Check
                    OutlinedButton(
                        onClick = {
                            speechViewModel.stopListening(deliverPartial = false)
                            speechViewModel.stopSpeaking()
                            onOpenLiveVoiceChat()
                        },
                        border = BorderStroke(1.2.dp, BrightLimeGreen.copy(alpha = 0.75f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = ForestElevated,
                            contentColor = PureWhite
                        ),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("ai_open_live_voice_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.RecordVoiceOver,
                            contentDescription = "Start Gemini Live Voice Conversation",
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "AI से बोलकर बात करें (Fast Voice)",
                            style = MaterialTheme.typography.labelMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Animated Listening Waveform Display
                    if (speechState.isListening) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = ForestElevated,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, BrightLimeGreen.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                                .testTag("ai_assistant_listening_waveform")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        PulsingVoiceBadge(
                                            icon = Icons.Filled.Mic,
                                            contentDescription = "Microphone active",
                                            ringColor = BrightLimeGreen,
                                            iconTint = BrightLimeGreen
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "आवाज़ सुन रहा हूँ...",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = BrightLimeGreen,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                    Text(
                                        text = "LIVE MIC",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFFF8A80),
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }

                                Spacer(Modifier.height(10.dp))

                                AnimatedVoiceWaveform(
                                    barColor = BrightLimeGreen,
                                    intensity = speechState.micRmsLevel.coerceIn(0.22f, 1f),
                                    barCount = 13,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(34.dp)
                                )

                                Spacer(Modifier.height(8.dp))

                                Text(
                                    text = if (speechState.partialTranscript.isNotBlank()) {
                                        "“${speechState.partialTranscript}”"
                                    } else {
                                        "हिंदी या हिंग्लिश में साफ बोलिए..."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    // Animated Speaking (TTS) Waveform Banner
                    if (speechState.isSpeaking) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = ForestElevated,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, BrightLimeGreen.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                                .testTag("ai_assistant_speaking_waveform")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    PulsingVoiceBadge(
                                        icon = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "AI is speaking",
                                        ringColor = BrightLimeGreen,
                                        iconTint = BrightLimeGreen
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "AI तारापुर सहायक बोल रहा है...",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = BrightLimeGreen,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        AnimatedVoiceWaveform(
                                            barColor = BrightLimeGreen,
                                            intensity = 0.78f,
                                            barCount = 11,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(24.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                IconButton(
                                    onClick = { speechViewModel.stopSpeaking() },
                                    modifier = Modifier.testTag("ai_speaking_banner_stop_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Stop,
                                        contentDescription = "Stop AI voice",
                                        tint = Color(0xFFFF8A80),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Voice error + 1-tap Mic Settings / Google Mic Popup recovery actions
                    if (speechState.voiceError != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = speechState.voiceError!!,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFFB4AB)
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (speechState.micPermissionDenied) {
                                OutlinedButton(
                                    onClick = {
                                        val settingsIntent = Intent(
                                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                            Uri.fromParts("package", context.packageName, null)
                                        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        runCatching { context.startActivity(settingsIntent) }
                                    },
                                    border = BorderStroke(1.dp, Color(0xFFFFB4AB)),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("ai_assistant_mic_settings_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Settings,
                                        contentDescription = "Open App Mic Settings",
                                        tint = Color(0xFFFFB4AB),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Mic Settings",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFFFB4AB),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            if (speechState.canUseSystemVoiceDialog) {
                                OutlinedButton(
                                    onClick = { speechViewModel.requestSystemVoiceDialogFallback() },
                                    border = BorderStroke(1.dp, BrightLimeGreen.copy(alpha = 0.7f)),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("ai_assistant_system_mic_fallback_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Mic,
                                        contentDescription = "Open Google Voice Popup",
                                        tint = BrightLimeGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Google Mic Popup से बोलें",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrightLimeGreen,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    if (speechState.ttsError != null) {
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = speechState.ttsError!!,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFFE082),
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                color = ForestElevated,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .height(48.dp)
                                    .border(1.dp, BrightLimeGreen.copy(alpha = 0.6f), RoundedCornerShape(50))
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        GeminiLiveVoiceClient.boostMediaVolume(context)
                                        speechViewModel.speakText("नमस्ते, मैं ए आई तारापुर सहायक हूँ। मेरी आवाज़ अब साफ सुनाई दे रही है।")
                                    }
                                    .testTag("ai_tts_boost_volume_btn")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp)
                                ) {
                                    Text(
                                        text = "आवाज़ बढ़ाएं",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrightLimeGreen,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Ask Input Box (bound directly to SpeechRecognitionViewModel queryText)
                    OutlinedTextField(
                        value = speechState.queryText,
                        onValueChange = { speechViewModel.updateQueryText(it) },
                        enabled = isOnline,
                        placeholder = {
                            Text(
                                text = "Apni samasya bolein ya likhein — jaise: Ward 5 me street light kharab hai, hospital me dawai nahi mili, bijli kati hai, mutation atka hai, affidavit kaise banega...",
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite.copy(alpha = 0.65f)
                            )
                        },
                        minLines = 2,
                        maxLines = 4,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                val trimmed = speechState.queryText.trim()
                                if (trimmed.length >= 3) {
                                    speechViewModel.stopListening(deliverPartial = false)
                                    speechViewModel.stopSpeaking()
                                    onAskAssistant(trimmed)
                                }
                            }
                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                            disabledTextColor = PureWhite.copy(alpha = 0.45f),
                            focusedContainerColor = ForestCardDark,
                            unfocusedContainerColor = ForestCardDark,
                            disabledContainerColor = ForestCardDark.copy(alpha = 0.65f),
                            focusedBorderColor = BrightLimeGreen,
                            unfocusedBorderColor = ForestElevated,
                            disabledBorderColor = ForestElevated.copy(alpha = 0.5f),
                            cursorColor = BrightLimeGreen
                        ),
                        trailingIcon = {
                            if (assistantState is AiAssistantUiState.Loading) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .testTag("ai_assistant_send_loading"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        color = BrightLimeGreen,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            } else if (isOnline && speechState.queryText.isNotBlank()) {
                                IconButton(
                                    onClick = {
                                        speechViewModel.stopListening(deliverPartial = false)
                                        speechViewModel.stopSpeaking()
                                        onAskAssistant(speechState.queryText.trim())
                                    },
                                    modifier = Modifier.testTag("ai_assistant_send_btn")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(BrightLimeGreen),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Send,
                                            contentDescription = "Ask AI Tarapur Sahayak",
                                            tint = DeepForestGreen,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_assistant_query_input")
                    )
                }

                // Visual State Overlay when Network is Unavailable
                if (!isOnline) {
                    Surface(
                        color = Color(0xEB102216),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .matchParentSize()
                            .border(1.5.dp, Color(0xFFFFB74D).copy(alpha = 0.8f), RoundedCornerShape(16.dp))
                            .testTag("ai_no_internet_overlay")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x33FFB74D))
                                    .border(1.dp, Color(0xFFFFB74D).copy(alpha = 0.7f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.WifiOff,
                                    contentDescription = "No Internet Connection",
                                    tint = Color(0xFFFFCC80),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "No Internet Connection (इंटरनेट नहीं है)",
                                style = MaterialTheme.typography.titleSmall,
                                color = PureWhite,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "नेटवर्क उपलब्ध नहीं है। अभी आप केवल पहले से सेव (Cached) सवालों के जवाब ही देख सकते हैं।",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite.copy(alpha = 0.85f),
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                color = ForestElevated,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.border(
                                    1.dp,
                                    BrightLimeGreen.copy(alpha = 0.55f),
                                    RoundedCornerShape(50)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Bolt,
                                        contentDescription = "Cached queries available",
                                        tint = BrightLimeGreen,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = if (recentSearches.isNotEmpty()) {
                                            "${recentSearches.size} Cached सवाल नीचे उपलब्ध हैं"
                                        } else {
                                            "ऑनलाइन होने पर सवाल ऑटोमैटिक Cache होंगे"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrightLimeGreen,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Trending Searches / Suggested Local Service Topics (Static Quick Entry Points)
            val cachedLower = remember(frequentCachedQueries, recentSearches) {
                (frequentCachedQueries + recentSearches.map { it.originalQuery })
                    .map { it.trim().lowercase() }
                    .toSet()
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_trending_topics_section"),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                            contentDescription = "Trending Searches",
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Trending Searches (लोकप्रिय सुझाव)",
                            style = MaterialTheme.typography.labelMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = if (isOnline) "1-Tap Ask" else "Cached Only",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isOnline) BrightLimeGreen.copy(alpha = 0.85f) else Color(0xFFFFCC80),
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TRENDING_LOCAL_TOPICS.forEachIndexed { index, topic ->
                        val isCachedPrompt = topic.query.trim().lowercase() in cachedLower
                        val canTapNow = isOnline || isCachedPrompt
                        Surface(
                            color = if (isCachedPrompt) ForestCardDark else ForestElevated,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .widthIn(min = 168.dp, max = 216.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    width = 1.dp,
                                    color = when {
                                        isCachedPrompt -> BrightLimeGreen.copy(alpha = 0.65f)
                                        isOnline -> BrightLimeGreen.copy(alpha = 0.22f)
                                        else -> PureWhite.copy(alpha = 0.12f)
                                    },
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    if (!canTapNow) {
                                        onShowMessage("इंटरनेट नहीं है — अभी केवल Cached (हाल की खोजें) सवाल ही खुल सकते हैं।")
                                        return@clickable
                                    }
                                    speechViewModel.stopListening(deliverPartial = false)
                                    speechViewModel.stopSpeaking()
                                    speechViewModel.updateQueryText(topic.query)
                                    onAskAssistant(topic.query)
                                }
                                .testTag("ai_trending_topic_$index")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (isCachedPrompt) {
                                        Icon(
                                            imageVector = Icons.Filled.Bolt,
                                            contentDescription = "Instant cached topic",
                                            tint = BrightLimeGreen,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                    Text(
                                        text = if (isCachedPrompt) "${topic.categoryTag} • Cached" else topic.categoryTag,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (canTapNow) BrightLimeGreen else PureWhite.copy(alpha = 0.45f),
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = topic.titleHindi,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (canTapNow) PureWhite else PureWhite.copy(alpha = 0.5f),
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Recent Searches Section backed by Room AiQueryCacheDatabase
            if (recentSearches.isNotEmpty()) {
                val departmentTitleById = remember {
                    TarapurAiAssistantService.DEPARTMENTS.associate { it.id to it.displayTitleHindi }
                }
                Spacer(Modifier.height(10.dp))
                Surface(
                    color = ForestCardDark,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ForestElevated, RoundedCornerShape(14.dp))
                        .testTag("ai_recent_searches_section")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.History,
                                    contentDescription = "Recent Searches",
                                    tint = BrightLimeGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Recent Searches (हाल की खोजें)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Surface(
                                color = ForestElevated,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable(onClick = onClearRecentSearches)
                                    .testTag("ai_recent_searches_clear_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteSweep,
                                        contentDescription = "Clear all recent searches",
                                        tint = Color(0xFFFFB4AB),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "Clear All",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFFFB4AB),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        recentSearches.take(5).forEachIndexed { index, item ->
                            val deptLabel = departmentTitleById[item.departmentId] ?: "तारापुर सहायता"
                            Surface(
                                color = ForestElevated.copy(alpha = 0.72f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        speechViewModel.stopListening(deliverPartial = false)
                                        speechViewModel.stopSpeaking()
                                        speechViewModel.updateQueryText(item.originalQuery)
                                        onAskAssistant(item.originalQuery)
                                    }
                                    .testTag("ai_recent_search_item_$index")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 10.dp, top = 4.dp, bottom = 4.dp, end = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Bolt,
                                        contentDescription = "Instant cached search",
                                        tint = BrightLimeGreen,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.originalQuery,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = PureWhite,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "$deptLabel • ${if (item.hitCount > 1) "${item.hitCount}x Cached" else "Instant Cache"}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BrightLimeGreen.copy(alpha = 0.85f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteRecentSearch(item.normalizedQuery) },
                                        modifier = Modifier.testTag("ai_recent_search_delete_$index")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "Remove recent search",
                                            tint = PureWhite.copy(alpha = 0.65f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isOnline && speechState.queryText.trim().length >= 3 && assistantState !is AiAssistantUiState.Loading) {
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        speechViewModel.stopListening(deliverPartial = false)
                        speechViewModel.stopSpeaking()
                        onAskAssistant(speechState.queryText.trim())
                    },
                    border = BorderStroke(1.dp, BrightLimeGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("ai_assistant_submit_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = BrightLimeGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "AI तारापुर सहायक से सही विभाग व समाधान पाएं",
                        style = MaterialTheme.typography.labelMedium,
                        color = BrightLimeGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Response / Loading / Error Section
            when (assistantState) {
                is AiAssistantUiState.Idle -> Unit

                is AiAssistantUiState.Loading -> {
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        color = ForestElevated,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BrightLimeGreen.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                            .testTag("ai_assistant_loading_indicator")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                color = BrightLimeGreen,
                                trackColor = ForestCardDark,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "AI तारापुर सहायक जवाब तैयार कर रहा है...",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PureWhite,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "सही विभाग, हेल्पलाइन व समाधान खोजा जा रहा है — कृपया प्रतीक्षा करें",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite.copy(alpha = 0.78f)
                                )
                            }
                        }
                    }
                }

                is AiAssistantUiState.Error -> {
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        color = Color(0xFF4A1818),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = assistantState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFFDAD6),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                is AiAssistantUiState.Success -> {
                    val res = assistantState.result
                    val dept = res.department
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        color = colors.cardSurface,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, BrightLimeGreen, RoundedCornerShape(18.dp))
                            .testTag("ai_assistant_result_card")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            // Matched Department Pill + Optional Instant Cache Badge & Refresh
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Surface(
                                    color = if (dept.isUrgentBlood) Color(0xFFFFEBEE) else colors.limeTintBg,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .weight(1f, fill = false)
                                        .border(
                                            1.dp,
                                            if (dept.isUrgentBlood) Color(0xFFD32F2F) else colors.limeTintBorder,
                                            RoundedCornerShape(50)
                                        )
                                ) {
                                    Text(
                                        text = "सही विभाग: ${dept.displayTitleHindi}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (dept.isUrgentBlood) Color(0xFFB71C1C) else colors.limeTintFg,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }

                                if (res.isFromCache) {
                                    Spacer(Modifier.width(6.dp))
                                    Surface(
                                        color = colors.limeTintBg,
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .clickable {
                                                speechViewModel.stopSpeaking()
                                                onRefreshAssistant(res.userQuery)
                                            }
                                            .testTag("ai_result_refresh_cached_btn")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Bolt,
                                                contentDescription = "Instant cached answer",
                                                tint = colors.limeTintFg,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(Modifier.width(2.dp))
                                            Text(
                                                text = "Saved • Refresh",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.limeTintFg,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(Modifier.width(3.dp))
                                            Icon(
                                                imageVector = Icons.Filled.Refresh,
                                                contentDescription = "Refresh live AI answer",
                                                tint = colors.limeTintFg,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(8.dp))

                            // Crisp Hindi/Hinglish Answer + Copy to Clipboard Icon Button
                            var isCopied by remember(res.userQuery, res.shortHindiAnswer) { mutableStateOf(false) }
                            LaunchedEffect(isCopied) {
                                if (isCopied) {
                                    delay(2200L)
                                    isCopied = false
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = res.shortHindiAnswer,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.inkPrimary,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = {
                                        if (!com.example.ui.security.tryCopyOrNotifyBlocked(context, onShowMessage)) {
                                            return@IconButton
                                        }
                                        val copyPayload = buildString {
                                            appendLine("AI तारापुर सहायक — ${dept.displayTitleHindi}")
                                            appendLine()
                                            appendLine(res.shortHindiAnswer)
                                            appendLine()
                                            appendLine("Helpline: ${dept.helplineNumber}")
                                            if (!dept.officerEmail.isNullOrBlank()) {
                                                appendLine("Email: ${dept.officerEmail}")
                                            }
                                            if (!dept.portalUrl.isNullOrBlank()) {
                                                appendLine("Portal: ${dept.portalUrl}")
                                            }
                                        }.trim()
                                        runCatching {
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                            clipboard?.setPrimaryClip(
                                                ClipData.newPlainText("AI Tarapur Sahayak Response", copyPayload)
                                            )
                                        }
                                        isCopied = true
                                        onShowMessage("AI जवाब क्लिपबोर्ड पर कॉपी हो गया!")
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(if (isCopied) colors.limeTintBg else colors.subtleSurface)
                                        .border(
                                            1.dp,
                                            if (isCopied) colors.limeTintBorder else colors.cardBorder,
                                            CircleShape
                                        )
                                        .testTag("ai_result_copy_btn")
                                ) {
                                    Icon(
                                        imageVector = if (isCopied) Icons.Filled.Check else Icons.Filled.ContentCopy,
                                        contentDescription = if (isCopied) "Copied to clipboard" else "Copy AI response to clipboard",
                                        tint = if (isCopied) colors.limeTintFg else colors.headingAccent,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }

                            if (res.usedLiveSearch || res.groundedSources.isNotEmpty()) {
                                Spacer(Modifier.height(10.dp))
                                Surface(
                                    color = colors.subtleSurface,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, colors.limeTintBorder, RoundedCornerShape(14.dp))
                                        .testTag("ai_result_grounded_sources_box")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Filled.Public,
                                                contentDescription = "Google Search Grounded",
                                                tint = colors.headingAccent,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = if (res.usedLiveSearch) {
                                                    "Live Google Search Grounded • सत्यापित लिंक"
                                                } else {
                                                    "सत्यापित आधिकारिक बिहार पोर्टल"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.headingAccent,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                        val verifiedOfficialSources = OfficialDomainValidator.filterOfficialSources(res.groundedSources)
                                        if (verifiedOfficialSources.isNotEmpty()) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .horizontalScroll(rememberScrollState()),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                verifiedOfficialSources.forEachIndexed { idx, source ->
                                                    Surface(
                                                        color = colors.limeTintBg,
                                                        shape = RoundedCornerShape(50),
                                                        modifier = Modifier
                                                            .border(
                                                                1.dp,
                                                                colors.limeTintBorder,
                                                                RoundedCornerShape(50)
                                                            )
                                                            .clip(RoundedCornerShape(50))
                                                            .clickable {
                                                                ExternalIntentHelper.openOfficialPortal(context, source.url)
                                                            }
                                                            .testTag("ai_grounded_source_$idx")
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Filled.Verified,
                                                                contentDescription = source.title,
                                                                tint = colors.limeTintFg,
                                                                modifier = Modifier.size(13.dp)
                                                            )
                                                            Spacer(Modifier.width(5.dp))
                                                            Text(
                                                                text = "[Source] ${source.title}",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = colors.limeTintFg,
                                                                fontWeight = FontWeight.Bold,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis,
                                                                modifier = Modifier.widthIn(max = 200.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(10.dp))

                            // Voice Playback Control (Speak / Stop Hindi AI Answer)
                            OutlinedButton(
                                onClick = {
                                    if (speechState.isSpeaking) {
                                        speechViewModel.stopSpeaking()
                                    } else {
                                        speechViewModel.speakText("${dept.displayTitleHindi}. ${res.shortHindiAnswer}")
                                    }
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (speechState.isSpeaking) Color(0xFFD32F2F) else colors.headingAccent
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("ai_result_speak_btn")
                            ) {
                                Icon(
                                    imageVector = if (speechState.isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = if (speechState.isSpeaking) "Stop speaking" else "Listen to AI answer",
                                    tint = if (speechState.isSpeaking) Color(0xFFD32F2F) else colors.headingAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (speechState.isSpeaking) "आवाज़ रोकें (Stop Speaking)" else "जवाब आवाज़ में सुनें (Speak Answer)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (speechState.isSpeaking) Color(0xFFD32F2F) else colors.headingAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(Modifier.height(12.dp))

                            // Action Row 1: Helpline Call + Official Portal
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        ExternalIntentHelper.dialHelpline(context, dept.helplineNumber)
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.primaryActionBg,
                                        contentColor = colors.primaryActionFg
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("ai_result_call_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Call,
                                        contentDescription = "Helpline Call",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = "Helpline Call (${dept.helplineNumber})",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }

                                if (!dept.portalUrl.isNullOrBlank()) {
                                    OutlinedButton(
                                        onClick = {
                                            ExternalIntentHelper.openOfficialPortal(context, dept.portalUrl)
                                        },
                                        border = BorderStroke(1.dp, colors.cardBorder),
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("ai_result_portal_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.OpenInBrowser,
                                            contentDescription = "Official Portal",
                                            tint = colors.headingAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = "Official Portal",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.headingAccent,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(8.dp))

                            // Action Row 2: Formal Hindi Email Shikayat OR Urgent Blood Request
                            if (dept.isUrgentBlood) {
                                Button(
                                    onClick = onOpenUrgentBloodTask,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFC62828),
                                        contentColor = PureWhite
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("ai_result_blood_post_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Bloodtype,
                                        contentDescription = "Post Urgent Blood Request",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Urgent Blood Donor Request Post Karein (₹0 Free)",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            } else {
                                val target = res.toShikayatTarget()
                                if (target != null) {
                                    Button(
                                        onClick = { onOpenPrefilledShikayat(target) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = BrightLimeGreen,
                                            contentColor = DeepForestGreen
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("ai_result_shikayat_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Email,
                                            contentDescription = "Formal Hindi Email Shikayat",
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "Formal Hindi Email Shikayat Banayein",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PulsingVoiceBadge(
    icon: ImageVector,
    contentDescription: String,
    ringColor: Color,
    iconTint: Color
) {
    val infiniteTransition = rememberInfiniteTransition(label = "voice_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Box(
        modifier = Modifier.size(28.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .scale(pulseScale)
                .clip(CircleShape)
                .background(ringColor.copy(alpha = pulseAlpha))
        )
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun AnimatedVoiceWaveform(
    barColor: Color,
    intensity: Float,
    barCount: Int,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "waveform_bars")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveform_phase"
    )

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val center = (barCount - 1) / 2f
        for (i in 0 until barCount) {
            val distanceFromCenter = abs(i - center) / (center.coerceAtLeast(1f))
            val envelope = 1f - (distanceFromCenter * 0.45f)
            val wave = ((sin((phase + i * 0.72f).toDouble()) + 1.0) / 2.0).toFloat()
            val heightFraction = (0.18f + (0.82f * wave * envelope * intensity.coerceIn(0.25f, 1f)))
                .coerceIn(0.18f, 1f)

            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height((28f * heightFraction).dp)
                    .clip(RoundedCornerShape(50))
                    .background(barColor.copy(alpha = 0.55f + 0.45f * heightFraction))
            )
        }
    }
}
