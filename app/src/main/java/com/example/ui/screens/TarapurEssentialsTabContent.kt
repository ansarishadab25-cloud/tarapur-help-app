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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AddRoad
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.BiharNoticeAlert
import com.example.data.EmergencyHelplineItem
import com.example.data.EssentialsPortalLink
import com.example.data.EssentialsQuickComplaint
import com.example.data.EssentialsTargetOfficer
import com.example.data.SarkariSevaData
import com.example.data.ShikayatTarget
import com.example.data.TarapurEssentialsData
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import com.example.util.ExternalIntentHelper
import com.example.util.WhatsAppHelper

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TarapurEssentialsTabContent(
    liveBiharNotices: List<BiharNoticeAlert> = emptyList(),
    onOpenShikayat: (ShikayatTarget) -> Unit,
    onOpenSubTab: (Int) -> Unit = {}
) {
    val context = LocalContext.current
    val colors = LocalTarapurColors.current

    var selectedHospitalOfficerIdx by rememberSaveable { mutableIntStateOf(0) }
    var selectedSchoolOfficerIdx by rememberSaveable { mutableIntStateOf(0) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // 1. 1-Tap Emergency Helplines Bar (Quick Call Cards)
        EssentialsSectionCard(
            icon = Icons.Filled.PhoneInTalk,
            title = "आपातकालीन हेल्पलाइन (1-Tap Call)",
            subtitle = "Police 112 • Ambulance 102 • Health 104 • Bijli 1912 • Ration 1967 • Cyber 1930",
            accentColor = Color(0xFFC62828),
            testTag = "essentials_emergency_bar"
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TarapurEssentialsData.EMERGENCY_HELPLINES.forEach { helpline ->
                    EmergencyCallQuickCard(
                        item = helpline,
                        onClick = { ExternalIntentHelper.dialHelpline(context, helpline.dialNumber) }
                    )
                }
            }
        }

        // Quick-Access Launcher for Public Service Modules & Latest Bihar Updates
        EssentialsSectionCard(
            icon = Icons.Filled.Description,
            title = "प्रमुख जनसेवा टूल्स (1-Tap Open)",
            subtitle = "ताज़ा बिहार अपडेट्स • पहचान पत्र / पैन / पासपोर्ट • A4 फॉर्म व प्रिंट • शिक्षा / भर्ती",
            testTag = "essentials_new_modules_launcher"
        ) {
            val topPinnedNotice = liveBiharNotices.firstOrNull { it.pinned } ?: liveBiharNotices.firstOrNull()
            Surface(
                color = DeepForestGreen,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onOpenSubTab(9) }
                    .testTag("jump_latest_bihar_updates")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(BrightLimeGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Campaign,
                            contentDescription = "Latest Bihar Updates",
                            tint = DeepForestGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "बिहार ताज़ा अपडेट्स (Latest Bihar Updates)",
                            style = MaterialTheme.typography.labelLarge,
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = topPinnedNotice?.title
                                ?: "PMS BC/EBC 12–30 Nov 2026 • MedhaSoft • MU • BTSC/BPSC",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrightLimeGreen,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = "Open Latest Bihar Updates",
                        tint = BrightLimeGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickModuleJumpTile(
                    icon = Icons.Filled.Badge,
                    title = "ID / PAN / Passport",
                    subtitle = "Voter • Aadhaar • e-PAN",
                    testTag = "jump_id_pan_passport",
                    onClick = { onOpenSubTab(6) },
                    modifier = Modifier.weight(1f)
                )
                QuickModuleJumpTile(
                    icon = Icons.Filled.Print,
                    title = "Form & Print (A4)",
                    subtitle = "भरें • एडिट • PDF",
                    testTag = "jump_form_print_a4",
                    onClick = { onOpenSubTab(7) },
                    modifier = Modifier.weight(1f)
                )
                QuickModuleJumpTile(
                    icon = Icons.Filled.School,
                    title = "Education & Welfare",
                    subtitle = "BPSC • MU • 7 Nischay",
                    testTag = "jump_bharti_mu_yojana",
                    onClick = { onOpenSubTab(8) },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickModuleJumpTile(
                    icon = Icons.Filled.AddRoad,
                    title = "सड़क सेवा व शिकायत",
                    subtitle = "NH 1033 • SH • PMGSY • वार्ड",
                    testTag = "jump_sadak_seva",
                    onClick = { onOpenSubTab(10) },
                    modifier = Modifier.weight(1f)
                )
                QuickModuleJumpTile(
                    icon = Icons.Filled.AccountBalance,
                    title = "बैंक / पोस्ट / वाहन",
                    subtitle = "IFSC • Maps • RBI • Vahan",
                    testTag = "jump_banks_post_vahan",
                    onClick = { onOpenSubTab(11) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Searchable Sarkari Seva Directory (Contact Info, Application Requirements & Official Form Links)
        SarkariServiceDirectorySection(onOpenShikayat = onOpenShikayat)

        // 2. तारापुर अनुमंडल अस्पताल व स्वास्थ्य सेवा (Sub-Divisional Hospital, Tarapur)
        val hospitalOfficer = TarapurEssentialsData.HOSPITAL_OFFICERS[selectedHospitalOfficerIdx]
        EssentialsSectionCard(
            icon = Icons.Filled.LocalHospital,
            title = "तारापुर अनुमंडल अस्पताल व स्वास्थ्य सेवा",
            subtitle = "Sub-Divisional Hospital, Tarapur — Ambulance, Health Helpline & Quick Shikayat",
            testTag = "essentials_hospital_card"
        ) {
            // 1-Tap Ambulance / Health / Portal Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { ExternalIntentHelper.dialHelpline(context, "102") },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFC62828),
                        contentColor = PureWhite
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("hospital_call_102_btn")
                ) {
                    Icon(Icons.Filled.Call, contentDescription = "Ambulance 102", modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Ambulance 102", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { ExternalIntentHelper.dialHelpline(context, "104") },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryActionBg,
                        contentColor = colors.primaryActionFg
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("hospital_call_104_btn")
                ) {
                    Icon(Icons.Filled.Call, contentDescription = "Health Helpline 104", modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Health 104", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(8.dp))

            OutlinedButton(
                onClick = { ExternalIntentHelper.openOfficialPortal(context, TarapurEssentialsData.SHS_BIHAR_URL) },
                border = BorderStroke(1.dp, colors.cardBorder),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("hospital_shs_portal_btn")
            ) {
                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = colors.headingAccent, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "State Health Society Bihar (shs.bihar.gov.in)",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(12.dp))

            // Officer Selector + Quick Complaints
            OfficerSelectorRow(
                label = "अस्पताल शिकायत किसे भेजें:",
                officers = TarapurEssentialsData.HOSPITAL_OFFICERS,
                selectedIndex = selectedHospitalOfficerIdx,
                onSelect = { selectedHospitalOfficerIdx = it }
            )

            Spacer(Modifier.height(8.dp))

            TarapurEssentialsData.HOSPITAL_COMPLAINTS.forEach { complaint ->
                QuickShikayatRowItem(
                    complaint = complaint,
                    targetEmail = hospitalOfficer.email,
                    onClick = {
                        onOpenShikayat(
                            TarapurEssentialsData.buildEssentialsComplaintTarget(hospitalOfficer, complaint)
                        )
                    }
                )
                Spacer(Modifier.height(6.dp))
            }

            EscalationStripRow(
                onOpenLokShikayat = { ExternalIntentHelper.openOfficialPortal(context, SarkariSevaData.LOK_SHIKAYAT_URL) },
                onCallSahyog = { ExternalIntentHelper.dialHelpline(context, "1100") }
            )
        }

        // 3. तारापुर सरकारी स्कूल व शिक्षा शिकायत (Government Schools)
        val schoolOfficer = TarapurEssentialsData.SCHOOL_OFFICERS[selectedSchoolOfficerIdx]
        EssentialsSectionCard(
            icon = Icons.Filled.School,
            title = "तारापुर सरकारी स्कूल व शिक्षा शिकायत",
            subtitle = "Teacher Attendance • Mid-Day Meal (MDM) • Scholarship • School Building",
            testTag = "essentials_school_card"
        ) {
            OfficerSelectorRow(
                label = "स्कूल शिकायत किसे भेजें:",
                officers = TarapurEssentialsData.SCHOOL_OFFICERS,
                selectedIndex = selectedSchoolOfficerIdx,
                onSelect = { selectedSchoolOfficerIdx = it }
            )

            Spacer(Modifier.height(8.dp))

            TarapurEssentialsData.SCHOOL_COMPLAINTS.forEach { complaint ->
                QuickShikayatRowItem(
                    complaint = complaint,
                    targetEmail = schoolOfficer.email,
                    onClick = {
                        onOpenShikayat(
                            TarapurEssentialsData.buildEssentialsComplaintTarget(schoolOfficer, complaint)
                        )
                    }
                )
                Spacer(Modifier.height(6.dp))
            }

            EscalationStripRow(
                onOpenLokShikayat = { ExternalIntentHelper.openOfficialPortal(context, SarkariSevaData.LOK_SHIKAYAT_URL) },
                onCallSahyog = { ExternalIntentHelper.dialHelpline(context, "1100") }
            )
        }

        // 4. शपथ पत्र एवं नोटरी गाइड (Affidavit & Notary Guide — SDO Court / Block Tarapur)
        EssentialsSectionCard(
            icon = Icons.Filled.Gavel,
            title = "शपथ पत्र एवं नोटरी गाइड (Affidavit Guide)",
            subtitle = "Notary Public vs Executive / 1st Class Magistrate — SDO Court / Block Tarapur",
            testTag = "essentials_affidavit_card"
        ) {
            TarapurEssentialsData.AFFIDAVIT_TYPES.forEachIndexed { idx, info ->
                Surface(
                    color = if (idx == 0) colors.subtleSurface else colors.limeTintBg,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (idx == 0) colors.cardBorder else colors.limeTintBorder,
                            RoundedCornerShape(16.dp)
                        )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = info.hindiTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (idx == 0) colors.headingAccent else colors.limeTintFg,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = info.englishSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkSecondary
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "कहाँ बनेगा: ${info.whereToMake}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(6.dp))
                        info.useCases.forEach { useCase ->
                            Row(
                                modifier = Modifier.padding(vertical = 2.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text("• ", color = colors.headingAccent, fontWeight = FontWeight.Bold)
                                Text(
                                    text = useCase,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkSecondary
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            // Required Documents Box
            Surface(
                color = colors.canvas,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Description,
                            contentDescription = "Required documents",
                            tint = colors.headingAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "आवश्यक दस्तावेज (Required Documents)",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.headingAccent,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    TarapurEssentialsData.AFFIDAVIT_REQUIRED_DOCS.forEach { doc ->
                        Row(
                            modifier = Modifier.padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = colors.whatsappFg,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = doc,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkPrimary
                            )
                        }
                    }
                }
            }
        }

        // 5. तारापुर बिजली सेवा व शिकायत (SBPDCL — South Bihar Power)
        EssentialsSectionCard(
            icon = Icons.Filled.Bolt,
            title = "तारापुर बिजली सेवा व शिकायत (SBPDCL)",
            subtitle = "South Bihar Power Distribution — Bill, Smart Meter Recharge & Power Cut",
            testTag = "essentials_sbpdcl_card"
        ) {
            TarapurEssentialsData.SBPDCL_PORTALS.forEach { portal ->
                PortalActionTile(
                    portal = portal,
                    onClick = { ExternalIntentHelper.openOfficialPortal(context, portal.url) }
                )
                Spacer(Modifier.height(8.dp))
            }

            Spacer(Modifier.height(4.dp))

            // 1-Tap Helplines Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { ExternalIntentHelper.dialHelpline(context, TarapurEssentialsData.SBPDCL_TOLL_FREE_1) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryActionBg,
                        contentColor = colors.primaryActionFg
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("sbpdcl_call_1912_btn")
                ) {
                    Icon(Icons.Filled.Call, contentDescription = "Call 1912", modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Call 1912", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { ExternalIntentHelper.dialHelpline(context, TarapurEssentialsData.SBPDCL_TOLL_FREE_2) },
                    border = BorderStroke(1.dp, colors.cardBorder),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("sbpdcl_call_tollfree_btn")
                ) {
                    Icon(Icons.Filled.Call, contentDescription = "Toll Free", tint = colors.headingAccent, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("18002022813", style = MaterialTheme.typography.labelSmall, color = colors.headingAccent, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { WhatsAppHelper.openHelplineWhatsApp(context, TarapurEssentialsData.SBPDCL_WHATSAPP) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.whatsappBg,
                        contentColor = colors.whatsappFg
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .border(1.dp, colors.whatsappFg.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .testTag("sbpdcl_whatsapp_btn")
                ) {
                    Icon(Icons.Filled.Chat, contentDescription = "SBPDCL WhatsApp", modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("WhatsApp Bot", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                OutlinedButton(
                    onClick = { ExternalIntentHelper.dialHelpline(context, TarapurEssentialsData.SBPDCL_MISSED_CALL) },
                    border = BorderStroke(1.dp, colors.cardBorder),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("sbpdcl_missed_call_btn")
                ) {
                    Icon(Icons.Filled.Call, contentDescription = "Missed Call", tint = colors.headingAccent, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Missed Call", style = MaterialTheme.typography.labelSmall, color = colors.headingAccent, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }

            Spacer(Modifier.height(8.dp))

            OutlinedButton(
                onClick = {
                    ExternalIntentHelper.openSmsComposer(
                        context = context,
                        phoneNumber = TarapurEssentialsData.SBPDCL_SMS_NUMBER,
                        body = TarapurEssentialsData.SBPDCL_SMS_TEMPLATE
                    )
                },
                border = BorderStroke(1.dp, colors.headingAccent.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("sbpdcl_sms_btn")
            ) {
                Icon(Icons.Filled.Sms, contentDescription = "SMS 5667700", tint = colors.headingAccent, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "SMS \"No Power <Account ID>\" to 5667700",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 6. किसान व कृषि सेवा (DBT Agriculture Bihar)
        EssentialsSectionCard(
            icon = Icons.Filled.Agriculture,
            title = "किसान व कृषि सेवा (DBT Agriculture Bihar)",
            subtitle = "Kisan Registration • Input/Diesel/Seed Subsidy • PACS • PM-KISAN",
            testTag = "essentials_kisan_card"
        ) {
            TarapurEssentialsData.KISAN_PORTALS.forEach { portal ->
                PortalActionTile(
                    portal = portal,
                    onClick = { ExternalIntentHelper.openOfficialPortal(context, portal.url) }
                )
                Spacer(Modifier.height(8.dp))
            }

            // Toll-Free Kisan Helpline
            Button(
                onClick = { ExternalIntentHelper.dialHelpline(context, TarapurEssentialsData.KISAN_HELPLINE_DIAL) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryActionBg,
                    contentColor = colors.primaryActionFg
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("kisan_helpline_btn")
            ) {
                Icon(Icons.Filled.Call, contentDescription = "Kisan Helpline", modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "किसान कॉल सेंटर: ${TarapurEssentialsData.KISAN_HELPLINE_DISPLAY}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = TarapurEssentialsData.KISAN_HELPLINE_TIMING,
                style = MaterialTheme.typography.labelSmall,
                color = colors.inkSecondary
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = "प्रमुख कृषि सेवाएँ:",
                style = MaterialTheme.typography.labelLarge,
                color = colors.headingAccent,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TarapurEssentialsData.KISAN_SERVICES_HINDI.forEach { service ->
                    Surface(
                        color = colors.limeTintBg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.border(1.dp, colors.limeTintBorder, RoundedCornerShape(10.dp))
                    ) {
                        Text(
                            text = service,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.limeTintFg,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        // 7. राशन कार्ड व डीलर शिकायत (ePDS / AePDS Bihar)
        EssentialsSectionCard(
            icon = Icons.Filled.ShoppingBag,
            title = "राशन कार्ड व डीलर शिकायत (ePDS / AePDS)",
            subtitle = "Ration Card List • Monthly Grain Receipt • PDS Dealer Complaint",
            testTag = "essentials_ration_card"
        ) {
            TarapurEssentialsData.RATION_PORTALS.forEach { portal ->
                PortalActionTile(
                    portal = portal,
                    onClick = { ExternalIntentHelper.openOfficialPortal(context, portal.url) }
                )
                Spacer(Modifier.height(8.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { ExternalIntentHelper.dialHelpline(context, TarapurEssentialsData.RATION_HELPLINE_1) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryActionBg,
                        contentColor = colors.primaryActionFg
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("ration_call_1967_btn")
                ) {
                    Icon(Icons.Filled.Call, contentDescription = "Call 1967", modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Call 1967", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { ExternalIntentHelper.dialHelpline(context, TarapurEssentialsData.RATION_HELPLINE_2_DIAL) },
                    border = BorderStroke(1.dp, colors.cardBorder),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("ration_call_tollfree_btn")
                ) {
                    Icon(Icons.Filled.Call, contentDescription = "Toll Free", tint = colors.headingAccent, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = TarapurEssentialsData.RATION_HELPLINE_2_DISPLAY,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Prominent Dealer Complaint Button -> SDM Tarapur (sdotrp@gmail.com)
            Button(
                onClick = { onOpenShikayat(TarapurEssentialsData.buildRationDealerComplaintTarget()) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrightLimeGreen,
                    contentColor = DeepForestGreen
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("ration_dealer_complaint_btn")
            ) {
                Icon(Icons.Filled.ReportProblem, contentDescription = "Dealer Complaint", modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "डीलर कम अनाज दे रहा है / कालाबाजारी (SDM शिकायत)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(8.dp))
            EscalationStripRow(
                onOpenLokShikayat = { ExternalIntentHelper.openOfficialPortal(context, SarkariSevaData.LOK_SHIKAYAT_URL) },
                onCallSahyog = { ExternalIntentHelper.dialHelpline(context, "1100") }
            )
        }

        // 8. सूचना का अधिकार — बिहार RTI पोर्टल (JAANKARI)
        EssentialsSectionCard(
            icon = Icons.Filled.Info,
            title = "सूचना का अधिकार — बिहार RTI (JAANKARI)",
            subtitle = "Right to Information • Online RTI Application, Tracking & First Appeal",
            testTag = "essentials_rti_card"
        ) {
            TarapurEssentialsData.RTI_PORTALS.forEach { portal ->
                PortalActionTile(
                    portal = portal,
                    onClick = { ExternalIntentHelper.openOfficialPortal(context, portal.url) }
                )
                Spacer(Modifier.height(8.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { ExternalIntentHelper.dialHelpline(context, TarapurEssentialsData.RTI_APPLY_LINE) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryActionBg,
                        contentColor = colors.primaryActionFg
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("rti_call_155311_btn")
                ) {
                    Icon(Icons.Filled.Call, contentDescription = "RTI Apply 155311", modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("आवेदन: 155311", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { ExternalIntentHelper.dialHelpline(context, TarapurEssentialsData.RTI_ENQUIRY_LINE) },
                    border = BorderStroke(1.dp, colors.cardBorder),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("rti_call_155310_btn")
                ) {
                    Icon(Icons.Filled.Call, contentDescription = "RTI Enquiry 155310", tint = colors.headingAccent, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("पूछताछ: 155310", style = MaterialTheme.typography.labelSmall, color = colors.headingAccent, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = TarapurEssentialsData.RTI_TIMING,
                style = MaterialTheme.typography.labelSmall,
                color = colors.inkSecondary
            )
        }
    }
}

@Composable
private fun QuickModuleJumpTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = colors.limeTintBg,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .border(1.dp, colors.limeTintBorder, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (colors.isDark) colors.primaryActionBg else DeepForestGreen),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (colors.isDark) colors.primaryActionFg else BrightLimeGreen,
                    modifier = Modifier.size(19.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = colors.limeTintFg,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = colors.inkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EssentialsSectionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accentColor: Color? = null,
    testTag: String,
    content: @Composable () -> Unit
) {
    val colors = LocalTarapurColors.current
    val resolvedAccent = accentColor ?: colors.headingAccent
    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(22.dp))
            .testTag(testTag)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(resolvedAccent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = resolvedAccent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.inkPrimary,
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
private fun EmergencyCallQuickCard(
    item: EmergencyHelplineItem,
    onClick: () -> Unit
) {
    val colors = LocalTarapurColors.current
    val urgentBg = if (item.isHighUrgency) {
        if (colors.isDark) Color(0xFF3E1515) else Color(0xFFFFF1F1)
    } else {
        colors.subtleSurface
    }
    val urgentBorder = if (item.isHighUrgency) Color(0xFFD32F2F).copy(alpha = 0.55f) else colors.cardBorder
    val badgeBg = if (item.isHighUrgency) Color(0xFFC62828) else DeepForestGreen
    val badgeFg = if (item.isHighUrgency) PureWhite else BrightLimeGreen

    Surface(
        color = urgentBg,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .width(146.dp)
            .border(1.dp, urgentBorder, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("emergency_call_${item.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(color = badgeBg, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = item.displayNumber,
                        style = MaterialTheme.typography.labelMedium,
                        color = badgeFg,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(badgeBg.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Call,
                        contentDescription = "Call ${item.displayNumber}",
                        tint = if (item.isHighUrgency) Color(0xFFC62828) else colors.headingAccent,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = item.titleHindi,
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

@Composable
private fun OfficerSelectorRow(
    label: String,
    officers: List<EssentialsTargetOfficer>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    val colors = LocalTarapurColors.current
    Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = colors.inkSecondary,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(6.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        officers.forEachIndexed { index, officer ->
            val selected = index == selectedIndex
            FilterChip(
                selected = selected,
                onClick = { onSelect(index) },
                label = {
                    Text(
                        text = officer.shortTitle,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = colors.primaryActionBg,
                    selectedLabelColor = colors.primaryActionFg,
                    containerColor = colors.subtleSurface,
                    labelColor = colors.inkPrimary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = colors.cardBorder,
                    selectedBorderColor = colors.primaryActionBg
                )
            )
        }
    }
}

@Composable
private fun QuickShikayatRowItem(
    complaint: EssentialsQuickComplaint,
    targetEmail: String,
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
            .testTag("essentials_complaint_${complaint.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = complaint.hindiLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.inkPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${complaint.shortHint} • $targetEmail",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Surface(
                color = BrightLimeGreen,
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Email,
                        contentDescription = "Email Shikayat",
                        tint = DeepForestGreen,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "शिकायत",
                        style = MaterialTheme.typography.labelSmall,
                        color = DeepForestGreen,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun PortalActionTile(
    portal: EssentialsPortalLink,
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
            .testTag("essentials_portal_${portal.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = portal.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = portal.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkSecondary
                )
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = "Open ${portal.title}",
                tint = colors.headingAccent,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun EscalationStripRow(
    onOpenLokShikayat: () -> Unit,
    onCallSahyog: () -> Unit
) {
    val colors = LocalTarapurColors.current
    Spacer(Modifier.height(4.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedButton(
            onClick = onOpenLokShikayat,
            border = BorderStroke(1.dp, colors.cardBorder),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 8.dp),
            modifier = Modifier
                .weight(1f)
                .height(44.dp)
        ) {
            Text(
                text = "Lok Shikayat Portal",
                style = MaterialTheme.typography.labelSmall,
                color = colors.headingAccent,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
        OutlinedButton(
            onClick = onCallSahyog,
            border = BorderStroke(1.dp, colors.cardBorder),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 8.dp),
            modifier = Modifier
                .weight(1f)
                .height(44.dp)
        ) {
            Icon(Icons.Filled.Call, contentDescription = "Sahyog 1100", tint = colors.headingAccent, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                text = "Sahyog 1100",
                style = MaterialTheme.typography.labelSmall,
                color = colors.headingAccent,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}
