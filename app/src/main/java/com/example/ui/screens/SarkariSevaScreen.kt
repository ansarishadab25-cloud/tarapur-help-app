package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SarkariSevaData
import com.example.data.ShikayatTarget
import com.example.data.TarapurConstants
import com.example.data.UserProfile
import com.example.ui.AiAssistantUiState
import com.example.ui.AiShikayatUiState
import com.example.ui.OfflineGuideSection
import com.example.ui.OfflineGuideUiState
import com.example.ui.components.SmartShikayatModal
import com.example.ui.components.TarapurAiAssistantCard
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestCardDark
import com.example.ui.theme.ForestElevated
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.launch

@Composable
fun SarkariSevaScreen(
    selectedSubTab: Int,
    onSelectSubTab: (Int) -> Unit,
    isGuest: Boolean,
    userProfile: UserProfile?,
    authDisplayName: String,
    isSubmitting: Boolean,
    aiShikayatState: AiShikayatUiState,
    onGenerateAiShikayat: (
        problemText: String,
        applicantName: String,
        mobileNumber: String,
        wardOrVillage: String,
        currentDepartmentHint: String
    ) -> Unit,
    onResetAiShikayat: () -> Unit,
    aiAssistantState: AiAssistantUiState,
    onAskTarapurAssistant: (String) -> Unit,
    onResetTarapurAssistant: () -> Unit,
    onOpenUrgentBloodTask: () -> Unit,
    offlineGuideState: OfflineGuideUiState,
    onOfflineSearchChange: (String) -> Unit,
    onOfflineSelectSection: (OfflineGuideSection) -> Unit,
    onRefreshOfflineCopy: () -> Unit,
    onTogglePinContact: (String, Boolean) -> Unit,
    onToggleBookmarkGlossary: (String, Boolean) -> Unit,
    onOpenMeriShikayatein: () -> Unit,
    onShowMessage: (String) -> Unit,
    onRequireLoginToSave: () -> Unit,
    onSaveComplaint: (
        title: String,
        department: String,
        area: String,
        details: String,
        citizenName: String,
        citizenMobile: String,
        officerEmail: String,
        portalUrl: String,
        status: String,
        onSaved: () -> Unit
    ) -> Unit,
    bottomContentPadding: Dp
) {
    val colors = LocalTarapurColors.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    var isTarapurNpSelected by rememberSaveable { mutableStateOf(true) }
    var activeShikayatTarget by remember { mutableStateOf<ShikayatTarget?>(null) }
    var voiceTriggerCounter by remember { mutableIntStateOf(0) }

    val subTabs = listOf(
        "आवश्यक सेवाएँ",
        "Nagar Panchayat",
        "Jameen",
        "Block / RTPS",
        "SDM / DM",
        "Offline Guide"
    )

    val target = activeShikayatTarget
    if (target != null) {
        SmartShikayatModal(
            target = target,
            defaultName = userProfile?.kycFullName?.takeIf { it.isNotBlank() }
                ?: userProfile?.displayName?.takeIf { it.isNotBlank() }
                ?: authDisplayName,
            defaultMobile = userProfile?.whatsappNumber ?: "",
            defaultWardOrArea = userProfile?.preferredArea?.takeIf { it.isNotBlank() }
                ?: TarapurConstants.AREAS.first(),
            isGuest = isGuest,
            isSubmitting = isSubmitting,
            aiShikayatState = aiShikayatState,
            onGenerateAiShikayat = onGenerateAiShikayat,
            onResetAiShikayat = onResetAiShikayat,
            onDismiss = {
                onResetAiShikayat()
                activeShikayatTarget = null
            },
            onShowMessage = onShowMessage,
            onRequireLoginToSave = onRequireLoginToSave,
            onSaveToFirestore = onSaveComplaint
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
        ) {
            // Deep Forest Green Header + 6 Sub-Tab Switcher
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .background(DeepForestGreen)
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
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = BrightLimeGreen,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "Tarapur Block & Munger • 813221",
                            style = MaterialTheme.typography.labelSmall,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Surface(
                        color = ForestElevated,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onOpenMeriShikayatein)
                            .testTag("sarkari_open_shikayatein_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Meri Shikayatein",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrightLimeGreen,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Open Meri Shikayatein",
                                tint = BrightLimeGreen,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = stringResource(R.string.sarkari_hub_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = PureWhite,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.testTag("sarkari_seva_title")
                )

                Spacer(Modifier.height(14.dp))

                // 6 Sub-Tab Pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    subTabs.forEachIndexed { index, label ->
                        val selected = selectedSubTab == index
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) BrightLimeGreen else ForestCardDark)
                                .border(
                                    width = 1.dp,
                                    color = if (selected) BrightLimeGreen else ForestElevated,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { onSelectSubTab(index) }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .testTag("sarkari_subtab_$index"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) DeepForestGreen else PureWhite
                            )
                        }
                    }
                }
            }

            // Active Sub-Tab Body + AI Tarapur Sahayak Hero + Citizen Helper Disclaimer
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 16.dp,
                    bottom = bottomContentPadding + 88.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top Hero Card: AI तारापुर सहायक (Voice & Text Smart Assistant)
                if (selectedSubTab != 5) {
                    item {
                        TarapurAiAssistantCard(
                            assistantState = aiAssistantState,
                            voiceTriggerCounter = voiceTriggerCounter,
                            onAskAssistant = onAskTarapurAssistant,
                            onResetAssistant = onResetTarapurAssistant,
                            onOpenPrefilledShikayat = { prefilledTarget ->
                                onResetAiShikayat()
                                activeShikayatTarget = prefilledTarget
                            },
                            onOpenUrgentBloodTask = onOpenUrgentBloodTask
                        )
                    }
                }

                item {
                    when (selectedSubTab) {
                        0 -> TarapurEssentialsTabContent(
                            onOpenShikayat = {
                                onResetAiShikayat()
                                activeShikayatTarget = it
                            }
                        )
                        1 -> NagarPanchayatTabContent(
                            isTarapurNpSelected = isTarapurNpSelected,
                            onToggleBody = { isTarapurNpSelected = it },
                            onOpenShikayat = {
                                onResetAiShikayat()
                                activeShikayatTarget = it
                            }
                        )
                        2 -> JameenTabContent(
                            onOpenShikayat = {
                                onResetAiShikayat()
                                activeShikayatTarget = it
                            }
                        )
                        3 -> BlockTabContent(
                            onOpenShikayat = {
                                onResetAiShikayat()
                                activeShikayatTarget = it
                            }
                        )
                        4 -> SdmDmLokShikayatTabContent(
                            onOpenShikayat = {
                                onResetAiShikayat()
                                activeShikayatTarget = it
                            }
                        )
                        else -> OfflineGuideTabContent(
                            state = offlineGuideState,
                            onSearchChange = onOfflineSearchChange,
                            onSelectSection = onOfflineSelectSection,
                            onRefreshOfflineCopy = onRefreshOfflineCopy,
                            onTogglePinContact = onTogglePinContact,
                            onToggleBookmarkGlossary = onToggleBookmarkGlossary,
                            onShowMessage = onShowMessage
                        )
                    }
                }

                // Clear Citizen Helper Disclaimer Footer
                item {
                    Surface(
                        color = DeepForestGreen,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (colors.isDark) {
                                    Modifier.border(1.dp, colors.cardBorder, RoundedCornerShape(18.dp))
                                } else {
                                    Modifier
                                }
                            )
                            .testTag("sarkari_disclaimer_footer")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = "Disclaimer",
                                tint = BrightLimeGreen,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(18.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = SarkariSevaData.CITIZEN_DISCLAIMER,
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite.copy(alpha = 0.88f)
                            )
                        }
                    }
                }
            }
        }

        // Floating Mic Button for 1-Tap Hindi Voice AI Assistant anywhere inside Sarkari Seva
        if (selectedSubTab != 5) {
            ExtendedFloatingActionButton(
                onClick = {
                    scope.launch {
                        listState.animateScrollToItem(0)
                    }
                    voiceTriggerCounter += 1
                },
                containerColor = BrightLimeGreen,
                contentColor = DeepForestGreen,
                shape = CircleShape,
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = "Speak to AI Tarapur Sahayak",
                        modifier = Modifier.size(22.dp)
                    )
                },
                text = {
                    Text(
                        text = "बोलकर पूछें",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = bottomContentPadding + 16.dp)
                    .testTag("sarkari_floating_mic_fab")
            )
        }
    }
}
