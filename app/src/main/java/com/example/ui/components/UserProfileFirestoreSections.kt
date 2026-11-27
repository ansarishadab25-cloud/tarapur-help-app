package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ForumConstants
import com.example.data.ForumPost
import com.example.data.ForumReply
import com.example.data.HelpTask
import com.example.data.HelperApplication
import com.example.data.TarapurConstants
import com.example.data.UserProfile
import com.example.ui.ActiveForumConversation
import com.example.ui.UiState
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LocalTarapurColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun UserProfileFirestoreComponent(
    profileState: UiState<UserProfile?>,
    authDisplayName: String,
    authEmail: String,
    myPostedForumPostsState: UiState<List<ForumPost>>,
    myPostedTasksState: UiState<List<HelpTask>>,
    incomingApplications: List<HelperApplication> = emptyList(),
    repliesByPostId: Map<String, List<ForumReply>>,
    activeChatConversationsState: UiState<List<ActiveForumConversation>>,
    isSubmitting: Boolean,
    onSavePersonalInfo: (
        displayName: String,
        whatsappNumber: String,
        preferredArea: String,
        availableVolunteer: Boolean,
        onSuccess: () -> Unit
    ) -> Unit,
    onOpenKycModal: () -> Unit,
    onUpdateForumPostStatus: (postId: String, status: String) -> Unit,
    onDeleteForumPost: (postId: String) -> Unit,
    onEditTask: (HelpTask, String, String, Int, String, String, () -> Unit) -> Unit = { _, _, _, _, _, _, _ -> },
    onMarkTaskCompleted: (taskId: String) -> Unit,
    onDeleteTask: (taskId: String) -> Unit,
    onOpenPrivateChat: (ForumReply) -> Unit,
    onOpenForumTab: () -> Unit,
    onOpenCreateTask: () -> Unit,
    onOpenMyPostedTasksTab: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SavedPersonalInfoCard(
            profileState = profileState,
            authDisplayName = authDisplayName,
            authEmail = authEmail,
            isSubmitting = isSubmitting,
            onSavePersonalInfo = onSavePersonalInfo,
            onOpenKycModal = onOpenKycModal
        )

        PostedHelpRequestsCard(
            myForumPostsState = myPostedForumPostsState,
            myTasksState = myPostedTasksState,
            incomingApplications = incomingApplications,
            repliesByPostId = repliesByPostId,
            isSubmitting = isSubmitting,
            onUpdateForumPostStatus = onUpdateForumPostStatus,
            onDeleteForumPost = onDeleteForumPost,
            onEditTask = onEditTask,
            onMarkTaskCompleted = onMarkTaskCompleted,
            onDeleteTask = onDeleteTask,
            onOpenForumTab = onOpenForumTab,
            onOpenCreateTask = onOpenCreateTask,
            onOpenMyPostedTasksTab = onOpenMyPostedTasksTab
        )

        ActiveChatConversationsCard(
            conversationsState = activeChatConversationsState,
            onOpenPrivateChat = onOpenPrivateChat,
            onOpenForumTab = onOpenForumTab
        )
    }
}

@Composable
private fun SavedPersonalInfoCard(
    profileState: UiState<UserProfile?>,
    authDisplayName: String,
    authEmail: String,
    isSubmitting: Boolean,
    onSavePersonalInfo: (
        displayName: String,
        whatsappNumber: String,
        preferredArea: String,
        availableVolunteer: Boolean,
        onSuccess: () -> Unit
    ) -> Unit,
    onOpenKycModal: () -> Unit
) {
    val colors = LocalTarapurColors.current
    val profile = (profileState as? UiState.Success)?.data
    val resolvedName = profile?.displayName?.takeIf { it.isNotBlank() } ?: authDisplayName.ifBlank { "Tarapur Resident" }
    val resolvedEmail = profile?.email?.takeIf { it.isNotBlank() } ?: authEmail
    val resolvedPhone = profile?.whatsappNumber.orEmpty()
    val resolvedArea = profile?.preferredArea?.takeIf { it in TarapurConstants.AREAS } ?: TarapurConstants.AREAS.first()
    val resolvedVolunteer = profile?.availableVolunteer == true

    var isEditing by rememberSaveable { mutableStateOf(false) }
    var draftName by remember(resolvedName, isEditing) { mutableStateOf(resolvedName) }
    var draftPhone by remember(resolvedPhone, isEditing) { mutableStateOf(resolvedPhone) }
    var draftArea by remember(resolvedArea, isEditing) { mutableStateOf(resolvedArea) }
    var draftVolunteer by remember(resolvedVolunteer, isEditing) { mutableStateOf(resolvedVolunteer) }
    var validationError by remember { mutableStateOf<String?>(null) }

    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(22.dp))
            .testTag("profile_saved_info_card")
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.limeTintBg)
                            .border(1.dp, colors.limeTintBorder, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = "Saved personal information",
                            tint = colors.headingAccent,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Saved Personal Info",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.inkPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Firestore synced • Ward & Contact",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkSecondary
                        )
                    }
                }
                OutlinedButton(
                    onClick = {
                        validationError = null
                        isEditing = !isEditing
                    },
                    border = BorderStroke(1.dp, colors.limeTintBorder),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("profile_edit_personal_info_btn")
                ) {
                    Icon(
                        imageVector = if (isEditing) Icons.Filled.Close else Icons.Filled.Edit,
                        contentDescription = if (isEditing) "Cancel editing" else "Edit personal info",
                        tint = colors.headingAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (isEditing) "Cancel" else "Edit",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            when (profileState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = colors.headingAccent, modifier = Modifier.size(26.dp))
                    }
                }
                is UiState.Error -> {
                    Text(profileState.message, style = MaterialTheme.typography.bodySmall, color = colors.errorFg)
                }
                is UiState.Success -> {
                    if (isEditing) {
                        OutlinedTextField(
                            value = draftName,
                            onValueChange = { if (it.length <= 60) draftName = it; validationError = null },
                            label = { Text("Display Name") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("profile_edit_display_name_input")
                        )
                        OutlinedTextField(
                            value = draftPhone,
                            onValueChange = {
                                val digits = it.filter { ch -> ch.isDigit() }.take(15)
                                draftPhone = digits
                                validationError = null
                            },
                            label = { Text("WhatsApp / Mobile Number") },
                            placeholder = { Text("10-digit mobile number") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("profile_edit_whatsapp_input")
                        )
                        WardDropdownField(
                            selectedWard = draftArea,
                            onSelectWard = { draftArea = it },
                            label = "Tarapur Ward (01–17) or Rural / GP",
                            testTag = "profile_edit_ward_dropdown"
                        )
                        Surface(
                            color = colors.subtleSurface,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Available Community Volunteer",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.inkPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Tarapur residents ko madad ke liye dikhein",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.inkSecondary
                                    )
                                }
                                Switch(
                                    checked = draftVolunteer,
                                    onCheckedChange = { draftVolunteer = it },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = DeepForestGreen,
                                        checkedTrackColor = BrightLimeGreen
                                    ),
                                    modifier = Modifier.testTag("profile_edit_volunteer_switch")
                                )
                            }
                        }
                        if (!validationError.isNullOrBlank()) {
                            Text(validationError!!, style = MaterialTheme.typography.labelSmall, color = colors.errorFg)
                        }
                        Button(
                            onClick = {
                                val cleanName = draftName.trim()
                                val cleanDigits = draftPhone.filter { it.isDigit() }
                                when {
                                    cleanName.isEmpty() -> validationError = "Kripya apna Display Name darj karein."
                                    cleanDigits.isNotEmpty() && cleanDigits.length !in 10..15 ->
                                        validationError = "Mobile number 10–15 digits ka hona chahiye."
                                    else -> onSavePersonalInfo(cleanName, cleanDigits, draftArea, draftVolunteer) {
                                        isEditing = false
                                    }
                                }
                            },
                            enabled = !isSubmitting,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primaryActionBg,
                                contentColor = colors.primaryActionFg
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("profile_save_personal_info_btn")
                        ) {
                            Text(
                                text = if (isSubmitting) "Saving..." else "Save Personal Info",
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    } else {
                        Surface(
                            color = colors.subtleSurface,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, colors.cardBorder, RoundedCornerShape(16.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PersonalInfoRow("Display Name", resolvedName)
                                profile?.kycFullName?.takeIf { it.isNotBlank() }?.let {
                                    PersonalInfoRow("Legal Name (KYC)", it)
                                }
                                if (resolvedEmail.isNotBlank()) {
                                    PersonalInfoRow("Email", resolvedEmail)
                                }
                                val formattedPhone = when {
                                    resolvedPhone.isBlank() -> "Not added yet"
                                    resolvedPhone.length == 12 && resolvedPhone.startsWith("91") ->
                                        "+91 ${resolvedPhone.drop(2)}"
                                    resolvedPhone.length == 10 -> "+91 $resolvedPhone"
                                    else -> "+$resolvedPhone"
                                }
                                PersonalInfoRow(
                                    "WhatsApp / Mobile",
                                    formattedPhone
                                )
                                PersonalInfoRow("Ward / Locality", TarapurConstants.compactAreaTitle(resolvedArea))
                                PersonalInfoRow(
                                    "Volunteer Mode",
                                    if (resolvedVolunteer) "Available Volunteer ✓" else "Paused"
                                )
                                profile?.kycPrimarySkill?.takeIf { it.isNotBlank() }?.let {
                                    PersonalInfoRow("Primary Skill", it)
                                }
                                profile?.kycFullAddress?.takeIf { it.isNotBlank() }?.let {
                                    PersonalInfoRow("Saved Address", it)
                                }
                                val maskedIds = TarapurConstants.buildMaskedKycSummary(profile)
                                if (maskedIds.isNotBlank()) {
                                    PersonalInfoRow("Verified IDs", maskedIds)
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            VerificationStepBadge(status = profile?.kycStatus ?: "UNVERIFIED")
                            TextButton(
                                onClick = onOpenKycModal,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("profile_info_open_kyc_btn")
                            ) {
                                Text(
                                    text = "Update Full KYC / ID Docs",
                                    color = colors.headingAccent,
                                    fontWeight = FontWeight.Bold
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
private fun PersonalInfoRow(label: String, value: String) {
    val colors = LocalTarapurColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.labelSmall,
            color = colors.inkSecondary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(126.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = colors.inkPrimary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PostedHelpRequestsCard(
    myForumPostsState: UiState<List<ForumPost>>,
    myTasksState: UiState<List<HelpTask>>,
    incomingApplications: List<HelperApplication>,
    repliesByPostId: Map<String, List<ForumReply>>,
    isSubmitting: Boolean,
    onUpdateForumPostStatus: (postId: String, status: String) -> Unit,
    onDeleteForumPost: (postId: String) -> Unit,
    onEditTask: (HelpTask, String, String, Int, String, String, () -> Unit) -> Unit,
    onMarkTaskCompleted: (taskId: String) -> Unit,
    onDeleteTask: (taskId: String) -> Unit,
    onOpenForumTab: () -> Unit,
    onOpenCreateTask: () -> Unit,
    onOpenMyPostedTasksTab: () -> Unit
) {
    val colors = LocalTarapurColors.current
    var selectedFilter by rememberSaveable { mutableIntStateOf(0) } // 0=All, 1=Forum, 2=Tasks
    var editingTask by remember { mutableStateOf<HelpTask?>(null) }
    val forumPosts = (myForumPostsState as? UiState.Success)?.data.orEmpty()
    val tasks = (myTasksState as? UiState.Success)?.data.orEmpty()
    val isLoading = myForumPostsState is UiState.Loading || myTasksState is UiState.Loading
    val errorMsg = (myForumPostsState as? UiState.Error)?.message ?: (myTasksState as? UiState.Error)?.message

    val targetEditTask = editingTask
    if (targetEditTask != null) {
        EditPostedTaskDialog(
            task = targetEditTask,
            isSubmitting = isSubmitting,
            onDismiss = { editingTask = null },
            onSave = { title, desc, budget, endDate, area ->
                onEditTask(targetEditTask, title, desc, budget, endDate, area) {
                    editingTask = null
                }
            }
        )
    }

    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(22.dp))
            .testTag("profile_posted_requests_card")
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.limeTintBg)
                            .border(1.dp, colors.limeTintBorder, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Forum,
                            contentDescription = "My posted help requests",
                            tint = colors.headingAccent,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "My Posted Help Requests",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.inkPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "${forumPosts.size} Forum • ${tasks.size} Helper Tasks",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkSecondary
                        )
                    }
                }
                OutlinedButton(
                    onClick = onOpenForumTab,
                    border = BorderStroke(1.dp, colors.limeTintBorder),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier.height(48.dp).testTag("profile_new_forum_post_btn")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Open Community Forum", tint = colors.headingAccent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Forum", style = MaterialTheme.typography.labelMedium, color = colors.headingAccent, fontWeight = FontWeight.Bold)
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val tabs = listOf(
                    0 to "All (${forumPosts.size + tasks.size})",
                    1 to "Forum Requests (${forumPosts.size})",
                    2 to "Helper Tasks (${tasks.size})"
                )
                items(tabs.size) { idx ->
                    val (id, label) = tabs[idx]
                    FilterChip(
                        selected = selectedFilter == id,
                        onClick = { selectedFilter = id },
                        label = { Text(label, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.primaryActionBg,
                            selectedLabelColor = colors.primaryActionFg
                        ),
                        modifier = Modifier.testTag("profile_requests_filter_$id")
                    )
                }
            }

            when {
                isLoading && forumPosts.isEmpty() && tasks.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = colors.headingAccent, modifier = Modifier.size(26.dp))
                    }
                }
                errorMsg != null && forumPosts.isEmpty() && tasks.isEmpty() -> {
                    Text(errorMsg, style = MaterialTheme.typography.bodySmall, color = colors.errorFg)
                }
                (selectedFilter == 0 && forumPosts.isEmpty() && tasks.isEmpty()) ||
                    (selectedFilter == 1 && forumPosts.isEmpty()) ||
                    (selectedFilter == 2 && tasks.isEmpty()) -> {
                    Surface(
                        color = colors.subtleSurface,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, colors.cardBorder, RoundedCornerShape(16.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Abhi tak koi help request post nahi ki gayi hai.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkSecondary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = onOpenForumTab,
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.primaryActionBg, contentColor = colors.primaryActionFg),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("Forum Help Request", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = onOpenCreateTask,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("Create Task", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                else -> {
                    if (selectedFilter == 0 || selectedFilter == 1) {
                        forumPosts.forEach { post ->
                            val replyCount = repliesByPostId[post.id]?.size ?: 0
                            ProfileForumPostItem(
                                post = post,
                                replyCount = replyCount,
                                onUpdateStatus = { newStatus -> onUpdateForumPostStatus(post.id, newStatus) },
                                onDelete = { onDeleteForumPost(post.id) }
                            )
                        }
                    }
                    if (selectedFilter == 0 || selectedFilter == 2) {
                        tasks.forEach { task ->
                            val taskApps = incomingApplications.filter { it.taskId == task.id }
                            ProfileTaskItem(
                                task = task,
                                applicantCount = taskApps.size,
                                acceptedCount = taskApps.count { it.status == TarapurConstants.APP_STATUS_ACCEPTED },
                                onEdit = { editingTask = task },
                                onManageHelpers = onOpenMyPostedTasksTab,
                                onMarkCompleted = { onMarkTaskCompleted(task.id) },
                                onDelete = { onDeleteTask(task.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileForumPostItem(
    post: ForumPost,
    replyCount: Int,
    onUpdateStatus: (String) -> Unit,
    onDelete: () -> Unit
) {
    val colors = LocalTarapurColors.current
    val normalizedStatus = ForumConstants.normalizedPostStatus(post.status)
    val isCompleted = ForumConstants.isTerminalPostStatus(post.status)
    val dateLabel = remember(post.createdAt) {
        post.createdAt?.toDate()?.let { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(it.time)) }
            ?: "Just now"
    }

    Surface(
        color = colors.subtleSurface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(16.dp))
            .testTag("profile_forum_post_${post.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ForumCategoryTag(category = post.category)
                ForumPostStatusBadge(status = post.status)
            }
            Text(
                text = post.title,
                style = MaterialTheme.typography.titleSmall,
                color = colors.inkPrimary,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = post.description,
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            val replyLabel = if (replyCount == 1) "1 private reply" else "$replyCount private replies"
            Text(
                text = "${TarapurConstants.shortAreaLabel(post.area)} • $dateLabel • $replyLabel",
                style = MaterialTheme.typography.labelSmall,
                color = colors.inkTertiary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (normalizedStatus == ForumConstants.STATUS_PENDING) {
                    OutlinedButton(
                        onClick = { onUpdateStatus(ForumConstants.STATUS_IN_PROGRESS) },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Filled.Autorenew, contentDescription = "Mark in progress", modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("In Progress", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
                if (!isCompleted) {
                    Button(
                        onClick = { onUpdateStatus(ForumConstants.STATUS_COMPLETED) },
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primaryActionBg, contentColor = colors.primaryActionFg),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = "Mark completed", modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Completed", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.weight(1f))
                OutlinedButton(
                    onClick = onDelete,
                    border = BorderStroke(1.dp, colors.errorFg.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete forum post", tint = colors.errorFg, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun ProfileTaskItem(
    task: HelpTask,
    applicantCount: Int,
    acceptedCount: Int,
    onEdit: () -> Unit,
    onManageHelpers: () -> Unit,
    onMarkCompleted: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = LocalTarapurColors.current
    val (bg, fg) = when (task.status) {
        TarapurConstants.TASK_STATUS_APPROVED -> colors.successBg to colors.successFg
        TarapurConstants.TASK_STATUS_COMPLETED -> colors.limeTintBg to colors.headingAccent
        else -> colors.warningBg to colors.warningFg
    }
    Surface(
        color = colors.subtleSurface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(16.dp))
            .testTag("profile_task_${task.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = task.category,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.ExtraBold
                )
                Surface(color = bg, shape = RoundedCornerShape(50)) {
                    Text(
                        text = task.status.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = fg,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Text(task.title, style = MaterialTheme.typography.titleSmall, color = colors.inkPrimary, fontWeight = FontWeight.ExtraBold)
            val budgetLabel = if (task.category == TarapurConstants.CATEGORY_URGENT_BLOOD) "Blood: ${task.bloodGroup}" else "₹${task.budgetInr}"
            Text(
                text = "${TarapurConstants.shortAreaLabel(task.area)} • $budgetLabel • ${task.endDate}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.inkSecondary
            )

            if (applicantCount > 0) {
                Surface(
                    color = if (acceptedCount > 0) colors.limeTintBg else colors.cardSurface,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (acceptedCount > 0) colors.limeTintBorder else colors.cardBorder,
                            RoundedCornerShape(10.dp)
                        )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = "Helpers status",
                                tint = colors.headingAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = if (acceptedCount > 0) {
                                    "$acceptedCount Helper Accepted • Live Map Ready"
                                } else {
                                    "$applicantCount Helper(s) Applied — Accept in MyTasks"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (acceptedCount > 0) colors.limeTintFg else colors.inkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        TextButton(
                            onClick = onManageHelpers,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text(
                                text = if (acceptedCount > 0) "Track" else "Manage",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.headingAccent,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (task.status != TarapurConstants.TASK_STATUS_COMPLETED) {
                    OutlinedButton(
                        onClick = onEdit,
                        border = BorderStroke(1.dp, colors.limeTintBorder),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("profile_edit_task_${task.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "Edit task",
                            tint = colors.headingAccent,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Edit", style = MaterialTheme.typography.labelSmall, color = colors.headingAccent, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onMarkCompleted,
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primaryActionBg, contentColor = colors.primaryActionFg),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Complete", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.weight(1f))
                OutlinedButton(
                    onClick = onDelete,
                    border = BorderStroke(1.dp, colors.errorFg.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete task", tint = colors.errorFg, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun ActiveChatConversationsCard(
    conversationsState: UiState<List<ActiveForumConversation>>,
    onOpenPrivateChat: (ForumReply) -> Unit,
    onOpenForumTab: () -> Unit
) {
    val colors = LocalTarapurColors.current
    val conversations = (conversationsState as? UiState.Success)?.data.orEmpty()

    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(22.dp))
            .testTag("profile_active_chats_card")
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.limeTintBg)
                            .border(1.dp, colors.limeTintBorder, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Active private chat conversations",
                            tint = colors.headingAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Active Chat Conversations",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.inkPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "${conversations.size} active private 1-on-1 threads",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkSecondary
                        )
                    }
                }
            }

            when (conversationsState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = colors.headingAccent, modifier = Modifier.size(26.dp))
                    }
                }
                is UiState.Error -> {
                    Text(conversationsState.message, style = MaterialTheme.typography.bodySmall, color = colors.errorFg)
                }
                is UiState.Success -> {
                    if (conversations.isEmpty()) {
                        Surface(
                            color = colors.subtleSurface,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().border(1.dp, colors.cardBorder, RoundedCornerShape(16.dp))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Abhi koi active private conversation nahi hai. Forum me volunteer se judkar chat shuru karein.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkSecondary
                                )
                                Button(
                                    onClick = onOpenForumTab,
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.primaryActionBg, contentColor = colors.primaryActionFg),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("Open Community Forum", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        conversations.forEach { convo ->
                            ActiveChatConversationRow(
                                conversation = convo,
                                onOpenChat = { onOpenPrivateChat(convo.reply) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveChatConversationRow(
    conversation: ActiveForumConversation,
    onOpenChat: () -> Unit
) {
    val colors = LocalTarapurColors.current
    val reply = conversation.reply
    val snippet = reply.authorResponse.ifBlank { reply.message }
    val statusColor = if (reply.status == ForumConstants.REPLY_ACCEPTED) {
        colors.successBg to colors.successFg
    } else {
        colors.warningBg to colors.warningFg
    }

    Surface(
        color = colors.subtleSurface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(16.dp))
            .testTag("profile_chat_item_${reply.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ForumCategoryTag(category = conversation.category)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = colors.limeTintBg, shape = RoundedCornerShape(50)) {
                        Text(
                            text = if (conversation.isRequester) "Requester" else "Volunteer",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.headingAccent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Surface(color = statusColor.first, shape = RoundedCornerShape(50)) {
                        Text(
                            text = reply.status,
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor.second,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = conversation.partnerName,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.inkPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (conversation.partnerVerified) {
                    Icon(
                        imageVector = Icons.Filled.VerifiedUser,
                        contentDescription = "Verified Resident",
                        tint = colors.successFg,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Text(
                text = reply.postTitle,
                style = MaterialTheme.typography.labelLarge,
                color = colors.headingAccent,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = snippet,
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            HorizontalDivider(color = colors.cardBorder)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ForumPostStatusBadge(status = conversation.postStatus)
                Button(
                    onClick = onOpenChat,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryActionBg,
                        contentColor = colors.primaryActionFg
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("profile_open_chat_${reply.id}")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Open Chat", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}
