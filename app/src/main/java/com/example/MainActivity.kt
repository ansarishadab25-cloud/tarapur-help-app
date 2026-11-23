package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.example.data.HelpTask
import com.example.data.TarapurConstants
import com.example.data.TarapurRepository
import com.example.data.ThemePreferences
import com.example.data.offline.OfflineGuideDatabase
import com.example.data.offline.OfflineGuideRepository
import com.example.ui.AdminViewModel
import com.example.ui.MainTab
import com.example.ui.OfflineGuideViewModel
import com.example.ui.TarapurViewModel
import com.example.ui.UiState
import com.example.ui.components.ApplyHelperModal
import com.example.ui.components.CreateTaskWizardSheet
import com.example.ui.components.KycVerificationModal
import com.example.ui.components.LoginRegisterModal
import com.example.ui.components.SupportTarapurModal
import com.example.ui.components.TarapurBottomNavBar
import com.example.ui.components.TarapurNavigationRail
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MyTasksScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SarkariSevaScreen
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.TarapurTheme
import com.example.util.ExternalIntentHelper
import com.example.util.NetworkStatusMonitor
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private sealed interface PendingAuthAction {
    data class CreateTask(val category: String) : PendingAuthAction
    data class ApplyHelper(val task: HelpTask) : PendingAuthAction
    data object OpenKyc : PendingAuthAction
    data object OpenAdmin : PendingAuthAction
    data object GeneralLogin : PendingAuthAction
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            AppRoot()
        }
    }
}

@Composable
fun AppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val themePreferences = remember(context) { ThemePreferences(context) }
    val isDarkMode by themePreferences.isDarkModeFlow.collectAsStateWithLifecycle(initialValue = false)

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var showAdminDashboard by remember { mutableStateOf(false) }
    var pendingResumeAction by remember { mutableStateOf<PendingAuthAction?>(null) }
    var activeTab by remember { mutableStateOf(MainTab.HOME) }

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

    TarapurTheme(darkTheme = isDarkMode) {
        val user = currentUser
        if (showAdminDashboard && isAdminUser(user)) {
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
        } else {
            val sessionKey = user?.uid ?: "guest"
            key(sessionKey) {
                TarapurMainShell(
                    currentUser = user,
                    initialTab = activeTab,
                    onTabChanged = { activeTab = it },
                    isDarkMode = isDarkMode,
                    pendingResumeAction = pendingResumeAction,
                    onClearPendingResumeAction = { pendingResumeAction = null },
                    onScheduleResumeAction = { action -> pendingResumeAction = action },
                    onToggleDarkMode = { enabled ->
                        scope.launch { themePreferences.setDarkMode(enabled) }
                    },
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

@Composable
private fun TarapurMainShell(
    currentUser: FirebaseUser?,
    initialTab: MainTab,
    onTabChanged: (MainTab) -> Unit,
    isDarkMode: Boolean,
    pendingResumeAction: PendingAuthAction?,
    onClearPendingResumeAction: () -> Unit,
    onScheduleResumeAction: (PendingAuthAction) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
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
                TarapurViewModel(
                    repository = TarapurRepository(db),
                    currentUserId = currentUserId,
                    authDisplayName = authDisplayName,
                    authEmail = authEmail
                )
            }
        }
    )

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        if (initialTab != MainTab.HOME && viewModel.selectedTab.value != initialTab) {
            viewModel.selectTab(initialTab)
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
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()

    val userProfileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val opportunitiesState by viewModel.filteredOpportunities.collectAsStateWithLifecycle()
    val myPostedTasksState by viewModel.myPostedTasksState.collectAsStateWithLifecycle()
    val myApplicationsState by viewModel.myApplicationsState.collectAsStateWithLifecycle()
    val incomingTaskApplicationsState by viewModel.incomingTaskApplicationsState.collectAsStateWithLifecycle()
    val myComplaintsState by viewModel.myComplaintsState.collectAsStateWithLifecycle()
    val aiShikayatState by viewModel.aiShikayatState.collectAsStateWithLifecycle()
    val aiAssistantState by viewModel.aiAssistantState.collectAsStateWithLifecycle()
    val supportUpiSettings by viewModel.supportUpiSettings.collectAsStateWithLifecycle()
    val offlineGuideState by offlineGuideViewModel.uiState.collectAsStateWithLifecycle()

    val userProfile = (userProfileState as? UiState.Success)?.data
    val tasksPostedCount = (myPostedTasksState as? UiState.Success)?.data?.size ?: 0
    val tasksHelpedCount = (myApplicationsState as? UiState.Success)?.data?.size ?: 0

    // Modal state
    var showCreateWizard by remember { mutableStateOf(false) }
    var wizardInitialCategory by remember { mutableStateOf(TarapurConstants.CATEGORY_QUICK_HELP) }
    var applyingTask by remember { mutableStateOf<HelpTask?>(null) }
    var showKycModal by remember { mutableStateOf(false) }
    var showSupportModal by remember { mutableStateOf(false) }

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

    // Handle system Back on secondary tabs by returning cleanly to Home
    BackHandler(enabled = selectedTab != MainTab.HOME) {
        viewModel.selectTab(MainTab.HOME)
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
            onDismiss = { showCreateWizard = false },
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
                    onSuccess = { showCreateWizard = false }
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

    if (showSupportModal && supportUpiSettings.enabled) {
        SupportTarapurModal(
            settings = supportUpiSettings,
            onDismiss = { showSupportModal = false },
            onShowMessage = viewModel::showMessage
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 700.dp

        Scaffold(
            containerColor = colors.canvas,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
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

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .padding(top = 0.dp)
                ) {
                    when (selectedTab) {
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
                            bottomContentPadding = contentBottomPadding
                        )

                        MainTab.SARKARI_SEVA -> SarkariSevaScreen(
                            selectedSubTab = sarkariSubTab,
                            onSelectSubTab = viewModel::selectSarkariSubTab,
                            isGuest = isGuest,
                            userProfile = userProfile,
                            authDisplayName = authDisplayName,
                            isSubmitting = isSubmitting,
                            aiShikayatState = aiShikayatState,
                            onGenerateAiShikayat = viewModel::generateAiShikayat,
                            onResetAiShikayat = viewModel::resetAiShikayatState,
                            aiAssistantState = aiAssistantState,
                            onAskTarapurAssistant = viewModel::askTarapurAiAssistant,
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
                            profile = userProfile,
                            authDisplayName = authDisplayName,
                            authEmail = authEmail,
                            tasksPostedCount = tasksPostedCount,
                            tasksHelpedCount = tasksHelpedCount,
                            isDarkMode = isDarkMode,
                            onToggleDarkMode = onToggleDarkMode,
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
                                        subtitle = "DigiLocker verify karne ke liye pehle Login karein"
                                    )
                                } else {
                                    val currentDigi = userProfile?.digiLockerStatus ?: TarapurConstants.VERIFY_NOT_STARTED
                                    if (currentDigi == TarapurConstants.VERIFY_NOT_STARTED) {
                                        viewModel.recordVerificationStep(
                                            digiLockerStatus = TarapurConstants.VERIFY_INITIATED,
                                            verificationMethod = if (userProfile?.aadhaarEsignStatus != null &&
                                                userProfile.aadhaarEsignStatus != TarapurConstants.VERIFY_NOT_STARTED
                                            ) {
                                                "DigiLocker + Aadhaar eSign"
                                            } else {
                                                "DigiLocker"
                                            },
                                            feedbackMessage = "DigiLocker initiated! Portal verify karke Reference ID darj karein."
                                        )
                                    }
                                    showKycModal = true
                                    ExternalIntentHelper.openOfficialPortal(context, TarapurConstants.DIGILOCKER_PORTAL_URL)
                                }
                            },
                            onInitiateAadhaarEsign = {
                                if (isGuest) {
                                    openLoginFor(
                                        action = PendingAuthAction.OpenKyc,
                                        subtitle = "Aadhaar eSign verify karne ke liye pehle Login karein"
                                    )
                                } else {
                                    val currentEsign = userProfile?.aadhaarEsignStatus ?: TarapurConstants.VERIFY_NOT_STARTED
                                    if (currentEsign == TarapurConstants.VERIFY_NOT_STARTED) {
                                        viewModel.recordVerificationStep(
                                            aadhaarEsignStatus = TarapurConstants.VERIFY_INITIATED,
                                            verificationMethod = if (userProfile?.digiLockerStatus != null &&
                                                userProfile.digiLockerStatus != TarapurConstants.VERIFY_NOT_STARTED
                                            ) {
                                                "DigiLocker + Aadhaar eSign"
                                            } else {
                                                "Aadhaar eSign"
                                            },
                                            feedbackMessage = "Aadhaar eSign initiated! Portal complete karke Txn / VID Ref ID darj karein."
                                        )
                                    }
                                    showKycModal = true
                                    ExternalIntentHelper.openOfficialPortal(context, TarapurConstants.AADHAAR_ESIGN_PORTAL_URL)
                                }
                            },
                            onSelectPreferredArea = viewModel::updatePreferredArea,
                            onSignOutClick = {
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
