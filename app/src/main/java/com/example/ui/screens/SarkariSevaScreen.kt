package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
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
import com.example.ui.components.bouncyClickable
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestCardDark
import com.example.ui.theme.ForestElevated
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import com.example.util.AppLanguageStore
import com.example.util.isEnglishMode
import com.example.util.tr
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
    val context = LocalContext.current
    val isEnglish = isEnglishMode()
    val colors = LocalTarapurColors.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val speechUiState by speechViewModel.uiState.collectAsStateWithLifecycle()
    var isTarapurNpSelected by rememberSaveable { mutableStateOf(true) }
    var activeShikayatTarget by remember { mutableStateOf<ShikayatTarget?>(null) }
    var pendingFormTemplateId by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingFormSubTypeIndex by rememberSaveable { mutableIntStateOf(0) }
    var serviceSearchQuery by rememberSaveable { mutableStateOf("") }
    var showLocalEssentials by rememberSaveable { mutableStateOf(false) }

    val subTabItems = listOf(
        0 to tr("सभी सेवाएँ", "All"),
        3 to tr("RTPS", "RTPS"),
        2 to tr("ज़मीन", "Land"),
        12 to tr("अपडेट", "Updates"),
        1 to tr("नगर", "Nagar"),
        6 to tr("ID / PAN", "ID / PAN"),
        7 to tr("प्रिंट", "Print"),
        4 to tr("शिकायत", "SDM / DM"),
        5 to tr("ऑफलाइन", "Offline"),
        8 to tr("शिक्षा", "Education"),
        9 to tr("खबरें", "News"),
        10 to tr("सड़क", "Roads"),
        11 to tr("बैंक", "Banks")
    )

    val resolvedDefaultName = userProfile?.kycFullName?.takeIf { it.isNotBlank() }
        ?: userProfile?.displayName?.takeIf { it.isNotBlank() }
        ?: authDisplayName
    val resolvedDefaultMobile = userProfile?.whatsappNumber ?: ""
    val resolvedDefaultWard = userProfile?.preferredArea?.takeIf { it.isNotBlank() }
        ?: TarapurConstants.AREAS.first()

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
            defaultName = resolvedDefaultName,
            defaultMobile = resolvedDefaultMobile,
            defaultWardOrArea = resolvedDefaultWard,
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
            .background(Color.Transparent),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
        ) {
            // Clean Deep Forest Green Header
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
                    .padding(horizontal = 16.dp, vertical = 14.dp)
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
                            text = tr("तारापुर • 813221", "Tarapur • 813221"),
                            style = MaterialTheme.typography.labelSmall,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = ForestElevated,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .border(1.dp, BrightLimeGreen.copy(alpha = 0.35f), RoundedCornerShape(50))
                                .clickable { AppLanguageStore.toggle(context) }
                                .testTag("sarkari_lang_toggle_button")
                        ) {
                            Text(
                                text = if (isEnglish) "हि" else "EN",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrightLimeGreen,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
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
                                    text = tr("मेरी शिकायतें", "Complaints"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrightLimeGreen,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = tr("मेरी शिकायतें खोलें", "Open complaints"),
                                    tint = BrightLimeGreen,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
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
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(ForestElevated)
                            .testTag("sarkari_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = tr("पीछे जाएँ", "Go back"),
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (selectedSubTab == 0) {
                                tr("सरकारी सेवा", "Sarkari Services")
                            } else {
                                subTabItems.firstOrNull { it.first == selectedSubTab }?.second
                                    ?: tr("सरकारी सेवा", "Sarkari Services")
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.testTag("sarkari_seva_title")
                        )
                        Text(
                            text = if (selectedSubTab == 0) {
                                tr("जो काम हो, बस उस कार्ड पर टैप करें", "Simply tap the service you need")
                            } else {
                                tr("← वापस सभी सेवाएँ पर जाएँ", "← Tap back to see all services")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite.copy(alpha = 0.80f)
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Clean Minimal Pill Bar (no emoji clutter; keeps sarkari_subtab_* tags intact)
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
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) BrightLimeGreen else ForestCardDark)
                                .border(
                                    width = 1.dp,
                                    color = if (selected) BrightLimeGreen else PureWhite.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(50)
                                )
                                .clickable { onSelectSubTab(tabIndex) }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                .testTag("sarkari_subtab_$tabIndex"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = if (selected) DeepForestGreen else PureWhite
                            )
                        }
                    }
                }
            }

            // Active Body + Pull-to-Refresh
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
                        top = 14.dp,
                        bottom = bottomContentPadding + 24.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Main Tab 0: Clean AI Assistant + Grouped 2-Column Easy Service Directory + Collapsible Essentials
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

                        item {
                            SarkariEasyServiceDirectory(
                                searchQuery = serviceSearchQuery,
                                onSearchQueryChange = { serviceSearchQuery = it },
                                onSelectService = { targetTab ->
                                    onSelectSubTab(targetTab)
                                    scope.launch { listState.animateScrollToItem(0) }
                                }
                            )
                        }

                        // Collapsible Local Tarapur Essentials (keeps main screen uncluttered!)
                        item {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Surface(
                                    color = colors.cardSurface,
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, colors.limeTintBorder, RoundedCornerShape(20.dp))
                                        .clip(RoundedCornerShape(20.dp))
                                        .clickable { showLocalEssentials = !showLocalEssentials }
                                        .testTag("sarkari_essentials_toggle")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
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
                                                    imageVector = Icons.Filled.Bolt,
                                                    contentDescription = null,
                                                    tint = DeepForestGreen,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                            Spacer(Modifier.width(12.dp))
                                            Column {
                                                Text(
                                                    text = tr(
                                                        "बिजली, अस्पताल, स्कूल व किसान",
                                                        "Electricity, Hospital, School & Farmer"
                                                    ),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = colors.inkPrimary,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                                Text(
                                                    text = tr(
                                                        "हेल्पलाइन नंबर व शिकायत देखने के लिए टैप करें",
                                                        "Tap to view helplines & complaints"
                                                    ),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.inkSecondary
                                                )
                                            }
                                        }
                                        Icon(
                                            imageVector = if (showLocalEssentials) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                            contentDescription = null,
                                            tint = colors.headingAccent
                                        )
                                    }
                                }
                                AnimatedVisibility(visible = showLocalEssentials) {
                                    Column(modifier = Modifier.padding(top = 12.dp)) {
                                        TarapurEssentialsTabContent(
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
                                    }
                                }
                            }
                        }
                    } else {
                        item {
                            when (selectedSubTab) {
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
                                        scope.launch { listState.animateScrollToItem(0) }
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
                                        scope.launch { listState.animateScrollToItem(0) }
                                    }
                                )
                                11 -> BanksPostVahanHubSection(
                                    onOpenPrintableForm = { templateId, subTypeIdx ->
                                        pendingFormTemplateId = templateId
                                        pendingFormSubTypeIndex = subTypeIdx
                                        onSelectSubTab(7)
                                        scope.launch { listState.animateScrollToItem(0) }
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
                                        scope.launch { listState.animateScrollToItem(0) }
                                    },
                                    onShowMessage = onShowMessage
                                )
                            }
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

private data class SarkariEasyCard(
    val tabIndex: Int,
    val titleHi: String,
    val titleEn: String,
    val subtitleHi: String,
    val subtitleEn: String,
    val keywords: String,
    val icon: ImageVector,
    val accent: Color,
    val tintLight: Color,
    val tintDark: Color
)

@Composable
private fun SarkariEasyServiceDirectory(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSelectService: (Int) -> Unit
) {
    val colors = LocalTarapurColors.current
    val isEnglish = isEnglishMode()

    val groups = remember {
        listOf(
            Triple("सबसे ज़्यादा ज़रूरी", "Most Used", listOf(
                SarkariEasyCard(3, "जाति / आय / निवास", "RTPS Certificates", "ऑनलाइन प्रमाण पत्र", "Caste, income, residence", "rtps jati aay niwas block certificate", Icons.Filled.Description, Color(0xFF2563EB), Color(0xFFEFF6FF), Color(0xFF13294A)),
                SarkariEasyCard(2, "ज़मीन / खतियान", "Land & Khatiyan", "दाखिल-खारिज व सर्वे", "Mutation & Bihar Bhumi", "jameen land khatiyan bhumi survey mutation", Icons.Filled.Map, Color(0xFFD97706), Color(0xFFFFFBEB), Color(0xFF3A280A)),
                SarkariEasyCard(6, "आधार / PAN / वोटर", "ID, PAN & Voter", "नया कार्ड व सुधार", "Apply & update IDs", "id pan aadhaar voter passport", Icons.Filled.Badge, Color(0xFF7C3AED), Color(0xFFF5F3FF), Color(0xFF2A194B)),
                SarkariEasyCard(7, "फॉर्म व A4 प्रिंट", "Forms & Print", "आवेदन लिखें व प्रिंट", "Ready printable letters", "form print pdf application a4", Icons.Filled.Print, Color(0xFFEA580C), Color(0xFFFFF7ED), Color(0xFF3E1F0F))
            )),
            Triple("तारापुर ऑफिस व मदद", "Tarapur Offices", listOf(
                SarkariEasyCard(1, "नगर पंचायत / वार्ड", "Nagar Panchayat", "सफ़ाई, पानी व लाइट", "Ward & civic services", "nagar panchayat ward gram water light", Icons.Filled.LocationCity, Color(0xFF0D9488), Color(0xFFF0FDFA), Color(0xFF103532)),
                SarkariEasyCard(4, "SDM / DM शिकायत", "SDM / DM Grievance", "अधिकारी नंबर व शिकायत", "Officers & Lok Shikayat", "sdm dm lok shikayat grievance officer", Icons.Filled.Gavel, Color(0xFFDC2626), Color(0xFFFEF2F2), Color(0xFF421618)),
                SarkariEasyCard(10, "सड़क सेवा", "Road Seva", "गड्ढे व सड़क सुधार", "Road repair complaints", "sadak road highway complaint", Icons.Filled.AddRoad, Color(0xFF475569), Color(0xFFF1F5F9), Color(0xFF1E293B)),
                SarkariEasyCard(5, "ऑफलाइन गाइड", "Offline Guide", "बिना नेट नंबर व जानकारी", "Works without internet", "offline guide helpline number glossary", Icons.Filled.OfflinePin, Color(0xFF16A34A), Color(0xFFF0FDF4), Color(0xFF113320))
            )),
            Triple("अपडेट, पढ़ाई और बैंक", "Updates & More", listOf(
                SarkariEasyCard(12, "सरकारी अपडेट", "Govt Updates", "सिर्फ़ .gov.in योजनाएँ", "Verified schemes & news", "sarkari updates gov nic yojana news", Icons.Filled.Verified, Color(0xFF059669), Color(0xFFECFDF5), Color(0xFF103425)),
                SarkariEasyCard(9, "ताज़ा बिहार खबरें", "Bihar Updates", "भर्ती, रिज़ल्ट व नोटिस", "Exams, jobs & university", "latest bihar news updates university bharti", Icons.Filled.Campaign, Color(0xFFDB2777), Color(0xFFFDF2F8), Color(0xFF3D162B)),
                SarkariEasyCard(8, "शिक्षा व छात्रवृत्ति", "Education & Grants", "स्कॉलरशिप व कॉलेज", "Student portals & aid", "education scholarship school college yojana", Icons.Filled.School, Color(0xFF0891B2), Color(0xFFECFEFF), Color(0xFF10313C)),
                SarkariEasyCard(11, "बैंक / पोस्ट / वाहन", "Bank, Post & Vehicle", "IFSC, RC व लाइसेंस", "Finance & Vahan portals", "bank ifsc post office vahan rc dl", Icons.Filled.AccountBalance, Color(0xFF4F46E5), Color(0xFFEEF2FF), Color(0xFF1D2047))
            ))
        )
    }

    val query = searchQuery.trim().lowercase()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sarkari_visual_service_grid"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = {
                Text(
                    text = tr("खोजें: जाति, ज़मीन, राशन, बैंक, पैन...", "Search: caste, land, PAN, bank..."),
                    style = MaterialTheme.typography.bodyMedium,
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
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Clear search",
                            tint = colors.inkSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = colors.inkPrimary,
                unfocusedTextColor = colors.inkPrimary,
                focusedContainerColor = colors.cardSurface,
                unfocusedContainerColor = colors.cardSurface,
                focusedBorderColor = colors.headingAccent,
                unfocusedBorderColor = colors.cardBorder
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sarkari_service_search_input")
        )

        val groupedMatches = groups.mapNotNull { (titleHi, titleEn, cards) ->
            val filtered = if (query.isBlank()) cards else cards.filter {
                it.titleHi.lowercase().contains(query) ||
                    it.titleEn.lowercase().contains(query) ||
                    it.subtitleHi.lowercase().contains(query) ||
                    it.subtitleEn.lowercase().contains(query) ||
                    it.keywords.contains(query)
            }
            if (filtered.isNotEmpty()) Triple(titleHi, titleEn, filtered) else null
        }

        groupedMatches.forEach { (titleHi, titleEn, filtered) ->
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isEnglish) titleEn else titleHi,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                filtered.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { card ->
                            Surface(
                                color = if (colors.isDark) card.tintDark else card.tintLight,
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .border(
                                        1.dp,
                                        card.accent.copy(alpha = if (colors.isDark) 0.42f else 0.25f),
                                        RoundedCornerShape(20.dp)
                                    )
                                    .clip(RoundedCornerShape(20.dp))
                                    .bouncyClickable { onSelectService(card.tabIndex) }
                                    .testTag("sarkari_grid_tile_${card.tabIndex}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(card.accent),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = card.icon,
                                            contentDescription = null,
                                            tint = PureWhite,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = if (isEnglish) card.titleEn else card.titleHi,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (colors.isDark) PureWhite else colors.inkPrimary,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (isEnglish) card.subtitleEn else card.subtitleHi,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (colors.isDark) PureWhite.copy(alpha = 0.78f) else colors.inkSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        if (groupedMatches.isEmpty()) {
            Text(
                text = tr("कोई सेवा नहीं मिली — कुछ और लिखकर खोजें।", "No matching service found."),
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            )
        }
    }
}
