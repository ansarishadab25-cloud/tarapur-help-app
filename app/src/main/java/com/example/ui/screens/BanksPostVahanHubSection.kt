package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocalPostOffice
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BanksPostVahanData
import com.example.data.BanksPostVahanFilter
import com.example.data.HubPortalCard
import com.example.data.TarapurBankBranch
import com.example.data.TarapurFormTemplatesData
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import com.example.util.A4PrintHelper
import com.example.util.ExternalIntentHelper

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BanksPostVahanHubSection(
    onOpenPrintableForm: (templateId: String, subTypeIndex: Int) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val colors = LocalTarapurColors.current
    var selectedFilter by rememberSaveable { mutableStateOf(BanksPostVahanFilter.ALL) }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.testTag("banks_post_vahan_hub_section")
    ) {
        // Hero Banner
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
                            .size(44.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(DeepForestGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccountBalance,
                            contentDescription = "Tarapur Banks, India Post and Vahan Hub",
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "तारापुर बैंक, डाकघर, योजना, छात्रवृत्ति व वाहन हब",
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Banks (IFSC + Maps) • India Post 813221 • RBI 14448 • Schemes & CSP • Parivahan",
                            style = MaterialTheme.typography.labelSmall,
                            color = DeepForestGreen.copy(alpha = 0.88f),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Category Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BanksPostVahanFilter.entries.forEach { filter ->
                val selected = filter == selectedFilter
                FilterChip(
                    selected = selected,
                    onClick = { selectedFilter = filter },
                    label = { Text(filter.label, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.primaryActionBg,
                        selectedLabelColor = colors.primaryActionFg,
                        containerColor = colors.subtleSurface,
                        labelColor = colors.inkPrimary
                    ),
                    modifier = Modifier.testTag("bpv_filter_${filter.name.lowercase()}")
                )
            }
        }

        // 1. Tarapur Munger Banks & India Post Directory + RBI Ombudsman
        if (selectedFilter == BanksPostVahanFilter.ALL || selectedFilter == BanksPostVahanFilter.BANKS_POST) {
            HubSectionWrapperCard(
                icon = Icons.Filled.AccountBalance,
                badge = "Tarapur 813221 • 8 Branches",
                title = "1. तारापुर बैंक एवं डाकघर डायरेक्टरी (Banks & India Post)",
                subtitle = "1-टैप Copy IFSC • Google Maps लोकेशन • बैंक हेल्पलाइन • RBI शिकायत (14448)",
                testTag = "section_tarapur_banks_post"
            ) {
                BanksPostVahanData.TARAPUR_BANKS_AND_POST.forEachIndexed { idx, branch ->
                    if (idx > 0) Spacer(Modifier.height(10.dp))
                    BankBranchItemCard(
                        branch = branch,
                        onCopyCode = {
                            val copied = A4PrintHelper.copyToClipboard(
                                context = context,
                                label = "${branch.bankName} ${branch.ifscOrCodeLabel}",
                                text = branch.ifscOrCodeValue
                            )
                            onShowMessage(
                                if (copied) "${branch.ifscOrCodeLabel} कॉपी हुआ: ${branch.ifscOrCodeValue}"
                                else if (!com.example.util.SecurityGuard.isCopyPasteAllowed()) {
                                    com.example.util.SecurityGuard.COPY_BLOCKED_MESSAGE_HINDI
                                } else {
                                    "कॉपी नहीं हो सका"
                                }
                            )
                        },
                        onOpenDirections = {
                            ExternalIntentHelper.openGoogleMapsDirections(context, branch.mapsQuery)
                        },
                        onDialHelpline = { phone ->
                            ExternalIntentHelper.dialHelpline(context, phone)
                        }
                    )
                }

                Spacer(Modifier.height(12.dp))

                // RBI Ombudsman Complaint Card
                Surface(
                    color = DeepForestGreen,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rbi_ombudsman_card")
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.ReportProblem,
                                contentDescription = "RBI Ombudsman Complaint",
                                tint = BrightLimeGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "बैंक शिकायत — RBI Ombudsman (CMS)",
                                style = MaterialTheme.typography.titleSmall,
                                color = PureWhite,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "यदि बैंक शाखा 30 दिन में समस्या का समाधान न करे या गलत चार्ज/DBT रोके, तो RBI CMS पोर्टल या हेल्पलाइन 14448 पर शिकायत करें।",
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.88f)
                        )
                        Spacer(Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    ExternalIntentHelper.openOfficialPortal(context, BanksPostVahanData.RBI_OMBUDSMAN_URL)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BrightLimeGreen,
                                    contentColor = DeepForestGreen
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("rbi_cms_portal_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "RBI CMS", modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("cms.rbi.org.in", fontWeight = FontWeight.ExtraBold)
                            }
                            OutlinedButton(
                                onClick = {
                                    ExternalIntentHelper.dialHelpline(context, BanksPostVahanData.RBI_HELPLINE)
                                },
                                border = BorderStroke(1.dp, BrightLimeGreen),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("rbi_helpline_14448_btn")
                            ) {
                                Icon(Icons.Filled.Call, contentDescription = "Call RBI 14448", tint = BrightLimeGreen, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Helpline 14448", color = BrightLimeGreen, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    onOpenPrintableForm(TarapurFormTemplatesData.TEMPLATE_BANK_NPCI_SEEDING, 2)
                                },
                                border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("rbi_print_complaint_btn")
                            ) {
                                Icon(Icons.Filled.Print, contentDescription = "Print Bank Complaint", tint = PureWhite, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Print Bank Complaint (A4)", color = PureWhite, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 2. Bank / Post Schemes, NPCI Aadhaar Seeding Reminder & CSP Guide
        if (selectedFilter == BanksPostVahanFilter.ALL || selectedFilter == BanksPostVahanFilter.SCHEMES_CSP) {
            HubSectionWrapperCard(
                icon = Icons.Filled.Savings,
                badge = "Govt Schemes & CSP",
                title = "2. बैंक / डाकघर योजनाएँ व ग्राहक सेवा केंद्र (CSP Guide)",
                subtitle = "Jan Dhan • PMSBY/PMJJBY • Atal Pension • Sukanya Samriddhi • KCC • NPCI Seeding",
                testTag = "section_bank_schemes_csp"
            ) {
                // Prominent NPCI Aadhaar Seeding Reminder Banner
                Surface(
                    color = colors.errorBg,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, colors.errorFg.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .testTag("npci_seeding_reminder_box")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = "NPCI Seeding Reminder",
                                tint = colors.errorFg,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "NPCI Aadhaar Seeding (DBT) जरूरी रिमाइंडर",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.errorFg,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "छात्रवृत्ति, पीएम किसान व सरकारी सब्सिडी पाने के लिए केवल आधार लिंक (KYC) काफी नहीं है — बैंक शाखा में जाकर NPCI Aadhaar DBT Mapper सक्रिय करवाना अनिवार्य है।",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkPrimary
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = {
                                onOpenPrintableForm(TarapurFormTemplatesData.TEMPLATE_BANK_NPCI_SEEDING, 0)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrightLimeGreen,
                                contentColor = DeepForestGreen
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("print_npci_seeding_form_btn")
                        ) {
                            Icon(Icons.Filled.Print, contentDescription = "Print NPCI Seeding Letter", modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Print NPCI Aadhaar Seeding आवेदन (A4)", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                BanksPostVahanData.BANK_POST_SCHEMES.forEachIndexed { idx, scheme ->
                    if (idx > 0) Spacer(Modifier.height(8.dp))
                    Surface(
                        color = colors.subtleSurface,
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
                                    text = scheme.titleHindi,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.inkPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(6.dp))
                                Surface(color = colors.limeTintBg, shape = RoundedCornerShape(6.dp)) {
                                    Text(
                                        text = scheme.badge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.limeTintFg,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = scheme.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkSecondary
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Local Grahak Seva Kendra (CSP) Guide
                Surface(
                    color = colors.limeTintBg,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.limeTintBorder, RoundedCornerShape(14.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Storefront,
                                contentDescription = "CSP Guide",
                                tint = colors.limeTintFg,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "स्थानीय ग्राहक सेवा केंद्र (CSP / BC Point) सेवा गाइड",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.limeTintFg,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        BanksPostVahanData.CSP_GUIDE_POINTS.forEach { point ->
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = colors.whatsappFg,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(14.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = point,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkPrimary
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                OutlinedButton(
                    onClick = {
                        onOpenPrintableForm(TarapurFormTemplatesData.TEMPLATE_BANK_NPCI_SEEDING, 1)
                    },
                    border = BorderStroke(1.dp, colors.headingAccent.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("print_bank_scheme_form_btn")
                ) {
                    Icon(Icons.Filled.Print, contentDescription = "Print Scheme Request", tint = colors.headingAccent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Print Bank Scheme / KCC आवेदन (A4)", color = colors.headingAccent, fontWeight = FontWeight.Bold)
                }
            }
        }

        // 3. Scholarship (Matric, Inter & Graduation)
        if (selectedFilter == BanksPostVahanFilter.ALL || selectedFilter == BanksPostVahanFilter.SCHOLARSHIP) {
            HubSectionWrapperCard(
                icon = Icons.Filled.School,
                badge = "Matric • Inter • Graduation",
                title = "3. छात्रवृत्ति पोर्टल (Scholarship — Matric, Inter & Graduation)",
                subtitle = "MedhaSoft 10th/12th/Graduation प्रोत्साहन व DBT • Bihar Post Matric Scholarship",
                testTag = "section_hub_scholarship"
            ) {
                BanksPostVahanData.SCHOLARSHIP_PORTALS.forEachIndexed { idx, portal ->
                    if (idx > 0) Spacer(Modifier.height(10.dp))
                    HubOfficialPortalItem(
                        portal = portal,
                        onOpenUrl = { ExternalIntentHelper.openOfficialPortal(context, portal.url) }
                    )
                }

                Spacer(Modifier.height(10.dp))

                Button(
                    onClick = {
                        onOpenPrintableForm(TarapurFormTemplatesData.TEMPLATE_SCHOLARSHIP_BONAFIDE, 0)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrightLimeGreen,
                        contentColor = DeepForestGreen
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("hub_print_bonafide_btn")
                ) {
                    Icon(Icons.Filled.Print, contentDescription = "Print Bonafide", modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Print Scholarship Bonafide आवेदन (A4)", fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        // 4. Vahan Detail (Parivahan Sewa)
        if (selectedFilter == BanksPostVahanFilter.ALL || selectedFilter == BanksPostVahanFilter.VAHAN) {
            HubSectionWrapperCard(
                icon = Icons.Filled.DirectionsCar,
                badge = "Parivahan Sewa",
                title = "4. वाहन एवं ड्राइविंग लाइसेंस सेवा (Vahan Detail — Parivahan)",
                subtitle = "Vehicle RC / Tax / Fitness • Vehicle & DL Details • e-Challan Status/Pay • mParivahan",
                testTag = "section_vahan_parivahan"
            ) {
                BanksPostVahanData.VAHAN_PARIVAHAN_PORTALS.forEachIndexed { idx, portal ->
                    if (idx > 0) Spacer(Modifier.height(10.dp))
                    HubOfficialPortalItem(
                        portal = portal,
                        onOpenUrl = { ExternalIntentHelper.openOfficialPortal(context, portal.url) }
                    )
                }

                Spacer(Modifier.height(10.dp))

                OutlinedButton(
                    onClick = {
                        onOpenPrintableForm(TarapurFormTemplatesData.TEMPLATE_VAHAN_PARIVAHAN, 0)
                    },
                    border = BorderStroke(1.dp, colors.headingAccent.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("vahan_print_dto_letter_btn")
                ) {
                    Icon(Icons.Filled.Print, contentDescription = "Print DTO Letter", tint = colors.headingAccent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Print e-Challan / RC-DL आवेदन (DTO मुंगेर A4)", color = colors.headingAccent, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BankBranchItemCard(
    branch: TarapurBankBranch,
    onCopyCode: () -> Unit,
    onOpenDirections: () -> Unit,
    onDialHelpline: (String) -> Unit
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = colors.subtleSurface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(16.dp))
            .testTag("bank_branch_card_${branch.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (branch.isPostOffice) Color(0xFFC62828) else DeepForestGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (branch.isPostOffice) Icons.Filled.LocalPostOffice else Icons.Filled.AccountBalance,
                        contentDescription = branch.bankName,
                        tint = if (branch.isPostOffice) PureWhite else BrightLimeGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = branch.bankName,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.inkPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = branch.address,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkSecondary
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Highlighted IFSC / PIN Badge
            Surface(
                color = colors.limeTintBg,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.border(1.dp, colors.limeTintBorder, RoundedCornerShape(8.dp))
            ) {
                Text(
                    text = "${branch.ifscOrCodeLabel}: ${branch.ifscOrCodeValue}",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.limeTintFg,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Spacer(Modifier.height(10.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onCopyCode,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryActionBg,
                        contentColor = colors.primaryActionFg
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("copy_ifsc_${branch.id}")
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy ${branch.ifscOrCodeLabel}", modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (branch.isPostOffice) "Copy PIN" else "Copy IFSC",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onOpenDirections,
                    border = BorderStroke(1.dp, colors.headingAccent.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("maps_dir_${branch.id}")
                ) {
                    Icon(Icons.Filled.Directions, contentDescription = "Google Maps Directions", tint = colors.headingAccent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Directions", color = colors.headingAccent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }

                if (!branch.helplineNumber.isNullOrBlank() && !branch.helplineDisplay.isNullOrBlank()) {
                    OutlinedButton(
                        onClick = { onDialHelpline(branch.helplineNumber) },
                        border = BorderStroke(1.dp, colors.whatsappFg.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("bank_call_${branch.id}")
                    ) {
                        Icon(Icons.Filled.Call, contentDescription = "Call ${branch.helplineDisplay}", tint = colors.whatsappFg, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(branch.helplineDisplay, color = colors.whatsappFg, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun HubOfficialPortalItem(
    portal: HubPortalCard,
    onOpenUrl: () -> Unit
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = colors.subtleSurface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(16.dp))
            .testTag("hub_portal_card_${portal.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Surface(
                color = colors.limeTintBg,
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = "${portal.badge} • ${portal.domain}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.limeTintFg,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = portal.titleHindi,
                style = MaterialTheme.typography.titleSmall,
                color = colors.inkPrimary,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = portal.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary
            )
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onOpenUrl,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryActionBg,
                    contentColor = colors.primaryActionFg
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("hub_portal_btn_${portal.id}")
            ) {
                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = portal.titleHindi, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Open Official Portal",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun HubSectionWrapperCard(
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
