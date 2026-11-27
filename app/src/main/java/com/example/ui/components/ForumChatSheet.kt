package com.example.ui.components

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Elderly
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ForumChatMessage
import com.example.data.ForumConstants
import com.example.data.ForumReply
import com.example.ui.UiState
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.CatDocumentsBg
import com.example.ui.theme.CatDocumentsFg
import com.example.ui.theme.CatElderlyBg
import com.example.ui.theme.CatElderlyFg
import com.example.ui.theme.CatErrandsBg
import com.example.ui.theme.CatErrandsFg
import com.example.ui.theme.CatLostFoundBg
import com.example.ui.theme.CatLostFoundFg
import com.example.ui.theme.CatMedicalBg
import com.example.ui.theme.CatMedicalFg
import com.example.ui.theme.DarkCatDocumentsBg
import com.example.ui.theme.DarkCatDocumentsFg
import com.example.ui.theme.DarkCatElderlyBg
import com.example.ui.theme.DarkCatElderlyFg
import com.example.ui.theme.DarkCatErrandsBg
import com.example.ui.theme.DarkCatErrandsFg
import com.example.ui.theme.DarkCatLostFoundBg
import com.example.ui.theme.DarkCatLostFoundFg
import com.example.ui.theme.DarkCatMedicalBg
import com.example.ui.theme.DarkCatMedicalFg
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ForumCategoryStyle(
    val displayLabel: String,
    val icon: ImageVector,
    val containerColor: Color,
    val contentColor: Color
)

@Composable
fun rememberForumCategoryStyle(category: String): ForumCategoryStyle {
    val colors = LocalTarapurColors.current
    val normalized = ForumConstants.normalizedCategory(category)
    return when (normalized) {
        ForumConstants.CATEGORY_MEDICAL -> ForumCategoryStyle(
            displayLabel = ForumConstants.CATEGORY_MEDICAL,
            icon = Icons.Filled.MedicalServices,
            containerColor = if (colors.isDark) DarkCatMedicalBg else CatMedicalBg,
            contentColor = if (colors.isDark) DarkCatMedicalFg else CatMedicalFg
        )
        ForumConstants.CATEGORY_ERRANDS -> ForumCategoryStyle(
            displayLabel = ForumConstants.CATEGORY_ERRANDS,
            icon = Icons.Filled.LocalShipping,
            containerColor = if (colors.isDark) DarkCatErrandsBg else CatErrandsBg,
            contentColor = if (colors.isDark) DarkCatErrandsFg else CatErrandsFg
        )
        ForumConstants.CATEGORY_LOST_FOUND -> ForumCategoryStyle(
            displayLabel = ForumConstants.CATEGORY_LOST_FOUND,
            icon = Icons.Filled.Search,
            containerColor = if (colors.isDark) DarkCatLostFoundBg else CatLostFoundBg,
            contentColor = if (colors.isDark) DarkCatLostFoundFg else CatLostFoundFg
        )
        ForumConstants.CATEGORY_ELDERLY_CARE -> ForumCategoryStyle(
            displayLabel = ForumConstants.CATEGORY_ELDERLY_CARE,
            icon = Icons.Filled.Elderly,
            containerColor = if (colors.isDark) DarkCatElderlyBg else CatElderlyBg,
            contentColor = if (colors.isDark) DarkCatElderlyFg else CatElderlyFg
        )
        ForumConstants.CATEGORY_DOCUMENTS -> ForumCategoryStyle(
            displayLabel = ForumConstants.CATEGORY_DOCUMENTS,
            icon = Icons.Filled.Description,
            containerColor = if (colors.isDark) DarkCatDocumentsBg else CatDocumentsBg,
            contentColor = if (colors.isDark) DarkCatDocumentsFg else CatDocumentsFg
        )
        else -> ForumCategoryStyle(
            displayLabel = ForumConstants.CATEGORY_GENERAL_HELP,
            icon = Icons.Filled.VolunteerActivism,
            containerColor = colors.limeTintBg,
            contentColor = colors.headingAccent
        )
    }
}

@Composable
fun ForumCategoryTag(
    category: String,
    modifier: Modifier = Modifier
) {
    val style = rememberForumCategoryStyle(category)
    Surface(
        color = style.containerColor,
        shape = RoundedCornerShape(50),
        modifier = modifier.border(
            width = 1.dp,
            color = style.contentColor.copy(alpha = 0.28f),
            shape = RoundedCornerShape(50)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = style.icon,
                contentDescription = style.displayLabel,
                tint = style.contentColor,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = style.displayLabel,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = style.contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ForumPostStatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalTarapurColors.current
    val normalized = ForumConstants.normalizedPostStatus(status)
    val (bg, fg, icon) = when (normalized) {
        ForumConstants.STATUS_COMPLETED -> Triple(colors.successBg, colors.successFg, Icons.Filled.CheckCircle)
        ForumConstants.STATUS_IN_PROGRESS -> Triple(
            if (colors.isDark) DarkCatErrandsBg else CatErrandsBg,
            if (colors.isDark) DarkCatErrandsFg else CatErrandsFg,
            Icons.Filled.Autorenew
        )
        else -> Triple(colors.warningBg, colors.warningFg, Icons.Filled.Schedule)
    }

    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        modifier = modifier.border(
            width = 1.dp,
            color = fg.copy(alpha = 0.25f),
            shape = RoundedCornerShape(50)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = normalized,
                tint = fg,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = normalized,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = fg
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForumPrivateChatSheet(
    reply: ForumReply,
    currentUserId: String,
    messagesState: UiState<List<ForumChatMessage>>,
    isSending: Boolean,
    onDismiss: () -> Unit,
    onSendMessage: (String) -> Unit
) {
    BackHandler(onBack = onDismiss)
    val colors = LocalTarapurColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val listState = rememberLazyListState()
    var draftMessage by remember(reply.id) { mutableStateOf("") }

    val isPostAuthor = currentUserId == reply.postAuthorId
    val partnerLabel = if (isPostAuthor) reply.volunteerName else "Help Requester"
    val isThreadClosed = reply.status == ForumConstants.REPLY_DECLINED || reply.status == ForumConstants.REPLY_COMPLETED
    val messages = (messagesState as? UiState.Success)?.data.orEmpty()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.cardSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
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
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Private Chat",
                            tint = colors.headingAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = partnerLabel,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.inkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isPostAuthor && reply.volunteerKycStatus == "VERIFIED") {
                            Icon(
                                imageVector = Icons.Filled.VerifiedUser,
                                contentDescription = "Verified Volunteer",
                                tint = colors.successFg,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Text(
                        text = reply.postTitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("forum_chat_close_btn")
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close private chat", tint = colors.inkSecondary)
                }
            }

            // Privacy indicator banner
            Surface(
                color = colors.limeTintBg,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = colors.headingAccent,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = stringResource(R.string.forum_private_chat_notice),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkPrimary
                    )
                }
            }

            // Messages list
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 200.dp, max = 360.dp)
                    .testTag("forum_chat_messages_list"),
                contentPadding = PaddingValues(vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Initial volunteer offer pinned as context at top of chat
                item(key = "initial_offer") {
                    Surface(
                        color = colors.subtleSurface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${reply.volunteerName} offered help:",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.headingAccent
                            )
                            Text(
                                text = reply.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkPrimary
                            )
                            if (reply.privateContactNote.isNotBlank()) {
                                Text(
                                    text = "Contact note: ${reply.privateContactNote}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.inkSecondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                when (messagesState) {
                    is UiState.Loading -> {
                        item(key = "chat_loading") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = colors.headingAccent,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }

                    is UiState.Error -> {
                        item(key = "chat_error") {
                            Text(
                                text = messagesState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.errorFg,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }

                    is UiState.Success -> {
                        if (messages.isEmpty()) {
                            item(key = "chat_empty") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 20.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Start coordinating pickup, timing, or landmark privately here.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.inkSecondary
                                    )
                                }
                            }
                        } else {
                            items(messages, key = { it.id }) { msg ->
                                PrivateChatBubble(
                                    message = msg,
                                    isMine = msg.senderId == currentUserId
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = colors.cardBorder)

            // Message composer
            if (isThreadClosed) {
                Surface(
                    color = colors.subtleSurface,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "This private thread is marked ${reply.status.lowercase().replaceFirstChar { it.uppercase() }}. New messages are disabled.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkSecondary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = draftMessage,
                        onValueChange = { if (it.length <= 500) draftMessage = it },
                        placeholder = { Text("Write a private message...") },
                        maxLines = 3,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("forum_chat_message_input")
                    )
                    IconButton(
                        onClick = {
                            val text = draftMessage.trim()
                            if (text.isNotEmpty() && !isSending) {
                                onSendMessage(text)
                                draftMessage = ""
                            }
                        },
                        enabled = draftMessage.isNotBlank() && !isSending,
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(
                                if (draftMessage.isNotBlank() && !isSending) DeepForestGreen else colors.subtleSurface
                            )
                            .testTag("forum_chat_send_btn")
                    ) {
                        if (isSending) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = BrightLimeGreen
                            )
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send private message",
                                tint = if (draftMessage.isNotBlank()) BrightLimeGreen else colors.inkTertiary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrivateChatBubble(
    message: ForumChatMessage,
    isMine: Boolean
) {
    val colors = LocalTarapurColors.current
    val timeText = remember(message.createdAt) {
        val millis = message.createdAt?.toDate()?.time
        if (millis != null) {
            SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(millis))
        } else {
            "Sending..."
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = if (isMine) DeepForestGreen else colors.subtleSurface,
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isMine) 16.dp else 4.dp,
                bottomEnd = if (isMine) 4.dp else 16.dp
            ),
            modifier = Modifier
                .widthIn(max = 280.dp)
                .border(
                    width = 1.dp,
                    color = if (isMine) BrightLimeGreen.copy(alpha = 0.25f) else colors.cardBorder,
                    shape = RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (isMine) 16.dp else 4.dp,
                        bottomEnd = if (isMine) 4.dp else 16.dp
                    )
                )
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                if (!isMine) {
                    Text(
                        text = message.senderName,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.headingAccent
                    )
                }
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isMine) PureWhite else colors.inkPrimary
                )
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isMine) BrightLimeGreen.copy(alpha = 0.85f) else colors.inkTertiary,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}
