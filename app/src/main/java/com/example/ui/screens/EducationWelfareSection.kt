package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BiharEducationYojanaData
import com.example.data.DirectStatusLink
import com.example.data.EducationYojanaFilter
import com.example.data.OfficialPortalEntry
import com.example.data.TarapurFormTemplatesData
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LocalTarapurColors
import com.example.util.ExternalIntentHelper

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EducationWelfareSection(
    onOpenPrintableForm: (templateId: String, subTypeIndex: Int) -> Unit
) {
    val context = LocalContext.current
    val colors = LocalTarapurColors.current
    var selectedFilter by rememberSaveable { mutableStateOf(EducationYojanaFilter.ALL) }

    val bhartiChecks = remember { mutableStateMapOf<Int, Boolean>() }
    val muChecks = remember { mutableStateMapOf<Int, Boolean>() }
    val yojanaChecks = remember { mutableStateMapOf<Int, Boolean>() }
    val dbtChecks = remember { mutableStateMapOf<Int, Boolean>() }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.testTag("education_welfare_section")
    ) {
        // Hero Material Card: Education & Welfare
        Card(
            colors = CardDefaults.cardColors(containerColor = BrightLimeGreen),
            shape = RoundedCornerShape(22.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DeepForestGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.School,
                            contentDescription = "Education and Welfare Hub",
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Education & Welfare (शिक्षा, भर्ती व कल्याण)",
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Bihar Sarkari Bharti (BPSC/BSSC/Police) • Munger University • 7 Nischay & Scholarships",
                            style = MaterialTheme.typography.labelSmall,
                            color = DeepForestGreen.copy(alpha = 0.88f),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Category Filter Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EducationYojanaFilter.entries.forEach { filter ->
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
                    modifier = Modifier.testTag("edu_filter_${filter.name.lowercase()}")
                )
            }
        }

        // 1. Bihar Sarkari Bharti (BPSC / BSSC / Bihar Police)
        if (selectedFilter == EducationYojanaFilter.ALL || selectedFilter == EducationYojanaFilter.BHARTI) {
            EducationCategoryCard(
                icon = Icons.Filled.WorkspacePremium,
                badge = "Sarkari Bharti",
                title = "Bihar Sarkari Bharti (BPSC / BSSC / Police)",
                subtitle = "आधिकारिक भर्ती पोर्टल, डायरेक्ट स्टेटस लिंक और डॉक्यूमेंट चेकलिस्ट",
                testTag = "section_bihar_bharti"
            ) {
                BiharEducationYojanaData.BHARTI_PORTALS.forEachIndexed { idx, portal ->
                    if (idx > 0) Spacer(Modifier.height(8.dp))
                    OfficialPortalRowCard(
                        entry = portal,
                        onClick = { ExternalIntentHelper.openOfficialPortal(context, portal.url) }
                    )
                }

                Spacer(Modifier.height(12.dp))

                DirectStatusLinksBlock(
                    title = "Direct Status Links (आवेदन / एडमिट कार्ड / रिजल्ट स्टेटस)",
                    links = BiharEducationYojanaData.BHARTI_STATUS_LINKS,
                    onOpenUrl = { url -> ExternalIntentHelper.openOfficialPortal(context, url) }
                )

                Spacer(Modifier.height(12.dp))

                InteractiveChecklistBox(
                    title = "भर्ती डॉक्यूमेंट चेकलिस्ट (Document Requirements)",
                    items = BiharEducationYojanaData.BHARTI_DOCUMENT_CHECKLIST,
                    checkedMap = bhartiChecks,
                    testTagPrefix = "bharti_doc_check"
                )
            }
        }

        // 2. Munger University Portals (UMIS, Results, Exam Notices, DocSewa)
        if (selectedFilter == EducationYojanaFilter.ALL || selectedFilter == EducationYojanaFilter.MUNGER_UNIV) {
            EducationCategoryCard(
                icon = Icons.Filled.School,
                badge = "Munger University",
                title = "Munger University Portals (मुंगेर विश्वविद्यालय)",
                subtitle = "UMIS Exam Form • Results • Exam Notices • DocSewa (CLC / Migration)",
                testTag = "section_munger_university"
            ) {
                BiharEducationYojanaData.MUNGER_UNIVERSITY_PORTALS.forEachIndexed { idx, portal ->
                    if (idx > 0) Spacer(Modifier.height(8.dp))
                    OfficialPortalRowCard(
                        entry = portal,
                        onClick = { ExternalIntentHelper.openOfficialPortal(context, portal.url) }
                    )
                }

                Spacer(Modifier.height(12.dp))

                DirectStatusLinksBlock(
                    title = "Direct University Status Links (रिजल्ट व सर्टिफिकेट स्टेटस)",
                    links = BiharEducationYojanaData.MU_STATUS_LINKS,
                    onOpenUrl = { url -> ExternalIntentHelper.openOfficialPortal(context, url) }
                )

                Spacer(Modifier.height(12.dp))

                InteractiveChecklistBox(
                    title = "मुंगेर विवि दस्तावेज चेकलिस्ट (Exam Form / CLC / Migration)",
                    items = BiharEducationYojanaData.MU_DOCUMENT_CHECKLIST,
                    checkedMap = muChecks,
                    testTagPrefix = "mu_doc_check"
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "प्रिंटेबल यूनिवर्सिटी / कॉलेज आवेदन पत्र (A4 PDF):",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(Modifier.height(8.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BiharEducationYojanaData.MU_PRINTABLE_LETTERS.forEach { shortcut ->
                        OutlinedButton(
                            onClick = { onOpenPrintableForm(shortcut.templateId, shortcut.subTypeIndex) },
                            border = BorderStroke(1.dp, colors.headingAccent.copy(alpha = 0.45f)),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("shortcut_${shortcut.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Print,
                                contentDescription = shortcut.label,
                                tint = colors.headingAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = shortcut.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.headingAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 3. Welfare Schemes (7 Nischay / Udyami) & Scholarships (PMS / MedhaSoft)
        if (selectedFilter == EducationYojanaFilter.ALL || selectedFilter == EducationYojanaFilter.WELFARE_SCHOLARSHIP) {
            EducationCategoryCard(
                icon = Icons.Filled.AccountBalance,
                badge = "Welfare Schemes",
                title = "Welfare Schemes (7 निश्चय व बिहार कल्याण योजना)",
                subtitle = "Student Credit Card / KYP / SHA • उद्यमी योजना • बिहार स्टेट पोर्टल",
                testTag = "section_bihar_yojana"
            ) {
                BiharEducationYojanaData.YOJANA_PORTALS.forEachIndexed { idx, portal ->
                    if (idx > 0) Spacer(Modifier.height(8.dp))
                    OfficialPortalRowCard(
                        entry = portal,
                        onClick = { ExternalIntentHelper.openOfficialPortal(context, portal.url) }
                    )
                }

                Spacer(Modifier.height(12.dp))

                DirectStatusLinksBlock(
                    title = "Direct Scheme Status Links (योजना आवेदन स्थिति जांचें)",
                    links = BiharEducationYojanaData.YOJANA_STATUS_LINKS,
                    onOpenUrl = { url -> ExternalIntentHelper.openOfficialPortal(context, url) }
                )

                Spacer(Modifier.height(12.dp))

                InteractiveChecklistBox(
                    title = "7 निश्चय व उद्यमी योजना दस्तावेज चेकलिस्ट",
                    items = BiharEducationYojanaData.YOJANA_DOCUMENT_CHECKLIST,
                    checkedMap = yojanaChecks,
                    testTagPrefix = "yojana_doc_check"
                )
            }

            EducationCategoryCard(
                icon = Icons.Filled.Description,
                badge = "Scholarships",
                title = "Bihar Scholarships (PMS Online & MedhaSoft)",
                subtitle = "Post Matric Scholarship • प्रोत्साहन / साइकिल / पोशाक • DBT सीडिंग चेकलिस्ट",
                testTag = "section_bihar_scholarship"
            ) {
                BiharEducationYojanaData.SCHOLARSHIP_PORTALS.forEachIndexed { idx, portal ->
                    if (idx > 0) Spacer(Modifier.height(8.dp))
                    OfficialPortalRowCard(
                        entry = portal,
                        onClick = { ExternalIntentHelper.openOfficialPortal(context, portal.url) }
                    )
                }

                Spacer(Modifier.height(12.dp))

                DirectStatusLinksBlock(
                    title = "Direct Scholarship Status Links (छात्रवृत्ति व पेमेंट स्टेटस)",
                    links = BiharEducationYojanaData.SCHOLARSHIP_STATUS_LINKS,
                    onOpenUrl = { url -> ExternalIntentHelper.openOfficialPortal(context, url) }
                )

                Spacer(Modifier.height(12.dp))

                InteractiveChecklistBox(
                    title = "Aadhaar-Bank DBT Seeding व छात्रवृत्ति चेकलिस्ट",
                    items = BiharEducationYojanaData.DBT_SEEDING_CHECKLIST,
                    checkedMap = dbtChecks,
                    testTagPrefix = "dbt_seed_check"
                )

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = {
                        onOpenPrintableForm(TarapurFormTemplatesData.TEMPLATE_SCHOLARSHIP_BONAFIDE, 0)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrightLimeGreen,
                        contentColor = DeepForestGreen
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("scholarship_print_bonafide_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Print,
                        contentDescription = "Print Bonafide Request Letter",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "बोनाफाइड व फी रसीद आवेदन पत्र प्रिंट करें (A4 PDF)",
                        style = MaterialTheme.typography.labelLarge,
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
private fun EducationCategoryCard(
    icon: ImageVector,
    badge: String,
    title: String,
    subtitle: String,
    testTag: String,
    content: @Composable () -> Unit
) {
    val colors = LocalTarapurColors.current
    Card(
        colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, colors.cardBorder),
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
                        .background(if (colors.isDark) colors.limeTintBg else DeepForestGreen)
                        .then(
                            if (colors.isDark) {
                                Modifier.border(1.dp, colors.limeTintBorder, RoundedCornerShape(12.dp))
                            } else {
                                Modifier
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = BrightLimeGreen,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = colors.limeTintBg,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.border(1.dp, colors.limeTintBorder, RoundedCornerShape(6.dp))
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.limeTintFg,
                            fontWeight = FontWeight.Bold,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DirectStatusLinksBlock(
    title: String,
    links: List<DirectStatusLink>,
    onOpenUrl: (String) -> Unit
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = colors.limeTintBg,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.limeTintBorder, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.TrackChanges,
                    contentDescription = "Direct status links",
                    tint = colors.limeTintFg,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.limeTintFg,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(Modifier.height(8.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                links.forEach { statusLink ->
                    Button(
                        onClick = { onOpenUrl(statusLink.url) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primaryActionBg,
                            contentColor = colors.primaryActionFg
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("direct_status_${statusLink.id}")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = statusLink.label,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = statusLink.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OfficialPortalRowCard(
    entry: OfficialPortalEntry,
    onClick: () -> Unit
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = colors.subtleSurface,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("edu_portal_${entry.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.titleHindi,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.inkPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = entry.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkSecondary
                )
                Spacer(Modifier.height(5.dp))
                Surface(
                    color = colors.limeTintBg,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = entry.badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.limeTintFg,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.primaryActionBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = "Open ${entry.titleHindi}",
                    tint = colors.primaryActionFg,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun InteractiveChecklistBox(
    title: String,
    items: List<String>,
    checkedMap: MutableMap<Int, Boolean>,
    testTagPrefix: String
) {
    val colors = LocalTarapurColors.current
    val checkedCount = items.indices.count { checkedMap[it] == true }

    Surface(
        color = colors.canvas,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (checkedCount > 0) {
                        TextButton(
                            onClick = { checkedMap.clear() },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("${testTagPrefix}_reset_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Reset checklist",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Reset", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Surface(
                        color = colors.limeTintBg,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "$checkedCount/${items.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.limeTintFg,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            items.forEachIndexed { index, item ->
                val isChecked = checkedMap[index] == true
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { checkedMap[index] = !isChecked }
                        .padding(vertical = 8.dp, horizontal = 4.dp)
                        .testTag("${testTagPrefix}_$index"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isChecked) Icons.Filled.CheckBox else Icons.Filled.CheckBoxOutlineBlank,
                        contentDescription = if (isChecked) "Checked" else "Unchecked",
                        tint = if (isChecked) colors.whatsappFg else colors.inkSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = item,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isChecked) colors.inkSecondary else colors.inkPrimary,
                        fontWeight = if (isChecked) FontWeight.Normal else FontWeight.Medium
                    )
                }
            }
        }
    }
}
