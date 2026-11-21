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
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.SupportAgent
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.data.BlockAndEscalationData
import com.example.data.HindiGuideStep
import com.example.data.ShikayatTarget
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import com.example.util.ExternalIntentHelper

@Composable
fun GrievanceEscalationPortalsSection(
    onOpenShikayat: (ShikayatTarget) -> Unit
) {
    val context = LocalContext.current
    val colors = LocalTarapurColors.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- COMPLETE OFFICIAL BIHAR GRIEVANCE PORTALS HUB (6-Portal Quick-Launch Grid) ---
        BiharGrievancePortalsGrid(
            onOpenPortal = { url -> ExternalIntentHelper.openOfficialPortal(context, url) },
            onCallSevaSamadhan = {
                ExternalIntentHelper.dialHelpline(context, BlockAndEscalationData.SEVA_SAMADHAN_HELPLINE)
            }
        )

        // --- MODULE 2: बिहार लोक शिकायत निवारण (60 कार्यदिवस में कानूनी समाधान) + 4-Step Guide ---
        BiharLokShikayatDetailCard(
            onOpenPortal = { url -> ExternalIntentHelper.openOfficialPortal(context, url) },
            onCallHelpline = {
                ExternalIntentHelper.dialHelpline(context, BlockAndEscalationData.LOK_SHIKAYAT_HELPLINE_DIAL)
            },
            onEmailLokShikayat = {
                onOpenShikayat(BlockAndEscalationData.buildLokShikayatTarget())
            }
        )

        // 2B. मुख्यमंत्री जनता दरबार Card (Janta Ke Darbar Me Mukhyamantri)
        CompactGrievancePortalCard(
            icon = Icons.Filled.Groups,
            badge = "Janta Ke Darbar Me Mukhyamantri",
            title = "मुख्यमंत्री जनता दरबार",
            subtitle = "प्रशासनिक या कानून-व्यवस्था के अनसुलझे मामलों हेतु सीधे ऑनलाइन पंजीकरण (प्रखंड, अनुमंडल व जिला स्तर पर समाधान न होने पर)।",
            urlDisplay = "https://jkdmm.bihar.gov.in/",
            primaryButtonLabel = "मुख्यमंत्री जनता दरबार पोर्टल खोलें",
            primaryButtonTestTag = "janta_darbar_open_button",
            onPrimaryClick = {
                ExternalIntentHelper.openOfficialPortal(context, BlockAndEscalationData.JANTA_DARBAR_URL)
            }
        )

        // 2C. बिहार भूमि जन शिकायत पोर्टल Card (जमीन/म्यूटेशन विवाद)
        CompactGrievancePortalCard(
            icon = Icons.Filled.Landscape,
            badge = "जमीन / म्यूटेशन विवाद",
            title = "बिहार भूमि जन शिकायत पोर्टल",
            subtitle = "दाखिल-खारिज, परिमार्जन, जमाबंदी, अतिक्रमण व जमीन/म्यूटेशन विवाद संबंधी शिकायतें सीधे बिहार भूमि पोर्टल पर दर्ज करें।",
            urlDisplay = "https://biharbhumi.bihar.gov.in/Biharbhumi/",
            primaryButtonLabel = "बिहार भूमि जन शिकायत खोलें",
            primaryButtonTestTag = "bhumi_jan_shikayat_open_button",
            onPrimaryClick = {
                ExternalIntentHelper.openOfficialPortal(context, BlockAndEscalationData.BIHAR_BHUMI_SHIKAYAT_URL)
            }
        )

        // 2D. सेवा समाधान पोर्टल (सरकारी कर्मियों / पेंशनरों के लिए — Helpline: 14403)
        SevaSamadhanCard(
            onCallHelpline = {
                ExternalIntentHelper.dialHelpline(context, BlockAndEscalationData.SEVA_SAMADHAN_HELPLINE)
            }
        )

        // --- MODULE 3: बिहार सहयोग पोर्टल (Sahyog RTMS) व सहयोग शिविर ---
        SahyogRtmsDetailCard(
            onOpenPortal = { url -> ExternalIntentHelper.openOfficialPortal(context, url) },
            onCallHelpline = {
                ExternalIntentHelper.dialHelpline(context, BlockAndEscalationData.SAHYOG_HELPLINE)
            }
        )

        // --- MODULE 4: CPGRAMS (भारत सरकार — pgportal.gov.in) ---
        CpgramsDetailCard(
            onOpenPortal = { url -> ExternalIntentHelper.openOfficialPortal(context, url) }
        )
    }
}

private data class GrievanceHubGridTile(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val icon: ImageVector,
    val isPhoneAction: Boolean = false,
    val url: String = ""
)

@Composable
private fun BiharGrievancePortalsGrid(
    onOpenPortal: (String) -> Unit,
    onCallSevaSamadhan: () -> Unit
) {
    val colors = LocalTarapurColors.current
    val tiles = listOf(
        GrievanceHubGridTile(
            id = "hub_lok_shikayat",
            title = "बिहार लोक शिकायत",
            subtitle = "60 कार्यदिवस कानूनी समाधान",
            badge = "1800-345-6284",
            icon = Icons.Filled.Gavel,
            url = BlockAndEscalationData.LOK_SHIKAYAT_HOME_URL
        ),
        GrievanceHubGridTile(
            id = "hub_sahyog_rtms",
            title = "बिहार सहयोग पोर्टल",
            subtitle = "Sahyog RTMS • नई शिकायत",
            badge = "Helpline 1100",
            icon = Icons.Filled.Campaign,
            url = BlockAndEscalationData.SAHYOG_NEW_COMPLAINT_URL
        ),
        GrievanceHubGridTile(
            id = "hub_janta_darbar",
            title = "मुख्यमंत्री जनता दरबार",
            subtitle = "अनसुलझे प्रशासनिक मामले",
            badge = "jkdmm.bihar.gov.in",
            icon = Icons.Filled.Groups,
            url = BlockAndEscalationData.JANTA_DARBAR_URL
        ),
        GrievanceHubGridTile(
            id = "hub_bhumi_shikayat",
            title = "बिहार भूमि जन शिकायत",
            subtitle = "जमीन / म्यूटेशन विवाद",
            badge = "biharbhumi.gov.in",
            icon = Icons.Filled.Landscape,
            url = BlockAndEscalationData.BIHAR_BHUMI_SHIKAYAT_URL
        ),
        GrievanceHubGridTile(
            id = "hub_cpgrams",
            title = "CPGRAMS पोर्टल",
            subtitle = "सिर्फ मुख्य व बड़ी शिकायतें",
            badge = "Major / Central Only",
            icon = Icons.Filled.Public,
            url = BlockAndEscalationData.CPGRAMS_LODGE_URL
        ),
        GrievanceHubGridTile(
            id = "hub_seva_samadhan",
            title = "सेवा समाधान पोर्टल",
            subtitle = "सरकारी कर्मी / पेंशनर",
            badge = "Call 14403",
            icon = Icons.Filled.Badge,
            isPhoneAction = true
        )
    )

    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.limeTintBorder, RoundedCornerShape(22.dp))
            .testTag("bihar_grievance_portals_hub_grid")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(if (colors.isDark) colors.limeTintBg else DeepForestGreen)
                        .then(
                            if (colors.isDark) {
                                Modifier.border(1.dp, colors.limeTintBorder, RoundedCornerShape(11.dp))
                            } else {
                                Modifier
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountBalance,
                        contentDescription = "Bihar Grievance Portals Hub",
                        tint = BrightLimeGreen,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "बिहार जन-शिकायत पोर्टल हब (6 Official Portals)",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "सभी आधिकारिक बिहार एवं भारत सरकार शिकायत पोर्टल एक क्लिक में खोलें",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkSecondary
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                tiles.chunked(2).forEach { rowTiles ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowTiles.forEach { tile ->
                            Surface(
                                color = colors.subtleSurface,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        if (tile.isPhoneAction) {
                                            onCallSevaSamadhan()
                                        } else {
                                            onOpenPortal(tile.url)
                                        }
                                    }
                                    .testTag("grievance_hub_tile_${tile.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(11.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clip(RoundedCornerShape(9.dp))
                                                .background(colors.limeTintBg),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = tile.icon,
                                                contentDescription = tile.title,
                                                tint = colors.limeTintFg,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Icon(
                                            imageVector = if (tile.isPhoneAction) Icons.Filled.Call else Icons.Filled.OpenInBrowser,
                                            contentDescription = if (tile.isPhoneAction) "Call" else "Open portal",
                                            tint = colors.headingAccent,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                    Text(
                                        text = tile.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.inkPrimary,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = tile.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.inkSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Surface(
                                        color = colors.limeTintBg,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = tile.badge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.limeTintFg,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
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

@Composable
private fun BiharLokShikayatDetailCard(
    onOpenPortal: (String) -> Unit,
    onCallHelpline: () -> Unit,
    onEmailLokShikayat: () -> Unit
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(22.dp))
            .testTag("lok_shikayat_detail_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Lime Top Hero Strip inside the card
            Surface(
                color = BrightLimeGreen,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(DeepForestGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Gavel,
                                contentDescription = "बिहार लोक शिकायत निवारण",
                                tint = BrightLimeGreen,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                color = DeepForestGreen,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "60 कार्यदिवस में कानूनी समाधान",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrightLimeGreen,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = "बिहार लोक शिकायत निवारण (BPGR)",
                                style = MaterialTheme.typography.titleMedium,
                                color = DeepForestGreen,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Helpline & Email quick row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onCallHelpline,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DeepForestGreen,
                                contentColor = BrightLimeGreen
                            ),
                            shape = RoundedCornerShape(11.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("lok_shikayat_call_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Call,
                                contentDescription = "Call 1800-345-6284",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = BlockAndEscalationData.LOK_SHIKAYAT_HELPLINE_DISPLAY,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }

                        Button(
                            onClick = onEmailLokShikayat,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PureWhite,
                                contentColor = DeepForestGreen
                            ),
                            shape = RoundedCornerShape(11.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("lok_shikayat_email_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Email,
                                contentDescription = "Email Lok Shikayat",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "Email Shikayat",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "टोल-फ्री हेल्पलाइन: ${BlockAndEscalationData.LOK_SHIKAYAT_HELPLINE_DISPLAY} • Email: ${BlockAndEscalationData.LOK_SHIKAYAT_EMAIL}",
                        style = MaterialTheme.typography.labelSmall,
                        color = DeepForestGreen.copy(alpha = 0.90f),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // 3 Direct Official Portal Links (Main, Appeal, Webcopy)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BlockAndEscalationData.LOK_SHIKAYAT_LINKS.forEachIndexed { idx, link ->
                    if (idx == 0) {
                        Button(
                            onClick = { onOpenPortal(link.url) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primaryActionBg,
                                contentColor = colors.primaryActionFg
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("portal_link_${link.id}")
                        ) {
                            Icon(Icons.Filled.OpenInBrowser, contentDescription = link.label, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(7.dp))
                            Text(link.label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        OutlinedButton(
                            onClick = { onOpenPortal(link.url) },
                            border = BorderStroke(1.2.dp, colors.limeTintBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("portal_link_${link.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.OpenInBrowser,
                                contentDescription = link.label,
                                tint = colors.headingAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = link.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.headingAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Dedicated 4-Step Hindi Guide Card: "बिहार लोक शिकायत ऑनलाइन कैसे दर्ज करें?"
            Surface(
                color = colors.subtleSurface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.limeTintBorder, RoundedCornerShape(16.dp))
                    .testTag("lok_shikayat_4step_guide_card")
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "बिहार लोक शिकायत ऑनलाइन कैसे दर्ज करें?",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        BlockAndEscalationData.LOK_SHIKAYAT_STEPS.forEach { step ->
                            EscalationHindiStepRow(step = step)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactGrievancePortalCard(
    icon: ImageVector,
    badge: String,
    title: String,
    subtitle: String,
    urlDisplay: String,
    primaryButtonLabel: String,
    primaryButtonTestTag: String,
    onPrimaryClick: () -> Unit
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.limeTintBg)
                        .border(1.dp, colors.limeTintBorder, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = colors.limeTintFg,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = colors.subtleSurface,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.headingAccent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.inkPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = urlDisplay,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkSecondary
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary
            )

            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onPrimaryClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryActionBg,
                    contentColor = colors.primaryActionFg
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag(primaryButtonTestTag)
            ) {
                Icon(Icons.Filled.OpenInBrowser, contentDescription = primaryButtonLabel, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(7.dp))
                Text(primaryButtonLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SevaSamadhanCard(
    onCallHelpline: () -> Unit
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(20.dp))
            .testTag("seva_samadhan_card")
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
                        imageVector = Icons.Filled.Badge,
                        contentDescription = "सेवा समाधान पोर्टल",
                        tint = BrightLimeGreen,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = colors.limeTintBg,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "सरकारी कर्मियों / पेंशनरों हेतु",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.limeTintFg,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "सेवा समाधान पोर्टल (Helpline: 14403)",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.inkPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = "बिहार सरकार के सेवारत कर्मचारियों एवं पेंशनरों के वेतन, सेवांत लाभ और पेंशन संबंधी शिकायतों के त्वरित समाधान हेतु।",
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary
            )

            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onCallHelpline,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryActionBg,
                    contentColor = colors.primaryActionFg
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("seva_samadhan_call_14403")
            ) {
                Icon(Icons.Filled.Call, contentDescription = "Call Helpline 14403", modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(7.dp))
                Text("Call Seva Samadhan Helpline (14403)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SahyogRtmsDetailCard(
    onOpenPortal: (String) -> Unit,
    onCallHelpline: () -> Unit
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(22.dp))
            .testTag("sahyog_rtms_detail_card")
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
                        imageVector = Icons.Filled.Campaign,
                        contentDescription = "बिहार सहयोग पोर्टल",
                        tint = BrightLimeGreen,
                        modifier = Modifier.size(23.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = colors.limeTintBg,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "Sahyog RTMS • 30 दिनों में समाधान",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.limeTintFg,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "बिहार सहयोग पोर्टल (Sahyog RTMS) व सहयोग शिविर",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Key Highlights Box
            Surface(
                color = colors.subtleSurface,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "मुख्य विवरण व सहयोग शिविर:",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.ExtraBold
                    )
                    BlockAndEscalationData.SAHYOG_HIGHLIGHTS.forEach { item ->
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = colors.headingAccent,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(15.dp)
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(
                                        SpanStyle(
                                            fontWeight = FontWeight.ExtraBold,
                                            color = colors.headingAccent
                                        )
                                    ) {
                                        append(item.label)
                                    }
                                    append(item.prefix)
                                    if (item.boldText.isNotEmpty()) {
                                        withStyle(
                                            SpanStyle(
                                                fontWeight = FontWeight.ExtraBold,
                                                color = colors.inkPrimary
                                            )
                                        ) {
                                            append(item.boldText)
                                        }
                                    }
                                    append(item.suffix)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkPrimary
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Direct Official Links: नई शिकायत दर्ज करें, सहयोग पोर्टल होम, Call 1100
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onOpenPortal(BlockAndEscalationData.SAHYOG_NEW_COMPLAINT_URL) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryActionBg,
                        contentColor = colors.primaryActionFg
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("sahyog_new_complaint_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.OpenInBrowser,
                        contentDescription = "नई शिकायत दर्ज करें",
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = "नई शिकायत दर्ज करें (New Complaint)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = { onOpenPortal(BlockAndEscalationData.SAHYOG_HOME_URL) },
                    border = BorderStroke(1.2.dp, colors.limeTintBorder),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("sahyog_home_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountBalance,
                        contentDescription = "सहयोग पोर्टल होम",
                        tint = colors.headingAccent,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = "सहयोग पोर्टल होम (Sahyog RTMS)",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onCallHelpline,
                    border = BorderStroke(1.2.dp, colors.limeTintBorder),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("sahyog_call_1100_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Call,
                        contentDescription = "Call Helpline 1100",
                        tint = colors.headingAccent,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = "Call ${BlockAndEscalationData.SAHYOG_HELPLINE} (${BlockAndEscalationData.SAHYOG_HELPLINE_TIMING})",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = "ऑनलाइन शिकायत कैसे दर्ज करें?",
                style = MaterialTheme.typography.labelLarge,
                color = colors.headingAccent,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                BlockAndEscalationData.SAHYOG_STEPS.forEach { step ->
                    EscalationHindiStepRow(step = step)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CpgramsDetailCard(
    onOpenPortal: (String) -> Unit
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(22.dp))
            .testTag("cpgrams_detail_card")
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
                        imageVector = Icons.Filled.Public,
                        contentDescription = "CPGRAMS भारत सरकार",
                        tint = BrightLimeGreen,
                        modifier = Modifier.size(23.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = colors.warningBg,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "सिर्फ मुख्य व बड़ी शिकायतों हेतु • Central / Major Only",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.warningFg,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "CPGRAMS (भारत सरकार — pgportal.gov.in)",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "सिर्फ बड़ी/केंद्रीय शिकायतें (बैंक, पोस्ट ऑफिस, रेलवे, टेलीकॉम, केंद्र मंत्रालय)",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkSecondary
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Routing Rule Box: CPGRAMS सिर्फ मुख्य बड़ी शिकायतें vs बाकी सभी बिहार पोर्टल / नंबर / ईमेल
            Surface(
                color = colors.warningBg,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.warningFg.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                    .testTag("cpgrams_routing_guidance_box")
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "कब CPGRAMS और कब बिहार पोर्टल चुनें?",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.warningFg,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "• ${BlockAndEscalationData.CPGRAMS_ROUTING_RULE_MAJOR}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.warningFg,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "• ${BlockAndEscalationData.CPGRAMS_ROUTING_RULE_BIHAR}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.warningFg,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // 3 Direct Official Links: शिकायत दर्ज करें, नया रजिस्ट्रेशन, स्टेटस ट्रैक करें
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onOpenPortal(BlockAndEscalationData.CPGRAMS_LODGE_URL) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryActionBg,
                        contentColor = colors.primaryActionFg
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("cpgrams_lodge_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.OpenInBrowser,
                        contentDescription = "शिकायत दर्ज करें",
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = "शिकायत दर्ज करें (Lodge Grievance)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = { onOpenPortal(BlockAndEscalationData.CPGRAMS_REGISTER_URL) },
                    border = BorderStroke(1.2.dp, colors.limeTintBorder),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("cpgrams_register_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.SupportAgent,
                        contentDescription = "नया रजिस्ट्रेशन",
                        tint = colors.headingAccent,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = "नया रजिस्ट्रेशन (Register)",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = { onOpenPortal(BlockAndEscalationData.CPGRAMS_STATUS_URL) },
                    border = BorderStroke(1.2.dp, colors.limeTintBorder),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("cpgrams_status_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.OpenInBrowser,
                        contentDescription = "स्टेटस ट्रैक करें",
                        tint = colors.headingAccent,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = "स्टेटस ट्रैक करें (Track Status)",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Key Highlights Box (Hindi / Hinglish Bullets)
            Surface(
                color = colors.subtleSurface,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "प्रमुख सुविधाएं (Key Highlights):",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.ExtraBold
                    )
                    BlockAndEscalationData.CPGRAMS_HIGHLIGHTS.forEach { highlight ->
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = colors.headingAccent,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(15.dp)
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = highlight,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkPrimary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Important Warning Box ("CPGRAMS पर क्या शिकायत दर्ज नहीं की जा सकती?")
            Surface(
                color = colors.errorBg,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.errorFg.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                    .testTag("cpgrams_warning_box")
            ) {
                Column(
                    modifier = Modifier.padding(13.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.ReportProblem,
                            contentDescription = "महत्वपूर्ण चेतावनी",
                            tint = colors.errorFg,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = "CPGRAMS पर क्या शिकायत दर्ज नहीं की जा सकती?",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.errorFg,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    BlockAndEscalationData.CPGRAMS_EXCLUSIONS.forEach { exclusion ->
                        Row(verticalAlignment = Alignment.Top) {
                            Text(
                                text = "•",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.errorFg,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = exclusion,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.errorFg,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EscalationHindiStepRow(
    step: HindiGuideStep
) {
    val colors = LocalTarapurColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colors.subtleSurface)
            .border(1.dp, colors.cardBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 11.dp, vertical = 9.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(BrightLimeGreen),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${step.number}",
                style = MaterialTheme.typography.labelSmall,
                color = DeepForestGreen,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = step.title,
                style = MaterialTheme.typography.labelLarge,
                color = colors.inkPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = step.detail,
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary
            )
        }
    }
}
