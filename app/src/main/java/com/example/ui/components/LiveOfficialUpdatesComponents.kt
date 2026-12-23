package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AutoLiveUpdateCategory
import com.example.data.LatestUpdatesFilter
import com.example.data.LiveOfficialUpdateItem
import com.example.data.OfficialDomainValidator
import com.example.ui.AutoLiveUpdatesUiState
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestCardDark
import com.example.ui.theme.ForestElevated
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import com.example.util.ExternalIntentHelper
import kotlinx.coroutines.delay

/**
 * Compact "Today's Live Official Update" ticker shown on the Home screen.
 * Cycles automatically through verified official updates from Tarapur & Bihar portals.
 */
@Composable
fun HomeLiveOfficialUpdatesTicker(
    state: AutoLiveUpdatesUiState,
    isOnline: Boolean,
    onOpenLatestUpdates: () -> Unit,
    onOpenOfficialSource: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = state.items
    if (items.isEmpty()) return

    var currentIndex by remember(items.size) { mutableIntStateOf(0) }
    LaunchedEffect(items) {
        if (items.size <= 1) return@LaunchedEffect
        while (true) {
            delay(4600L)
            currentIndex = (currentIndex + 1) % items.size
        }
    }

    val safeIndex = currentIndex.coerceIn(0, items.lastIndex)
    val activeItem = items[safeIndex]

    val infiniteTransition = rememberInfiniteTransition(label = "live_ticker_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Surface(
        color = DeepForestGreen,
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, BrightLimeGreen.copy(alpha = 0.48f), RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onOpenLatestUpdates)
            .testTag("home_live_official_ticker")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top bar: LIVE dot + Official Updates title + Last Updated badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .alpha(if (isOnline) pulseAlpha else 0.5f)
                            .clip(CircleShape)
                            .background(if (isOnline) BrightLimeGreen else Color(0xFFFFCC80))
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (state.usedLiveGoogleSearch) {
                            "LIVE OFFICIAL UPDATES"
                        } else if (!isOnline || state.isOfflineFallback) {
                            "CACHED OFFICIAL UPDATES"
                        } else {
                            "TODAY'S OFFICIAL UPDATES"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = BrightLimeGreen,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Surface(
                    color = ForestElevated,
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = "Last updated",
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (state.isRefreshing) "Updating..." else state.lastUpdatedLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite.copy(alpha = 0.9f),
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }

            // Animated cycling headline
            AnimatedContent(
                targetState = activeItem,
                transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(200)) },
                label = "home_ticker_headline"
            ) { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${item.category.hindiLabel} • ${item.titleHindi}",
                            style = MaterialTheme.typography.titleSmall,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = item.summaryHindi,
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite.copy(alpha = 0.82f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open all live updates",
                        tint = BrightLimeGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Bottom quick action row: [Source] pill + indicator dots + View All
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = ForestCardDark,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .border(1.dp, BrightLimeGreen.copy(alpha = 0.55f), RoundedCornerShape(50))
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            if (OfficialDomainValidator.isStrictOfficialUrl(activeItem.sourceUrl)) {
                                onOpenOfficialSource(activeItem.sourceUrl)
                            }
                        }
                        .testTag("home_ticker_source_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = "Verified official source",
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "[Source] ${activeItem.sourceDomain}",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrightLimeGreen,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = "Open official source",
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }

                Text(
                    text = "${safeIndex + 1}/${items.size} • सभी देखें",
                    style = MaterialTheme.typography.labelSmall,
                    color = PureWhite.copy(alpha = 0.8f),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

/**
 * Full Auto-Fetched Official Live Updates Feed card inside LatestBiharUpdatesSection.
 * Displays 6-hour cached / live Google Search grounded updates with "Last Updated: Time" badge,
 * "Refresh Latest Updates (ताज़ा अपडेट लाएं)" button, and clickable official [Source] links.
 */
@Composable
fun AutoLiveOfficialUpdatesFeedCard(
    state: AutoLiveUpdatesUiState,
    selectedFilter: LatestUpdatesFilter,
    isOnline: Boolean,
    isSpeaking: Boolean,
    onForceRefresh: () -> Unit,
    onSpeakText: (String) -> Unit,
    onStopSpeaking: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val colors = LocalTarapurColors.current

    val filteredItems = remember(state.items, selectedFilter) {
        state.items.filter { item ->
            when (selectedFilter) {
                LatestUpdatesFilter.ALL -> true
                LatestUpdatesFilter.TARAPUR_MUNGER -> item.category == AutoLiveUpdateCategory.TARAPUR_MUNGER
                LatestUpdatesFilter.LAND_BHUMI -> item.category == AutoLiveUpdateCategory.LAND_BHUMI
                LatestUpdatesFilter.SCHOLARSHIP -> item.category == AutoLiveUpdateCategory.SCHOLARSHIP
                LatestUpdatesFilter.MUNGER_UNIV -> item.category == AutoLiveUpdateCategory.MUNGER_UNIVERSITY
                LatestUpdatesFilter.BHARTI -> item.category == AutoLiveUpdateCategory.SARKARI_BHARTI
                LatestUpdatesFilter.YOJANA -> item.category == AutoLiveUpdateCategory.SARKARI_YOJANA
            }
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.5.dp, colors.limeTintBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("auto_live_official_updates_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header row + Status badges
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
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DeepForestGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Public,
                            contentDescription = "Auto Live Official Updates",
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "ऑटो लाइव सरकारी अपडेट्स (Auto-Fetched)",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.headingAccent,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Official .gov.in / .nic.in / .ac.in / tarapurnagarpanchayat.in Only",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkSecondary
                        )
                    }
                }
            }

            // Last Updated: Time badge + Cache/Live status pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = DeepForestGreen,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.testTag("updates_last_updated_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = "Last Updated time",
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "Last Updated: ${state.lastUpdatedLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                val statusLabel = when {
                    state.isRefreshing -> "Google Search Sync..."
                    !isOnline || state.isOfflineFallback -> "Offline Cache"
                    state.isFromCache && state.usedLiveGoogleSearch -> "Cached (6h) • Live Grounded"
                    state.usedLiveGoogleSearch -> "Live Google Search"
                    else -> "Verified Official Portals"
                }
                Surface(
                    color = if (!isOnline || state.isOfflineFallback) colors.warningBg else colors.limeTintBg,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(
                        1.dp,
                        if (!isOnline || state.isOfflineFallback) colors.warningFg.copy(alpha = 0.35f) else colors.limeTintBorder,
                        RoundedCornerShape(50)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (!isOnline || state.isOfflineFallback) Icons.Filled.CloudOff else Icons.Filled.Verified,
                            contentDescription = statusLabel,
                            tint = if (!isOnline || state.isOfflineFallback) colors.warningFg else colors.limeTintFg,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (!isOnline || state.isOfflineFallback) colors.warningFg else colors.limeTintFg,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Prominent 48dp "Refresh Latest Updates (ताज़ा अपडेट लाएं)" Button
            Button(
                onClick = onForceRefresh,
                enabled = !state.isRefreshing,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryActionBg,
                    contentColor = colors.primaryActionFg
                ),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("updates_refresh_live_btn")
            ) {
                if (state.isRefreshing) {
                    CircularProgressIndicator(
                        color = colors.primaryActionFg,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "ताज़ा सरकारी अपडेट्स Google Search से लाए जा रहे हैं...",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Refresh Latest Updates",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Refresh Latest Updates (ताज़ा अपडेट लाएं)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            // Optional Offline / Info note
            if (!state.statusNote.isNullOrBlank()) {
                Surface(
                    color = if (!isOnline || state.isOfflineFallback) colors.warningBg else colors.subtleSurface,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.statusNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (!isOnline || state.isOfflineFallback) colors.warningFg else colors.inkSecondary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            // Update Cards List
            if (filteredItems.isEmpty()) {
                Surface(
                    color = colors.subtleSurface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "इस कैटेगरी के आधिकारिक पोर्टल लिंक नीचे उपलब्ध हैं, या ऊपर 'ताज़ा अपडेट लाएं' बटन दबाएँ।",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkSecondary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                filteredItems.forEach { item ->
                    AutoLiveOfficialUpdateRowCard(
                        item = item,
                        isSpeaking = isSpeaking,
                        onOpenSource = { url ->
                            if (OfficialDomainValidator.isStrictOfficialUrl(url)) {
                                ExternalIntentHelper.openOfficialPortal(context, url)
                            }
                        },
                        onSpeakToggle = {
                            if (isSpeaking) {
                                onStopSpeaking()
                            } else {
                                onSpeakText("${item.titleHindi}. ${item.summaryHindi}")
                            }
                        },
                        onCopy = {
                            if (com.example.ui.security.tryCopyOrNotifyBlocked(context, onShowMessage)) {
                                val payload = "${item.titleHindi}\n${item.summaryHindi}\nOfficial Source: ${item.sourceUrl}"
                                runCatching {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    cm?.setPrimaryClip(ClipData.newPlainText("Tarapur Official Update", payload))
                                }
                                onShowMessage("आधिकारिक अपडेट व लिंक कॉपी हो गया!")
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AutoLiveOfficialUpdateRowCard(
    item: LiveOfficialUpdateItem,
    isSpeaking: Boolean,
    onOpenSource: (String) -> Unit,
    onSpeakToggle: () -> Unit,
    onCopy: () -> Unit
) {
    val colors = LocalTarapurColors.current
    val urgentAccent = Color(0xFFC62828)

    Surface(
        color = colors.subtleSurface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (item.isUrgent) 1.5.dp else 1.dp,
                color = if (item.isUrgent) urgentAccent.copy(alpha = 0.55f) else colors.cardBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .testTag("auto_update_item_${item.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top badges + Speak/Copy quick actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = if (item.isUrgent) urgentAccent else DeepForestGreen,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = item.category.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (item.isUrgent) PureWhite else BrightLimeGreen,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    if (item.statusOrDateBadge.isNotBlank()) {
                        Surface(
                            color = colors.limeTintBg,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.border(1.dp, colors.limeTintBorder, RoundedCornerShape(50))
                        ) {
                            Text(
                                text = item.statusOrDateBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.limeTintFg,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(
                        onClick = onSpeakToggle,
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("auto_update_speak_${item.id}")
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = if (isSpeaking) "Stop speaking" else "Speak update",
                            tint = if (isSpeaking) urgentAccent else colors.headingAccent,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("auto_update_copy_${item.id}")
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

            // Headline & Summary
            Text(
                text = item.titleHindi,
                style = MaterialTheme.typography.titleSmall,
                color = colors.inkPrimary,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                text = item.summaryHindi,
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary
            )

            // Clickable Official [Source] Link Pills (strict .gov.in / .nic.in / .ac.in / tarapurnagarpanchayat.in)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OfficialSourceLinkPill(
                    label = "[Source] ${item.sourceLabel} (${item.sourceDomain})",
                    isPrimary = true,
                    onClick = { onOpenSource(item.sourceUrl) },
                    testTag = "auto_update_primary_source_${item.id}"
                )

                item.extraSources.forEachIndexed { idx, extra ->
                    OfficialSourceLinkPill(
                        label = "[Source] ${extra.title.take(28)}",
                        isPrimary = false,
                        onClick = { onOpenSource(extra.url) },
                        testTag = "auto_update_extra_source_${item.id}_$idx"
                    )
                }
            }
        }
    }
}

@Composable
private fun OfficialSourceLinkPill(
    label: String,
    isPrimary: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = if (isPrimary) DeepForestGreen else colors.cardSurface,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .heightIn(min = 38.dp)
            .border(
                1.dp,
                if (isPrimary) BrightLimeGreen.copy(alpha = 0.65f) else colors.limeTintBorder,
                RoundedCornerShape(10.dp)
            )
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = "Verified Official Source",
                tint = if (isPrimary) BrightLimeGreen else colors.headingAccent,
                modifier = Modifier.size(13.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (isPrimary) PureWhite else colors.headingAccent,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 260.dp)
            )
            Spacer(Modifier.width(5.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = "Open official portal",
                tint = if (isPrimary) BrightLimeGreen else colors.headingAccent,
                modifier = Modifier.size(13.dp)
            )
        }
    }
}
