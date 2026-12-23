package com.example.ui.components

import android.Manifest
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.GroundedWebSource
import com.example.data.TarapurAiAssistantService
import com.example.ui.SpeechRecognitionViewModel
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestCardDark
import com.example.ui.theme.ForestElevated
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import com.example.util.ExternalIntentHelper
import com.example.util.GeminiLiveVoiceClient
import com.example.util.LiveVoiceConnectionState
import kotlinx.coroutines.launch

private data class VoiceConversationTurn(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val departmentLabel: String? = null,
    val helplineNumber: String? = null,
    val sources: List<GroundedWebSource> = emptyList()
)

private val QUICK_VOICE_PROMPTS = listOf(
    "एम्बुलेंस और अस्पताल का नंबर बताओ",
    "बिजली कटी है कहाँ शिकायत करें?",
    "राशन कार्ड व डीलर शिकायत कैसे करें?",
    "जाति, आय, निवास कैसे बनेगा?",
    "दाखिल-खारिज कैसे चेक करें?"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeminiLiveVoiceSheet(
    speechViewModel: SpeechRecognitionViewModel,
    applicantName: String,
    mobileNumber: String,
    wardOrVillage: String,
    onDismiss: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    BackHandler(onBack = onDismiss)

    val context = LocalContext.current
    val colors = LocalTarapurColors.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val speechState by speechViewModel.uiState.collectAsStateWithLifecycle()

    val aiService = remember { TarapurAiAssistantService() }
    val turns = remember {
        mutableStateListOf(
            VoiceConversationTurn(
                id = "welcome",
                isUser = false,
                text = "नमस्ते! मैं AI तारापुर सहायक हूँ। नीचे 'Tap to Speak' दबाकर हिंदी या हिंग्लिश में बात करें — मैं सुनकर तुरंत जवाब बोलूँगा।"
            )
        )
    }

    // Default to Fast Hindi Voice + TTS mode (instant listening, 1-2s AI replies, reliable speaker output on all phones).
    // Users can optionally switch to real-time Gemini Live Audio WebSocket.
    var useRealtimeLiveBeta by remember { mutableStateOf(false) }
    var liveState by remember { mutableStateOf(LiveVoiceConnectionState.FALLBACK_SPEECH_TTS) }
    var isLiveAiSpeaking by remember { mutableStateOf(false) }
    var isThinkingFallback by remember { mutableStateOf(false) }
    var statusNotice by remember { mutableStateOf<String?>(null) }
    var streamingAiBuffer by remember { mutableStateOf("") }
    var volumePercent by remember { mutableIntStateOf(GeminiLiveVoiceClient.getMediaVolumePercent(context)) }
    val isEmulator = remember { GeminiLiveVoiceClient.isLikelyEmulator() }
    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }

    val liveClient = remember {
        GeminiLiveVoiceClient(
            onStateChanged = { state -> liveState = state },
            onUserTranscript = { spoken ->
                if (spoken.isNotBlank()) {
                    val lastUser = turns.lastOrNull()
                    if (lastUser != null && lastUser.isUser && lastUser.id.startsWith("live_u_")) {
                        turns[turns.lastIndex] = lastUser.copy(text = spoken)
                    } else {
                        turns.add(
                            VoiceConversationTurn(
                                id = "live_u_${System.currentTimeMillis()}",
                                isUser = true,
                                text = spoken
                            )
                        )
                    }
                }
            },
            onAiTranscriptChunk = { chunk, turnComplete ->
                if (chunk.isNotBlank()) {
                    streamingAiBuffer += chunk
                }
                if (turnComplete && streamingAiBuffer.isNotBlank()) {
                    val finalReply = streamingAiBuffer.trim()
                    streamingAiBuffer = ""
                    turns.add(
                        VoiceConversationTurn(
                            id = "live_a_${System.currentTimeMillis()}",
                            isUser = false,
                            text = finalReply
                        )
                    )
                }
            },
            onAiSpeakingChanged = { speaking -> isLiveAiSpeaking = speaking },
            onFallbackToSpeechTts = { reason ->
                useRealtimeLiveBeta = false
                statusNotice = reason
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                    speechViewModel.startListeningWithPermissionGranted()
                }
            },
            context = context
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            liveClient.stopSession()
            speechViewModel.stopListening(deliverPartial = false)
            speechViewModel.stopSpeaking()
        }
    }

    fun askViaHindiSpeechTts(spokenQuery: String) {
        val cleaned = spokenQuery.trim()
        if (cleaned.length < 2) return
        turns.add(
            VoiceConversationTurn(
                id = "u_${System.currentTimeMillis()}",
                isUser = true,
                text = cleaned
            )
        )
        if (liveState == LiveVoiceConnectionState.CONNECTED_LIVE) {
            liveClient.sendTextTurn(cleaned)
            return
        }
        isThinkingFallback = true
        scope.launch {
            val result = aiService.askAssistant(
                query = cleaned,
                applicantName = applicantName,
                mobileNumber = mobileNumber,
                wardOrVillage = wardOrVillage,
                preferFastVoice = true
            )
            isThinkingFallback = false
            result.onSuccess { ans ->
                turns.add(
                    VoiceConversationTurn(
                        id = "a_${System.currentTimeMillis()}",
                        isUser = false,
                        text = ans.shortHindiAnswer,
                        departmentLabel = ans.department.displayTitleHindi,
                        helplineNumber = ans.department.helplineNumber,
                        sources = ans.groundedSources
                    )
                )
                speechViewModel.speakText("${ans.department.displayTitleHindi}. ${ans.shortHindiAnswer}")
            }.onFailure { err ->
                val msg = err.message ?: "अभी जवाब प्राप्त नहीं हो सका। कृपया फिर से बोलें।"
                turns.add(
                    VoiceConversationTurn(
                        id = "e_${System.currentTimeMillis()}",
                        isUser = false,
                        text = msg
                    )
                )
                speechViewModel.speakText(msg)
            }
        }
    }

    // Collect spoken Hindi commands from Android SpeechRecognizer when in Hindi Voice + TTS mode
    LaunchedEffect(speechViewModel) {
        speechViewModel.spokenCommandEvents.collect { spoken ->
            askViaHindiSpeechTts(spoken)
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        if (granted) {
            statusNotice = null
            if (useRealtimeLiveBeta) {
                liveClient.startLiveSession()
            } else {
                speechViewModel.startListeningWithPermissionGranted()
            }
        } else {
            statusNotice = "Microphone permission deny hui. 'Google Mic' ya neeche ke quick Hindi buttons se poochhein."
            speechViewModel.onMicPermissionDenied()
        }
    }

    val systemVoiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                askViaHindiSpeechTts(spoken)
            }
        }
    }

    LaunchedEffect(speechState.pendingSystemVoiceDialog) {
        if (speechState.pendingSystemVoiceDialog) {
            val intent = speechViewModel.consumeSystemVoiceDialogRequest()
            runCatching { systemVoiceLauncher.launch(intent) }
                .onFailure { speechViewModel.onSystemVoiceDialogFailed() }
        }
    }

    val isCurrentlySpeaking = isLiveAiSpeaking || speechState.isSpeaking
    val isCurrentlyListening = (liveState == LiveVoiceConnectionState.CONNECTED_LIVE) || speechState.isListening

    fun handlePrimaryVoiceToggle() {
        volumePercent = GeminiLiveVoiceClient.getMediaVolumePercent(context)
        if (isCurrentlySpeaking) {
            liveClient.stopAiPlayback()
            speechViewModel.stopSpeaking()
            return
        }
        if (liveState == LiveVoiceConnectionState.CONNECTED_LIVE) {
            liveClient.stopSession()
            liveState = LiveVoiceConnectionState.IDLE
            return
        }
        if (speechState.isListening) {
            speechViewModel.stopListening(deliverPartial = true)
            return
        }

        if (!hasMicPermission) {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            return
        }

        statusNotice = null
        if (useRealtimeLiveBeta) {
            liveClient.startLiveSession()
        } else {
            speechViewModel.startListeningWithPermissionGranted()
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "live_voice_orb")
    val orbScale by pulseTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = if (isCurrentlyListening || isCurrentlySpeaking) 1.12f else 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(680, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_scale"
    )

    ModalBottomSheet(
        onDismissRequest = {
            liveClient.stopSession()
            speechViewModel.stopListening(deliverPartial = false)
            speechViewModel.stopSpeaking()
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = DeepForestGreen,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        modifier = Modifier.testTag("gemini_live_voice_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .navigationBarsPadding()
                .padding(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(BrightLimeGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.RecordVoiceOver,
                            contentDescription = "Voice Conversation",
                            tint = DeepForestGreen,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "बोलकर बात करें (Voice Conversation)",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = when {
                                liveState == LiveVoiceConnectionState.CONNECTED_LIVE -> "Live Audio Connected • Real-Time"
                                liveState == LiveVoiceConnectionState.CONNECTING -> "Live Audio से जुड़ रहा है..."
                                useRealtimeLiveBeta -> "Live Audio Mode (Beta)"
                                else -> "Fast Hindi Voice • तुरंत सुने और बोले"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = BrightLimeGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                IconButton(
                    onClick = {
                        liveClient.stopSession()
                        speechViewModel.stopListening(deliverPartial = false)
                        speechViewModel.stopSpeaking()
                        onDismiss()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("live_voice_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close Voice Conversation",
                        tint = PureWhite
                    )
                }
            }

            // Simple Mode Switcher (Fast Reliable Voice vs Live Audio Beta)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = if (!useRealtimeLiveBeta) BrightLimeGreen else ForestCardDark,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(50))
                        .border(1.dp, BrightLimeGreen.copy(alpha = 0.6f), RoundedCornerShape(50))
                        .clickable {
                            useRealtimeLiveBeta = false
                            liveClient.stopSession()
                            liveState = LiveVoiceConnectionState.FALLBACK_SPEECH_TTS
                            statusNotice = null
                        }
                        .testTag("live_voice_mode_fast")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "⚡ Fast Hindi Voice",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (!useRealtimeLiveBeta) DeepForestGreen else PureWhite,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                }
                Surface(
                    color = if (useRealtimeLiveBeta) BrightLimeGreen else ForestCardDark,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(50))
                        .border(1.dp, BrightLimeGreen.copy(alpha = 0.6f), RoundedCornerShape(50))
                        .clickable {
                            useRealtimeLiveBeta = true
                            speechViewModel.stopListening(deliverPartial = false)
                            statusNotice = null
                            if (hasMicPermission) {
                                liveClient.startLiveSession()
                            } else {
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                        .testTag("live_voice_mode_beta")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "Live Audio (Beta)",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (useRealtimeLiveBeta) DeepForestGreen else PureWhite,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }

            // Emulator / Low Volume / Mic Permission / Speech Error Helper Banner
            val bannerMessage = statusNotice
                ?: speechState.voiceError
                ?: speechState.ttsError
                ?: if (volumePercent < 30) {
                    "Media Volume कम है ($volumePercent%)। साफ हिंदी आवाज़ सुनने के लिए 'आवाज़ बढ़ाएं' दबाएं।"
                } else if (!hasMicPermission) {
                    "बोलकर बात करने के लिए Microphone permission दें।"
                } else if (isEmulator) {
                    "Tip: Emulator में माइक न चले तो 'Google Mic' या नीचे के 1-Tap Hindi सवाल दबाएं।"
                } else null

            if (bannerMessage != null) {
                Surface(
                    color = ForestCardDark,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFFFB74D).copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                        .testTag("live_voice_emulator_volume_hint")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = "Audio hint",
                                tint = Color(0xFFFFCC80),
                                modifier = Modifier
                                    .padding(top = 1.dp)
                                    .size(16.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = bannerMessage,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFFE0B2)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    volumePercent = GeminiLiveVoiceClient.boostMediaVolume(context)
                                    speechViewModel.speakText("नमस्ते, मैं ए आई तारापुर सहायक हूँ। मेरी आवाज़ अब बिल्कुल साफ सुनाई दे रही है।")
                                },
                                border = BorderStroke(1.dp, BrightLimeGreen),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("live_voice_boost_volume_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Boost Volume and Test Voice",
                                    tint = BrightLimeGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "आवाज़ बढ़ाएं & टेस्ट",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrightLimeGreen,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }

                            if (speechState.canUseSystemVoiceDialog) {
                                OutlinedButton(
                                    onClick = { speechViewModel.requestSystemVoiceDialogFallback() },
                                    border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.45f)),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("live_voice_google_mic_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Mic,
                                        contentDescription = "Google Mic Popup",
                                        tint = PureWhite,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = "Google Mic Popup",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Center Animated Orb + Tap to Speak / Stop Speaking Controls
            Surface(
                color = ForestElevated,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BrightLimeGreen.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .scale(orbScale)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isCurrentlySpeaking -> Color(0xFF2E7D32)
                                    isCurrentlyListening -> Color(0xFFD32F2F)
                                    else -> BrightLimeGreen
                                }
                            )
                            .border(3.dp, PureWhite.copy(alpha = 0.55f), CircleShape)
                            .clickable(onClick = ::handlePrimaryVoiceToggle)
                            .testTag("live_voice_orb_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            liveState == LiveVoiceConnectionState.CONNECTING || isThinkingFallback -> {
                                CircularProgressIndicator(
                                    color = DeepForestGreen,
                                    strokeWidth = 3.dp,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            isCurrentlySpeaking -> {
                                Icon(
                                    imageVector = Icons.Filled.GraphicEq,
                                    contentDescription = "AI Speaking",
                                    tint = PureWhite,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                            isCurrentlyListening -> {
                                Icon(
                                    imageVector = Icons.Filled.Stop,
                                    contentDescription = "Listening, tap to stop",
                                    tint = PureWhite,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                            else -> {
                                Icon(
                                    imageVector = Icons.Filled.Mic,
                                    contentDescription = "Tap to speak in Hindi",
                                    tint = DeepForestGreen,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = when {
                            liveState == LiveVoiceConnectionState.CONNECTING -> "Gemini Live ऑडियो से जुड़ रहा है..."
                            isThinkingFallback -> "AI तारापुर सहायक जवाब तैयार कर रहा है..."
                            isCurrentlySpeaking -> "AI तारापुर सहायक बोल रहा है..."
                            speechState.isListening && speechState.partialTranscript.isNotBlank() ->
                                "“${speechState.partialTranscript}”"
                            isCurrentlyListening -> "सुन रहा हूँ... हिंदी या हिंग्लिश में साफ बोलिए"
                            else -> "बात करने के लिए नीचे बटन दबाएं (hi-IN)"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = ::handlePrimaryVoiceToggle,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isCurrentlyListening || isCurrentlySpeaking) Color(0xFFC62828) else BrightLimeGreen,
                                contentColor = if (isCurrentlyListening || isCurrentlySpeaking) PureWhite else DeepForestGreen
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("live_voice_primary_toggle")
                        ) {
                            Icon(
                                imageVector = if (isCurrentlyListening || isCurrentlySpeaking) Icons.Filled.Stop else Icons.Filled.Mic,
                                contentDescription = null,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = when {
                                    isCurrentlySpeaking -> "Stop Speaking (रोकें)"
                                    isCurrentlyListening -> "Stop Listening (रुकें)"
                                    else -> "Tap to Speak (बोलें)"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        if (isCurrentlySpeaking) {
                            OutlinedButton(
                                onClick = {
                                    liveClient.stopAiPlayback()
                                    speechViewModel.stopSpeaking()
                                },
                                border = BorderStroke(1.dp, Color(0xFFFF8A80)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("live_voice_stop_speaking_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Stop,
                                    contentDescription = "Stop Speaking",
                                    tint = Color(0xFFFF8A80),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        } else if (speechState.canUseSystemVoiceDialog) {
                            OutlinedButton(
                                onClick = { speechViewModel.requestSystemVoiceDialogFallback() },
                                border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.55f)),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("live_voice_always_google_mic_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Mic,
                                    contentDescription = "Google Mic Popup",
                                    tint = BrightLimeGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Google Mic",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Always-visible 1-tap speaker boost & voice test action
                    Surface(
                        color = ForestCardDark,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .border(1.dp, BrightLimeGreen.copy(alpha = 0.4f), RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                volumePercent = GeminiLiveVoiceClient.boostMediaVolume(context)
                                speechViewModel.speakText("नमस्ते, मैं AI तारापुर सहायक हूँ। मेरी आवाज़ अब बिल्कुल साफ सुनाई दे रही है।")
                            }
                            .testTag("live_voice_always_test_speaker_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Test AI Hindi Voice",
                                tint = BrightLimeGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "आवाज़ टेस्ट करें (Volume $volumePercent%)",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrightLimeGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 1-Tap Hindi Quick Conversation Starters (great for testing & emulator use)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "1-Tap बोलकर या दबाकर पूछें:",
                    style = MaterialTheme.typography.labelSmall,
                    color = BrightLimeGreen,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QUICK_VOICE_PROMPTS.forEachIndexed { idx, prompt ->
                        Surface(
                            color = ForestCardDark,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .border(1.dp, BrightLimeGreen.copy(alpha = 0.4f), RoundedCornerShape(50))
                                .clip(RoundedCornerShape(50))
                                .clickable { askViaHindiSpeechTts(prompt) }
                                .testTag("live_voice_quick_prompt_$idx")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = prompt,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // Conversation Transcript Bubbles
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                turns.takeLast(8).forEach { turn ->
                    Surface(
                        color = if (turn.isUser) BrightLimeGreen.copy(alpha = 0.18f) else colors.cardSurface,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                if (turn.isUser) BrightLimeGreen.copy(alpha = 0.5f) else colors.cardBorder,
                                RoundedCornerShape(16.dp)
                            )
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (turn.isUser) Icons.Filled.Mic else Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = if (turn.isUser) BrightLimeGreen else colors.headingAccent,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (turn.isUser) "आपने पूछा" else (turn.departmentLabel ?: "AI तारापुर सहायक"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (turn.isUser) BrightLimeGreen else colors.headingAccent,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                if (!turn.isUser) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        IconButton(
                                            onClick = { speechViewModel.speakText(turn.text) }
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                                contentDescription = "Replay voice",
                                                tint = colors.headingAccent,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                if (com.example.ui.security.tryCopyOrNotifyBlocked(context, onShowMessage)) {
                                                    runCatching {
                                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                                        cm?.setPrimaryClip(ClipData.newPlainText("AI Reply", turn.text))
                                                    }
                                                    onShowMessage("जवाब कॉपी हो गया!")
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.ContentCopy,
                                                contentDescription = "Copy reply",
                                                tint = colors.inkSecondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Text(
                                text = turn.text,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (turn.isUser) PureWhite else colors.inkPrimary,
                                fontWeight = FontWeight.Medium
                            )

                            if (!turn.helplineNumber.isNullOrBlank() || turn.sources.isNotEmpty()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (!turn.helplineNumber.isNullOrBlank()) {
                                        Surface(
                                            color = colors.primaryActionBg,
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .clickable { ExternalIntentHelper.dialHelpline(context, turn.helplineNumber) }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Call,
                                                    contentDescription = "Call Helpline",
                                                    tint = colors.primaryActionFg,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    text = "Call ${turn.helplineNumber}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.primaryActionFg,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                    turn.sources.take(2).forEach { src ->
                                        Surface(
                                            color = colors.limeTintBg,
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier
                                                .border(1.dp, colors.limeTintBorder, RoundedCornerShape(50))
                                                .clip(RoundedCornerShape(50))
                                                .clickable { ExternalIntentHelper.openOfficialPortal(context, src.url) }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = if (src.isOfficialGovt) Icons.Filled.Verified else Icons.Filled.OpenInBrowser,
                                                    contentDescription = src.title,
                                                    tint = colors.limeTintFg,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    text = src.domain,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.limeTintFg,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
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
    }
}
