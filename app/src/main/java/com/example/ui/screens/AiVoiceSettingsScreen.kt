package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.SpeechRecognitionViewModel
import com.example.ui.VoiceLanguageOption
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestElevated
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import java.util.Locale

private val SPEECH_RATE_PRESETS = listOf(
    0.70f to "धीमी (0.7x)",
    0.95f to "सामान्य (1.0x)",
    1.25f to "तेज़ (1.25x)",
    1.50f to "बहुत तेज़ (1.5x)"
)

@Composable
fun AiVoiceSettingsScreen(
    speechViewModel: SpeechRecognitionViewModel,
    onNavigateBack: () -> Unit
) {
    BackHandler(onBack = onNavigateBack)

    val colors = LocalTarapurColors.current
    val state by speechViewModel.uiState.collectAsStateWithLifecycle()
    val rateDisplay = String.format(Locale.US, "%.2fx", state.ttsSpeechRate)

    com.example.ui.components.TarapurAmbientBackground(modifier = Modifier.fillMaxSize()) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(androidx.compose.ui.graphics.Color.Transparent),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
        ) {
            // Header
            Surface(
                color = DeepForestGreen,
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (colors.isDark) {
                            Modifier.border(
                                1.dp,
                                colors.headerBorder,
                                RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                            )
                        } else {
                            Modifier
                        }
                    )
            ) {
                Column(
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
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
                            IconButton(
                                onClick = {
                                    speechViewModel.stopSpeaking()
                                    onNavigateBack()
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(ForestElevated)
                                    .testTag("ai_voice_settings_back_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = BrightLimeGreen
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "AI Voice Settings",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PureWhite,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.testTag("ai_voice_settings_title")
                                )
                                Text(
                                    text = "आवाज़, भाषा और बोलने की गति (Accessibility)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrightLimeGreen,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        IconButton(
                            onClick = { speechViewModel.resetVoiceDefaults() },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("ai_voice_settings_reset_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Reset voice settings to default",
                                tint = PureWhite.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 16.dp,
                    bottom = 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Live Voice Preview & Auto-Speak Card
                item {
                    Surface(
                        color = colors.cardSurface,
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, colors.cardBorder, RoundedCornerShape(22.dp))
                            .testTag("voice_settings_preview_card")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Auto-Speak AI Replies",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.inkPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "AI का जवाब आते ही अपने-आप बोलकर सुनाएं",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.inkSecondary
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Switch(
                                    checked = state.autoSpeakEnabled,
                                    onCheckedChange = { speechViewModel.setAutoSpeakEnabled(it) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = DeepForestGreen,
                                        checkedTrackColor = BrightLimeGreen,
                                        uncheckedThumbColor = colors.inkSecondary,
                                        uncheckedTrackColor = colors.subtleSurface
                                    ),
                                    modifier = Modifier.testTag("voice_settings_autospeak_switch")
                                )
                            }

                            Spacer(Modifier.height(14.dp))

                            Button(
                                onClick = {
                                    if (state.isSpeaking) {
                                        speechViewModel.stopSpeaking()
                                    } else {
                                        speechViewModel.speakVoiceTest()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.primaryActionBg,
                                    contentColor = colors.primaryActionFg
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("voice_settings_preview_btn")
                            ) {
                                Icon(
                                    imageVector = if (state.isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = if (state.isSpeaking) "Stop preview" else "Test voice preview",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (state.isSpeaking) {
                                        "प्रीव्यू रोकें (Stop Preview)"
                                    } else {
                                        "टेस्ट आवाज़ सुनें (Preview Voice • $rateDisplay)"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            if (!state.ttsError.isNullOrBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = state.ttsError!!,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.errorFg,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                // 2. Speech Rate (Accessibility) Card
                item {
                    VoiceSettingsSectionCard(
                        icon = Icons.Filled.Speed,
                        title = "Speech Rate (बोलने की गति)",
                        subtitle = "बेहतर समझ (Accessibility) के लिए AI की बोलने की गति चुनें • अभी: $rateDisplay",
                        testTag = "voice_settings_speech_rate_card"
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "0.5x",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkSecondary,
                                fontWeight = FontWeight.Bold
                            )
                            Slider(
                                value = state.ttsSpeechRate,
                                onValueChange = { speechViewModel.setSpeechRate(it) },
                                valueRange = 0.5f..1.75f,
                                colors = SliderDefaults.colors(
                                    thumbColor = colors.headingAccent,
                                    activeTrackColor = colors.headingAccent,
                                    inactiveTrackColor = colors.subtleSurface
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 8.dp)
                                    .testTag("voice_settings_speech_rate_slider")
                            )
                            Text(
                                text = "1.75x",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkSecondary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SPEECH_RATE_PRESETS.forEach { (presetRate, label) ->
                                val selected = kotlin.math.abs(state.ttsSpeechRate - presetRate) < 0.08f
                                FilterChip(
                                    selected = selected,
                                    onClick = { speechViewModel.setSpeechRate(presetRate) },
                                    label = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = colors.primaryActionBg,
                                        selectedLabelColor = colors.primaryActionFg,
                                        containerColor = colors.subtleSurface,
                                        labelColor = colors.inkPrimary
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("voice_rate_preset_${(presetRate * 100).toInt()}")
                                )
                            }
                        }
                    }
                }

                // 3. Speech Recognition Language Selector
                item {
                    VoiceSettingsSectionCard(
                        icon = Icons.Filled.Mic,
                        title = "Speech Recognition Language (सुनने की भाषा)",
                        subtitle = "बोलकर सवाल पूछने (Mic Input) के लिए अपनी पसंदीदा भाषा चुनें",
                        testTag = "voice_settings_stt_card"
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            VoiceLanguageOption.entries.forEach { option ->
                                val selected = state.recognitionLanguageTag.equals(option.tag, ignoreCase = true)
                                LanguageSelectionRow(
                                    option = option,
                                    selected = selected,
                                    testTag = "voice_settings_stt_lang_${option.tag.lowercase()}",
                                    onClick = { speechViewModel.setRecognitionLanguage(option.tag) }
                                )
                            }
                        }
                    }
                }

                // 5. Text-to-Speech Output Language Selector
                item {
                    VoiceSettingsSectionCard(
                        icon = Icons.Filled.RecordVoiceOver,
                        title = "Text-to-Speech Language (बोलने की भाषा)",
                        subtitle = "AI के जवाब सुनने (TTS Output) के लिए भाषा चुनें",
                        testTag = "voice_settings_tts_card"
                    ) {
                        if (!state.ttsLanguageTag.equals(state.recognitionLanguageTag, ignoreCase = true)) {
                            OutlinedButton(
                                onClick = { speechViewModel.syncTtsLanguageToRecognition() },
                                border = BorderStroke(1.dp, colors.limeTintBorder),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("voice_settings_sync_lang_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Sync,
                                    contentDescription = "Match speech recognition language",
                                    tint = colors.headingAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "सुनने वाली भाषा के बराबर करें (Match Mic Language)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.headingAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            VoiceLanguageOption.entries.forEach { option ->
                                val selected = state.ttsLanguageTag.equals(option.tag, ignoreCase = true)
                                LanguageSelectionRow(
                                    option = option,
                                    selected = selected,
                                    testTag = "voice_settings_tts_lang_${option.tag.lowercase()}",
                                    onClick = { speechViewModel.setTtsLanguage(option.tag) }
                                )
                            }
                        }
                    }
                }

                item {
                    Spacer(Modifier.navigationBarsPadding())
                }
            }
        }
    }
    }
}

@Composable
private fun VoiceSettingsSectionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    testTag: String,
    content: @Composable () -> Unit
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(22.dp))
            .testTag(testTag)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.limeTintBg)
                        .border(1.dp, colors.limeTintBorder, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = colors.headingAccent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.inkPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkSecondary
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
private fun LanguageSelectionRow(
    option: VoiceLanguageOption,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = if (selected) colors.limeTintBg else colors.subtleSurface,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) colors.limeTintBorder else colors.cardBorder,
                shape = RoundedCornerShape(14.dp)
            )
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = selected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(
                    selectedColor = colors.headingAccent,
                    unselectedColor = colors.inkTertiary
                )
            )
            Spacer(Modifier.width(6.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = option.displayLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) colors.limeTintFg else colors.inkPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${option.subtitle} • ${option.tag}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkSecondary
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Selected language",
                    tint = colors.headingAccent,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
