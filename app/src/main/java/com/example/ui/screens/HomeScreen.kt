package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.RecordVoiceOver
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
import com.example.data.TarapurMapCategory
import com.example.data.UserProfile
import com.example.ui.AutoLiveUpdatesUiState
import com.example.ui.HomeServiceCategory
import com.example.ui.UiState
import com.example.ui.components.HomeLiveOfficialUpdatesTicker
import com.example.ui.components.WardPickerBottomSheet
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestCardDark
import com.example.ui.theme.ForestElevated
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import com.example.util.ExternalIntentHelper
import com.example.util.WhatsAppHelper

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
    selectedServiceCategory: HomeServiceCategory = HomeServiceCategory.ALL,
    onSearchQueryChange: (String) -> Unit,
    onAreaFilterChange: (String) -> Unit,
    onCategoryFilterChange: (String) -> Unit,
    onSelectServiceCategory: (HomeServiceCategory) -> Unit = {},
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
    onOpenSosSheet: () -> Unit = {},
    onOpenQrScanner: () -> Unit = {},
    onOpenTarapurMap: (TarapurMapCategory) -> Unit = {},
    onOpenLiveVoiceChat: () -> Unit = {},
    autoLiveUpdatesState: AutoLiveUpdatesUiState = AutoLiveUpdatesUiState(),
    onOpenSarkariSection: (Int) -> Unit = {},
    onOpenCreateTask: (String) -> Unit,
    onApplyClick: (HelpTask) -> Unit,
    onOpenProfile: () -> Unit,
    isOnline: Boolean,
    onOpenOfflineGuide: () -> Unit,
    showSupportFooter: Boolean,
    onOpenSupportModal: () -> Unit,
    bottomContentPadding: androidx.compose.ui.unit.Dp
) {
    val context = LocalContext.current
    val colors = LocalTarapurColors.current
    val tasks = (opportunitiesState as? UiState.Success)?.data ?: TarapurConstants.DEMO_TARAPUR_TASKS
    val pullRefreshState = rememberPullToRefreshState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas),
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
            // 1. Deep Forest Green Top Bar + SOS/QR Quick Actions + Service Category Chips + Overlapping Hero Card
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Forest Green backdrop extending behind top of hero card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(352.dp)
                            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(DeepForestGreen, ForestCardDark)
                                )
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
                                        .background(BrightLimeGreen.copy(alpha = 0.16f)),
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

                            // Quick Dark/Light Mode Toggle (48dp touch target)
                            IconButton(
                                onClick = { onToggleDarkMode(!isDarkMode) },
                                modifier = Modifier
                                    .size(48.dp)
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
                                    .clickable(onClick = onOpenProfile)
                                    .testTag("home_profile_chip")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.VerifiedUser,
                                        contentDescription = if (isGuest) "Login or Sign Up" else "Profile KYC status",
                                        tint = if (isKycDone) BrightLimeGreen else PureWhite.copy(alpha = 0.82f),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = when {
                                            isGuest -> "Login"
                                            isVerified -> "Verified"
                                            isKycDone -> "KYC Sent"
                                            else -> "Verify"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PureWhite,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            // Discreet Top-Right Admin Shield Button (48dp touch target)
                            IconButton(
                                onClick = onAdminShieldClick,
                                modifier = Modifier
                                    .size(48.dp)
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

                        // Emergency SOS + Bihar Document QR Scanner Action Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = Color(0xFFC62828),
                                shape = RoundedCornerShape(16.dp),
                                shadowElevation = 3.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .border(1.dp, PureWhite.copy(alpha = 0.28f), RoundedCornerShape(16.dp))
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable(onClick = onOpenSosSheet)
                                    .testTag("home_sos_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(PureWhite.copy(alpha = 0.22f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Emergency,
                                            contentDescription = stringResource(R.string.action_sos_emergency),
                                            tint = PureWhite,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = stringResource(R.string.action_sos_emergency),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = PureWhite,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "112 • 102 • 101",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PureWhite.copy(alpha = 0.88f),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            Surface(
                                color = ForestElevated,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .border(1.dp, BrightLimeGreen.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable(onClick = onOpenQrScanner)
                                    .testTag("home_qr_scan_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(BrightLimeGreen.copy(alpha = 0.18f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.QrCodeScanner,
                                            contentDescription = stringResource(R.string.action_scan_qr),
                                            tint = BrightLimeGreen,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = stringResource(R.string.action_scan_qr),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = PureWhite,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Bihar Docs & Posters",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BrightLimeGreen.copy(alpha = 0.9f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        // Interactive Tarapur Google Maps (Pin 813221) + Gemini Live Voice Conversation Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = ForestElevated,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1.12f)
                                    .heightIn(min = 48.dp)
                                    .border(1.dp, BrightLimeGreen.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onOpenTarapurMap(TarapurMapCategory.ALL) }
                                    .testTag("home_tarapur_map_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(BrightLimeGreen),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Map,
                                            contentDescription = stringResource(R.string.action_tarapur_map),
                                            tint = DeepForestGreen,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = stringResource(R.string.action_tarapur_map),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = PureWhite,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "16 Offices, Banks & Hospital",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BrightLimeGreen.copy(alpha = 0.92f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            Surface(
                                color = BrightLimeGreen,
                                shape = RoundedCornerShape(16.dp),
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .weight(0.88f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable(onClick = onOpenLiveVoiceChat)
                                    .testTag("home_live_voice_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(DeepForestGreen),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.RecordVoiceOver,
                                            contentDescription = stringResource(R.string.action_live_voice),
                                            tint = BrightLimeGreen,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(7.dp))
                                    Column {
                                        Text(
                                            text = stringResource(R.string.action_live_voice),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = DeepForestGreen,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "बोलकर बात करें",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DeepForestGreen.copy(alpha = 0.85f),
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        // Service Category Filter Chips Row (All, Health, Documents, Local Help, Government)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .testTag("home_service_category_row"),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HomeServiceCategory.entries.forEach { cat ->
                                val selected = selectedServiceCategory == cat
                                val icon = when (cat) {
                                    HomeServiceCategory.ALL -> Icons.Filled.Apps
                                    HomeServiceCategory.HEALTH -> Icons.Filled.LocalHospital
                                    HomeServiceCategory.DOCUMENTS -> Icons.Filled.Description
                                    HomeServiceCategory.LOCAL_HELP -> Icons.Filled.Handshake
                                    HomeServiceCategory.GOVERNMENT -> Icons.Filled.AccountBalance
                                }
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectServiceCategory(cat) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = cat.label,
                                            tint = if (selected) DeepForestGreen else BrightLimeGreen,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = cat.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BrightLimeGreen,
                                        selectedLabelColor = DeepForestGreen,
                                        containerColor = ForestElevated,
                                        labelColor = PureWhite
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = PureWhite.copy(alpha = 0.22f),
                                        selectedBorderColor = BrightLimeGreen
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 40.dp)
                                        .testTag("home_service_chip_${cat.id}")
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        // Contextual Quick Services Tray when a specific Service Category chip is selected
                        AnimatedVisibility(visible = selectedServiceCategory != HomeServiceCategory.ALL) {
                            Column {
                                HomeCategoryQuickServicesTray(
                                    category = selectedServiceCategory,
                                    onClearCategory = { onSelectServiceCategory(HomeServiceCategory.ALL) },
                                    onOpenSarkariSection = onOpenSarkariSection,
                                    onOpenSosSheet = onOpenSosSheet,
                                    onOpenQrScanner = onOpenQrScanner,
                                    onOpenTarapurMap = onOpenTarapurMap,
                                    onOpenCreateTask = onOpenCreateTask,
                                    onDialNumber = { number -> ExternalIntentHelper.dialHelpline(context, number) }
                                )
                                Spacer(Modifier.height(12.dp))
                            }
                        }

                        // Bright Lime Green (#BFE85A) Hero Card
                        HeroNeedHelpCard(
                            onCategoryClick = { category -> onOpenCreateTask(category) },
                            onCreateTaskClick = { onOpenCreateTask(TarapurConstants.CATEGORY_QUICK_HELP) }
                        )
                    }
                }
            }

            // 1.25 Live Official Updates Ticker (Tarapur NP, Munger NIC, Bihar Bhumi, Scholarship, Munger Univ, Bharti)
            item {
                HomeLiveOfficialUpdatesTicker(
                    state = autoLiveUpdatesState,
                    isOnline = isOnline,
                    onOpenLatestUpdates = { onOpenSarkariSection(9) },
                    onOpenOfficialSource = { url -> ExternalIntentHelper.openOfficialPortal(context, url) },
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(top = 6.dp, bottom = 4.dp)
                )
            }

            // 1.35 Dedicated Tarapur Sarkari Updates (.gov.in & .nic.in Only) Quick Access Strip
            item {
                Surface(
                    color = colors.cardSurface,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 4.dp)
                        .border(1.2.dp, colors.limeTintBorder, RoundedCornerShape(18.dp))
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onOpenSarkariSection(12) }
                        .testTag("home_sarkari_updates_gov_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .padding(horizontal = 14.dp, vertical = 11.dp),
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
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(DeepForestGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AccountBalance,
                                    contentDescription = stringResource(R.string.sarkari_updates_home_shortcut_title),
                                    tint = BrightLimeGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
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
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open Sarkari Updates",
                            tint = colors.headingAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // 1.5 Quick Offline Guide Strip (highlighted automatically when internet is offline/unstable)
            item {
                Surface(
                    color = if (isOnline) colors.cardSurface else colors.warningBg,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 6.dp)
                        .border(
                            width = 1.dp,
                            color = if (isOnline) colors.cardBorder else colors.warningFg.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(18.dp)
                        )
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onOpenOfflineGuide)
                        .testTag("home_offline_guide_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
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
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(if (isOnline) colors.limeTintBg else DeepForestGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isOnline) Icons.Filled.DownloadDone else Icons.Filled.CloudOff,
                                    contentDescription = "Offline Guide",
                                    tint = if (isOnline) colors.limeTintFg else BrightLimeGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isOnline) {
                                        "Offline Guide • Saved Locally"
                                    } else {
                                        "No Internet — Open Offline Guide"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isOnline) colors.headingAccent else colors.warningFg,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "Tarapur officer contacts, helplines & Hindi land glossary",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isOnline) colors.inkSecondary else colors.warningFg.copy(alpha = 0.88f)
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open Offline Guide",
                            tint = if (isOnline) colors.headingAccent else colors.warningFg,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // 2. Nearby Opportunities Header + Search + Area Filter + Category Pills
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
                        Text(
                            text = stringResource(R.string.section_nearby_opportunities),
                            style = MaterialTheme.typography.headlineSmall,
                            color = colors.headingAccent
                        )
                        Surface(
                            color = colors.limeTintBg,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.border(1.dp, colors.limeTintBorder, RoundedCornerShape(50))
                        ) {
                            Text(
                                text = "${tasks.size} open",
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
                                    text = "Search Tarapur tasks...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.inkTertiary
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
                            shape = RoundedCornerShape(16.dp),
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

                    // Category Pills Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val allCategories = listOf("All") + TarapurConstants.CATEGORIES
                        allCategories.forEach { cat ->
                            val selected = selectedCategoryFilter == cat
                            val isBloodCat = cat == TarapurConstants.CATEGORY_URGENT_BLOOD
                            FilterChip(
                                selected = selected,
                                onClick = { onCategoryFilterChange(cat) },
                                label = {
                                    Text(
                                        text = if (isBloodCat) "🩸 $cat" else cat,
                                        fontWeight = if (selected || isBloodCat) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = if (isBloodCat) Color(0xFFC62828) else colors.primaryActionBg,
                                    selectedLabelColor = if (isBloodCat) PureWhite else colors.primaryActionFg,
                                    containerColor = if (isBloodCat) {
                                        if (colors.isDark) Color(0xFF3A1515) else Color(0xFFFFF1F1)
                                    } else {
                                        colors.cardSurface
                                    },
                                    labelColor = if (isBloodCat) Color(0xFFD32F2F) else colors.inkPrimary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = if (isBloodCat) Color(0xFFD32F2F).copy(alpha = 0.55f) else colors.cardBorder,
                                    selectedBorderColor = if (isBloodCat) Color(0xFFC62828) else colors.primaryActionBg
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
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .border(1.dp, colors.cardBorder, RoundedCornerShape(20.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "No matching tasks",
                                tint = colors.inkTertiary,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "No tasks match your filters",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.inkPrimary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Try clearing filters or post a new task in Tarapur.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkSecondary
                            )
                            Spacer(Modifier.height(14.dp))
                            Button(
                                onClick = {
                                    onSearchQueryChange("")
                                    onAreaFilterChange("All Areas")
                                    onCategoryFilterChange("All")
                                    onSelectServiceCategory(HomeServiceCategory.ALL)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.primaryActionBg,
                                    contentColor = colors.primaryActionFg
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Reset Filters", fontWeight = FontWeight.Bold)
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

private data class CategoryQuickShortcut(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@Composable
private fun HomeCategoryQuickServicesTray(
    category: HomeServiceCategory,
    onClearCategory: () -> Unit,
    onOpenSarkariSection: (Int) -> Unit,
    onOpenSosSheet: () -> Unit,
    onOpenQrScanner: () -> Unit,
    onOpenTarapurMap: (TarapurMapCategory) -> Unit,
    onOpenCreateTask: (String) -> Unit,
    onDialNumber: (String) -> Unit
) {
    val colors = LocalTarapurColors.current
    val shortcuts = when (category) {
        HomeServiceCategory.HEALTH -> listOf(
            CategoryQuickShortcut(
                id = "health_map",
                title = "Hospital on Map",
                subtitle = "Route & 1-Tap Call",
                icon = Icons.Filled.Map,
                onClick = { onOpenTarapurMap(TarapurMapCategory.HOSPITAL) }
            ),
            CategoryQuickShortcut(
                id = "health_hospital",
                title = "Anumandal Hospital",
                subtitle = "Tarapur OPD & Health Seva",
                icon = Icons.Filled.LocalHospital,
                onClick = { onOpenSarkariSection(0) }
            ),
            CategoryQuickShortcut(
                id = "health_ambulance",
                title = "Ambulance 102",
                subtitle = "1-Tap Free Dial",
                icon = Icons.Filled.Call,
                onClick = { onDialNumber("102") }
            ),
            CategoryQuickShortcut(
                id = "health_blood",
                title = "Urgent Blood",
                subtitle = "₹0 Free Donor Alert",
                icon = Icons.Filled.Bloodtype,
                onClick = { onOpenCreateTask(TarapurConstants.CATEGORY_URGENT_BLOOD) }
            ),
            CategoryQuickShortcut(
                id = "health_sos",
                title = "Emergency SOS",
                subtitle = "112 • 102 • 104",
                icon = Icons.Filled.Emergency,
                onClick = onOpenSosSheet
            )
        )
        HomeServiceCategory.DOCUMENTS -> listOf(
            CategoryQuickShortcut(
                id = "docs_csc_map",
                title = "CSC / Seva on Map",
                subtitle = "Tarapur 813221 Centers",
                icon = Icons.Filled.Map,
                onClick = { onOpenTarapurMap(TarapurMapCategory.CSC_SEVA) }
            ),
            CategoryQuickShortcut(
                id = "docs_rtps",
                title = "RTPS Certificates",
                subtitle = "Jati, Aay, Niwas",
                icon = Icons.Filled.Description,
                onClick = { onOpenSarkariSection(3) }
            ),
            CategoryQuickShortcut(
                id = "docs_id",
                title = "ID / PAN / Passport",
                subtitle = "Aadhaar & Ration Card",
                icon = Icons.Filled.VerifiedUser,
                onClick = { onOpenSarkariSection(6) }
            ),
            CategoryQuickShortcut(
                id = "docs_print",
                title = "Form & Print (A4)",
                subtitle = "Ready Hindi PDF Forms",
                icon = Icons.Filled.DownloadDone,
                onClick = { onOpenSarkariSection(7) }
            ),
            CategoryQuickShortcut(
                id = "docs_qr",
                title = "Scan Doc QR",
                subtitle = "Verify Bihar Portal",
                icon = Icons.Filled.QrCodeScanner,
                onClick = onOpenQrScanner
            )
        )
        HomeServiceCategory.LOCAL_HELP -> listOf(
            CategoryQuickShortcut(
                id = "help_quick",
                title = "Quick Help Task",
                subtitle = "Nearby Tarapur Helpers",
                icon = Icons.Filled.Bolt,
                onClick = { onOpenCreateTask(TarapurConstants.CATEGORY_QUICK_HELP) }
            ),
            CategoryQuickShortcut(
                id = "help_delivery",
                title = "Pickup & Delivery",
                subtitle = "Tarapur Bazar to Village",
                icon = Icons.Filled.LocalShipping,
                onClick = { onOpenCreateTask(TarapurConstants.CATEGORY_PICKUP_DELIVERY) }
            ),
            CategoryQuickShortcut(
                id = "help_repair",
                title = "Repair & Tech",
                subtitle = "Electrician, Plumber, Phone",
                icon = Icons.Filled.Build,
                onClick = { onOpenCreateTask(TarapurConstants.CATEGORY_REPAIR_TECH) }
            )
        )
        HomeServiceCategory.GOVERNMENT -> listOf(
            CategoryQuickShortcut(
                id = "gov_map",
                title = "Offices on Map",
                subtitle = "Block, SDO, Police, NP",
                icon = Icons.Filled.Map,
                onClick = { onOpenTarapurMap(TarapurMapCategory.BLOCK_GOV) }
            ),
            CategoryQuickShortcut(
                id = "gov_np",
                title = "Nagar Panchayat",
                subtitle = "17 Wards & Complaints",
                icon = Icons.Filled.AccountBalance,
                onClick = { onOpenSarkariSection(1) }
            ),
            CategoryQuickShortcut(
                id = "gov_jameen",
                title = "Jameen / Bhumi",
                subtitle = "Dakhil Kharij & Lagan",
                icon = Icons.Filled.Description,
                onClick = { onOpenSarkariSection(2) }
            ),
            CategoryQuickShortcut(
                id = "gov_sdm",
                title = "SDM / DM Portal",
                subtitle = "Lok Shikayat & Officers",
                icon = Icons.Filled.Shield,
                onClick = { onOpenSarkariSection(4) }
            ),
            CategoryQuickShortcut(
                id = "gov_qr",
                title = "Scan Poster QR",
                subtitle = "Open Official Link",
                icon = Icons.Filled.QrCodeScanner,
                onClick = onOpenQrScanner
            )
        )
        HomeServiceCategory.ALL -> emptyList()
    }

    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(20.dp))
            .testTag("home_category_quick_tray_${category.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${category.label} • ${category.hindiLabel}",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Quick Tarapur services & filtered community feed",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkSecondary
                    )
                }
                Surface(
                    color = colors.limeTintBg,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onClearCategory)
                        .testTag("home_category_clear_button")
                ) {
                    Text(
                        text = "Show All",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.limeTintFg,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                shortcuts.forEach { item ->
                    Surface(
                        color = colors.canvas,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .width(156.dp)
                            .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = item.onClick)
                            .testTag("home_quick_shortcut_${item.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colors.limeTintBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.title,
                                    tint = colors.limeTintFg,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.inkPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = item.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.inkSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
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
private fun HeroNeedHelpCard(
    onCategoryClick: (String) -> Unit,
    onCreateTaskClick: () -> Unit
) {
    Surface(
        color = BrightLimeGreen,
        shape = RoundedCornerShape(26.dp),
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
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
                    text = stringResource(R.string.hero_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = DeepForestGreen,
                    fontWeight = FontWeight.ExtraBold
                )

                // "4 Helpers within 3KM" badge
                Surface(
                    color = DeepForestGreen,
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(BrightLimeGreen)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.hero_helpers_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = BrightLimeGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            Text(
                text = stringResource(R.string.hero_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = DeepForestGreen.copy(alpha = 0.85f)
            )

            Spacer(Modifier.height(16.dp))

            // 3 Dark-Green Category Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HeroCategoryCard(
                    title = TarapurConstants.CATEGORY_QUICK_HELP,
                    icon = Icons.Filled.Bolt,
                    onClick = { onCategoryClick(TarapurConstants.CATEGORY_QUICK_HELP) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hero_cat_quick_help")
                )
                HeroCategoryCard(
                    title = TarapurConstants.CATEGORY_PICKUP_DELIVERY,
                    icon = Icons.Filled.LocalShipping,
                    onClick = { onCategoryClick(TarapurConstants.CATEGORY_PICKUP_DELIVERY) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hero_cat_pickup_delivery")
                )
                HeroCategoryCard(
                    title = TarapurConstants.CATEGORY_REPAIR_TECH,
                    icon = Icons.Filled.Build,
                    onClick = { onCategoryClick(TarapurConstants.CATEGORY_REPAIR_TECH) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hero_cat_repair_tech")
                )
            }

            Spacer(Modifier.height(10.dp))

            // Red Urgent Blood Needed Quick Strip (₹0 Free Voluntary Help)
            Surface(
                color = Color(0xFFC62828),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onCategoryClick(TarapurConstants.CATEGORY_URGENT_BLOOD) }
                    .testTag("hero_cat_urgent_blood")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(PureWhite.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bloodtype,
                                contentDescription = "Urgent Blood Needed",
                                tint = PureWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Urgent Blood Needed (Tarapur Emergency)",
                                style = MaterialTheme.typography.labelLarge,
                                color = PureWhite,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "₹0 Free Voluntary Help • Blood Group & Hospital Alert",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite.copy(alpha = 0.88f)
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Post Blood Request",
                        tint = PureWhite,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Full-width Dark Green "Create Task" Button
            Button(
                onClick = onCreateTaskClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = DeepForestGreen,
                    contentColor = PureWhite
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("create_task_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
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
                    fontWeight = FontWeight.Bold,
                    color = PureWhite
                )
            }
        }
    }
}

@Composable
private fun HeroCategoryCard(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = DeepForestGreen,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .height(102.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(BrightLimeGreen.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = BrightLimeGreen,
                    modifier = Modifier.size(19.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = PureWhite,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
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
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .height(54.dp)
            .border(
                width = 1.dp,
                color = if (isFiltered) colors.primaryActionBg else colors.cardBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .clip(RoundedCornerShape(16.dp))
            .clickable { showWardPicker = true }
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
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (isFiltered) TarapurConstants.shortAreaLabel(selectedArea) else "Ward",
                style = MaterialTheme.typography.labelLarge,
                color = if (isFiltered) colors.primaryActionFg else colors.headingAccent,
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
    onCallClick: () -> Unit,
    onWhatsAppClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalTarapurColors.current
    val isBloodHelp = task.category == TarapurConstants.CATEGORY_URGENT_BLOOD
    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(20.dp),
        shadowElevation = if (colors.isDark) 0.dp else 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = if (isBloodHelp) 1.5.dp else 1.dp,
                color = if (isBloodHelp) Color(0xFFD32F2F).copy(alpha = 0.65f) else colors.cardBorder,
                shape = RoundedCornerShape(20.dp)
            )
            .testTag("opportunity_card_${task.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Top badges: Category + Area + Budget / Free Voluntary
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = if (isBloodHelp) Color(0xFFC62828) else colors.subtleSurface,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isBloodHelp && task.bloodGroup.isNotBlank()) {
                                "🩸 ${task.bloodGroup} Blood"
                            } else {
                                task.category
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isBloodHelp) PureWhite else colors.headingAccent,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        color = colors.canvas,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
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
                        text = if (isBloodHelp) "₹0 • Free" else "₹${task.budgetInr}",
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
                    text = if (isOwnTask) "Posted by You" else "By ${task.posterName}",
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
                        text = "By ${task.endDate}",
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
                            text = "Call Now",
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
                            text = stringResource(R.string.action_apply_helper),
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
                        text = "Stay safe while helping neighbors",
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
