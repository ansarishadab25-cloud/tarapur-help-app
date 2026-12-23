package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.offline.OfflineContactEntity
import com.example.data.offline.OfflineGlossaryEntity
import com.example.data.offline.OfflineGuideRepository
import com.example.data.offline.OfflineLandStepEntity
import com.example.ui.OfflineGuideSection
import com.example.ui.OfflineGuideUiState
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestCardDark
import com.example.ui.theme.ForestElevated
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import com.example.util.ExternalIntentHelper
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Full-screen standalone Offline Guide accessible even from AuthScreen when the user
 * has no internet connection and needs Tarapur contacts or Hindi Land Glossary immediately.
 */
@Composable
fun OfflineGuideStandaloneScreen(
    state: OfflineGuideUiState,
    messages: SharedFlow<String>,
    onSearchChange: (String) -> Unit,
    onSelectSection: (OfflineGuideSection) -> Unit,
    onRefreshOfflineCopy: () -> Unit,
    onTogglePinContact: (String, Boolean) -> Unit,
    onToggleBookmarkGlossary: (String, Boolean) -> Unit,
    onBack: () -> Unit
) {
    val colors = LocalTarapurColors.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    BackHandler(onBack = onBack)

    LaunchedEffect(messages) {
        messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    com.example.ui.components.TarapurAmbientBackground(modifier = Modifier.fillMaxSize()) {
    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(androidx.compose.ui.graphics.Color.Transparent)
                .padding(bottom = innerPadding.calculateBottomPadding()),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize()
            ) {
                // Deep Forest Green Standalone Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                        .background(DeepForestGreen)
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("offline_standalone_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Go back",
                            tint = BrightLimeGreen
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Tarapur Offline Guide",
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Saved Locally • Works Without Internet (PIN 813221)",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrightLimeGreen
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        OfflineGuideTabContent(
                            state = state,
                            onSearchChange = onSearchChange,
                            onSelectSection = onSelectSection,
                            onRefreshOfflineCopy = onRefreshOfflineCopy,
                            onTogglePinContact = onTogglePinContact,
                            onToggleBookmarkGlossary = onToggleBookmarkGlossary,
                            onShowMessage = { msg ->
                                scope.launch {
                                    snackbarHostState.showSnackbar(msg)
                                }
                            }
                        )
                    }
                    item {
                        Spacer(Modifier.navigationBarsPadding().height(12.dp))
                    }
                }
            }
        }
    }
    }
}

/**
 * Reusable Offline Guide section embedded inside Sarkari Seva ("Offline Guide" tab)
 * and inside OfflineGuideStandaloneScreen. All records are served directly from Room SQLite.
 */
@Composable
fun OfflineGuideTabContent(
    state: OfflineGuideUiState,
    onSearchChange: (String) -> Unit,
    onSelectSection: (OfflineGuideSection) -> Unit,
    onRefreshOfflineCopy: () -> Unit,
    onTogglePinContact: (String, Boolean) -> Unit,
    onToggleBookmarkGlossary: (String, Boolean) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val colors = LocalTarapurColors.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("offline_guide_root"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Offline Storage Readiness & Live Network Status Card
        OfflineStatusHeroCard(
            state = state,
            onRefreshOfflineCopy = onRefreshOfflineCopy
        )

        // 2. Instant Local Search Bar
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Search contacts, phone, CO, SDM, या जमाबंदी / दाखिल-खारिज...") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "Search offline guide",
                    tint = colors.headingAccent
                )
            },
            trailingIcon = {
                if (state.searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { onSearchChange("") },
                        modifier = Modifier.testTag("offline_search_clear")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Clear search",
                            tint = colors.inkSecondary
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("offline_search_input")
        )

        // 3. Section Filter Pills (All / Contacts / Land Glossary / Saved & Pinned)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OfflineGuideSection.entries.forEach { section ->
                val selected = state.selectedSection == section
                val badgeCount = when (section) {
                    OfflineGuideSection.ALL -> state.allContactsCount + state.allGlossaryCount
                    OfflineGuideSection.CONTACTS -> state.allContactsCount
                    OfflineGuideSection.GLOSSARY -> state.allGlossaryCount
                    OfflineGuideSection.PINNED -> state.pinnedTotalCount
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) colors.primaryActionBg else colors.cardSurface)
                        .border(
                            width = 1.dp,
                            color = if (selected) colors.primaryActionBg else colors.cardBorder,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { onSelectSection(section) }
                        .padding(horizontal = 13.dp, vertical = 10.dp)
                        .testTag("offline_section_${section.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${section.label} ($badgeCount)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) colors.primaryActionFg else colors.inkPrimary
                    )
                }
            }
        }

        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = colors.headingAccent)
            }
            return@Column
        }

        // Empty state for Pinned or Search
        if (state.filteredContacts.isEmpty() && state.filteredGlossary.isEmpty()) {
            Surface(
                color = colors.cardSurface,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.cardBorder, RoundedCornerShape(18.dp))
                    .testTag("offline_empty_state")
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = if (state.selectedSection == OfflineGuideSection.PINNED) {
                            Icons.Outlined.PushPin
                        } else {
                            Icons.Filled.Search
                        },
                        contentDescription = "No matching items",
                        tint = colors.headingAccent,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (state.selectedSection == OfflineGuideSection.PINNED) {
                            "No pinned contacts or bookmarked terms yet"
                        } else {
                            "No offline results matched \"${state.searchQuery}\""
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.inkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (state.selectedSection == OfflineGuideSection.PINNED) {
                            "Tap the Pin icon on any officer contact or Bookmark on any land term to keep it at the top."
                        } else {
                            "Try searching for Tarapur, CO, SDM, 112, जमाबंदी, or दाखिल-खारिज."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkSecondary
                    )
                }
            }
            return@Column
        }

        // 4. Essential Tarapur & Munger Contacts (Locally Stored in Room)
        if (state.filteredContacts.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Essential Contacts (Saved Locally)",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "${state.filteredContacts.size} offices",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkSecondary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.filteredContacts.forEach { contact ->
                    OfflineContactCard(
                        contact = contact,
                        onDial = { phone -> ExternalIntentHelper.dialHelpline(context, phone) },
                        onCopy = { label, value ->
                            if (com.example.ui.security.tryCopyOrNotifyBlocked(context, onShowMessage)) {
                                clipboard.setText(AnnotatedString(value))
                                onShowMessage("$label copied: $value")
                            }
                        },
                        onTogglePin = { onTogglePinContact(contact.id, contact.isPinned) }
                    )
                }
            }
        }

        // 5. Offline Hindi Land Glossary (Locally Stored in Room)
        if (state.filteredGlossary.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.MenuBook,
                        contentDescription = "Offline Land Glossary",
                        tint = colors.headingAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "जमीन के शब्दों का सरल मतलब (Offline)",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.filteredGlossary.forEachIndexed { idx, term ->
                    OfflineGlossaryCard(
                        index = idx + 1,
                        term = term,
                        onToggleBookmark = { onToggleBookmarkGlossary(term.id, term.isBookmarked) },
                        onCopyTerm = {
                            if (com.example.ui.security.tryCopyOrNotifyBlocked(context, onShowMessage)) {
                                val copiedText = "${term.hindiTitle} (${term.englishSubtitle}): ${term.hindiMeaning}"
                                clipboard.setText(AnnotatedString(copiedText))
                                onShowMessage("${term.hindiTitle} copied to clipboard!")
                            }
                        }
                    )
                }
            }
        }

        // 6. Offline 4-Step Land Process Quick Reference
        if (state.landSteps.isNotEmpty() &&
            (state.selectedSection == OfflineGuideSection.ALL || state.selectedSection == OfflineGuideSection.GLOSSARY) &&
            state.searchQuery.isBlank()
        ) {
            Spacer(Modifier.height(4.dp))
            OfflineLandStepsCard(steps = state.landSteps)
        }
    }
}

@Composable
private fun OfflineStatusHeroCard(
    state: OfflineGuideUiState,
    onRefreshOfflineCopy: () -> Unit
) {
    val colors = LocalTarapurColors.current
    val formattedTime = remember(state.lastSavedMillis) {
        state.lastSavedMillis?.let { millis ->
            SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(millis))
        } ?: "Saving locally..."
    }

    Surface(
        color = DeepForestGreen,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (colors.isDark) {
                    Modifier.border(1.dp, colors.cardBorder, RoundedCornerShape(22.dp))
                } else {
                    Modifier
                }
            )
            .testTag("offline_status_hero_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = if (state.isOnline) BrightLimeGreen else colors.warningBg,
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (state.isOnline) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                            contentDescription = if (state.isOnline) "Online and saved locally" else "Offline mode active",
                            tint = if (state.isOnline) DeepForestGreen else colors.warningFg,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (state.isOnline) {
                                "Saved Locally • Works Offline"
                            } else {
                                "Offline Mode • Local Storage Active"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.isOnline) DeepForestGreen else colors.warningFg,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Tarapur Offline Citizen Guide",
                style = MaterialTheme.typography.titleLarge,
                color = PureWhite,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "All essential Tarapur/Munger officer numbers, emergency helplines, and the Hindi Land Glossary are saved directly on your phone (Room SQLite) for weak or zero-network areas.",
                style = MaterialTheme.typography.bodySmall,
                color = PureWhite.copy(alpha = 0.85f)
            )

            Spacer(Modifier.height(12.dp))

            // Saved Metrics Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OfflineMetricChip(
                    value = "${state.allContactsCount}",
                    label = "Contacts",
                    modifier = Modifier.weight(1f)
                )
                OfflineMetricChip(
                    value = "${state.allGlossaryCount}",
                    label = "Land Terms",
                    modifier = Modifier.weight(1f)
                )
                OfflineMetricChip(
                    value = "${state.allStepsCount}",
                    label = "Land Steps",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.DownloadDone,
                        contentDescription = "Local backup timestamp",
                        tint = BrightLimeGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Saved: $formattedTime",
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite.copy(alpha = 0.78f)
                    )
                }

                Spacer(Modifier.width(8.dp))

                Button(
                    onClick = onRefreshOfflineCopy,
                    enabled = !state.isSyncing,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrightLimeGreen,
                        contentColor = DeepForestGreen
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("offline_refresh_save_button")
                ) {
                    if (state.isSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = DeepForestGreen,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Saving...",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Sync,
                            contentDescription = "Save or refresh offline copy",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Save / Refresh",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OfflineMetricChip(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ForestCardDark,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.border(1.dp, ForestElevated, RoundedCornerShape(12.dp))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = BrightLimeGreen,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = PureWhite.copy(alpha = 0.8f)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OfflineContactCard(
    contact: OfflineContactEntity,
    onDial: (String) -> Unit,
    onCopy: (String, String) -> Unit,
    onTogglePin: () -> Unit
) {
    val colors = LocalTarapurColors.current
    val categoryLabel = when (contact.category) {
        OfflineGuideRepository.CATEGORY_CIVIC -> "Nagar / Civic"
        OfflineGuideRepository.CATEGORY_LAND -> "Jameen / Land"
        OfflineGuideRepository.CATEGORY_BLOCK -> "Block / RTPS"
        OfflineGuideRepository.CATEGORY_ESCALATION -> "SDM / PGRO / DM"
        else -> "Helpline"
    }

    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (contact.isPinned) 1.5.dp else 1.dp,
                color = if (contact.isPinned) colors.limeTintBorder else colors.cardBorder,
                shape = RoundedCornerShape(20.dp)
            )
            .testTag("offline_contact_${contact.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = colors.limeTintBg,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.border(1.dp, colors.limeTintBorder, RoundedCornerShape(50))
                    ) {
                        Text(
                            text = if (contact.isPinned) "$categoryLabel • Pinned" else categoryLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.limeTintFg,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = contact.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.inkPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    if (contact.subtitle.isNotBlank()) {
                        Text(
                            text = contact.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkSecondary
                        )
                    }
                }

                IconButton(
                    onClick = onTogglePin,
                    modifier = Modifier.testTag("offline_pin_contact_${contact.id}")
                ) {
                    Icon(
                        imageVector = if (contact.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                        contentDescription = if (contact.isPinned) "Unpin contact" else "Pin contact to top",
                        tint = if (contact.isPinned) colors.headingAccent else colors.inkSecondary
                    )
                }
            }

            if (contact.officeAddress.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = "Office address",
                        tint = colors.headingAccent,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(15.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = contact.officeAddress,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkPrimary
                    )
                }
            }

            if (contact.officeHours.isNotBlank()) {
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = "Office hours",
                        tint = colors.inkSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = contact.officeHours,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkSecondary
                    )
                }
            }

            if (contact.notes.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = contact.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkSecondary
                )
            }

            Spacer(Modifier.height(10.dp))

            // Offline-ready actions: One-tap Dial (no internet needed) & Copy Email/Phone
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                contact.phoneList.forEach { phone ->
                    Button(
                        onClick = { onDial(phone) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primaryActionBg,
                            contentColor = colors.primaryActionFg
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("offline_call_${contact.id}_$phone")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Call,
                            contentDescription = "Call $phone",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Call $phone",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (contact.email.isNotBlank()) {
                    OutlinedButton(
                        onClick = { onCopy("Email", contact.email) },
                        border = BorderStroke(1.dp, colors.cardBorder),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("offline_copy_email_${contact.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Copy email",
                            tint = colors.headingAccent,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = contact.email,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.headingAccent,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OfflineGlossaryCard(
    index: Int,
    term: OfflineGlossaryEntity,
    onToggleBookmark: () -> Unit,
    onCopyTerm: () -> Unit
) {
    val colors = LocalTarapurColors.current

    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (term.isBookmarked) 1.5.dp else 1.dp,
                color = if (term.isBookmarked) colors.limeTintBorder else colors.cardBorder,
                shape = RoundedCornerShape(18.dp)
            )
            .testTag("offline_glossary_${term.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = colors.primaryActionBg,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "$index",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primaryActionFg,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = term.hindiTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.headingAccent,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = term.englishSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkSecondary
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onCopyTerm,
                        modifier = Modifier.testTag("offline_copy_glossary_${term.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Copy ${term.hindiTitle}",
                            tint = colors.inkSecondary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.testTag("offline_bookmark_glossary_${term.id}")
                    ) {
                        Icon(
                            imageVector = if (term.isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = if (term.isBookmarked) "Remove bookmark" else "Bookmark term",
                            tint = if (term.isBookmarked) colors.headingAccent else colors.inkSecondary
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = term.hindiMeaning,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkPrimary
            )
        }
    }
}

@Composable
private fun OfflineLandStepsCard(
    steps: List<OfflineLandStepEntity>
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = DeepForestGreen,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (colors.isDark) {
                    Modifier.border(1.dp, colors.cardBorder, RoundedCornerShape(22.dp))
                } else {
                    Modifier
                }
            )
            .testTag("offline_land_steps_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(BrightLimeGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Route,
                        contentDescription = "Offline land steps",
                        tint = DeepForestGreen,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = "जमीन जांच से रसीद तक का सही क्रम",
                        style = MaterialTheme.typography.titleSmall,
                        color = PureWhite,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Saved Locally • Quick Offline Checklist",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrightLimeGreen
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                steps.forEach { step ->
                    Surface(
                        color = ForestCardDark,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BrightLimeGreen.copy(alpha = 0.22f), RoundedCornerShape(14.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(11.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(BrightLimeGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${step.stepNumber}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = DeepForestGreen,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = step.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = BrightLimeGreen,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = step.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PureWhite.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
