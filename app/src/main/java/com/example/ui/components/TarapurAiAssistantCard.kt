package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Stop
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.ShikayatTarget
import com.example.ui.AiAssistantUiState
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestCardDark
import com.example.ui.theme.ForestElevated
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import com.example.util.ExternalIntentHelper
import com.example.util.HindiVoiceRecognizer

private val QUICK_ASSISTANT_PROMPTS = listOf(
    "Ward 5 me street light kharab hai",
    "Hospital me dawai nahi mili",
    "Bijli kati hai kya karein?",
    "Mutation atka hai",
    "Affidavit kaise banega?",
    "Urgent blood donor chahiye"
)

@Composable
fun TarapurAiAssistantCard(
    assistantState: AiAssistantUiState,
    voiceTriggerCounter: Int,
    onAskAssistant: (String) -> Unit,
    onResetAssistant: () -> Unit,
    onOpenPrefilledShikayat: (ShikayatTarget) -> Unit,
    onOpenUrgentBloodTask: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = LocalTarapurColors.current

    var queryText by rememberSaveable { mutableStateOf("") }
    var isListening by remember { mutableStateOf(false) }
    var partialSpeech by remember { mutableStateOf("") }
    var voiceError by remember { mutableStateOf<String?>(null) }
    var lastHandledTrigger by remember { mutableStateOf(voiceTriggerCounter) }

    val voiceRecognizer = remember(context) {
        HindiVoiceRecognizer(
            context = context,
            onListeningChanged = { listening ->
                isListening = listening
            },
            onPartialText = { partial ->
                partialSpeech = partial
            },
            onFinalText = { spokenText ->
                voiceError = null
                val clean = spokenText.trim()
                if (clean.isNotBlank()) {
                    queryText = clean.take(400)
                    onAskAssistant(clean.take(400))
                }
            },
            onError = { errMsg ->
                voiceError = errMsg
            }
        )
    }

    val isVoiceSupported = remember(voiceRecognizer) { voiceRecognizer.isAvailable }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            voiceError = null
            voiceRecognizer.startListening()
        } else {
            voiceError = "Mic permission nahi mili. Aap Hindi ya Hinglish me neeche apni samasya likh sakte hain."
        }
    }

    fun startOrToggleVoice() {
        if (isListening) {
            voiceRecognizer.stopListening()
        } else if (!isVoiceSupported) {
            voiceError = "Is device par voice recognition uplabdh nahi hai. Kripya Hindi ya Hinglish me likhein."
        } else {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPermission) {
                voiceError = null
                voiceRecognizer.startListening()
            } else {
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    LaunchedEffect(voiceTriggerCounter) {
        if (voiceTriggerCounter > lastHandledTrigger) {
            lastHandledTrigger = voiceTriggerCounter
            startOrToggleVoice()
        }
    }

    DisposableEffect(voiceRecognizer) {
        onDispose {
            voiceRecognizer.destroy()
        }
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
                if (assistantState !is AiAssistantUiState.Idle) {
                    IconButton(
                        onClick = {
                            queryText = ""
                            voiceError = null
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

            Spacer(Modifier.height(12.dp))

            // Prominent Hindi Voice Button
            Button(
                onClick = { startOrToggleVoice() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isListening) Color(0xFFD32F2F) else BrightLimeGreen,
                    contentColor = if (isListening) PureWhite else DeepForestGreen
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("ai_assistant_voice_btn")
            ) {
                Icon(
                    imageVector = if (isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                    contentDescription = if (isListening) "Stop Listening" else "Speak in Hindi",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isListening) "Sun raha hoon... boliye (Tap to Stop)" else "Bolkar Batayein (Speak in Hindi)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            if (isListening) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = ForestElevated,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GraphicEq,
                            contentDescription = "Listening",
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (partialSpeech.isNotBlank()) partialSpeech else "Sun raha hoon... Hindi ya Hinglish me boliye",
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite
                        )
                    }
                }
            }

            if (voiceError != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = voiceError!!,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFFFB4AB)
                )
            }

            Spacer(Modifier.height(10.dp))

            // Ask Input Box
            OutlinedTextField(
                value = queryText,
                onValueChange = {
                    if (it.length <= 400) queryText = it
                    voiceError = null
                },
                placeholder = {
                    Text(
                        text = "Apni samasya bolein ya likhein — jaise: Ward 5 me street light kharab hai, hospital me dawai nahi mili, bijli kati hai, mutation atka hai, affidavit kaise banega...",
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite.copy(alpha = 0.65f)
                    )
                },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = PureWhite,
                    unfocusedTextColor = PureWhite,
                    focusedContainerColor = ForestCardDark,
                    unfocusedContainerColor = ForestCardDark,
                    focusedBorderColor = BrightLimeGreen,
                    unfocusedBorderColor = ForestElevated,
                    cursorColor = BrightLimeGreen
                ),
                trailingIcon = {
                    if (queryText.isNotBlank()) {
                        IconButton(
                            onClick = {
                                if (isListening) voiceRecognizer.stopListening()
                                onAskAssistant(queryText.trim())
                            },
                            enabled = assistantState !is AiAssistantUiState.Loading,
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

            Spacer(Modifier.height(8.dp))

            // Quick Sample Prompts Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                QUICK_ASSISTANT_PROMPTS.forEach { sample ->
                    Surface(
                        color = ForestElevated,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(enabled = assistantState !is AiAssistantUiState.Loading) {
                                queryText = sample
                                onAskAssistant(sample)
                            }
                    ) {
                        Text(
                            text = sample,
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite.copy(alpha = 0.9f),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            if (queryText.trim().length >= 3 && assistantState !is AiAssistantUiState.Loading) {
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        if (isListening) voiceRecognizer.stopListening()
                        onAskAssistant(queryText.trim())
                    },
                    border = BorderStroke(1.dp, BrightLimeGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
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
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                color = BrightLimeGreen,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = "AI सही तारापुर विभाग, हेल्पलाइन और हिंदी आवेदन तैयार कर रहा है...",
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite,
                                fontWeight = FontWeight.SemiBold
                            )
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
                            // Matched Department Pill
                            Surface(
                                color = if (dept.isUrgentBlood) Color(0xFFFFEBEE) else colors.limeTintBg,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.border(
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

                            Spacer(Modifier.height(8.dp))

                            // 2-3 line Crisp Hindi/Hinglish Answer
                            Text(
                                text = res.shortHindiAnswer,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.inkPrimary,
                                fontWeight = FontWeight.Medium
                            )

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
