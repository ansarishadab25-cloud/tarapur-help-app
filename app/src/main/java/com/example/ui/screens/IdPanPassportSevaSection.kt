package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.data.IdPanPassportData
import com.example.data.IdPanPassportServiceItem
import com.example.data.ShikayatTarget
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import com.example.util.ExternalIntentHelper

@Composable
fun IdPanPassportSevaSection(
    onOpenShikayat: (ShikayatTarget) -> Unit = {}
) {
    val context = LocalContext.current
    val colors = LocalTarapurColors.current
    var activeHelpService by remember { mutableStateOf<IdPanPassportServiceItem?>(null) }

    val selectedService = activeHelpService
    if (selectedService != null) {
        IdPanPassportHelpAlertDialog(
            service = selectedService,
            prefilledTarget = IdPanPassportData.buildHelpGrievanceTarget(selectedService),
            onDismiss = { activeHelpService = null },
            onVisitUri = { url -> openUriWithIntent(context, url) },
            onDialHelpline = { phone -> dialHelplineWithIntent(context, phone) },
            onSendGrievanceEmail = { email, subject, body ->
                ExternalIntentHelper.sendShikayatEmail(
                    context = context,
                    recipientEmail = email,
                    subject = subject,
                    body = body
                )
            },
            onOpenFullAiShikayat = { customTarget ->
                activeHelpService = null
                onOpenShikayat(customTarget)
            }
        )
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.testTag("id_pan_passport_section")
    ) {
        // Hero Banner Material Card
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
                            imageVector = Icons.Filled.Badge,
                            contentDescription = "ID, PAN and Passport Services",
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "पहचान पत्र, पैन और पासपोर्ट सेवा",
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Voter ID • Aadhaar • PAN • Passport • CPGRAMS",
                            style = MaterialTheme.typography.labelMedium,
                            color = DeepForestGreen.copy(alpha = 0.85f),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "आधिकारिक पोर्टल खोलने के लिए 'Visit Portal' दबाएं या प्री-फिल्ड शिकायत ईमेल, विषय व हेल्पलाइन नंबर के लिए 'Get Help' पर टैप करें।",
                    style = MaterialTheme.typography.bodySmall,
                    color = DeepForestGreen.copy(alpha = 0.92f)
                )
            }
        }

        // Vertical List of 4 Official Material Cards: Voter ID, Aadhaar, PAN, Passport
        IdPanPassportData.SERVICES.forEach { service ->
            IdServiceOfficialCard(
                service = service,
                icon = iconForIdService(service.id),
                onVisitUri = { url -> openUriWithIntent(context, url) },
                onDialHelpline = { phone -> dialHelplineWithIntent(context, phone) },
                onGetHelp = { activeHelpService = service }
            )
        }

        // Central Escalation Material Card: CPGRAMS
        Card(
            colors = CardDefaults.cardColors(containerColor = DeepForestGreen),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, colors.headerBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("cpgrams_central_escalation_card")
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(BrightLimeGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccountBalance,
                            contentDescription = "CPGRAMS Central Grievance",
                            tint = DeepForestGreen,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "केंद्रीय शिकायत पोर्टल (CPGRAMS)",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Central Ministries • Aadhaar / PAN / Passport / Bank / Post Office",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrightLimeGreen
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "यदि केंद्रीय विभाग (पैन, पासपोर्ट, आधार, बैंक, रेलवे या पोस्ट ऑफिस) में शिकायत का समाधान न हो तो भारत सरकार के CPGRAMS पोर्टल पर सीधी शिकायत दर्ज करें।",
                    style = MaterialTheme.typography.bodySmall,
                    color = PureWhite.copy(alpha = 0.88f)
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { openUriWithIntent(context, IdPanPassportData.CPGRAMS_URL) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrightLimeGreen,
                        contentColor = DeepForestGreen
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("open_cpgrams_portal_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = "Visit CPGRAMS Portal",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Visit Portal (CPGRAMS)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IdServiceOfficialCard(
    service: IdPanPassportServiceItem,
    icon: ImageVector,
    onVisitUri: (String) -> Unit,
    onDialHelpline: (String) -> Unit,
    onGetHelp: () -> Unit
) {
    val colors = LocalTarapurColors.current
    val primaryLink = service.portalLinks.firstOrNull { it.isPrimary } ?: service.portalLinks.first()
    val extraLinks = service.portalLinks.filter { it.id != primaryLink.id }

    Card(
        colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, colors.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("id_service_card_${service.id}")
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
                        imageVector = icon,
                        contentDescription = service.titleHindi,
                        tint = BrightLimeGreen,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = service.titleHindi,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = service.titleEnglish,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkSecondary
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Surface(
                color = colors.limeTintBg,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.border(1.dp, colors.limeTintBorder, RoundedCornerShape(8.dp))
            ) {
                Text(
                    text = service.badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.limeTintFg,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = service.description,
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkPrimary
            )

            Spacer(Modifier.height(14.dp))

            // Primary Action Row: "Visit Portal" (URI Intent) + "Get Help" (Pre-filled Grievance AlertDialog)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onVisitUri(primaryLink.url) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryActionBg,
                        contentColor = colors.primaryActionFg
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("id_visit_portal_${service.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = "Visit Portal",
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Visit Portal",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = onGetHelp,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrightLimeGreen,
                        contentColor = DeepForestGreen
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("id_get_help_${service.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.SupportAgent,
                        contentDescription = "Get Help",
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Get Help",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Secondary Official Portal Links (e.g., Voter List Name Search, Physical/Correction UTIITSL)
            extraLinks.forEach { link ->
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { onVisitUri(link.url) },
                    border = BorderStroke(1.dp, colors.headingAccent.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("id_portal_${link.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = link.label,
                        tint = colors.headingAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = link.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Official Grievance Portal + 1-Tap Helplines
            Spacer(Modifier.height(10.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!service.grievanceUrl.isNullOrBlank()) {
                    OutlinedButton(
                        onClick = { onVisitUri(service.grievanceUrl) },
                        border = BorderStroke(1.dp, colors.warningFg.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("id_grievance_${service.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ReportProblem,
                            contentDescription = service.grievanceLabel,
                            tint = colors.warningFg,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = service.grievanceLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.warningFg,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                service.helplines.forEach { helpline ->
                    OutlinedButton(
                        onClick = { onDialHelpline(helpline.dialNumber) },
                        border = BorderStroke(1.dp, colors.cardBorder),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("id_helpline_${helpline.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Call,
                            contentDescription = helpline.label,
                            tint = colors.headingAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = helpline.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.headingAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Helpful Document & Process Tips
            if (service.keyTips.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    color = colors.subtleSurface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        service.keyTips.forEach { tip ->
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
                                    text = tip,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IdPanPassportHelpAlertDialog(
    service: IdPanPassportServiceItem,
    prefilledTarget: ShikayatTarget,
    onDismiss: () -> Unit,
    onVisitUri: (String) -> Unit,
    onDialHelpline: (String) -> Unit,
    onSendGrievanceEmail: (email: String, subject: String, body: String) -> Unit,
    onOpenFullAiShikayat: (ShikayatTarget) -> Unit
) {
    val colors = LocalTarapurColors.current

    var grievanceEmail by remember(service.id) { mutableStateOf(prefilledTarget.officerEmail) }
    var grievanceSubject by remember(service.id) { mutableStateOf(prefilledTarget.hindiSubject) }
    var grievanceDetails by remember(service.id) { mutableStateOf(prefilledTarget.defaultProblemDetails) }
    val primaryHelpline = service.helplines.firstOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.cardSurface,
        titleContentColor = colors.headingAccent,
        textContentColor = colors.inkPrimary,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.testTag("id_help_alert_dialog_${service.id}"),
        icon = {
            Icon(
                imageVector = Icons.Filled.SupportAgent,
                contentDescription = "Get Help",
                tint = colors.headingAccent,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Column {
                Text(
                    text = "${service.titleHindi} — सहायता",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = prefilledTarget.departmentName,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkSecondary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Pre-filled Grievance Officer & Office Contact Details
                Surface(
                    color = colors.subtleSurface,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.cardBorder, RoundedCornerShape(12.dp))
                        .testTag("dialog_grievance_office_${service.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = prefilledTarget.officerDesignationHindi,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.headingAccent,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = prefilledTarget.officeAddressHindi,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkSecondary
                        )
                    }
                }

                // Pre-filled Helpline Number(s)
                if (service.helplines.isNotEmpty()) {
                    Surface(
                        color = colors.limeTintBg,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, colors.limeTintBorder, RoundedCornerShape(12.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "आधिकारिक हेल्पलाइन (1-Tap Call):",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.limeTintFg,
                                fontWeight = FontWeight.ExtraBold
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                service.helplines.forEach { helpline ->
                                    Button(
                                        onClick = { onDialHelpline(helpline.dialNumber) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = colors.primaryActionBg,
                                            contentColor = colors.primaryActionFg
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("dialog_dial_${helpline.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Call,
                                            contentDescription = helpline.label,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = helpline.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Pre-filled Grievance Email
                OutlinedTextField(
                    value = grievanceEmail,
                    onValueChange = { grievanceEmail = it },
                    label = { Text("Grievance Email") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_grievance_email_input")
                )

                // Pre-filled Subject
                OutlinedTextField(
                    value = grievanceSubject,
                    onValueChange = { grievanceSubject = it },
                    label = { Text("Subject (ईमेल विषय)") },
                    minLines = 1,
                    maxLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_grievance_subject_input")
                )

                // Pre-filled Grievance Details
                OutlinedTextField(
                    value = grievanceDetails,
                    onValueChange = { grievanceDetails = it },
                    label = { Text("शिकायत विवरण (एडिट करें)") },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_grievance_body_input")
                )

                // Quick Links inside Dialog: Official Grievance Portal & AI Letter Modal
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!service.grievanceUrl.isNullOrBlank()) {
                        OutlinedButton(
                            onClick = { onVisitUri(service.grievanceUrl) },
                            border = BorderStroke(1.dp, colors.warningFg.copy(alpha = 0.55f)),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("dialog_official_grievance_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = service.grievanceLabel,
                                tint = colors.warningFg,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Grievance Portal",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.warningFg,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            onOpenFullAiShikayat(
                                prefilledTarget.copy(
                                    officerEmail = grievanceEmail.trim().ifBlank { prefilledTarget.officerEmail },
                                    hindiSubject = grievanceSubject.trim().ifBlank { prefilledTarget.hindiSubject },
                                    defaultProblemDetails = grievanceDetails.trim().ifBlank { prefilledTarget.defaultProblemDetails }
                                )
                            )
                        },
                        border = BorderStroke(1.dp, colors.headingAccent.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("dialog_ai_letter_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = "AI Hindi Letter",
                            tint = colors.headingAccent,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "AI पत्र व Save",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.headingAccent,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val helplineNote = primaryHelpline?.let { "\n\nसंदर्भ हेल्पलाइन: ${it.label}" }.orEmpty()
                    onSendGrievanceEmail(
                        grievanceEmail.trim(),
                        grievanceSubject.trim(),
                        "${grievanceDetails.trim()}$helplineNote\n\nस्थान: तारापुर, मुंगेर, बिहार - 813221"
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrightLimeGreen,
                    contentColor = DeepForestGreen
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("dialog_send_email_btn")
            ) {
                Icon(
                    imageVector = Icons.Filled.Email,
                    contentDescription = "Send Email",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Send Email",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("dialog_close_btn")
            ) {
                Text(
                    text = "Close",
                    color = colors.inkSecondary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}

private fun openUriWithIntent(context: Context, url: String) {
    val cleanUrl = url.trim()
    if (cleanUrl.isBlank()) return
    val uriIntent = Intent(Intent.ACTION_VIEW, Uri.parse(cleanUrl)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(uriIntent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(
            context,
            "No browser available to open $cleanUrl",
            Toast.LENGTH_SHORT
        ).show()
    }
}

private fun dialHelplineWithIntent(context: Context, rawPhone: String) {
    val cleaned = rawPhone.filter { it.isDigit() || it == '+' }
    if (cleaned.isBlank()) return
    val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleaned")).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(dialIntent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(
            context,
            "Unable to open dialer for $cleaned",
            Toast.LENGTH_SHORT
        ).show()
    }
}

private fun iconForIdService(id: String): ImageVector = when (id) {
    "voter_id" -> Icons.Filled.HowToVote
    "aadhaar_card" -> Icons.Filled.Fingerprint
    "pan_card" -> Icons.Filled.CreditCard
    "passport_seva" -> Icons.Filled.FlightTakeoff
    else -> Icons.Filled.Badge
}
