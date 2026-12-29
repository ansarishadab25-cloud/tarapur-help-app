package com.example.ui

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiShikayatResult
import com.example.data.BiharNoticeAlert
import com.example.data.CachedLiveUpdatesBundle
import com.example.data.CivicComplaint
import com.example.data.FavoritePortalCatalog
import com.example.data.ForumChatMessage
import com.example.data.ForumConstants
import com.example.data.ForumPost
import com.example.data.ForumReply
import com.example.data.ForumVolunteer
import com.example.data.HelpTask
import com.example.data.HelperApplication
import com.example.data.LiveBiharSearchResult
import com.example.data.LiveOfficialUpdateItem
import com.example.data.LiveOfficialUpdatesCacheStore
import com.example.data.SarkariUpdateTopic
import com.example.data.SevaScoreCalculator
import com.example.data.SevaScoreSummary
import com.example.data.ShikayatAiService
import com.example.data.SupportUpiSettings
import com.example.data.TarapurAiAssistantResult
import com.example.data.TarapurAiAssistantService
import com.example.data.TarapurConstants
import com.example.data.TarapurRepository
import com.example.data.TarapurSarkariUpdateItem
import com.example.data.TarapurSarkariUpdatesBundle
import com.example.data.TarapurSarkariUpdatesCacheStore
import com.example.data.UserProfile
import com.example.data.cache.AiQueryCacheEntity
import com.example.data.cache.AiQueryCacheRepository
import com.example.util.LiveLocationTracker
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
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

sealed interface LiveBiharSearchUiState {
    data object Idle : LiveBiharSearchUiState
    data object Loading : LiveBiharSearchUiState
    data class Success(val result: LiveBiharSearchResult) : LiveBiharSearchUiState
    data class Error(val message: String) : LiveBiharSearchUiState
}

data class AutoLiveUpdatesUiState(
    val items: List<LiveOfficialUpdateItem> = LiveOfficialUpdatesCacheStore.DEFAULT_VERIFIED_FALLBACK_ITEMS,
    val lastUpdatedLabel: String = "Verified Portals",
    val fetchedAtMillis: Long = 0L,
    val isRefreshing: Boolean = false,
    val isFromCache: Boolean = false,
    val usedLiveGoogleSearch: Boolean = false,
    val isOfflineFallback: Boolean = false,
    val statusNote: String? = null
)

data class TarapurSarkariUpdatesUiState(
    val items: List<TarapurSarkariUpdateItem> = TarapurSarkariUpdatesCacheStore.DEFAULT_TARAPUR_GOV_NIC_ITEMS,
    val selectedTopic: SarkariUpdateTopic = SarkariUpdateTopic.ALL,
    val customSearchState: LiveBiharSearchUiState = LiveBiharSearchUiState.Idle,
    val lastUpdatedLabel: String = "Verified .gov.in / .nic.in",
    val fetchedAtMillis: Long = 0L,
    val isRefreshing: Boolean = false,
    val isFromCache: Boolean = false,
    val usedLiveGoogleSearch: Boolean = false,
    val isOfflineFallback: Boolean = false,
    val statusNote: String? = null
)

enum class MainTab {
    HOME,
    FORUM,
    SARKARI_SEVA,
    MY_TASKS,
    PROFILE
}

enum class ForumScopeFilter(val label: String) {
    ALL("All Requests"),
    MY_POSTS("My Requests"),
    MY_REPLIES("My Private Replies")
}

data class ActiveForumConversation(
    val reply: ForumReply,
    val isRequester: Boolean,
    val partnerName: String,
    val partnerVerified: Boolean,
    val category: String,
    val postStatus: String,
    val postArea: String
)

class TarapurViewModel(
    private val repository: TarapurRepository,
    private val aiQueryCacheRepository: AiQueryCacheRepository? = null,
    private val liveUpdatesCacheStore: LiveOfficialUpdatesCacheStore? = null,
    private val tarapurSarkariUpdatesCacheStore: TarapurSarkariUpdatesCacheStore? = null,
    val currentUserId: String?,
    val authDisplayName: String,
    val authEmail: String
) : ViewModel() {

    val isGuest: Boolean get() = currentUserId.isNullOrBlank()

    private data class NavEntry(
        val tab: MainTab,
        val sarkariSubTab: Int,
        val myTasksSubTab: Int
    )

    private val _selectedTab = MutableStateFlow(MainTab.HOME)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _myTasksSubTab = MutableStateFlow(0) // 0=Helping Others, 1=My Posted Tasks, 2=Meri Shikayatein
    val myTasksSubTab: StateFlow<Int> = _myTasksSubTab.asStateFlow()

    private val _sarkariSubTab = MutableStateFlow(0) // 0=Essentials, 1=NP, 2=Jameen, 3=Block, 4=SDM/DM, 5=Offline Guide, ...
    val sarkariSubTab: StateFlow<Int> = _sarkariSubTab.asStateFlow()

    private val navBackStack = ArrayDeque<NavEntry>()
    private val _canNavigateBack = MutableStateFlow(false)
    val canNavigateBack: StateFlow<Boolean> = _canNavigateBack.asStateFlow()

    private fun currentNavEntry(): NavEntry = NavEntry(
        tab = _selectedTab.value,
        sarkariSubTab = _sarkariSubTab.value,
        myTasksSubTab = _myTasksSubTab.value
    )

    private fun updateCanNavigateBack() {
        val current = currentNavEntry()
        _canNavigateBack.value = navBackStack.isNotEmpty() ||
            current.tab != MainTab.HOME ||
            (current.tab == MainTab.SARKARI_SEVA && current.sarkariSubTab != 0) ||
            (current.tab == MainTab.MY_TASKS && current.myTasksSubTab != 0)
    }

    private fun pushCurrentToBackStackIfChanged(target: NavEntry) {
        val current = currentNavEntry()
        if (current == target) return
        if (navBackStack.lastOrNull() != current) {
            navBackStack.addLast(current)
            while (navBackStack.size > 30) {
                navBackStack.removeFirst()
            }
        }
    }

    // Search & filter state for Nearby Opportunities
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedAreaFilter = MutableStateFlow("All Areas")
    val selectedAreaFilter: StateFlow<String> = _selectedAreaFilter.asStateFlow()

    private val _selectedCategoryFilter = MutableStateFlow("All")
    val selectedCategoryFilter: StateFlow<String> = _selectedCategoryFilter.asStateFlow()

    private val _isRefreshingHome = MutableStateFlow(false)
    val isRefreshingHome: StateFlow<Boolean> = _isRefreshingHome.asStateFlow()

    private val _isRefreshingSarkari = MutableStateFlow(false)
    val isRefreshingSarkari: StateFlow<Boolean> = _isRefreshingSarkari.asStateFlow()

    private val _isRefreshingForum = MutableStateFlow(false)
    val isRefreshingForum: StateFlow<Boolean> = _isRefreshingForum.asStateFlow()

    private val _forumSearchQuery = MutableStateFlow("")
    val forumSearchQuery: StateFlow<String> = _forumSearchQuery.asStateFlow()

    private val _forumCategoryFilter = MutableStateFlow("All")
    val forumCategoryFilter: StateFlow<String> = _forumCategoryFilter.asStateFlow()

    private val _forumScopeFilter = MutableStateFlow(ForumScopeFilter.ALL)
    val forumScopeFilter: StateFlow<ForumScopeFilter> = _forumScopeFilter.asStateFlow()

    private val _manualRefreshedTasks = MutableStateFlow<List<HelpTask>?>(null)
    private val _manualRefreshedNotices = MutableStateFlow<List<BiharNoticeAlert>?>(null)
    private val _manualRefreshedForumPosts = MutableStateFlow<List<ForumPost>?>(null)

    private val _activeChatReply = MutableStateFlow<ForumReply?>(null)
    val activeChatReply: StateFlow<ForumReply?> = _activeChatReply.asStateFlow()

    private val _isSendingChatMessage = MutableStateFlow(false)
    val isSendingChatMessage: StateFlow<Boolean> = _isSendingChatMessage.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val liveLocationTracker = LiveLocationTracker()
    private val _activeTrackingAppId = MutableStateFlow<String?>(null)
    val activeTrackingAppId: StateFlow<String?> = _activeTrackingAppId.asStateFlow()
    private var activeTrackingTaskId: String? = null

    private val shikayatAiService = ShikayatAiService()
    private val _aiShikayatState = MutableStateFlow<AiShikayatUiState>(AiShikayatUiState.Idle)
    val aiShikayatState: StateFlow<AiShikayatUiState> = _aiShikayatState.asStateFlow()

    private val tarapurAiAssistantService = TarapurAiAssistantService()
    private val _aiAssistantState = MutableStateFlow<AiAssistantUiState>(AiAssistantUiState.Idle)
    val aiAssistantState: StateFlow<AiAssistantUiState> = _aiAssistantState.asStateFlow()
    private var aiAssistantJob: Job? = null

    private val _liveBiharSearchState = MutableStateFlow<LiveBiharSearchUiState>(LiveBiharSearchUiState.Idle)
    val liveBiharSearchState: StateFlow<LiveBiharSearchUiState> = _liveBiharSearchState.asStateFlow()
    private var liveBiharSearchJob: Job? = null

    private val _autoLiveUpdatesState = MutableStateFlow(AutoLiveUpdatesUiState())
    val autoLiveUpdatesState: StateFlow<AutoLiveUpdatesUiState> = _autoLiveUpdatesState.asStateFlow()
    private var cachedLiveUpdatesBundle: CachedLiveUpdatesBundle? = null
    private var hasLoadedLocalLiveCache: Boolean = false
    private var autoLiveUpdatesJob: Job? = null

    private val _tarapurSarkariUpdatesState = MutableStateFlow(TarapurSarkariUpdatesUiState())
    val tarapurSarkariUpdatesState: StateFlow<TarapurSarkariUpdatesUiState> = _tarapurSarkariUpdatesState.asStateFlow()
    private var cachedTarapurSarkariBundle: TarapurSarkariUpdatesBundle? = null
    private var hasLoadedTarapurSarkariCache: Boolean = false
    private var tarapurSarkariUpdatesJob: Job? = null
    private var tarapurSarkariSearchJob: Job? = null

    private val aiExceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Log.e(TAG, "Uncaught AI coroutine error safely contained", throwable)
        _aiAssistantState.value = AiAssistantUiState.Error(
            "AI सहायक में अस्थायी समस्या आई। कृपया दोबारा प्रयास करें।"
        )
    }

    val frequentCachedQueries: StateFlow<List<String>> = (
        aiQueryCacheRepository?.frequentQueries
            ?.map { list -> list.map { it.originalQuery } }
            ?.catch { err ->
                Log.w(TAG, "Error observing frequent cached queries", err)
                emit(emptyList())
            }
            ?: flowOf(emptyList())
        ).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val recentSearches: StateFlow<List<AiQueryCacheEntity>> = (
        aiQueryCacheRepository?.recentSearches
            ?.catch { err ->
                Log.w(TAG, "Error observing recent searches", err)
                emit(emptyList())
            }
            ?: flowOf(emptyList())
        ).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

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
        viewModelScope.launch {
            val saved = liveUpdatesCacheStore?.loadCachedBundle()
            hasLoadedLocalLiveCache = true
            if (saved != null && saved.items.isNotEmpty()) {
                cachedLiveUpdatesBundle = saved
                _autoLiveUpdatesState.value = AutoLiveUpdatesUiState(
                    items = saved.items,
                    lastUpdatedLabel = saved.formattedLastUpdatedTime(),
                    fetchedAtMillis = saved.fetchedAtMillis,
                    isRefreshing = false,
                    isFromCache = true,
                    usedLiveGoogleSearch = saved.usedLiveGoogleSearch,
                    isOfflineFallback = false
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

    val liveBiharNotices: StateFlow<List<BiharNoticeAlert>> = combine(
        repository.observeActiveBiharNotices()
            .onEach { _manualRefreshedNotices.value = null }
            .catch { error ->
                Log.w(TAG, "Error observing active Bihar notices", unwrapFirestoreError(error))
                emit(emptyList())
            },
        _manualRefreshedNotices
    ) { live, refreshed ->
        (refreshed ?: live).sortedWith(
            compareByDescending<BiharNoticeAlert> { it.pinned }
                .thenByDescending { it.urgent }
                .thenByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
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

    private val mergedApprovedTasks: Flow<UiState<List<HelpTask>>> = combine(
        liveApprovedTasksState.onEach { liveState ->
            if (liveState is UiState.Success) {
                _manualRefreshedTasks.value = null
            }
        },
        _manualRefreshedTasks
    ) { liveState, refreshed ->
        if (refreshed != null) {
            UiState.Success(refreshed)
        } else {
            liveState
        }
    }

    // Only real Firestore approved tasks + search/area/category filters (no fake demo tasks)
    val filteredOpportunities: StateFlow<UiState<List<HelpTask>>> = combine(
        mergedApprovedTasks,
        _searchQuery,
        _selectedAreaFilter,
        _selectedCategoryFilter
    ) { tasksState, query, area, category ->
        when (tasksState) {
            is UiState.Loading -> UiState.Loading
            is UiState.Error -> tasksState
            is UiState.Success -> UiState.Success(filterTasks(tasksState.data, query, area, category))
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading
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

    val appliedTaskIds: StateFlow<Set<String>> = myApplicationsState
        .map { state ->
            (state as? UiState.Success)?.data
                ?.map { it.taskId }
                ?.filter { it.isNotBlank() }
                ?.toSet()
                .orEmpty()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptySet()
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

    // --- COMMUNITY HELP FORUM (Strictly Auth-Gated) ---

    private val liveForumPostsState: StateFlow<UiState<List<ForumPost>>> = if (currentUserId.isNullOrBlank()) {
        flowOf<UiState<List<ForumPost>>>(UiState.Success(emptyList()))
    } else {
        repository.observeForumPosts(currentUserId)
            .map<List<ForumPost>, UiState<List<ForumPost>>> { UiState.Success(it) }
            .catch { error ->
                val root = unwrapFirestoreError(error)
                Log.w(TAG, "Error observing forum posts", root)
                emit(UiState.Error(root.message ?: "Failed to load community help forum"))
            }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = if (currentUserId.isNullOrBlank()) UiState.Success(emptyList()) else UiState.Loading
    )

    val myPostedForumPostsState: StateFlow<UiState<List<ForumPost>>> = if (currentUserId.isNullOrBlank()) {
        flowOf<UiState<List<ForumPost>>>(UiState.Success(emptyList()))
    } else {
        repository.observeMyForumPosts(currentUserId)
            .map<List<ForumPost>, UiState<List<ForumPost>>> { UiState.Success(it) }
            .catch { error ->
                val root = unwrapFirestoreError(error)
                Log.w(TAG, "Error observing user's posted forum requests", root)
                emit(UiState.Error(root.message ?: "Failed to load your help requests"))
            }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = if (currentUserId.isNullOrBlank()) UiState.Success(emptyList()) else UiState.Loading
    )

    val forumRepliesByPostId: StateFlow<Map<String, List<ForumReply>>> = if (currentUserId.isNullOrBlank()) {
        flowOf(emptyMap())
    } else {
        combine(
            repository.observeIncomingForumReplies(currentUserId).catch { error ->
                Log.w(TAG, "Error observing incoming forum replies", unwrapFirestoreError(error))
                emit(emptyList())
            },
            repository.observeMySentForumReplies(currentUserId).catch { error ->
                Log.w(TAG, "Error observing sent forum replies", unwrapFirestoreError(error))
                emit(emptyList())
            }
        ) { incoming, sent ->
            val deduped = linkedMapOf<String, ForumReply>()
            incoming.forEach { deduped[it.id] = it }
            sent.forEach { deduped[it.id] = it }
            deduped.values
                .sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
                .groupBy { it.postId }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyMap()
    )

    val activeChatConversationsState: StateFlow<UiState<List<ActiveForumConversation>>> =
        if (currentUserId.isNullOrBlank()) {
            flowOf<UiState<List<ActiveForumConversation>>>(UiState.Success(emptyList()))
        } else {
            combine(
                forumRepliesByPostId,
                liveForumPostsState,
                myPostedForumPostsState
            ) { repliesMap, livePostsState, myPostsState ->
                val uid = currentUserId
                val allReplies = repliesMap.values.flatten()
                if (allReplies.isEmpty() && livePostsState is UiState.Loading && myPostsState is UiState.Loading) {
                    return@combine UiState.Loading
                }
                val postById = linkedMapOf<String, ForumPost>()
                (livePostsState as? UiState.Success)?.data.orEmpty().forEach { postById[it.id] = it }
                (myPostsState as? UiState.Success)?.data.orEmpty().forEach { postById[it.id] = it }

                val activeConversations = allReplies
                    .filter { reply ->
                        val linkedPost = postById[reply.postId]
                        val replyClosed = reply.status == ForumConstants.REPLY_DECLINED ||
                            reply.status == ForumConstants.REPLY_COMPLETED
                        val postCompleted = linkedPost != null &&
                            ForumConstants.isTerminalPostStatus(linkedPost.status)
                        !replyClosed && !postCompleted
                    }
                    .sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
                    .map { reply ->
                        val linkedPost = postById[reply.postId]
                        val isRequester = reply.postAuthorId == uid
                        val partnerName = if (isRequester) {
                            reply.volunteerName.ifBlank { "Tarapur Volunteer" }
                        } else {
                            linkedPost?.authorName?.takeIf { it.isNotBlank() } ?: "Help Requester"
                        }
                        val partnerVerified = if (isRequester) {
                            reply.volunteerKycStatus == "VERIFIED"
                        } else {
                            linkedPost?.authorKycStatus == "VERIFIED"
                        }
                        ActiveForumConversation(
                            reply = reply,
                            isRequester = isRequester,
                            partnerName = partnerName,
                            partnerVerified = partnerVerified,
                            category = linkedPost?.category ?: ForumConstants.CATEGORY_GENERAL_HELP,
                            postStatus = linkedPost?.status ?: ForumConstants.STATUS_PENDING,
                            postArea = linkedPost?.area ?: reply.volunteerArea
                        )
                    }
                UiState.Success(activeConversations)
            }.catch { error ->
                val root = unwrapFirestoreError(error)
                Log.w(TAG, "Error building active chat conversations", root)
                emit(UiState.Error(root.message ?: "Failed to load active chats"))
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = if (currentUserId.isNullOrBlank()) UiState.Success(emptyList()) else UiState.Loading
        )

    val availableForumVolunteers: StateFlow<List<ForumVolunteer>> = if (currentUserId.isNullOrBlank()) {
        flowOf(emptyList())
    } else {
        repository.observeAvailableForumVolunteers(currentUserId)
            .catch { error ->
                Log.w(TAG, "Error observing available forum volunteers", unwrapFirestoreError(error))
                emit(emptyList())
            }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeChatMessagesState: StateFlow<UiState<List<ForumChatMessage>>> = _activeChatReply
        .flatMapLatest { reply ->
            val uid = currentUserId
            if (reply == null || uid.isNullOrBlank()) {
                flowOf<UiState<List<ForumChatMessage>>>(UiState.Success(emptyList()))
            } else {
                repository.observeForumChatMessages(reply = reply, userId = uid)
                    .map<List<ForumChatMessage>, UiState<List<ForumChatMessage>>> { UiState.Success(it) }
                    .catch { error ->
                        val root = unwrapFirestoreError(error)
                        Log.w(TAG, "Error observing private forum chat messages", root)
                        emit(UiState.Error(root.message ?: "Failed to load private chat"))
                    }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Success(emptyList())
        )

    val filteredForumPostsState: StateFlow<UiState<List<ForumPost>>> = combine(
        liveForumPostsState.onEach { liveState ->
            if (liveState is UiState.Success) {
                _manualRefreshedForumPosts.value = null
            }
        },
        _manualRefreshedForumPosts,
        forumRepliesByPostId,
        _forumSearchQuery,
        _forumCategoryFilter,
        _forumScopeFilter
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        val liveState = arr[0] as UiState<List<ForumPost>>
        @Suppress("UNCHECKED_CAST")
        val manualRefreshed = arr[1] as List<ForumPost>?
        @Suppress("UNCHECKED_CAST")
        val repliesMap = arr[2] as Map<String, List<ForumReply>>
        val query = (arr[3] as String).trim().lowercase()
        val category = arr[4] as String
        val scope = arr[5] as ForumScopeFilter

        if (liveState is UiState.Loading && manualRefreshed == null) {
            return@combine UiState.Loading
        }
        if (liveState is UiState.Error && manualRefreshed == null) {
            return@combine liveState
        }

        val sourcePosts = manualRefreshed ?: (liveState as? UiState.Success)?.data.orEmpty()

        val uid = currentUserId.orEmpty()
        val filtered = sourcePosts.filter { post ->
            val normalizedCat = ForumConstants.normalizedCategory(post.category)
            val matchesCategory = category == "All" ||
                normalizedCat.equals(category, ignoreCase = true) ||
                post.category.equals(category, ignoreCase = true)
            val matchesScope = when (scope) {
                ForumScopeFilter.ALL -> true
                ForumScopeFilter.MY_POSTS -> post.userId == uid
                ForumScopeFilter.MY_REPLIES -> {
                    val replies = repliesMap[post.id].orEmpty()
                    replies.any { it.volunteerId == uid || it.postAuthorId == uid }
                }
            }
            val matchesQuery = query.isEmpty() ||
                post.title.lowercase().contains(query) ||
                post.description.lowercase().contains(query) ||
                post.category.lowercase().contains(query) ||
                normalizedCat.lowercase().contains(query) ||
                post.area.lowercase().contains(query) ||
                post.authorName.lowercase().contains(query)
            matchesCategory && matchesScope && matchesQuery
        }.sortedWith(
            compareBy<ForumPost> { ForumConstants.isTerminalPostStatus(it.status) }
                .thenByDescending { it.urgent }
                .thenByDescending { it.createdAt?.seconds ?: 0L }
        )
        UiState.Success(filtered)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = if (currentUserId.isNullOrBlank()) UiState.Success(emptyList()) else UiState.Loading
    )

    val sevaScoreSummary: StateFlow<SevaScoreSummary> = if (currentUserId.isNullOrBlank()) {
        flowOf(SevaScoreSummary())
    } else {
        combine(
            userProfileState,
            myApplicationsState,
            myPostedTasksState,
            myComplaintsState,
            forumRepliesByPostId,
            myPostedForumPostsState
        ) { arr ->
            @Suppress("UNCHECKED_CAST")
            val profile = (arr[0] as UiState<UserProfile?> as? UiState.Success)?.data
            @Suppress("UNCHECKED_CAST")
            val apps = (arr[1] as UiState<List<HelperApplication>> as? UiState.Success)?.data.orEmpty()
            @Suppress("UNCHECKED_CAST")
            val tasks = (arr[2] as UiState<List<HelpTask>> as? UiState.Success)?.data.orEmpty()
            @Suppress("UNCHECKED_CAST")
            val complaints = (arr[3] as UiState<List<CivicComplaint>> as? UiState.Success)?.data.orEmpty()
            @Suppress("UNCHECKED_CAST")
            val repliesMap = arr[4] as Map<String, List<ForumReply>>
            @Suppress("UNCHECKED_CAST")
            val forumPosts = (arr[5] as UiState<List<ForumPost>> as? UiState.Success)?.data.orEmpty()
            val myVolunteerReplies = repliesMap.values.flatten().filter { it.volunteerId == currentUserId }
            SevaScoreCalculator.calculate(
                profile = profile,
                myApplications = apps,
                myPostedTasks = tasks,
                myComplaints = complaints,
                myForumReplies = myVolunteerReplies,
                myForumPosts = forumPosts
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = SevaScoreSummary()
    )

    init {
        // Auto-stop live GPS tracking if the tracked application is completed, withdrawn, or deleted by either party
        if (!currentUserId.isNullOrBlank()) {
            viewModelScope.launch {
                combine(
                    myApplicationsState,
                    incomingTaskApplicationsState,
                    _activeTrackingAppId
                ) { myAppsState, incomingState, trackedId ->
                    Triple(myAppsState, incomingState, trackedId)
                }.collect { (myAppsState, incomingState, trackedId) ->
                    if (trackedId.isNullOrBlank()) return@collect
                    if (myAppsState is UiState.Loading || incomingState is UiState.Loading) return@collect
                    val allApps = (myAppsState as? UiState.Success)?.data.orEmpty() +
                        (incomingState as? UiState.Success)?.data.orEmpty()
                    val trackedApp = allApps.firstOrNull { it.id == trackedId }
                    if (trackedApp == null || trackedApp.status != TarapurConstants.APP_STATUS_ACCEPTED) {
                        stopLiveLocationTracking(showFeedback = false)
                    }
                }
            }
        }
    }

    fun selectTab(tab: MainTab, recordHistory: Boolean = true) {
        val target = NavEntry(
            tab = tab,
            sarkariSubTab = _sarkariSubTab.value,
            myTasksSubTab = _myTasksSubTab.value
        )
        if (recordHistory) {
            pushCurrentToBackStackIfChanged(target)
        }
        _selectedTab.value = tab
        if (tab == MainTab.HOME && !recordHistory) {
            navBackStack.clear()
        }
        updateCanNavigateBack()
    }

    fun openMeriShikayatein() {
        val target = NavEntry(
            tab = MainTab.MY_TASKS,
            sarkariSubTab = _sarkariSubTab.value,
            myTasksSubTab = 2
        )
        pushCurrentToBackStackIfChanged(target)
        _myTasksSubTab.value = 2
        _selectedTab.value = MainTab.MY_TASKS
        updateCanNavigateBack()
    }

    fun selectMyTasksSubTab(index: Int) {
        val clamped = index.coerceIn(0, 2)
        val target = NavEntry(
            tab = _selectedTab.value,
            sarkariSubTab = _sarkariSubTab.value,
            myTasksSubTab = clamped
        )
        pushCurrentToBackStackIfChanged(target)
        _myTasksSubTab.value = clamped
        updateCanNavigateBack()
    }

    fun selectSarkariSubTab(index: Int) {
        val clamped = index.coerceIn(0, 12)
        val target = NavEntry(
            tab = _selectedTab.value,
            sarkariSubTab = clamped,
            myTasksSubTab = _myTasksSubTab.value
        )
        pushCurrentToBackStackIfChanged(target)
        _sarkariSubTab.value = clamped
        updateCanNavigateBack()
    }

    fun openOfflineGuide() {
        openSarkariSection(5)
    }

    fun openSarkariSection(subTab: Int) {
        val clamped = subTab.coerceIn(0, 12)
        val target = NavEntry(
            tab = MainTab.SARKARI_SEVA,
            sarkariSubTab = clamped,
            myTasksSubTab = _myTasksSubTab.value
        )
        pushCurrentToBackStackIfChanged(target)
        _sarkariSubTab.value = clamped
        _selectedTab.value = MainTab.SARKARI_SEVA
        updateCanNavigateBack()
    }

    fun navigateBack(): Boolean {
        val current = currentNavEntry()
        while (navBackStack.isNotEmpty()) {
            val previous = navBackStack.removeLast()
            if (previous != current) {
                _selectedTab.value = previous.tab
                _sarkariSubTab.value = previous.sarkariSubTab
                _myTasksSubTab.value = previous.myTasksSubTab
                updateCanNavigateBack()
                return true
            }
        }
        if (_selectedTab.value == MainTab.SARKARI_SEVA && _sarkariSubTab.value != 0) {
            _sarkariSubTab.value = 0
            updateCanNavigateBack()
            return true
        }
        if (_selectedTab.value == MainTab.MY_TASKS && _myTasksSubTab.value != 0) {
            _myTasksSubTab.value = 0
            updateCanNavigateBack()
            return true
        }
        if (_selectedTab.value != MainTab.HOME) {
            _selectedTab.value = MainTab.HOME
            updateCanNavigateBack()
            return true
        }
        updateCanNavigateBack()
        return false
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

    fun refreshHomeFeed(isOnline: Boolean) {
        if (_isRefreshingHome.value) return
        viewModelScope.launch {
            _isRefreshingHome.value = true
            try {
                if (!isOnline) {
                    delay(350L)
                    _snackbarMessages.tryEmit("Offline mode — Saved Tarapur tasks dikh rahe hain.")
                } else {
                    val result = repository.refreshApprovedTasksFromServer()
                    result.onSuccess { freshTasks ->
                        _manualRefreshedTasks.value = freshTasks
                        _snackbarMessages.tryEmit("Tarapur community help requests updated!")
                    }.onFailure {
                        _snackbarMessages.tryEmit("Latest tasks sync nahi ho paye — saved feed dikh raha hai.")
                    }
                    ensureAutoLiveUpdatesLoaded(isOnline = true, forceRefresh = false)
                }
            } finally {
                _isRefreshingHome.value = false
            }
        }
    }

    fun refreshSarkariHub(isOnline: Boolean, onRefreshOfflineGuide: () -> Unit = {}) {
        if (_isRefreshingSarkari.value) return
        viewModelScope.launch {
            _isRefreshingSarkari.value = true
            try {
                if (!isOnline) {
                    delay(350L)
                    _snackbarMessages.tryEmit("Offline mode — Saved Tarapur Sarkari Seva data up-to-date hai.")
                } else {
                    val noticesResult = repository.refreshActiveBiharNoticesFromServer()
                    runCatching { onRefreshOfflineGuide() }
                    when (_sarkariSubTab.value) {
                        9 -> ensureAutoLiveUpdatesLoaded(isOnline = true, forceRefresh = true)
                        12 -> ensureTarapurSarkariUpdatesLoaded(isOnline = true, forceRefresh = true)
                        else -> ensureAutoLiveUpdatesLoaded(isOnline = true, forceRefresh = false)
                    }
                    noticesResult.onSuccess { freshNotices ->
                        _manualRefreshedNotices.value = freshNotices
                        _snackbarMessages.tryEmit("Sarkari Seva & Bihar notices updated!")
                    }.onFailure {
                        _snackbarMessages.tryEmit("Sarkari Seva refreshed (offline cache active).")
                    }
                }
            } finally {
                _isRefreshingSarkari.value = false
            }
        }
    }

    fun isCurrentUserBlocked(): Boolean {
        return (userProfileState.value as? UiState.Success)?.data?.blocked == true
    }

    fun updateForumSearchQuery(query: String) {
        _forumSearchQuery.value = query
    }

    fun updateForumCategoryFilter(category: String) {
        _forumCategoryFilter.value = category
    }

    fun updateForumScopeFilter(scope: ForumScopeFilter) {
        _forumScopeFilter.value = scope
    }

    fun refreshForumFeed(isOnline: Boolean) {
        if (isGuest || _isRefreshingForum.value) return
        viewModelScope.launch {
            _isRefreshingForum.value = true
            try {
                if (!isOnline) {
                    delay(300L)
                    _snackbarMessages.tryEmit("Offline mode — Saved community forum posts dikh rahe hain.")
                } else {
                    repository.refreshForumPostsFromServer().onSuccess { posts ->
                        _manualRefreshedForumPosts.value = posts
                        _snackbarMessages.tryEmit("Community Help Forum refreshed!")
                    }.onFailure {
                        _snackbarMessages.tryEmit("Forum sync nahi ho paya — saved posts dikh rahe hain.")
                    }
                }
            } finally {
                _isRefreshingForum.value = false
            }
        }
    }

    fun updateForumProfile(
        displayName: String,
        availableVolunteer: Boolean,
        onSuccess: () -> Unit = {}
    ) {
        val uid = currentUserId ?: return
        if (isCurrentUserBlocked()) {
            _snackbarMessages.tryEmit("Aapka account Admin dwara block kiya gaya hai.")
            return
        }
        viewModelScope.launch {
            _isSubmitting.value = true
            val profile = (userProfileState.value as? UiState.Success)?.data
            val fallbackArea = profile?.preferredArea ?: TarapurConstants.AREAS.first()
            val result = repository.updateForumProfile(
                userId = uid,
                displayName = displayName,
                availableVolunteer = availableVolunteer,
                fallbackArea = fallbackArea,
                fallbackEmail = authEmail
            )
            _isSubmitting.value = false
            result.onSuccess {
                val statusMsg = if (availableVolunteer) {
                    "Forum profile saved — You are now listed as an Available Volunteer!"
                } else {
                    "Forum profile saved — Volunteer availability paused."
                }
                _snackbarMessages.tryEmit(statusMsg)
                onSuccess()
            }.onFailure { err ->
                val msg = if (err is FirebaseFirestoreException && err.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    "Permission denied — Kripya dobara login karein."
                } else {
                    err.message ?: "Could not update forum profile."
                }
                _snackbarMessages.tryEmit(msg)
            }
        }
    }

    fun updateBasicPersonalInfo(
        displayName: String,
        whatsappNumber: String,
        preferredArea: String,
        availableVolunteer: Boolean,
        onSuccess: () -> Unit = {}
    ) {
        val uid = currentUserId ?: return
        if (isCurrentUserBlocked()) {
            _snackbarMessages.tryEmit("Aapka account Admin dwara block kiya gaya hai.")
            return
        }
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.updateBasicPersonalInfo(
                userId = uid,
                displayName = displayName,
                whatsappNumber = whatsappNumber,
                preferredArea = preferredArea,
                availableVolunteer = availableVolunteer,
                fallbackEmail = authEmail
            )
            _isSubmitting.value = false
            result.onSuccess {
                _snackbarMessages.tryEmit("Personal info Firestore me save ho gayi!")
                onSuccess()
            }.onFailure { err ->
                val msg = if (err is FirebaseFirestoreException && err.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    "Permission denied — Kripya dobara login karein."
                } else {
                    err.message ?: "Personal info save nahi ho payi."
                }
                _snackbarMessages.tryEmit(msg)
            }
        }
    }

    fun createForumPost(
        title: String,
        description: String,
        category: String,
        area: String,
        urgent: Boolean,
        onSuccess: () -> Unit
    ) {
        if (isCurrentUserBlocked()) {
            _snackbarMessages.tryEmit("Aapka account Admin dwara block kiya gaya hai. Forum post nahi ho sakta.")
            return
        }
        viewModelScope.launch {
            _isSubmitting.value = true
            val profile = (userProfileState.value as? UiState.Success)?.data
            val safeName = profile?.displayName?.takeIf { it.isNotBlank() }
                ?: authDisplayName.ifBlank { "Tarapur Resident" }
            val kycStatus = profile?.kycStatus ?: "UNVERIFIED"
            val result = repository.createForumPost(
                authorName = safeName,
                authorKycStatus = kycStatus,
                title = title,
                description = description,
                category = category,
                area = area,
                urgent = urgent
            )
            _isSubmitting.value = false
            result.onSuccess {
                _snackbarMessages.tryEmit("Help request posted! Local volunteers can now reply privately to you.")
                onSuccess()
            }.onFailure { err ->
                val msg = if (err is FirebaseFirestoreException && err.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    "Permission denied — Kripya dobara login karein ya account status check karein."
                } else {
                    err.message ?: "Could not post help request."
                }
                _snackbarMessages.tryEmit(msg)
            }
        }
    }

    fun updateForumPostStatus(postId: String, status: String) {
        if (isCurrentUserBlocked()) {
            _snackbarMessages.tryEmit("Aapka account blocked hai.")
            return
        }
        viewModelScope.launch {
            repository.updateForumPostStatus(postId, status).onSuccess {
                val label = when (ForumConstants.normalizedPostStatus(status)) {
                    ForumConstants.STATUS_COMPLETED -> "Help request marked as Completed!"
                    ForumConstants.STATUS_IN_PROGRESS -> "Help request marked as In Progress!"
                    else -> "Status updated to Pending."
                }
                _snackbarMessages.tryEmit(label)
            }.onFailure { err ->
                _snackbarMessages.tryEmit(err.message ?: "Could not update request status.")
            }
        }
    }

    fun openForumPrivateChat(reply: ForumReply) {
        if (isGuest) return
        _activeChatReply.value = reply
    }

    fun closeForumPrivateChat() {
        _activeChatReply.value = null
    }

    fun sendForumChatMessage(reply: ForumReply, text: String, onSuccess: () -> Unit = {}) {
        if (isGuest) return
        if (isCurrentUserBlocked()) {
            _snackbarMessages.tryEmit("Aapka account blocked hai.")
            return
        }
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            _isSendingChatMessage.value = true
            val profile = (userProfileState.value as? UiState.Success)?.data
            val senderName = profile?.displayName?.takeIf { it.isNotBlank() }
                ?: authDisplayName.ifBlank { "Tarapur Resident" }
            val result = repository.sendForumChatMessage(
                reply = reply,
                senderName = senderName,
                text = cleaned
            )
            _isSendingChatMessage.value = false
            result.onSuccess {
                onSuccess()
            }.onFailure { err ->
                val msg = if (err is FirebaseFirestoreException && err.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    "Message nahi bheja ja saka — chat closed ho sakti hai ya login check karein."
                } else {
                    err.message ?: "Could not send message."
                }
                _snackbarMessages.tryEmit(msg)
            }
        }
    }

    fun deleteForumPost(postId: String) {
        viewModelScope.launch {
            repository.deleteForumPost(postId).onSuccess {
                _snackbarMessages.tryEmit("Help request removed.")
            }.onFailure { err ->
                _snackbarMessages.tryEmit(err.message ?: "Could not delete help request.")
            }
        }
    }

    fun sendPrivateForumReply(
        post: ForumPost,
        message: String,
        privateContactNote: String,
        onSuccess: () -> Unit
    ) {
        if (isCurrentUserBlocked()) {
            _snackbarMessages.tryEmit("Aapka account Admin dwara block kiya gaya hai. Reply nahi bhej sakte.")
            return
        }
        viewModelScope.launch {
            _isSubmitting.value = true
            val profile = (userProfileState.value as? UiState.Success)?.data
            val volunteerName = profile?.displayName?.takeIf { it.isNotBlank() }
                ?: authDisplayName.ifBlank { "Tarapur Volunteer" }
            val volunteerArea = profile?.preferredArea ?: TarapurConstants.AREAS.first()
            val volunteerKyc = profile?.kycStatus ?: "UNVERIFIED"
            val result = repository.sendPrivateForumReply(
                post = post,
                volunteerName = volunteerName,
                volunteerArea = volunteerArea,
                volunteerKycStatus = volunteerKyc,
                message = message,
                privateContactNote = privateContactNote
            )
            _isSubmitting.value = false
            result.onSuccess {
                _snackbarMessages.tryEmit("Private volunteer reply sent! Only ${post.authorName} and you can see it.")
                onSuccess()
            }.onFailure { err ->
                val msg = if (err is FirebaseFirestoreException && err.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    "Reply bhejne ki anumati nahi mili — request resolved ho sakti hai ya account check karein."
                } else {
                    err.message ?: "Could not send private reply."
                }
                _snackbarMessages.tryEmit(msg)
            }
        }
    }

    fun respondToPrivateForumReply(
        replyId: String,
        authorResponse: String,
        newStatus: String,
        onSuccess: () -> Unit = {}
    ) {
        if (isCurrentUserBlocked()) {
            _snackbarMessages.tryEmit("Aapka account blocked hai.")
            return
        }
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.respondToPrivateForumReply(
                replyId = replyId,
                authorResponse = authorResponse,
                newStatus = newStatus
            )
            _isSubmitting.value = false
            result.onSuccess {
                val msg = when (newStatus) {
                    ForumConstants.REPLY_ACCEPTED -> "Private response sent & volunteer accepted!"
                    ForumConstants.REPLY_COMPLETED -> "Volunteer assistance marked completed!"
                    ForumConstants.REPLY_DECLINED -> "Volunteer offer declined."
                    else -> "Private reply sent!"
                }
                _snackbarMessages.tryEmit(msg)
                onSuccess()
            }.onFailure { err ->
                _snackbarMessages.tryEmit(err.message ?: "Could not send private response.")
            }
        }
    }

    fun deleteForumReply(replyId: String) {
        viewModelScope.launch {
            repository.deleteForumReply(replyId).onSuccess {
                _snackbarMessages.tryEmit("Private reply deleted.")
            }.onFailure { err ->
                _snackbarMessages.tryEmit(err.message ?: "Could not delete private reply.")
            }
        }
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
        if (activeTrackingTaskId == taskId) {
            stopLiveLocationTracking(showFeedback = false)
        }
        viewModelScope.launch {
            repository.markTaskCompleted(taskId).onSuccess {
                // Also mark any accepted helper applications for this task completed so live tracking closes cleanly
                val incoming = (incomingTaskApplicationsState.value as? UiState.Success)?.data.orEmpty()
                incoming.filter {
                    it.taskId == taskId && it.status == TarapurConstants.APP_STATUS_ACCEPTED
                }.forEach { app ->
                    repository.markApplicationCompleted(app.id)
                }
                _snackbarMessages.tryEmit("Task marked as completed! Live tracking band ho gayi hai.")
            }.onFailure { err ->
                _snackbarMessages.tryEmit(err.message ?: "Unable to update task.")
            }
        }
    }

    fun updateTaskDetails(
        task: HelpTask,
        title: String,
        description: String,
        budgetInr: Int,
        endDate: String,
        area: String,
        onSuccess: () -> Unit = {}
    ) {
        if (isCurrentUserBlocked()) {
            _snackbarMessages.tryEmit("Aapka account blocked hai.")
            return
        }
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.updateTaskDetails(
                taskId = task.id,
                title = title,
                description = description,
                budgetInr = budgetInr,
                endDate = endDate,
                area = area,
                isBloodTask = task.category == TarapurConstants.CATEGORY_URGENT_BLOOD
            )
            _isSubmitting.value = false
            result.onSuccess {
                _snackbarMessages.tryEmit("Task details updated successfully!")
                onSuccess()
            }.onFailure { err ->
                _snackbarMessages.tryEmit(err.message ?: "Task update nahi ho paya.")
            }
        }
    }

    fun deleteTask(taskId: String) {
        if (activeTrackingTaskId == taskId) {
            stopLiveLocationTracking(showFeedback = false)
        }
        viewModelScope.launch {
            repository.deleteTask(taskId).onSuccess {
                _snackbarMessages.tryEmit("Task removed.")
            }.onFailure { err ->
                _snackbarMessages.tryEmit(err.message ?: "Unable to delete task.")
            }
        }
    }

    fun acceptHelperApplication(applicationId: String) {
        if (isCurrentUserBlocked()) {
            _snackbarMessages.tryEmit("Aapka account blocked hai.")
            return
        }
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.acceptHelperApplication(applicationId)
            _isSubmitting.value = false
            result.onSuccess {
                _snackbarMessages.tryEmit("Helper accepted! Ab aap dono Live Location Tracking chalu kar sakte hain.")
            }.onFailure { err ->
                _snackbarMessages.tryEmit(err.message ?: "Helper accept nahi ho paya.")
            }
        }
    }

    fun startLiveLocationTracking(
        context: Context,
        application: HelperApplication,
        isCreator: Boolean
    ) {
        if (isGuest || currentUserId.isNullOrBlank()) {
            _snackbarMessages.tryEmit("Live location ke liye login zaroori hai.")
            return
        }
        if (application.status != TarapurConstants.APP_STATUS_ACCEPTED) {
            _snackbarMessages.tryEmit("Sirf ACCEPTED active task par hi live location chalu ho sakti hai.")
            return
        }

        var announcedFirstFix = false
        var announcedWriteError = false
        val started = liveLocationTracker.startTracking(
            context = context,
            intervalMs = 10_000L,
            onLocationUpdate = { lat, lng ->
                viewModelScope.launch {
                    repository.updateApplicationLiveLocation(
                        applicationId = application.id,
                        isCreator = isCreator,
                        lat = lat,
                        lng = lng
                    ).onSuccess {
                        if (!announcedFirstFix) {
                            announcedFirstFix = true
                            _snackbarMessages.tryEmit("लाइव लोकेशन मिल गई और भेज दी गई ✓")
                        }
                    }.onFailure { err ->
                        Log.w(TAG, "Live location write failed for ${application.id}", err)
                        if (err is FirebaseFirestoreException &&
                            err.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
                        ) {
                            stopLiveLocationTracking(showFeedback = false)
                            _snackbarMessages.tryEmit(
                                "लाइव लोकेशन अनुमति नहीं मिली — काम ACCEPTED होना ज़रूरी है।"
                            )
                        } else if (!announcedWriteError) {
                            announcedWriteError = true
                            _snackbarMessages.tryEmit(
                                "GPS भेजने में दिक्कत आई — इंटरनेट जाँचें।"
                            )
                        }
                    }
                }
            },
            onError = { errMsg ->
                _activeTrackingAppId.value = null
                activeTrackingTaskId = null
                _snackbarMessages.tryEmit(errMsg)
            }
        )
        if (started) {
            _activeTrackingAppId.value = application.id
            activeTrackingTaskId = application.taskId
            _snackbarMessages.tryEmit("लाइव लोकेशन चालू! GPS सिग्नल आते ही मैप अपडेट होगा।")
        }
    }

    fun stopLiveLocationTracking(showFeedback: Boolean = true) {
        val wasTracking = _activeTrackingAppId.value != null
        liveLocationTracker.stopTracking()
        _activeTrackingAppId.value = null
        activeTrackingTaskId = null
        if (showFeedback && wasTracking) {
            _snackbarMessages.tryEmit("Live location tracking band kar di gayi hai.")
        }
    }

    fun markApplicationCompleted(applicationId: String) {
        if (_activeTrackingAppId.value == applicationId) {
            stopLiveLocationTracking(showFeedback = false)
        }
        viewModelScope.launch {
            repository.markApplicationCompleted(applicationId).onSuccess {
                _snackbarMessages.tryEmit("Marked help as completed! Live tracking band ho gayi — Shukriya!")
            }.onFailure { err ->
                _snackbarMessages.tryEmit(err.message ?: "Unable to update status.")
            }
        }
    }

    fun withdrawApplication(applicationId: String) {
        if (_activeTrackingAppId.value == applicationId) {
            stopLiveLocationTracking(showFeedback = false)
        }
        viewModelScope.launch {
            repository.withdrawApplication(applicationId).onSuccess {
                _snackbarMessages.tryEmit("Application withdrawn & tracking stopped.")
            }.onFailure { err ->
                _snackbarMessages.tryEmit(err.message ?: "Unable to withdraw application.")
            }
        }
    }

    fun toggleFavoritePortal(portalId: String) {
        val uid = currentUserId ?: return
        val portal = FavoritePortalCatalog.findById(portalId) ?: return
        val profile = (userProfileState.value as? UiState.Success)?.data
        val currentIds = profile?.favoritePortalIds.orEmpty()
        val updatedIds = if (portalId in currentIds) {
            currentIds.filterNot { it == portalId }
        } else {
            (currentIds + portalId).distinct().take(30)
        }
        val wasAdded = portalId !in currentIds
        viewModelScope.launch {
            repository.updateFavoritePortals(
                userId = uid,
                portalIds = updatedIds,
                fallbackDisplayName = profile?.displayName ?: authDisplayName,
                fallbackEmail = profile?.email ?: authEmail
            ).onSuccess {
                val msg = if (wasAdded) {
                    "${portal.title} Favorite Portals me save ho gaya!"
                } else {
                    "${portal.title} favorites se hataya gaya."
                }
                _snackbarMessages.tryEmit(msg)
            }.onFailure { err ->
                _snackbarMessages.tryEmit(err.message ?: "Favorite portal update nahi ho paya.")
            }
        }
    }

    override fun onCleared() {
        liveLocationTracker.stopTracking()
        super.onCleared()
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

    fun ensureAutoLiveUpdatesLoaded(isOnline: Boolean, forceRefresh: Boolean = false) {
        if (_autoLiveUpdatesState.value.isRefreshing && !forceRefresh) return
        if (forceRefresh) {
            autoLiveUpdatesJob?.cancel()
        } else if (autoLiveUpdatesJob?.isActive == true) {
            return
        }

        autoLiveUpdatesJob = viewModelScope.launch(aiExceptionHandler) {
            // Ensure local DataStore cache is checked before deciding whether to call Gemini API
            if (!hasLoadedLocalLiveCache) {
                val saved = liveUpdatesCacheStore?.loadCachedBundle()
                hasLoadedLocalLiveCache = true
                if (saved != null && saved.items.isNotEmpty()) {
                    cachedLiveUpdatesBundle = saved
                    _autoLiveUpdatesState.value = AutoLiveUpdatesUiState(
                        items = saved.items,
                        lastUpdatedLabel = saved.formattedLastUpdatedTime(),
                        fetchedAtMillis = saved.fetchedAtMillis,
                        isRefreshing = false,
                        isFromCache = true,
                        usedLiveGoogleSearch = saved.usedLiveGoogleSearch,
                        isOfflineFallback = !isOnline
                    )
                }
            }

            val existing = cachedLiveUpdatesBundle
            if (!forceRefresh && existing != null && existing.isFresh()) {
                _autoLiveUpdatesState.value = _autoLiveUpdatesState.value.copy(
                    items = existing.items,
                    lastUpdatedLabel = existing.formattedLastUpdatedTime(),
                    fetchedAtMillis = existing.fetchedAtMillis,
                    isRefreshing = false,
                    isFromCache = true,
                    usedLiveGoogleSearch = existing.usedLiveGoogleSearch,
                    isOfflineFallback = !isOnline,
                    statusNote = null
                )
                return@launch
            }

            if (!isOnline) {
                val offlineItems = existing?.items?.takeIf { it.isNotEmpty() }
                    ?: LiveOfficialUpdatesCacheStore.DEFAULT_VERIFIED_FALLBACK_ITEMS
                val label = existing?.formattedLastUpdatedTime() ?: "Offline Official Directory"
                _autoLiveUpdatesState.value = _autoLiveUpdatesState.value.copy(
                    items = offlineItems,
                    lastUpdatedLabel = label,
                    fetchedAtMillis = existing?.fetchedAtMillis ?: 0L,
                    isRefreshing = false,
                    isFromCache = existing != null,
                    isOfflineFallback = true,
                    statusNote = "इंटरनेट उपलब्ध नहीं है — पिछला सेव किया गया अपडेट और आधिकारिक पोर्टल लिंक दिख रहे हैं।"
                )
                if (forceRefresh) {
                    _snackbarMessages.tryEmit("Offline mode: पिछला cached अपडेट व आधिकारिक पोर्टल लिंक उपलब्ध हैं।")
                }
                return@launch
            }

            _autoLiveUpdatesState.value = _autoLiveUpdatesState.value.copy(
                isRefreshing = true,
                isOfflineFallback = false,
                statusNote = null
            )

            val res = tarapurAiAssistantService.fetchAutoLiveOfficialUpdates()
            res.onSuccess { freshBundle ->
                cachedLiveUpdatesBundle = freshBundle
                liveUpdatesCacheStore?.saveBundle(freshBundle)
                _autoLiveUpdatesState.value = AutoLiveUpdatesUiState(
                    items = freshBundle.items,
                    lastUpdatedLabel = freshBundle.formattedLastUpdatedTime(),
                    fetchedAtMillis = freshBundle.fetchedAtMillis,
                    isRefreshing = false,
                    isFromCache = false,
                    usedLiveGoogleSearch = freshBundle.usedLiveGoogleSearch,
                    isOfflineFallback = false,
                    statusNote = if (freshBundle.usedLiveGoogleSearch) {
                        null
                    } else {
                        "Verified Official Portals सक्रिय हैं — ताज़ा Google Search के लिए AI Studio Secrets में GEMINI_API_KEY सेट करें।"
                    }
                )
                if (forceRefresh) {
                    _snackbarMessages.tryEmit(
                        if (freshBundle.usedLiveGoogleSearch) {
                            "ताज़ा आधिकारिक Bihar व Tarapur अपडेट्स Google Search से लोड हो गए!"
                        } else {
                            "सत्यापित आधिकारिक बिहार व तारापुर पोर्टल अपडेट हो गए!"
                        }
                    )
                }
            }.onFailure { err ->
                val fallbackItems = existing?.items?.takeIf { it.isNotEmpty() }
                    ?: LiveOfficialUpdatesCacheStore.DEFAULT_VERIFIED_FALLBACK_ITEMS
                _autoLiveUpdatesState.value = _autoLiveUpdatesState.value.copy(
                    items = fallbackItems,
                    lastUpdatedLabel = existing?.formattedLastUpdatedTime() ?: "Verified Portals",
                    isRefreshing = false,
                    isFromCache = existing != null,
                    isOfflineFallback = true,
                    statusNote = "लाइव सर्च में अस्थायी समस्या आई — सेव किए गए अपडेट व आधिकारिक पोर्टल नीचे उपलब्ध हैं।"
                )
                if (forceRefresh) {
                    _snackbarMessages.tryEmit(err.message ?: "ताज़ा अपडेट लाने में समस्या आई — सेव अपडेट दिख रहे हैं।")
                }
            }
        }
    }

    fun searchLatestBiharUpdatesWithGoogleGrounding(query: String) {
        val cleaned = query.trim()
        if (cleaned.length < 3) return
        liveBiharSearchJob?.cancel()
        liveBiharSearchJob = viewModelScope.launch(aiExceptionHandler) {
            _liveBiharSearchState.value = LiveBiharSearchUiState.Loading
            try {
                val res = tarapurAiAssistantService.searchLatestBiharUpdates(cleaned)
                res.onSuccess { liveResult ->
                    _liveBiharSearchState.value = LiveBiharSearchUiState.Success(liveResult)
                }.onFailure { err ->
                    _liveBiharSearchState.value = LiveBiharSearchUiState.Error(
                        err.message ?: "ताज़ा बिहार अपडेट खोजने में समस्या आई। कृपया दोबारा प्रयास करें।"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                Log.e(TAG, "Live Bihar Search grounding error", t)
                _liveBiharSearchState.value = LiveBiharSearchUiState.Error(
                    "ताज़ा अपडेट खोजने में अस्थायी समस्या आई। कृपया दोबारा कोशिश करें।"
                )
            }
        }
    }

    fun resetLiveBiharSearch() {
        liveBiharSearchJob?.cancel()
        _liveBiharSearchState.value = LiveBiharSearchUiState.Idle
    }

    fun selectTarapurSarkariTopic(topic: SarkariUpdateTopic) {
        _tarapurSarkariUpdatesState.value = _tarapurSarkariUpdatesState.value.copy(selectedTopic = topic)
    }

    fun ensureTarapurSarkariUpdatesLoaded(isOnline: Boolean, forceRefresh: Boolean = false) {
        if (_tarapurSarkariUpdatesState.value.isRefreshing && !forceRefresh) return
        if (forceRefresh) {
            tarapurSarkariUpdatesJob?.cancel()
        } else if (tarapurSarkariUpdatesJob?.isActive == true) {
            return
        }

        tarapurSarkariUpdatesJob = viewModelScope.launch(aiExceptionHandler) {
            if (!hasLoadedTarapurSarkariCache) {
                val saved = tarapurSarkariUpdatesCacheStore?.loadCachedBundle()
                hasLoadedTarapurSarkariCache = true
                if (saved != null && saved.items.isNotEmpty()) {
                    cachedTarapurSarkariBundle = saved
                    _tarapurSarkariUpdatesState.value = _tarapurSarkariUpdatesState.value.copy(
                        items = saved.items,
                        lastUpdatedLabel = saved.formattedLastUpdatedTime(),
                        fetchedAtMillis = saved.fetchedAtMillis,
                        isRefreshing = false,
                        isFromCache = true,
                        usedLiveGoogleSearch = saved.usedLiveGoogleSearch,
                        isOfflineFallback = !isOnline
                    )
                }
            }

            val existing = cachedTarapurSarkariBundle
            if (!forceRefresh && existing != null && existing.isFresh()) {
                _tarapurSarkariUpdatesState.value = _tarapurSarkariUpdatesState.value.copy(
                    items = existing.items,
                    lastUpdatedLabel = existing.formattedLastUpdatedTime(),
                    fetchedAtMillis = existing.fetchedAtMillis,
                    isRefreshing = false,
                    isFromCache = true,
                    usedLiveGoogleSearch = existing.usedLiveGoogleSearch,
                    isOfflineFallback = !isOnline,
                    statusNote = null
                )
                return@launch
            }

            if (!isOnline) {
                val offlineItems = existing?.items?.takeIf { it.isNotEmpty() }
                    ?: TarapurSarkariUpdatesCacheStore.DEFAULT_TARAPUR_GOV_NIC_ITEMS
                _tarapurSarkariUpdatesState.value = _tarapurSarkariUpdatesState.value.copy(
                    items = offlineItems,
                    lastUpdatedLabel = existing?.formattedLastUpdatedTime() ?: "Offline .gov.in / .nic.in",
                    fetchedAtMillis = existing?.fetchedAtMillis ?: 0L,
                    isRefreshing = false,
                    isFromCache = existing != null,
                    isOfflineFallback = true,
                    statusNote = "इंटरनेट उपलब्ध नहीं है — सेव किए गए तारापुर सरकारी अपडेट्स व .gov.in / .nic.in पोर्टल नीचे उपलब्ध हैं।"
                )
                if (forceRefresh) {
                    _snackbarMessages.tryEmit("Offline mode: सेव किए गए .gov.in / .nic.in अपडेट्स दिख रहे हैं।")
                }
                return@launch
            }

            _tarapurSarkariUpdatesState.value = _tarapurSarkariUpdatesState.value.copy(
                isRefreshing = true,
                isOfflineFallback = false,
                statusNote = null
            )

            val res = tarapurAiAssistantService.fetchTarapurSarkariUpdates()
            res.onSuccess { freshBundle ->
                cachedTarapurSarkariBundle = freshBundle
                tarapurSarkariUpdatesCacheStore?.saveBundle(freshBundle)
                _tarapurSarkariUpdatesState.value = _tarapurSarkariUpdatesState.value.copy(
                    items = freshBundle.items,
                    lastUpdatedLabel = freshBundle.formattedLastUpdatedTime(),
                    fetchedAtMillis = freshBundle.fetchedAtMillis,
                    isRefreshing = false,
                    isFromCache = false,
                    usedLiveGoogleSearch = freshBundle.usedLiveGoogleSearch,
                    isOfflineFallback = false,
                    statusNote = if (freshBundle.usedLiveGoogleSearch) {
                        null
                    } else {
                        "Verified .gov.in & .nic.in पोर्टल सक्रिय हैं — लाइव Google Search Grounding के लिए GEMINI_API_KEY कॉन्फ़िगर करें।"
                    }
                )
                if (forceRefresh) {
                    _snackbarMessages.tryEmit(
                        if (freshBundle.usedLiveGoogleSearch) {
                            "तारापुर के ताज़ा .gov.in व .nic.in सरकारी अपडेट्स लोड हो गए!"
                        } else {
                            "सत्यापित .gov.in व .nic.in तारापुर सरकारी पोर्टल अपडेट हो गए!"
                        }
                    )
                }
            }.onFailure { err ->
                val fallbackItems = existing?.items?.takeIf { it.isNotEmpty() }
                    ?: TarapurSarkariUpdatesCacheStore.DEFAULT_TARAPUR_GOV_NIC_ITEMS
                _tarapurSarkariUpdatesState.value = _tarapurSarkariUpdatesState.value.copy(
                    items = fallbackItems,
                    lastUpdatedLabel = existing?.formattedLastUpdatedTime() ?: "Verified .gov.in / .nic.in",
                    isRefreshing = false,
                    isFromCache = existing != null,
                    isOfflineFallback = true,
                    statusNote = "लाइव सर्च में अस्थायी समस्या आई — सत्यापित .gov.in व .nic.in अपडेट्स नीचे उपलब्ध हैं।"
                )
                if (forceRefresh) {
                    _snackbarMessages.tryEmit(err.message ?: "ताज़ा सरकारी अपडेट लाने में समस्या आई।")
                }
            }
        }
    }

    fun searchTarapurSarkariUpdates(query: String) {
        val cleaned = query.trim()
        if (cleaned.length < 3) return
        tarapurSarkariSearchJob?.cancel()
        tarapurSarkariSearchJob = viewModelScope.launch(aiExceptionHandler) {
            _tarapurSarkariUpdatesState.value = _tarapurSarkariUpdatesState.value.copy(
                customSearchState = LiveBiharSearchUiState.Loading
            )
            try {
                val res = tarapurAiAssistantService.searchTarapurSarkariNewsAndYojana(cleaned)
                res.onSuccess { liveResult ->
                    _tarapurSarkariUpdatesState.value = _tarapurSarkariUpdatesState.value.copy(
                        customSearchState = LiveBiharSearchUiState.Success(liveResult)
                    )
                }.onFailure { err ->
                    _tarapurSarkariUpdatesState.value = _tarapurSarkariUpdatesState.value.copy(
                        customSearchState = LiveBiharSearchUiState.Error(
                            err.message ?: "तारापुर सरकारी अपडेट खोजने में समस्या आई।"
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                Log.e(TAG, "Tarapur Sarkari Updates search error", t)
                _tarapurSarkariUpdatesState.value = _tarapurSarkariUpdatesState.value.copy(
                    customSearchState = LiveBiharSearchUiState.Error(
                        "सरकारी अपडेट खोजने में अस्थायी समस्या आई। कृपया दोबारा प्रयास करें।"
                    )
                )
            }
        }
    }

    fun clearTarapurSarkariSearch() {
        tarapurSarkariSearchJob?.cancel()
        _tarapurSarkariUpdatesState.value = _tarapurSarkariUpdatesState.value.copy(
            customSearchState = LiveBiharSearchUiState.Idle
        )
    }

    fun askTarapurAiAssistant(query: String, forceRefresh: Boolean = false) {
        val cleaned = query.trim()
        if (cleaned.length < 3) return
        val profile = (userProfileState.value as? UiState.Success)?.data
        val safeName = profile?.kycFullName?.takeIf { it.isNotBlank() }
            ?: profile?.displayName?.takeIf { it.isNotBlank() }
            ?: authDisplayName
        val safeMobile = profile?.whatsappNumber ?: ""
        val safeWard = profile?.preferredArea?.takeIf { it.isNotBlank() }
            ?: TarapurConstants.AREAS.first()

        aiAssistantJob?.cancel()
        aiAssistantJob = viewModelScope.launch(aiExceptionHandler) {
            try {
                // 1. Check local Room cache first for instant zero-network results
                if (!forceRefresh && aiQueryCacheRepository != null) {
                    val cached = runCatching {
                        aiQueryCacheRepository.findCachedAnswer(cleaned)
                    }.getOrNull()
                    if (cached != null) {
                        _aiAssistantState.value = AiAssistantUiState.Success(cached)
                        return@launch
                    }
                }

                // 2. Fetch fresh AI response (with verified local Tarapur knowledge fallback on API failure)
                _aiAssistantState.value = AiAssistantUiState.Loading
                val result = tarapurAiAssistantService.askAssistant(
                    query = cleaned,
                    applicantName = safeName,
                    mobileNumber = safeMobile,
                    wardOrVillage = safeWard
                )
                result.onSuccess { assistantResult ->
                    if (aiQueryCacheRepository != null) {
                        runCatching { aiQueryCacheRepository.saveAnswer(assistantResult) }
                    }
                    _aiAssistantState.value = AiAssistantUiState.Success(assistantResult)
                }.onFailure { err ->
                    if (err is CancellationException && err !is TimeoutCancellationException) throw err
                    _aiAssistantState.value = AiAssistantUiState.Error(
                        err.message ?: "AI सहायक अभी जवाब नहीं दे सका। कृपया दोबारा प्रयास करें।"
                    )
                }
            } catch (e: CancellationException) {
                if (e is TimeoutCancellationException) {
                    _aiAssistantState.value = AiAssistantUiState.Error(
                        "AI जवाब में समय लग गया। कृपया दोबारा प्रयास करें।"
                    )
                } else {
                    throw e
                }
            } catch (t: Throwable) {
                Log.e(TAG, "AI assistant search safely recovered from error", t)
                _aiAssistantState.value = AiAssistantUiState.Error(
                    t.message ?: "AI सहायक में तकनीकी समस्या आई। कृपया दोबारा प्रयास करें।"
                )
            }
        }
    }

    fun resetAiAssistantState() {
        aiAssistantJob?.cancel()
        aiAssistantJob = null
        _aiAssistantState.value = AiAssistantUiState.Idle
    }

    fun deleteRecentSearch(normalizedQuery: String) {
        if (aiQueryCacheRepository == null) return
        viewModelScope.launch {
            runCatching { aiQueryCacheRepository.deleteSearch(normalizedQuery) }
        }
    }

    fun clearAllRecentSearches() {
        if (aiQueryCacheRepository == null) return
        viewModelScope.launch {
            runCatching { aiQueryCacheRepository.clearCache() }
            _snackbarMessages.tryEmit("Recent AI searches cleared")
        }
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
                verificationMethod = verificationMethod,
                fallbackDisplayName = authDisplayName,
                fallbackEmail = authEmail
            ).onSuccess {
                if (!feedbackMessage.isNullOrBlank()) {
                    _snackbarMessages.tryEmit(feedbackMessage)
                }
            }.onFailure { err ->
                val msg = if (err is FirebaseFirestoreException &&
                    err.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
                ) {
                    "अनुमति नहीं मिली — कृपया दोबारा लॉगिन करें।"
                } else {
                    err.message ?: "वेरिफ़िकेशन स्टेटस सेव नहीं हो सका।"
                }
                _snackbarMessages.tryEmit(msg)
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
                _snackbarMessages.tryEmit("KYC जानकारी सेव हो गई! Admin जाँच के बाद आपका Verified बैज चालू होगा।")
                onSuccess()
            }.onFailure { err ->
                val msg = if (err is FirebaseFirestoreException &&
                    err.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
                ) {
                    "KYC सेव करने की अनुमति नहीं मिली — कृपया सही जानकारी भरें या दोबारा लॉगिन करें।"
                } else {
                    err.message ?: "KYC जानकारी सेव नहीं हो सकी। दोबारा कोशिश करें।"
                }
                _snackbarMessages.tryEmit(msg)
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
