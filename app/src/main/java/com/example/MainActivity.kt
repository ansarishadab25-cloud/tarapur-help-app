package com.example

import android.Manifest
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.isAdminUser
import com.example.auth.signOut
import com.example.data.AdminRepository
import com.example.data.AppThemeMode
import com.example.data.ForumConstants
import com.example.data.HelpTask
import com.example.data.LiveOfficialUpdatesCacheStore
import com.example.data.TarapurConstants
import com.example.data.TarapurRepository
import com.example.data.TarapurSarkariUpdatesCacheStore
import com.example.data.ThemePreferences
import com.example.data.cache.AiQueryCacheDatabase
import com.example.data.cache.AiQueryCacheRepository
import com.example.data.offline.OfflineGuideDatabase
import com.example.data.offline.OfflineGuideRepository
import com.example.ui.AdminViewModel
import com.example.ui.MainTab
import com.example.ui.OfflineGuideViewModel
import com.example.ui.SpeechRecognitionViewModel
import com.example.ui.TarapurViewModel
import com.example.ui.UiState
import com.example.ui.VoiceLanguageOption
import com.example.ui.components.ApplyHelperModal
import com.example.ui.components.CreateTaskWizardSheet
import com.example.ui.components.EsignHastaksharSheet
import com.example.ui.components.GeminiLiveVoiceSheet
import com.example.ui.components.KycVerificationModal
import com.example.ui.components.LoginRegisterModal
import com.example.ui.components.SupportTarapurModal
import com.example.ui.components.TarapurAmbientBackground
import com.example.ui.components.TarapurBottomNavBar
import com.example.ui.components.TarapurNavigationRail
import com.example.ui.components.TarapurSosSheet
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AiVoiceSettingsScreen
import com.example.ui.screens.CommunityForumScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MyTasksScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SarkariSevaScreen
import com.example.ui.security.ContentProtectionProvider
import com.example.ui.security.blockClipboardKeyEvents
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.TarapurTheme
import com.example.util.AppLanguageStore
import com.example.util.ExternalIntentHelper
import com.example.util.LocalAppLanguage
import com.example.util.NetworkStatusMonitor
import com.example.util.SecurityCheckResult
import com.example.util.SecurityGuard
import com.example.util.TarapurAlertNotifier
import java.util.Locale
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private sealed interface PendingAuthAction {
    data class CreateTask(val category: String) : PendingAuthAction
    data class ApplyHelper(val task: HelpTask) : PendingAuthAction
    data object OpenForum : PendingAuthAction
    data object OpenKyc : PendingAuthAction
    data object OpenAdmin : PendingAuthAction
    data object GeneralLogin : PendingAuthAction
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SecurityGuard.applyWindowSecurity(this)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        val securityResult = SecurityGuard.verifyAppIntegrity(applicationContext)
        setContent {
            ContentProtectionProvider {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .blockClipboardKeyEvents()
                ) {
                    when (securityResult) {
                        is SecurityCheckResult.Valid -> AppRoot()
                        is SecurityCheckResult.Tampered -> SecurityTamperBlockedScreen(
                            reason = securityResult.reason,
                            onCloseApp = {
                                finishAffinity()
                                finishAndRemoveTask()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SecurityTamperBlockedScreen(
    reason: String,
    onCloseApp: () -> Unit
) {
    BackHandler(enabled = true) {
        onCloseApp()
    }
    TarapurTheme(darkTheme = true, dynamicColor = false) {
        val colors = LocalTarapurColors.current
        TarapurAmbientBackground(
            forceDark = true,
            modifier = Modifier.testTag("security_tamper_screen")
        ) {
            AlertDialog(
                onDismissRequest = { /* Non-dismissible security block */ },
                containerColor = colors.cardSurface,
                title = {
                    Text(
                        text = stringResource(R.string.security_warning_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.errorFg,
                        fontWeight = FontWeight.ExtraBold
                    )
                },
                text = {
                    Text(
                        text = "$reason\n\nYeh app keval adhikarik Tarapur Help & Seva build par hi chal sakta hai.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkPrimary
                    )
                },
                confirmButton = {
                    Button(
                        onClick = onCloseApp,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.errorFg,
                            contentColor = colors.cardSurface
                        ),
                        modifier = Modifier.testTag("security_tamper_close_button")
                    ) {
                        Text(
                            text = stringResource(R.string.security_warning_close_app),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            )
        }
    }
}

@Composable
fun AppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val themePreferences = remember(context) { ThemePreferences(context) }
    val themeMode by themePreferences.themeModeFlow.collectAsStateWithLifecycle(initialValue = AppThemeMode.LIGHT)
    val useDynamicColor by themePreferences.dynamicColorFlow.collectAsStateWithLifecycle(initialValue = false)
    val appLanguage by AppLanguageStore.currentLanguage.collectAsStateWithLifecycle()
    val isSystemDark = isSystemInDarkTheme()
    val isDarkMode = when (themeMode) {
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
        AppThemeMode.SYSTEM -> isSystemDark
    }

    // Dynamically keep edge-to-edge system bars synchronized with active light/dark theme
    DisposableEffect(context, isDarkMode) {
        (context as? ComponentActivity)?.enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = if (isDarkMode) {
                SystemBarStyle.dark(Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
            }
        )
        onDispose {}
    }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var showAdminDashboard by remember { mutableStateOf(false) }
    var showAiVoiceSettings by remember { mutableStateOf(false) }
    var pendingResumeAction by remember { mutableStateOf<PendingAuthAction?>(null) }
    var activeTab by remember { mutableStateOf(MainTab.HOME) }

    val speechRecognitionViewModel: SpeechRecognitionViewModel = viewModel()
    val speechUiState by speechRecognitionViewModel.uiState.collectAsStateWithLifecycle()
    val voiceSettingsSummary = remember(
        speechUiState.recognitionLanguageTag,
        speechUiState.ttsLanguageTag,
        speechUiState.ttsSpeechRate
    ) {
        val sttLang = VoiceLanguageOption.fromTag(speechUiState.recognitionLanguageTag).displayLabel
        val rateText = String.format(Locale.US, "%.2fx", speechUiState.ttsSpeechRate)
        "$sttLang • Speed $rateText"
    }

    val offlineGuideViewModel: OfflineGuideViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val db = OfflineGuideDatabase.getInstance(app)
                OfflineGuideViewModel(
                    repository = OfflineGuideRepository(db.offlineGuideDao()),
                    networkStatusMonitor = NetworkStatusMonitor(app)
                )
            }
        }
    )

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            val user = auth.currentUser
            currentUser = user
            if (!isAdminUser(user)) {
                showAdminDashboard = false
            }
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    CompositionLocalProvider(LocalAppLanguage provides appLanguage) {
    TarapurTheme(darkTheme = isDarkMode, dynamicColor = useDynamicColor) {
        val user = currentUser
        when {
            showAiVoiceSettings -> {
                AiVoiceSettingsScreen(
                    speechViewModel = speechRecognitionViewModel,
                    onNavigateBack = { showAiVoiceSettings = false }
                )
            }
            showAdminDashboard && isAdminUser(user) -> {
                val adminUid = user?.uid ?: "admin"
                key("admin_$adminUid") {
                    val adminViewModel: AdminViewModel = viewModel(
                        key = "admin_vm_$adminUid",
                        factory = viewModelFactory {
                            initializer {
                                val app = checkNotNull(this[APPLICATION_KEY]) {
                                    "APPLICATION_KEY missing from CreationExtras"
                                }
                                val databaseId = app.getString(R.string.firestore_database_id)
                                val db = FirebaseFirestore.getInstance(databaseId)
                                AdminViewModel(repository = AdminRepository(db))
                            }
                        }
                    )
                    AdminDashboardScreen(
                        adminViewModel = adminViewModel,
                        adminEmail = user?.email ?: TarapurConstants.ADMIN_EMAIL,
                        onBack = { showAdminDashboard = false }
                    )
                }
            }
            else -> {
                val sessionKey = user?.uid ?: "guest"
                key(sessionKey) {
                    TarapurMainShell(
                        currentUser = user,
                        initialTab = activeTab,
                        onTabChanged = { activeTab = it },
                        themeMode = themeMode,
                        isDarkMode = isDarkMode,
                        useDynamicColor = useDynamicColor,
                        pendingResumeAction = pendingResumeAction,
                        onClearPendingResumeAction = { pendingResumeAction = null },
                        onScheduleResumeAction = { action -> pendingResumeAction = action },
                        onSelectThemeMode = { mode ->
                            scope.launch { themePreferences.setThemeMode(mode) }
                        },
                        onToggleDarkMode = { enabled ->
                            scope.launch { themePreferences.setDarkMode(enabled) }
                        },
                        onToggleDynamicColor = { enabled ->
                            scope.launch { themePreferences.setDynamicColorEnabled(enabled) }
                        },
                        speechRecognitionViewModel = speechRecognitionViewModel,
                        voiceSettingsSummary = voiceSettingsSummary,
                        onOpenAiVoiceSettings = { showAiVoiceSettings = true },
                        onAuthStateRefresh = { signedInUser ->
                            currentUser = signedInUser ?: Firebase.auth.currentUser
                        },
                        onOpenAdminDashboard = {
                            if (isAdminUser(Firebase.auth.currentUser)) {
                                showAdminDashboard = true
                            }
                        },
                        offlineGuideViewModel = offlineGuideViewModel
                    )
                }
            }
        }
    }
    }
}

@Composable
private fun TarapurMainShell(
    currentUser: FirebaseUser?,
    initialTab: MainTab,
    onTabChanged: (MainTab) -> Unit,
    themeMode: AppThemeMode,
    isDarkMode: Boolean,
    useDynamicColor: Boolean,
    pendingResumeAction: PendingAuthAction?,
    onClearPendingResumeAction: () -> Unit,
    onScheduleResumeAction: (PendingAuthAction) -> Unit,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    speechRecognitionViewModel: SpeechRecognitionViewModel,
    voiceSettingsSummary: String,
    onOpenAiVoiceSettings: () -> Unit,
    onAuthStateRefresh: (FirebaseUser?) -> Unit,
    onOpenAdminDashboard: () -> Unit,
    offlineGuideViewModel: OfflineGuideViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val colors = LocalTarapurColors.current

    val currentUserId = currentUser?.uid
    val isGuest = currentUserId.isNullOrBlank()
    val authDisplayName = currentUser?.displayName ?: if (isGuest) "" else "Tarapur Resident"
    val authEmail = currentUser?.email ?: ""

    val viewModel: TarapurViewModel = viewModel(
        key = currentUserId ?: "guest_vm",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                val aiCacheDao = AiQueryCacheDatabase.getInstance(app).aiQueryCacheDao()
                TarapurViewModel(
                    repository = TarapurRepository(db),
                    aiQueryCacheRepository = AiQueryCacheRepository(aiCacheDao),
                    liveUpdatesCacheStore = LiveOfficialUpdatesCacheStore(app),
                    tarapurSarkariUpdatesCacheStore = TarapurSarkariUpdatesCacheStore(app),
                    currentUserId = currentUserId,
                    authDisplayName = authDisplayName,
                    authEmail = authEmail
                )
            }
        }
    )

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val canNavigateBack by viewModel.canNavigateBack.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        if (initialTab != MainTab.HOME && viewModel.selectedTab.value != initialTab) {
            viewModel.selectTab(initialTab, recordHistory = false)
        }
    }
    LaunchedEffect(selectedTab) {
        onTabChanged(selectedTab)
    }
    val myTasksSubTab by viewModel.myTasksSubTab.collectAsStateWithLifecycle()
    val sarkariSubTab by viewModel.sarkariSubTab.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedAreaFilter by viewModel.selectedAreaFilter.collectAsStateWithLifecycle()
    val selectedCategoryFilter by viewModel.selectedCategoryFilter.collectAsStateWithLifecycle()
    val isRefreshingHome by viewModel.isRefreshingHome.collectAsStateWithLifecycle()
    val isRefreshingSarkari by viewModel.isRefreshingSarkari.collectAsStateWithLifecycle()
    val isRefreshingForum by viewModel.isRefreshingForum.collectAsStateWithLifecycle()
    val forumSearchQuery by viewModel.forumSearchQuery.collectAsStateWithLifecycle()
    val forumCategoryFilter by viewModel.forumCategoryFilter.collectAsStateWithLifecycle()
    val forumScopeFilter by viewModel.forumScopeFilter.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()

    val userProfileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val opportunitiesState by viewModel.filteredOpportunities.collectAsStateWithLifecycle()
    val forumPostsState by viewModel.filteredForumPostsState.collectAsStateWithLifecycle()
    val forumRepliesByPostId by viewModel.forumRepliesByPostId.collectAsStateWithLifecycle()
    val availableForumVolunteers by viewModel.availableForumVolunteers.collectAsStateWithLifecycle()
    val activeChatReply by viewModel.activeChatReply.collectAsStateWithLifecycle()
    val activeChatMessagesState by viewModel.activeChatMessagesState.collectAsStateWithLifecycle()
    val isSendingChatMessage by viewModel.isSendingChatMessage.collectAsStateWithLifecycle()
    val myPostedTasksState by viewModel.myPostedTasksState.collectAsStateWithLifecycle()
    val myPostedForumPostsState by viewModel.myPostedForumPostsState.collectAsStateWithLifecycle()
    val activeChatConversationsState by viewModel.activeChatConversationsState.collectAsStateWithLifecycle()
    val myApplicationsState by viewModel.myApplicationsState.collectAsStateWithLifecycle()
    val appliedTaskIds by viewModel.appliedTaskIds.collectAsStateWithLifecycle()
    val incomingTaskApplicationsState by viewModel.incomingTaskApplicationsState.collectAsStateWithLifecycle()

    // Request notification permission once on Android 13+ for signed-in users so ringing alerts work
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            TarapurAlertNotifier.ensureChannel(context)
        }
    }
    LaunchedEffect(currentUserId) {
        if (!currentUserId.isNullOrBlank() &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            TarapurAlertNotifier.shouldAskPermissionOnce(context)
        ) {
            TarapurAlertNotifier.markAskedPermission(context)
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Real-time ringing alert monitor for Task Posters (new helper applied / helper GPS arrived)
    var incomingAlertsPrimed by remember(currentUserId) { mutableStateOf(false) }
    LaunchedEffect(incomingTaskApplicationsState, currentUserId) {
        if (currentUserId.isNullOrBlank()) return@LaunchedEffect
        val list = (incomingTaskApplicationsState as? UiState.Success)?.data ?: return@LaunchedEffect
        if (!incomingAlertsPrimed) {
            incomingAlertsPrimed = true
            // Seed existing docs so app startup never replays old alerts
            val seedKeys = buildSet {
                list.forEach { app ->
                    add("inc_apply_${app.id}")
                    if (app.helperLat != null && app.helperLng != null) {
                        add("inc_gps_${app.id}")
                    }
                }
            }
            TarapurAlertNotifier.addNotifiedEventKeys(context, seedKeys)
            return@LaunchedEffect
        }
        val candidateKeys = buildSet {
            list.forEach { app ->
                if (app.status == TarapurConstants.APP_STATUS_APPLIED) {
                    add("inc_apply_${app.id}")
                }
                if (app.status == TarapurConstants.APP_STATUS_ACCEPTED &&
                    app.helperLat != null && app.helperLng != null
                ) {
                    add("inc_gps_${app.id}")
                }
            }
        }
        val newlyAdded = TarapurAlertNotifier.addNotifiedEventKeys(context, candidateKeys)
        if (newlyAdded.isEmpty()) return@LaunchedEffect
        list.forEach { app ->
            val applyKey = "inc_apply_${app.id}"
            if (applyKey in newlyAdded) {
                TarapurAlertNotifier.notifyNewHelperApplied(
                    context = context,
                    helperName = app.helperName,
                    taskTitle = app.taskTitle,
                    notificationId = applyKey.hashCode()
                )
            }
            val gpsKey = "inc_gps_${app.id}"
            if (gpsKey in newlyAdded) {
                TarapurAlertNotifier.notifyLiveLocationArrived(
                    context = context,
                    taskTitle = app.taskTitle,
                    fromCreator = false,
                    notificationId = gpsKey.hashCode()
                )
            }
        }
    }

    // Real-time ringing alert monitor for Helpers (accepted by poster / poster GPS arrived)
    var myAppsAlertsPrimed by remember(currentUserId) { mutableStateOf(false) }
    LaunchedEffect(myApplicationsState, currentUserId) {
        if (currentUserId.isNullOrBlank()) return@LaunchedEffect
        val list = (myApplicationsState as? UiState.Success)?.data ?: return@LaunchedEffect
        if (!myAppsAlertsPrimed) {
            myAppsAlertsPrimed = true
            val seedKeys = buildSet {
                list.forEach { app ->
                    if (app.status == TarapurConstants.APP_STATUS_ACCEPTED) {
                        add("my_acc_${app.id}")
                    }
                    if (app.creatorLat != null && app.creatorLng != null) {
                        add("my_gps_${app.id}")
                    }
                }
            }
            TarapurAlertNotifier.addNotifiedEventKeys(context, seedKeys)
            return@LaunchedEffect
        }
        val candidateKeys = buildSet {
            list.forEach { app ->
                if (app.status == TarapurConstants.APP_STATUS_ACCEPTED) {
                    add("my_acc_${app.id}")
                    if (app.creatorLat != null && app.creatorLng != null) {
                        add("my_gps_${app.id}")
                    }
                }
            }
        }
        val newlyAdded = TarapurAlertNotifier.addNotifiedEventKeys(context, candidateKeys)
        if (newlyAdded.isEmpty()) return@LaunchedEffect
        list.forEach { app ->
            val accKey = "my_acc_${app.id}"
            if (accKey in newlyAdded) {
                TarapurAlertNotifier.notifyHelperAccepted(
                    context = context,
                    taskTitle = app.taskTitle,
                    notificationId = accKey.hashCode()
                )
            }
            val gpsKey = "my_gps_${app.id}"
            if (gpsKey in newlyAdded) {
                TarapurAlertNotifier.notifyLiveLocationArrived(
                    context = context,
                    taskTitle = app.taskTitle,
                    fromCreator = true,
                    notificationId = gpsKey.hashCode()
                )
            }
        }
    }
    val myComplaintsState by viewModel.myComplaintsState.collectAsStateWithLifecycle()
    val sevaScoreSummary by viewModel.sevaScoreSummary.collectAsStateWithLifecycle()
    val activeTrackingAppId by viewModel.activeTrackingAppId.collectAsStateWithLifecycle()
    val aiShikayatState by viewModel.aiShikayatState.collectAsStateWithLifecycle()
    val aiAssistantState by viewModel.aiAssistantState.collectAsStateWithLifecycle()
    val frequentCachedQueries by viewModel.frequentCachedQueries.collectAsStateWithLifecycle()
    val recentSearches by viewModel.recentSearches.collectAsStateWithLifecycle()
    val supportUpiSettings by viewModel.supportUpiSettings.collectAsStateWithLifecycle()
    val liveBiharNotices by viewModel.liveBiharNotices.collectAsStateWithLifecycle()
    val liveBiharSearchState by viewModel.liveBiharSearchState.collectAsStateWithLifecycle()
    val autoLiveUpdatesState by viewModel.autoLiveUpdatesState.collectAsStateWithLifecycle()
    val tarapurSarkariUpdatesState by viewModel.tarapurSarkariUpdatesState.collectAsStateWithLifecycle()
    val offlineGuideState by offlineGuideViewModel.uiState.collectAsStateWithLifecycle()

    // Auto-load official live updates on app start / reconnect (respects 6-hour local cache)
    LaunchedEffect(offlineGuideState.isOnline) {
        viewModel.ensureAutoLiveUpdatesLoaded(
            isOnline = offlineGuideState.isOnline,
            forceRefresh = false
        )
    }

    val userProfile = (userProfileState as? UiState.Success)?.data
    val tasksPostedCount = (myPostedTasksState as? UiState.Success)?.data?.size ?: 0
    val tasksHelpedCount = (myApplicationsState as? UiState.Success)?.data?.size ?: 0

    // Modal state
    var showCreateWizard by remember { mutableStateOf(false) }
    var wizardPostedSuccess by remember { mutableStateOf(false) }
    var wizardInitialCategory by remember { mutableStateOf(TarapurConstants.CATEGORY_QUICK_HELP) }
    var applyingTask by remember { mutableStateOf<HelpTask?>(null) }
    var showKycModal by remember { mutableStateOf(false) }
    var showEsignHastaksharSheet by remember { mutableStateOf(false) }
    var showSupportModal by remember { mutableStateOf(false) }
    var showSosSheet by remember { mutableStateOf(false) }
    var showLiveVoiceSheet by remember { mutableStateOf(false) }

    // Auth / Admin Login modal & Access Denied dialog state
    var showLoginModal by remember { mutableStateOf(false) }
    var loginModalAdminOnly by remember { mutableStateOf(false) }
    var loginModalSubtitle by remember { mutableStateOf<String?>(null) }
    var pendingAuthAction by remember { mutableStateOf<PendingAuthAction?>(null) }
    var showAdminDeniedDialog by remember { mutableStateOf(false) }

    // Resume Create Task / Apply Helper / Admin Denied right after Guest transitions to Signed-In
    LaunchedEffect(isGuest, pendingResumeAction) {
        if (!isGuest && pendingResumeAction != null) {
            when (val resume = pendingResumeAction) {
                is PendingAuthAction.CreateTask -> {
                    wizardInitialCategory = resume.category
                    showCreateWizard = true
                }
                is PendingAuthAction.ApplyHelper -> {
                    applyingTask = resume.task
                }
                is PendingAuthAction.OpenForum -> {
                    viewModel.selectTab(MainTab.FORUM)
                }
                is PendingAuthAction.OpenKyc -> {
                    viewModel.selectTab(MainTab.PROFILE)
                    showKycModal = true
                }
                is PendingAuthAction.OpenAdmin -> {
                    if (isAdminUser(currentUser)) {
                        onOpenAdminDashboard()
                    } else {
                        showAdminDeniedDialog = true
                    }
                }
                is PendingAuthAction.GeneralLogin -> {
                    viewModel.showMessage("Swagat hai! Aap successfully login ho gaye hain.")
                }
            }
            onClearPendingResumeAction()
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.snackbarMessages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }
    LaunchedEffect(offlineGuideViewModel) {
        offlineGuideViewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    fun openLoginFor(action: PendingAuthAction, subtitle: String?, adminOnly: Boolean = false) {
        pendingAuthAction = action
        onScheduleResumeAction(action)
        loginModalSubtitle = subtitle
        loginModalAdminOnly = adminOnly
        showLoginModal = true
    }

    // Handle system Back cleanly across open modals, sub-pages, and main tab history
    val hasActiveModal = showAdminDeniedDialog || showLoginModal || showCreateWizard ||
        applyingTask != null || showKycModal || showEsignHastaksharSheet || showSupportModal || showSosSheet ||
        showLiveVoiceSheet || activeChatReply != null
    BackHandler(enabled = hasActiveModal || canNavigateBack) {
        when {
            activeChatReply != null -> viewModel.closeForumPrivateChat()
            showAdminDeniedDialog -> showAdminDeniedDialog = false
            showLoginModal -> {
                showLoginModal = false
                pendingAuthAction = null
                onClearPendingResumeAction()
            }
            showLiveVoiceSheet -> showLiveVoiceSheet = false
            showSosSheet -> showSosSheet = false
            showCreateWizard -> {
                showCreateWizard = false
                wizardPostedSuccess = false
            }
            applyingTask != null -> applyingTask = null
            showEsignHastaksharSheet -> showEsignHastaksharSheet = false
            showKycModal -> showKycModal = false
            showSupportModal -> showSupportModal = false
            else -> viewModel.navigateBack()
        }
    }

    if (showAdminDeniedDialog) {
        AlertDialog(
            onDismissRequest = { showAdminDeniedDialog = false },
            containerColor = colors.cardSurface,
            title = {
                Text(
                    text = "Access Denied",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.errorFg,
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Text(
                    text = "Access Denied — Yeh panel sirf Admin ke liye hai.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkPrimary
                )
            },
            confirmButton = {
                TextButton(onClick = { showAdminDeniedDialog = false }) {
                    Text("OK", color = colors.headingAccent, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showLoginModal) {
        LoginRegisterModal(
            reasonSubtitle = loginModalSubtitle,
            adminOnlyMode = loginModalAdminOnly,
            onDismiss = {
                showLoginModal = false
                pendingAuthAction = null
                onClearPendingResumeAction()
            },
            onAuthSuccess = { signedInUser ->
                val action = pendingAuthAction
                showLoginModal = false
                pendingAuthAction = null
                if (action != null) {
                    if (action is PendingAuthAction.OpenAdmin && isAdminUser(signedInUser ?: Firebase.auth.currentUser)) {
                        onClearPendingResumeAction()
                        onAuthStateRefresh(signedInUser)
                        onOpenAdminDashboard()
                    } else {
                        onScheduleResumeAction(action)
                        onAuthStateRefresh(signedInUser)
                    }
                } else {
                    onAuthStateRefresh(signedInUser)
                }
            }
        )
    }

    if (showCreateWizard && !isGuest) {
        CreateTaskWizardSheet(
            initialCategory = wizardInitialCategory,
            defaultWhatsapp = userProfile?.whatsappNumber ?: "",
            defaultArea = userProfile?.preferredArea ?: TarapurConstants.AREAS.first(),
            isSubmitting = isSubmitting,
            postedSuccess = wizardPostedSuccess,
            onViewPostedTasks = {
                showCreateWizard = false
                wizardPostedSuccess = false
                viewModel.selectTab(MainTab.MY_TASKS)
                viewModel.selectMyTasksSubTab(1)
            },
            onDismiss = {
                showCreateWizard = false
                wizardPostedSuccess = false
            },
            onSubmitTask = { title, desc, cat, budget, whatsapp, endDate, area, bloodGroup, hospitalName ->
                viewModel.createTask(
                    title = title,
                    description = desc,
                    category = cat,
                    budgetInr = budget,
                    whatsappNumber = whatsapp,
                    endDate = endDate,
                    area = area,
                    bloodGroup = bloodGroup,
                    hospitalName = hospitalName,
                    onSuccess = { wizardPostedSuccess = true }
                )
            }
        )
    }

    val targetTask = applyingTask
    if (targetTask != null && !isGuest) {
        ApplyHelperModal(
            task = targetTask,
            userProfile = userProfile,
            defaultPhone = userProfile?.whatsappNumber ?: "",
            isSubmitting = isSubmitting,
            onOpenKycModal = { showKycModal = true },
            onDismiss = { applyingTask = null },
            onSubmitApplication = { offeredChargeInr, message, phone ->
                viewModel.applyAsHelper(
                    task = targetTask,
                    offeredChargeInr = offeredChargeInr,
                    message = message,
                    phone = phone,
                    onSuccess = { applyingTask = null }
                )
            }
        )
    }

    if (showKycModal && !isGuest) {
        KycVerificationModal(
            profile = userProfile,
            fallbackName = authDisplayName,
            isSubmitting = isSubmitting,
            onDismiss = { showKycModal = false },
            onRecordVerificationStep = { digiStatus, esignStatus, digiRef, esignRef, method, message ->
                viewModel.recordVerificationStep(
                    digiLockerStatus = digiStatus,
                    aadhaarEsignStatus = esignStatus,
                    digiLockerRef = digiRef,
                    aadhaarEsignRef = esignRef,
                    verificationMethod = method,
                    feedbackMessage = message
                )
            },
            onSubmitKyc = { fullName, area, whatsapp, aadhaarLast4, panNumber, voterIdNumber, verificationMethod, digiLockerRef, aadhaarEsignRef, fullAddress, primarySkill, panDocUploaded, aadhaarDocUploaded, voterIdDocUploaded, digiLockerStatus, aadhaarEsignStatus ->
                viewModel.submitKycVerification(
                    fullName = fullName,
                    area = area,
                    whatsappNumber = whatsapp,
                    aadhaarLast4 = aadhaarLast4,
                    panNumber = panNumber,
                    voterIdNumber = voterIdNumber,
                    verificationMethod = verificationMethod,
                    digiLockerRef = digiLockerRef,
                    aadhaarEsignRef = aadhaarEsignRef,
                    fullAddress = fullAddress,
                    primarySkill = primarySkill,
                    panDocUploaded = panDocUploaded,
                    aadhaarDocUploaded = aadhaarDocUploaded,
                    voterIdDocUploaded = voterIdDocUploaded,
                    digiLockerStatus = digiLockerStatus,
                    aadhaarEsignStatus = aadhaarEsignStatus,
                    onSuccess = { showKycModal = false }
                )
            }
        )
    }

    if (showEsignHastaksharSheet && !isGuest) {
        val nextEsignMethod = when (userProfile?.kycVerificationMethod) {
            "DigiLocker", "DigiLocker + Aadhaar eSign" -> "DigiLocker + Aadhaar eSign"
            else -> "Aadhaar eSign"
        }
        EsignHastaksharSheet(
            initialReference = userProfile?.kycAadhaarEsignRef ?: "",
            initialConsentChecked = userProfile?.aadhaarEsignStatus == TarapurConstants.VERIFY_SUBMITTED ||
                userProfile?.aadhaarEsignStatus == TarapurConstants.VERIFY_VERIFIED ||
                !userProfile?.kycAadhaarEsignRef.isNullOrBlank(),
            onDismiss = { showEsignHastaksharSheet = false },
            onPortalLaunched = { modeLabel, _ ->
                val currentStatus = userProfile?.aadhaarEsignStatus ?: TarapurConstants.VERIFY_NOT_STARTED
                if (currentStatus != TarapurConstants.VERIFY_VERIFIED) {
                    val nextStatus = if (currentStatus == TarapurConstants.VERIFY_NOT_STARTED) {
                        TarapurConstants.VERIFY_INITIATED
                    } else {
                        currentStatus
                    }
                    viewModel.recordVerificationStep(
                        aadhaarEsignStatus = nextStatus,
                        aadhaarEsignRef = userProfile?.kycAadhaarEsignRef?.takeIf { it.isNotBlank() },
                        verificationMethod = nextEsignMethod,
                        feedbackMessage = "आधिकारिक eSign ($modeLabel) पोर्टल खुला! वापस आकर Reference ID सेव करें।"
                    )
                }
            },
            onSaveReference = { refId, modeLabel, _ ->
                val currentStatus = userProfile?.aadhaarEsignStatus ?: TarapurConstants.VERIFY_NOT_STARTED
                val nextStatus = if (currentStatus == TarapurConstants.VERIFY_VERIFIED) {
                    TarapurConstants.VERIFY_VERIFIED
                } else {
                    TarapurConstants.VERIFY_SUBMITTED
                }
                viewModel.recordVerificationStep(
                    aadhaarEsignStatus = nextStatus,
                    aadhaarEsignRef = refId,
                    verificationMethod = nextEsignMethod,
                    feedbackMessage = "e-Hastakshar ($modeLabel) रेफ़रेंस ID सेव हो गई! Admin जाँच के बाद सत्यापित करेंगे।"
                )
                showEsignHastaksharSheet = false
            }
        )
    }

    if (showSupportModal && supportUpiSettings.enabled) {
        SupportTarapurModal(
            settings = supportUpiSettings,
            onDismiss = { showSupportModal = false },
            onShowMessage = viewModel::showMessage
        )
    }

    if (showSosSheet) {
        TarapurSosSheet(
            onDismiss = { showSosSheet = false },
            onOpenUrgentBloodTask = {
                showSosSheet = false
                if (isGuest) {
                    openLoginFor(
                        action = PendingAuthAction.CreateTask(TarapurConstants.CATEGORY_URGENT_BLOOD),
                        subtitle = "Urgent Blood Donor Request post karne ke liye Login ya Naya Account banayein"
                    )
                } else if (userProfile?.blocked == true) {
                    viewModel.showMessage("Aapka account Admin dwara block kiya gaya hai.")
                } else {
                    wizardInitialCategory = TarapurConstants.CATEGORY_URGENT_BLOOD
                    showCreateWizard = true
                }
            }
        )
    }

    if (showLiveVoiceSheet) {
        GeminiLiveVoiceSheet(
            speechViewModel = speechRecognitionViewModel,
            applicantName = userProfile?.kycFullName?.takeIf { it.isNotBlank() }
                ?: userProfile?.displayName?.takeIf { it.isNotBlank() }
                ?: authDisplayName,
            mobileNumber = userProfile?.whatsappNumber ?: "",
            wardOrVillage = userProfile?.preferredArea?.takeIf { it.isNotBlank() }
                ?: TarapurConstants.AREAS.first(),
            onDismiss = { showLiveVoiceSheet = false },
            onShowMessage = viewModel::showMessage
        )
    }

    val currentChatReply = activeChatReply
    if (currentChatReply != null && !isGuest && !currentUserId.isNullOrBlank()) {
        com.example.ui.components.ForumPrivateChatSheet(
            reply = currentChatReply,
            currentUserId = currentUserId,
            messagesState = activeChatMessagesState,
            isSending = isSendingChatMessage,
            onDismiss = viewModel::closeForumPrivateChat,
            onSendMessage = { text -> viewModel.sendForumChatMessage(currentChatReply, text) }
        )
    }

    TarapurAmbientBackground(modifier = Modifier.fillMaxSize()) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 700.dp

        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                if ((selectedTab == MainTab.HOME || selectedTab == MainTab.SARKARI_SEVA) && !showLiveVoiceSheet) {
                    ExtendedFloatingActionButton(
                        onClick = { showLiveVoiceSheet = true },
                        containerColor = com.example.ui.theme.BrightLimeGreen,
                        contentColor = com.example.ui.theme.DeepForestGreen,
                        icon = {
                            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                com.example.ui.components.LivePulseDot(
                                    color = androidx.compose.ui.graphics.Color(0xFF059669),
                                    dotSize = 5.dp
                                )
                                Icon(
                                    imageVector = Icons.Filled.Mic,
                                    contentDescription = "Speak to AI Tarapur Sahayak"
                                )
                            }
                        },
                        text = {
                            Text(
                                text = "बोलकर पूछें",
                                fontWeight = FontWeight.ExtraBold
                            )
                        },
                        modifier = Modifier.testTag("global_ai_voice_fab")
                    )
                }
            },
            bottomBar = {
                if (!useNavRail) {
                    TarapurBottomNavBar(
                        selectedTab = selectedTab,
                        onSelectTab = viewModel::selectTab
                    )
                }
            }
        ) { innerPadding ->
            val contentBottomPadding = if (useNavRail) 0.dp else innerPadding.calculateBottomPadding()

            Row(modifier = Modifier.fillMaxSize()) {
                if (useNavRail) {
                    TarapurNavigationRail(
                        selectedTab = selectedTab,
                        onSelectTab = viewModel::selectTab
                    )
                }

                Crossfade(
                    targetState = selectedTab,
                    animationSpec = tween(durationMillis = 260),
                    label = "main_tab_crossfade",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .padding(top = 0.dp)
                ) { tab ->
                    when (tab) {
                        MainTab.HOME -> HomeScreen(
                            opportunitiesState = opportunitiesState,
                            userProfile = userProfile,
                            currentUserId = currentUserId,
                            isGuest = isGuest,
                            isDarkMode = isDarkMode,
                            onToggleDarkMode = onToggleDarkMode,
                            onAdminShieldClick = {
                                val activeUser = Firebase.auth.currentUser
                                when {
                                    activeUser == null -> openLoginFor(
                                        action = PendingAuthAction.OpenAdmin,
                                        subtitle = "Admin Dashboard kholne ke liye Admin Gmail se login karein",
                                        adminOnly = true
                                    )
                                    isAdminUser(activeUser) -> onOpenAdminDashboard()
                                    else -> showAdminDeniedDialog = true
                                }
                            },
                            searchQuery = searchQuery,
                            selectedAreaFilter = selectedAreaFilter,
                            selectedCategoryFilter = selectedCategoryFilter,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onAreaFilterChange = viewModel::updateAreaFilter,
                            onCategoryFilterChange = viewModel::updateCategoryFilter,
                            isRefreshing = isRefreshingHome,
                            onRefresh = { viewModel.refreshHomeFeed(offlineGuideState.isOnline) },
                            onOpenSosSheet = { showSosSheet = true },
                            autoLiveUpdatesState = autoLiveUpdatesState,
                            onOpenSarkariSection = viewModel::openSarkariSection,
                            onOpenCreateTask = { category ->
                                if (isGuest) {
                                    openLoginFor(
                                        action = PendingAuthAction.CreateTask(category),
                                        subtitle = "Naya Task post karne ke liye Login ya Naya Account banayein"
                                    )
                                } else if (userProfile?.blocked == true) {
                                    viewModel.showMessage("Aapka account Admin dwara block kiya gaya hai. Task post nahi ho sakta.")
                                } else {
                                    wizardInitialCategory = category
                                    showCreateWizard = true
                                }
                            },
                            onApplyClick = { task ->
                                if (isGuest) {
                                    openLoginFor(
                                        action = PendingAuthAction.ApplyHelper(task),
                                        subtitle = "Helper ke roop me apply karne ke liye Login ya Register karein"
                                    )
                                } else if (userProfile?.blocked == true) {
                                    viewModel.showMessage("Aapka account Admin dwara block kiya gaya hai. Helper apply nahi ho sakta.")
                                } else {
                                    applyingTask = task
                                }
                            },
                            onOpenProfile = {
                                if (isGuest) {
                                    openLoginFor(
                                        action = PendingAuthAction.GeneralLogin,
                                        subtitle = "Apna Tarapur Help & Seva account login ya register karein"
                                    )
                                } else {
                                    viewModel.selectTab(MainTab.PROFILE)
                                }
                            },
                            isOnline = offlineGuideState.isOnline,
                            onOpenOfflineGuide = viewModel::openOfflineGuide,
                            showSupportFooter = supportUpiSettings.enabled,
                            onOpenSupportModal = { showSupportModal = true },
                            bottomContentPadding = contentBottomPadding,
                            appliedTaskIds = appliedTaskIds,
                            onOpenMyTasks = {
                                viewModel.selectTab(MainTab.MY_TASKS)
                                viewModel.selectMyTasksSubTab(1)
                            }
                        )

                        MainTab.FORUM -> CommunityForumScreen(
                            isGuest = isGuest,
                            currentUserId = currentUserId,
                            userProfile = userProfile,
                            authDisplayName = authDisplayName,
                            forumPostsState = forumPostsState,
                            repliesByPostId = forumRepliesByPostId,
                            availableVolunteers = availableForumVolunteers,
                            searchQuery = forumSearchQuery,
                            selectedCategory = forumCategoryFilter,
                            selectedScope = forumScopeFilter,
                            isRefreshing = isRefreshingForum,
                            isSubmitting = isSubmitting,
                            onSearchQueryChange = viewModel::updateForumSearchQuery,
                            onCategoryFilterChange = viewModel::updateForumCategoryFilter,
                            onScopeFilterChange = viewModel::updateForumScopeFilter,
                            onRefresh = { viewModel.refreshForumFeed(offlineGuideState.isOnline) },
                            onNavigateBack = { viewModel.navigateBack() },
                            onOpenLogin = {
                                openLoginFor(
                                    action = PendingAuthAction.OpenForum,
                                    subtitle = "Private Community Help Forum me login karein — sabhi volunteer replies 100% private rehte hain"
                                )
                            },
                            onSaveForumProfile = { displayName, availableVolunteer ->
                                viewModel.updateForumProfile(
                                    displayName = displayName,
                                    availableVolunteer = availableVolunteer
                                )
                            },
                            onCreatePost = viewModel::createForumPost,
                            onUpdatePostStatus = { postId, status ->
                                viewModel.updateForumPostStatus(postId, status)
                            },
                            onDeletePost = viewModel::deleteForumPost,
                            onSendPrivateReply = viewModel::sendPrivateForumReply,
                            onRespondToPrivateReply = { replyId, responseText, newStatus ->
                                viewModel.respondToPrivateForumReply(replyId, responseText, newStatus)
                            },
                            onDeleteReply = viewModel::deleteForumReply,
                            onOpenPrivateChat = viewModel::openForumPrivateChat,
                            bottomContentPadding = contentBottomPadding
                        )

                        MainTab.SARKARI_SEVA -> SarkariSevaScreen(
                            selectedSubTab = sarkariSubTab,
                            onSelectSubTab = viewModel::selectSarkariSubTab,
                            onNavigateBack = { viewModel.navigateBack() },
                            isRefreshing = isRefreshingSarkari,
                            onRefresh = {
                                viewModel.refreshSarkariHub(
                                    isOnline = offlineGuideState.isOnline,
                                    onRefreshOfflineGuide = offlineGuideViewModel::refreshOfflineCopy
                                )
                            },
                            onOpenLiveVoiceChat = { showLiveVoiceSheet = true },
                            autoLiveUpdatesState = autoLiveUpdatesState,
                            onAutoLoadLiveUpdates = {
                                viewModel.ensureAutoLiveUpdatesLoaded(
                                    isOnline = offlineGuideState.isOnline,
                                    forceRefresh = false
                                )
                            },
                            onForceRefreshLiveUpdates = {
                                viewModel.ensureAutoLiveUpdatesLoaded(
                                    isOnline = offlineGuideState.isOnline,
                                    forceRefresh = true
                                )
                            },
                            liveBiharSearchState = liveBiharSearchState,
                            onRunLiveBiharSearch = viewModel::searchLatestBiharUpdatesWithGoogleGrounding,
                            onClearLiveBiharSearch = viewModel::resetLiveBiharSearch,
                            tarapurSarkariUpdatesState = tarapurSarkariUpdatesState,
                            onAutoLoadTarapurSarkariUpdates = {
                                viewModel.ensureTarapurSarkariUpdatesLoaded(
                                    isOnline = offlineGuideState.isOnline,
                                    forceRefresh = false
                                )
                            },
                            onForceRefreshTarapurSarkariUpdates = {
                                viewModel.ensureTarapurSarkariUpdatesLoaded(
                                    isOnline = offlineGuideState.isOnline,
                                    forceRefresh = true
                                )
                            },
                            onSelectTarapurSarkariTopic = viewModel::selectTarapurSarkariTopic,
                            onSearchTarapurSarkariUpdates = viewModel::searchTarapurSarkariUpdates,
                            onClearTarapurSarkariSearch = viewModel::clearTarapurSarkariSearch,
                            liveBiharNotices = liveBiharNotices,
                            isGuest = isGuest,
                            userProfile = userProfile,
                            authDisplayName = authDisplayName,
                            isSubmitting = isSubmitting,
                            aiShikayatState = aiShikayatState,
                            onGenerateAiShikayat = viewModel::generateAiShikayat,
                            onResetAiShikayat = viewModel::resetAiShikayatState,
                            aiAssistantState = aiAssistantState,
                            frequentCachedQueries = frequentCachedQueries,
                            recentSearches = recentSearches,
                            speechViewModel = speechRecognitionViewModel,
                            onDeleteRecentSearch = viewModel::deleteRecentSearch,
                            onClearRecentSearches = viewModel::clearAllRecentSearches,
                            onOpenVoiceSettings = onOpenAiVoiceSettings,
                            onAskTarapurAssistant = { query -> viewModel.askTarapurAiAssistant(query, forceRefresh = false) },
                            onRefreshTarapurAssistant = { query -> viewModel.askTarapurAiAssistant(query, forceRefresh = true) },
                            onResetTarapurAssistant = viewModel::resetAiAssistantState,
                            onOpenUrgentBloodTask = {
                                if (isGuest) {
                                    openLoginFor(
                                        action = PendingAuthAction.CreateTask(TarapurConstants.CATEGORY_URGENT_BLOOD),
                                        subtitle = "Urgent Blood Donor Request post karne ke liye Login ya Naya Account banayein"
                                    )
                                } else if (userProfile?.blocked == true) {
                                    viewModel.showMessage("Aapka account Admin dwara block kiya gaya hai.")
                                } else {
                                    wizardInitialCategory = TarapurConstants.CATEGORY_URGENT_BLOOD
                                    showCreateWizard = true
                                }
                            },
                            offlineGuideState = offlineGuideState,
                            onOfflineSearchChange = offlineGuideViewModel::updateSearchQuery,
                            onOfflineSelectSection = offlineGuideViewModel::selectSection,
                            onRefreshOfflineCopy = offlineGuideViewModel::refreshOfflineCopy,
                            onTogglePinContact = offlineGuideViewModel::togglePinContact,
                            onToggleBookmarkGlossary = offlineGuideViewModel::toggleBookmarkGlossary,
                            onOpenMeriShikayatein = {
                                if (isGuest) {
                                    openLoginFor(
                                        action = PendingAuthAction.GeneralLogin,
                                        subtitle = "Meri Shikayatein history dekhne ke liye Login karein"
                                    )
                                } else {
                                    viewModel.openMeriShikayatein()
                                }
                            },
                            onShowMessage = viewModel::showMessage,
                            onRequireLoginToSave = {
                                openLoginFor(
                                    action = PendingAuthAction.GeneralLogin,
                                    subtitle = "Apni shikayat Meri Shikayatein me save karne ke liye Login karein"
                                )
                            },
                            onSaveComplaint = { title, dept, area, details, citizenName, citizenMobile, email, portal, status, onSaved ->
                                viewModel.createComplaint(
                                    title = title,
                                    department = dept,
                                    area = area,
                                    details = details,
                                    citizenName = citizenName,
                                    citizenMobile = citizenMobile,
                                    officerEmail = email,
                                    portalUrl = portal,
                                    status = status,
                                    onSuccess = onSaved
                                )
                            },
                            bottomContentPadding = contentBottomPadding
                        )

                        MainTab.MY_TASKS -> MyTasksScreen(
                            selectedSubTab = myTasksSubTab,
                            onSelectSubTab = viewModel::selectMyTasksSubTab,
                            onNavigateBack = { viewModel.navigateBack() },
                            isGuest = isGuest,
                            onOpenLoginModal = {
                                openLoginFor(
                                    action = PendingAuthAction.GeneralLogin,
                                    subtitle = "Apne tasks, helper activity aur shikayatein dekhne ke liye Login karein"
                                )
                            },
                            applicationsState = myApplicationsState,
                            postedTasksState = myPostedTasksState,
                            incomingApplicationsState = incomingTaskApplicationsState,
                            complaintsState = myComplaintsState,
                            isSubmitting = isSubmitting,
                            activeTrackingAppId = activeTrackingAppId,
                            onAcceptHelperApplication = viewModel::acceptHelperApplication,
                            onStartLiveTracking = { app, isCreator ->
                                viewModel.startLiveLocationTracking(context, app, isCreator)
                            },
                            onStopLiveTracking = { viewModel.stopLiveLocationTracking(showFeedback = true) },
                            onLocationPermissionDenied = {
                                viewModel.showMessage("Location permission denied — Live tracking ke liye GPS permission allow karein.")
                            },
                            onEditTask = { task, title, desc, budget, endDate, area, onDone ->
                                viewModel.updateTaskDetails(
                                    task = task,
                                    title = title,
                                    description = desc,
                                    budgetInr = budget,
                                    endDate = endDate,
                                    area = area,
                                    onSuccess = onDone
                                )
                            },
                            onMarkTaskCompleted = viewModel::markTaskCompleted,
                            onDeleteTask = viewModel::deleteTask,
                            onMarkApplicationCompleted = viewModel::markApplicationCompleted,
                            onWithdrawApplication = viewModel::withdrawApplication,
                            onCreateComplaint = { title, dept, area, details, onDone ->
                                viewModel.createComplaint(
                                    title = title,
                                    department = dept,
                                    area = area,
                                    details = details,
                                    status = "DRAFT",
                                    onSuccess = onDone
                                )
                            },
                            onDeleteComplaint = viewModel::deleteComplaint,
                            onOpenCreateTask = {
                                if (isGuest) {
                                    openLoginFor(
                                        action = PendingAuthAction.CreateTask(TarapurConstants.CATEGORY_QUICK_HELP),
                                        subtitle = "Naya Task post karne ke liye Login ya Naya Account banayein"
                                    )
                                } else {
                                    wizardInitialCategory = TarapurConstants.CATEGORY_QUICK_HELP
                                    showCreateWizard = true
                                }
                            },
                            bottomContentPadding = contentBottomPadding
                        )

                        MainTab.PROFILE -> ProfileScreen(
                            isGuest = isGuest,
                            onNavigateBack = { viewModel.navigateBack() },
                            profile = userProfile,
                            profileState = userProfileState,
                            authDisplayName = authDisplayName,
                            authEmail = authEmail,
                            tasksPostedCount = tasksPostedCount,
                            tasksHelpedCount = tasksHelpedCount,
                            sevaScoreSummary = sevaScoreSummary,
                            myPostedForumPostsState = myPostedForumPostsState,
                            myPostedTasksState = myPostedTasksState,
                            incomingApplications = (incomingTaskApplicationsState as? UiState.Success)?.data.orEmpty(),
                            forumRepliesByPostId = forumRepliesByPostId,
                            activeChatConversationsState = activeChatConversationsState,
                            isSubmitting = isSubmitting,
                            onToggleFavoritePortal = viewModel::toggleFavoritePortal,
                            onSavePersonalInfo = viewModel::updateBasicPersonalInfo,
                            onUpdateForumPostStatus = viewModel::updateForumPostStatus,
                            onDeleteForumPost = viewModel::deleteForumPost,
                            onEditTask = { task, title, desc, budget, endDate, area, onDone ->
                                viewModel.updateTaskDetails(
                                    task = task,
                                    title = title,
                                    description = desc,
                                    budgetInr = budget,
                                    endDate = endDate,
                                    area = area,
                                    onSuccess = onDone
                                )
                            },
                            onMarkTaskCompleted = viewModel::markTaskCompleted,
                            onDeleteTask = viewModel::deleteTask,
                            onOpenPrivateChat = viewModel::openForumPrivateChat,
                            onOpenForumTab = { viewModel.selectTab(MainTab.FORUM) },
                            onOpenCreateTask = {
                                if (isGuest) {
                                    openLoginFor(
                                        action = PendingAuthAction.CreateTask(TarapurConstants.CATEGORY_QUICK_HELP),
                                        subtitle = "Naya Task post karne ke liye Login ya Naya Account banayein"
                                    )
                                } else if (userProfile?.blocked == true) {
                                    viewModel.showMessage("Aapka account Admin dwara block kiya gaya hai.")
                                } else {
                                    wizardInitialCategory = TarapurConstants.CATEGORY_QUICK_HELP
                                    showCreateWizard = true
                                }
                            },
                            onOpenMyPostedTasksTab = {
                                viewModel.selectMyTasksSubTab(1)
                                viewModel.selectTab(MainTab.MY_TASKS)
                            },
                            themeMode = themeMode,
                            isDarkMode = isDarkMode,
                            useDynamicColor = useDynamicColor,
                            onSelectThemeMode = onSelectThemeMode,
                            onToggleDarkMode = onToggleDarkMode,
                            onToggleDynamicColor = onToggleDynamicColor,
                            voiceSettingsSummary = voiceSettingsSummary,
                            onOpenAiVoiceSettings = onOpenAiVoiceSettings,
                            showSupportCard = supportUpiSettings.enabled,
                            onOpenSupportModal = { showSupportModal = true },
                            onOpenLoginModal = {
                                openLoginFor(
                                    action = PendingAuthAction.GeneralLogin,
                                    subtitle = "Apna Tarapur Help & Seva account login ya register karein"
                                )
                            },
                            onOpenKycModal = {
                                if (isGuest) {
                                    openLoginFor(
                                        action = PendingAuthAction.OpenKyc,
                                        subtitle = "Profile KYC Update karne ke liye pehle Login ya Naya Account banayein"
                                    )
                                } else {
                                    showKycModal = true
                                }
                            },
                            onInitiateDigiLocker = {
                                if (isGuest) {
                                    openLoginFor(
                                        action = PendingAuthAction.OpenKyc,
                                        subtitle = "DigiLocker सत्यापन के लिए पहले लॉगिन करें"
                                    )
                                } else {
                                    showKycModal = true
                                }
                            },
                            onInitiateAadhaarEsign = {
                                if (isGuest) {
                                    openLoginFor(
                                        action = PendingAuthAction.OpenKyc,
                                        subtitle = "Aadhaar eSign सत्यापन के लिए पहले लॉगिन करें"
                                    )
                                } else {
                                    showEsignHastaksharSheet = true
                                }
                            },
                            onSelectPreferredArea = viewModel::updatePreferredArea,
                            onSignOutClick = {
                                viewModel.stopLiveLocationTracking(showFeedback = false)
                                signOut(
                                    credentialManager = credentialManager,
                                    scope = scope
                                )
                            },
                            bottomContentPadding = contentBottomPadding
                        )
                    }
                }
            }
        }
    }
    }
}
