package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.NorthEast
import androidx.compose.material.icons.filled.Notifications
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.example.ui.components.UpdatesNotificationSheet
import com.example.ui.components.UpdatesReadStore
import com.example.ui.components.WardDropdownField
import com.example.ui.components.buildRealTarapurUpdates
import com.example.ui.components.friendlyEndDateLabel
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestCardDark
import com.example.ui.theme.ForestElevated
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import com.example.util.AppLanguageStore
import com.example.util.ExternalIntentHelper
import com.example.util.WhatsAppHelper
import com.example.util.isEnglishMode
import com.example.util.tr

private val AmberActivePill = Color(0xFFFFC928)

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
    val isEnglish = isEnglishMode()
    val colors = LocalTarapurColors.current
    var showComplaintModal by remember { mutableStateOf(false) }
    var showUpdatesSheet by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<HelpTask?>(null) }
    var readUpdateIds by remember { mutableStateOf(UpdatesReadStore.loadReadIds(context)) }
    val isComplaintsStandalone = selectedSubTab == 2

    val postedTasksList = (postedTasksState as? UiState.Success)?.data.orEmpty()
    val incomingList = (incomingApplicationsState as? UiState.Success)?.data.orEmpty()
    val myAppsList = (applicationsState as? UiState.Success)?.data.orEmpty()

    val updateItems = remember(postedTasksList, incomingList, myAppsList, isEnglish) {
        buildRealTarapurUpdates(
            postedTasks = postedTasksList,
            incomingApplications = incomingList,
            myApplications = myAppsList,
            isEnglish = isEnglish
        )
    }
    val unreadUpdatesCount = remember(updateItems, readUpdateIds) {
        if (isGuest) 0 else updateItems.count { it.id !in readUpdateIds }
    }

    BackHandler(enabled = showComplaintModal || editingTask != null || showUpdatesSheet) {
        when {
            editingTask != null -> editingTask = null
            showUpdatesSheet -> showUpdatesSheet = false
            else -> showComplaintModal = false
        }
    }

    if (showUpdatesSheet) {
        UpdatesNotificationSheet(
            items = updateItems,
            readIds = readUpdateIds,
            onMarkAllRead = {
                val allIds = readUpdateIds + updateItems.map { it.id }
                readUpdateIds = allIds
                UpdatesReadStore.saveReadIds(context, allIds)
            },
            onOpenItem = { item ->
                val updated = readUpdateIds + item.id
                readUpdateIds = updated
                UpdatesReadStore.saveReadIds(context, updated)
                showUpdatesSheet = false
                onSelectSubTab(item.targetSubTab)
            },
            onDismiss = { showUpdatesSheet = false }
        )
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
            .background(Color.Transparent),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
        ) {
            // Clean Deep Forest Green Header — strictly Help-only (2 tabs) unless opened from Sarkari Seva Shikayat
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
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            if (isComplaintsStandalone) onSelectSubTab(0) else onNavigateBack()
                        },
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(ForestElevated)
                            .testTag("mytasks_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = tr("पीछे जाएँ", "Go back"),
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isComplaintsStandalone) {
                                tr("मेरी शिकायतें", "My Complaints")
                            } else {
                                tr("मदद", "Help")
                            },
                            style = MaterialTheme.typography.headlineMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = if (isComplaintsStandalone) {
                                tr("सरकारी सेवा में सहेजे गए पत्र", "Saved letters from Sarkari Seva")
                            } else {
                                tr("सिर्फ़ मदद और मेरे काम", "Helping others & my posted tasks")
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = PureWhite.copy(alpha = 0.78f)
                        )
                    }
                    if (!isComplaintsStandalone) {
                        Surface(
                            color = ForestElevated,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .border(1.dp, BrightLimeGreen.copy(alpha = 0.35f), RoundedCornerShape(50))
                                .clickable { AppLanguageStore.toggle(context) }
                                .testTag("mytasks_lang_toggle_button")
                        ) {
                            Text(
                                text = if (isEnglish) "हि" else "EN",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrightLimeGreen,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(ForestElevated)
                                .clickable { showUpdatesSheet = true }
                                .testTag("mytasks_updates_bell_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Notifications,
                                contentDescription = tr("मदद सूचनाएँ", "Help updates"),
                                tint = BrightLimeGreen,
                                modifier = Modifier.size(22.dp)
                            )
                            if (unreadUpdatesCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 5.dp, end = 5.dp)
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFF6D00)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (unreadUpdatesCount > 9) "9+" else "$unreadUpdatesCount",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PureWhite,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }

                // Pure 2-Tab Help Switcher ONLY (no complaints mixed in!)
                if (!isComplaintsStandalone) {
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(50))
                            .background(ForestCardDark)
                            .border(1.dp, PureWhite.copy(alpha = 0.08f), RoundedCornerShape(50))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val tabs = listOf(
                            tr("मेरी मदद", "Helping Others"),
                            tr("मेरे काम", "My Posted Tasks")
                        )
                        tabs.forEachIndexed { index, title ->
                            val selected = selectedSubTab == index
                            val targetBg = when {
                                !selected -> Color.Transparent
                                index == 0 -> BrightLimeGreen
                                else -> AmberActivePill
                            }
                            val pillBg by animateColorAsState(
                                targetValue = targetBg,
                                animationSpec = tween(220),
                                label = "mytasks_pill_bg_$index"
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(50))
                                    .background(pillBg)
                                    .clickable { onSelectSubTab(index) }
                                    .padding(vertical = 11.dp, horizontal = 8.dp)
                                    .testTag("mytasks_tab_$index"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (selected) DeepForestGreen else PureWhite.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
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
                            title = "लॉगिन करके अपने काम देखें",
                            subtitle = "अपनी मदद, पोस्ट किए काम और शिकायतें देखने के लिए लॉगिन करें।",
                            actionLabel = "लॉगिन करें",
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
                                            title = "अभी कोई मदद चालू नहीं है",
                                            subtitle = "होम स्क्रीन पर जाकर आस-पास के काम में 'मदद करें' दबाएँ।",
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
                        when (postedTasksState) {
                            is UiState.Loading -> item { LoadingBlock() }
                            is UiState.Error -> item { ErrorBlock(postedTasksState.message) }
                            is UiState.Success -> {
                                if (postedTasksState.data.isEmpty()) {
                                    item {
                                        EmptyTabCard(
                                            icon = Icons.Filled.Assignment,
                                            title = "अभी आपने कोई काम नहीं डाला",
                                            subtitle = "दवा, सामान, मरम्मत या तुरंत मदद — 3 आसान स्टेप में पोस्ट करें।",
                                            actionLabel = "मदद माँगें (नया काम)",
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
                                            text = "मेरी शिकायतें",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = colors.limeTintFg,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Text(
                                            text = "सरकारी सेवा से बने या यहाँ जोड़े गए सारे आवेदन।",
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
                                            contentDescription = "नई शिकायत जोड़ें",
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text("जोड़ें", fontWeight = FontWeight.Bold)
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
                                            title = "अभी कोई शिकायत दर्ज नहीं है",
                                            subtitle = "सरकारी सेवा से पत्र बनाएँ या यहाँ से नई शिकायत जोड़ें।",
                                            actionLabel = "नई शिकायत जोड़ें",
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
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isAccepted) 1.5.dp else 1.dp,
                color = if (isAccepted) colors.limeTintBorder else colors.cardBorder,
                shape = RoundedCornerShape(22.dp)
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
                        isCompleted -> "पूरा हुआ ✓"
                        isAccepted -> "स्वीकार हो गया • लाइव मैप चालू"
                        else -> "भेजा गया • जवाब का इंतज़ार"
                    },
                    isSuccess = isCompleted || isAccepted
                )
                Text(
                    text = if (application.budgetInr == 0L) "₹0 मुफ़्त" else "₹${application.budgetInr}",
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
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${TarapurConstants.compactAreaTitle(application.taskArea)} • ${application.posterName}",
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
                            containerColor = BrightLimeGreen,
                            contentColor = DeepForestGreen
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "पूरा हुआ",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("पूरा हुआ", fontWeight = FontWeight.ExtraBold)
                    }
                } else {
                    Spacer(Modifier.weight(1f))
                }

                IconButton(onClick = onWithdraw) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "वापस लें",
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
    var showDetails by remember { mutableStateOf(false) }

    val statusShortLabel = when {
        isPending -> "Admin जाँच में"
        isCompleted -> "पूरा हुआ ✓"
        applicants.isNotEmpty() -> "लाइव • ${applicants.size} मददगार"
        else -> "लाइव • ${TarapurConstants.shortAreaLabel(task.area)}"
    }

    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(22.dp))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Top Row: Bold Title + Round Bright Lime ↗ Arrow Button (Screenshot 000215)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.inkPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${friendlyEndDateLabel(task.endDate)}  |  $statusShortLabel",
                        style = MaterialTheme.typography.bodySmall,
                        color = when {
                            isPending -> colors.warningFg
                            isCompleted -> colors.successFg
                            else -> colors.inkSecondary
                        },
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(BrightLimeGreen)
                        .clickable { showDetails = !showDetails }
                        .testTag("toggle_posted_task_${task.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.NorthEast,
                        contentDescription = "विवरण देखें",
                        tint = DeepForestGreen,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Expandable details & Edit button (keeps default card super clean)
            AnimatedVisibility(visible = showDetails) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.subtleSurface)
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusBadge(
                            text = if (task.budgetInr == 0L) "₹0 मुफ़्त सेवा" else "बजट: ₹${task.budgetInr}",
                            isSuccess = !isPending
                        )
                        if (!isCompleted) {
                            TextButton(
                                onClick = onEditClick,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.testTag("edit_posted_task_${task.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = "बदलें",
                                    tint = colors.headingAccent,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("बदलें", color = colors.headingAccent, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkSecondary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${task.category} • ${TarapurConstants.compactAreaTitle(task.area)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkTertiary
                    )
                }
            }

            // Applied Helpers & KYC Details Section (always visible when a helper applies)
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
                                text = "मददगार और KYC (${applicants.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.headingAccent,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "सुरक्षित जाँच",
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
                                            text = app.helperName.ifBlank { "तारापुर मददगार" },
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
                                                        isKycVerified -> "KYC सत्यापित"
                                                        isKycSubmitted -> "KYC जाँच में"
                                                        else -> "KYC बाकी"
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
                                        text = "मोबाइल: +${app.helperPhone}" +
                                            (if (app.helperArea.isNotBlank()) " • ${TarapurConstants.compactAreaTitle(app.helperArea)}" else ""),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.inkSecondary
                                    )
                                    if (app.helperSkill.isNotBlank()) {
                                        Text(
                                            text = "काम: ${app.helperSkill}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.inkSecondary
                                        )
                                    }
                                    if (app.helperKycSummary.isNotBlank() || app.helperVerificationMethod.isNotBlank()) {
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            text = buildString {
                                                if (app.helperKycSummary.isNotBlank()) append("ID: ${app.helperKycSummary}")
                                                if (app.helperVerificationMethod.isNotBlank()) {
                                                    if (isNotEmpty()) append(" • ")
                                                    append(app.helperVerificationMethod)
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
                                            text = "\"${app.helperMessage}\" • ${if (app.budgetInr == 0L) "₹0 मुफ़्त" else "₹${app.budgetInr}"}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.inkPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        StatusBadge(
                                            text = when {
                                                isAppCompleted -> "पूरा हुआ"
                                                isAppAccepted -> "स्वीकृत"
                                                else -> "नया"
                                            },
                                            isSuccess = isAppAccepted || isAppCompleted
                                        )
                                    }

                                    if (!isCompleted && app.status == TarapurConstants.APP_STATUS_APPLIED) {
                                        Spacer(Modifier.height(10.dp))
                                        Button(
                                            onClick = { onAcceptHelperApplication(app.id) },
                                            enabled = !isSubmitting,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = BrightLimeGreen,
                                                contentColor = DeepForestGreen
                                            ),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("accept_helper_btn_${app.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.HowToReg,
                                                contentDescription = "स्वीकार करें",
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = "मददगार स्वीकार करें",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }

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
                                                contentDescription = "मदद पूरी हुई",
                                                tint = colors.headingAccent,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = "मदद पूरी हुई • GPS बंद करें",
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
                                            Icon(Icons.Filled.Call, contentDescription = "कॉल करें", tint = colors.headingAccent, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(5.dp))
                                            Text("कॉल करें", style = MaterialTheme.typography.labelSmall, color = colors.headingAccent, fontWeight = FontWeight.Bold)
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
                                            Icon(Icons.Filled.Chat, contentDescription = "WhatsApp", tint = colors.whatsappFg, modifier = Modifier.size(15.dp))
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

            // Bottom Action Row matching Screenshot 000215: Outlined "Remove task" + Lime "Mark Completed"
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onDelete,
                    border = BorderStroke(1.dp, colors.limeTintBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                ) {
                    Text(
                        text = "काम हटाएँ",
                        color = colors.inkPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }

                when {
                    !isCompleted && !isPending -> {
                        Button(
                            onClick = onMarkCompleted,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrightLimeGreen,
                                contentColor = DeepForestGreen
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.15f)
                                .height(46.dp)
                        ) {
                            Text(
                                text = "पूरा हुआ ✓",
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                        }
                    }
                    isPending -> {
                        Button(
                            onClick = onEditClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrightLimeGreen,
                                contentColor = DeepForestGreen
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.15f)
                                .height(46.dp)
                                .testTag("edit_pending_task_${task.id}")
                        ) {
                            Text(
                                text = "बदलाव करें",
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                        }
                    }
                    else -> {
                        Surface(
                            color = colors.successBg,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.15f)
                                .height(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "पूरा हो चुका ✓",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.successFg,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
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
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 54.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(104.dp)
                .clip(CircleShape)
                .background(colors.subtleSurface)
                .border(2.dp, colors.cardBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = colors.inkTertiary.copy(alpha = 0.72f),
                modifier = Modifier.size(50.dp)
            )
        }
        Spacer(Modifier.height(18.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = colors.inkPrimary,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.inkTertiary,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrightLimeGreen,
                    contentColor = DeepForestGreen
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Text(actionLabel, fontWeight = FontWeight.ExtraBold)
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
