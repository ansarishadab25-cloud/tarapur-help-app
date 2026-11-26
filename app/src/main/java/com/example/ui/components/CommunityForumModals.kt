package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ForumConstants
import com.example.data.ForumPost
import com.example.data.ForumReply
import com.example.data.TarapurConstants
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LocalTarapurColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateForumPostSheet(
    defaultArea: String,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmitPost: (title: String, description: String, category: String, area: String, urgent: Boolean) -> Unit
) {
    val colors = LocalTarapurColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedCategory by remember { mutableStateOf(ForumConstants.CATEGORY_MEDICAL) }
    var selectedArea by remember {
        mutableStateOf(if (defaultArea in TarapurConstants.AREAS) defaultArea else TarapurConstants.AREAS.first())
    }
    var areaMenuExpanded by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var urgent by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.cardSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Post Community Help Request",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.inkPrimary
                    )
                    Text(
                        text = "मदद मांगें — पड़ोसी वॉलंटियर प्राइवेट रिप्लाई देंगे",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkSecondary
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("forum_create_close_btn")
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = colors.inkSecondary)
                }
            }

            // Privacy Guarantee Banner
            Surface(
                color = colors.limeTintBg,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.limeTintBorder.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Privacy protected",
                        tint = colors.headingAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Privacy Protected: Your phone number & email are never posted publicly. Volunteer replies stay strictly 1-on-1 between you and the volunteer.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkPrimary
                    )
                }
            }

            // Colorful Category Selection
            Text(
                text = "Category",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = colors.inkPrimary
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ForumConstants.CATEGORIES.forEach { category ->
                    val selected = selectedCategory == category
                    val style = rememberForumCategoryStyle(category)
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCategory = category },
                        leadingIcon = {
                            Icon(
                                imageVector = style.icon,
                                contentDescription = null,
                                tint = if (selected) style.containerColor else style.contentColor,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                text = category,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = style.containerColor.copy(alpha = 0.72f),
                            labelColor = style.contentColor,
                            selectedContainerColor = style.contentColor,
                            selectedLabelColor = style.containerColor
                        ),
                        modifier = Modifier.testTag("forum_create_cat_${category.lowercase().replace(" ", "_")}")
                    )
                }
            }

            // Ward / Area Picker
            Text(
                text = "Tarapur Ward / Area",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = colors.inkPrimary
            )
            Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    color = colors.subtleSurface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { areaMenuExpanded = true }
                        .testTag("forum_area_picker")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = TarapurConstants.compactAreaTitle(selectedArea),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.inkPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = "Select Ward",
                            tint = colors.inkSecondary
                        )
                    }
                }
                DropdownMenu(
                    expanded = areaMenuExpanded,
                    onDismissRequest = { areaMenuExpanded = false },
                    modifier = Modifier.heightIn(max = 320.dp)
                ) {
                    TarapurConstants.AREAS.forEach { area ->
                        DropdownMenuItem(
                            text = { Text(area, style = MaterialTheme.typography.bodySmall) },
                            onClick = {
                                selectedArea = area
                                areaMenuExpanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = {
                    if (it.length <= 120) {
                        title = it
                        validationError = null
                    }
                },
                label = { Text("Request Title (e.g., Need BP medicine delivery / Lost keys)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("forum_title_input"),
                shape = RoundedCornerShape(14.dp)
            )

            OutlinedTextField(
                value = description,
                onValueChange = {
                    if (it.length <= 600) {
                        description = it
                        validationError = null
                    }
                },
                label = { Text("Details (Avoid sharing personal phone/Aadhaar publicly)") },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("forum_description_input"),
                shape = RoundedCornerShape(14.dp)
            )

            // Urgent Switch
            Surface(
                color = colors.subtleSurface,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Mark as Urgent (ज़रूरी मदद)",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.inkPrimary
                        )
                        Text(
                            text = "Highlight at the top for nearby Tarapur volunteers",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkSecondary
                        )
                    }
                    Switch(
                        checked = urgent,
                        onCheckedChange = { urgent = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DeepForestGreen,
                            checkedTrackColor = BrightLimeGreen
                        ),
                        modifier = Modifier.testTag("forum_urgent_switch")
                    )
                }
            }

            if (validationError != null) {
                Text(
                    text = validationError.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.errorFg,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Button(
                onClick = {
                    val cleanTitle = title.trim()
                    val cleanDesc = description.trim()
                    when {
                        cleanTitle.length < 3 -> validationError = "Please enter a title (at least 3 characters)."
                        cleanDesc.length < 5 -> validationError = "Please describe how volunteers can help (at least 5 characters)."
                        else -> onSubmitPost(cleanTitle, cleanDesc, selectedCategory, selectedArea, urgent)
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
                    .testTag("forum_submit_post_btn")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = colors.primaryActionFg
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Posting securely...")
                } else {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Post Request Securely", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivateVolunteerReplySheet(
    post: ForumPost,
    defaultContactHint: String,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmitReply: (message: String, privateContactNote: String) -> Unit
) {
    val colors = LocalTarapurColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var message by remember { mutableStateOf("") }
    var privateContactNote by remember { mutableStateOf(defaultContactHint.take(120)) }
    var validationError by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.cardSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Send Private Volunteer Reply",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.inkPrimary
                    )
                    Text(
                        text = "To: ${post.authorName} • ${TarapurConstants.shortAreaLabel(post.area)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkSecondary
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("forum_reply_close_btn")
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = colors.inkSecondary)
                }
            }

            Surface(
                color = colors.subtleSurface,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = post.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.inkPrimary
                    )
                    Text(
                        text = post.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkSecondary
                    )
                }
            }

            Surface(
                color = colors.limeTintBg,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.limeTintBorder.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PrivacyTip,
                        contentDescription = "Private thread",
                        tint = colors.headingAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Strictly Private: Only ${post.authorName} and you can read this reply. Other forum users cannot view your message or contact note.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkPrimary
                    )
                }
            }

            OutlinedTextField(
                value = message,
                onValueChange = {
                    if (it.length <= 500) {
                        message = it
                        validationError = null
                    }
                },
                label = { Text("How can you help? (e.g., Main 15 min me dawai la sakta hoon)") },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("forum_reply_message_input"),
                shape = RoundedCornerShape(14.dp)
            )

            OutlinedTextField(
                value = privateContactNote,
                onValueChange = {
                    if (it.length <= 120) {
                        privateContactNote = it
                    }
                },
                label = { Text("Private Contact / Landmark Note (Optional — shared only with ${post.authorName})") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("forum_reply_contact_input"),
                shape = RoundedCornerShape(14.dp)
            )

            if (validationError != null) {
                Text(
                    text = validationError.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.errorFg,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Button(
                onClick = {
                    val cleanMsg = message.trim()
                    if (cleanMsg.length < 3) {
                        validationError = "Please write a short helpful message (at least 3 characters)."
                    } else {
                        onSubmitReply(cleanMsg, privateContactNote.trim())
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
                    .testTag("forum_submit_reply_btn")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = colors.primaryActionFg
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Sending privately...")
                } else {
                    Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Send Private Reply", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivateRepliesThreadSheet(
    post: ForumPost,
    replies: List<ForumReply>,
    currentUserId: String,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onOpenPrivateChat: (ForumReply) -> Unit,
    onAuthorRespond: (replyId: String, responseText: String, newStatus: String) -> Unit,
    onDeleteReply: (replyId: String) -> Unit
) {
    val colors = LocalTarapurColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isPostAuthor = post.userId == currentUserId

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.cardSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isPostAuthor) "Private Volunteer Replies" else "Your Private Reply Thread",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.inkPrimary
                    )
                    Text(
                        text = post.title,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkSecondary
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("forum_thread_close_btn")
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = colors.inkSecondary)
                }
            }

            Surface(
                color = colors.limeTintBg,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Lock, contentDescription = null, tint = colors.headingAccent, modifier = Modifier.size(16.dp))
                    Text(
                        text = if (isPostAuthor) {
                            "Each reply below is a private 1-on-1 channel visible only to you and that volunteer."
                        } else {
                            "Only ${post.authorName} and you can view this private thread."
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.inkPrimary
                    )
                }
            }

            if (replies.isEmpty()) {
                Surface(
                    color = colors.subtleSurface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "No private replies yet",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.inkPrimary
                        )
                        Text(
                            text = "Nearby Tarapur volunteers can offer help privately. Their responses will appear securely here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkSecondary
                        )
                    }
                }
            } else {
                replies.forEach { reply ->
                    PrivateReplyItemCard(
                        reply = reply,
                        isPostAuthor = isPostAuthor,
                        isSubmitting = isSubmitting,
                        onOpenPrivateChat = { onOpenPrivateChat(reply) },
                        onAuthorRespond = onAuthorRespond,
                        onDeleteReply = onDeleteReply
                    )
                }
            }
        }
    }
}

@Composable
private fun PrivateReplyItemCard(
    reply: ForumReply,
    isPostAuthor: Boolean,
    isSubmitting: Boolean,
    onOpenPrivateChat: () -> Unit,
    onAuthorRespond: (replyId: String, responseText: String, newStatus: String) -> Unit,
    onDeleteReply: (replyId: String) -> Unit
) {
    val colors = LocalTarapurColors.current
    var draftResponse by remember(reply.id, reply.authorResponse) { mutableStateOf(reply.authorResponse) }
    val isTerminal = reply.status == ForumConstants.REPLY_COMPLETED || reply.status == ForumConstants.REPLY_DECLINED

    val (statusBg, statusFg, statusLabel) = when (reply.status) {
        ForumConstants.REPLY_ACCEPTED -> Triple(colors.successBg, colors.successFg, "Accepted")
        ForumConstants.REPLY_COMPLETED -> Triple(colors.limeTintBg, colors.headingAccent, "Completed")
        ForumConstants.REPLY_DECLINED -> Triple(colors.errorBg, colors.errorFg, "Declined")
        else -> Triple(colors.warningBg, colors.warningFg, "Pending")
    }

    Surface(
        color = colors.subtleSurface,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = reply.volunteerName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.inkPrimary
                        )
                        if (reply.volunteerKycStatus == "VERIFIED") {
                            Icon(
                                imageVector = Icons.Filled.VerifiedUser,
                                contentDescription = "Verified Tarapur Helper",
                                tint = colors.successFg,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    if (reply.volunteerArea.isNotBlank()) {
                        Text(
                            text = TarapurConstants.shortAreaLabel(reply.volunteerArea),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkSecondary
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(statusBg)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = statusFg
                        )
                    }
                    IconButton(
                        onClick = { onDeleteReply(reply.id) },
                        modifier = Modifier.testTag("forum_delete_reply_${reply.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Delete private reply",
                            tint = colors.inkSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Text(
                text = reply.message,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkPrimary
            )

            if (reply.privateContactNote.isNotBlank()) {
                Surface(
                    color = colors.cardSurface,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Private contact note",
                            tint = colors.headingAccent,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Private Contact: ${reply.privateContactNote}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.inkPrimary
                        )
                    }
                }
            }

            // Direct 1-on-1 Private Chat launcher
            Button(
                onClick = onOpenPrivateChat,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.limeTintBg,
                    contentColor = colors.headingAccent
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("forum_open_chat_${reply.id}")
            ) {
                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isPostAuthor) "Open Private Chat with ${reply.volunteerName}" else "Open Private Chat with Requester",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            if (reply.authorResponse.isNotBlank()) {
                HorizontalDivider(color = colors.cardBorder)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (isPostAuthor) "Your Private Reply:" else "Resident's Private Reply:",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.headingAccent
                    )
                    Text(
                        text = reply.authorResponse,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkPrimary
                    )
                }
            }

            if (isPostAuthor && !isTerminal) {
                HorizontalDivider(color = colors.cardBorder)
                OutlinedTextField(
                    value = draftResponse,
                    onValueChange = { if (it.length <= 400) draftResponse = it },
                    label = { Text("Private reply to ${reply.volunteerName} (address / timing / thanks)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("forum_author_response_input_${reply.id}"),
                    shape = RoundedCornerShape(12.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (reply.status == ForumConstants.REPLY_PENDING) {
                        Button(
                            onClick = {
                                onAuthorRespond(reply.id, draftResponse.trim(), ForumConstants.REPLY_ACCEPTED)
                            },
                            enabled = !isSubmitting,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primaryActionBg,
                                contentColor = colors.primaryActionFg
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("forum_accept_reply_${reply.id}")
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Accept & Reply", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                onAuthorRespond(reply.id, draftResponse.trim(), ForumConstants.REPLY_DECLINED)
                            },
                            enabled = !isSubmitting,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("forum_decline_reply_${reply.id}")
                        ) {
                            Text("Decline", style = MaterialTheme.typography.labelMedium, color = colors.errorFg)
                        }
                    } else if (reply.status == ForumConstants.REPLY_ACCEPTED) {
                        Button(
                            onClick = {
                                onAuthorRespond(reply.id, draftResponse.trim(), ForumConstants.REPLY_COMPLETED)
                            },
                            enabled = !isSubmitting,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primaryActionBg,
                                contentColor = colors.primaryActionFg
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("forum_complete_reply_${reply.id}")
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Mark Help Completed", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
