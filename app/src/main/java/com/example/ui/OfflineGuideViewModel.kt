package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.offline.OfflineContactEntity
import com.example.data.offline.OfflineGlossaryEntity
import com.example.data.offline.OfflineGuideRepository
import com.example.data.offline.OfflineLandStepEntity
import com.example.util.NetworkStatusMonitor
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class OfflineGuideSection(val label: String) {
    ALL("All"),
    CONTACTS("Contacts"),
    GLOSSARY("Land Glossary"),
    PINNED("Saved / Pinned")
}

data class OfflineGuideUiState(
    val isLoading: Boolean = true,
    val isOnline: Boolean = true,
    val isSyncing: Boolean = false,
    val searchQuery: String = "",
    val selectedSection: OfflineGuideSection = OfflineGuideSection.ALL,
    val allContactsCount: Int = 0,
    val allGlossaryCount: Int = 0,
    val allStepsCount: Int = 0,
    val pinnedTotalCount: Int = 0,
    val filteredContacts: List<OfflineContactEntity> = emptyList(),
    val filteredGlossary: List<OfflineGlossaryEntity> = emptyList(),
    val landSteps: List<OfflineLandStepEntity> = emptyList(),
    val lastSavedMillis: Long? = null
)

class OfflineGuideViewModel(
    private val repository: OfflineGuideRepository,
    networkStatusMonitor: NetworkStatusMonitor
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedSection = MutableStateFlow(OfflineGuideSection.ALL)
    private val _isSyncing = MutableStateFlow(false)
    private val _isInitialized = MutableStateFlow(false)

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    val isOnline: StateFlow<Boolean> = networkStatusMonitor.observeIsOnline()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = true
        )

    private val filterInputs = combine(
        _searchQuery,
        _selectedSection,
        _isSyncing,
        _isInitialized,
        isOnline
    ) { query, section, syncing, initialized, online ->
        FilterBundle(query, section, syncing, initialized, online)
    }

    private val localData = combine(
        repository.contacts,
        repository.glossaryTerms,
        repository.landSteps,
        repository.lastSavedTimestamp
    ) { contacts, glossary, steps, lastSaved ->
        LocalDataBundle(contacts, glossary, steps, lastSaved)
    }

    val uiState: StateFlow<OfflineGuideUiState> = combine(localData, filterInputs) { data, filters ->
        val q = filters.query.trim().lowercase()

        val searchedContacts = if (q.isEmpty()) {
            data.contacts
        } else {
            data.contacts.filter { c ->
                c.title.lowercase().contains(q) ||
                    c.subtitle.lowercase().contains(q) ||
                    c.officeAddress.lowercase().contains(q) ||
                    c.phonesCsv.lowercase().contains(q) ||
                    c.email.lowercase().contains(q) ||
                    c.notes.lowercase().contains(q) ||
                    c.category.lowercase().contains(q)
            }
        }

        val searchedGlossary = if (q.isEmpty()) {
            data.glossary
        } else {
            data.glossary.filter { g ->
                g.hindiTitle.lowercase().contains(q) ||
                    g.englishSubtitle.lowercase().contains(q) ||
                    g.hindiMeaning.lowercase().contains(q)
            }
        }

        val visibleContacts = when (filters.section) {
            OfflineGuideSection.ALL, OfflineGuideSection.CONTACTS -> searchedContacts
            OfflineGuideSection.GLOSSARY -> emptyList()
            OfflineGuideSection.PINNED -> searchedContacts.filter { it.isPinned }
        }

        val visibleGlossary = when (filters.section) {
            OfflineGuideSection.ALL, OfflineGuideSection.GLOSSARY -> searchedGlossary
            OfflineGuideSection.CONTACTS -> emptyList()
            OfflineGuideSection.PINNED -> searchedGlossary.filter { it.isBookmarked }
        }

        val pinnedCount = data.contacts.count { it.isPinned } + data.glossary.count { it.isBookmarked }

        OfflineGuideUiState(
            isLoading = !filters.initialized && data.contacts.isEmpty(),
            isOnline = filters.online,
            isSyncing = filters.syncing,
            searchQuery = filters.query,
            selectedSection = filters.section,
            allContactsCount = data.contacts.size,
            allGlossaryCount = data.glossary.size,
            allStepsCount = data.steps.size,
            pinnedTotalCount = pinnedCount,
            filteredContacts = visibleContacts,
            filteredGlossary = visibleGlossary,
            landSteps = data.steps,
            lastSavedMillis = data.lastSaved
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = OfflineGuideUiState()
    )

    init {
        viewModelScope.launch {
            runCatching {
                repository.ensureSeededIfEmpty()
            }.onFailure { err ->
                Log.e(TAG, "Failed to seed local offline guide", err)
            }
            _isInitialized.value = true
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectSection(section: OfflineGuideSection) {
        _selectedSection.value = section
    }

    fun refreshOfflineCopy() {
        if (_isSyncing.value) return
        viewModelScope.launch {
            _isSyncing.value = true
            runCatching {
                repository.saveOrRefreshAllLocalData()
            }.onSuccess {
                _messages.tryEmit("Offline Guide saved locally on device! Ready without internet.")
            }.onFailure { err ->
                Log.e(TAG, "Failed to refresh local offline guide", err)
                _messages.tryEmit("Could not refresh local copy. Existing saved data is still available.")
            }
            _isSyncing.value = false
        }
    }

    fun togglePinContact(contactId: String, currentlyPinned: Boolean) {
        viewModelScope.launch {
            runCatching {
                repository.togglePinContact(contactId, currentlyPinned)
            }.onFailure { err ->
                Log.e(TAG, "Failed to toggle pin for contact $contactId", err)
            }
        }
    }

    fun toggleBookmarkGlossary(termId: String, currentlyBookmarked: Boolean) {
        viewModelScope.launch {
            runCatching {
                repository.toggleBookmarkGlossary(termId, currentlyBookmarked)
            }.onFailure { err ->
                Log.e(TAG, "Failed to toggle bookmark for glossary $termId", err)
            }
        }
    }

    private data class FilterBundle(
        val query: String,
        val section: OfflineGuideSection,
        val syncing: Boolean,
        val initialized: Boolean,
        val online: Boolean
    )

    private data class LocalDataBundle(
        val contacts: List<OfflineContactEntity>,
        val glossary: List<OfflineGlossaryEntity>,
        val steps: List<OfflineLandStepEntity>,
        val lastSaved: Long?
    )

    private companion object {
        const val TAG = "OfflineGuideVM"
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
