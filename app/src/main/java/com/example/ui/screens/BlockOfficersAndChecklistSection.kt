package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.LocalPolice
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BlockAndEscalationData
import com.example.data.BlockDirectoryOfficer
import com.example.data.DocumentChecklistGroup
import com.example.data.ShikayatTarget
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestCardDark
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import com.example.util.ExternalIntentHelper

@Composable
fun BlockOfficersAndChecklistSection(
    onOpenShikayat: (ShikayatTarget) -> Unit
) {
    val colors = LocalTarapurColors.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Section Banner: तारापुर ब्लॉक अधिकारी एवं ज़रूरी कागजात गाइड (Block Guide & Document Checklist)
        Surface(
            color = if (colors.isDark) colors.cardSurface else DeepForestGreen,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = if (colors.isDark) colors.limeTintBorder else DeepForestGreen,
                    shape = RoundedCornerShape(22.dp)
                )
                .testTag("block_guide_header_card")
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Surface(
                    color = BrightLimeGreen,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Block Guide & Document Checklist",
                        style = MaterialTheme.typography.labelSmall,
                        color = DeepForestGreen,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "तारापुर ब्लॉक अधिकारी एवं ज़रूरी कागजात गाइड",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (colors.isDark) colors.headingAccent else PureWhite,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "तारापुर प्रखंड व अनुमंडल के 6 प्रमुख अधिकारियों का सीधा संपर्क (Call / Email Shikayat) और ब्लॉक जाने से पहले ज़रूरी कागजात की चेकलिस्ट।",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (colors.isDark) colors.inkSecondary else PureWhite.copy(alpha = 0.86f)
                )
            }
        }

        // 1. Tarapur Block 6-Officer Directory Header + Permanent Designation Note
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "1. तारापुर 6 प्रमुख अधिकारी डायरेक्टरी (Call & Email Shikayat)",
                style = MaterialTheme.typography.titleSmall,
                color = colors.headingAccent,
                fontWeight = FontWeight.ExtraBold
            )

            Surface(
                color = colors.limeTintBg,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.limeTintBorder, RoundedCornerShape(14.dp))
                    .testTag("permanent_designation_note_banner")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = "स्थायी संपर्क सूचना",
                        tint = colors.limeTintFg,
                        modifier = Modifier
                            .padding(top = 1.dp)
                            .size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = BlockAndEscalationData.PERMANENT_DESIGNATION_NOTE,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.limeTintFg,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // 2. All 6 Verified Tarapur Officer Cards (BDO, CO, SDM, DCLR, SDPO, PGRO)
        BlockAndEscalationData.TARAPUR_SIX_OFFICERS.forEach { officer ->
            BlockSixOfficerCard(
                officer = officer,
                icon = iconForBlockOfficer(officer.code),
                onEmailShikayat = {
                    onOpenShikayat(BlockAndEscalationData.buildTargetForBlockOfficer(officer))
                }
            )
        }

        // 3. Interactive Document Checklist Accordion (Default Expanded for Easy Tapping)
        InteractiveBlockDocumentChecklistCard()
    }
}

@Composable
private fun BlockSixOfficerCard(
    officer: BlockDirectoryOfficer,
    icon: ImageVector,
    onEmailShikayat: () -> Unit
) {
    val context = LocalContext.current
    val colors = LocalTarapurColors.current

    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(22.dp))
            .testTag("block_six_officer_card_${officer.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Top Header: Icon + Designation + Office Location
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (colors.isDark) colors.limeTintBg else DeepForestGreen)
                        .then(
                            if (colors.isDark) {
                                Modifier.border(1.dp, colors.limeTintBorder, RoundedCornerShape(14.dp))
                            } else {
                                Modifier
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = "${officer.code} ${officer.hindiDesignation}",
                        tint = BrightLimeGreen,
                        modifier = Modifier.size(23.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = BrightLimeGreen,
                            shape = RoundedCornerShape(7.dp)
                        ) {
                            Text(
                                text = officer.code,
                                style = MaterialTheme.typography.labelSmall,
                                color = DeepForestGreen,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = officer.hindiDesignation,
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.headingAccent,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = "कार्यालय",
                            tint = colors.inkSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = officer.officeLocation,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.inkSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Permanent Contact Strip (Email & Phone)
            Surface(
                color = if (colors.isDark) colors.subtleSurface else ForestCardDark,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (colors.isDark) {
                            Modifier.border(1.dp, colors.cardBorder, RoundedCornerShape(12.dp))
                        } else {
                            Modifier
                        }
                    )
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "Email: ${officer.email}",
                        style = MaterialTheme.typography.labelMedium,
                        color = BrightLimeGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Phone: ${officer.phone}",
                        style = MaterialTheme.typography.labelMedium,
                        color = PureWhite.copy(alpha = 0.92f),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // काम (Responsibilities) & शिकायत (When to complain)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.subtleSurface)
                    .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Filled.WorkOutline,
                        contentDescription = "मुख्य काम",
                        tint = colors.headingAccent,
                        modifier = Modifier
                            .padding(top = 1.dp)
                            .size(16.dp)
                    )
                    Spacer(Modifier.width(7.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "मुख्य काम:",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.headingAccent,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = officer.workHindi,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkPrimary
                        )
                    }
                }

                HorizontalDivider(color = colors.cardBorder)

                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Filled.ReportProblem,
                        contentDescription = "कब शिकायत करें",
                        tint = colors.warningFg,
                        modifier = Modifier
                            .padding(top = 1.dp)
                            .size(16.dp)
                    )
                    Spacer(Modifier.width(7.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "शिकायत कब करें:",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.warningFg,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = officer.complaintsHindi,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkPrimary
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Action Buttons: Call (tel:) & Email Shikayat
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { ExternalIntentHelper.dialHelpline(context, officer.phone) },
                    border = BorderStroke(1.2.dp, colors.limeTintBorder),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(0.9f)
                        .height(48.dp)
                        .testTag("block_officer_call_${officer.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Call,
                        contentDescription = "Call ${officer.code}",
                        tint = colors.headingAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "Call",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = onEmailShikayat,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryActionBg,
                        contentColor = colors.primaryActionFg
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .height(48.dp)
                        .testTag("block_officer_email_${officer.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Email,
                        contentDescription = "Email Shikayat to ${officer.code}",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Email Shikayat",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun InteractiveBlockDocumentChecklistCard() {
    val colors = LocalTarapurColors.current
    var cardExpanded by rememberSaveable { mutableStateOf(true) }
    var checkedKeys by remember { mutableStateOf(emptySet<String>()) }
    var expandedGroupIds by remember {
        mutableStateOf(setOf(BlockAndEscalationData.BLOCK_DOCUMENT_CHECKLIST.first().id))
    }

    val totalDocs = remember {
        BlockAndEscalationData.BLOCK_DOCUMENT_CHECKLIST.sumOf { it.documents.size }
    }
    val arrowRotation by animateFloatAsState(
        targetValue = if (cardExpanded) 180f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "doc_checklist_arrow"
    )

    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (cardExpanded) 1.5.dp else 1.dp,
                color = if (cardExpanded) colors.limeTintBorder else colors.cardBorder,
                shape = RoundedCornerShape(22.dp)
            )
            .testTag("block_document_checklist_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Main Expandable Header (48dp+ touch target)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { cardExpanded = !cardExpanded }
                    .padding(16.dp)
                    .testTag("block_document_checklist_toggle"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(BrightLimeGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Checklist,
                        contentDescription = "ज़रूरी कागजात चेकलिस्ट",
                        tint = DeepForestGreen,
                        modifier = Modifier.size(23.dp)
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ब्लॉक जाने से पहले ज़रूरी कागजात चेक करें",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.inkPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Document Checklist • ${checkedKeys.size}/$totalDocs कागजात तैयार (${if (cardExpanded) "छिपाएं" else "टैप करें"})",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(colors.limeTintBg)
                        .border(1.dp, colors.limeTintBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = if (cardExpanded) "चेकलिस्ट छिपाएं" else "चेकलिस्ट खोलें",
                        tint = colors.limeTintFg,
                        modifier = Modifier
                            .size(22.dp)
                            .rotate(arrowRotation)
                    )
                }
            }

            AnimatedVisibility(
                visible = cardExpanded,
                enter = expandVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                exit = shrinkVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = colors.cardBorder)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "हर कागज़ को साथ रखते समय टिक (✓) करें:",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.inkSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (checkedKeys.isNotEmpty()) {
                            TextButton(
                                onClick = { checkedKeys = emptySet() },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.testTag("doc_checklist_reset_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = "रीसेट करें",
                                    tint = colors.headingAccent,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "रीसेट",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.headingAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    BlockAndEscalationData.BLOCK_DOCUMENT_CHECKLIST.forEach { group ->
                        val isGroupOpen = expandedGroupIds.contains(group.id)
                        DocumentChecklistGroupAccordion(
                            group = group,
                            expanded = isGroupOpen,
                            checkedKeys = checkedKeys,
                            onToggleGroup = {
                                expandedGroupIds = if (isGroupOpen) {
                                    expandedGroupIds - group.id
                                } else {
                                    expandedGroupIds + group.id
                                }
                            },
                            onToggleDoc = { docKey ->
                                checkedKeys = if (checkedKeys.contains(docKey)) {
                                    checkedKeys - docKey
                                } else {
                                    checkedKeys + docKey
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DocumentChecklistGroupAccordion(
    group: DocumentChecklistGroup,
    expanded: Boolean,
    checkedKeys: Set<String>,
    onToggleGroup: () -> Unit,
    onToggleDoc: (String) -> Unit
) {
    val colors = LocalTarapurColors.current
    val groupCheckedCount = group.documents.indices.count { idx ->
        checkedKeys.contains("${group.id}_$idx")
    }
    val allChecked = groupCheckedCount == group.documents.size && group.documents.isNotEmpty()
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "doc_group_arrow_${group.id}"
    )

    Surface(
        color = colors.subtleSurface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (allChecked) colors.successFg else colors.cardBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .testTag("doc_group_${group.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable(onClick = onToggleGroup)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("doc_group_header_${group.id}"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = group.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.inkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = group.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkSecondary
                    )
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    color = if (allChecked) colors.successBg else colors.limeTintBg,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "$groupCheckedCount/${group.documents.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (allChecked) colors.successFg else colors.limeTintFg,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = if (expanded) "छिपाएं" else "खोलें",
                    tint = colors.headingAccent,
                    modifier = Modifier
                        .size(20.dp)
                        .rotate(chevronRotation)
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                exit = shrinkVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 10.dp, end = 10.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HorizontalDivider(color = colors.cardBorder)
                    Spacer(Modifier.height(2.dp))
                    group.documents.forEachIndexed { idx, docLabel ->
                        val docKey = "${group.id}_$idx"
                        val isChecked = checkedKeys.contains(docKey)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(
                                    if (isChecked) colors.successBg else colors.cardSurface
                                )
                                .border(
                                    1.dp,
                                    if (isChecked) colors.successFg.copy(alpha = 0.5f) else colors.cardBorder,
                                    RoundedCornerShape(11.dp)
                                )
                                .clickable { onToggleDoc(docKey) }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                .testTag("doc_checkbox_$docKey"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isChecked) Icons.Filled.CheckBox else Icons.Filled.CheckBoxOutlineBlank,
                                contentDescription = if (isChecked) "Checked $docLabel" else "Unchecked $docLabel",
                                tint = if (isChecked) colors.successFg else colors.headingAccent,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = docLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isChecked) colors.successFg else colors.inkPrimary,
                                fontWeight = if (isChecked) FontWeight.Bold else FontWeight.Medium,
                                textDecoration = if (isChecked) TextDecoration.LineThrough else TextDecoration.None,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun iconForBlockOfficer(code: String): ImageVector = when (code) {
    "BDO" -> Icons.Filled.AccountBalance
    "CO" -> Icons.Filled.Landscape
    "SDM" -> Icons.Filled.Gavel
    "DCLR" -> Icons.Filled.Gavel
    "SDPO" -> Icons.Filled.LocalPolice
    else -> Icons.Filled.SupportAgent
}
