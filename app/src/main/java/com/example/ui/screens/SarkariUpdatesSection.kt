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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Verified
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.OfficialDomainValidator
import com.example.data.SarkariUpdateTopic
import com.example.data.StrictTarapurGovCatalog
import com.example.data.TarapurSarkariUpdateItem
import com.example.ui.LiveBiharSearchUiState
import com.example.ui.TarapurSarkariUpdatesUiState
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestCardDark
import com.example.ui.theme.ForestElevated
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import com.example.util.ExternalIntentHelper

private val TARAPUR_SARKARI_QUICK_QUERIES = listOf(
    "मुंगेर DM / तारापुर नोटिस" to "Munger District munger.nic.in and Tarapur Block latest official notice announcement",
    "PM आवास योजना (तारापुर)" to "PM Awas Yojana Gramin pmayg.nic.in Tarapur Block Munger Bihar beneficiary list and installment update",
    "मुख्यमंत्री उद्यमी योजना" to "Bihar Mukhyamantri Udyami Yojana udyami.bihar.gov.in latest official notice eligibility dates",
    "राशन कार्ड / ePDS बिहार" to "ePDS Bihar epds.bihar.gov.in Tarapur Munger ration card e-KYC and new application official update",
    "वृद्धा / विधवा पेंशन (SSPMIS)" to "SSPMIS Bihar sspmis.bihar.gov.in old age widow disability pension payment and e-KYC update",
    "किसान DBT व बीज अनुदान" to "DBT Agriculture Bihar dbtagriculture.bihar.gov.in kisan diesel seed subsidy latest scheme"
)

@Composable
fun SarkariUpdatesSection(
    state: TarapurSarkariUpdatesUiState,
    isOnline: Boolean,
    isSpeaking: Boolean,
    onAutoLoad: () -> Unit,
    onForceRefresh: () -> Unit,
    onSelectTopic: (SarkariUpdateTopic) -> Unit,
    onSearchQuery: (String) -> Unit,
    onClearSearch: () -> Unit,
    onSpeakText: (String) -> Unit,
    onStopSpeaking: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val colors = LocalTarapurColors.current
    var searchInput by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(isOnline) {
        onAutoLoad()
    }

    // Strict UI-level defense-in-depth: guarantee ONLY .gov.in and .nic.in items ever render
    val strictGovItems = remember(state.items, state.selectedTopic) {
        state.items
            .filter { OfficialDomainValidator.isStrictGovOrNicUrl(it.portalUrl) }
            .filter { state.selectedTopic == SarkariUpdateTopic.ALL || it.topic == state.selectedTopic }
    }

    fun openGovUrlOnly(url: String) {
        if (OfficialDomainValidator.isStrictGovOrNicUrl(url)) {
            ExternalIntentHelper.openOfficialPortal(context, url)
        } else {
            onShowMessage("केवल सत्यापित .gov.in और .nic.in सरकारी पोर्टल ही खोले जा सकते हैं।")
        }
    }

    fun copyToClipboard(label: String, text: String) {
        if (!com.example.ui.security.tryCopyOrNotifyBlocked(context, onShowMessage)) return
        runCatching {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            cm?.setPrimaryClip(ClipData.newPlainText(label, text))
        }
        onShowMessage("सरकारी अपडेट और आधिकारिक लिंक कॉपी हो गया!")
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.testTag("sarkari_updates_section")
    ) {
        // 1. Hero Banner: Tarapur Region Official .gov.in & .nic.in Only
        Card(
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, BrightLimeGreen.copy(alpha = 0.4f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(DeepForestGreen, ForestCardDark)))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(BrightLimeGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GppGood,
                            contentDescription = stringResource(R.string.sarkari_updates_domain_badge),
                            tint = DeepForestGreen,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.sarkari_updates_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(Modifier.height(3.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                color = BrightLimeGreen,
                                shape = RoundedCornerShape(50)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Verified,
                                        contentDescription = "Verified government domains only",
                                        tint = DeepForestGreen,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(R.string.sarkari_updates_domain_badge),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DeepForestGreen,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.sarkari_updates_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = PureWhite.copy(alpha = 0.9f)
                )

                // Status & Last Updated Pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = ForestElevated,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.testTag("sarkari_updates_last_updated_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Schedule,
                                contentDescription = "Last updated",
                                tint = BrightLimeGreen,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "Updated: ${state.lastUpdatedLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    val groundingStatus = when {
                        state.isRefreshing -> "Google Search Grounding..."
                        !isOnline || state.isOfflineFallback -> "Offline Verified Cache"
                        state.usedLiveGoogleSearch -> "Google Search Grounded"
                        else -> "Official .gov.in / .nic.in"
                    }
                    Surface(
                        color = ForestElevated,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.border(
                            1.dp,
                            BrightLimeGreen.copy(alpha = 0.45f),
                            RoundedCornerShape(50)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (!isOnline || state.isOfflineFallback) Icons.Filled.CloudOff else Icons.Filled.Public,
                                contentDescription = groundingStatus,
                                tint = BrightLimeGreen,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = groundingStatus,
                                style = MaterialTheme.typography.labelSmall,
                                color = BrightLimeGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // 48dp+ Primary Fetch Live Tarapur Updates Button
                Button(
                    onClick = onForceRefresh,
                    enabled = !state.isRefreshing,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrightLimeGreen,
                        contentColor = DeepForestGreen
                    ),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("sarkari_updates_refresh_btn")
                ) {
                    if (state.isRefreshing) {
                        CircularProgressIndicator(
                            color = DeepForestGreen,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "तारापुर के ताज़ा .gov.in / .nic.in अपडेट्स खोजे जा रहे हैं...",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Fetch live Tarapur updates",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.sarkari_updates_fetch_btn),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        // Optional Offline / Status Info Banner
        if (!state.statusNote.isNullOrBlank()) {
            Surface(
                color = if (!isOnline || state.isOfflineFallback) colors.warningBg else colors.limeTintBg,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = state.statusNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (!isOnline || state.isOfflineFallback) colors.warningFg else colors.limeTintFg,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                )
            }
        }

        // 2. Live Google Search Grounding Box for Tarapur News & Yojana (.gov.in / .nic.in Only)
        SarkariUpdatesGroundedSearchCard(
            query = searchInput,
            onQueryChange = { searchInput = it.take(180) },
            searchState = state.customSearchState,
            isSpeaking = isSpeaking,
            onRunSearch = { prompt -> onSearchQuery(prompt) },
            onClearSearch = {
                searchInput = ""
                onClearSearch()
            },
            onOpenGovUrl = ::openGovUrlOnly,
            onSpeakText = onSpeakText,
            onStopSpeaking = onStopSpeaking,
            onCopyText = { text -> copyToClipboard("Tarapur Sarkari Update", text) }
        )

        // 3. Topic Filter Chips Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SarkariUpdateTopic.entries.forEach { topic ->
                val selected = topic == state.selectedTopic
                FilterChip(
                    selected = selected,
                    onClick = { onSelectTopic(topic) },
                    label = {
                        Text(
                            text = topic.label,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.primaryActionBg,
                        selectedLabelColor = colors.primaryActionFg,
                        containerColor = colors.subtleSurface,
                        labelColor = colors.inkPrimary
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("sarkari_topic_chip_${topic.id}")
                )
            }
        }

        // 4. Verified Tarapur News & Yojana Update Cards (Strictly .gov.in & .nic.in)
        if (strictGovItems.isEmpty()) {
            Surface(
                color = colors.cardSurface,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.cardBorder, RoundedCornerShape(18.dp))
            ) {
                Text(
                    text = "इस विषय पर ताज़ा अपडेट्स लाने के लिए ऊपर 'Fetch Live Tarapur Updates' दबाएँ या नीचे आधिकारिक .gov.in / .nic.in पोर्टल खोलें।",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkSecondary,
                    modifier = Modifier.padding(14.dp)
                )
            }
        } else {
            strictGovItems.forEach { item ->
                TarapurSarkariUpdateCard(
                    item = item,
                    isSpeaking = isSpeaking,
                    onOpenGovUrl = ::openGovUrlOnly,
                    onSpeakToggle = {
                        if (isSpeaking) {
                            onStopSpeaking()
                        } else {
                            val speech = buildString {
                                append(item.titleHindi).append(". ").append(item.summaryHindi)
                                if (item.eligibilityOrAction.isNotBlank()) {
                                    append(" ").append(item.eligibilityOrAction)
                                }
                            }
                            onSpeakText(speech)
                        }
                    },
                    onCopy = {
                        val payload = buildString {
                            append(item.titleHindi).append("\n")
                            append(item.summaryHindi).append("\n")
                            if (item.eligibilityOrAction.isNotBlank()) {
                                append(item.eligibilityOrAction).append("\n")
                            }
                            append("Official Portal (${item.portalDomain}): ${item.portalUrl}")
                        }
                        copyToClipboard("Tarapur Sarkari Update", payload)
                    }
                )
            }
        }

        // 5. Direct Verified .gov.in & .nic.in Portals Directory for Tarapur Residents
        VerifiedGovNicPortalsDirectoryCard(
            selectedTopic = state.selectedTopic,
            onOpenGovUrl = ::openGovUrlOnly
        )
    }
}

@Composable
private fun SarkariUpdatesGroundedSearchCard(
    query: String,
    onQueryChange: (String) -> Unit,
    searchState: LiveBiharSearchUiState,
    isSpeaking: Boolean,
    onRunSearch: (String) -> Unit,
    onClearSearch: () -> Unit,
    onOpenGovUrl: (String) -> Unit,
    onSpeakText: (String) -> Unit,
    onStopSpeaking: () -> Unit,
    onCopyText: (String) -> Unit
) {
    val colors = LocalTarapurColors.current

    Card(
        colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.2.dp, colors.limeTintBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sarkari_updates_search_card")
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
                    Text(
                        text = "Live Google Search • तारापुर योजना व न्यूज़",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Results filtered strictly to .gov.in & .nic.in portals",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkSecondary
                    )
                }
                if (searchState !is LiveBiharSearchUiState.Idle) {
                    IconButton(
                        onClick = onClearSearch,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("sarkari_updates_clear_search_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Clear search",
                            tint = colors.inkSecondary
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.sarkari_updates_search_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkTertiary
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            if (query.trim().length >= 3) onRunSearch(query.trim())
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
                        .testTag("sarkari_updates_search_input")
                )

                Button(
                    onClick = { if (query.trim().length >= 3) onRunSearch(query.trim()) },
                    enabled = query.trim().length >= 3 && searchState !is LiveBiharSearchUiState.Loading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryActionBg,
                        contentColor = colors.primaryActionFg
                    ),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("sarkari_updates_search_submit_btn")
                ) {
                    if (searchState is LiveBiharSearchUiState.Loading) {
                        CircularProgressIndicator(
                            color = colors.primaryActionFg,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search official Tarapur updates",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Quick Tarapur News & Yojana Grounded Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TARAPUR_SARKARI_QUICK_QUERIES.forEachIndexed { idx, (label, prompt) ->
                    Surface(
                        color = colors.limeTintBg,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .border(1.dp, colors.limeTintBorder, RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                onQueryChange(label)
                                onRunSearch(prompt)
                            }
                            .testTag("sarkari_updates_quick_chip_$idx")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.limeTintFg,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            when (searchState) {
                is LiveBiharSearchUiState.Idle -> Unit
                is LiveBiharSearchUiState.Loading -> {
                    Surface(
                        color = colors.subtleSurface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                color = colors.headingAccent,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "आधिकारिक .gov.in और .nic.in पोर्टल से जानकारी खोजी जा रही है...",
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
                            text = searchState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.errorFg,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                is LiveBiharSearchUiState.Success -> {
                    val result = searchState.result
                    val strictSources = remember(result.sources) {
                        OfficialDomainValidator.filterStrictGovOrNicSources(result.sources)
                    }
                    Surface(
                        color = colors.subtleSurface,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, colors.limeTintBorder, RoundedCornerShape(16.dp))
                            .testTag("sarkari_updates_search_result_card")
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
                                            "Google Search • .gov.in / .nic.in"
                                        } else {
                                            "Verified .gov.in / .nic.in"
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
                                            .size(48.dp)
                                            .testTag("sarkari_search_result_speak_btn")
                                    ) {
                                        Icon(
                                            imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = if (isSpeaking) "Stop speaking" else "Speak result",
                                            tint = if (isSpeaking) colors.errorFg else colors.headingAccent,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onCopyText(result.hindiSummary) },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("sarkari_search_result_copy_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ContentCopy,
                                            contentDescription = "Copy result",
                                            tint = colors.headingAccent,
                                            modifier = Modifier.size(18.dp)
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

                            if (strictSources.isNotEmpty()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    strictSources.forEachIndexed { idx, src ->
                                        OutlinedButton(
                                            onClick = { onOpenGovUrl(src.url) },
                                            border = BorderStroke(1.dp, colors.headingAccent),
                                            shape = RoundedCornerShape(12.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("sarkari_search_gov_source_$idx")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Verified,
                                                contentDescription = src.domain,
                                                tint = colors.headingAccent,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(Modifier.width(5.dp))
                                            Text(
                                                text = src.domain,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.inkPrimary,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.widthIn(max = 200.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                                contentDescription = "Open official portal",
                                                tint = colors.headingAccent,
                                                modifier = Modifier.size(13.dp)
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
private fun TarapurSarkariUpdateCard(
    item: TarapurSarkariUpdateItem,
    isSpeaking: Boolean,
    onOpenGovUrl: (String) -> Unit,
    onSpeakToggle: () -> Unit,
    onCopy: () -> Unit
) {
    val colors = LocalTarapurColors.current
    val strictExtras = remember(item.extraGovSources) {
        OfficialDomainValidator.filterStrictGovOrNicSources(item.extraGovSources)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            width = if (item.isUrgent) 1.5.dp else 1.dp,
            color = if (item.isUrgent) colors.errorFg.copy(alpha = 0.45f) else colors.cardBorder
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sarkari_update_card_${item.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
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
                        color = if (item.isUrgent) colors.errorFg else DeepForestGreen,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = item.topic.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (item.isUrgent) PureWhite else BrightLimeGreen,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                    Surface(
                        color = colors.limeTintBg,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.border(1.dp, colors.limeTintBorder, RoundedCornerShape(50))
                    ) {
                        Text(
                            text = item.statusBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.limeTintFg,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(
                        onClick = onSpeakToggle,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("sarkari_update_speak_${item.id}")
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = if (isSpeaking) "Stop speaking" else "Speak update",
                            tint = if (isSpeaking) colors.errorFg else colors.headingAccent,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("sarkari_update_copy_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Copy update",
                            tint = colors.headingAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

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

            if (item.eligibilityOrAction.isNotBlank()) {
                Surface(
                    color = colors.subtleSurface,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.limeTintBorder, RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Eligibility or action",
                            tint = colors.headingAccent,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(15.dp)
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = item.eligibilityOrAction,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Strictly .gov.in / .nic.in clickable source buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = DeepForestGreen,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .border(1.dp, BrightLimeGreen.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenGovUrl(item.portalUrl) }
                        .testTag("sarkari_update_primary_gov_${item.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = "Official government domain",
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${item.portalName} (${item.portalDomain})",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 250.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = "Open official website",
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                strictExtras.forEachIndexed { idx, extra ->
                    Surface(
                        color = colors.subtleSurface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .border(1.dp, colors.limeTintBorder, RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onOpenGovUrl(extra.url) }
                            .testTag("sarkari_update_extra_gov_${item.id}_$idx")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = extra.domain,
                                tint = colors.headingAccent,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = extra.domain,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.headingAccent,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = "Open official portal",
                                tint = colors.headingAccent,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VerifiedGovNicPortalsDirectoryCard(
    selectedTopic: SarkariUpdateTopic,
    onOpenGovUrl: (String) -> Unit
) {
    val colors = LocalTarapurColors.current
    val portals = remember(selectedTopic) {
        StrictTarapurGovCatalog.VERIFIED_GOV_NIC_PORTALS
            .filter { OfficialDomainValidator.isStrictGovOrNicUrl(it.url) }
            .filter { selectedTopic == SarkariUpdateTopic.ALL || it.topic == selectedTopic }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, colors.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sarkari_verified_gov_nic_directory")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(DeepForestGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountBalance,
                        contentDescription = "Verified Government Portals",
                        tint = BrightLimeGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = "सत्यापित .gov.in व .nic.in पोर्टल डायरेक्टरी",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Direct Government Portals for Tarapur & Munger Residents",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkSecondary
                    )
                }
            }

            portals.forEachIndexed { idx, portal ->
                Surface(
                    color = colors.subtleSurface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onOpenGovUrl(portal.url) }
                        .testTag("sarkari_gov_portal_row_$idx")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = "Verified .gov.in or .nic.in",
                                    tint = colors.headingAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = portal.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.inkPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = portal.hindiPurpose,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = portal.domain,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.headingAccent,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = "Open ${portal.domain}",
                            tint = colors.headingAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
