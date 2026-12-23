package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.SupportUpiSettings
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import com.example.util.UpiSupportHelper

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SupportTarapurModal(
    settings: SupportUpiSettings,
    onDismiss: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val colors = LocalTarapurColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedAmountText by remember { mutableStateOf("21") }
    var copiedFeedback by remember { mutableStateOf(false) }
    var showThankYou by remember { mutableStateOf(false) }

    val activeUpiUri = remember(settings, selectedAmountText) {
        UpiSupportHelper.buildUpiPaymentUri(
            settings = settings,
            amountInr = selectedAmountText.takeIf { it.isNotBlank() }
        )
    }

    val customQrBitmap = remember(settings.customQrBase64) {
        UpiSupportHelper.decodeBase64ToBitmap(settings.customQrBase64)
    }

    val generatedQrBitmap = remember(activeUpiUri, customQrBitmap) {
        if (customQrBitmap != null) null else UpiSupportHelper.generateQrBitmap(activeUpiUri, 520)
    }

    val displayQrBitmap = customQrBitmap ?: generatedQrBitmap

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
            // Modal Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(DeepForestGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VolunteerActivism,
                            contentDescription = "Support Tarapur Help",
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Support Tarapur Help ❤️",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.headingAccent,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.testTag("support_modal_title")
                        )
                        Text(
                            text = "Apni Marzi Se • Direct UPI (Zero Fees)",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.inkSecondary
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("support_modal_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close support modal",
                        tint = colors.inkSecondary
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            if (showThankYou) {
                // Warm Heartfelt Thank-You Card
                Surface(
                    color = BrightLimeGreen,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("support_thank_you_card")
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(DeepForestGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = "Thank you",
                                tint = BrightLimeGreen,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "Dil Se Shukriya! ❤️",
                            style = MaterialTheme.typography.headlineSmall,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Aapke chhote se sahyog se Tarapur Help & Seva hamare Tarapur, Munger ke sabhi logon ke liye hamesha free aur live chalne me madad milegi. Aapka bahut-bahut dhanyavaad!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DeepForestGreen.copy(alpha = 0.88f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(18.dp))
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DeepForestGreen,
                                contentColor = BrightLimeGreen
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("support_thank_you_done_button")
                        ) {
                            Text("Wapas App Me Jayein", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
            } else {
                // Respectful Voluntary Note
                Surface(
                    color = colors.limeTintBg,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.limeTintBorder, RoundedCornerShape(16.dp))
                ) {
                    Text(
                        text = SupportUpiSettings.SUPPORT_VOLUNTARY_NOTE,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkPrimary,
                        modifier = Modifier.padding(14.dp)
                    )
                }

                Spacer(Modifier.height(14.dp))

                // Quick Optional Amount Chips: ₹11, ₹21, ₹51, ₹101 + Any Amount
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Amount Chunein (Optional)",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.inkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    if (selectedAmountText.isNotBlank()) {
                        TextButton(
                            onClick = { selectedAmountText = "" },
                            modifier = Modifier.testTag("support_clear_amount_button")
                        ) {
                            Text(
                                text = "Bina Amount QR",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.headingAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    UpiSupportHelper.QUICK_AMOUNTS.forEach { amt ->
                        val amtStr = amt.toString()
                        val selected = selectedAmountText == amtStr
                        FilterChip(
                            selected = selected,
                            onClick = { selectedAmountText = amtStr },
                            label = {
                                Text(
                                    text = "₹$amt",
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
                            ),
                            modifier = Modifier.testTag("support_amount_chip_$amt")
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = selectedAmountText,
                    onValueChange = { input ->
                        selectedAmountText = input.filter { it.isDigit() }.take(5)
                    },
                    label = { Text("Apni marzi ka amount (Optional)") },
                    placeholder = { Text("Khali chhodein ya koi bhi ₹ likhein") },
                    prefix = { Text("₹ ", fontWeight = FontWeight.Bold, color = colors.headingAccent) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("support_custom_amount_input")
                )

                Spacer(Modifier.height(16.dp))

                // Scannable UPI QR Code Card (Always clean white background for crisp scanning in Light & Dark Mode)
                Surface(
                    color = colors.subtleSurface,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.cardBorder, RoundedCornerShape(20.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.QrCode2,
                                contentDescription = "UPI QR Code",
                                tint = colors.headingAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (selectedAmountText.isBlank()) {
                                    "Scan & Pay Any Amount (PhonePe / GPay / Paytm)"
                                } else {
                                    "Scan QR to Support ₹$selectedAmountText"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.headingAccent,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(Modifier.height(12.dp))

                        if (displayQrBitmap != null) {
                            Box(
                                modifier = Modifier
                                    .size(210.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(PureWhite)
                                    .border(1.5.dp, Color(0xFFDDE5DE), RoundedCornerShape(18.dp))
                                    .padding(10.dp)
                                    .testTag("support_upi_qr_image"),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    bitmap = displayQrBitmap.asImageBitmap(),
                                    contentDescription = "Scannable UPI QR Code for ${settings.receiverName}",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(190.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        // Receiver Name
                        Text(
                            text = settings.receiverName.ifBlank { SupportUpiSettings.DEFAULT_RECEIVER_NAME },
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.inkPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("support_receiver_name")
                        )

                        Spacer(Modifier.height(6.dp))

                        // Copy UPI ID Row (9768886886@ptyes)
                        val copyUpi = settings.copyUpiId.ifBlank { SupportUpiSettings.DEFAULT_COPY_UPI_ID }
                        Surface(
                            color = colors.cardSurface,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, colors.cardBorder, RoundedCornerShape(12.dp))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "UPI ID",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.inkTertiary
                                    )
                                    Text(
                                        text = copyUpi,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.headingAccent,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.testTag("support_copy_upi_value")
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                OutlinedButton(
                                    onClick = {
                                        if (com.example.ui.security.tryCopyOrNotifyBlocked(context, onShowMessage)) {
                                            clipboardManager.setText(AnnotatedString(copyUpi))
                                            copiedFeedback = true
                                            Toast.makeText(context, "Copied!", Toast.LENGTH_SHORT).show()
                                            onShowMessage("UPI ID Copied! ($copyUpi)")
                                        }
                                    },
                                    border = BorderStroke(1.dp, colors.headingAccent.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .height(42.dp)
                                        .testTag("support_copy_upi_button")
                                ) {
                                    Icon(
                                        imageVector = if (copiedFeedback) Icons.Filled.Check else Icons.Filled.ContentCopy,
                                        contentDescription = "Copy UPI ID",
                                        tint = colors.headingAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = if (copiedFeedback) "Copied!" else "Copy UPI ID",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.headingAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Primary CTA: Pay via UPI App (PhonePe / GPay / Paytm)
                Button(
                    onClick = {
                        val launched = UpiSupportHelper.launchUpiApp(context, activeUpiUri)
                        if (!launched) {
                            Toast.makeText(
                                context,
                                "Is device par koi UPI app nahi mila — QR scan karein ya UPI ID copy karein.",
                                Toast.LENGTH_LONG
                            ).show()
                            onShowMessage("UPI app nahi mila — aap QR scan ya UPI ID copy kar sakte hain.")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrightLimeGreen,
                        contentColor = DeepForestGreen
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("support_pay_upi_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountBalanceWallet,
                        contentDescription = "Pay via UPI",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (selectedAmountText.isBlank()) {
                            "Pay via UPI App (PhonePe / GPay / Paytm)"
                        } else {
                            "Pay ₹$selectedAmountText via UPI App"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Optional "Maine Support Kiya ✓" Button
                OutlinedButton(
                    onClick = { showThankYou = true },
                    border = BorderStroke(1.dp, colors.successFg.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("support_done_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Maine Support Kiya",
                        tint = colors.successFg,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Maine Support Kiya ✓",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.successFg,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
