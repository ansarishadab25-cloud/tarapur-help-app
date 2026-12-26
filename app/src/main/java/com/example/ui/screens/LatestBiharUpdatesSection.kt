package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BiharNoticeAlert
import com.example.data.BiharNoticeCategory
import com.example.data.LatestBiharUpdatesData
import com.example.data.LatestUpdatesFilter
import com.example.data.OfficialUpdatePortalCard
import com.example.ui.AutoLiveUpdatesUiState
import com.example.ui.LiveBiharSearchUiState
import com.example.ui.components.AutoLiveOfficialUpdatesFeedCard
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import com.example.util.ExternalIntentHelper

private val LIVE_BIHAR_GROUNDED_TOPICS = listOf(
    "तारापुर NP व मुंगेर जिला नोटिस" to "Tarapur Nagar Panchayat tarapurnagarpanchayat.in and Munger District munger.nic.in latest notices officer updates",
    "बिहार भूमि / दाखिल-खारिज / सर्वे" to "Bihar Bhumi biharbhumi.bihar.gov.in Dakhil-Kharij Jamabandi Parimarjan Plus Bhu-Abhilekh and DLRS Bihar Special Land Survey latest notice",
    "आज की बिहार सरकारी भर्ती (BTSC/BPSC/Police)" to "Bihar latest sarkari bharti BTSC BPSC BSSC CSBC Bihar Police vacancy date official notice .gov.in",
    "छात्रवृत्ति / MedhaSoft अंतिम तिथि" to "Bihar post matric scholarship pmsonline.bihar.gov.in and medhasoft.bihar.gov.in deadline latest official update",
    "मुंगेर विश्वविद्यालय परीक्षा नोटिस" to "Munger University mungeruniversity.ac.in latest exam form date admission admit card result official notification",
    "बिहार सरकारी योजना (Udyami / 7 Nishchay)" to "Bihar Mukhyamantri Udyami Yojana udyami.bihar.gov.in and 7 Nishchay Student Credit Card official update"
)

@Composable
fun LatestBiharUpdatesSection(
    liveNotices: List<BiharNoticeAlert>,
    autoLiveUpdatesState: AutoLiveUpdatesUiState = AutoLiveUpdatesUiState(),
    onAutoLoadLiveUpdates: () -> Unit = {},
    onForceRefreshLiveUpdates: () -> Unit = {},
    liveSearchState: LiveBiharSearchUiState = LiveBiharSearchUiState.Idle,
    isOnline: Boolean = true,
    isSpeaking: Boolean = false,
    onRunLiveBiharSearch: (String) -> Unit = {},
    onClearLiveBiharSearch: () -> Unit = {},
    onSpeakText: (String) -> Unit = {},
    onStopSpeaking: () -> Unit = {},
    onShowMessage: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val colors = LocalTarapurColors.current
    var selectedFilter by rememberSaveable { mutableStateOf(LatestUpdatesFilter.ALL) }

    // Automatically fetch latest updates on load (respects 6-hour local cache automatically)
    LaunchedEffect(isOnline) {
        onAutoLoadLiveUpdates()
    }

    val filteredLiveNotices = liveNotices.filter { notice ->
        when (selectedFilter) {
            LatestUpdatesFilter.ALL -> true
            LatestUpdatesFilter.TARAPUR_MUNGER -> notice.category == BiharNoticeCategory.TARAPUR_LOCAL
            LatestUpdatesFilter.LAND_BHUMI -> notice.category == BiharNoticeCategory.TARAPUR_LOCAL ||
                notice.category == BiharNoticeCategory.SARKARI_YOJANA
            LatestUpdatesFilter.SCHOLARSHIP -> notice.category == BiharNoticeCategory.SCHOLARSHIP
            LatestUpdatesFilter.MUNGER_UNIV -> notice.category == BiharNoticeCategory.MUNGER_UNIVERSITY
            LatestUpdatesFilter.BHARTI -> notice.category == BiharNoticeCategory.SARKARI_BHARTI
            LatestUpdatesFilter.YOJANA -> notice.category == BiharNoticeCategory.SARKARI_YOJANA ||
                notice.category == BiharNoticeCategory.TARAPUR_LOCAL
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.testTag("latest_bihar_updates_section")
    ) {
        // Hero Banner: Verified Official .gov.in / .nic.in / .ac.in / tarapurnagarpanchayat.in Only
        Card(
            colors = CardDefaults.cardColors(containerColor = DeepForestGreen),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, colors.headerBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(BrightLimeGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Campaign,
                            contentDescription = "Latest Bihar & Tarapur Updates",
                            tint = DeepForestGreen,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ताज़ा बिहार व तारापुर अपडेट्स (Live Official)",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = "Verified official portals",
                                tint = BrightLimeGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Official .gov.in / .nic.in / .ac.in / .co.in / .org & Dept. Updates",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrightLimeGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "तारापुर नगर पंचायत, मुंगेर जिला, बिहार भूमि / भू-अभिलेख / विशेष सर्वेक्षण, छात्रवृत्ति डेडलाइन, मुंगेर विश्वविद्यालय, सरकारी भर्ती व योजनाओं के ऑटो लाइव आधिकारिक अपडेट्स।",
                    style = MaterialTheme.typography.bodySmall,
                    color = PureWhite.copy(alpha = 0.9f)
                )
            }
        }

        // Category Filter Chips (controls both Auto-Fetched Live Updates AND Official Portal Cards)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LatestUpdatesFilter.entries.forEach { filter ->
                val selected = filter == selectedFilter
                FilterChip(
                    selected = selected,
                    onClick = { selectedFilter = filter },
                    label = {
                        Text(
                            text = filter.label,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.primaryActionBg,
                        selectedLabelColor = colors.primaryActionFg,
                        containerColor = colors.subtleSurface,
                        labelColor = colors.inkPrimary
                    ),
                    modifier = Modifier.testTag("updates_filter_${filter.name.lowercase()}")
                )
            }
        }

        // Auto-Fetched Live Official Updates Feed (6-Hour Smart Cache + Manual Refresh + Clickable [Source] Pills)
        AutoLiveOfficialUpdatesFeedCard(
            state = autoLiveUpdatesState,
            selectedFilter = selectedFilter,
            isOnline = isOnline,
            isSpeaking = isSpeaking,
            onForceRefresh = onForceRefreshLiveUpdates,
            onSpeakText = onSpeakText,
            onStopSpeaking = onStopSpeaking,
            onShowMessage = onShowMessage
        )

        // Real-Time On-Demand Google Search Grounding Card
        LiveGoogleSearchBiharCard(
            liveSearchState = liveSearchState,
            isOnline = isOnline,
            isSpeaking = isSpeaking,
            onRunSearch = onRunLiveBiharSearch,
            onClearSearch = onClearLiveBiharSearch,
            onSpeakText = onSpeakText,
            onStopSpeaking = onStopSpeaking,
            onOpenUrl = { url -> ExternalIntentHelper.openOfficialPortal(context, url) },
            onCopyText = { text ->
                if (com.example.ui.security.tryCopyOrNotifyBlocked(context, onShowMessage)) {
                    runCatching {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        cm?.setPrimaryClip(ClipData.newPlainText("Live Bihar Update", text))
                    }
                    onShowMessage("अपडेट क्लिपबोर्ड पर कॉपी हो गया!")
                }
            }
        )

        // Live Admin Pinned & Fresh Alerts from Firestore
        if (filteredLiveNotices.isNotEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.5.dp, colors.limeTintBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("live_admin_notices_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.PushPin,
                            contentDescription = "Live Pinned Alerts",
                            tint = colors.headingAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "लाइव तारापुर / बिहार अलर्ट्स (Live Admin Notices)",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.headingAccent,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    filteredLiveNotices.forEach { notice ->
                        LiveAdminNoticeItemCard(
                            notice = notice,
                            onOpenOfficialUrl = { url ->
                                ExternalIntentHelper.openOfficialPortal(context, url)
                            }
                        )
                    }
                }
            }
        }

        // 0A. Tarapur Nagar Panchayat & Munger District Official Portals
        if (selectedFilter == LatestUpdatesFilter.ALL || selectedFilter == LatestUpdatesFilter.TARAPUR_MUNGER) {
            UpdatesCategoryWrapperCard(
                icon = Icons.Filled.LocationCity,
                badge = "Tarapur & Munger",
                title = "1. तारापुर नगर पंचायत व मुंगेर जिला (Civic & Officers)",
                subtitle = "tarapurnagarpanchayat.in (Wards 01–17) • munger.nic.in (DM/SDO Notices)",
                highlightUrgent = false,
                testTag = "updates_section_tarapur_munger"
            ) {
                LatestBiharUpdatesData.TARAPUR_MUNGER_UPDATES.forEachIndexed { index, item ->
                    if (index > 0) Spacer(Modifier.height(10.dp))
                    VerifiedOfficialPortalCard(
                        item = item,
                        onOpenPortal = { ExternalIntentHelper.openOfficialPortal(context, item.url) }
                    )
                }
            }
        }

        // 0B. Bihar Bhumi, Bhu-Abhilekh & Companion Official Land Portals
        if (selectedFilter == LatestUpdatesFilter.ALL || selectedFilter == LatestUpdatesFilter.LAND_BHUMI) {
            UpdatesCategoryWrapperCard(
                icon = Icons.Filled.Landscape,
                badge = "7 Official Land Portals",
                title = "2. बिहार भूमि, भू-अभिलेख व विशेष सर्वेक्षण (Land Portals)",
                subtitle = "Bihar Bhumi • Bhu-Abhilekh • RoR 2025 • Bhu-Naksha • Bhu-Lagan • Parimarjan Plus • DLRS Survey",
                highlightUrgent = false,
                testTag = "updates_section_land_bhumi"
            ) {
                LatestBiharUpdatesData.LAND_BHUMI_UPDATES.forEachIndexed { index, item ->
                    if (index > 0) Spacer(Modifier.height(10.dp))
                    VerifiedOfficialPortalCard(
                        item = item,
                        onOpenPortal = { ExternalIntentHelper.openOfficialPortal(context, item.url) }
                    )
                }
            }
        }

        // 3. Bihar Scholarship & Board Exams (छात्रवृत्ति व बिहार बोर्ड)
        if (selectedFilter == LatestUpdatesFilter.ALL || selectedFilter == LatestUpdatesFilter.SCHOLARSHIP) {
            UpdatesCategoryWrapperCard(
                icon = Icons.Filled.EventAvailable,
                badge = "Scholarships & 12th",
                title = "3. छात्रवृत्ति व बिहार बोर्ड (Scholarships & BSEB 12th)",
                subtitle = "Azim Premji ₹30,000/yr • BSEB Inter / BBOSE • PMS BC/EBC • MedhaSoft DBT",
                highlightUrgent = true,
                testTag = "updates_section_scholarship"
            ) {
                LatestBiharUpdatesData.SCHOLARSHIP_UPDATES.forEachIndexed { index, item ->
                    if (index > 0) Spacer(Modifier.height(10.dp))
                    VerifiedOfficialPortalCard(
                        item = item,
                        onOpenPortal = { ExternalIntentHelper.openOfficialPortal(context, item.url) }
                    )
                }
            }
        }

        // 4. Munger University (मुंगेर विश्वविद्यालय — Live Notices)
        if (selectedFilter == LatestUpdatesFilter.ALL || selectedFilter == LatestUpdatesFilter.MUNGER_UNIV) {
            UpdatesCategoryWrapperCard(
                icon = Icons.Filled.School,
                badge = "mungeruniversity.ac.in",
                title = "4. मुंगेर विश्वविद्यालय (Munger University — Live Notices)",
                subtitle = "UMIS परीक्षा फॉर्म/एडमिशन • All Notifications • Results • Online CLC/DocSewa",
                highlightUrgent = false,
                testTag = "updates_section_munger_univ"
            ) {
                LatestBiharUpdatesData.MUNGER_UNIVERSITY_UPDATES.forEachIndexed { index, item ->
                    if (index > 0) Spacer(Modifier.height(10.dp))
                    VerifiedOfficialPortalCard(
                        item = item,
                        onOpenPortal = { ExternalIntentHelper.openOfficialPortal(context, item.url) }
                    )
                }
            }
        }

        // 5. Bihar & All-India Sarkari Bharti (सरकारी भर्ती)
        if (selectedFilter == LatestUpdatesFilter.ALL || selectedFilter == LatestUpdatesFilter.BHARTI) {
            UpdatesCategoryWrapperCard(
                icon = Icons.Filled.WorkspacePremium,
                badge = "Official Bharti",
                title = "5. सरकारी भर्ती (UIIC, SEBI, BTSC, BPSC, BSSC, CSBC)",
                subtitle = "UIIC Assistant (400 पद) • SEBI Grade A (184 पद) • BTSC • BPSC • BSSC • Bihar Police",
                highlightUrgent = false,
                testTag = "updates_section_bharti"
            ) {
                LatestBiharUpdatesData.SARKARI_BHARTI_UPDATES.forEachIndexed { index, item ->
                    if (index > 0) Spacer(Modifier.height(10.dp))
                    VerifiedOfficialPortalCard(
                        item = item,
                        onOpenPortal = { ExternalIntentHelper.openOfficialPortal(context, item.url) }
                    )
                }
            }
        }

        // 6. Bihar & Central Sarkari Yojana (सरकारी योजनाएं व आधिकारिक अपडेट)
        if (selectedFilter == LatestUpdatesFilter.ALL || selectedFilter == LatestUpdatesFilter.YOJANA) {
            UpdatesCategoryWrapperCard(
                icon = Icons.Filled.AccountBalance,
                badge = "Govt Schemes & Posts",
                title = "6. सरकारी योजनाएं व विभाग अपडेट (DFPD, Udyami, 7 Nishchay)",
                subtitle = "@fooddeptgoi आधिकारिक पोस्ट • मुख्यमंत्री उद्यमी योजना • 7 निश्चय युवा मिशन",
                highlightUrgent = false,
                testTag = "updates_section_yojana"
            ) {
                LatestBiharUpdatesData.SARKARI_YOJANA_UPDATES.forEachIndexed { index, item ->
                    if (index > 0) Spacer(Modifier.height(10.dp))
                    VerifiedOfficialPortalCard(
                        item = item,
                        onOpenPortal = { ExternalIntentHelper.openOfficialPortal(context, item.url) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveGoogleSearchBiharCard(
    liveSearchState: LiveBiharSearchUiState,
    isOnline: Boolean,
    isSpeaking: Boolean,
    onRunSearch: (String) -> Unit,
    onClearSearch: () -> Unit,
    onSpeakText: (String) -> Unit,
    onStopSpeaking: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onCopyText: (String) -> Unit
) {
    val colors = LocalTarapurColors.current
    var liveQuery by rememberSaveable { mutableStateOf("") }

    Card(
        colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.5.dp, colors.limeTintBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("live_google_search_bihar_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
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
                            .size(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(DeepForestGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Public,
                            contentDescription = "Real-time Google Search Grounding",
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Live Google Search • आज के अपडेट्स",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.headingAccent,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Real-Time Bharti, Scholarship, Munger Univ & Yojana Search",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkSecondary
                        )
                    }
                }
                if (liveSearchState !is LiveBiharSearchUiState.Idle) {
                    IconButton(
                        onClick = {
                            liveQuery = ""
                            onClearSearch()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("live_bihar_search_clear_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Clear search",
                            tint = colors.inkSecondary
                        )
                    }
                }
            }

            // Custom Real-Time Search Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = liveQuery,
                    onValueChange = { liveQuery = it.take(180) },
                    placeholder = {
                        Text(
                            text = "जैसे: आज की बिहार भर्ती, Munger Univ Exam या Scholarship...",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkTertiary
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            if (liveQuery.trim().length >= 3) {
                                onRunSearch(liveQuery.trim())
                            }
                        }
                    ),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = colors.inkPrimary,
                        unfocusedTextColor = colors.inkPrimary,
                        focusedContainerColor = colors.subtleSurface,
                        unfocusedContainerColor = colors.subtleSurface,
                        focusedBorderColor = colors.headingAccent,
                        unfocusedBorderColor = colors.cardBorder
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("live_bihar_search_input")
                )

                Button(
                    onClick = {
                        if (liveQuery.trim().length >= 3) {
                            onRunSearch(liveQuery.trim())
                        }
                    },
                    enabled = liveQuery.trim().length >= 3 && liveSearchState !is LiveBiharSearchUiState.Loading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryActionBg,
                        contentColor = colors.primaryActionFg
                    ),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("live_bihar_search_go_btn")
                ) {
                    if (liveSearchState is LiveBiharSearchUiState.Loading) {
                        CircularProgressIndicator(
                            color = colors.primaryActionFg,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search live Bihar updates",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // 1-Tap Quick Real-Time Grounded Query Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LIVE_BIHAR_GROUNDED_TOPICS.forEachIndexed { idx, (label, prompt) ->
                    Surface(
                        color = colors.limeTintBg,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .border(1.dp, colors.limeTintBorder, RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                liveQuery = label
                                onRunSearch(prompt)
                            }
                            .testTag("live_bihar_quick_chip_$idx")
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.limeTintFg,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Grounded Search Result Display
            when (liveSearchState) {
                is LiveBiharSearchUiState.Idle -> {
                    if (!isOnline) {
                        Text(
                            text = "Offline mode: इंटरनेट जुड़ते ही रियल-टाइम Google Search से आज के बिहार नोटिस मिलेंगे। नीचे आधिकारिक लिंक हमेशा उपलब्ध हैं।",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.warningFg
                        )
                    }
                }
                is LiveBiharSearchUiState.Loading -> {
                    Surface(
                        color = colors.subtleSurface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                color = colors.headingAccent,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = "Google Search से आज के आधिकारिक बिहार अपडेट्स खोजे जा रहे हैं...",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                is LiveBiharSearchUiState.Error -> {
                    Surface(
                        color = colors.errorBg,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = liveSearchState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.errorFg,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                is LiveBiharSearchUiState.Success -> {
                    val result = liveSearchState.result
                    Surface(
                        color = colors.subtleSurface,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, colors.limeTintBorder, RoundedCornerShape(16.dp))
                            .testTag("live_bihar_search_result_box")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Surface(
                                    color = DeepForestGreen,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = if (result.usedLiveGoogleSearch) {
                                            "Google Search Grounded"
                                        } else {
                                            "Official Bihar Portal Guide"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrightLimeGreen,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    IconButton(
                                        onClick = {
                                            if (isSpeaking) onStopSpeaking() else onSpeakText(result.hindiSummary)
                                        },
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(colors.cardSurface)
                                            .testTag("live_bihar_result_speak_btn")
                                    ) {
                                        Icon(
                                            imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = if (isSpeaking) "Stop speaking" else "Speak update",
                                            tint = if (isSpeaking) Color(0xFFD32F2F) else colors.headingAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onCopyText(result.hindiSummary) },
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(colors.cardSurface)
                                            .testTag("live_bihar_result_copy_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ContentCopy,
                                            contentDescription = "Copy update",
                                            tint = colors.headingAccent,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = result.hindiSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkPrimary,
                                fontWeight = FontWeight.Medium
                            )

                            if (result.sources.isNotEmpty()) {
                                Text(
                                    text = "Verified Sources & Official Links:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.headingAccent,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    result.sources.forEachIndexed { idx, src ->
                                        OutlinedButton(
                                            onClick = { onOpenUrl(src.url) },
                                            border = BorderStroke(
                                                1.dp,
                                                if (src.isOfficialGovt) colors.headingAccent else colors.cardBorder
                                            ),
                                            shape = RoundedCornerShape(12.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("live_bihar_source_btn_$idx")
                                        ) {
                                            Icon(
                                                imageVector = if (src.isOfficialGovt) Icons.Filled.Verified else Icons.AutoMirrored.Filled.OpenInNew,
                                                contentDescription = src.title,
                                                tint = colors.headingAccent,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(Modifier.width(5.dp))
                                            Text(
                                                text = "[Source] ${src.title}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.inkPrimary,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.widthIn(max = 195.dp)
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
private fun LiveAdminNoticeItemCard(
    notice: BiharNoticeAlert,
    onOpenOfficialUrl: (String) -> Unit
) {
    val colors = LocalTarapurColors.current
    val isUrgent = notice.urgent

    Surface(
        color = if (isUrgent) colors.errorBg else colors.subtleSurface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (notice.pinned || isUrgent) 1.5.dp else 1.dp,
                color = if (isUrgent) colors.errorFg.copy(alpha = 0.45f) else colors.cardBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .testTag("live_notice_item_${notice.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (notice.pinned) {
                    Surface(
                        color = BrightLimeGreen,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "PINNED",
                            style = MaterialTheme.typography.labelSmall,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                if (isUrgent) {
                    Surface(
                        color = Color(0xFFC62828),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "URGENT",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                Surface(
                    color = colors.limeTintBg,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = notice.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.limeTintFg,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            Text(
                text = notice.title,
                style = MaterialTheme.typography.titleSmall,
                color = if (isUrgent) colors.errorFg else colors.inkPrimary,
                fontWeight = FontWeight.ExtraBold
            )

            if (notice.deadlineText.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "अंतिम तिथि / अवधि: ${notice.deadlineText}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isUrgent) colors.errorFg else colors.headingAccent,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(4.dp))

            Text(
                text = notice.summary,
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkPrimary
            )

            if (notice.officialUrl.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { onOpenOfficialUrl(notice.officialUrl) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryActionBg,
                        contentColor = colors.primaryActionFg
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("live_notice_open_url_${notice.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = "Open Official Portal",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Open Verified Official Link",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun UpdatesCategoryWrapperCard(
    icon: ImageVector,
    badge: String,
    title: String,
    subtitle: String,
    highlightUrgent: Boolean,
    testTag: String,
    content: @Composable () -> Unit
) {
    val colors = LocalTarapurColors.current
    Card(
        colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(
            width = if (highlightUrgent) 1.5.dp else 1.dp,
            color = if (highlightUrgent) colors.warningFg.copy(alpha = 0.55f) else colors.cardBorder
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (highlightUrgent) Color(0xFFC62828) else DeepForestGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = if (highlightUrgent) PureWhite else BrightLimeGreen,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = if (highlightUrgent) colors.errorBg else colors.limeTintBg,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.border(
                            1.dp,
                            if (highlightUrgent) colors.errorFg.copy(alpha = 0.4f) else colors.limeTintBorder,
                            RoundedCornerShape(6.dp)
                        )
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (highlightUrgent) colors.errorFg else colors.limeTintFg,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkSecondary
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
private fun VerifiedOfficialPortalCard(
    item: OfficialUpdatePortalCard,
    onOpenPortal: () -> Unit
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = if (item.urgent) colors.errorBg else colors.subtleSurface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (item.urgent) 1.5.dp else 1.dp,
                color = if (item.urgent) colors.errorFg.copy(alpha = 0.45f) else colors.cardBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .testTag("official_update_card_${item.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = if (item.urgent) Color(0xFFC62828) else colors.limeTintBg,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = item.badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (item.urgent) PureWhite else colors.limeTintFg,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                if (!item.deadlinePill.isNullOrBlank()) {
                    Surface(
                        color = BrightLimeGreen,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = item.deadlinePill,
                            style = MaterialTheme.typography.labelSmall,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            Text(
                text = item.titleHindi,
                style = MaterialTheme.typography.titleSmall,
                color = if (item.urgent) colors.errorFg else colors.inkPrimary,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = item.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkPrimary
            )

            if (!item.reminderNote.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = colors.cardSurface,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.warningFg.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = if (item.urgent) Icons.Filled.Warning else Icons.Filled.Info,
                            contentDescription = "Important reminder",
                            tint = colors.warningFg,
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = item.reminderNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Verified,
                    contentDescription = "Official government domain",
                    tint = colors.whatsappFg,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = item.officialDomain,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkSecondary,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = onOpenPortal,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (item.urgent) BrightLimeGreen else colors.primaryActionBg,
                    contentColor = if (item.urgent) DeepForestGreen else colors.primaryActionFg
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("official_update_btn_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = item.ctaLabel,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = item.ctaLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
