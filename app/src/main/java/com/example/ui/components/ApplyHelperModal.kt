package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import com.example.data.HelpTask
import com.example.data.TarapurConstants
import com.example.data.UserProfile
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import com.example.util.WhatsAppHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApplyHelperModal(
    task: HelpTask,
    userProfile: UserProfile? = null,
    defaultPhone: String = "",
    isSubmitting: Boolean,
    onOpenKycModal: () -> Unit = {},
    onDismiss: () -> Unit,
    onSubmitApplication: (offeredChargeInr: Int, message: String, phone: String) -> Unit
) {
    val context = LocalContext.current
    val colors = LocalTarapurColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isBloodHelp = task.category == TarapurConstants.CATEGORY_URGENT_BLOOD
    var offeredCharge by remember(task.id) { mutableStateOf(if (isBloodHelp) "0" else task.budgetInr.toString()) }
    var helperMessage by remember(task.id) {
        mutableStateOf(
            if (isBloodHelp) {
                "Namaste! Main ${task.bloodGroup.ifBlank { "blood" }} donor hoon aur ${task.hospitalName.ifBlank { task.area }} me voluntary madad ke liye aa sakta hoon."
            } else {
                "Namaste! I am nearby in ${task.area} and can help with this task."
            }
        )
    }
    var helperPhone by remember { mutableStateOf(TarapurConstants.stripCountryCode91(defaultPhone)) }
    var validationError by remember { mutableStateOf<String?>(null) }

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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isBloodHelp) "Volunteer as Blood Donor" else "Apply as Helper",
                    style = MaterialTheme.typography.headlineSmall,
                    color = if (isBloodHelp) Color(0xFFC62828) else colors.headingAccent
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close modal",
                        tint = colors.inkSecondary
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Task Summary Pill Card
            Surface(
                color = if (isBloodHelp) Color(0xFFFFF1F1) else colors.limeTintBg,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (isBloodHelp) Color(0xFFD32F2F).copy(alpha = 0.5f) else colors.limeTintBorder,
                        RoundedCornerShape(16.dp)
                    )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isBloodHelp && task.bloodGroup.isNotBlank()) {
                                "${task.category} • ${task.bloodGroup}"
                            } else {
                                task.category
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isBloodHelp) Color(0xFFB71C1C) else colors.limeTintFg,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isBloodHelp) "₹0 Free" else "₹${task.budgetInr}",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isBloodHelp) PureWhite else DeepForestGreen,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isBloodHelp) Color(0xFFC62828) else BrightLimeGreen)
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (isBloodHelp) Color(0xFF1A1A1A) else colors.inkPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = "Area",
                            tint = if (isBloodHelp) Color(0xFFC62828) else colors.headingAccent,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (isBloodHelp && task.hospitalName.isNotBlank()) {
                                "${task.hospitalName} • ${task.area}"
                            } else {
                                "${task.area} • Posted by ${task.posterName}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isBloodHelp) Color(0xFF4A4A4A) else colors.inkSecondary
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Helper KYC Status & Quick Update Strip (Shared safely with Task Poster & Admin)
            val kycStatus = userProfile?.kycStatus ?: "UNVERIFIED"
            val maskedSummary = TarapurConstants.buildMaskedKycSummary(userProfile)
            Surface(
                color = when (kycStatus) {
                    "VERIFIED" -> colors.successBg
                    "SUBMITTED" -> colors.limeTintBg
                    else -> colors.warningBg
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        when (kycStatus) {
                            "VERIFIED" -> colors.successFg.copy(alpha = 0.45f)
                            "SUBMITTED" -> colors.limeTintBorder
                            else -> colors.warningFg.copy(alpha = 0.45f)
                        },
                        RoundedCornerShape(14.dp)
                    )
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.VerifiedUser,
                                contentDescription = "Helper KYC Status",
                                tint = when (kycStatus) {
                                    "VERIFIED" -> colors.successFg
                                    "SUBMITTED" -> colors.limeTintFg
                                    else -> colors.warningFg
                                },
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = when (kycStatus) {
                                    "VERIFIED" -> "KYC Verified Helper"
                                    "SUBMITTED" -> "Helper KYC Submitted"
                                    else -> "Helper KYC Pending"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = when (kycStatus) {
                                    "VERIFIED" -> colors.successFg
                                    "SUBMITTED" -> colors.limeTintFg
                                    else -> colors.warningFg
                                },
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (maskedSummary.isNotBlank()) {
                                "$maskedSummary" +
                                    (userProfile?.kycVerificationMethod?.takeIf { it.isNotBlank() }?.let { " • $it" } ?: "")
                            } else {
                                "PAN, Aadhaar, Voter ID aur DigiLocker / Aadhaar eSign verify karein taaki Task Poster ko aap par bharosa ho."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkPrimary
                        )
                        val digiStatus = userProfile?.digiLockerStatus ?: TarapurConstants.VERIFY_NOT_STARTED
                        val eSignStatus = userProfile?.aadhaarEsignStatus ?: TarapurConstants.VERIFY_NOT_STARTED
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "DigiLocker: ${TarapurConstants.verificationStatusLabel(digiStatus)} • Aadhaar eSign: ${TarapurConstants.verificationStatusLabel(eSignStatus)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.headingAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = onOpenKycModal,
                        border = BorderStroke(1.dp, colors.headingAccent),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("apply_modal_update_kyc_button")
                    ) {
                        Text(
                            text = if (kycStatus == "UNVERIFIED") "Add KYC" else "Update KYC",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.headingAccent,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            if (!isBloodHelp) {
                OutlinedTextField(
                    value = offeredCharge,
                    onValueChange = { input ->
                        offeredCharge = input.filter { it.isDigit() }.take(6)
                        validationError = null
                    },
                    label = { Text("Your Offered Charge (₹)") },
                    prefix = { Text("₹ ", fontWeight = FontWeight.Bold, color = colors.headingAccent) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("apply_charge_input")
                )

                Spacer(Modifier.height(12.dp))
            }

            OutlinedTextField(
                value = helperMessage,
                onValueChange = {
                    if (it.length <= 400) helperMessage = it
                    validationError = null
                },
                label = { Text("Your Message / Availability") },
                minLines = 3,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("apply_message_input")
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = helperPhone,
                onValueChange = { input ->
                    helperPhone = input.filter { it.isDigit() }.take(12)
                    validationError = null
                },
                label = { Text("Your WhatsApp / Mobile Number") },
                prefix = { Text("+91 ", fontWeight = FontWeight.SemiBold, color = colors.headingAccent) },
                placeholder = { Text("10-digit mobile number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("apply_phone_input")
            )

            if (validationError != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = validationError!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.errorFg
                )
            }

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        WhatsAppHelper.openWhatsAppChat(
                            context = context,
                            rawPhoneNumber = task.whatsappNumber,
                            taskTitle = task.title,
                            area = task.area
                        )
                    },
                    border = BorderStroke(1.dp, colors.whatsappFg.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("apply_modal_whatsapp_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Chat,
                        contentDescription = "WhatsApp",
                        tint = colors.whatsappFg,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("WhatsApp", color = colors.whatsappFg, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        val charge = if (isBloodHelp) 0 else (offeredCharge.toIntOrNull() ?: 0)
                        val msg = helperMessage.trim()
                        val digits = helperPhone.filter { it.isDigit() }
                        when {
                            !isBloodHelp && charge !in 50..100000 -> validationError = "Enter an offered charge between ₹50 and ₹1,00,000."
                            msg.length < 3 -> validationError = "Please write a short message."
                            digits.length < 10 -> validationError = "Enter a valid 10-digit phone number."
                            else -> onSubmitApplication(charge, msg, digits)
                        }
                    },
                    enabled = !isSubmitting,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isBloodHelp) Color(0xFFC62828) else colors.primaryActionBg,
                        contentColor = if (isBloodHelp) PureWhite else colors.primaryActionFg
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("apply_submit_button")
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = if (isBloodHelp) PureWhite else colors.primaryActionFg,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = if (isBloodHelp) "Offer Free Help" else "Submit Offer",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
