package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SupportUpiSettings
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import com.example.util.UpiSupportHelper

@Composable
internal fun AdminSupportSettingsCard(
    currentSettings: SupportUpiSettings,
    isBusy: Boolean,
    onSaveSettings: (SupportUpiSettings) -> Unit
) {
    val context = LocalContext.current
    val colors = LocalTarapurColors.current

    var enabled by remember { mutableStateOf(currentSettings.enabled) }
    var deepLinkUpiId by remember { mutableStateOf(currentSettings.deepLinkUpiId) }
    var copyUpiId by remember { mutableStateOf(currentSettings.copyUpiId) }
    var receiverName by remember { mutableStateOf(currentSettings.receiverName) }
    var customQrBase64 by remember { mutableStateOf(currentSettings.customQrBase64) }
    var localError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(currentSettings) {
        enabled = currentSettings.enabled
        deepLinkUpiId = currentSettings.deepLinkUpiId
        copyUpiId = currentSettings.copyUpiId
        receiverName = currentSettings.receiverName
        customQrBase64 = currentSettings.customQrBase64
    }

    // Zero-permission Android Photo Picker (Google Play Policy compliant)
    val qrPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val encoded = UpiSupportHelper.encodeQrUriToBase64(context, uri)
            if (encoded != null) {
                customQrBase64 = encoded
                localError = null
            } else {
                localError = "QR image process nahi ho payi. Kripya koi dusri clear QR photo chunein."
            }
        }
    }

    val previewCustomBitmap = remember(customQrBase64) {
        UpiSupportHelper.decodeBase64ToBitmap(customQrBase64)
    }

    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(22.dp))
            .testTag("admin_support_upi_settings_card")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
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
                            .clip(RoundedCornerShape(12.dp))
                            .background(DeepForestGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VolunteerActivism,
                            contentDescription = "Support UPI Settings",
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Support UPI Settings",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.inkPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = if (enabled) "Visible in Profile & App Footer" else "Hidden across app",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkSecondary
                        )
                    }
                }

                Switch(
                    checked = enabled,
                    onCheckedChange = { enabled = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = DeepForestGreen,
                        checkedTrackColor = BrightLimeGreen,
                        checkedBorderColor = BrightLimeGreen
                    ),
                    modifier = Modifier.testTag("admin_support_toggle_switch")
                )
            }

            Spacer(Modifier.height(14.dp))

            OutlinedTextField(
                value = deepLinkUpiId,
                onValueChange = { if (it.length <= 120) deepLinkUpiId = it; localError = null },
                label = { Text("UPI ID (Pay Button & Auto-QR)") },
                placeholder = { Text(SupportUpiSettings.DEFAULT_DEEP_LINK_UPI_ID) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_support_deeplink_upi_input")
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = copyUpiId,
                onValueChange = { if (it.length <= 120) copyUpiId = it; localError = null },
                label = { Text("Copy UPI ID (Displayed for Copy)") },
                placeholder = { Text(SupportUpiSettings.DEFAULT_COPY_UPI_ID) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_support_copy_upi_input")
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = receiverName,
                onValueChange = { if (it.length <= 100) receiverName = it; localError = null },
                label = { Text("Receiver Name") },
                placeholder = { Text(SupportUpiSettings.DEFAULT_RECEIVER_NAME) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_support_receiver_name_input")
            )

            Spacer(Modifier.height(14.dp))

            // Optional Custom QR Image Upload via Photo Picker
            Surface(
                color = colors.subtleSurface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.cardBorder, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.QrCode2,
                            contentDescription = "QR Image",
                            tint = colors.headingAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (previewCustomBitmap != null) {
                                "Custom QR Image Uploaded"
                            } else {
                                "Auto-Generated Scannable UPI QR Active"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.headingAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Agar aap apna custom BharatPe / Paytm / PhonePe QR image dikhana chahte hain, to yahan upload kar sakte hain. Khali rakhne par auto-generated QR chalega.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkSecondary
                    )

                    if (previewCustomBitmap != null) {
                        Spacer(Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .size(150.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(PureWhite)
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                bitmap = previewCustomBitmap.asImageBitmap(),
                                contentDescription = "Uploaded Custom QR Preview",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(134.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                qrPhotoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            border = BorderStroke(1.dp, colors.headingAccent.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("admin_support_upload_qr_button")
                        ) {
                            Icon(Icons.Filled.Upload, contentDescription = null, tint = colors.headingAccent, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (previewCustomBitmap != null) "Change QR" else "Upload Custom QR",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.headingAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (customQrBase64.isNotBlank()) {
                            OutlinedButton(
                                onClick = { customQrBase64 = "" },
                                border = BorderStroke(1.dp, colors.errorFg.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(46.dp)
                                    .testTag("admin_support_remove_qr_button")
                            ) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = "Use Auto QR", tint = colors.errorFg, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Auto QR", style = MaterialTheme.typography.labelMedium, color = colors.errorFg, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            if (localError != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = localError!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.errorFg,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    val upiRegex = Regex("^[a-zA-Z0-9._-]+@[a-zA-Z0-9.-]+$")
                    when {
                        !upiRegex.matches(deepLinkUpiId.trim()) ->
                            localError = "Sahi Pay UPI ID likhein (jaise BHARATPE.0104652875@indus)."
                        !upiRegex.matches(copyUpiId.trim()) ->
                            localError = "Sahi Copy UPI ID likhein (jaise 9768886886@ptyes)."
                        receiverName.trim().length < 2 ->
                            localError = "Receiver Name likhna zaroori hai."
                        else -> {
                            localError = null
                            onSaveSettings(
                                SupportUpiSettings(
                                    enabled = enabled,
                                    deepLinkUpiId = deepLinkUpiId.trim(),
                                    copyUpiId = copyUpiId.trim(),
                                    receiverName = receiverName.trim(),
                                    customQrBase64 = customQrBase64
                                )
                            )
                        }
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrightLimeGreen,
                    contentColor = DeepForestGreen
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("admin_support_save_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(Modifier.size(20.dp), color = DeepForestGreen, strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Save Support UPI Settings", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}
