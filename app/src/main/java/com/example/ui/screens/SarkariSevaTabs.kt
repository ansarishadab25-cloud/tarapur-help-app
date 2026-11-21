package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Plumbing
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CivicBodyInfo
import com.example.data.CivicIssueTemplate
import com.example.data.CivicQuickLink
import com.example.data.SarkariOfficerInfo
import com.example.data.SarkariSevaData
import com.example.data.ShikayatTarget
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestCardDark
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import com.example.util.ExternalIntentHelper
import com.example.util.WhatsAppHelper

// --- SUB-TAB 1: NAGAR PANCHAYAT / NIGAM ---

@Composable
fun NagarPanchayatTabContent(
    isTarapurNpSelected: Boolean,
    onToggleBody: (Boolean) -> Unit,
    onOpenShikayat: (ShikayatTarget) -> Unit
) {
    val context = LocalContext.current
    val colors = LocalTarapurColors.current
    val activeBody: CivicBodyInfo = if (isTarapurNpSelected) {
        SarkariSevaData.TARAPUR_NAGAR_PANCHAYAT
    } else {
        SarkariSevaData.MUNGER_NAGAR_NIGAM
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Toggle between Tarapur Nagar Panchayat (17 Wards) and Munger Nagar Nigam
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.cardSurface)
                .border(1.dp, colors.cardBorder, RoundedCornerShape(16.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            BodyTogglePill(
                label = "Tarapur Nagar Panchayat (17 Wards)",
                selected = isTarapurNpSelected,
                testTag = "toggle_tarapur_np",
                onClick = { onToggleBody(true) },
                modifier = Modifier.weight(1f)
            )
            BodyTogglePill(
                label = "Munger Nagar Nigam",
                selected = !isTarapurNpSelected,
                testTag = "toggle_munger_nn",
                onClick = { onToggleBody(false) },
                modifier = Modifier.weight(1f)
            )
        }

        // Active Municipal Body Info Card (Bright Lime Hero keeps Deep Forest ink for max contrast)
        Surface(
            color = BrightLimeGreen,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = activeBody.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = DeepForestGreen,
                    fontWeight = FontWeight.ExtraBold
                )
                if (activeBody.populationInfo != null) {
                    Spacer(Modifier.height(4.dp))
                    Surface(
                        color = DeepForestGreen,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = activeBody.populationInfo,
                            style = MaterialTheme.typography.labelSmall,
                            color = BrightLimeGreen,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                if (activeBody.officeAddress != null) {
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = "Office address",
                            tint = DeepForestGreen,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = activeBody.officeAddress,
                            style = MaterialTheme.typography.bodySmall,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                if (activeBody.officeHours != null) {
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = "Office hours",
                            tint = DeepForestGreen.copy(alpha = 0.85f),
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = activeBody.officeHours,
                            style = MaterialTheme.typography.labelSmall,
                            color = DeepForestGreen.copy(alpha = 0.88f),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Email: ${activeBody.email}",
                    style = MaterialTheme.typography.bodySmall,
                    color = DeepForestGreen,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = activeBody.helplineLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = DeepForestGreen.copy(alpha = 0.88f),
                    fontWeight = FontWeight.Medium
                )

                Spacer(Modifier.height(12.dp))

                // Direct Call & WhatsApp Helpline Buttons (for Tarapur NP) or Call + Portal (for Munger NN)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { ExternalIntentHelper.dialHelpline(context, activeBody.helplinePhone) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DeepForestGreen,
                            contentColor = BrightLimeGreen
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("civic_call_button")
                    ) {
                        Icon(Icons.Filled.Call, contentDescription = "Call helpline", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Call Helpline", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }

                    if (activeBody.whatsappPhone != null) {
                        Button(
                            onClick = {
                                WhatsAppHelper.openHelplineWhatsApp(
                                    context = context,
                                    rawPhoneNumber = activeBody.whatsappPhone
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PureWhite,
                                contentColor = DeepForestGreen
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("civic_whatsapp_button")
                        ) {
                            Icon(Icons.Filled.Chat, contentDescription = "WhatsApp helpline", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("WhatsApp", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = { ExternalIntentHelper.openOfficialPortal(context, activeBody.portalUrl) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PureWhite,
                                contentColor = DeepForestGreen
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("civic_portal_button")
                        ) {
                            Icon(Icons.Filled.OpenInBrowser, contentDescription = "Open portal", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(activeBody.portalLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
            }
        }

        // Direct Quick Links Card (Tarapur Nagar Panchayat: Property Tax, Ward Surveyor, File & Track Grievance)
        if (activeBody.quickLinks.isNotEmpty()) {
            Surface(
                color = colors.cardSurface,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.cardBorder, RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Direct Quick Links (Tarapur NP)",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        activeBody.quickLinks.chunked(2).forEach { rowLinks ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowLinks.forEach { link ->
                                    QuickLinkTile(
                                        link = link,
                                        onClick = { ExternalIntentHelper.openOfficialPortal(context, link.url) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section Heading
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "7 One-Tap Civic Complaints",
                style = MaterialTheme.typography.titleMedium,
                color = colors.headingAccent,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Tap to Auto-Write Hindi Email",
                style = MaterialTheme.typography.labelSmall,
                color = colors.inkSecondary
            )
        }

        // 7 One-Tap Complaint Cards
        SarkariSevaData.NAGAR_CIVIC_ISSUES.forEachIndexed { idx, issue ->
            OneTapCivicIssueCard(
                index = idx + 1,
                issue = issue,
                icon = iconForIssue(issue.id),
                onClick = {
                    onOpenShikayat(SarkariSevaData.buildCivicIssueTarget(activeBody, issue))
                }
            )
        }
    }
}

@Composable
private fun QuickLinkTile(
    link: CivicQuickLink,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = colors.subtleSurface,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("quick_link_${link.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = when (link.id) {
                    "property_tax", "track_grievance" -> Icons.Filled.Search
                    else -> Icons.Filled.OpenInBrowser
                },
                contentDescription = link.label,
                tint = colors.headingAccent,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = link.label,
                style = MaterialTheme.typography.labelMedium,
                color = colors.inkPrimary,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BodyTogglePill(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalTarapurColors.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) colors.primaryActionBg else colors.subtleSurface)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 12.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = if (selected) colors.primaryActionFg else colors.inkPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun OneTapCivicIssueCard(
    index: Int,
    issue: CivicIssueTemplate,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("civic_issue_card_${issue.id}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(if (colors.isDark) colors.limeTintBg else DeepForestGreen)
                    .then(
                        if (colors.isDark) {
                            Modifier.border(1.dp, colors.limeTintBorder, RoundedCornerShape(13.dp))
                        } else {
                            Modifier
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = issue.title,
                    tint = BrightLimeGreen,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$index. ${issue.title}",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.inkPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = issue.shortHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkSecondary
                )
            }
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(colors.limeTintBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "File complaint",
                    tint = colors.limeTintFg,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}

private fun iconForIssue(id: String): ImageVector = when (id) {
    "water_supply" -> Icons.Filled.WaterDrop
    "drain_gutter" -> Icons.Filled.Plumbing
    "road_cleaning" -> Icons.Filled.CleaningServices
    "garbage_pickup" -> Icons.Filled.DeleteSweep
    "dark_road_no_light" -> Icons.Filled.Nightlight
    "broken_street_light" -> Icons.Filled.Lightbulb
    else -> Icons.Filled.LocalDrink
}

// --- SUB-TAB 2: JAMEEN (CO / RO / DCLR) ---

@Composable
fun JameenTabContent(
    onOpenShikayat: (ShikayatTarget) -> Unit
) {
    val colors = LocalTarapurColors.current
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Upgraded 6 Official Bihar (.gov.in) Land Portals + Searchable Bihar Bhumi Directory + Bhu-Abhilekh & RoR 2025 Guides
        JameenPortalDirectorySection()

        Spacer(Modifier.height(4.dp))

        // Hindi Land Guide Module (Expandable Glossary + Visual 4-Step Flow)
        LandGuideSection()

        Spacer(Modifier.height(4.dp))

        Text(
            text = "Tarapur Land & Revenue Offices",
            style = MaterialTheme.typography.titleMedium,
            color = colors.headingAccent,
            fontWeight = FontWeight.Bold
        )

        SarkariSevaData.JAMEEN_OFFICERS.forEach { officer ->
            OfficerGuideCard(
                officer = officer,
                onEmailShikayat = { onOpenShikayat(SarkariSevaData.buildOfficerTarget(officer)) }
            )
        }
    }
}

// --- SUB-TAB 3: BLOCK (RTPS / BDO / BPRO / BIRTH CERT) ---

@Composable
fun BlockTabContent(
    onOpenShikayat: (ShikayatTarget) -> Unit
) {
    val colors = LocalTarapurColors.current

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Upgraded Searchable 13-Department RTPS / Service Online Bihar Directory
        RtpsServiceDirectorySection()

        // Birth & Death Certificate Guide Card
        Surface(
            color = colors.cardSurface,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, colors.cardBorder, RoundedCornerShape(22.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Birth & Death Certificate Guide (Tarapur)",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))

                GuideBulletBlock(
                    badge = "Urban (17 Wards)",
                    title = "Tarapur Nagar Panchayat",
                    body = "Janm ya Mrityu ke 21 din ke andar Hospital discharge slip aur Mata-Pita ke Aadhaar ke saath Tarapur Nagar Panchayat office me free registration karayein."
                )
                Spacer(Modifier.height(10.dp))
                GuideBulletBlock(
                    badge = "Rural Villages",
                    title = "Gram Panchayat (Tarapur Block)",
                    body = "Gaon ke niwasi Panchayat Secretary (Panchayat Sachiv) ya Block Statistical Officer (BSO) ke paas 21 din ke andar registration karayein."
                )
                Spacer(Modifier.height(10.dp))
                GuideBulletBlock(
                    badge = "Delayed (1+ Year)",
                    title = "BDO / SDO Order Process",
                    body = "30 din se 1 saal ki deri par BDO/BPRO verification lagta hai. 1 saal se adhik deri hone par Notary Affidavit + Ward/Mukhiya report + BDO/SDM (SDO) aadesh ke baad praman patra banta hai."
                )
            }
        }

        // Module 1: Interactive Document Checklist + Tarapur Block 6-Officer Directory (BDO, CO, SDM, DCLR, SDPO, PGRO)
        BlockOfficersAndChecklistSection(onOpenShikayat = onOpenShikayat)

        // Additional Panchayat Office Routing (BPRO Tarapur)
        SarkariSevaData.BLOCK_OFFICERS
            .filter { it.id == "bpro_tarapur" }
            .forEach { officer ->
                OfficerGuideCard(
                    officer = officer,
                    onEmailShikayat = { onOpenShikayat(SarkariSevaData.buildOfficerTarget(officer)) }
                )
            }
    }
}

@Composable
private fun GuideBulletBlock(
    badge: String,
    title: String,
    body: String
) {
    val colors = LocalTarapurColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.subtleSurface)
            .padding(12.dp)
    ) {
        Surface(
            color = colors.primaryActionBg,
            shape = RoundedCornerShape(6.dp)
        ) {
            Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall,
                color = colors.primaryActionFg,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = colors.inkPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = colors.inkSecondary
        )
    }
}

// --- SUB-TAB 4: SDM / DM / LOK SHIKAYAT ---

@Composable
fun SdmDmLokShikayatTabContent(
    onOpenShikayat: (ShikayatTarget) -> Unit
) {
    val colors = LocalTarapurColors.current
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Modules 2, 3, and 4: Bihar Lok Shikayat + Janta Darbar + Bihar Bhumi Jan Shikayat + Seva Samadhan, Sahyog RTMS & CPGRAMS
        GrievanceEscalationPortalsSection(onOpenShikayat = onOpenShikayat)

        Spacer(Modifier.height(4.dp))

        Text(
            text = "SDM, PGRO & DM Officer Emails",
            style = MaterialTheme.typography.titleMedium,
            color = colors.headingAccent,
            fontWeight = FontWeight.Bold
        )

        SarkariSevaData.ESCALATION_OFFICERS.forEach { officer ->
            OfficerGuideCard(
                officer = officer,
                onEmailShikayat = { onOpenShikayat(SarkariSevaData.buildOfficerTarget(officer)) }
            )
        }
    }
}

// --- SHARED CARDS ---

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OfficerGuideCard(
    officer: SarkariOfficerInfo,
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
            .testTag("officer_card_${officer.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(if (colors.isDark) colors.limeTintBg else DeepForestGreen)
                        .then(
                            if (colors.isDark) {
                                Modifier.border(1.dp, colors.limeTintBorder, RoundedCornerShape(13.dp))
                            } else {
                                Modifier
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountBalance,
                        contentDescription = officer.title,
                        tint = BrightLimeGreen,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = officer.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = officer.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkSecondary
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Verified Office & Contact Pill Strip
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
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = "Office location",
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = officer.officeAddress,
                            style = MaterialTheme.typography.labelMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (officer.email != null) {
                        Text(
                            text = "Email: ${officer.email}",
                            style = MaterialTheme.typography.labelMedium,
                            color = BrightLimeGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else {
                        Text(
                            text = "Routed Email: ${officer.routingEmail} (via BDO Tarapur)",
                            style = MaterialTheme.typography.labelMedium,
                            color = BrightLimeGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (officer.phones.isNotEmpty()) {
                        Text(
                            text = "Phone: ${officer.phones.joinToString(" / ")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite.copy(alpha = 0.88f)
                        )
                    }
                }
            }

            // Explicit directory note (e.g., BPRO Tarapur routing guidance)
            if (officer.contactNote != null) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    color = colors.warningBg,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = "Directory note",
                            tint = colors.warningFg,
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = officer.contactNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.warningFg,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = "Kaam (Responsibilities):",
                style = MaterialTheme.typography.labelMedium,
                color = colors.headingAccent,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = officer.workSummary,
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Shikayat ka Tarika:",
                style = MaterialTheme.typography.labelMedium,
                color = colors.headingAccent,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = officer.complaintGuide,
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkTertiary
            )

            Spacer(Modifier.height(14.dp))

            // Primary Email Shikayat Button (opens Smart Email Shikayat modal with mailto: routing)
            Button(
                onClick = onEmailShikayat,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryActionBg,
                    contentColor = colors.primaryActionFg
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("officer_email_btn_${officer.id}")
            ) {
                Icon(Icons.Filled.Email, contentDescription = "Email officer", modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = officer.emailButtonLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            // Clickable Call (tel:) buttons for every verified phone number
            if (officer.phones.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    officer.phones.forEachIndexed { idx, phone ->
                        OutlinedButton(
                            onClick = { ExternalIntentHelper.dialHelpline(context, phone) },
                            border = BorderStroke(1.dp, colors.cardBorder),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("officer_call_btn_${officer.id}_$idx")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Call,
                                contentDescription = "Call $phone",
                                tint = colors.headingAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Call $phone",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.headingAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Direct escalation portal buttons (e.g., BPRO -> Bihar Lok Shikayat + Bihar Sahyog Portal)
            if (officer.secondaryPortalUrl != null) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { ExternalIntentHelper.openOfficialPortal(context, officer.portalUrl) },
                        border = BorderStroke(1.dp, colors.cardBorder),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("officer_portal_primary_${officer.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.OpenInBrowser,
                            contentDescription = officer.portalLabel,
                            tint = colors.headingAccent,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = officer.portalLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.headingAccent,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = { ExternalIntentHelper.openOfficialPortal(context, officer.secondaryPortalUrl) },
                        border = BorderStroke(1.dp, colors.cardBorder),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("officer_portal_secondary_${officer.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.OpenInBrowser,
                            contentDescription = officer.secondaryPortalLabel ?: "Sahyog Portal",
                            tint = colors.headingAccent,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = officer.secondaryPortalLabel ?: "Sahyog Portal",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.headingAccent,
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
