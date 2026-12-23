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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.BiharNoticeAlert
import com.example.data.TarapurConstants
import com.example.ui.AdminViewModel
import com.example.ui.components.WardPickerBottomSheet
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestCardDark
import com.example.ui.theme.ForestElevated
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite

@Composable
fun AdminDashboardScreen(
    adminViewModel: AdminViewModel,
    adminEmail: String,
    onBack: () -> Unit
) {
    val colors = LocalTarapurColors.current
    val state by adminViewModel.uiState.collectAsStateWithLifecycle()
    val selectedTab by adminViewModel.selectedTab.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showWardFilterSheet by remember { mutableStateOf(false) }
    var showNoticeEditor by remember { mutableStateOf(false) }
    var editingNotice by remember { mutableStateOf<BiharNoticeAlert?>(null) }

    BackHandler {
        when {
            showNoticeEditor -> {
                showNoticeEditor = false
                editingNotice = null
            }
            showWardFilterSheet -> {
                showWardFilterSheet = false
            }
            selectedTab != 0 -> {
                adminViewModel.selectTab(0)
            }
            else -> onBack()
        }
    }

    LaunchedEffect(adminViewModel) {
        adminViewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    if (showNoticeEditor) {
        AdminBiharNoticeEditorDialog(
            existingNotice = editingNotice,
            isBusy = state.isBusy,
            onDismiss = {
                showNoticeEditor = false
                editingNotice = null
            },
            onSave = { noticeId, title, summary, category, deadlineText, officialUrl, urgent, pinned, active ->
                adminViewModel.saveBiharNotice(
                    noticeId = noticeId,
                    title = title,
                    summary = summary,
                    category = category,
                    deadlineText = deadlineText,
                    officialUrl = officialUrl,
                    urgent = urgent,
                    pinned = pinned,
                    active = active,
                    onSaved = {
                        showNoticeEditor = false
                        editingNotice = null
                    }
                )
            }
        )
    }

    if (showWardFilterSheet) {
        WardPickerBottomSheet(
            selectedWard = state.liveTaskAreaFilter,
            includeAllOption = true,
            allOptionLabel = "All Areas",
            onDismiss = { showWardFilterSheet = false },
            onSelectWard = { area ->
                adminViewModel.updateLiveTaskArea(area)
                showWardFilterSheet = false
            }
        )
    }

    val tabItems = listOf(
        "Pending (${state.pendingTasks.size})",
        "Live (${state.liveTasks.size})",
        "Applications (${state.applications.size})",
        "Shikayatein (${state.complaints.size})",
        "Users (${state.users.size})",
        "Support UPI",
        "Notices (${state.biharNotices.size})"
    )

    com.example.ui.components.TarapurAmbientBackground(modifier = Modifier.fillMaxSize()) {
    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { _ ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(androidx.compose.ui.graphics.Color.Transparent),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
            ) {
                // Admin Deep Forest Green Header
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
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("admin_back_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(ForestElevated),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Exit Admin Dashboard",
                                    tint = BrightLimeGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.AdminPanelSettings,
                                    contentDescription = "Admin Shield",
                                    tint = BrightLimeGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Tarapur Admin Dashboard",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PureWhite,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.testTag("admin_dashboard_title")
                                )
                            }
                            Text(
                                text = "Authorized: $adminEmail",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrightLimeGreen.copy(alpha = 0.9f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // 5 Scrollable Tab Pills
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        tabItems.forEachIndexed { index, label ->
                            val selected = selectedTab == index
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (selected) BrightLimeGreen else ForestCardDark)
                                    .border(
                                        1.dp,
                                        if (selected) BrightLimeGreen else ForestElevated,
                                        RoundedCornerShape(14.dp)
                                    )
                                    .clickable { adminViewModel.selectTab(index) }
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                                    .testTag("admin_tab_$index"),
                                contentAlignment = Alignment.Center
                            ) {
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

                // Body
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Top Summary Stats Strip (5 Metrics)
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AdminSummaryStatChip(
                                icon = Icons.Filled.HourglassTop,
                                count = state.pendingTasks.size,
                                label = "Pending Tasks",
                                highlight = state.pendingTasks.isNotEmpty(),
                                onClick = { adminViewModel.selectTab(0) }
                            )
                            AdminSummaryStatChip(
                                icon = Icons.Filled.Assignment,
                                count = state.liveTasks.size,
                                label = "Live Tasks",
                                highlight = false,
                                onClick = { adminViewModel.selectTab(1) }
                            )
                            AdminSummaryStatChip(
                                icon = Icons.Filled.Handshake,
                                count = state.applications.size,
                                label = "Helper Apps",
                                highlight = false,
                                onClick = { adminViewModel.selectTab(2) }
                            )
                            AdminSummaryStatChip(
                                icon = Icons.Filled.Description,
                                count = state.complaints.size,
                                label = "Shikayatein",
                                highlight = false,
                                onClick = { adminViewModel.selectTab(3) }
                            )
                            AdminSummaryStatChip(
                                icon = Icons.Filled.VerifiedUser,
                                count = state.verifiedHelpersCount,
                                label = "Verified Helpers",
                                highlight = false,
                                onClick = { adminViewModel.selectTab(4) }
                            )
                            AdminSummaryStatChip(
                                icon = Icons.Filled.Campaign,
                                count = state.biharNotices.size,
                                label = "Live Notices",
                                highlight = state.biharNotices.any { it.pinned && it.active },
                                onClick = { adminViewModel.selectTab(6) }
                            )
                        }
                    }

                    if (state.errorMessage != null) {
                        item {
                            Surface(
                                color = colors.errorBg,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, colors.errorFg.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                            ) {
                                Text(
                                    text = state.errorMessage!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.errorFg,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }

                    if (state.isLoading) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = colors.headingAccent)
                            }
                        }
                    } else {
                        when (selectedTab) {
                            // Tab 1: Pending Tasks
                            0 -> {
                                if (state.pendingTasks.isEmpty()) {
                                    item {
                                        AdminEmptyCard(
                                            icon = Icons.Filled.HourglassTop,
                                            title = "Koi Pending Task nahi hai",
                                            subtitle = "Jab koi naya task post karega, woh approval ke liye yahan dikhega."
                                        )
                                    }
                                } else {
                                    items(state.pendingTasks, key = { it.id }) { task ->
                                        AdminPendingTaskCard(
                                            task = task,
                                            isBusy = state.isBusy,
                                            onApprove = { adminViewModel.approveTask(task.id) },
                                            onRejectDelete = { adminViewModel.deleteTask(task.id, rejected = true) }
                                        )
                                    }
                                }
                            }

                            // Tab 2: Live Tasks (Search + Filter + One-Tap Delete)
                            1 -> {
                                item {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            OutlinedTextField(
                                                value = state.liveTaskSearch,
                                                onValueChange = adminViewModel::updateLiveTaskSearch,
                                                placeholder = { Text("Search live Tarapur tasks...") },
                                                leadingIcon = {
                                                    Icon(Icons.Filled.Search, contentDescription = null, tint = colors.headingAccent)
                                                },
                                                trailingIcon = {
                                                    if (state.liveTaskSearch.isNotEmpty()) {
                                                        IconButton(onClick = { adminViewModel.updateLiveTaskSearch("") }) {
                                                            Icon(Icons.Filled.Close, contentDescription = "Clear", tint = colors.inkSecondary)
                                                        }
                                                    }
                                                },
                                                singleLine = true,
                                                shape = RoundedCornerShape(14.dp),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedContainerColor = colors.cardSurface,
                                                    unfocusedContainerColor = colors.cardSurface
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("admin_live_search_input")
                                            )

                                            Surface(
                                                color = if (state.liveTaskAreaFilter != "All Areas") colors.primaryActionBg else colors.cardSurface,
                                                shape = RoundedCornerShape(14.dp),
                                                modifier = Modifier
                                                    .height(54.dp)
                                                    .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .clickable { showWardFilterSheet = true }
                                                    .testTag("admin_live_ward_filter")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.FilterList,
                                                        contentDescription = "Filter ward",
                                                        tint = if (state.liveTaskAreaFilter != "All Areas") colors.primaryActionFg else colors.headingAccent,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Spacer(Modifier.width(4.dp))
                                                    Text(
                                                        text = if (state.liveTaskAreaFilter != "All Areas") {
                                                            TarapurConstants.shortAreaLabel(state.liveTaskAreaFilter)
                                                        } else {
                                                            "Ward"
                                                        },
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = if (state.liveTaskAreaFilter != "All Areas") colors.primaryActionFg else colors.headingAccent,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            (listOf("All") + TarapurConstants.CATEGORIES).forEach { cat ->
                                                val selected = state.liveTaskCategoryFilter == cat
                                                FilterChip(
                                                    selected = selected,
                                                    onClick = { adminViewModel.updateLiveTaskCategory(cat) },
                                                    label = { Text(cat) },
                                                    colors = FilterChipDefaults.filterChipColors(
                                                        selectedContainerColor = colors.primaryActionBg,
                                                        selectedLabelColor = colors.primaryActionFg,
                                                        containerColor = colors.cardSurface,
                                                        labelColor = colors.inkPrimary
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }

                                if (state.filteredLiveTasks.isEmpty()) {
                                    item {
                                        AdminEmptyCard(
                                            icon = Icons.Filled.Assignment,
                                            title = "Koi Live Task nahi mila",
                                            subtitle = "Pending tab se tasks approve karein ya filter reset karein."
                                        )
                                    }
                                } else {
                                    items(state.filteredLiveTasks, key = { it.id }) { task ->
                                        AdminLiveTaskCard(
                                            task = task,
                                            isBusy = state.isBusy,
                                            onDelete = { adminViewModel.deleteTask(task.id, rejected = false) }
                                        )
                                    }
                                }
                            }

                            // Tab 3: Helper Applications
                            2 -> {
                                if (state.applications.isEmpty()) {
                                    item {
                                        AdminEmptyCard(
                                            icon = Icons.Filled.Handshake,
                                            title = "Abhi koi Helper Application nahi hai",
                                            subtitle = "Jab helpers tasks par apply karenge, unki details yahan dikhengi."
                                        )
                                    }
                                } else {
                                    items(state.applications, key = { it.id }) { app ->
                                        AdminApplicationCard(
                                            application = app,
                                            isBusy = state.isBusy,
                                            onDelete = { adminViewModel.deleteApplication(app.id) }
                                        )
                                    }
                                }
                            }

                            // Tab 4: Public Shikayatein
                            3 -> {
                                if (state.complaints.isEmpty()) {
                                    item {
                                        AdminEmptyCard(
                                            icon = Icons.Filled.Description,
                                            title = "Abhi koi Public Shikayat saved nahi hai",
                                            subtitle = "Sarkari Seva se save ki gayi shikayatein yahan dikhengi."
                                        )
                                    }
                                } else {
                                    items(state.complaints, key = { it.id }) { complaint ->
                                        AdminComplaintCard(
                                            complaint = complaint,
                                            isBusy = state.isBusy,
                                            onDelete = { adminViewModel.deleteComplaint(complaint.id) }
                                        )
                                    }
                                }
                            }

                            // Tab 5: Users & KYC
                            4 -> {
                                if (state.users.isEmpty()) {
                                    item {
                                        AdminEmptyCard(
                                            icon = Icons.Filled.People,
                                            title = "Koi registered user abhi nahi hai",
                                            subtitle = "Naye users login ya register karenge to yahan dikhenge."
                                        )
                                    }
                                } else {
                                    items(state.users, key = { it.id.ifBlank { it.userId } }) { user ->
                                        AdminUserCard(
                                            user = user,
                                            isBusy = state.isBusy,
                                            onToggleVerify = { adminViewModel.toggleVerifyHelper(user) },
                                            onToggleBlock = { adminViewModel.toggleBlockUser(user) }
                                        )
                                    }
                                }
                            }

                            // Tab 6: Support UPI Settings
                            5 -> {
                                item {
                                    AdminSupportSettingsCard(
                                        currentSettings = state.supportUpiSettings,
                                        isBusy = state.isBusy,
                                        onSaveSettings = adminViewModel::saveSupportUpiSettings
                                    )
                                }
                            }

                            // Tab 7: Live Bihar & Tarapur Notice Alerts (Firestore CRUD + Pin)
                            else -> {
                                item {
                                    AdminBiharNoticesHeaderCard(
                                        noticeCount = state.biharNotices.size,
                                        pinnedCount = state.biharNotices.count { it.pinned && it.active },
                                        isBusy = state.isBusy,
                                        onAddNewNotice = {
                                            editingNotice = null
                                            showNoticeEditor = true
                                        }
                                    )
                                }

                                if (state.biharNotices.isEmpty()) {
                                    item {
                                        AdminEmptyCard(
                                            icon = Icons.Filled.Campaign,
                                            title = "Abhi koi custom live notice nahi hai",
                                            subtitle = "Upar 'Add Live Notice Alert' dabakar naya Bihar/Tarapur alert publish ya pin karein."
                                        )
                                    }
                                } else {
                                    items(state.biharNotices, key = { it.id }) { notice ->
                                        AdminBiharNoticeItemCard(
                                            notice = notice,
                                            isBusy = state.isBusy,
                                            onEdit = {
                                                editingNotice = notice
                                                showNoticeEditor = true
                                            },
                                            onTogglePin = { adminViewModel.toggleBiharNoticePinned(notice) },
                                            onToggleActive = { adminViewModel.toggleBiharNoticeActive(notice) },
                                            onDelete = { adminViewModel.deleteBiharNotice(notice.id) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun AdminSummaryStatChip(
    icon: ImageVector,
    count: Int,
    label: String,
    highlight: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = if (highlight) BrightLimeGreen else colors.cardSurface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .width(126.dp)
            .border(
                width = 1.dp,
                color = if (highlight) DeepForestGreen.copy(alpha = 0.25f) else colors.cardBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (highlight) DeepForestGreen else colors.headingAccent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = if (highlight) DeepForestGreen else colors.headingAccent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (highlight) DeepForestGreen.copy(alpha = 0.85f) else colors.inkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
