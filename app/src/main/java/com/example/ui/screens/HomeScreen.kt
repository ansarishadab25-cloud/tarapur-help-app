package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.HelpTask
import com.example.data.TarapurConstants
import com.example.data.UserProfile
import com.example.ui.AutoLiveUpdatesUiState
import com.example.ui.UiState
import com.example.ui.components.FriendlyCategoryVisuals
import com.example.ui.components.HomeLiveOfficialUpdatesTicker
import com.example.ui.components.LivePulseDot
import com.example.ui.components.WardPickerBottomSheet
import com.example.ui.components.bouncyClickable
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestCardDark
import com.example.ui.theme.ForestElevated
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import com.example.util.AppLanguage
import com.example.util.AppLanguageStore
import com.example.util.ExternalIntentHelper
import com.example.util.LocalAppLanguage
import com.example.util.WhatsAppHelper
import com.example.util.tr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    opportunitiesState: UiState<List<HelpTask>>,
    userProfile: UserProfile?,
    currentUserId: String?,
    isGuest: Boolean,
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    onAdminShieldClick: () -> Unit,
    searchQuery: String,
    selectedAreaFilter: String,
    selectedCategoryFilter: String,
    onSearchQueryChange: (String) -> Unit,
    onAreaFilterChange: (String) -> Unit,
    onCategoryFilterChange: (String) -> Unit,
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
    onOpenSosSheet: () -> Unit = {},
    autoLiveUpdatesState: AutoLiveUpdatesUiState = AutoLiveUpdatesUiState(),
    onOpenSarkariSection: (Int) -> Unit = {},
    onOpenCreateTask: (String) -> Unit,
    onApplyClick: (HelpTask) -> Unit,
    onOpenProfile: () -> Unit,
    isOnline: Boolean,
    onOpenOfflineGuide: () -> Unit,
    showSupportFooter: Boolean,
    onOpenSupportModal: () -> Unit,
    bottomContentPadding: androidx.compose.ui.unit.Dp,
    appliedTaskIds: Set<String> = emptySet(),
    onOpenMyTasks: () -> Unit = {}
) {
    val context = LocalContext.current
    val colors = LocalTarapurColors.current
    val rawTasks = (opportunitiesState as? UiState.Success)?.data.orEmpty()
    val tasks = remember(rawTasks, appliedTaskIds) {
        rawTasks.filter { it.id !in appliedTaskIds }
    }
    val pullRefreshState = rememberPullToRefreshState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentAlignment = Alignment.TopCenter
    ) {
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            state = pullRefreshState,
            indicator = {
                PullToRefreshDefaults.Indicator(
                    state = pullRefreshState,
                    isRefreshing = isRefreshing,
                    containerColor = DeepForestGreen,
                    color = BrightLimeGreen,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            },
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .testTag("home_pull_to_refresh")
        ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = bottomContentPadding + 24.dp)
        ) {
            // 1. Deep Forest Green Top Bar + SOS Quick Action + Overlapping Hero Card
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Forest Green backdrop with subtle decorative lime aura circles
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(238.dp)
                            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF062016),
                                        Color(0xFF0D3525),
                                        Color(0xFF134632)
                                    )
                                )
                            )
                            .border(
                                width = 1.dp,
                                color = BrightLimeGreen.copy(alpha = if (colors.isDark) 0.18f else 0.12f),
                                shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        // Top Location Header Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(BrightLimeGreen.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocationOn,
                                        contentDescription = "Current location",
                                        tint = BrightLimeGreen,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.location_label),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrightLimeGreen
                                    )
                                    Text(
                                        text = stringResource(R.string.location_value),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.testTag("home_location_text")
                                    )
                                }
                            }

                            Spacer(Modifier.width(6.dp))

                            // Quick 1-Tap Hindi / English Language Toggle
                            val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
                            Surface(
                                color = ForestElevated,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .border(1.dp, BrightLimeGreen.copy(alpha = 0.35f), RoundedCornerShape(50))
                                    .clickable { AppLanguageStore.toggle(context) }
                                    .testTag("home_lang_toggle_button")
                            ) {
                                Text(
                                    text = if (isEnglish) "हि" else "EN",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrightLimeGreen,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                                )
                            }

                            Spacer(Modifier.width(4.dp))

                            // Quick Dark/Light Mode Toggle (44dp touch target)
                            IconButton(
                                onClick = { onToggleDarkMode(!isDarkMode) },
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("home_theme_toggle_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(ForestElevated)
                                        .border(1.dp, BrightLimeGreen.copy(alpha = 0.35f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isDarkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                        contentDescription = if (isDarkMode) "Switch to Light Mode" else "Switch to Dark Mode",
                                        tint = BrightLimeGreen,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }

                            // Guest Login / KYC status quick pill
                            val isVerified = userProfile?.kycStatus == "VERIFIED"
                            val isKycDone = isVerified || userProfile?.kycStatus == "SUBMITTED"
                            Surface(
                                color = ForestElevated,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .bouncyClickable(onClick = onOpenProfile)
                                    .testTag("home_profile_chip")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.VerifiedUser,
                                        contentDescription = if (isGuest) "Login or Sign Up" else "Profile KYC status",
                                        tint = if (isKycDone) BrightLimeGreen else PureWhite.copy(alpha = 0.85f),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = when {
                                            isGuest -> "लॉगिन"
                                            isVerified -> "Verified"
                                            isKycDone -> "जाँच में"
                                            else -> "KYC"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            // Discreet Top-Right Admin Shield Button
                            IconButton(
                                onClick = onAdminShieldClick,
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("home_admin_shield_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(ForestElevated.copy(alpha = 0.78f))
                                        .border(1.dp, PureWhite.copy(alpha = 0.22f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Shield,
                                        contentDescription = "Admin Dashboard",
                                        tint = BrightLimeGreen.copy(alpha = 0.9f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        // Friendly greeting + Compact Emergency SOS pill side-by-side (saves vertical clutter)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "नमस्ते, तारापुर! 👋",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "सब कुछ एक टैप में, बिल्कुल आसान",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite.copy(alpha = 0.78f)
                                )
                            }

                            Spacer(Modifier.width(10.dp))

                            Surface(
                                color = Color(0xFFDC2626),
                                shape = RoundedCornerShape(50),
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .heightIn(min = 44.dp)
                                    .border(1.dp, PureWhite.copy(alpha = 0.35f), RoundedCornerShape(50))
                                    .clip(RoundedCornerShape(50))
                                    .bouncyClickable(onClick = onOpenSosSheet)
                                    .testTag("home_sos_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    LivePulseDot(
                                        color = PureWhite,
                                        dotSize = 4.5.dp
                                    )
                                    Spacer(Modifier.width(3.dp))
                                    Icon(
                                        imageVector = Icons.Filled.Emergency,
                                        contentDescription = stringResource(R.string.action_sos_emergency),
                                        tint = PureWhite,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Column {
                                        Text(
                                            text = "SOS • 112",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = PureWhite,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = "आपात मदद",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PureWhite.copy(alpha = 0.90f),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        // Vibrant Hero Card with 2x2 colorful tiles
                        HeroNeedHelpCard(
                            onCategoryClick = { category -> onOpenCreateTask(category) },
                            onCreateTaskClick = { onOpenCreateTask(TarapurConstants.CATEGORY_QUICK_HELP) }
                        )
                    }
                }
            }

            // 1.25 Compact 2-Column Colorful Shortcut Row (replaces 2 tall stacked banners!)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Left: Sarkari Updates shortcut
                    Surface(
                        color = if (colors.isDark) Color(0xFF0E3426) else Color(0xFFE6F7EE),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                1.2.dp,
                                if (colors.isDark) BrightLimeGreen.copy(alpha = 0.35f) else Color(0xFF86EFAC),
                                RoundedCornerShape(20.dp)
                            )
                            .clip(RoundedCornerShape(20.dp))
                            .bouncyClickable { onOpenSarkariSection(12) }
                            .testTag("home_sarkari_updates_gov_banner")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF059669)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AccountBalance,
                                    contentDescription = stringResource(R.string.sarkari_updates_home_shortcut_title),
                                    tint = PureWhite,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = stringResource(R.string.sarkari_updates_home_shortcut_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.headingAccent,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = stringResource(R.string.sarkari_updates_home_shortcut_subtitle),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Right: Offline Guide shortcut
                    Surface(
                        color = if (isOnline) {
                            if (colors.isDark) Color(0xFF132A40) else Color(0xFFEFF6FF)
                        } else {
                            colors.warningBg
                        },
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                1.2.dp,
                                if (isOnline) {
                                    if (colors.isDark) Color(0xFF3B82F6).copy(alpha = 0.45f) else Color(0xFF93C5FD)
                                } else {
                                    colors.warningFg.copy(alpha = 0.55f)
                                },
                                RoundedCornerShape(20.dp)
                            )
                            .clip(RoundedCornerShape(20.dp))
                            .bouncyClickable(onClick = onOpenOfflineGuide)
                            .testTag("home_offline_guide_banner")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isOnline) Color(0xFF2563EB) else colors.warningFg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isOnline) Icons.Filled.DownloadDone else Icons.Filled.CloudOff,
                                    contentDescription = "Offline Guide",
                                    tint = PureWhite,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = if (isOnline) "ऑफलाइन गाइड" else "इंटरनेट बंद!",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isOnline) {
                                    if (colors.isDark) Color(0xFF93C5FD) else Color(0xFF1D4ED8)
                                } else {
                                    colors.warningFg
                                },
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isOnline) "बिना नेट नंबर व जानकारी" else "यहाँ से देखें ऑफलाइन",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isOnline) colors.inkSecondary else colors.warningFg.copy(alpha = 0.9f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // 1.35 Live Official Updates Ticker
            item {
                HomeLiveOfficialUpdatesTicker(
                    state = autoLiveUpdatesState,
                    isOnline = isOnline,
                    onOpenLatestUpdates = { onOpenSarkariSection(9) },
                    onOpenOfficialSource = { url -> ExternalIntentHelper.openOfficialPortal(context, url) },
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(top = 10.dp, bottom = 2.dp)
                )
            }

            // 2. Nearby Opportunities Header + Search + Area Filter + Colorful Category Pills
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = tr("आस-पास के काम", "Nearby Help Requests"),
                                style = MaterialTheme.typography.headlineSmall,
                                color = colors.headingAccent,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = tr("काम चुनें और पड़ोसियों की मदद करें", "Pick a task and help neighbors"),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkSecondary
                            )
                        }
                        Surface(
                            color = colors.limeTintBg,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.border(1.dp, colors.limeTintBorder, RoundedCornerShape(50))
                        ) {
                            Text(
                                text = if (tasks.isEmpty()) {
                                    tr("0 काम खुले", "0 open")
                                } else {
                                    tr("${tasks.size} काम खुले", "${tasks.size} open")
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.limeTintFg,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Search Bar + Area Filter Dropdown Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            placeholder = {
                                Text(
                                    text = "काम खोजें (बिजली, दवा, सामान)...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.inkTertiary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = "Search",
                                    tint = colors.headingAccent
                                )
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { onSearchQueryChange("") }) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "Clear search",
                                            tint = colors.inkSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = colors.inkPrimary,
                                unfocusedTextColor = colors.inkPrimary,
                                focusedContainerColor = colors.cardSurface,
                                unfocusedContainerColor = colors.cardSurface,
                                focusedBorderColor = colors.headingAccent,
                                unfocusedBorderColor = colors.cardBorder,
                                cursorColor = colors.headingAccent
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("nearby_search_input")
                        )

                        AreaFilterButton(
                            selectedArea = selectedAreaFilter,
                            onSelectArea = onAreaFilterChange
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    // Colorful Emoji + Hindi Category Pills Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val allCategories = listOf("All") + TarapurConstants.CATEGORIES
                        allCategories.forEach { cat ->
                            val selected = selectedCategoryFilter == cat
                            val visual = if (cat == "All") null else FriendlyCategoryVisuals.forCategory(cat)
                            val accent = visual?.accent ?: colors.primaryActionBg
                            val pillLabel = FriendlyCategoryVisuals.shortHindiPill(cat)
                            FilterChip(
                                selected = selected,
                                onClick = { onCategoryFilterChange(cat) },
                                label = {
                                    Text(
                                        text = pillLabel,
                                        fontWeight = if (selected || visual != null) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                shape = RoundedCornerShape(50),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accent,
                                    selectedLabelColor = if (cat == "All") colors.primaryActionFg else PureWhite,
                                    containerColor = visual?.containerColor(colors.isDark) ?: colors.cardSurface,
                                    labelColor = if (visual != null) {
                                        if (colors.isDark) PureWhite else accent
                                    } else {
                                        colors.inkPrimary
                                    }
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = visual?.accent?.copy(alpha = 0.45f) ?: colors.cardBorder,
                                    selectedBorderColor = accent
                                ),
                                modifier = Modifier.testTag("category_pill_${cat.lowercase().replace(" ", "_")}")
                            )
                        }
                    }
                }
            }

            // 3. Opportunities List or Empty Filter State
            if (tasks.isEmpty()) {
                item {
                    Surface(
                        color = colors.cardSurface,
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .border(1.dp, colors.cardBorder, RoundedCornerShape(22.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(colors.limeTintBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = "No matching tasks",
                                    tint = colors.limeTintFg,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = tr("अभी कोई काम खुला नहीं है", "No open help requests right now"),
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.inkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (searchQuery.isNotBlank() || selectedAreaFilter != "All Areas" || selectedCategoryFilter != "All") {
                                    tr("फ़िल्टर हटाकर देखें या नया काम पोस्ट करें।", "Clear filters or post a new request.")
                                } else {
                                    tr("पहला काम पोस्ट करके तारापुर में मदद शुरू करें।", "Be the first to post a real help request in Tarapur.")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkSecondary
                            )
                            Spacer(Modifier.height(14.dp))
                            Button(
                                onClick = {
                                    if (searchQuery.isNotBlank() || selectedAreaFilter != "All Areas" || selectedCategoryFilter != "All") {
                                        onSearchQueryChange("")
                                        onAreaFilterChange("All Areas")
                                        onCategoryFilterChange("All")
                                    } else {
                                        onOpenCreateTask(TarapurConstants.CATEGORY_QUICK_HELP)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.primaryActionBg,
                                    contentColor = colors.primaryActionFg
                                ),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = if (searchQuery.isNotBlank() || selectedAreaFilter != "All Areas" || selectedCategoryFilter != "All") {
                                        tr("फ़िल्टर हटाएँ", "Clear Filters")
                                    } else {
                                        tr("मदद माँगें (नया काम)", "Post Help Request")
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            } else {
                items(items = tasks, key = { it.id }) { task ->
                    OpportunityCard(
                        task = task,
                        isOwnTask = !task.demoItem && currentUserId != null && task.userId == currentUserId,
                        onApplyClick = { onApplyClick(task) },
                        onOpenOwnTask = onOpenMyTasks,
                        onCallClick = {
                            ExternalIntentHelper.dialHelpline(context, task.whatsappNumber)
                        },
                        onWhatsAppClick = {
                            WhatsAppHelper.openWhatsAppChat(
                                context = context,
                                rawPhoneNumber = task.whatsappNumber,
                                taskTitle = task.title,
                                area = task.area
                            )
                        },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }

            // 4. Safety Tips for Tarapur Users Dark Green Card
            item {
                Spacer(Modifier.height(14.dp))
                SafetyTipsCard(
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // 5. Footer: "Made with love in Tarapur, Munger"
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp, bottom = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = stringResource(R.string.footer_love_tarapur),
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.headingAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = "Love",
                            tint = colors.whatsappFg,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "PIN 813221 • Community Help & Civic Seva",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkTertiary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.footer_copyright),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkTertiary,
                        modifier = Modifier.testTag("home_footer_copyright")
                    )
                    if (showSupportFooter) {
                        Spacer(Modifier.height(12.dp))
                        Surface(
                            color = colors.limeTintBg,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .border(1.dp, colors.limeTintBorder, RoundedCornerShape(50))
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onOpenSupportModal)
                                .testTag("home_footer_support_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Tarapur Help ko Support Karein ❤️ (Voluntary)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.limeTintFg,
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
}

@Composable
private fun HeroNeedHelpCard(
    onCategoryClick: (String) -> Unit,
    onCreateTaskClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFDFF97F),
                        BrightLimeGreen,
                        Color(0xFFA0DF52)
                    )
                )
            )
            .border(
                width = 1.dp,
                color = PureWhite.copy(alpha = 0.45f),
                shape = RoundedCornerShape(28.dp)
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = tr("क्या मदद चाहिए?", "Need help?"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = DeepForestGreen,
                    fontWeight = FontWeight.ExtraBold
                )

                // Breathing live service badge (no fake hardcoded helper counts!)
                Surface(
                    color = DeepForestGreen,
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LivePulseDot(
                            color = BrightLimeGreen,
                            dotSize = 4.dp
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = tr("सीधी मदद सेवा", "Direct Help"),
                            style = MaterialTheme.typography.labelSmall,
                            color = BrightLimeGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            Text(
                text = tr(
                    "तुरंत मदद, सामान, मरम्मत या सरकारी काम — बस 1 टैप में।",
                    "Quick help, pickup, repair, or Sarkari seva — in 1 tap."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = DeepForestGreen.copy(alpha = 0.85f),
                fontWeight = FontWeight.Medium
            )

            Spacer(Modifier.height(14.dp))

            // 2x2 Vibrant, Easy-to-Tap Category Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HeroCategoryCard(
                    title = "तुरंत मदद",
                    subtitle = "दवा • बाज़ार • काम",
                    icon = Icons.Filled.Bolt,
                    iconBg = Color(0xFFD97706),
                    tileBg = Color(0xFFFFFBEB),
                    titleColor = Color(0xFF78350F),
                    onClick = { onCategoryClick(TarapurConstants.CATEGORY_QUICK_HELP) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hero_cat_quick_help")
                )
                HeroCategoryCard(
                    title = "सामान लाना",
                    subtitle = "पिकअप • डिलीवरी",
                    icon = Icons.Filled.LocalShipping,
                    iconBg = Color(0xFF2563EB),
                    tileBg = Color(0xFFEFF6FF),
                    titleColor = Color(0xFF1E3A8A),
                    onClick = { onCategoryClick(TarapurConstants.CATEGORY_PICKUP_DELIVERY) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hero_cat_pickup_delivery")
                )
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HeroCategoryCard(
                    title = "मरम्मत काम",
                    subtitle = "बिजली • नल • फ़ोन",
                    icon = Icons.Filled.Build,
                    iconBg = Color(0xFF7C3AED),
                    tileBg = Color(0xFFF5F3FF),
                    titleColor = Color(0xFF4C1D95),
                    onClick = { onCategoryClick(TarapurConstants.CATEGORY_REPAIR_TECH) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hero_cat_repair_tech")
                )
                HeroCategoryCard(
                    title = "खून चाहिए",
                    subtitle = "₹0 मुफ़्त • इमरजेंसी",
                    icon = Icons.Filled.Bloodtype,
                    iconBg = PureWhite.copy(alpha = 0.24f),
                    tileBg = Color(0xFFDC2626),
                    titleColor = PureWhite,
                    subtitleColor = PureWhite.copy(alpha = 0.90f),
                    iconTint = PureWhite,
                    showPulse = true,
                    onClick = { onCategoryClick(TarapurConstants.CATEGORY_URGENT_BLOOD) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hero_cat_urgent_blood")
                )
            }

            Spacer(Modifier.height(12.dp))

            // Full-width Dark Green Primary Action Button
            Button(
                onClick = onCreateTaskClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = DeepForestGreen,
                    contentColor = PureWhite
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("create_task_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(BrightLimeGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Create task",
                        tint = DeepForestGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.action_create_task),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = PureWhite
                )
            }
        }
    }
}

@Composable
private fun HeroCategoryCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconBg: Color,
    tileBg: Color,
    titleColor: Color,
    subtitleColor: Color = titleColor.copy(alpha = 0.72f),
    iconTint: Color = PureWhite,
    showPulse: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = tileBg,
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 2.dp,
        modifier = modifier
            .height(92.dp)
            .clip(RoundedCornerShape(20.dp))
            .bouncyClickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconTint,
                        modifier = Modifier.size(19.dp)
                    )
                }
                if (showPulse) {
                    LivePulseDot(color = PureWhite, dotSize = 4.dp)
                }
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = titleColor,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = subtitleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AreaFilterButton(
    selectedArea: String,
    onSelectArea: (String) -> Unit
) {
    val colors = LocalTarapurColors.current
    var showWardPicker by remember { mutableStateOf(false) }
    val isFiltered = selectedArea != "All Areas"

    if (showWardPicker) {
        WardPickerBottomSheet(
            selectedWard = selectedArea,
            includeAllOption = true,
            allOptionLabel = "All Areas",
            onDismiss = { showWardPicker = false },
            onSelectWard = { picked ->
                onSelectArea(picked)
                showWardPicker = false
            }
        )
    }

    Surface(
        color = if (isFiltered) colors.primaryActionBg else colors.cardSurface,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .height(54.dp)
            .border(
                width = 1.dp,
                color = if (isFiltered) colors.primaryActionBg else colors.cardBorder,
                shape = RoundedCornerShape(18.dp)
            )
            .clip(RoundedCornerShape(18.dp))
            .bouncyClickable { showWardPicker = true }
            .testTag("area_filter_button")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.FilterList,
                contentDescription = "Filter by Tarapur ward or area",
                tint = if (isFiltered) colors.primaryActionFg else colors.headingAccent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = if (isFiltered) TarapurConstants.shortAreaLabel(selectedArea) else "इलाका",
                style = MaterialTheme.typography.labelLarge,
                color = if (isFiltered) colors.primaryActionFg else colors.headingAccent,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun OpportunityCard(
    task: HelpTask,
    isOwnTask: Boolean,
    onApplyClick: () -> Unit,
    onOpenOwnTask: () -> Unit = {},
    onCallClick: () -> Unit,
    onWhatsAppClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalTarapurColors.current
    val isBloodHelp = task.category == TarapurConstants.CATEGORY_URGENT_BLOOD
    val visual = FriendlyCategoryVisuals.forCategory(task.category)
    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(22.dp),
        shadowElevation = if (colors.isDark) 0.dp else 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = if (isBloodHelp) 1.5.dp else 1.dp,
                color = if (isBloodHelp) visual.accent.copy(alpha = 0.65f) else visual.accent.copy(alpha = 0.25f),
                shape = RoundedCornerShape(22.dp)
            )
            .testTag("opportunity_card_${task.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Top badges: Colorful Icon Badge + Category + Area + Budget
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(visual.containerColor(colors.isDark)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = visual.icon,
                            contentDescription = visual.hindiLabel,
                            tint = if (colors.isDark) PureWhite else visual.accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Surface(
                        color = if (isBloodHelp) Color(0xFFDC2626) else visual.containerColor(colors.isDark),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isBloodHelp && task.bloodGroup.isNotBlank()) {
                                "🩸 ${task.bloodGroup}"
                            } else {
                                visual.hindiLabel
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isBloodHelp) PureWhite else if (colors.isDark) PureWhite else visual.accent,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        color = colors.canvas,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = "Locality",
                                tint = colors.inkSecondary,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = TarapurConstants.compactAreaTitle(task.area),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(Modifier.width(8.dp))

                Surface(
                    color = if (isBloodHelp) Color(0xFFFFEBEE) else colors.limeTintBg,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.border(
                        1.dp,
                        if (isBloodHelp) Color(0xFFD32F2F) else colors.limeTintBorder,
                        RoundedCornerShape(10.dp)
                    )
                ) {
                    Text(
                        text = if (isBloodHelp) "₹0 मुफ़्त" else "₹${task.budgetInr}",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (isBloodHelp) Color(0xFFB71C1C) else colors.limeTintFg,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            if (isBloodHelp && task.hospitalName.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = if (colors.isDark) Color(0xFF3A1515) else Color(0xFFFFF5F5),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalHospital,
                            contentDescription = "Hospital",
                            tint = Color(0xFFC62828),
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${task.hospitalName} • Free Voluntary Help",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (colors.isDark) Color(0xFFFFB4AB) else Color(0xFFB71C1C),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = task.title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.inkPrimary,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = task.description,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkSecondary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(10.dp))

            // Poster + End Date metadata row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isOwnTask) "आपकी पोस्ट" else "${task.posterName} द्वारा",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.inkSecondary,
                    fontWeight = FontWeight.Medium
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.CalendarToday,
                        contentDescription = "Deadline",
                        tint = colors.inkTertiary,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "समय: ${task.endDate}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkTertiary
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Action Buttons
            if (isBloodHelp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onCallClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFC62828),
                            contentColor = PureWhite
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("blood_call_btn_${task.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Call,
                            contentDescription = "Call for blood help",
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "कॉल करें",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Button(
                        onClick = onWhatsAppClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.whatsappBg,
                            contentColor = colors.whatsappFg
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .border(1.dp, colors.whatsappFg.copy(alpha = 0.42f), RoundedCornerShape(12.dp))
                            .testTag("whatsapp_btn_${task.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Chat,
                            contentDescription = "WhatsApp blood poster",
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "WhatsApp",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else if (isOwnTask) {
                OutlinedButton(
                    onClick = onOpenOwnTask,
                    border = BorderStroke(1.2.dp, colors.limeTintBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("own_task_view_btn_${task.id}")
                ) {
                    Text(
                        text = tr("आपकी पोस्ट • मेरे काम में देखें", "Your Post • View in My Tasks"),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onApplyClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primaryActionBg,
                            contentColor = colors.primaryActionFg
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("apply_helper_btn_${task.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Handshake,
                            contentDescription = "Apply as helper",
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = tr("मदद करें", "Help"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = onWhatsAppClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.whatsappBg,
                            contentColor = colors.whatsappFg
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .border(1.dp, colors.whatsappFg.copy(alpha = 0.42f), RoundedCornerShape(12.dp))
                            .testTag("whatsapp_btn_${task.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Chat,
                            contentDescription = "WhatsApp poster",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_whatsapp),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SafetyTipsCard(modifier: Modifier = Modifier) {
    val colors = LocalTarapurColors.current
    Surface(
        color = DeepForestGreen,
        shape = RoundedCornerShape(24.dp),
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (colors.isDark) {
                    Modifier.border(1.dp, colors.cardBorder, RoundedCornerShape(24.dp))
                } else {
                    Modifier
                }
            )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(BrightLimeGreen.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = "Safety tips",
                        tint = BrightLimeGreen,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = stringResource(R.string.safety_tips_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "मदद करते समय सुरक्षित रहें",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrightLimeGreen
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            TarapurConstants.SAFETY_TIPS.forEachIndexed { index, tip ->
                Row(
                    modifier = Modifier.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(BrightLimeGreen)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = tip,
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite.copy(alpha = 0.90f)
                    )
                }
                if (index < TarapurConstants.SAFETY_TIPS.lastIndex) {
                    Spacer(Modifier.height(2.dp))
                }
            }
        }
    }
}
