package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import com.example.util.ExternalIntentHelper
import com.example.util.QrBarcodeDecoder
import com.example.util.QrPayloadType
import com.example.util.ScannedQrPayload
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BiharQrScannerSheet(
    onDismiss: () -> Unit,
    onAskAiWithScannedContent: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    BackHandler(onBack = onDismiss)

    val context = LocalContext.current
    val colors = LocalTarapurColors.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var isScanning by remember { mutableStateOf(false) }
    var scannedPayload by remember { mutableStateOf<ScannedQrPayload?>(null) }
    var scanError by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        isScanning = true
        scanError = null
        scope.launch {
            val decoded = QrBarcodeDecoder.decodeFromImageUri(context, uri)
            isScanning = false
            decoded.onSuccess { raw ->
                scannedPayload = QrBarcodeDecoder.parsePayload(raw)
                scanError = null
            }.onFailure { err ->
                scanError = err.message ?: "Photo me QR code nahi mila."
            }
        }
    }

    fun launchLiveCodeScanner() {
        isScanning = true
        scanError = null
        try {
            val options = GmsBarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS)
                .enableAutoZoom()
                .build()
            val scanner = GmsBarcodeScanning.getClient(context, options)
            scanner.startScan()
                .addOnSuccessListener { barcode ->
                    isScanning = false
                    val raw = barcode.rawValue?.trim().orEmpty()
                    if (raw.isNotBlank()) {
                        scannedPayload = QrBarcodeDecoder.parsePayload(raw)
                        scanError = null
                    } else {
                        scanError = "QR code me koi readable link ya data nahi mila."
                    }
                }
                .addOnCanceledListener {
                    isScanning = false
                }
                .addOnFailureListener { err ->
                    isScanning = false
                    scanError = "Live camera scanner is device par ready nahi hai (${err.localizedMessage ?: "Play Services module"}). Neeche 'Poster / Photo se Scan Karein' use karein."
                }
        } catch (e: Throwable) {
            isScanning = false
            scanError = "Camera QR scanner shuru nahi ho paya. Kripya 'Poster / Photo se Scan Karein' try karein."
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.cardSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        modifier = Modifier.testTag("bihar_qr_scanner_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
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
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(DeepForestGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.QrCodeScanner,
                            contentDescription = "Bihar QR & Barcode Scanner",
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Bihar Document & Poster QR Scan",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.inkPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "RTPS प्रमाण-पत्र, बिहार भूमि, राशन या सरकारी पोस्टर QR स्कैन करें",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkSecondary
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("qr_sheet_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close QR Scanner",
                        tint = colors.inkSecondary
                    )
                }
            }

            // Primary Scanning Triggers (Zero dangerous permissions needed)
            Button(
                onClick = { launchLiveCodeScanner() },
                enabled = !isScanning,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryActionBg,
                    contentColor = colors.primaryActionFg
                ),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(vertical = 13.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("qr_live_scan_btn")
            ) {
                if (isScanning) {
                    CircularProgressIndicator(
                        color = colors.primaryActionFg,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Scanner khul raha hai...",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.QrCodeScanner,
                        contentDescription = "Start live camera QR scan",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Live Camera se QR / Barcode Scan Karein",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                enabled = !isScanning,
                border = BorderStroke(1.dp, colors.cardBorder),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("qr_photo_scan_btn")
            ) {
                Icon(
                    imageVector = Icons.Filled.PhotoLibrary,
                    contentDescription = "Scan QR from saved poster or photo",
                    tint = colors.headingAccent,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Poster / Document Photo se Scan Karein (Gallery)",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.Bold
                )
            }

            if (scanError != null) {
                Surface(
                    color = colors.warningBg,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.warningFg.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                        .testTag("qr_scan_error_box")
                ) {
                    Text(
                        text = scanError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.warningFg,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Scanned Result Preview Card
            val payload = scannedPayload
            if (payload != null) {
                val isOfficialGov = payload.type == QrPayloadType.OFFICIAL_BIHAR_GOV_URL
                Surface(
                    color = colors.subtleSurface,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.5.dp,
                            color = if (isOfficialGov) BrightLimeGreen else colors.cardBorder,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .testTag("qr_scan_result_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = if (isOfficialGov) colors.limeTintBg else colors.cardSurface,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.border(
                                1.dp,
                                if (isOfficialGov) colors.limeTintBorder else colors.cardBorder,
                                RoundedCornerShape(50)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isOfficialGov) {
                                    Icon(
                                        imageVector = Icons.Filled.Verified,
                                        contentDescription = "Verified Official Portal",
                                        tint = colors.limeTintFg,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                }
                                Text(
                                    text = payload.summaryLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isOfficialGov) colors.limeTintFg else colors.inkPrimary,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        if (!payload.hostDisplay.isNullOrBlank()) {
                            Text(
                                text = payload.hostDisplay,
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.headingAccent,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Text(
                            text = payload.rawValue,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkPrimary,
                            maxLines = 5,
                            overflow = TextOverflow.Ellipsis
                        )

                        // Primary Open Link button when a safe web/govt URL is detected
                        if (!payload.launchableUrl.isNullOrBlank()) {
                            Button(
                                onClick = {
                                    ExternalIntentHelper.openOfficialPortal(context, payload.launchableUrl)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DeepForestGreen,
                                    contentColor = BrightLimeGreen
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("qr_open_link_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.OpenInBrowser,
                                    contentDescription = "Open scanned link",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (isOfficialGov) "Official Portal Kholein (Open Link)" else "Link Kholein (Open URL)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (com.example.ui.security.tryCopyOrNotifyBlocked(context, onShowMessage)) {
                                        runCatching {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                            cm?.setPrimaryClip(ClipData.newPlainText("Scanned QR", payload.rawValue))
                                        }
                                        onShowMessage("Scanned data clipboard par copy ho gaya!")
                                    }
                                },
                                border = BorderStroke(1.dp, colors.cardBorder),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("qr_copy_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ContentCopy,
                                    contentDescription = "Copy scanned content",
                                    tint = colors.headingAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "Copy",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.headingAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    val query = "Is scanned Bihar document/QR ki jankari dein: ${payload.rawValue.take(180)}"
                                    onDismiss()
                                    onAskAiWithScannedContent(query)
                                },
                                border = BorderStroke(1.dp, colors.limeTintBorder),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("qr_ask_ai_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = "Ask AI about scanned QR",
                                    tint = colors.headingAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "AI से पूछें",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.headingAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            } else {
                Surface(
                    color = colors.subtleSurface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
                ) {
                    Text(
                        text = "Tip: RTPS Caste/Income/Residence Certificate, Bihar Bhumi Lagan Rasid, Ration Card ya Tarapur Block poster ke QR/Barcode ko scan karke seedha official link khol sakte hain.",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkSecondary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}
