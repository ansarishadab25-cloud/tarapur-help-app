package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MarkChatUnread
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ForumChatMessage
import com.example.data.ForumConstants
import com.example.data.ForumPost
import com.example.data.ForumReply
import com.example.data.ForumVolunteer
import com.example.data.TarapurConstants
import com.example.data.UserProfile
import com.example.ui.ForumScopeFilter
import com.example.ui.UiState
import com.example.ui.components.CreateForumPostSheet
import com.example.ui.components.ForumCategoryTag
import com.example.ui.components.ForumMinimalProfileCard
import com.example.ui.components.ForumPostStatusBadge
import com.example.ui.components.ForumPrivateChatSheet
import com.example.ui.components.PrivateRepliesThreadSheet
import com.example.ui.components.PrivateVolunteerReplySheet
import com.example.ui.components.rememberForumCategoryStyle
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestElevated
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityForumScreen(
    isGuest: Boolean,
    currentUserId: String?,
    userProfile: UserProfile?,
    authDisplayName: String,
    forumPostsState: UiState<List<ForumPost>>,
    repliesByPostId: Map<String, List<ForumReply>>,
    availableVolunteers: List<ForumVolunteer>,
    activeChatReply: ForumReply?,
    activeChatMessagesState: UiState<List<ForumChatMessage>>,
    isSendingChatMessage: Boolean,
    searchQuery: String,
    selectedCategory: String,
    selectedScope: ForumScopeFilter,
    isRefreshing: Boolean,
    isSubmitting: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onCategoryFilterChange: (String) -> Unit,
    onScopeFilterChange: (ForumScopeFilter) -> Unit,
    onRefresh: () -> Unit,
    onNavigateBack: () -> Unit,
    onOpenLogin: () -> Unit,
    onSaveForumProfile: (displayName: String, availableVolunteer: Boolean) -> Unit,
    onCreatePost: (title: String, description: String, category: String, area: String, urgent: Boolean, onSuccess: () -> Unit) -> Unit,
    onUpdatePostStatus: (postId: String, status: String) -> Unit,
    onDeletePost: (postId: String) -> Unit,
    onSendPrivateReply: (post: ForumPost, message: String, privateContactNote: String, onSuccess: () -> Unit) -> Unit,
    onRespondToPrivateReply: (replyId: String, authorResponse: String, newStatus: String) -> Unit,
    onDeleteReply: (replyId: String) -> Unit,
    onOpenPrivateChat: (ForumReply) -> Unit,
    onClosePrivateChat: () -> Unit,
    onSendChatMessage: (reply: ForumReply, text: String) -> Unit,
    bottomContentPadding: Dp = 92.dp
) {
    val colors = LocalTarapurColors.current
    var showCreatePostSheet by remember { mutableStateOf(false) }
    var replyingToPost by remember { mutableStateOf<ForumPost?>(null) }
    var viewingThreadPostId by remember { mutableStateOf<String?>(null) }

    val allPosts = (forumPostsState as? UiState.Success)?.data.orEmpty()
    val viewingThreadPost = remember(allPosts, viewingThreadPostId) {
        allPosts.firstOrNull { it.id == viewingThreadPostId }
    }

    if (showCreatePostSheet && !isGuest) {
        CreateForumPostSheet(
            defaultArea = userProfile?.preferredArea ?: TarapurConstants.AREAS.first(),
            isSubmitting = isSubmitting,
            onDismiss = { showCreatePostSheet = false },
            onSubmitPost = { title, description, category, area, urgent ->
                onCreatePost(title, description, category, area, urgent) {
                    showCreatePostSheet = false
                }
            }
        )
    }

    val targetReplyPost = replyingToPost
    if (targetReplyPost != null && !isGuest) {
        PrivateVolunteerReplySheet(
            post = targetReplyPost,
            defaultContactHint = userProfile?.whatsappNumber.orEmpty(),
            isSubmitting = isSubmitting,
            onDismiss = { replyingToPost = null },
            onSubmitReply = { message, contactNote ->
                onSendPrivateReply(targetReplyPost, message, contactNote) {
                    replyingToPost = null
                    viewingThreadPostId = targetReplyPost.id
                }
            }
        )
    }

    if (viewingThreadPost != null && !isGuest && !currentUserId.isNullOrBlank()) {
        PrivateRepliesThreadSheet(
            post = viewingThreadPost,
            replies = repliesByPostId[viewingThreadPost.id].orEmpty(),
            currentUserId = currentUserId,
            isSubmitting = isSubmitting,
            onDismiss = { viewingThreadPostId = null },
            onOpenPrivateChat = { selectedReply ->
                viewingThreadPostId = null
                onOpenPrivateChat(selectedReply)
            },
            onAuthorRespond = { replyId, responseText, newStatus ->
                onRespondToPrivateReply(replyId, responseText, newStatus)
            },
            onDeleteReply = onDeleteReply
        )
    }

    if (activeChatReply != null && !isGuest && !currentUserId.isNullOrBlank()) {
        ForumPrivateChatSheet(
            reply = activeChatReply,
            currentUserId = currentUserId,
            messagesState = activeChatMessagesState,
            isSending = isSendingChatMessage,
            onDismiss = onClosePrivateChat,
            onSendMessage = { text -> onSendChatMessage(activeChatReply, text) }
        )
    }

    if (isGuest) {
        ForumGuestPrivacyGate(
            onNavigateBack = onNavigateBack,
            onOpenLogin = onOpenLogin,
            bottomContentPadding = bottomContentPadding
        )
        return
    }

    val openPostsCount = remember(allPosts) {
        allPosts.count { !ForumConstants.isTerminalPostStatus(it.status) }
    }
    val myPrivateThreadsCount = remember(repliesByPostId) {
        repliesByPostId.values.sumOf { it.size }
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("forum_lazy_column"),
            contentPadding = PaddingValues(bottom = bottomContentPadding + 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Deep Forest Civic Hero Header
            item(key = "forum_header") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                        .background(DeepForestGreen)
                        .statusBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 680.dp)
                            .align(Alignment.Center),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                IconButton(
                                    onClick = onNavigateBack,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(ForestElevated)
                                        .testTag("forum_back_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = PureWhite
                                    )
                                }
                                Column {
                                    Text(
                                        text = stringResource(R.string.forum_title),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = PureWhite
                                    )
                                    Text(
                                        text = stringResource(R.string.forum_subtitle),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PureWhite.copy(alpha = 0.78f)
                                    )
                                }
                            }

                            Surface(
                                color = BrightLimeGreen.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.border(
                                    1.dp,
                                    BrightLimeGreen.copy(alpha = 0.5f),
                                    RoundedCornerShape(50)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Shield,
                                        contentDescription = "Private & Secure",
                                        tint = BrightLimeGreen,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Private",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = BrightLimeGreen
                                    )
                                }
                            }
                        }

                        // Compact stats & primary CTA
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = ForestElevated,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                    Text(
                                        text = "$openPostsCount",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = BrightLimeGreen
                                    )
                                    Text(
                                        text = "Open Requests",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PureWhite.copy(alpha = 0.78f)
                                    )
                                }
                            }

                            Surface(
                                color = ForestElevated,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                    Text(
                                        text = "$myPrivateThreadsCount",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = BrightLimeGreen
                                    )
                                    Text(
                                        text = "Private Replies",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PureWhite.copy(alpha = 0.78f)
                                    )
                                }
                            }

                            Button(
                                onClick = { showCreatePostSheet = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BrightLimeGreen,
                                    contentColor = DeepForestGreen
                                ),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .height(54.dp)
                                    .testTag("forum_create_post_btn")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Post Help", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            // Minimal Forum Profile (Display Name + Available Volunteer toggle + Available Volunteers strip)
            item(key = "forum_minimal_profile") {
                ForumMinimalProfileCard(
                    userProfile = userProfile,
                    authDisplayName = authDisplayName,
                    availableVolunteers = availableVolunteers,
                    isSubmitting = isSubmitting,
                    onSaveForumProfile = onSaveForumProfile,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Search & Privacy Info Bar
            item(key = "forum_controls") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = { Text("Search medicine, lost item, ward...") },
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = "Search forum", tint = colors.inkSecondary)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("forum_search_input")
                    )

                    // Scope filter row
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(ForumScopeFilter.entries) { scope ->
                            val selected = selectedScope == scope
                            FilterChip(
                                selected = selected,
                                onClick = { onScopeFilterChange(scope) },
                                label = {
                                    val countSuffix = if (scope == ForumScopeFilter.MY_REPLIES && myPrivateThreadsCount > 0) {
                                        " ($myPrivateThreadsCount)"
                                    } else {
                                        ""
                                    }
                                    Text("${scope.label}$countSuffix", style = MaterialTheme.typography.labelMedium)
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepForestGreen,
                                    selectedLabelColor = BrightLimeGreen
                                ),
                                modifier = Modifier.testTag("forum_scope_${scope.name.lowercase()}")
                            )
                        }
                    }

                    // Colorful Category filter chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val categories = listOf("All") + ForumConstants.CATEGORIES
                        items(categories) { category ->
                            val selected = selectedCategory == category
                            if (category == "All") {
                                FilterChip(
                                    selected = selected,
                                    onClick = { onCategoryFilterChange(category) },
                                    label = { Text("All Categories", style = MaterialTheme.typography.labelMedium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = colors.limeTintBg,
                                        selectedLabelColor = colors.headingAccent
                                    ),
                                    modifier = Modifier.testTag("forum_cat_all")
                                )
                            } else {
                                val catStyle = rememberForumCategoryStyle(category)
                                FilterChip(
                                    selected = selected,
                                    onClick = { onCategoryFilterChange(category) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = catStyle.icon,
                                            contentDescription = null,
                                            tint = if (selected) catStyle.containerColor else catStyle.contentColor,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    },
                                    label = { Text(category, style = MaterialTheme.typography.labelMedium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = catStyle.containerColor.copy(alpha = 0.65f),
                                        labelColor = catStyle.contentColor,
                                        selectedContainerColor = catStyle.contentColor,
                                        selectedLabelColor = catStyle.containerColor
                                    ),
                                    modifier = Modifier.testTag("forum_cat_${category.lowercase().replace(" ", "_")}")
                                )
                            }
                        }
                    }
                }
            }

            // Posts Feed Content
            when (forumPostsState) {
                is UiState.Loading -> {
                    item(key = "forum_loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(color = colors.headingAccent)
                                Text(
                                    text = "Loading verified Tarapur help requests...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkSecondary
                                )
                            }
                        }
                    }
                }

                is UiState.Error -> {
                    item(key = "forum_error") {
                        Surface(
                            color = colors.errorBg,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Could not load forum right now",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.errorFg
                                )
                                Text(
                                    text = forumPostsState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkPrimary
                                )
                                OutlinedButton(
                                    onClick = onRefresh,
                                    modifier = Modifier.testTag("forum_retry_btn")
                                ) {
                                    Text("Retry")
                                }
                            }
                        }
                    }
                }

                is UiState.Success -> {
                    val posts = forumPostsState.data
                    if (posts.isEmpty()) {
                        item(key = "forum_empty") {
                            Surface(
                                color = colors.cardSurface,
                                shape = RoundedCornerShape(22.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .border(1.dp, colors.cardBorder, RoundedCornerShape(22.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                            .background(colors.limeTintBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Forum,
                                            contentDescription = null,
                                            tint = colors.headingAccent,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                    Text(
                                        text = "No help requests match your filter",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = colors.inkPrimary
                                    )
                                    Text(
                                        text = "Need medicine delivery, lost item help, or elderly support in Tarapur? Post a request and verified local volunteers can reply privately.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.inkSecondary
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Button(
                                        onClick = { showCreatePostSheet = true },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = colors.primaryActionBg,
                                            contentColor = colors.primaryActionFg
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("forum_empty_post_btn")
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(stringResource(R.string.forum_post_request), fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    } else {
                        items(posts, key = { it.id }) { post ->
                            val postReplies = repliesByPostId[post.id].orEmpty()
                            ForumPostCard(
                                post = post,
                                currentUserId = currentUserId.orEmpty(),
                                myAccessibleReplies = postReplies,
                                onOfferPrivateHelp = { replyingToPost = post },
                                onOpenPrivateThread = { viewingThreadPostId = post.id },
                                onOpenDirectChat = onOpenPrivateChat,
                                onUpdateStatus = { newStatus -> onUpdatePostStatus(post.id, newStatus) },
                                onDeletePost = { onDeletePost(post.id) },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ForumPostCard(
    post: ForumPost,
    currentUserId: String,
    myAccessibleReplies: List<ForumReply>,
    onOfferPrivateHelp: () -> Unit,
    onOpenPrivateThread: () -> Unit,
    onOpenDirectChat: (ForumReply) -> Unit,
    onUpdateStatus: (String) -> Unit,
    onDeletePost: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalTarapurColors.current
    val isOwner = post.userId == currentUserId
    val normalizedStatus = ForumConstants.normalizedPostStatus(post.status)
    val isCompleted = ForumConstants.isTerminalPostStatus(post.status)
    val myExistingVolunteerReply = remember(myAccessibleReplies, currentUserId) {
        myAccessibleReplies.firstOrNull { it.volunteerId == currentUserId }
    }
    val dateText = remember(post.createdAt) {
        val millis = post.createdAt?.toDate()?.time
        if (millis != null) {
            SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(millis))
        } else {
            "Just now"
        }
    }

    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = if (post.urgent && !isCompleted) 1.5.dp else 1.dp,
                color = if (post.urgent && !isCompleted) colors.errorFg.copy(alpha = 0.45f) else colors.cardBorder,
                shape = RoundedCornerShape(20.dp)
            )
            .testTag("forum_post_card_${post.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Colorful Category Tag + Urgent + Status Badge Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    ForumCategoryTag(
                        category = post.category,
                        modifier = Modifier.testTag("forum_post_category_${post.id}")
                    )

                    if (post.urgent && !isCompleted) {
                        Surface(
                            color = colors.errorBg,
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PriorityHigh,
                                    contentDescription = "Urgent",
                                    tint = colors.errorFg,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "URGENT",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colors.errorFg
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.width(6.dp))
                ForumPostStatusBadge(
                    status = post.status,
                    modifier = Modifier.testTag("forum_post_status_${post.id}")
                )
            }

            // Title & Description
            Text(
                text = post.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = colors.inkPrimary
            )
            Text(
                text = post.description,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkSecondary
            )

            // Author & Ward Metadata
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = colors.headingAccent,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "${TarapurConstants.shortAreaLabel(post.area)} • ${post.authorName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (post.authorKycStatus == "VERIFIED") {
                        Icon(
                            imageVector = Icons.Filled.VerifiedUser,
                            contentDescription = "Verified Resident",
                            tint = colors.successFg,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkTertiary
                )
            }

            // Privacy indicator strip
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.subtleSurface)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "Private replies",
                    tint = colors.headingAccent,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = if (isOwner) {
                        "Your post • ${myAccessibleReplies.size} private volunteer ${if (myAccessibleReplies.size == 1) "chat" else "chats"}"
                    } else if (myExistingVolunteerReply != null) {
                        "Private chat active (${myExistingVolunteerReply.status.lowercase().replaceFirstChar { it.uppercase() }})"
                    } else {
                        "Replies & chat stay strictly private between ${post.authorName} & volunteer"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkSecondary
                )
            }

            // Action Buttons
            if (isOwner) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onOpenPrivateThread,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primaryActionBg,
                                contentColor = colors.primaryActionFg
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("forum_view_replies_${post.id}")
                        ) {
                            Icon(Icons.Filled.MarkChatUnread, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Private Chats (${myAccessibleReplies.size})",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(
                            onClick = onDeletePost,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("forum_delete_post_${post.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Delete help request",
                                tint = colors.errorFg
                            )
                        }
                    }

                    if (!isCompleted) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (normalizedStatus == ForumConstants.STATUS_PENDING) {
                                OutlinedButton(
                                    onClick = { onUpdateStatus(ForumConstants.STATUS_IN_PROGRESS) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("forum_in_progress_post_${post.id}")
                                ) {
                                    Icon(Icons.Filled.Autorenew, contentDescription = null, modifier = Modifier.size(16.dp), tint = colors.headingAccent)
                                    Spacer(Modifier.width(5.dp))
                                    Text("In Progress", style = MaterialTheme.typography.labelMedium, color = colors.headingAccent)
                                }
                            }
                            OutlinedButton(
                                onClick = { onUpdateStatus(ForumConstants.STATUS_COMPLETED) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("forum_complete_post_${post.id}")
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp), tint = colors.successFg)
                                Spacer(Modifier.width(5.dp))
                                Text("Mark Completed", style = MaterialTheme.typography.labelMedium, color = colors.successFg)
                            }
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (myExistingVolunteerReply != null) {
                        Button(
                            onClick = { onOpenDirectChat(myExistingVolunteerReply) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primaryActionBg,
                                contentColor = colors.primaryActionFg
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("forum_open_my_chat_${post.id}")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Open Private Chat", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onOpenPrivateThread,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("forum_view_my_reply_${post.id}")
                        ) {
                            Text("Offer", style = MaterialTheme.typography.labelMedium)
                        }
                    } else if (!isCompleted) {
                        Button(
                            onClick = onOfferPrivateHelp,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primaryActionBg,
                                contentColor = colors.primaryActionFg
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("forum_offer_help_${post.id}")
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.forum_offer_help_privately),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Text(
                            text = "This help request has been completed.",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.successFg,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ForumGuestPrivacyGate(
    onNavigateBack: () -> Unit,
    onOpenLogin: () -> Unit,
    bottomContentPadding: Dp
) {
    val colors = LocalTarapurColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas)
            .padding(bottom = bottomContentPadding)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .background(DeepForestGreen)
                .statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(ForestElevated)
                        .testTag("forum_guest_back_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PureWhite)
                }
                Column {
                    Text(
                        text = stringResource(R.string.forum_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = PureWhite
                    )
                    Text(
                        text = "Private & Verified Residents Only",
                        style = MaterialTheme.typography.bodySmall,
                        color = BrightLimeGreen
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = colors.cardSurface,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .border(1.dp, colors.cardBorder, RoundedCornerShape(24.dp))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(colors.limeTintBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = "Private Community Forum",
                            tint = colors.headingAccent,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Text(
                        text = "Private Tarapur Help Forum",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.inkPrimary
                    )
                    Text(
                        text = "Post requests for medicine delivery, lost items, elderly care, or local assistance — and receive strictly private 1-on-1 replies from verified Tarapur volunteers.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkSecondary
                    )
                    Surface(
                        color = colors.subtleSurface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PrivacyBullet("Sign-in required — guests cannot browse resident help requests")
                            PrivacyBullet("Volunteer replies are visible ONLY to the post author & replying volunteer")
                            PrivacyBullet("No phone numbers or emails exposed publicly on forum posts")
                        }
                    }
                    Button(
                        onClick = onOpenLogin,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primaryActionBg,
                            contentColor = colors.primaryActionFg
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("forum_guest_signin_btn")
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.action_sign_in_google),
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PrivacyBullet(text: String) {
    val colors = LocalTarapurColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = colors.successFg,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = colors.inkPrimary
        )
    }
}
