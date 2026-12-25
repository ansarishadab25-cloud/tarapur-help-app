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
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AddRoad
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import com.example.ui.components.bouncyClickable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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

    var serviceSearchQuery by rememberSaveable { mutableStateOf("") }

    val subTabItems = listOf(
        0 to "🏠 सभी सेवाएँ",
        12 to "🏛 अपडेट",
        1 to "🏢 नगर",
        2 to "🗺 ज़मीन",
        3 to "📄 RTPS",
        4 to "⚖️ SDM",
        5 to "📴 ऑफलाइन",
        6 to "🪪 आधार/PAN",
        7 to "🖨 प्रिंट",
        8 to "🎓 शिक्षा",
        9 to "📰 खबरें",
        10 to "🛣 सड़क",
        11 to "🏦 बैंक"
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
            .background(androidx.compose.ui.graphics.Color.Transparent),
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
                        onClick = {
                            if (selectedSubTab != 0) onSelectSubTab(0) else onNavigateBack()
                        },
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (selectedSubTab == 0) {
                                stringResource(R.string.sarkari_hub_title)
                            } else {
                                subTabItems.firstOrNull { it.first == selectedSubTab }?.second
                                    ?: stringResource(R.string.sarkari_hub_title)
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.testTag("sarkari_seva_title")
                        )
                        if (selectedSubTab != 0) {
                            Text(
                                text = "← सभी सेवाएँ देखने के लिए ऊपर टैप करें",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrightLimeGreen.copy(alpha = 0.9f)
                            )
                        }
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
                // Top Hero Card: AI तारापुर सहायक (ONLY in the main Sarkari Seva view)
                if (selectedSubTab == 0) {
                    item {
                        TarapurAiAssistantCard(
                            assistantState = aiAssistantState,
                            isOnline = offlineGuideState.isOnline,
                            frequentCachedQueries = frequentCachedQueries,
                            recentSearches = recentSearches,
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

                    // Colorful, searchable 3-column visual service directory (1-tap easy navigation)
                    item {
                        SarkariVisualServiceGrid(
                            searchQuery = serviceSearchQuery,
                            onSearchQueryChange = { serviceSearchQuery = it },
                            onSelectService = { targetTab ->
                                onSelectSubTab(targetTab)
                                scope.launch { listState.animateScrollToItem(0) }
                            }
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

private data class SarkariQuickTile(
    val tabIndex: Int,
    val titleHindi: String,
    val keywords: String,
    val icon: ImageVector,
    val accent: Color,
    val tintLight: Color,
    val tintDark: Color
)

@Composable
private fun SarkariVisualServiceGrid(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSelectService: (Int) -> Unit
) {
    val colors = LocalTarapurColors.current
    val tiles = remember {
        listOf(
            SarkariQuickTile(12, "सरकारी अपडेट", "sarkari updates gov nic yojana news", Icons.Filled.Verified, Color(0xFF059669), Color(0xFFECFDF5), Color(0xFF103425)),
            SarkariQuickTile(3, "जाति / आय\nRTPS", "rtps jati aay niwas block certificate", Icons.Filled.Description, Color(0xFF2563EB), Color(0xFFEFF6FF), Color(0xFF13294A)),
            SarkariQuickTile(2, "ज़मीन /\nखतियान", "jameen land khatiyan bhumi survey mutation", Icons.Filled.Map, Color(0xFFD97706), Color(0xFFFFFBEB), Color(0xFF3A280A)),
            SarkariQuickTile(6, "आधार / PAN\nपासपोर्ट", "id pan aadhaar voter passport", Icons.Filled.Badge, Color(0xFF7C3AED), Color(0xFFF5F3FF), Color(0xFF2A194B)),
            SarkariQuickTile(8, "शिक्षा /\nछात्रवृत्ति", "education scholarship school bharti yojana", Icons.Filled.School, Color(0xFF0891B2), Color(0xFFECFEFF), Color(0xFF10313C)),
            SarkariQuickTile(7, "फॉर्म &\nA4 प्रिंट", "form print pdf application a4", Icons.Filled.Print, Color(0xFFEA580C), Color(0xFFFFF7ED), Color(0xFF3E1F0F)),
            SarkariQuickTile(11, "बैंक / पोस्ट\nवाहन", "bank ifsc post office vahan rc dl", Icons.Filled.AccountBalance, Color(0xFF4F46E5), Color(0xFFEEF2FF), Color(0xFF1D2047)),
            SarkariQuickTile(10, "सड़क सेवा", "sadak road highway complaint", Icons.Filled.AddRoad, Color(0xFF475569), Color(0xFFF1F5F9), Color(0xFF1E293B)),
            SarkariQuickTile(1, "नगर पंचायत\nवार्ड", "nagar panchayat ward gram", Icons.Filled.LocationCity, Color(0xFF0D9488), Color(0xFFF0FDFA), Color(0xFF103532)),
            SarkariQuickTile(4, "SDM / DM\nशिकायत", "sdm dm lok shikayat grievance", Icons.Filled.Gavel, Color(0xFFDC2626), Color(0xFFFEF2F2), Color(0xFF421618)),
            SarkariQuickTile(9, "ताज़ा बिहार\nखबरें", "latest bihar news updates university", Icons.Filled.Campaign, Color(0xFFDB2777), Color(0xFFFDF2F8), Color(0xFF3D162B)),
            SarkariQuickTile(5, "ऑफलाइन\nगाइड", "offline guide helpline number glossary", Icons.Filled.OfflinePin, Color(0xFF16A34A), Color(0xFFF0FDF4), Color(0xFF113320))
        )
    }

    val query = searchQuery.trim().lowercase()
    val filteredTiles = remember(tiles, query) {
        if (query.isBlank()) tiles
        else tiles.filter {
            it.titleHindi.lowercase().contains(query) || it.keywords.contains(query)
        }
    }

    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(24.dp))
            .testTag("sarkari_visual_service_grid")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column {
                Text(
                    text = "सभी सरकारी सेवाएँ (1 टैप में खोलें)",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "ऊपर दाएँ-बाएँ स्क्रॉल करने की ज़रूरत नहीं — सीधा चुनें",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkSecondary
                )
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        text = "खोजें: जाति, ज़मीन, राशन, बैंक, पैन...",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search services",
                        tint = colors.headingAccent,
                        modifier = Modifier.size(18.dp)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Clear search",
                                tint = colors.inkSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = colors.inkPrimary,
                    unfocusedTextColor = colors.inkPrimary,
                    focusedContainerColor = colors.subtleSurface,
                    unfocusedContainerColor = colors.subtleSurface,
                    focusedBorderColor = colors.headingAccent,
                    unfocusedBorderColor = colors.cardBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sarkari_service_search_input")
            )

            if (filteredTiles.isEmpty()) {
                Text(
                    text = "कोई सेवा नहीं मिली — कुछ और लिखकर खोजें।",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp)
                )
            } else {
                filteredTiles.chunked(3).forEach { rowTiles ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowTiles.forEach { tile ->
                            Surface(
                                color = if (colors.isDark) tile.tintDark else tile.tintLight,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(94.dp)
                                    .border(
                                        1.dp,
                                        tile.accent.copy(alpha = if (colors.isDark) 0.40f else 0.25f),
                                        RoundedCornerShape(18.dp)
                                    )
                                    .clip(RoundedCornerShape(18.dp))
                                    .bouncyClickable { onSelectService(tile.tabIndex) }
                                    .testTag("sarkari_grid_tile_${tile.tabIndex}")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 6.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(11.dp))
                                            .background(tile.accent),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = tile.icon,
                                            contentDescription = tile.titleHindi,
                                            tint = PureWhite,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = tile.titleHindi,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (colors.isDark) PureWhite else colors.inkPrimary,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        repeat(3 - rowTiles.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
