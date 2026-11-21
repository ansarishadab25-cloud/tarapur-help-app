package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiShikayatResult
import com.example.data.CivicComplaint
import com.example.data.HelpTask
import com.example.data.HelperApplication
import com.example.data.ShikayatAiService
import com.example.data.SupportUpiSettings
import com.example.data.TarapurAiAssistantResult
import com.example.data.TarapurAiAssistantService
import com.example.data.TarapurConstants
import com.example.data.TarapurRepository
import com.example.data.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AiShikayatUiState {
    data object Idle : AiShikayatUiState
    data object Loading : AiShikayatUiState
    data class Success(val result: AiShikayatResult) : AiShikayatUiState
    data class Error(val message: String) : AiShikayatUiState
}

sealed interface AiAssistantUiState {
    data object Idle : AiAssistantUiState
    data object Loading : AiAssistantUiState
    data class Success(val result: TarapurAiAssistantResult) : AiAssistantUiState
    data class Error(val message: String) : AiAssistantUiState
}

enum class MainTab {
    HOME,
    SARKARI_SEVA,
    MY_TASKS,
    PROFILE
}

class TarapurViewModel(
    private val repository: TarapurRepository,
    val currentUserId: String?,
    val authDisplayName: String,
    val authEmail: String
) : ViewModel() {

    val isGuest: Boolean get() = currentUserId.isNullOrBlank()

    private val _selectedTab = MutableStateFlow(MainTab.HOME)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _myTasksSubTab = MutableStateFlow(0) // 0=Helping Others, 1=My Posted Tasks, 2=Meri Shikayatein
    val myTasksSubTab: StateFlow<Int> = _myTasksSubTab.asStateFlow()

    private val _sarkariSubTab = MutableStateFlow(0) // 0=Essentials, 1=NP, 2=Jameen, 3=Block, 4=SDM/DM, 5=Offline Guide
    val sarkariSubTab: StateFlow<Int> = _sarkariSubTab.asStateFlow()

    // Search & filter state for Nearby Opportunities
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedAreaFilter = MutableStateFlow("All Areas")
    val selectedAreaFilter: StateFlow<String> = _selectedAreaFilter.asStateFlow()

    private val _selectedCategoryFilter = MutableStateFlow("All")
    val selectedCategoryFilter: StateFlow<String> = _selectedCategoryFilter.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val shikayatAiService = ShikayatAiService()
    private val _aiShikayatState = MutableStateFlow<AiShikayatUiState>(AiShikayatUiState.Idle)
    val aiShikayatState: StateFlow<AiShikayatUiState> = _aiShikayatState.asStateFlow()

    private val tarapurAiAssistantService = TarapurAiAssistantService()
    private val _aiAssistantState = MutableStateFlow<AiAssistantUiState>(AiAssistantUiState.Idle)
    val aiAssistantState: StateFlow<AiAssistantUiState> = _aiAssistantState.asStateFlow()

    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarMessages: SharedFlow<String> = _snackbarMessages.asSharedFlow()

    init {
        if (!currentUserId.isNullOrBlank()) {
            viewModelScope.launch {
                repository.ensureUserProfileExists(
                    userId = currentUserId,
                    displayName = authDisplayName,
                    email = authEmail
                )
            }
        }
    }

    val userProfileState: StateFlow<UiState<UserProfile?>> = if (currentUserId.isNullOrBlank()) {
        flowOf<UiState<UserProfile?>>(UiState.Success(null))
    } else {
        repository.observeUserProfile(currentUserId)
            .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
            .catch { error ->
                val root = unwrapFirestoreError(error)
                Log.w(TAG, "Error observing user profile", root)
                emit(UiState.Error(root.message ?: "Failed to load profile"))
            }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = if (currentUserId.isNullOrBlank()) UiState.Success(null) else UiState.Loading
    )

    val supportUpiSettings: StateFlow<SupportUpiSettings> = repository.observeSupportUpiSettings()
        .catch { emit(SupportUpiSettings()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = SupportUpiSettings()
        )

    // Public approved feed works in BOTH Guest Mode and Signed-In Mode
    private val liveApprovedTasksState: StateFlow<UiState<List<HelpTask>>> = repository.observeApprovedTasks()
        .map<List<HelpTask>, UiState<List<HelpTask>>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            Log.w(TAG, "Error observing nearby approved tasks", root)
            emit(UiState.Error(root.message ?: "Failed to load nearby opportunities"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    // Combine live Firestore approved tasks with Tarapur demo tasks + search/area/category filters
    val filteredOpportunities: StateFlow<UiState<List<HelpTask>>> = combine(
        liveApprovedTasksState,
        _searchQuery,
        _selectedAreaFilter,
        _selectedCategoryFilter
    ) { state, query, area, category ->
        when (state) {
            is UiState.Loading -> UiState.Success(filterTasks(TarapurConstants.DEMO_TARAPUR_TASKS, query, area, category))
            is UiState.Error -> UiState.Success(filterTasks(TarapurConstants.DEMO_TARAPUR_TASKS, query, area, category))
            is UiState.Success -> {
                val combined = state.data + TarapurConstants.DEMO_TARAPUR_TASKS
                UiState.Success(filterTasks(combined, query, area, category))
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Success(TarapurConstants.DEMO_TARAPUR_TASKS)
    )

    val myPostedTasksState: StateFlow<UiState<List<HelpTask>>> = if (currentUserId.isNullOrBlank()) {
        flowOf<UiState<List<HelpTask>>>(UiState.Success(emptyList()))
    } else {
        repository.observeMyPostedTasks(currentUserId)
            .map<List<HelpTask>, UiState<List<HelpTask>>> { UiState.Success(it) }
            .catch { error ->
                val root = unwrapFirestoreError(error)
                Log.w(TAG, "Error observing posted tasks", root)
                emit(UiState.Error(root.message ?: "Failed to load posted tasks"))
            }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = if (currentUserId.isNullOrBlank()) UiState.Success(emptyList()) else UiState.Loading
    )

    val myApplicationsState: StateFlow<UiState<List<HelperApplication>>> = if (currentUserId.isNullOrBlank()) {
        flowOf<UiState<List<HelperApplication>>>(UiState.Success(emptyList()))
    } else {
        repository.observeMyApplications(currentUserId)
            .map<List<HelperApplication>, UiState<List<HelperApplication>>> { UiState.Success(it) }
            .catch { error ->
                val root = unwrapFirestoreError(error)
                Log.w(TAG, "Error observing helper applications", root)
                emit(UiState.Error(root.message ?: "Failed to load helper tasks"))
            }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = if (currentUserId.isNullOrBlank()) UiState.Success(emptyList()) else UiState.Loading
    )

    val incomingTaskApplicationsState: StateFlow<UiState<List<HelperApplication>>> = if (currentUserId.isNullOrBlank()) {
        flowOf<UiState<List<HelperApplication>>>(UiState.Success(emptyList()))
    } else {
        repository.observeApplicationsForMyTasks(currentUserId)
            .map<List<HelperApplication>, UiState<List<HelperApplication>>> { UiState.Success(it) }
            .catch { error ->
                val root = unwrapFirestoreError(error)
                Log.w(TAG, "Error observing incoming task applications", root)
                emit(UiState.Error(root.message ?: "Failed to load helper applicants"))
            }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = if (currentUserId.isNullOrBlank()) UiState.Success(emptyList()) else UiState.Loading
    )

    val myComplaintsState: StateFlow<UiState<List<CivicComplaint>>> = if (currentUserId.isNullOrBlank()) {
        flowOf<UiState<List<CivicComplaint>>>(UiState.Success(emptyList()))
    } else {
        repository.observeMyComplaints(currentUserId)
            .map<List<CivicComplaint>, UiState<List<CivicComplaint>>> { UiState.Success(it) }
            .catch { error ->
                val root = unwrapFirestoreError(error)
                Log.w(TAG, "Error observing complaints", root)
                emit(UiState.Error(root.message ?: "Failed to load complaints"))
            }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = if (currentUserId.isNullOrBlank()) UiState.Success(emptyList()) else UiState.Loading
    )

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
    }

    fun openMeriShikayatein() {
        _myTasksSubTab.value = 2
        _selectedTab.value = MainTab.MY_TASKS
    }

    fun selectMyTasksSubTab(index: Int) {
        _myTasksSubTab.value = index.coerceIn(0, 2)
    }

    fun selectSarkariSubTab(index: Int) {
        _sarkariSubTab.value = index.coerceIn(0, 5)
    }

    fun openOfflineGuide() {
        _sarkariSubTab.value = 5
        _selectedTab.value = MainTab.SARKARI_SEVA
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateAreaFilter(area: String) {
        _selectedAreaFilter.value = area
    }

    fun updateCategoryFilter(category: String) {
        _selectedCategoryFilter.value = category
    }

    fun isCurrentUserBlocked(): Boolean {
        return (userProfileState.value as? UiState.Success)?.data?.blocked == true
    }

    fun createTask(
        title: String,
        description: String,
        category: String,
        budgetInr: Int,
        whatsappNumber: String,
        endDate: String,
        area: String,
        bloodGroup: String = "",
        hospitalName: String = "",
        onSuccess: () -> Unit
    ) {
        if (isCurrentUserBlocked()) {
            _snackbarMessages.tryEmit("Aapka account Admin dwara block kiya gaya hai. Task post nahi ho sakta.")
            return
        }
        viewModelScope.launch {
            _isSubmitting.value = true
            val posterName = (userProfileState.value as? UiState.Success)?.data?.displayName
                ?.takeIf { it.isNotBlank() } ?: authDisplayName.ifBlank { "Tarapur Resident" }
            val result = repository.createTask(
                posterName = posterName,
                title = title,
                description = description,
                category = category,
                budgetInr = budgetInr,
                whatsappNumber = whatsappNumber,
                endDate = endDate,
                area = area,
                bloodGroup = bloodGroup,
                hospitalName = hospitalName
            )
            _isSubmitting.value = false
            result.onSuccess {
                _snackbarMessages.tryEmit(
                    if (category == TarapurConstants.CATEGORY_URGENT_BLOOD) {
                        "Urgent Blood Request submitted — Admin verifies quickly."
                    } else {
                        "Approval needed before posting — Usually approved within 30-60 mins."
                    }
                )
                onSuccess()
            }.onFailure { err ->
                val msg = if (err is FirebaseFirestoreException && err.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    "Permission denied — Aapka account blocked ho sakta hai ya login dubara karein."
                } else {
                    err.message ?: "Could not post task. Check details and try again."
                }
                _snackbarMessages.tryEmit(msg)
            }
        }
    }

    fun applyAsHelper(
        task: HelpTask,
        offeredChargeInr: Int,
        message: String,
        phone: String,
        onSuccess: () -> Unit
    ) {
        if (isCurrentUserBlocked()) {
            _snackbarMessages.tryEmit("Aapka account Admin dwara block kiya gaya hai. Helper apply nahi ho sakta.")
            return
        }
        viewModelScope.launch {
            _isSubmitting.value = true
            val profile = (userProfileState.value as? UiState.Success)?.data
            val helperName = profile?.displayName
                ?.takeIf { it.isNotBlank() } ?: authDisplayName.ifBlank { "Tarapur Helper" }
            val result = repository.applyAsHelper(
                task = task,
                helperName = helperName,
                helperProfile = profile,
                offeredChargeInr = offeredChargeInr,
                helperMessage = message,
                helperPhone = phone
            )
            _isSubmitting.value = false
            result.onSuccess {
                _snackbarMessages.tryEmit("Applied as Helper! Aapki KYC profile summary task poster ko bhej di gayi hai.")
                onSuccess()
            }.onFailure { err ->
                val msg = if (err is FirebaseFirestoreException && err.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    "Permission denied — Aapka account blocked ho sakta hai ya login dubara karein."
                } else {
                    err.message ?: "Could not submit application."
                }
                _snackbarMessages.tryEmit(msg)
            }
        }
    }

    fun markTaskCompleted(taskId: String) {
        viewModelScope.launch {
            repository.markTaskCompleted(taskId).onSuccess {
                _snackbarMessages.tryEmit("Task marked as completed!")
            }.onFailure { err ->
                _snackbarMessages.tryEmit(err.message ?: "Unable to update task.")
            }
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            repository.deleteTask(taskId).onSuccess {
                _snackbarMessages.tryEmit("Task removed.")
            }.onFailure { err ->
                _snackbarMessages.tryEmit(err.message ?: "Unable to delete task.")
            }
        }
    }

    fun markApplicationCompleted(applicationId: String) {
        viewModelScope.launch {
            repository.markApplicationCompleted(applicationId).onSuccess {
                _snackbarMessages.tryEmit("Marked help as completed! Shukriya!")
            }.onFailure { err ->
                _snackbarMessages.tryEmit(err.message ?: "Unable to update status.")
            }
        }
    }

    fun withdrawApplication(applicationId: String) {
        viewModelScope.launch {
            repository.withdrawApplication(applicationId).onSuccess {
                _snackbarMessages.tryEmit("Application withdrawn.")
            }.onFailure { err ->
                _snackbarMessages.tryEmit(err.message ?: "Unable to withdraw application.")
            }
        }
    }

    fun showMessage(message: String) {
        _snackbarMessages.tryEmit(message)
    }

    fun generateAiShikayat(
        problemText: String,
        applicantName: String,
        mobileNumber: String,
        wardOrVillage: String,
        currentDepartmentHint: String
    ) {
        if (_aiShikayatState.value is AiShikayatUiState.Loading) return
        viewModelScope.launch {
            _aiShikayatState.value = AiShikayatUiState.Loading
            val result = shikayatAiService.generateSmartShikayat(
                problemText = problemText,
                applicantName = applicantName,
                mobileNumber = mobileNumber,
                wardOrVillage = wardOrVillage,
                currentDepartmentHint = currentDepartmentHint
            )
            result.onSuccess { aiResult ->
                _aiShikayatState.value = AiShikayatUiState.Success(aiResult)
                _snackbarMessages.tryEmit("AI ne ${aiResult.officer.departmentName} ke liye Hindi application tayar kar di!")
            }.onFailure { err ->
                _aiShikayatState.value = AiShikayatUiState.Error(
                    err.message ?: "AI se application nahi ban payi. Kripya dobara try karein."
                )
            }
        }
    }

    fun resetAiShikayatState() {
        _aiShikayatState.value = AiShikayatUiState.Idle
    }

    fun askTarapurAiAssistant(query: String) {
        if (_aiAssistantState.value is AiAssistantUiState.Loading) return
        val profile = (userProfileState.value as? UiState.Success)?.data
        val safeName = profile?.kycFullName?.takeIf { it.isNotBlank() }
            ?: profile?.displayName?.takeIf { it.isNotBlank() }
            ?: authDisplayName
        val safeMobile = profile?.whatsappNumber ?: ""
        val safeWard = profile?.preferredArea?.takeIf { it.isNotBlank() }
            ?: TarapurConstants.AREAS.first()

        viewModelScope.launch {
            _aiAssistantState.value = AiAssistantUiState.Loading
            val result = tarapurAiAssistantService.askAssistant(
                query = query,
                applicantName = safeName,
                mobileNumber = safeMobile,
                wardOrVillage = safeWard
            )
            result.onSuccess { assistantResult ->
                _aiAssistantState.value = AiAssistantUiState.Success(assistantResult)
            }.onFailure { err ->
                _aiAssistantState.value = AiAssistantUiState.Error(
                    err.message ?: "AI सहायक अभी जवाब नहीं दे सका। कृपया दोबारा प्रयास करें।"
                )
            }
        }
    }

    fun resetAiAssistantState() {
        _aiAssistantState.value = AiAssistantUiState.Idle
    }

    fun createComplaint(
        title: String,
        department: String,
        area: String,
        details: String,
        citizenName: String = "",
        citizenMobile: String = "",
        officerEmail: String? = null,
        portalUrl: String? = null,
        status: String = "SUBMITTED",
        onSuccess: () -> Unit = {}
    ) {
        val profile = (userProfileState.value as? UiState.Success)?.data
        val resolvedName = citizenName.ifBlank {
            profile?.displayName?.takeIf { it.isNotBlank() } ?: authDisplayName
        }
        val resolvedMobile = citizenMobile.ifBlank { profile?.whatsappNumber ?: "" }
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.createComplaint(
                title = title,
                department = department,
                area = area,
                details = details,
                citizenName = resolvedName,
                citizenMobile = resolvedMobile,
                officerEmail = officerEmail,
                portalUrl = portalUrl,
                status = status
            )
            _isSubmitting.value = false
            result.onSuccess {
                _snackbarMessages.tryEmit("Shikayat saved in Meri Shikayatein!")
                onSuccess()
            }.onFailure { err ->
                _snackbarMessages.tryEmit(err.message ?: "Could not save complaint.")
            }
        }
    }

    fun deleteComplaint(complaintId: String) {
        viewModelScope.launch {
            repository.deleteComplaint(complaintId).onSuccess {
                _snackbarMessages.tryEmit("Shikayat deleted.")
            }.onFailure { err ->
                _snackbarMessages.tryEmit(err.message ?: "Could not delete complaint.")
            }
        }
    }

    fun updatePreferredArea(area: String) {
        val uid = currentUserId ?: return
        viewModelScope.launch {
            repository.updatePreferredArea(uid, area).onSuccess {
                _snackbarMessages.tryEmit("Preferred area set to $area")
            }.onFailure { err ->
                _snackbarMessages.tryEmit(err.message ?: "Could not update preferred area.")
            }
        }
    }

    fun recordVerificationStep(
        digiLockerStatus: String? = null,
        aadhaarEsignStatus: String? = null,
        digiLockerRef: String? = null,
        aadhaarEsignRef: String? = null,
        verificationMethod: String? = null,
        feedbackMessage: String? = null
    ) {
        val uid = currentUserId ?: return
        viewModelScope.launch {
            repository.recordVerificationFlowProgress(
                userId = uid,
                digiLockerStatus = digiLockerStatus,
                aadhaarEsignStatus = aadhaarEsignStatus,
                digiLockerRef = digiLockerRef,
                aadhaarEsignRef = aadhaarEsignRef,
                verificationMethod = verificationMethod
            ).onSuccess {
                if (!feedbackMessage.isNullOrBlank()) {
                    _snackbarMessages.tryEmit(feedbackMessage)
                }
            }.onFailure { err ->
                _snackbarMessages.tryEmit(err.message ?: "Could not save verification status.")
            }
        }
    }

    fun submitKycVerification(
        fullName: String,
        area: String,
        whatsappNumber: String,
        aadhaarLast4: String,
        panNumber: String,
        voterIdNumber: String,
        verificationMethod: String,
        digiLockerRef: String,
        aadhaarEsignRef: String,
        fullAddress: String,
        primarySkill: String,
        panDocUploaded: Boolean,
        aadhaarDocUploaded: Boolean,
        voterIdDocUploaded: Boolean,
        digiLockerStatus: String,
        aadhaarEsignStatus: String,
        onSuccess: () -> Unit
    ) {
        val uid = currentUserId ?: return
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.submitKycVerification(
                userId = uid,
                fullName = fullName,
                area = area,
                whatsappNumber = whatsappNumber,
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
                aadhaarEsignStatus = aadhaarEsignStatus
            )
            _isSubmitting.value = false
            result.onSuccess {
                _snackbarMessages.tryEmit("Profile KYC & Verification details saved! Admin approval ke baad Verified Badge active hoga.")
                onSuccess()
            }.onFailure { err ->
                _snackbarMessages.tryEmit(err.message ?: "Could not submit KYC details.")
            }
        }
    }

    private fun filterTasks(
        tasks: List<HelpTask>,
        query: String,
        area: String,
        category: String
    ): List<HelpTask> {
        val q = query.trim().lowercase()
        return tasks.filter { task ->
            val matchesArea = area == "All Areas" || task.area.equals(area, ignoreCase = true)
            val matchesCategory = category == "All" || task.category.equals(category, ignoreCase = true)
            val matchesQuery = q.isEmpty() ||
                task.title.lowercase().contains(q) ||
                task.description.lowercase().contains(q) ||
                task.area.lowercase().contains(q) ||
                task.category.lowercase().contains(q) ||
                task.posterName.lowercase().contains(q) ||
                task.bloodGroup.lowercase().contains(q) ||
                task.hospitalName.lowercase().contains(q)
            matchesArea && matchesCategory && matchesQuery
        }
    }

    private fun unwrapFirestoreError(error: Throwable): Throwable {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        return firestoreError ?: error
    }

    private companion object {
        const val TAG = "TarapurVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
