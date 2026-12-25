package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CivicComplaint
import com.example.data.HelpTask
import com.example.data.HelperApplication
import com.example.data.TarapurConstants
import com.example.ui.UiState
import com.example.ui.components.EditPostedTaskDialog
import com.example.ui.components.LiveTaskTrackingCard
import com.example.ui.components.WardDropdownField
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestCardDark
import com.example.ui.theme.ForestElevated
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import com.example.util.ExternalIntentHelper
import com.example.util.WhatsAppHelper

@Composable
fun MyTasksScreen(
    selectedSubTab: Int,
    onSelectSubTab: (Int) -> Unit,
    onNavigateBack: () -> Unit = {},
    isGuest: Boolean,
    onOpenLoginModal: () -> Unit,
    applicationsState: UiState<List<HelperApplication>>,
    postedTasksState: UiState<List<HelpTask>>,
    incomingApplicationsState: UiState<List<HelperApplication>>,
    complaintsState: UiState<List<CivicComplaint>>,
    isSubmitting: Boolean,
    activeTrackingAppId: String? = null,
    onAcceptHelperApplication: (String) -> Unit = {},
    onStartLiveTracking: (HelperApplication, Boolean) -> Unit = { _, _ -> },
    onStopLiveTracking: () -> Unit = {},
    onLocationPermissionDenied: () -> Unit = {},
    onEditTask: (HelpTask, String, String, Int, String, String, () -> Unit) -> Unit = { _, _, _, _, _, _, _ -> },
    onMarkTaskCompleted: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onMarkApplicationCompleted: (String) -> Unit,
    onWithdrawApplication: (String) -> Unit,
    onCreateComplaint: (title: String, department: String, area: String, details: String, onDone: () -> Unit) -> Unit,
    onDeleteComplaint: (String) -> Unit,
    onOpenCreateTask: () -> Unit,
    bottomContentPadding: Dp
) {
    val context = LocalContext.current
    val colors = LocalTarapurColors.current
    var showComplaintModal by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<HelpTask?>(null) }

    BackHandler(enabled = showComplaintModal || editingTask != null) {
        if (editingTask != null) {
            editingTask = null
        } else {
            showComplaintModal = false
        }
    }

    val taskToEdit = editingTask
    if (taskToEdit != null) {
        EditPostedTaskDialog(
            task = taskToEdit,
            isSubmitting = isSubmitting,
            onDismiss = { editingTask = null },
            onSave = { title, desc, budget, endDate, area ->
                onEditTask(taskToEdit, title, desc, budget, endDate, area) {
                    editingTask = null
                }
            }
        )
    }

    if (showComplaintModal) {
        NewShikayatModal(
            isSubmitting = isSubmitting,
            onDismiss = { showComplaintModal = false },
            onSubmit = { title, dept, area, details ->
                onCreateComplaint(title, dept, area, details) {
                    showComplaintModal = false
                }
            }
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
            // Deep Forest Green Header with 3 Tabs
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
                    .padding(horizontal = 16.dp, vertical = 18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(ForestElevated)
                            .testTag("mytasks_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Go back",
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "मेरे काम और सेवा",
                            style = MaterialTheme.typography.headlineMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "आपकी मदद, पोस्ट काम और शिकायतें — सब एक जगह।",
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.82f)
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))

                // Segmented 3-Tab Pill Switcher
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(ForestCardDark)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val tabs = listOf(
                        stringResource(R.string.tab_helping_others),
                        stringResource(R.string.tab_my_posted_tasks),
                        stringResource(R.string.tab_meri_shikayatein)
                    )
                    tabs.forEachIndexed { index, title ->
                        val selected = selectedSubTab == index
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) BrightLimeGreen else ForestCardDark)
                                .clickable { onSelectSubTab(index) }
                                .padding(vertical = 10.dp, horizontal = 4.dp)
                                .testTag("mytasks_tab_$index"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) DeepForestGreen else PureWhite.copy(alpha = 0.82f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Tab Body
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 14.dp,
                    bottom = bottomContentPadding + 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isGuest) {
                    item {
                        EmptyTabCard(
                            icon = Icons.Filled.Assignment,
                            title = "Guest Mode — Login / Register Karein",
                            subtitle = "Apne posted tasks, helper applications aur saved Meri Shikayatein dekhne ke liye Login ya Naya Account banayein.",
                            actionLabel = "Login / Register Karein",
                            onAction = onOpenLoginModal
                        )
                    }
                } else when (selectedSubTab) {
                    // Tab 0: Helping Others
                    0 -> {
                        when (applicationsState) {
                            is UiState.Loading -> item { LoadingBlock() }
                            is UiState.Error -> item { ErrorBlock(applicationsState.message) }
                            is UiState.Success -> {
                                if (applicationsState.data.isEmpty()) {
                                    item {
                                        EmptyTabCard(
                                            icon = Icons.Filled.Handshake,
                                            title = "No helper applications yet",
                                            subtitle = "Browse Nearby Opportunities on the Home tab and tap 'Apply as Helper' to assist neighbors in Tarapur.",
                                            actionLabel = null,
                                            onAction = null
                                        )
                                    }
                                } else {
                                    items(applicationsState.data, key = { it.id }) { app ->
                                        HelperApplicationCard(
                                            application = app,
                                            isTrackingThisApp = activeTrackingAppId == app.id,
                                            onStartLiveTracking = { onStartLiveTracking(app, false) },
                                            onStopLiveTracking = onStopLiveTracking,
                                            onLocationPermissionDenied = onLocationPermissionDenied,
                                            onWhatsAppClick = {
                                                WhatsAppHelper.openWhatsAppChat(
                                                    context = context,
                                                    rawPhoneNumber = app.posterWhatsapp,
                                                    taskTitle = app.taskTitle,
                                                    area = app.taskArea
                                                )
                                            },
                                            onMarkCompleted = { onMarkApplicationCompleted(app.id) },
                                            onWithdraw = { onWithdrawApplication(app.id) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Tab 1: My Posted Tasks
                    1 -> {
                        val incomingList = (incomingApplicationsState as? UiState.Success)?.data.orEmpty()
                        when (postedTasksState) {
                            is UiState.Loading -> item { LoadingBlock() }
                            is UiState.Error -> item { ErrorBlock(postedTasksState.message) }
                            is UiState.Success -> {
                                if (postedTasksState.data.isEmpty()) {
                                    item {
                                        EmptyTabCard(
                                            icon = Icons.Filled.Assignment,
                                            title = "You haven't posted a task yet",
                                            subtitle = "Need quick help, a pickup, or repair in Tarapur? Create your first task in 3 quick steps.",
                                            actionLabel = "Create Task",
                                            onAction = onOpenCreateTask
                                        )
                                    }
                                } else {
                                    items(postedTasksState.data, key = { it.id }) { task ->
                                        val taskApplicants = incomingList.filter { it.taskId == task.id }
                                        PostedTaskCard(
                                            task = task,
                                            applicants = taskApplicants,
                                            activeTrackingAppId = activeTrackingAppId,
                                            isSubmitting = isSubmitting,
                                            onAcceptHelperApplication = onAcceptHelperApplication,
                                            onMarkApplicationCompleted = onMarkApplicationCompleted,
                                            onStartLiveTracking = { app -> onStartLiveTracking(app, true) },
                                            onStopLiveTracking = onStopLiveTracking,
                                            onLocationPermissionDenied = onLocationPermissionDenied,
                                            onEditClick = { editingTask = task },
                                            onMarkCompleted = { onMarkTaskCompleted(task.id) },
                                            onDelete = { onDeleteTask(task.id) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Tab 2: Meri Shikayatein
                    else -> {
                        item {
                            Surface(
                                color = colors.limeTintBg,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, colors.limeTintBorder, RoundedCornerShape(18.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Meri Shikayatein Tracker",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = colors.limeTintFg,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "All civic letters saved from Sarkari Seva or logged manually appear here.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.inkSecondary
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Button(
                                        onClick = { showComplaintModal = true },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = colors.primaryActionBg,
                                            contentColor = colors.primaryActionFg
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                        modifier = Modifier.testTag("add_shikayat_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Add,
                                            contentDescription = "Add complaint",
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text("Log", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        when (complaintsState) {
                            is UiState.Loading -> item { LoadingBlock() }
                            is UiState.Error -> item { ErrorBlock(complaintsState.message) }
                            is UiState.Success -> {
                                if (complaintsState.data.isEmpty()) {
                                    item {
                                        EmptyTabCard(
                                            icon = Icons.Filled.Description,
                                            title = "No Shikayatein recorded yet",
                                            subtitle = "Use the Sarkari Seva tab or log a local Tarapur civic complaint to track it here.",
                                            actionLabel = "Log New Shikayat",
                                            onAction = { showComplaintModal = true }
                                        )
                                    }
                                } else {
                                    items(complaintsState.data, key = { it.id }) { complaint ->
                                        ComplaintCard(
                                            complaint = complaint,
                                            onDelete = { onDeleteComplaint(complaint.id) }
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

@Composable
private fun HelperApplicationCard(
    application: HelperApplication,
    isTrackingThisApp: Boolean,
    onStartLiveTracking: () -> Unit,
    onStopLiveTracking: () -> Unit,
    onLocationPermissionDenied: () -> Unit,
    onWhatsAppClick: () -> Unit,
    onMarkCompleted: () -> Unit,
    onWithdraw: () -> Unit
) {
    val colors = LocalTarapurColors.current
    val isCompleted = application.status == TarapurConstants.APP_STATUS_COMPLETED
    val isAccepted = application.status == TarapurConstants.APP_STATUS_ACCEPTED
    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isAccepted) 1.5.dp else 1.dp,
                color = if (isAccepted) colors.limeTintBorder else colors.cardBorder,
                shape = RoundedCornerShape(20.dp)
            )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(
                    text = when {
                        isCompleted -> "Completed"
                        isAccepted -> "Accepted • Live Tracking Active"
                        else -> "Applied • Waiting for Approval"
                    },
                    isSuccess = isCompleted || isAccepted
                )
                Text(
                    text = if (application.budgetInr == 0L) "₹0 Free" else "₹${application.budgetInr}",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = application.taskTitle,
                style = MaterialTheme.typography.titleMedium,
                color = colors.inkPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${TarapurConstants.compactAreaTitle(application.taskArea)} • Poster: ${application.posterName}",
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "\"${application.helperMessage}\"",
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkTertiary
            )

            // Privacy-Safe Live Location Tracking Card ONLY when ACCEPTED
            if (isAccepted) {
                Spacer(Modifier.height(12.dp))
                LiveTaskTrackingCard(
                    application = application,
                    isViewerCreator = false,
                    isTrackingThisApp = isTrackingThisApp,
                    onStartTracking = onStartLiveTracking,
                    onStopTracking = onStopLiveTracking,
                    onPermissionDenied = onLocationPermissionDenied
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onWhatsAppClick,
                    border = BorderStroke(1.dp, colors.whatsappFg.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Chat,
                        contentDescription = "WhatsApp",
                        tint = colors.whatsappFg,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("WhatsApp", color = colors.whatsappFg, fontWeight = FontWeight.Bold)
                }

                if (!isCompleted) {
                    Button(
                        onClick = onMarkCompleted,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primaryActionBg,
                            contentColor = colors.primaryActionFg
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Complete",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Done", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Spacer(Modifier.weight(1f))
                }

                IconButton(onClick = onWithdraw) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Withdraw application",
                        tint = colors.inkTertiary
                    )
                }
            }
        }
    }
}

@Composable
private fun PostedTaskCard(
    task: HelpTask,
    applicants: List<HelperApplication>,
    activeTrackingAppId: String?,
    isSubmitting: Boolean,
    onAcceptHelperApplication: (String) -> Unit,
    onMarkApplicationCompleted: (String) -> Unit,
    onStartLiveTracking: (HelperApplication) -> Unit,
    onStopLiveTracking: () -> Unit,
    onLocationPermissionDenied: () -> Unit,
    onEditClick: () -> Unit,
    onMarkCompleted: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val colors = LocalTarapurColors.current
    val normalizedStatus = task.status.lowercase()
    val isPending = normalizedStatus == TarapurConstants.TASK_STATUS_PENDING
    val isCompleted = normalizedStatus == TarapurConstants.TASK_STATUS_COMPLETED
    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(
                    text = when {
                        isPending -> "Pending Approval (30-60 mins)"
                        isCompleted -> "Completed"
                        else -> "Approved • Live in ${TarapurConstants.shortAreaLabel(task.area)}"
                    },
                    isSuccess = !isPending
                )
                Text(
                    text = if (task.budgetInr == 0L) "₹0 Free" else "₹${task.budgetInr}",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = task.title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.inkPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = task.description,
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary,
                maxLines = 3
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "${task.category} • By ${task.endDate}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.inkTertiary
            )

            // Applied Helpers & KYC Details Section (Visible to Task Poster — "kaam karane wale ke paas")
            if (applicants.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    color = colors.subtleSurface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.limeTintBorder, RoundedCornerShape(14.dp))
                        .testTag("posted_task_applicants_${task.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Applied Helpers & KYC (${applicants.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.headingAccent,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Safe KYC View",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkTertiary
                            )
                        }

                        applicants.forEach { app ->
                            val isKycVerified = app.helperKycStatus == "VERIFIED"
                            val isKycSubmitted = app.helperKycStatus == "SUBMITTED"
                            Surface(
                                color = colors.cardSurface,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, colors.cardBorder, RoundedCornerShape(12.dp))
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = app.helperName.ifBlank { "Tarapur Helper" },
                                            style = MaterialTheme.typography.titleSmall,
                                            color = colors.inkPrimary,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Surface(
                                            color = when {
                                                isKycVerified -> colors.successBg
                                                isKycSubmitted -> colors.limeTintBg
                                                else -> colors.warningBg
                                            },
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.VerifiedUser,
                                                    contentDescription = "Helper KYC Status",
                                                    tint = when {
                                                        isKycVerified -> colors.successFg
                                                        isKycSubmitted -> colors.limeTintFg
                                                        else -> colors.warningFg
                                                    },
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Spacer(Modifier.width(3.dp))
                                                Text(
                                                    text = when {
                                                        isKycVerified -> "KYC Verified"
                                                        isKycSubmitted -> "KYC Submitted"
                                                        else -> "KYC Pending"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = when {
                                                        isKycVerified -> colors.successFg
                                                        isKycSubmitted -> colors.limeTintFg
                                                        else -> colors.warningFg
                                                    },
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }

                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "Mobile: +${app.helperPhone}" +
                                            (if (app.helperArea.isNotBlank()) " • ${TarapurConstants.compactAreaTitle(app.helperArea)}" else ""),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.inkSecondary
                                    )
                                    if (app.helperSkill.isNotBlank()) {
                                        Text(
                                            text = "Skill: ${app.helperSkill}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.inkSecondary
                                        )
                                    }
                                    if (app.helperKycSummary.isNotBlank() || app.helperVerificationMethod.isNotBlank()) {
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            text = buildString {
                                                if (app.helperKycSummary.isNotBlank()) append("IDs: ${app.helperKycSummary}")
                                                if (app.helperVerificationMethod.isNotBlank()) {
                                                    if (isNotEmpty()) append(" • ")
                                                    append("Verify: ${app.helperVerificationMethod}")
                                                }
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.headingAccent,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    if (app.helperDigiLockerStatus != TarapurConstants.VERIFY_NOT_STARTED ||
                                        app.helperAadhaarEsignStatus != TarapurConstants.VERIFY_NOT_STARTED
                                    ) {
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = "DigiLocker: ${TarapurConstants.verificationStatusLabel(app.helperDigiLockerStatus)} • Aadhaar eSign: ${TarapurConstants.verificationStatusLabel(app.helperAadhaarEsignStatus)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.inkPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    val isAppAccepted = app.status == TarapurConstants.APP_STATUS_ACCEPTED
                                    val isAppCompleted = app.status == TarapurConstants.APP_STATUS_COMPLETED
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "\"${app.helperMessage}\" • Offered: ${if (app.budgetInr == 0L) "₹0 Free" else "₹${app.budgetInr}"}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.inkPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        StatusBadge(
                                            text = when {
                                                isAppCompleted -> "Done"
                                                isAppAccepted -> "Accepted"
                                                else -> "Applied"
                                            },
                                            isSuccess = isAppAccepted || isAppCompleted
                                        )
                                    }

                                    // Accept Helper CTA for APPLIED incoming requests
                                    if (!isCompleted && app.status == TarapurConstants.APP_STATUS_APPLIED) {
                                        Spacer(Modifier.height(10.dp))
                                        Button(
                                            onClick = { onAcceptHelperApplication(app.id) },
                                            enabled = !isSubmitting,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = colors.primaryActionBg,
                                                contentColor = colors.primaryActionFg
                                            ),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("accept_helper_btn_${app.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.HowToReg,
                                                contentDescription = "Accept helper",
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = "Accept Helper (स्वीकार करें)",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }

                                    // Privacy-Safe Live Tracking Card ONLY for ACCEPTED helper
                                    if (isAppAccepted) {
                                        Spacer(Modifier.height(10.dp))
                                        LiveTaskTrackingCard(
                                            application = app,
                                            isViewerCreator = true,
                                            isTrackingThisApp = activeTrackingAppId == app.id,
                                            onStartTracking = { onStartLiveTracking(app) },
                                            onStopTracking = onStopLiveTracking,
                                            onPermissionDenied = onLocationPermissionDenied
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        OutlinedButton(
                                            onClick = { onMarkApplicationCompleted(app.id) },
                                            border = BorderStroke(1.dp, colors.limeTintBorder),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("complete_helper_app_${app.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = "Mark helper work completed",
                                                tint = colors.headingAccent,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = "Mark Help Completed & Stop GPS",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = colors.headingAccent,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Spacer(Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { ExternalIntentHelper.dialHelpline(context, app.helperPhone) },
                                            border = BorderStroke(1.dp, colors.limeTintBorder),
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(44.dp)
                                        ) {
                                            Icon(Icons.Filled.Call, contentDescription = "Call Helper", tint = colors.headingAccent, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(5.dp))
                                            Text("Call Helper", style = MaterialTheme.typography.labelSmall, color = colors.headingAccent, fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                WhatsAppHelper.openWhatsAppChat(
                                                    context = context,
                                                    rawPhoneNumber = app.helperPhone,
                                                    taskTitle = task.title,
                                                    area = task.area
                                                )
                                            },
                                            border = BorderStroke(1.dp, colors.whatsappFg.copy(alpha = 0.5f)),
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(44.dp)
                                        ) {
                                            Icon(Icons.Filled.Chat, contentDescription = "WhatsApp Helper", tint = colors.whatsappFg, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(5.dp))
                                            Text("WhatsApp", style = MaterialTheme.typography.labelSmall, color = colors.whatsappFg, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isCompleted) {
                    OutlinedButton(
                        onClick = onEditClick,
                        border = BorderStroke(1.dp, colors.limeTintBorder),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("edit_posted_task_${task.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "Edit task",
                            tint = colors.headingAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Edit", color = colors.headingAccent, fontWeight = FontWeight.Bold)
                    }
                }
                if (!isCompleted && !isPending) {
                    Button(
                        onClick = onMarkCompleted,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primaryActionBg,
                            contentColor = colors.primaryActionFg
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Mark completed",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Mark Completed", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Spacer(Modifier.weight(1f))
                }

                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Delete posted task",
                        tint = colors.errorFg
                    )
                }
            }
        }
    }
}

@Composable
private fun ComplaintCard(
    complaint: CivicComplaint,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val colors = LocalTarapurColors.current
    var expanded by remember { mutableStateOf(false) }

    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(
                    text = complaint.status,
                    isSuccess = complaint.status == "SUBMITTED" || complaint.status == "RESOLVED"
                )
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Delete complaint",
                        tint = colors.inkTertiary
                    )
                }
            }
            Text(
                text = complaint.title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.inkPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = "Area",
                    tint = colors.headingAccent,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "${complaint.department} • ${complaint.area}",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.inkSecondary
                )
            }
            if (!complaint.officerEmail.isNullOrBlank()) {
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "To: ${complaint.officerEmail}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.Medium
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = complaint.details,
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary,
                maxLines = if (expanded) 40 else 4,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.clickable { expanded = !expanded }
            )
            if (complaint.details.length > 160) {
                Text(
                    text = if (expanded) "Show less" else "Read full Hindi letter",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .clickable { expanded = !expanded }
                )
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        if (com.example.ui.security.tryCopyOrNotifyBlocked(context)) {
                            clipboardManager.setText(AnnotatedString(complaint.details))
                        }
                    },
                    border = BorderStroke(1.dp, colors.cardBorder),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.height(40.dp)
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy letter", tint = colors.headingAccent, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Copy", style = MaterialTheme.typography.labelSmall, color = colors.headingAccent, fontWeight = FontWeight.Bold)
                }

                if (!complaint.officerEmail.isNullOrBlank()) {
                    Button(
                        onClick = {
                            ExternalIntentHelper.sendShikayatEmail(
                                context = context,
                                recipientEmail = complaint.officerEmail,
                                subject = "${complaint.title} - ${complaint.area}",
                                body = complaint.details
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primaryActionBg,
                            contentColor = colors.primaryActionFg
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(40.dp)
                    ) {
                        Icon(Icons.Filled.Email, contentDescription = "Re-send Email", modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Email", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }

                if (!complaint.portalUrl.isNullOrBlank()) {
                    OutlinedButton(
                        onClick = { ExternalIntentHelper.openOfficialPortal(context, complaint.portalUrl) },
                        border = BorderStroke(1.dp, colors.cardBorder),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.height(40.dp)
                    ) {
                        Icon(Icons.Filled.OpenInBrowser, contentDescription = "Open Portal", tint = colors.headingAccent, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Portal", style = MaterialTheme.typography.labelSmall, color = colors.headingAccent, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun NewShikayatModal(
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (title: String, department: String, area: String, details: String) -> Unit
) {
    val colors = LocalTarapurColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    var department by remember { mutableStateOf(TarapurConstants.SARKARI_DEPARTMENTS.first()) }
    var area by remember { mutableStateOf(TarapurConstants.AREAS.first()) }
    var details by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.cardSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Log Civic Shikayat",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.headingAccent
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = colors.inkSecondary)
                }
            }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = title,
                onValueChange = { if (it.length <= 120) title = it; error = null },
                label = { Text("Subject") },
                placeholder = { Text("e.g., Streetlight not working near Shahid Chowk") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            Text("Department", style = MaterialTheme.typography.titleSmall, color = colors.inkPrimary)
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TarapurConstants.SARKARI_DEPARTMENTS.forEach { dept ->
                    val selected = department == dept
                    FilterChip(
                        selected = selected,
                        onClick = { department = dept },
                        label = { Text(dept) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.primaryActionBg,
                            selectedLabelColor = colors.primaryActionFg,
                            containerColor = colors.subtleSurface,
                            labelColor = colors.inkPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = colors.cardBorder,
                            selectedBorderColor = colors.primaryActionBg
                        )
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            WardDropdownField(
                selectedWard = area,
                onSelectWard = { area = it },
                label = "Tarapur Ward / Area (17 Wards / Rural)",
                testTag = "manual_shikayat_ward_dropdown"
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = details,
                onValueChange = { if (it.length <= 600) details = it; error = null },
                label = { Text("Details") },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            if (error != null) {
                Spacer(Modifier.height(8.dp))
                Text(error!!, style = MaterialTheme.typography.bodySmall, color = colors.errorFg)
            }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    when {
                        title.trim().length < 3 -> error = "Enter a subject (at least 3 characters)."
                        details.trim().length < 5 -> error = "Describe the issue (at least 5 characters)."
                        else -> onSubmit(title.trim(), department, area, details.trim())
                    }
                },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryActionBg,
                    contentColor = colors.primaryActionFg
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(Modifier.size(20.dp), color = colors.primaryActionFg, strokeWidth = 2.dp)
                } else {
                    Text("Save Shikayat", fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StatusBadge(text: String, isSuccess: Boolean) {
    val colors = LocalTarapurColors.current
    Surface(
        color = if (isSuccess) colors.successBg else colors.warningBg,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = if (isSuccess) colors.successFg else colors.warningFg,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun EmptyTabCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String?,
    onAction: (() -> Unit)?
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(22.dp))
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.subtleSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = colors.headingAccent,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.inkPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryActionBg,
                        contentColor = colors.primaryActionFg
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(actionLabel, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun LoadingBlock() {
    val colors = LocalTarapurColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = colors.headingAccent)
    }
}

@Composable
private fun ErrorBlock(message: String) {
    val colors = LocalTarapurColors.current
    Surface(
        color = colors.errorBg,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.errorFg.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.errorFg,
            modifier = Modifier.padding(16.dp)
        )
    }
}
