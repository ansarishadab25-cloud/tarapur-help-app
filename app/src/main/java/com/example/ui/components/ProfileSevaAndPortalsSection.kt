package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.FavoriteGovPortal
import com.example.data.FavoritePortalCatalog
import com.example.data.HelpTask
import com.example.data.SevaScoreSummary
import com.example.data.TarapurConstants
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestCardDark
import com.example.ui.theme.ForestElevated
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import com.example.util.ExternalIntentHelper

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SevaScoreCard(
    summary: SevaScoreSummary,
    modifier: Modifier = Modifier
) {
    val colors = LocalTarapurColors.current
    val pointsRemaining = (summary.nextTierTarget - summary.totalScore).coerceAtLeast(0)

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = DeepForestGreen,
        modifier = modifier
            .fillMaxWidth()
            .border(1.2.dp, BrightLimeGreen.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
            .testTag("profile_seva_score_card")
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(DeepForestGreen, ForestElevated)
                    )
                )
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(BrightLimeGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = "Seva Score trophy",
                            tint = DeepForestGreen,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Seva Score (सेवा स्कोर)",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "${summary.tierTitle} • ${summary.tierHindiSubtitle}",
                            style = MaterialTheme.typography.labelMedium,
                            color = BrightLimeGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Surface(
                    color = BrightLimeGreen,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${summary.totalScore}",
                            style = MaterialTheme.typography.titleLarge,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.testTag("profile_seva_score_value")
                        )
                        Text(
                            text = "PTS",
                            style = MaterialTheme.typography.labelSmall,
                            color = DeepForestGreen.copy(alpha = 0.85f),
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            // Tier Progress Bar
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                LinearProgressIndicator(
                    progress = { summary.progressFraction },
                    color = BrightLimeGreen,
                    trackColor = ForestCardDark,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                )
                Text(
                    text = if (summary.nextTierTitle != null) {
                        "Next Tier: ${summary.nextTierTitle} ($pointsRemaining pts to go)"
                    } else {
                        "Top Citizen Rank Achieved! Tarapur community aap par garv karti hai."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = PureWhite.copy(alpha = 0.82f)
                )
            }

            // Transparent Contribution Breakdown Pills
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SevaContributionChip("Helped: ${summary.breakdown.completedHelpsCount} done")
                if (summary.breakdown.activeAcceptedHelpsCount > 0) {
                    SevaContributionChip("Active Help: ${summary.breakdown.activeAcceptedHelpsCount}")
                }
                SevaContributionChip("Tasks Posted: ${summary.breakdown.postedTasksCount}")
                SevaContributionChip("Forum Seva: ${summary.breakdown.forumHelpsCount}")
                SevaContributionChip("Shikayatein: ${summary.breakdown.civicShikayateinCount}")
                if (summary.breakdown.kycBonusPoints > 0) {
                    SevaContributionChip("KYC +${summary.breakdown.kycBonusPoints}")
                }
                if (summary.breakdown.volunteerBonusPoints > 0) {
                    SevaContributionChip("Volunteer +${summary.breakdown.volunteerBonusPoints}")
                }
            }
        }
    }
}

@Composable
private fun SevaContributionChip(label: String) {
    Surface(
        color = ForestCardDark,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, BrightLimeGreen.copy(alpha = 0.28f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = PureWhite.copy(alpha = 0.92f),
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun FavoriteGovPortalsCard(
    savedPortalIds: List<String>,
    isSubmitting: Boolean,
    onToggleFavoritePortal: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = LocalTarapurColors.current
    var showPickerSheet by rememberSaveable { mutableStateOf(false) }

    val savedPortals = remember(savedPortalIds) {
        FavoritePortalCatalog.resolvePortals(savedPortalIds)
    }

    if (showPickerSheet) {
        FavoritePortalPickerSheet(
            savedPortalIds = savedPortalIds,
            onTogglePortal = onToggleFavoritePortal,
            onDismiss = { showPickerSheet = false }
        )
    }

    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(22.dp))
            .testTag("profile_favorite_portals_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.limeTintBg)
                            .border(1.dp, colors.limeTintBorder, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Public,
                            contentDescription = "Favorite Government Portals",
                            tint = colors.headingAccent,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Favorite Govt Portals",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.inkPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "${savedPortals.size} saved • 1-Tap Official Bihar & Tarapur Links",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkSecondary
                        )
                    }
                }

                OutlinedButton(
                    onClick = { showPickerSheet = true },
                    enabled = !isSubmitting,
                    border = BorderStroke(1.dp, colors.limeTintBorder),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("profile_manage_portals_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Manage favorite portals",
                        tint = colors.headingAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Manage",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (savedPortals.isEmpty()) {
                Surface(
                    color = colors.subtleSurface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.cardBorder, RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Apne rozana upyog hone wale Bihar aur Tarapur Sarkari Portals (RTPS, Bihar Bhumi, Nagar Panchayat, Ration, Pension) yahan save karein:",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkSecondary
                        )
                        // Quick 1-tap suggested portals to star immediately
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(FavoritePortalCatalog.DEFAULT_SUGGESTED_IDS) { pid ->
                                val portal = FavoritePortalCatalog.findById(pid) ?: return@items
                                FilterChip(
                                    selected = false,
                                    onClick = { onToggleFavoritePortal(portal.id) },
                                    label = {
                                        Text(
                                            text = "+ ${portal.title}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    modifier = Modifier.testTag("quick_add_portal_${portal.id}")
                                )
                            }
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    savedPortals.forEach { portal ->
                        SavedPortalRow(
                            portal = portal,
                            onOpen = { ExternalIntentHelper.openOfficialPortal(context, portal.url) },
                            onRemove = { onToggleFavoritePortal(portal.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedPortalRow(
    portal: FavoriteGovPortal,
    onOpen: () -> Unit,
    onRemove: () -> Unit
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = colors.subtleSurface,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onOpen)
            .testTag("saved_portal_row_${portal.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(colors.limeTintBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "Saved portal",
                    tint = colors.headingAccent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = portal.title,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.inkPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = portal.hindiSubtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = portal.domain,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.SemiBold
                )
            }
            IconButton(
                onClick = onOpen,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.OpenInBrowser,
                    contentDescription = "Open ${portal.title}",
                    tint = colors.headingAccent,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Bookmark,
                    contentDescription = "Remove ${portal.title} from favorites",
                    tint = colors.inkTertiary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FavoritePortalPickerSheet(
    savedPortalIds: List<String>,
    onTogglePortal: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalTarapurColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("All") }

    val filtered = remember(searchQuery, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        FavoritePortalCatalog.ALL_PORTALS.filter { portal ->
            val catOk = selectedCategory == "All" || portal.category == selectedCategory
            val qOk = q.isEmpty() ||
                portal.title.lowercase().contains(q) ||
                portal.hindiSubtitle.lowercase().contains(q) ||
                portal.domain.lowercase().contains(q)
            catOk && qOk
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
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Favorite Govt Portals Chunein",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.inkPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Tap bookmark to save or remove • Synced to your Profile",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkSecondary
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close picker",
                        tint = colors.inkSecondary
                    )
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search RTPS, Bhumi, Ration, Pension, Munger...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search portals",
                        tint = colors.headingAccent
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("favorite_portal_search_input")
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(FavoritePortalCatalog.CATEGORIES) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.primaryActionBg,
                            selectedLabelColor = colors.primaryActionFg
                        )
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                items(filtered, key = { it.id }) { portal ->
                    val isSaved = portal.id in savedPortalIds
                    Surface(
                        color = if (isSaved) colors.limeTintBg else colors.subtleSurface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                if (isSaved) colors.limeTintBorder else colors.cardBorder,
                                RoundedCornerShape(14.dp)
                            )
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onTogglePortal(portal.id) }
                            .testTag("picker_portal_${portal.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = portal.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isSaved) colors.limeTintFg else colors.inkPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = portal.hindiSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkSecondary
                                )
                                Text(
                                    text = "${portal.category} • ${portal.domain}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.headingAccent,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            IconButton(
                                onClick = { onTogglePortal(portal.id) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                    contentDescription = if (isSaved) "Remove bookmark" else "Save bookmark",
                                    tint = if (isSaved) colors.headingAccent else colors.inkTertiary
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryActionBg,
                    contentColor = colors.primaryActionFg
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Done (${savedPortalIds.size} Saved)", fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
fun EditPostedTaskDialog(
    task: HelpTask,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (title: String, description: String, budgetInr: Int, endDate: String, area: String) -> Unit
) {
    val colors = LocalTarapurColors.current
    val isBloodTask = task.category == TarapurConstants.CATEGORY_URGENT_BLOOD
    var title by remember(task.id) { mutableStateOf(task.title) }
    var description by remember(task.id) { mutableStateOf(task.description) }
    var budgetText by remember(task.id) { mutableStateOf(task.budgetInr.toString()) }
    var endDate by remember(task.id) { mutableStateOf(task.endDate) }
    var area by remember(task.id) {
        mutableStateOf(task.area.takeIf { it in TarapurConstants.AREAS } ?: TarapurConstants.AREAS.first())
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.cardSurface,
        title = {
            Text(
                text = "Edit Posted Task",
                style = MaterialTheme.typography.titleLarge,
                color = colors.inkPrimary,
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 100) title = it; validationError = null },
                    label = { Text("Task Title") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { if (it.length <= 500) description = it; validationError = null },
                    label = { Text("Description") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (!isBloodTask) {
                    OutlinedTextField(
                        value = budgetText,
                        onValueChange = { budgetText = it.filter { ch -> ch.isDigit() }.take(6); validationError = null },
                        label = { Text("Budget (₹50 – ₹1,00,000)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = endDate,
                    onValueChange = { if (it.length <= 30) endDate = it; validationError = null },
                    label = { Text("Expected Time / Date") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                WardDropdownField(
                    selectedWard = area,
                    onSelectWard = { area = it },
                    label = "Tarapur Area / Ward",
                    testTag = "edit_task_ward_dropdown"
                )
                if (!validationError.isNullOrBlank()) {
                    Text(validationError!!, style = MaterialTheme.typography.labelSmall, color = colors.errorFg)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanTitle = title.trim()
                    val cleanDesc = description.trim()
                    val parsedBudget = if (isBloodTask) 0 else (budgetText.toIntOrNull() ?: 0)
                    val cleanDate = endDate.trim()
                    when {
                        cleanTitle.length < 3 -> validationError = "Title kam se kam 3 akshar ka ho."
                        cleanDesc.length < 5 -> validationError = "Description kam se kam 5 akshar ka ho."
                        !isBloodTask && parsedBudget !in 50..100000 -> validationError = "Budget ₹50 se ₹1,00,000 ke beech darj karein."
                        cleanDate.length < 4 -> validationError = "Sahi time ya date darj karein."
                        else -> onSave(cleanTitle, cleanDesc, parsedBudget, cleanDate, area)
                    }
                },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryActionBg,
                    contentColor = colors.primaryActionFg
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (isSubmitting) "Saving..." else "Save Changes", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = colors.inkSecondary)
            }
        }
    )
}
