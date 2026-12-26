package com.example.ui.screens

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppThemeMode
import com.example.data.ForumPost
import com.example.data.ForumReply
import com.example.data.HelpTask
import com.example.data.HelperApplication
import com.example.data.SevaScoreSummary
import com.example.data.TarapurConstants
import com.example.data.UserProfile
import com.example.ui.ActiveForumConversation
import com.example.ui.UiState
import com.example.ui.components.FavoriteGovPortalsCard
import com.example.ui.components.SevaScoreCard
import com.example.ui.components.UserProfileFirestoreComponent
import com.example.ui.components.VerificationStepBadge
import com.example.ui.components.WardDropdownField
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestCardDark
import com.example.ui.theme.ForestElevated
import com.example.util.AppLanguage
import com.example.util.AppLanguageStore
import com.example.util.LocalAppLanguage
import com.example.util.tr
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite

@Composable
fun ProfileScreen(
    isGuest: Boolean,
    onNavigateBack: () -> Unit = {},
    profile: UserProfile?,
    profileState: UiState<UserProfile?> = UiState.Success(profile),
    authDisplayName: String,
    authEmail: String,
    tasksPostedCount: Int,
    tasksHelpedCount: Int,
    sevaScoreSummary: SevaScoreSummary = SevaScoreSummary(),
    myPostedForumPostsState: UiState<List<ForumPost>> = UiState.Success(emptyList()),
    myPostedTasksState: UiState<List<HelpTask>> = UiState.Success(emptyList()),
    incomingApplications: List<HelperApplication> = emptyList(),
    forumRepliesByPostId: Map<String, List<ForumReply>> = emptyMap(),
    activeChatConversationsState: UiState<List<ActiveForumConversation>> = UiState.Success(emptyList()),
    isSubmitting: Boolean = false,
    onToggleFavoritePortal: (String) -> Unit = {},
    onSavePersonalInfo: (
        displayName: String,
        whatsappNumber: String,
        preferredArea: String,
        availableVolunteer: Boolean,
        onSuccess: () -> Unit
    ) -> Unit = { _, _, _, _, _ -> },
    onUpdateForumPostStatus: (postId: String, status: String) -> Unit = { _, _ -> },
    onDeleteForumPost: (postId: String) -> Unit = {},
    onEditTask: (HelpTask, String, String, Int, String, String, () -> Unit) -> Unit = { _, _, _, _, _, _, _ -> },
    onMarkTaskCompleted: (taskId: String) -> Unit = {},
    onDeleteTask: (taskId: String) -> Unit = {},
    onOpenPrivateChat: (ForumReply) -> Unit = {},
    onOpenForumTab: () -> Unit = {},
    onOpenCreateTask: () -> Unit = {},
    onOpenMyPostedTasksTab: () -> Unit = {},
    themeMode: AppThemeMode = AppThemeMode.LIGHT,
    isDarkMode: Boolean,
    useDynamicColor: Boolean = false,
    onSelectThemeMode: (AppThemeMode) -> Unit = {},
    onToggleDarkMode: (Boolean) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit = {},
    voiceSettingsSummary: String = "हिन्दी (भारत) • Speed 0.95x",
    onOpenAiVoiceSettings: () -> Unit = {},
    showSupportCard: Boolean,
    onOpenSupportModal: () -> Unit,
    onOpenLoginModal: () -> Unit,
    onOpenKycModal: () -> Unit,
    onInitiateDigiLocker: () -> Unit,
    onInitiateAadhaarEsign: () -> Unit,
    onSelectPreferredArea: (String) -> Unit,
    onSignOutClick: () -> Unit,
    bottomContentPadding: Dp
) {
    val colors = LocalTarapurColors.current
    val displayName = profile?.displayName?.takeIf { it.isNotBlank() }
        ?: authDisplayName.ifBlank { "Tarapur Resident" }
    val email = profile?.email?.takeIf { it.isNotBlank() } ?: authEmail
    val preferredArea = profile?.preferredArea?.takeIf { it in TarapurConstants.AREAS }
        ?: TarapurConstants.AREAS.first()
    val kycStatus = profile?.kycStatus ?: "UNVERIFIED"
    val initials = displayName.split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "TR" }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(androidx.compose.ui.graphics.Color.Transparent),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(bottom = bottomContentPadding + 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (isGuest) {
                // Guest Mode Header + Login / Register CTA Card
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
                            .background(DeepForestGreen)
                            .statusBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 24.dp)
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
                                    .testTag("profile_back_button")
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
                                    text = "आपका स्वागत है! 👋",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = BrightLimeGreen,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.testTag("profile_guest_title")
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "तारापुर मदद और सेवा • 813221",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PureWhite.copy(alpha = 0.84f)
                                )
                            }
                        }
                    }
                }

                item {
                    Surface(
                        color = BrightLimeGreen,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("profile_guest_login_card")
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "1 टैप में लॉगिन करें",
                                style = MaterialTheme.typography.titleLarge,
                                color = DeepForestGreen,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "नया काम डालने, पड़ोसियों की मदद करने और अपनी शिकायतें सेव रखने के लिए फ्री में जुड़ें।",
                                style = MaterialTheme.typography.bodySmall,
                                color = DeepForestGreen.copy(alpha = 0.88f)
                            )
                            Spacer(Modifier.height(16.dp))
                            Button(
                                onClick = onOpenLoginModal,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DeepForestGreen,
                                    contentColor = BrightLimeGreen
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("profile_guest_login_button")
                            ) {
                                Text(
                                    text = "लॉगिन / नया खाता बनाएं",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }

                item {
                    GuestProfileKycCard(
                        onStartKycUpdate = onOpenKycModal,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                item {
                    AppearanceThemeCard(
                        themeMode = themeMode,
                        isDarkMode = isDarkMode,
                        useDynamicColor = useDynamicColor,
                        onSelectThemeMode = onSelectThemeMode,
                        onToggleDarkMode = onToggleDarkMode,
                        onToggleDynamicColor = onToggleDynamicColor,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                item {
                    AiVoiceSettingsProfileCard(
                        summary = voiceSettingsSummary,
                        onOpenVoiceSettings = onOpenAiVoiceSettings,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                if (showSupportCard) {
                    item {
                        SupportTarapurProfileCard(
                            onSupportClick = onOpenSupportModal,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            } else {
            // Deep Forest Green User Header Card
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
                        .background(DeepForestGreen)
                        .then(
                            if (colors.isDark) {
                                Modifier.border(
                                    1.dp,
                                    colors.headerBorder,
                                    RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp)
                                )
                            } else {
                                Modifier
                            }
                        )
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 22.dp)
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
                                .testTag("profile_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Go back",
                                tint = BrightLimeGreen,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(BrightLimeGreen)
                                .border(3.dp, ForestElevated, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.headlineSmall,
                                color = DeepForestGreen,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = displayName,
                                style = MaterialTheme.typography.headlineSmall,
                                color = PureWhite,
                                modifier = Modifier.testTag("profile_user_name")
                            )
                            if (email.isNotBlank()) {
                                Text(
                                    text = email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PureWhite.copy(alpha = 0.78f)
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = "Locality",
                                    tint = BrightLimeGreen,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "${TarapurConstants.compactAreaTitle(preferredArea)}, Tarapur 813221",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BrightLimeGreen
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // KYC Status Strip inside header
                    Surface(
                        color = ForestCardDark,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VerifiedUser,
                                    contentDescription = "KYC status",
                                    tint = if (kycStatus == "UNVERIFIED") PureWhite.copy(alpha = 0.78f) else BrightLimeGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                val kycSummary = TarapurConstants.buildMaskedKycSummary(profile)
                                val kycMethod = profile?.kycVerificationMethod?.takeIf { it.isNotBlank() }
                                Text(
                                    text = when (kycStatus) {
                                        "VERIFIED" -> if (kycSummary.isNotBlank()) "KYC सत्यापित • $kycSummary" else "KYC सत्यापित हेल्पर"
                                        "SUBMITTED" -> if (kycSummary.isNotBlank()) {
                                            "KYC जाँच में ($kycSummary${if (kycMethod != null) " • $kycMethod" else ""})"
                                        } else {
                                            "KYC जाँच में (${profile?.kycIdType ?: "ID"} ••••${profile?.kycIdLast4 ?: ""})"
                                        }
                                        else -> "KYC बाकी है (आधार / PAN / वोटर ID)"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PureWhite
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                color = when (kycStatus) {
                                    "VERIFIED" -> colors.successBg
                                    "SUBMITTED" -> colors.limeTintBg
                                    else -> colors.warningBg
                                },
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = when (kycStatus) {
                                        "VERIFIED" -> "सत्यापित ✓"
                                        "SUBMITTED" -> "जाँच में"
                                        else -> "बाकी है"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = when (kycStatus) {
                                        "VERIFIED" -> colors.successFg
                                        "SUBMITTED" -> colors.limeTintFg
                                        else -> colors.warningFg
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                    if (profile?.blocked == true) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = colors.errorBg,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Account Blocked by Admin — Task posting & Helper applications disabled.",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.errorFg,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Stats Row: Tasks Posted & Tasks Helped
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        icon = Icons.Filled.Assignment,
                        count = tasksPostedCount,
                        label = "Tasks Posted",
                        testTag = "profile_tasks_posted_count",
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        icon = Icons.Filled.Handshake,
                        count = tasksHelpedCount,
                        label = "Tasks Helped",
                        testTag = "profile_tasks_helped_count",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Complete Profile KYC User Settings Section (moved near top for instant visibility)
            item {
                ProfileKycUpdateCard(
                    profile = profile,
                    kycStatus = kycStatus,
                    onOpenKycModal = onOpenKycModal,
                    onInitiateDigiLocker = onInitiateDigiLocker,
                    onInitiateAadhaarEsign = onInitiateAadhaarEsign,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Community Seva Score Card (Transparent Contribution Tier & Breakdown)
            item {
                SevaScoreCard(
                    summary = sevaScoreSummary,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Saved Favorite Government Portals Card (Firestore Synced)
            item {
                FavoriteGovPortalsCard(
                    savedPortalIds = profile?.favoritePortalIds.orEmpty(),
                    isSubmitting = isSubmitting,
                    onToggleFavoritePortal = onToggleFavoritePortal,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Firestore User Profile Component (Saved Personal Info, Posted Help Requests, Active Chats)
            item {
                UserProfileFirestoreComponent(
                    profileState = profileState,
                    authDisplayName = authDisplayName,
                    authEmail = authEmail,
                    myPostedForumPostsState = myPostedForumPostsState,
                    myPostedTasksState = myPostedTasksState,
                    incomingApplications = incomingApplications,
                    repliesByPostId = forumRepliesByPostId,
                    activeChatConversationsState = activeChatConversationsState,
                    isSubmitting = isSubmitting,
                    onSavePersonalInfo = onSavePersonalInfo,
                    onOpenKycModal = onOpenKycModal,
                    onUpdateForumPostStatus = onUpdateForumPostStatus,
                    onDeleteForumPost = onDeleteForumPost,
                    onEditTask = onEditTask,
                    onMarkTaskCompleted = onMarkTaskCompleted,
                    onDeleteTask = onDeleteTask,
                    onOpenPrivateChat = onOpenPrivateChat,
                    onOpenForumTab = onOpenForumTab,
                    onOpenCreateTask = onOpenCreateTask,
                    onOpenMyPostedTasksTab = onOpenMyPostedTasksTab,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // App Language Selector Card (Instant Hindi / English Toggle)
            item {
                AppLanguageSettingsCard(
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Appearance / Dynamic Light, Dark & System Theme Settings Card (Persisted via DataStore)
            item {
                AppearanceThemeCard(
                    themeMode = themeMode,
                    isDarkMode = isDarkMode,
                    useDynamicColor = useDynamicColor,
                    onSelectThemeMode = onSelectThemeMode,
                    onToggleDarkMode = onToggleDarkMode,
                    onToggleDynamicColor = onToggleDynamicColor,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // AI Voice Settings Card (STT / TTS Language & Speech Rate)
            item {
                AiVoiceSettingsProfileCard(
                    summary = voiceSettingsSummary,
                    onOpenVoiceSettings = onOpenAiVoiceSettings,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Preferred Tarapur Area Selector Card
            item {
                Surface(
                    color = colors.cardSurface,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .border(1.dp, colors.cardBorder, RoundedCornerShape(22.dp))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Preferred Tarapur Locality",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.inkPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Used as your default locality when posting tasks or verifying KYC.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkSecondary
                        )
                        Spacer(Modifier.height(12.dp))
                        WardDropdownField(
                            selectedWard = preferredArea,
                            onSelectWard = onSelectPreferredArea,
                            label = "Tarapur Ward (01–17) or Rural / GP",
                            testTag = "profile_preferred_ward_dropdown"
                        )
                    }
                }
            }

            // Voluntary Support Tarapur Help Card
            if (showSupportCard) {
                item {
                    SupportTarapurProfileCard(
                        onSupportClick = onOpenSupportModal,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // Sign Out Button
            item {
                OutlinedButton(
                    onClick = onSignOutClick,
                    border = BorderStroke(1.dp, colors.errorFg.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(52.dp)
                        .testTag("sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Sign out",
                        tint = colors.errorFg,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.action_sign_out),
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.errorFg,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            }

            // About & Copyright Notice Footer
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        color = colors.limeTintBg,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .border(1.dp, colors.limeTintBorder, RoundedCornerShape(50))
                            .testTag("profile_security_status_badge")
                    ) {
                        Text(
                            text = "Protected: Anti-Tamper • Screen Shield • No Copy-Paste",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.limeTintFg,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "About Tarapur Help & Seva • v${com.example.BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.inkSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.footer_copyright),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkTertiary,
                        modifier = Modifier.testTag("profile_about_copyright")
                    )
                }
            }
        }
    }
}

@Composable
private fun AiVoiceSettingsProfileCard(
    summary: String,
    onOpenVoiceSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onOpenVoiceSettings)
            .testTag("profile_ai_voice_settings_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(colors.limeTintBg)
                        .border(1.dp, colors.limeTintBorder, RoundedCornerShape(13.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.RecordVoiceOver,
                        contentDescription = "AI Voice Settings",
                        tint = colors.headingAccent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "AI Voice Settings (आवाज़ सेटिंग्स)",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.inkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Speech Recognition, TTS भाषा और बोलने की गति",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkSecondary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(colors.subtleSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Open AI Voice Settings",
                    tint = colors.headingAccent,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun AppearanceThemeCard(
    themeMode: AppThemeMode,
    isDarkMode: Boolean,
    useDynamicColor: Boolean,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(22.dp))
            .testTag("profile_theme_card")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.limeTintBg)
                            .border(1.dp, colors.limeTintBorder, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when (themeMode) {
                                AppThemeMode.DARK -> Icons.Filled.DarkMode
                                AppThemeMode.LIGHT -> Icons.Filled.LightMode
                                AppThemeMode.SYSTEM -> Icons.Filled.BrightnessAuto
                            },
                            contentDescription = "Appearance theme",
                            tint = colors.headingAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "App Theme (थीम सेटिंग्स)",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.inkPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when (themeMode) {
                                AppThemeMode.DARK -> "Dark Mode active • All Material 3 screens adapted"
                                AppThemeMode.LIGHT -> "Light Mode active • All Material 3 screens adapted"
                                AppThemeMode.SYSTEM -> if (isDarkMode) {
                                    "System Auto (Dark) • Follows device theme"
                                } else {
                                    "System Auto (Light) • Follows device theme"
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkSecondary
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Switch(
                    checked = isDarkMode,
                    onCheckedChange = onToggleDarkMode,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = DeepForestGreen,
                        checkedTrackColor = BrightLimeGreen,
                        checkedBorderColor = BrightLimeGreen,
                        uncheckedThumbColor = colors.inkSecondary,
                        uncheckedTrackColor = colors.subtleSurface,
                        uncheckedBorderColor = colors.cardBorder
                    ),
                    modifier = Modifier.testTag("profile_theme_switch")
                )
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.subtleSurface)
                    .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ThemeModePill(
                    label = "Light",
                    icon = Icons.Filled.LightMode,
                    selected = themeMode == AppThemeMode.LIGHT,
                    testTag = "theme_option_light",
                    onClick = { onSelectThemeMode(AppThemeMode.LIGHT) },
                    modifier = Modifier.weight(1f)
                )
                ThemeModePill(
                    label = "Dark",
                    icon = Icons.Filled.DarkMode,
                    selected = themeMode == AppThemeMode.DARK,
                    testTag = "theme_option_dark",
                    onClick = { onSelectThemeMode(AppThemeMode.DARK) },
                    modifier = Modifier.weight(1f)
                )
                ThemeModePill(
                    label = "System",
                    icon = Icons.Filled.BrightnessAuto,
                    selected = themeMode == AppThemeMode.SYSTEM,
                    testTag = "theme_option_system",
                    onClick = { onSelectThemeMode(AppThemeMode.SYSTEM) },
                    modifier = Modifier.weight(1f)
                )
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Spacer(Modifier.height(12.dp))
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
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Palette,
                                contentDescription = "Dynamic Material You colors",
                                tint = colors.headingAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Material You Dynamic Color",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.inkPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Wallpaper ke rangon se Material 3 theme adapt karein",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.inkSecondary
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Switch(
                            checked = useDynamicColor,
                            onCheckedChange = onToggleDynamicColor,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = DeepForestGreen,
                                checkedTrackColor = BrightLimeGreen,
                                checkedBorderColor = BrightLimeGreen,
                                uncheckedThumbColor = colors.inkSecondary,
                                uncheckedTrackColor = colors.cardSurface,
                                uncheckedBorderColor = colors.cardBorder
                            ),
                            modifier = Modifier.testTag("profile_dynamic_color_switch")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeModePill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalTarapurColors.current
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(if (selected) colors.primaryActionBg else colors.subtleSurface)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) colors.primaryActionFg else colors.inkSecondary,
            modifier = Modifier.size(17.dp)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = if (selected) colors.primaryActionFg else colors.inkPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun StatCard(
    icon: ImageVector,
    count: Int,
    label: String,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
            .border(1.dp, colors.cardBorder, RoundedCornerShape(20.dp))
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(colors.subtleSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = colors.headingAccent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.displaySmall,
                color = colors.headingAccent,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = colors.inkSecondary
            )
        }
    }
}

@Composable
private fun SupportTarapurProfileCard(
    onSupportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, colors.limeTintBorder, RoundedCornerShape(22.dp))
            .testTag("profile_support_tarapur_card")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(DeepForestGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.VolunteerActivism,
                        contentDescription = "Support Tarapur Help",
                        tint = BrightLimeGreen,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tarapur Help ko Support Karein ❤️",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Voluntary • Apni Marzi Se",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkTertiary
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = com.example.data.SupportUpiSettings.SUPPORT_VOLUNTARY_NOTE,
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary
            )
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onSupportClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrightLimeGreen,
                    contentColor = DeepForestGreen
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("profile_support_open_button")
            ) {
                Text(
                    text = "Support via Direct UPI ❤️",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun ProfileKycUpdateCard(
    profile: UserProfile?,
    kycStatus: String,
    onOpenKycModal: () -> Unit,
    onInitiateDigiLocker: () -> Unit,
    onInitiateAadhaarEsign: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalTarapurColors.current
    val aadhaarMasked = profile?.kycAadhaarLast4?.takeIf { it.isNotBlank() }?.let { "XXXX-XXXX-$it" }
        ?: if (profile?.kycIdType == "Aadhaar Card" && !profile.kycIdLast4.isNullOrBlank()) {
            "XXXX-XXXX-${profile.kycIdLast4}"
        } else {
            null
        }
    val panValue = profile?.kycPanNumber?.takeIf { it.isNotBlank() }
    val voterValue = profile?.kycVoterIdNumber?.takeIf { it.isNotBlank() }
    val digiLockerStatus = profile?.digiLockerStatus ?: TarapurConstants.VERIFY_NOT_STARTED
    val aadhaarEsignStatus = profile?.aadhaarEsignStatus ?: TarapurConstants.VERIFY_NOT_STARTED
    val digiRef = profile?.kycDigiLockerRef?.takeIf { it.isNotBlank() }
    val eSignRef = profile?.kycAadhaarEsignRef?.takeIf { it.isNotBlank() }
    val skillValue = profile?.kycPrimarySkill?.takeIf { it.isNotBlank() }

    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.5.dp, colors.limeTintBorder, RoundedCornerShape(22.dp))
            .testTag("profile_kyc_update_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Lime Top Hero Strip
            Surface(
                color = BrightLimeGreen,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DeepForestGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (kycStatus == "VERIFIED") Icons.Filled.CheckCircle else Icons.Filled.VerifiedUser,
                            contentDescription = "Profile KYC",
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "प्रोफ़ाइल KYC",
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = when (kycStatus) {
                                "VERIFIED" -> "सत्यापित हेल्पर बैज चालू है ✓"
                                "SUBMITTED" -> "Admin जाँच चल रही है"
                                else -> "बाकी है — नाम, नंबर और 1 ID भरें"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = DeepForestGreen.copy(alpha = 0.88f),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // 1. Per-Document Status Section (PAN Card, Aadhaar Card, Voter ID)
            Text(
                text = "पहचान पत्र (कोई भी 1 ID काफ़ी है)",
                style = MaterialTheme.typography.labelLarge,
                color = colors.headingAccent,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ProfileKycDocumentTile(
                    docName = "PAN कार्ड",
                    docValue = panValue ?: "भरा नहीं है",
                    isEntered = panValue != null,
                    isUploaded = profile?.panDocUploaded == true,
                    onClick = onOpenKycModal,
                    testTag = "profile_kyc_doc_pan"
                )
                ProfileKycDocumentTile(
                    docName = "आधार कार्ड (सिर्फ़ आख़िरी 4 अंक)",
                    docValue = aadhaarMasked ?: "भरा नहीं है",
                    isEntered = aadhaarMasked != null,
                    isUploaded = profile?.aadhaarDocUploaded == true,
                    onClick = onOpenKycModal,
                    testTag = "profile_kyc_doc_aadhaar"
                )
                ProfileKycDocumentTile(
                    docName = "वोटर ID (EPIC)",
                    docValue = voterValue ?: "भरा नहीं है",
                    isEntered = voterValue != null,
                    isUploaded = profile?.voterIdDocUploaded == true,
                    onClick = onOpenKycModal,
                    testTag = "profile_kyc_doc_voter"
                )
            }

            if (skillValue != null) {
                Spacer(Modifier.height(8.dp))
                KycDetailRow(label = "काम / हुनर", value = skillValue)
            }

            Spacer(Modifier.height(14.dp))

            // 2. DigiLocker & Aadhaar eSign Verification Flow Section (Optional, Stored in Firestore)
            Text(
                text = "अतिरिक्त डिजिटल सत्यापन (वैकल्पिक)",
                style = MaterialTheme.typography.labelLarge,
                color = colors.headingAccent,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ProfileVerificationFlowRow(
                    title = "DigiLocker सत्यापन",
                    subtitle = digiRef?.let { "Ref: $it" } ?: "वैकल्पिक — digilocker.gov.in से रेफ़रेंस जोड़ें",
                    status = digiLockerStatus,
                    actionLabel = when (digiLockerStatus) {
                        TarapurConstants.VERIFY_VERIFIED -> "सत्यापित"
                        TarapurConstants.VERIFY_SUBMITTED -> "बदलें"
                        TarapurConstants.VERIFY_INITIATED -> "जारी रखें"
                        else -> "खोलें"
                    },
                    onActionClick = onInitiateDigiLocker,
                    testTag = "profile_initiate_digilocker_button"
                )

                ProfileVerificationFlowRow(
                    title = "Aadhaar eSign (e-Hastakshar)",
                    subtitle = eSignRef?.let { "Ref: $it" } ?: "वैकल्पिक — e-Hastakshar / C-DAC eSign रेफ़रेंस जोड़ें",
                    status = aadhaarEsignStatus,
                    actionLabel = when (aadhaarEsignStatus) {
                        TarapurConstants.VERIFY_VERIFIED -> "सत्यापित"
                        TarapurConstants.VERIFY_SUBMITTED -> "बदलें"
                        TarapurConstants.VERIFY_INITIATED -> "जारी रखें"
                        else -> "खोलें"
                    },
                    onActionClick = onInitiateAadhaarEsign,
                    testTag = "profile_initiate_esign_button"
                )
            }

            Spacer(Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Filled.Security,
                    contentDescription = "KYC Privacy",
                    tint = colors.headingAccent,
                    modifier = Modifier
                        .padding(top = 1.dp)
                        .size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "सुरक्षित नियम: फ़ोटो केवल आपके फ़ोन में ही रहती है, सर्वर पर अपलोड नहीं होती। केवल आपके द्वारा भरे गए ID नंबर व सत्यापन स्थिति ही सेव होती है।",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkSecondary
                )
            }

            if (kycStatus == "VERIFIED") {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "ध्यान दें: सत्यापित KYC में बदलाव करके सेव करने पर Admin की दोबारा जाँच तक बैज 'जाँच में' हो जाएगा।",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.warningFg,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(14.dp))

            Button(
                onClick = onOpenKycModal,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryActionBg,
                    contentColor = colors.primaryActionFg
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("open_kyc_modal_button")
            ) {
                Icon(
                    imageVector = if (kycStatus == "UNVERIFIED") Icons.Filled.Fingerprint else Icons.Filled.Edit,
                    contentDescription = "Manage Profile KYC",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (kycStatus == "UNVERIFIED") {
                        "KYC भरें और सत्यापित करें"
                    } else {
                        "KYC देखें / बदलें"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun ProfileKycDocumentTile(
    docName: String,
    docValue: String,
    isEntered: Boolean,
    isUploaded: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = colors.subtleSurface,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = docName,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkSecondary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = docValue,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (!isEntered) colors.inkTertiary else colors.inkPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            val (badgeBg, badgeFg, badgeText) = when {
                isUploaded -> Triple(colors.successBg, colors.successFg, "फ़ोटो चुना ✓")
                isEntered -> Triple(colors.limeTintBg, colors.limeTintFg, "नंबर सेव ✓")
                else -> Triple(colors.cardSurface, colors.headingAccent, "जोड़ें")
            }
            Surface(
                color = badgeBg,
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = badgeFg,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun ProfileVerificationFlowRow(
    title: String,
    subtitle: String,
    status: String,
    actionLabel: String,
    onActionClick: () -> Unit,
    testTag: String
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = colors.subtleSurface,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.limeTintBorder, RoundedCornerShape(14.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.inkPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(3.dp))
                VerificationStepBadge(status = status)
                Spacer(Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            OutlinedButton(
                onClick = onActionClick,
                border = BorderStroke(1.2.dp, colors.limeTintBorder),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag(testTag)
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = title,
                    tint = colors.headingAccent,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun GuestProfileKycCard(
    onStartKycUpdate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, colors.limeTintBorder, RoundedCornerShape(22.dp))
            .testTag("profile_guest_kyc_card")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.limeTintBg)
                        .border(1.dp, colors.limeTintBorder, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Badge,
                        contentDescription = "Profile KYC",
                        tint = colors.limeTintFg,
                        modifier = Modifier.size(23.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "प्रोफ़ाइल KYC",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "नाम • मोबाइल • कोई 1 ID (आधार / PAN / वोटर)",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkSecondary
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = "मदद करने और Verified बैज पाने के लिए बस नाम, नंबर और आधार के आख़िरी 4 अंक / PAN / वोटर ID में से कोई एक भरें। कोई फ़ोटो सर्वर पर अपलोड नहीं होती।",
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary
            )

            Spacer(Modifier.height(14.dp))

            Button(
                onClick = onStartKycUpdate,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryActionBg,
                    contentColor = colors.primaryActionFg
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("guest_open_kyc_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = "Login to complete Profile KYC",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "लॉगिन करके KYC पूरा करें",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun KycDetailRow(
    label: String,
    value: String
) {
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
            modifier = Modifier.width(124.dp)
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
private fun AppLanguageSettingsCard(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = LocalTarapurColors.current
    val currentLang = LocalAppLanguage.current
    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, colors.limeTintBorder, RoundedCornerShape(22.dp))
            .testTag("profile_language_card")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = tr("ऐप की भाषा (Language)", "App Language (भाषा)"),
                style = MaterialTheme.typography.titleMedium,
                color = colors.headingAccent,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = tr(
                    "हिंदी या English में तुरंत बदलें — बिना ऐप बंद किए।",
                    "Switch between Hindi and English instantly without restarting."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AppLanguage.entries.forEach { lang ->
                    val selected = currentLang == lang
                    Surface(
                        color = if (selected) BrightLimeGreen else colors.subtleSurface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                1.2.dp,
                                if (selected) DeepForestGreen else colors.cardBorder,
                                RoundedCornerShape(14.dp)
                            )
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { AppLanguageStore.setLanguage(context, lang) }
                            .testTag("profile_lang_${lang.code}")
                    ) {
                        Text(
                            text = if (lang == AppLanguage.HINDI) "हिंदी (Hindi)" else "English (अंग्रेज़ी)",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) DeepForestGreen else colors.inkPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp)
                        )
                    }
                }
            }
        }
    }
}
