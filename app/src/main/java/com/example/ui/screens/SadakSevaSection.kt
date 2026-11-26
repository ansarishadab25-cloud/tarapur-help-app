package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AddRoad
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.example.data.SadakRoadCategory
import com.example.data.SadakSevaData
import com.example.data.ShikayatTarget
import com.example.data.TarapurFormTemplatesData
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import com.example.util.ExternalIntentHelper

@Composable
fun SadakSevaSection(
    onOpenShikayat: (ShikayatTarget) -> Unit,
    onOpenPrintableForm: (templateId: String, subTypeIndex: Int) -> Unit
) {
    val context = LocalContext.current
    val colors = LocalTarapurColors.current

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.testTag("sadak_seva_section")
    ) {
        // Hero Banner Card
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
                            imageVector = Icons.Filled.AddRoad,
                            contentDescription = "Sadak Seva and Shikayat",
                            tint = DeepForestGreen,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "सड़क जानकारी और शिकायत (Sadak Seva)",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "NH (1033) • SH/RCD • Gramin PMGSY/RWD • Tarapur Ward 1–17 Gali-Nali",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrightLimeGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "अपनी सड़क श्रेणी चुनें — 1-टैप में आधिकारिक पोर्टल खोलें, हेल्पलाइन पर कॉल करें या Form & Print Center में हिंदी शिकायत पत्र (A4 PDF) प्रिंट करें।",
                    style = MaterialTheme.typography.bodySmall,
                    color = PureWhite.copy(alpha = 0.9f)
                )
            }
        }

        // 4 Clear Road Category Cards
        SadakSevaData.ROAD_CATEGORIES.forEach { category ->
            SadakCategoryCard(
                category = category,
                icon = iconForRoadCategory(category.id),
                onOpenPortal = { url -> ExternalIntentHelper.openOfficialPortal(context, url) },
                onDialHelpline = { phone -> ExternalIntentHelper.dialHelpline(context, phone) },
                onEmailOfficer = { email ->
                    val target = SadakSevaData.buildShikayatTarget(category)
                    ExternalIntentHelper.sendShikayatEmail(
                        context = context,
                        recipientEmail = email,
                        subject = target.hindiSubject,
                        body = target.defaultProblemDetails
                    )
                },
                onOpenAiShikayat = { onOpenShikayat(SadakSevaData.buildShikayatTarget(category)) },
                onPrintHindiComplaint = {
                    onOpenPrintableForm(
                        TarapurFormTemplatesData.TEMPLATE_SADAK_SHIKAYAT,
                        category.formSubTypeIndex
                    )
                }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SadakCategoryCard(
    category: SadakRoadCategory,
    icon: ImageVector,
    onOpenPortal: (String) -> Unit,
    onDialHelpline: (String) -> Unit,
    onEmailOfficer: (String) -> Unit,
    onOpenAiShikayat: () -> Unit,
    onPrintHindiComplaint: () -> Unit
) {
    val colors = LocalTarapurColors.current
    val primaryPortal = category.portals.firstOrNull { it.isPrimary } ?: category.portals.first()
    val secondaryPortals = category.portals.filter { it.id != primaryPortal.id }

    Card(
        colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, colors.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sadak_card_${category.id}")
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
                        contentDescription = category.titleHindi,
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
                            text = category.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.limeTintFg,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = category.titleHindi,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = category.titleEnglish,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkSecondary
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = category.description,
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkPrimary
            )

            Spacer(Modifier.height(12.dp))

            // Primary Portal Open CTA
            Button(
                onClick = { onOpenPortal(primaryPortal.url) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryActionBg,
                    contentColor = colors.primaryActionFg
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("sadak_portal_${primaryPortal.id}")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = primaryPortal.label,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = primaryPortal.label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Additional Official Portals
            if (secondaryPortals.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    secondaryPortals.forEach { portal ->
                        OutlinedButton(
                            onClick = { onOpenPortal(portal.url) },
                            border = BorderStroke(1.dp, colors.headingAccent.copy(alpha = 0.45f)),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("sadak_portal_${portal.id}")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = portal.label,
                                tint = colors.headingAccent,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = portal.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.headingAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 1-Tap Helplines & Official Email
            Spacer(Modifier.height(10.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                category.helplines.forEach { helpline ->
                    OutlinedButton(
                        onClick = { onDialHelpline(helpline.dialNumber) },
                        border = BorderStroke(1.dp, colors.whatsappFg.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("sadak_call_${helpline.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Call,
                            contentDescription = helpline.label,
                            tint = colors.whatsappFg,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = helpline.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.whatsappFg,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (!category.officerEmail.isNullOrBlank() && !category.officerEmailLabel.isNullOrBlank()) {
                    OutlinedButton(
                        onClick = { onEmailOfficer(category.officerEmail) },
                        border = BorderStroke(1.dp, colors.cardBorder),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("sadak_email_${category.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Email,
                            contentDescription = category.officerEmailLabel,
                            tint = colors.headingAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = category.officerEmailLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.headingAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Printable Hindi Complaint Letter (A4 PDF) + Smart AI Shikayat
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onPrintHindiComplaint,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrightLimeGreen,
                        contentColor = DeepForestGreen
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .height(48.dp)
                        .testTag("sadak_print_letter_${category.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Print,
                        contentDescription = "Print Hindi Complaint Letter",
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Print Hindi Letter (A4)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onOpenAiShikayat,
                    border = BorderStroke(1.dp, colors.headingAccent.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(0.8f)
                        .height(48.dp)
                        .testTag("sadak_ai_shikayat_${category.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.SupportAgent,
                        contentDescription = "Smart Shikayat",
                        tint = colors.headingAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "AI शिकायत",
                        style = MaterialTheme.typography.labelMedium,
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

private fun iconForRoadCategory(id: String): ImageVector = when (id) {
    "national_highway" -> Icons.Filled.DirectionsCar
    "state_highway_zila" -> Icons.Filled.Route
    "gramin_sadak_pmgsy" -> Icons.Filled.AddRoad
    else -> Icons.Filled.LocationCity
}
