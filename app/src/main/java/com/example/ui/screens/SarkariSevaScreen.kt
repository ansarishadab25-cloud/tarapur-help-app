package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.BiharNoticeAlert
import com.example.data.SarkariSevaData
import com.example.data.SarkariUpdateTopic
import com.example.data.ShikayatTarget
import com.example.data.TarapurConstants
import com.example.data.TarapurMapCategory
import com.example.data.UserProfile
import com.example.data.cache.AiQueryCacheEntity
import com.example.ui.AiAssistantUiState
import com.example.ui.AiShikayatUiState
import com.example.ui.AutoLiveUpdatesUiState
import com.example.ui.LiveBiharSearchUiState
import com.example.ui.OfflineGuideSection
import com.example.ui.OfflineGuideUiState
import com.example.ui.SpeechRecognitionViewModel
import com.example.ui.TarapurSarkariUpdatesUiState
import com.example.ui.components.SmartShikayatModal
import com.example.ui.components.TarapurAiAssistantCard
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestCardDark
import com.example.ui.theme.ForestElevated
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SarkariSevaScreen(
    selectedSubTab: Int,
    onSelectSubTab: (Int) -> Unit,
    onNavigateBack: () -> Unit = {},
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
    onOpenQrScanner: () -> Unit = {},
    onOpenTarapurMap: (TarapurMapCategory) -> Unit = {},
    onOpenLiveVoiceChat: () -> Unit = {},
    autoLiveUpdatesState: AutoLiveUpdatesUiState = AutoLiveUpdatesUiState(),
    onAutoLoadLiveUpdates: () -> Unit = {},
    onForceRefreshLiveUpdates: () -> Unit = {},
    liveBiharSearchState: LiveBiharSearchUiState = LiveBiharSearchUiState.Idle,
    onRunLiveBiharSearch: (String) -> Unit = {},
    onClearLiveBiharSearch: () -> Unit = {},
    tarapurSarkariUpdatesState: TarapurSarkariUpdatesUiState = TarapurSarkariUpdatesUiState(),
    onAutoLoadTarapurSarkariUpdates: () -> Unit = {},
    onForceRefreshTarapurSarkariUpdates: () -> Unit = {},
    onSelectTarapurSarkariTopic: (SarkariUpdateTopic) -> Unit = {},
    onSearchTarapurSarkariUpdates: (String) -> Unit = {},
    onClearTarapurSarkariSearch: () -> Unit = {},
    liveBiharNotices: List<BiharNoticeAlert> = emptyList(),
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
    frequentCachedQueries: List<String> = emptyList(),
    recentSearches: List<AiQueryCacheEntity> = emptyList(),
    speechViewModel: SpeechRecognitionViewModel = viewModel(),
    onDeleteRecentSearch: (String) -> Unit = {},
    onClearRecentSearches: () -> Unit = {},
    onOpenVoiceSettings: () -> Unit = {},
    onAskTarapurAssistant: (String) -> Unit,
    onRefreshTarapurAssistant: (String) -> Unit = onAskTarapurAssistant,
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
    val speechUiState by speechViewModel.uiState.collectAsStateWithLifecycle()
    var isTarapurNpSelected by rememberSaveable { mutableStateOf(true) }
    var activeShikayatTarget by remember { mutableStateOf<ShikayatTarget?>(null) }
    var pendingFormTemplateId by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingFormSubTypeIndex by rememberSaveable { mutableIntStateOf(0) }

    val resolvedDefaultName = userProfile?.kycFullName?.takeIf { it.isNotBlank() }
        ?: userProfile?.displayName?.takeIf { it.isNotBlank() }
        ?: authDisplayName
    val resolvedDefaultMobile = userProfile?.whatsappNumber ?: ""
    val resolvedDefaultWard = userProfile?.preferredArea?.takeIf { it.isNotBlank() }
        ?: TarapurConstants.AREAS.first()

    val subTabItems = listOf(
        0 to "आवश्यक सेवाएँ",
        12 to stringResource(R.string.sarkari_updates_tab_label),
        1 to "Nagar Panchayat",
        2 to "Jameen",
        3 to "Block / RTPS",
        4 to "SDM / DM",
        5 to "Offline Guide",
        6 to "ID / PAN / Passport",
        7 to "Form & Print (A4)",
        8 to "Education & Welfare",
        9 to "ताज़ा अपडेट्स",
        10 to "सड़क सेवा",
        11 to "बैंक / पोस्ट / वाहन"
    )

    LaunchedEffect(selectedSubTab) {
        listState.scrollToItem(0)
    }

    val target = activeShikayatTarget
    BackHandler(enabled = target != null) {
        onResetAiShikayat()
        activeShikayatTarget = null
    }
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(ForestElevated)
                            .testTag("sarkari_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Go back",
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.sarkari_hub_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = PureWhite,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sarkari_seva_title")
                    )
                    Spacer(Modifier.width(8.dp))
                    IconButton(
                        onClick = { onOpenTarapurMap(TarapurMapCategory.ALL) },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(ForestElevated)
                            .testTag("sarkari_map_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Map,
                            contentDescription = stringResource(R.string.action_tarapur_map),
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    IconButton(
                        onClick = onOpenQrScanner,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(ForestElevated)
                            .testTag("sarkari_qr_scan_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.QrCodeScanner,
                            contentDescription = stringResource(R.string.action_scan_qr),
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Sub-Tab Pills (Sarkari Updates shown prominently right after Essentials)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    subTabItems.forEach { (tabIndex, label) ->
                        val selected = selectedSubTab == tabIndex
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) BrightLimeGreen else ForestCardDark)
                                .border(
                                    width = 1.dp,
                                    color = if (selected) BrightLimeGreen else if (tabIndex == 12) BrightLimeGreen.copy(alpha = 0.5f) else ForestElevated,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { onSelectSubTab(tabIndex) }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .testTag("sarkari_subtab_$tabIndex"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (tabIndex == 12) {
                                    Icon(
                                        imageVector = Icons.Filled.Verified,
                                        contentDescription = "Verified .gov.in & .nic.in updates",
                                        tint = if (selected) DeepForestGreen else BrightLimeGreen,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                }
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
            }

            // Active Sub-Tab Body + Pull-to-Refresh + AI Tarapur Sahayak Hero + Citizen Helper Disclaimer
            val pullRefreshState = rememberPullToRefreshState()
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = onRefresh,
                state = pullRefreshState,
                indicator = {
                    PullToRefreshDefaults.Indicator(
                        state = pullRefreshState,
                        isRefreshing = isRefreshing,
                        containerColor = DeepForestGreen,
                        color = BrightLimeGreen,
                        modifier = Modifier.align(Alignment.TopCenter)
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("sarkari_pull_to_refresh")
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 16.dp,
                        bottom = bottomContentPadding + 24.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                // Top Hero Card: AI तारापुर सहायक (Voice & Text Smart Assistant)
                if (selectedSubTab != 5) {
                    item {
                        TarapurAiAssistantCard(
                            assistantState = aiAssistantState,
                            isOnline = offlineGuideState.isOnline,
                            frequentCachedQueries = frequentCachedQueries,
                            recentSearches = recentSearches,
                            voiceTriggerCounter = 0,
                            onAskAssistant = onAskTarapurAssistant,
                            onRefreshAssistant = onRefreshTarapurAssistant,
                            onResetAssistant = onResetTarapurAssistant,
                            onDeleteRecentSearch = onDeleteRecentSearch,
                            onClearRecentSearches = onClearRecentSearches,
                            onOpenVoiceSettings = onOpenVoiceSettings,
                            onOpenLiveVoiceChat = onOpenLiveVoiceChat,
                            onOpenPrefilledShikayat = { prefilledTarget ->
                                onResetAiShikayat()
                                activeShikayatTarget = prefilledTarget
                            },
                            onOpenUrgentBloodTask = onOpenUrgentBloodTask,
                            onShowMessage = onShowMessage,
                            speechViewModel = speechViewModel
                        )
                    }
                }

                item {
                    when (selectedSubTab) {
                        0 -> TarapurEssentialsTabContent(
                            liveBiharNotices = liveBiharNotices,
                            onOpenShikayat = {
                                onResetAiShikayat()
                                activeShikayatTarget = it
                            },
                            onOpenSubTab = { targetTab ->
                                onSelectSubTab(targetTab)
                                scope.launch { listState.animateScrollToItem(0) }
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
                        5 -> OfflineGuideTabContent(
                            state = offlineGuideState,
                            onSearchChange = onOfflineSearchChange,
                            onSelectSection = onOfflineSelectSection,
                            onRefreshOfflineCopy = onRefreshOfflineCopy,
                            onTogglePinContact = onTogglePinContact,
                            onToggleBookmarkGlossary = onToggleBookmarkGlossary,
                            onShowMessage = onShowMessage
                        )
                        6 -> IdPanPassportSevaSection(
                            onOpenShikayat = {
                                onResetAiShikayat()
                                activeShikayatTarget = it
                            }
                        )
                        7 -> TarapurFormPrintCenter(
                            defaultName = resolvedDefaultName,
                            defaultMobile = resolvedDefaultMobile,
                            defaultWardOrArea = resolvedDefaultWard,
                            initialTemplateId = pendingFormTemplateId,
                            initialSubTypeIndex = pendingFormSubTypeIndex,
                            onConsumeInitialTemplate = {
                                pendingFormTemplateId = null
                                pendingFormSubTypeIndex = 0
                            },
                            onShowMessage = onShowMessage
                        )
                        8 -> EducationWelfareSection(
                            onOpenPrintableForm = { templateId, subTypeIdx ->
                                pendingFormTemplateId = templateId
                                pendingFormSubTypeIndex = subTypeIdx
                                onSelectSubTab(7)
                                scope.launch { listState.animateScrollToItem(1) }
                            }
                        )
                        9 -> LatestBiharUpdatesSection(
                            liveNotices = liveBiharNotices,
                            autoLiveUpdatesState = autoLiveUpdatesState,
                            onAutoLoadLiveUpdates = onAutoLoadLiveUpdates,
                            onForceRefreshLiveUpdates = onForceRefreshLiveUpdates,
                            liveSearchState = liveBiharSearchState,
                            isOnline = offlineGuideState.isOnline,
                            isSpeaking = speechUiState.isSpeaking,
                            onRunLiveBiharSearch = onRunLiveBiharSearch,
                            onClearLiveBiharSearch = onClearLiveBiharSearch,
                            onSpeakText = { speechViewModel.speakText(it) },
                            onStopSpeaking = { speechViewModel.stopSpeaking() },
                            onShowMessage = onShowMessage
                        )
                        10 -> SadakSevaSection(
                            onOpenShikayat = {
                                onResetAiShikayat()
                                activeShikayatTarget = it
                            },
                            onOpenPrintableForm = { templateId, subTypeIdx ->
                                pendingFormTemplateId = templateId
                                pendingFormSubTypeIndex = subTypeIdx
                                onSelectSubTab(7)
                                scope.launch { listState.animateScrollToItem(1) }
                            }
                        )
                        11 -> BanksPostVahanHubSection(
                            onOpenPrintableForm = { templateId, subTypeIdx ->
                                pendingFormTemplateId = templateId
                                pendingFormSubTypeIndex = subTypeIdx
                                onSelectSubTab(7)
                                scope.launch { listState.animateScrollToItem(1) }
                            },
                            onShowMessage = onShowMessage
                        )
                        12 -> SarkariUpdatesSection(
                            state = tarapurSarkariUpdatesState,
                            isOnline = offlineGuideState.isOnline,
                            isSpeaking = speechUiState.isSpeaking,
                            onAutoLoad = onAutoLoadTarapurSarkariUpdates,
                            onForceRefresh = onForceRefreshTarapurSarkariUpdates,
                            onSelectTopic = onSelectTarapurSarkariTopic,
                            onSearchQuery = onSearchTarapurSarkariUpdates,
                            onClearSearch = onClearTarapurSarkariSearch,
                            onSpeakText = { speechViewModel.speakText(it) },
                            onStopSpeaking = { speechViewModel.stopSpeaking() },
                            onShowMessage = onShowMessage
                        )
                        else -> BanksPostVahanHubSection(
                            onOpenPrintableForm = { templateId, subTypeIdx ->
                                pendingFormTemplateId = templateId
                                pendingFormSubTypeIndex = subTypeIdx
                                onSelectSubTab(7)
                                scope.launch { listState.animateScrollToItem(1) }
                            },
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
        }
    }
}
