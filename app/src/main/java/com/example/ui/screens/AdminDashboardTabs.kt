package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CivicComplaint
import com.example.data.HelpTask
import com.example.data.HelperApplication
import com.example.data.TarapurConstants
import com.example.data.UserProfile
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LocalTarapurColors
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

private fun formatTimestamp(ts: Timestamp?): String {
    if (ts == null) return "Just now"
    val formatter = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    return formatter.format(ts.toDate())
}

@Composable
internal fun AdminPendingTaskCard(
    task: HelpTask,
    isBusy: Boolean,
    onApprove: () -> Unit,
    onRejectDelete: () -> Unit
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.warningFg.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
            .testTag("admin_pending_task_${task.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(color = colors.warningBg, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = "PENDING APPROVAL",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.warningFg,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "₹${task.budgetInr}",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = task.title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.inkPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = task.description,
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary
            )

            Spacer(Modifier.height(10.dp))
            MetaInfoLine(Icons.Filled.LocationOn, "${TarapurConstants.compactAreaTitle(task.area)} • ${task.category}")
            Spacer(Modifier.height(4.dp))
            MetaInfoLine(Icons.Filled.Phone, "Poster: ${task.posterName} • +${task.whatsappNumber}")
            Spacer(Modifier.height(4.dp))
            MetaInfoLine(Icons.Filled.Schedule, "Posted: ${formatTimestamp(task.createdAt)} • By ${task.endDate}")

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onApprove,
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrightLimeGreen,
                        contentColor = DeepForestGreen
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_approve_task_${task.id}")
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Approve", fontWeight = FontWeight.ExtraBold)
                }

                OutlinedButton(
                    onClick = onRejectDelete,
                    enabled = !isBusy,
                    border = BorderStroke(1.dp, colors.errorFg.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_reject_task_${task.id}")
                ) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = colors.errorFg, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Reject & Delete", color = colors.errorFg, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
internal fun AdminLiveTaskCard(
    task: HelpTask,
    isBusy: Boolean,
    onDelete: () -> Unit
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(20.dp))
            .testTag("admin_live_task_${task.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(color = colors.successBg, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = "LIVE • ${task.category}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.successFg,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "₹${task.budgetInr}",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(task.title, style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(task.description, style = MaterialTheme.typography.bodySmall, color = colors.inkSecondary, maxLines = 3)
            Spacer(Modifier.height(8.dp))
            MetaInfoLine(Icons.Filled.LocationOn, TarapurConstants.compactAreaTitle(task.area))
            Spacer(Modifier.height(3.dp))
            MetaInfoLine(Icons.Filled.Phone, "${task.posterName} • +${task.whatsappNumber}")
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = onDelete,
                enabled = !isBusy,
                border = BorderStroke(1.dp, colors.errorFg.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("admin_delete_live_task_${task.id}")
            ) {
                Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = colors.errorFg, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Delete Live Task", color = colors.errorFg, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
internal fun AdminApplicationCard(
    application: HelperApplication,
    isBusy: Boolean,
    onDelete: () -> Unit
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(20.dp))
            .testTag("admin_application_${application.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(color = colors.limeTintBg, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = application.status,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.limeTintFg,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "Offered ₹${application.budgetInr}",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Task: ${application.taskTitle}",
                style = MaterialTheme.typography.titleSmall,
                color = colors.inkPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            MetaInfoLine(
                Icons.Filled.Phone,
                "Helper: ${application.helperName.ifBlank { "Tarapur Helper" }} • +${application.helperPhone}"
            )
            if (application.helperKycStatus != "UNVERIFIED" ||
                application.helperKycSummary.isNotBlank() ||
                application.helperDigiLockerStatus != TarapurConstants.VERIFY_NOT_STARTED ||
                application.helperAadhaarEsignStatus != TarapurConstants.VERIFY_NOT_STARTED
            ) {
                Spacer(Modifier.height(3.dp))
                Text(
                    text = buildString {
                        append("Helper KYC: ${application.helperKycStatus}")
                        if (application.helperKycSummary.isNotBlank()) append(" • ${application.helperKycSummary}")
                        if (application.helperVerificationMethod.isNotBlank()) append(" (${application.helperVerificationMethod})")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.SemiBold
                )
                if (application.helperDigiLockerStatus != TarapurConstants.VERIFY_NOT_STARTED ||
                    application.helperAadhaarEsignStatus != TarapurConstants.VERIFY_NOT_STARTED
                ) {
                    Text(
                        text = "DigiLocker: ${TarapurConstants.verificationStatusLabel(application.helperDigiLockerStatus)} • Aadhaar eSign: ${TarapurConstants.verificationStatusLabel(application.helperAadhaarEsignStatus)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Spacer(Modifier.height(3.dp))
            MetaInfoLine(Icons.Filled.LocationOn, TarapurConstants.compactAreaTitle(application.taskArea))
            Spacer(Modifier.height(3.dp))
            MetaInfoLine(Icons.Filled.Schedule, formatTimestamp(application.createdAt))
            Spacer(Modifier.height(8.dp))
            Surface(
                color = colors.subtleSurface,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "\"${application.helperMessage}\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkSecondary,
                    modifier = Modifier.padding(10.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onDelete,
                enabled = !isBusy,
                border = BorderStroke(1.dp, colors.errorFg.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("admin_delete_app_${application.id}")
            ) {
                Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = colors.errorFg, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Delete Application", color = colors.errorFg, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
internal fun AdminComplaintCard(
    complaint: CivicComplaint,
    isBusy: Boolean,
    onDelete: () -> Unit
) {
    val colors = LocalTarapurColors.current
    var expanded by remember { mutableStateOf(false) }

    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(20.dp))
            .testTag("admin_complaint_${complaint.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(color = colors.successBg, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = complaint.status,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.successFg,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = formatTimestamp(complaint.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkTertiary
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = complaint.title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.inkPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            MetaInfoLine(Icons.Filled.LocationOn, "Ward/Area: ${complaint.area}")
            Spacer(Modifier.height(3.dp))
            Text(
                text = "Target Officer: ${complaint.department}" +
                    (if (!complaint.officerEmail.isNullOrBlank()) " (${complaint.officerEmail})" else ""),
                style = MaterialTheme.typography.labelMedium,
                color = colors.headingAccent,
                fontWeight = FontWeight.SemiBold
            )
            if (complaint.citizenName.isNotBlank() || complaint.citizenMobile.isNotBlank()) {
                Spacer(Modifier.height(3.dp))
                MetaInfoLine(
                    Icons.Filled.Phone,
                    "Citizen: ${complaint.citizenName.ifBlank { "Resident" }}" +
                        (if (complaint.citizenMobile.isNotBlank()) " • +91 ${TarapurConstants.stripCountryCode91(complaint.citizenMobile)}" else "")
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = complaint.details,
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary,
                maxLines = if (expanded) 40 else 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.clickable { expanded = !expanded }
            )
            if (complaint.details.length > 140) {
                Text(
                    text = if (expanded) "Show less" else "Read full letter",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .clickable { expanded = !expanded }
                )
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onDelete,
                enabled = !isBusy,
                border = BorderStroke(1.dp, colors.errorFg.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            ) {
                Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = colors.errorFg, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Delete Record", color = colors.errorFg, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
internal fun AdminUserCard(
    user: UserProfile,
    isBusy: Boolean,
    onToggleVerify: () -> Unit,
    onToggleBlock: () -> Unit
) {
    val colors = LocalTarapurColors.current
    val isVerified = user.kycStatus == "VERIFIED"
    val isAdminAccount = user.email.equals(TarapurConstants.ADMIN_EMAIL, ignoreCase = true)

    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (user.blocked) colors.errorFg.copy(alpha = 0.5f) else colors.cardBorder,
                shape = RoundedCornerShape(20.dp)
            )
            .testTag("admin_user_${user.id.ifBlank { user.userId }}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user.displayName.ifBlank { "Tarapur Resident" },
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.inkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    if (user.email.isNotBlank()) {
                        Text(
                            text = user.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkSecondary
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                if (isVerified) {
                    Surface(color = colors.successBg, shape = RoundedCornerShape(50)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = colors.successFg, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Verified Helper", style = MaterialTheme.typography.labelSmall, color = colors.successFg, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Surface(color = colors.subtleSurface, shape = RoundedCornerShape(50)) {
                        Text(
                            text = user.kycStatus,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkSecondary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))
            MetaInfoLine(Icons.Filled.LocationOn, TarapurConstants.compactAreaTitle(user.preferredArea))
            if (user.whatsappNumber.isNotBlank()) {
                Spacer(Modifier.height(3.dp))
                MetaInfoLine(Icons.Filled.Phone, "+${user.whatsappNumber}")
            }
            val hasAnyKycDetails = !user.kycIdType.isNullOrBlank() ||
                !user.kycAadhaarLast4.isNullOrBlank() ||
                !user.kycPanNumber.isNullOrBlank() ||
                !user.kycVoterIdNumber.isNullOrBlank() ||
                !user.kycDigiLockerRef.isNullOrBlank() ||
                !user.kycAadhaarEsignRef.isNullOrBlank() ||
                user.digiLockerStatus != TarapurConstants.VERIFY_NOT_STARTED ||
                user.aadhaarEsignStatus != TarapurConstants.VERIFY_NOT_STARTED ||
                user.panDocUploaded ||
                user.aadhaarDocUploaded ||
                user.voterIdDocUploaded
            if (hasAnyKycDetails) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = colors.subtleSurface,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.limeTintBorder, RoundedCornerShape(12.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "Helper Complete KYC Record (Admin Only)",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.headingAccent,
                            fontWeight = FontWeight.ExtraBold
                        )
                        if (!user.kycFullName.isNullOrBlank()) {
                            Text(
                                text = "Legal Name: ${user.kycFullName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkPrimary
                            )
                        }
                        if (!user.kycPrimarySkill.isNullOrBlank()) {
                            Text(
                                text = "Work / Skill: ${user.kycPrimarySkill}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkPrimary
                            )
                        }
                        if (!user.kycFullAddress.isNullOrBlank()) {
                            Text(
                                text = "Address: ${user.kycFullAddress}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkSecondary
                            )
                        }
                        val aadhaar4 = user.kycAadhaarLast4?.takeIf { it.isNotBlank() }
                            ?: if (user.kycIdType == "Aadhaar Card") user.kycIdLast4 else null
                        if (!aadhaar4.isNullOrBlank()) {
                            Text(
                                text = "Aadhaar (Masked): XXXX-XXXX-$aadhaar4",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        if (!user.kycPanNumber.isNullOrBlank()) {
                            Text(
                                text = "PAN Card: ${user.kycPanNumber}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        if (!user.kycVoterIdNumber.isNullOrBlank()) {
                            Text(
                                text = "Voter ID (EPIC): ${user.kycVoterIdNumber}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        if (!user.kycVerificationMethod.isNullOrBlank()) {
                            Text(
                                text = "Verification Method: ${user.kycVerificationMethod}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.headingAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "DigiLocker: ${TarapurConstants.verificationStatusLabel(user.digiLockerStatus)} • Aadhaar eSign: ${TarapurConstants.verificationStatusLabel(user.aadhaarEsignStatus)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.headingAccent,
                            fontWeight = FontWeight.Bold
                        )
                        if (!user.kycDigiLockerRef.isNullOrBlank()) {
                            Text(
                                text = "DigiLocker Ref: ${user.kycDigiLockerRef}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkPrimary
                            )
                        }
                        if (!user.kycAadhaarEsignRef.isNullOrBlank()) {
                            Text(
                                text = "Aadhaar eSign Ref: ${user.kycAadhaarEsignRef}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkPrimary
                            )
                        }
                        val uploadedDocs = buildList {
                            if (user.panDocUploaded) add("PAN ✓")
                            if (user.aadhaarDocUploaded) add("Aadhaar ✓")
                            if (user.voterIdDocUploaded) add("Voter ID ✓")
                        }
                        Text(
                            text = if (uploadedDocs.isNotEmpty()) {
                                "Uploaded Docs: ${uploadedDocs.joinToString(" • ")}"
                            } else if (user.kycDocAttached) {
                                "ID / DigiLocker Proof Photo: Attached"
                            } else {
                                "ID Proof Photos: Not uploaded"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkSecondary
                        )
                    }
                }
            }
            if (user.blocked) {
                Spacer(Modifier.height(6.dp))
                Surface(color = colors.errorBg, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = "BLOCKED — Cannot post tasks or apply as helper",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.errorFg,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onToggleVerify,
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isVerified) colors.subtleSurface else BrightLimeGreen,
                        contentColor = if (isVerified) colors.inkPrimary else DeepForestGreen
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("admin_verify_user_${user.id.ifBlank { user.userId }}")
                ) {
                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (isVerified) "Unverify" else "Verify Helper",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (!isAdminAccount) {
                    OutlinedButton(
                        onClick = onToggleBlock,
                        enabled = !isBusy,
                        border = BorderStroke(
                            1.dp,
                            if (user.blocked) colors.successFg else colors.errorFg.copy(alpha = 0.55f)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag("admin_block_user_${user.id.ifBlank { user.userId }}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Block,
                            contentDescription = null,
                            tint = if (user.blocked) colors.successFg else colors.errorFg,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (user.blocked) "Unblock User" else "Block User",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (user.blocked) colors.successFg else colors.errorFg,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun AdminEmptyCard(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.subtleSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = colors.headingAccent, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = colors.inkSecondary)
        }
    }
}

@Composable
private fun MetaInfoLine(icon: ImageVector, text: String) {
    val colors = LocalTarapurColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = colors.headingAccent, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(5.dp))
        Text(text, style = MaterialTheme.typography.labelSmall, color = colors.inkSecondary)
    }
}
