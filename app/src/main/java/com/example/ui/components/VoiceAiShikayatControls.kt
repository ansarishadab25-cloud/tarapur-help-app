package com.example.ui.components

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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SarkariSevaData
import com.example.data.ShikayatAiService
import com.example.data.VerifiedShikayatOfficer
import com.example.ui.AiShikayatUiState
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestCardDark
import com.example.ui.theme.ForestElevated
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite

@Composable
fun ActiveOfficerSummaryCard(
    issueTitle: String,
    departmentName: String,
    officerEmail: String,
    aiReason: String?,
    showOfficerSwitcher: Boolean,
    onToggleOfficerSwitcher: () -> Unit,
    onSelectManualOfficer: (VerifiedShikayatOfficer) -> Unit
) {
    val colors = LocalTarapurColors.current

    Surface(
        color = if (colors.isDark) colors.subtleSurface else DeepForestGreen,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (colors.isDark) {
                    Modifier.border(1.dp, colors.cardBorder, RoundedCornerShape(16.dp))
                } else {
                    Modifier
                }
            )
            .testTag("shikayat_active_officer_card")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (aiReason != null) {
                    Surface(
                        color = BrightLimeGreen,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = "AI Detected Officer",
                                tint = DeepForestGreen,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "AI Recommended Officer",
                                style = MaterialTheme.typography.labelSmall,
                                color = DeepForestGreen,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                } else {
                    Text(
                        text = issueTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = BrightLimeGreen,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.width(8.dp))

                Surface(
                    color = ForestElevated,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onToggleOfficerSwitcher)
                        .testTag("shikayat_change_officer_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (showOfficerSwitcher) "Hide" else "Change",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrightLimeGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = if (showOfficerSwitcher) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = "Toggle officer list",
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            Text(
                text = departmentName,
                style = MaterialTheme.typography.titleSmall,
                color = PureWhite,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "To: $officerEmail",
                style = MaterialTheme.typography.labelMedium,
                color = BrightLimeGreen
            )
            if (aiReason != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = aiReason,
                    style = MaterialTheme.typography.bodySmall,
                    color = PureWhite.copy(alpha = 0.88f)
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Date: ${SarkariSevaData.todayFormatted()} • Voice + Gemini AI Hindi Application",
                style = MaterialTheme.typography.labelSmall,
                color = PureWhite.copy(alpha = 0.72f)
            )

            if (showOfficerSwitcher) {
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ShikayatAiService.VERIFIED_OFFICERS.forEach { officer ->
                        val isSelected = officer.email.equals(officerEmail, ignoreCase = true)
                        Surface(
                            color = if (isSelected) BrightLimeGreen else ForestCardDark,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectManualOfficer(officer) }
                                .testTag("shikayat_officer_option_${officer.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = officer.departmentName,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isSelected) DeepForestGreen else PureWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = officer.email,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) DeepForestGreen.copy(alpha = 0.82f) else PureWhite.copy(alpha = 0.74f)
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "Selected officer",
                                        tint = DeepForestGreen,
                                        modifier = Modifier.size(18.dp)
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

@Composable
fun VoiceHindiInputSection(
    isVoiceSupported: Boolean,
    isListening: Boolean,
    partialSpeechText: String,
    voiceError: String?,
    onToggleListening: () -> Unit
) {
    val colors = LocalTarapurColors.current
    val pulseTransition = rememberInfiniteTransition(label = "micPulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "micPulseAlpha"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Button(
            onClick = onToggleListening,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isListening) colors.errorBg else BrightLimeGreen,
                contentColor = if (isListening) colors.errorFg else DeepForestGreen
            ),
            border = if (isListening) BorderStroke(1.5.dp, colors.errorFg) else null,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("shikayat_voice_mic_button")
        ) {
            Icon(
                imageVector = if (isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                contentDescription = if (isListening) "Stop Hindi voice input" else "Speak problem in Hindi",
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (isListening) "Stop Listening (Sun raha hoon...)" else "Bolkar Batayein (Speak in Hindi)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold
            )
        }

        if (isListening) {
            Spacer(Modifier.height(8.dp))
            Surface(
                color = colors.limeTintBg,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.limeTintBorder, RoundedCornerShape(12.dp))
                    .testTag("shikayat_voice_listening_banner")
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .alpha(pulseAlpha)
                                .clip(CircleShape)
                                .background(colors.errorFg)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Sun raha hoon... boliye (Hindi / Hinglish)",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.headingAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (partialSpeechText.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "\"$partialSpeechText\"",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkPrimary
                        )
                    }
                }
            }
        }

        if (!isVoiceSupported) {
            Spacer(Modifier.height(8.dp))
            VoiceFallbackNoteCard(
                message = "Is device par voice recognition uplabdh nahi hai. Koi baat nahi — aap neeche Hindi ya Hinglish me apni samasya type karein."
            )
        } else if (voiceError != null) {
            Spacer(Modifier.height(8.dp))
            VoiceFallbackNoteCard(message = voiceError)
        }
    }
}

@Composable
private fun VoiceFallbackNoteCard(message: String) {
    val colors = LocalTarapurColors.current
    Surface(
        color = colors.warningBg,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("shikayat_voice_fallback_note")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Filled.WarningAmber,
                contentDescription = "Voice notice",
                tint = colors.warningFg,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(17.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = colors.warningFg
            )
        }
    }
}

@Composable
fun GeminiAiGenerateSection(
    aiState: AiShikayatUiState,
    onGenerateClick: () -> Unit
) {
    val colors = LocalTarapurColors.current
    val isLoading = aiState is AiShikayatUiState.Loading

    Column(modifier = Modifier.fillMaxWidth()) {
        Button(
            onClick = onGenerateClick,
            enabled = !isLoading,
            colors = ButtonDefaults.buttonColors(
                containerColor = DeepForestGreen,
                contentColor = BrightLimeGreen
            ),
            border = BorderStroke(1.5.dp, BrightLimeGreen),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("shikayat_ai_generate_button")
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(19.dp),
                    color = BrightLimeGreen,
                    strokeWidth = 2.dp
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "AI Officer & Hindi Letter bana raha hai...",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = "Generate application with Gemini AI",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "AI se Sarkari Application Banwayein",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        if (aiState is AiShikayatUiState.Error) {
            Spacer(Modifier.height(8.dp))
            Surface(
                color = colors.errorBg,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shikayat_ai_error_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.ErrorOutline,
                        contentDescription = "AI Error",
                        tint = colors.errorFg,
                        modifier = Modifier
                            .padding(top = 1.dp)
                            .size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = aiState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.errorFg
                    )
                }
            }
        }
    }
}
