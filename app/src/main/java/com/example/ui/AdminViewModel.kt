package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminRepository
import com.example.data.BiharNoticeAlert
import com.example.data.CivicComplaint
import com.example.data.HelpTask
import com.example.data.HelperApplication
import com.example.data.SupportUpiSettings
import com.example.data.TarapurConstants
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
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AdminDashboardUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val pendingTasks: List<HelpTask> = emptyList(),
    val liveTasks: List<HelpTask> = emptyList(),
    val filteredLiveTasks: List<HelpTask> = emptyList(),
    val applications: List<HelperApplication> = emptyList(),
    val complaints: List<CivicComplaint> = emptyList(),
    val users: List<UserProfile> = emptyList(),
    val supportUpiSettings: SupportUpiSettings = SupportUpiSettings(),
    val biharNotices: List<BiharNoticeAlert> = emptyList(),
    val verifiedHelpersCount: Int = 0,
    val liveTaskSearch: String = "",
    val liveTaskAreaFilter: String = "All Areas",
    val liveTaskCategoryFilter: String = "All",
    val isBusy: Boolean = false
)

class AdminViewModel(
    private val repository: AdminRepository
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(0) // 0=Pending, 1=Live, 2=Applications, 3=Shikayatein, 4=Users
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _liveTaskSearch = MutableStateFlow("")
    private val _liveTaskAreaFilter = MutableStateFlow("All Areas")
    private val _liveTaskCategoryFilter = MutableStateFlow("All")
    private val _isBusy = MutableStateFlow(false)
    private val _errorMessage = MutableStateFlow<String?>(null)

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val allTasksFlow = repository.observeAllTasks()
        .catch { err ->
            logError("tasks", err)
            _errorMessage.value = err.message ?: "Failed to load tasks"
            emit(emptyList())
        }

    private val allAppsFlow = repository.observeAllApplications()
        .catch { err ->
            logError("helper_applications", err)
            _errorMessage.value = err.message ?: "Failed to load applications"
            emit(emptyList())
        }

    private val allComplaintsFlow = repository.observeAllComplaints()
        .catch { err ->
            logError("complaints", err)
            _errorMessage.value = err.message ?: "Failed to load shikayatein"
            emit(emptyList())
        }

    private val allUsersFlow = repository.observeAllUsers()
        .catch { err ->
            logError("users", err)
            _errorMessage.value = err.message ?: "Failed to load users"
            emit(emptyList())
        }

    private val supportSettingsFlow = repository.observeSupportUpiSettings()
        .catch { err ->
            logError("app_settings/support_upi", err)
            emit(SupportUpiSettings())
        }

    private val biharNoticesFlow = repository.observeAllBiharNotices()
        .catch { err ->
            logError("bihar_notices", err)
            _errorMessage.value = err.message ?: "Failed to load Bihar notices"
            emit(emptyList())
        }

    private val filterFlow = combine(
        _liveTaskSearch,
        _liveTaskAreaFilter,
        _liveTaskCategoryFilter,
        _isBusy,
        _errorMessage
    ) { search, area, category, busy, err ->
        FilterBundle(search, area, category, busy, err)
    }

    private val moderationCoreFlow = combine(
        allTasksFlow,
        allAppsFlow,
        allComplaintsFlow,
        allUsersFlow
    ) { tasks, apps, complaints, users ->
        ModerationCoreBundle(tasks, apps, complaints, users)
    }

    val uiState: StateFlow<AdminDashboardUiState> = combine(
        moderationCoreFlow,
        supportSettingsFlow,
        biharNoticesFlow,
        filterFlow
    ) { core, supportSettings, notices, filters ->
        val pending = core.tasks.filter { it.status.equals(TarapurConstants.TASK_STATUS_PENDING, ignoreCase = true) }
        val live = core.tasks.filter { it.status.equals(TarapurConstants.TASK_STATUS_APPROVED, ignoreCase = true) }
        val q = filters.search.trim().lowercase()
        val filteredLive = live.filter { task ->
            val areaOk = filters.area == "All Areas" || task.area.equals(filters.area, ignoreCase = true)
            val catOk = filters.category == "All" || task.category.equals(filters.category, ignoreCase = true)
            val queryOk = q.isEmpty() ||
                task.title.lowercase().contains(q) ||
                task.description.lowercase().contains(q) ||
                task.posterName.lowercase().contains(q) ||
                task.area.lowercase().contains(q)
            areaOk && catOk && queryOk
        }
        AdminDashboardUiState(
            isLoading = false,
            errorMessage = filters.error,
            pendingTasks = pending,
            liveTasks = live,
            filteredLiveTasks = filteredLive,
            applications = core.apps,
            complaints = core.complaints,
            users = core.users,
            supportUpiSettings = supportSettings,
            biharNotices = notices,
            verifiedHelpersCount = core.users.count { it.kycStatus == "VERIFIED" },
            liveTaskSearch = filters.search,
            liveTaskAreaFilter = filters.area,
            liveTaskCategoryFilter = filters.category,
            isBusy = filters.isBusy
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = AdminDashboardUiState(isLoading = true)
    )

    fun selectTab(index: Int) {
        _selectedTab.value = index.coerceIn(0, 6)
    }

    fun updateLiveTaskSearch(query: String) {
        _liveTaskSearch.value = query
    }

    fun updateLiveTaskArea(area: String) {
        _liveTaskAreaFilter.value = area
    }

    fun updateLiveTaskCategory(category: String) {
        _liveTaskCategoryFilter.value = category
    }

    fun approveTask(taskId: String) {
        runAdminMutation("Task approved! Ab yeh Home feed par live hai.") {
            repository.approveTask(taskId)
        }
    }

    fun deleteTask(taskId: String, rejected: Boolean = false) {
        val msg = if (rejected) "Task rejected & deleted." else "Live task deleted."
        runAdminMutation(msg) {
            repository.deleteTask(taskId)
        }
    }

    fun deleteApplication(applicationId: String) {
        runAdminMutation("Helper application deleted.") {
            repository.deleteApplication(applicationId)
        }
    }

    fun deleteComplaint(complaintId: String) {
        runAdminMutation("Shikayat record removed.") {
            repository.deleteComplaint(complaintId)
        }
    }

    fun toggleVerifyHelper(user: UserProfile) {
        val willVerify = user.kycStatus != "VERIFIED"
        val msg = if (willVerify) {
            "${user.displayName} ab Verified Helper hain!"
        } else {
            "${user.displayName} ka Verified badge hata diya gaya."
        }
        runAdminMutation(msg) {
            repository.setUserVerifiedHelper(user.id.ifBlank { user.userId }, willVerify)
        }
    }

    fun toggleBlockUser(user: UserProfile) {
        if (user.email.equals(TarapurConstants.ADMIN_EMAIL, ignoreCase = true)) {
            _messages.tryEmit("Admin account ko block nahi kiya ja sakta.")
            return
        }
        val willBlock = !user.blocked
        val msg = if (willBlock) {
            "${user.displayName} ko block kar diya gaya (task/apply band)."
        } else {
            "${user.displayName} ko unblock kar diya gaya."
        }
        runAdminMutation(msg) {
            repository.setUserBlocked(user.id.ifBlank { user.userId }, willBlock)
        }
    }

    fun saveSupportUpiSettings(settings: SupportUpiSettings) {
        runAdminMutation("Support UPI settings saved & live across Tarapur Help!") {
            repository.saveSupportUpiSettings(settings)
        }
    }

    fun saveBiharNotice(
        noticeId: String?,
        title: String,
        summary: String,
        category: String,
        deadlineText: String,
        officialUrl: String,
        urgent: Boolean,
        pinned: Boolean,
        active: Boolean,
        onSaved: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveBiharNotice(
                noticeId = noticeId,
                title = title,
                summary = summary,
                category = category,
                deadlineText = deadlineText,
                officialUrl = officialUrl,
                urgent = urgent,
                pinned = pinned,
                active = active
            )
            _isBusy.value = false
            res.onSuccess {
                val msg = if (noticeId.isNullOrBlank()) {
                    "Live Bihar/Tarapur notice published!"
                } else {
                    "Notice alert updated!"
                }
                _messages.tryEmit(msg)
                onSaved()
            }.onFailure { err ->
                _messages.tryEmit(err.message ?: "Notice save failed.")
            }
        }
    }

    fun toggleBiharNoticePinned(notice: BiharNoticeAlert) {
        val nextPinned = !notice.pinned
        val msg = if (nextPinned) "Notice pinned to top!" else "Notice unpinned."
        runAdminMutation(msg) {
            repository.toggleBiharNoticePinned(notice.id, nextPinned)
        }
    }

    fun toggleBiharNoticeActive(notice: BiharNoticeAlert) {
        val nextActive = !notice.active
        val msg = if (nextActive) "Notice is now LIVE for all users." else "Notice hidden from public view."
        runAdminMutation(msg) {
            repository.toggleBiharNoticeActive(notice.id, nextActive)
        }
    }

    fun deleteBiharNotice(noticeId: String) {
        runAdminMutation("Notice alert deleted.") {
            repository.deleteBiharNotice(noticeId)
        }
    }

    private fun runAdminMutation(successMessage: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = block()
            _isBusy.value = false
            res.onSuccess {
                _messages.tryEmit(successMessage)
            }.onFailure { err ->
                _messages.tryEmit(err.message ?: "Admin action failed.")
            }
        }
    }

    private fun logError(collection: String, error: Throwable) {
        val fsErr = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsErr == null && error is CancellationException) throw error
        Log.w(TAG, "Admin stream error on $collection", fsErr ?: error)
    }

    private data class ModerationCoreBundle(
        val tasks: List<HelpTask>,
        val apps: List<HelperApplication>,
        val complaints: List<CivicComplaint>,
        val users: List<UserProfile>
    )

    private data class FilterBundle(
        val search: String,
        val area: String,
        val category: String,
        val isBusy: Boolean,
        val error: String?
    )

    private companion object {
        const val TAG = "AdminVM"
    }
}
