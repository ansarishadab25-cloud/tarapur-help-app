package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.TarapurConstants
import com.example.data.UserProfile
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LocalTarapurColors
import com.example.util.ExternalIntentHelper

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun KycVerificationModal(
    profile: UserProfile?,
    fallbackName: String,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onRecordVerificationStep: (
        digiLockerStatus: String?,
        aadhaarEsignStatus: String?,
        digiLockerRef: String?,
        aadhaarEsignRef: String?,
        verificationMethod: String?,
        feedbackMessage: String?
    ) -> Unit,
    onSubmitKyc: (
        fullName: String,
        area: String,
        whatsappNumber: String,
        aadhaarLast4: String,
        panNumber: String,
        voterIdNumber: String,
        verificationMethod: String,
        digiLockerRef: String,
        aadhaarEsignRef: String,
        fullAddress: String,
        primarySkill: String,
        panDocUploaded: Boolean,
        aadhaarDocUploaded: Boolean,
        voterIdDocUploaded: Boolean,
        digiLockerStatus: String,
        aadhaarEsignStatus: String
    ) -> Unit
) {
    val context = LocalContext.current
    val colors = LocalTarapurColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var fullName by remember {
        mutableStateOf(profile?.kycFullName ?: profile?.displayName ?: fallbackName)
    }
    var selectedArea by remember {
        mutableStateOf(
            profile?.kycArea?.takeIf { it in TarapurConstants.AREAS }
                ?: profile?.preferredArea?.takeIf { it in TarapurConstants.AREAS }
                ?: TarapurConstants.AREAS.first()
        )
    }
    var whatsappNumber by remember {
        mutableStateOf((profile?.whatsappNumber ?: "").removePrefix("91"))
    }
    var fullAddress by remember { mutableStateOf(profile?.kycFullAddress ?: "") }
    var primarySkill by remember { mutableStateOf(profile?.kycPrimarySkill ?: "") }

    // Per-document entry: PAN Card, Aadhaar Card (Last 4 masked), Voter ID (EPIC)
    var panNumber by remember { mutableStateOf(profile?.kycPanNumber ?: "") }
    var aadhaarLast4 by remember {
        mutableStateOf(
            profile?.kycAadhaarLast4?.takeIf { it.isNotBlank() }
                ?: if (profile?.kycIdType == "Aadhaar Card") profile.kycIdLast4.orEmpty() else ""
        )
    }
    var voterIdNumber by remember { mutableStateOf(profile?.kycVoterIdNumber ?: "") }

    // Per-document photo upload previews & Firestore flags
    var panPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var aadhaarPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var voterIdPhotoUri by remember { mutableStateOf<Uri?>(null) }

    val panDocUploaded = panPhotoUri != null || (profile?.panDocUploaded == true)
    val aadhaarDocUploaded = aadhaarPhotoUri != null || (profile?.aadhaarDocUploaded == true)
    val voterIdDocUploaded = voterIdPhotoUri != null || (profile?.voterIdDocUploaded == true)

    // Zero-permission Android Photo Pickers per Google Play Policy
    val panPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) panPhotoUri = uri }

    val aadhaarPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) aadhaarPhotoUri = uri }

    val voterIdPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) voterIdPhotoUri = uri }

    // Verification Method & Firestore-persisted DigiLocker / Aadhaar eSign Step Statuses
    var verificationMethod by remember {
        mutableStateOf(
            profile?.kycVerificationMethod?.takeIf { it in TarapurConstants.KYC_VERIFICATION_METHODS }
                ?: "DigiLocker + Aadhaar eSign"
        )
    }
    var digiLockerStatus by remember {
        mutableStateOf(
            profile?.digiLockerStatus?.takeIf { it in TarapurConstants.VERIFICATION_STEP_STATUSES }
                ?: TarapurConstants.VERIFY_NOT_STARTED
        )
    }
    var aadhaarEsignStatus by remember {
        mutableStateOf(
            profile?.aadhaarEsignStatus?.takeIf { it in TarapurConstants.VERIFICATION_STEP_STATUSES }
                ?: TarapurConstants.VERIFY_NOT_STARTED
        )
    }
    var digiLockerRef by remember { mutableStateOf(profile?.kycDigiLockerRef ?: "") }
    var aadhaarEsignRef by remember { mutableStateOf(profile?.kycAadhaarEsignRef ?: "") }
    var eSignConsentChecked by remember {
        mutableStateOf(
            aadhaarEsignStatus == TarapurConstants.VERIFY_SUBMITTED ||
                aadhaarEsignStatus == TarapurConstants.VERIFY_VERIFIED ||
                !profile?.kycAadhaarEsignRef.isNullOrBlank()
        )
    }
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
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.limeTintBg)
                            .border(1.dp, colors.limeTintBorder, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VerifiedUser,
                            contentDescription = "Profile KYC",
                            tint = colors.limeTintFg,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Profile KYC & Authenticity",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.headingAccent,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "PAN • Aadhaar • Voter ID • DigiLocker • eSign",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkSecondary
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close KYC modal",
                        tint = colors.inkSecondary
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Trust & Privacy Info Card
            Surface(
                color = colors.subtleSurface,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.limeTintBorder, RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Security,
                        contentDescription = "Privacy & Verification",
                        tint = colors.headingAccent,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Task-based kaam me authenticity ke liye apna PAN, Aadhaar (sirf last 4 digits), aur Voter ID details darj/upload karein, aur DigiLocker / Aadhaar eSign verify karein. Verification status Firestore me surakshit save hota hai.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkPrimary
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Section 1: Basic Helper Details
            Text(
                text = "1. Basic Identity Details",
                style = MaterialTheme.typography.titleSmall,
                color = colors.headingAccent,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = fullName,
                onValueChange = {
                    if (it.length <= 80) fullName = it
                    validationError = null
                },
                label = { Text("Full Legal Name (ID ke anusar)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("kyc_full_name_input")
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = whatsappNumber,
                onValueChange = { input ->
                    whatsappNumber = input.filter { it.isDigit() }.take(12)
                    validationError = null
                },
                label = { Text("WhatsApp / Mobile Number") },
                prefix = { Text("+91 ", fontWeight = FontWeight.SemiBold, color = colors.headingAccent) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("kyc_whatsapp_input")
            )

            Spacer(Modifier.height(10.dp))

            WardDropdownField(
                selectedWard = selectedArea,
                onSelectWard = { selectedArea = it },
                label = "Tarapur Ward / Village (PIN 813221)",
                testTag = "kyc_ward_dropdown"
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = fullAddress,
                onValueChange = {
                    if (it.length <= 200) fullAddress = it
                    validationError = null
                },
                label = { Text("Full Local Address / Landmark") },
                placeholder = { Text("Mohalla, Gali, Near Landmark, Tarapur 813221") },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("kyc_address_input")
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = primarySkill,
                onValueChange = {
                    if (it.length <= 100) primarySkill = it
                    validationError = null
                },
                label = { Text("Kaam / Skill (Task Work Category)") },
                placeholder = { Text("e.g., Electrician, Plumber, Delivery, Driver, General Help") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("kyc_skill_input")
            )

            Spacer(Modifier.height(18.dp))

            // Section 2: Per-Document Entry & Upload (PAN Card, Aadhaar Card, Voter ID)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Badge,
                    contentDescription = null,
                    tint = colors.headingAccent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "2. Government IDs — Enter & Upload",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Text(
                text = "PAN Card, Aadhaar Card (last 4 masked) aur Voter ID me se kam se kam 1 ID zaroori hai. Zero-permission Photo Picker se har document ki photo attach kar sakte hain.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary
            )

            Spacer(Modifier.height(10.dp))

            // 2A. PAN Card
            KycDocumentUploadCard(
                title = "PAN Card",
                subtitle = "10-character Permanent Account Number",
                isUploaded = panDocUploaded,
                previewUri = panPhotoUri,
                uploadButtonLabel = if (panDocUploaded) "PAN Photo Uploaded ✓ (Tap to replace)" else "Upload PAN Card Photo",
                uploadButtonTestTag = "kyc_upload_pan_button",
                onPickDocument = {
                    panPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            ) {
                OutlinedTextField(
                    value = panNumber,
                    onValueChange = { input ->
                        panNumber = input.uppercase().filter { it.isLetterOrDigit() }.take(10)
                        validationError = null
                    },
                    label = { Text("PAN Card Number (10-char)") },
                    placeholder = { Text("e.g., ABCDE1234F") },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("kyc_pan_input")
                )
            }

            Spacer(Modifier.height(10.dp))

            // 2B. Aadhaar Card (Last 4 Digits Masked)
            KycDocumentUploadCard(
                title = "Aadhaar Card (Privacy-Safe Masked)",
                subtitle = "Suraksha ke liye sirf aakhiri 4 digits save hote hain",
                isUploaded = aadhaarDocUploaded,
                previewUri = aadhaarPhotoUri,
                uploadButtonLabel = if (aadhaarDocUploaded) "Aadhaar Photo Uploaded ✓ (Tap to replace)" else "Upload Masked Aadhaar Photo",
                uploadButtonTestTag = "kyc_upload_aadhaar_button",
                onPickDocument = {
                    aadhaarPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            ) {
                OutlinedTextField(
                    value = aadhaarLast4,
                    onValueChange = { input ->
                        aadhaarLast4 = input.filter { it.isDigit() }.take(4)
                        validationError = null
                    },
                    label = { Text("Aadhaar Card — Last 4 Digits") },
                    prefix = { Text("XXXX-XXXX-", fontWeight = FontWeight.SemiBold, color = colors.inkSecondary) },
                    placeholder = { Text("4829") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("kyc_aadhaar_last4_input")
                )
            }

            Spacer(Modifier.height(10.dp))

            // 2C. Voter ID (EPIC)
            KycDocumentUploadCard(
                title = "Voter ID (EPIC Card)",
                subtitle = "Election Commission Voter Photo Identity Card",
                isUploaded = voterIdDocUploaded,
                previewUri = voterIdPhotoUri,
                uploadButtonLabel = if (voterIdDocUploaded) "Voter ID Photo Uploaded ✓ (Tap to replace)" else "Upload Voter ID Photo",
                uploadButtonTestTag = "kyc_upload_voter_id_button",
                onPickDocument = {
                    voterIdPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            ) {
                OutlinedTextField(
                    value = voterIdNumber,
                    onValueChange = { input ->
                        voterIdNumber = input.uppercase().filter { it.isLetterOrDigit() || it == '/' || it == '-' }.take(20)
                        validationError = null
                    },
                    label = { Text("Voter ID / EPIC Number") },
                    placeholder = { Text("e.g., BR/14/164/012345 or ABC1234567") },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("kyc_voter_id_input")
                )
            }

            Spacer(Modifier.height(18.dp))

            // Section 3: DigiLocker & Aadhaar eSign Verification Flow (Persisted to Firestore)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Fingerprint,
                    contentDescription = null,
                    tint = colors.headingAccent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "3. DigiLocker & Aadhaar eSign Flow",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Text(
                text = "Official portals se apna verification flow complete karein. Har step ka status Firestore me live save hota hai.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary
            )

            Spacer(Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TarapurConstants.KYC_VERIFICATION_METHODS.forEach { method ->
                    val selected = verificationMethod == method
                    FilterChip(
                        selected = selected,
                        onClick = { verificationMethod = method },
                        label = { Text(method, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrightLimeGreen,
                            selectedLabelColor = DeepForestGreen,
                            containerColor = colors.subtleSurface,
                            labelColor = colors.inkPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = colors.cardBorder,
                            selectedBorderColor = BrightLimeGreen
                        ),
                        modifier = Modifier.testTag("kyc_method_${method.lowercase().replace(" ", "_")}")
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Step A: DigiLocker Verification Flow Card
            Surface(
                color = colors.subtleSurface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.limeTintBorder, RoundedCornerShape(16.dp))
                    .testTag("kyc_digilocker_flow_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Step A: DigiLocker Verification",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.headingAccent,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Issued PAN / Aadhaar / Voter ID verify karein",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkSecondary
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        VerificationStepBadge(status = digiLockerStatus)
                    }

                    OutlinedButton(
                        onClick = {
                            val nextMethod = when (verificationMethod) {
                                "Manual ID" -> "DigiLocker"
                                "Aadhaar eSign" -> "DigiLocker + Aadhaar eSign"
                                else -> verificationMethod
                            }
                            verificationMethod = nextMethod
                            val nextStatus = if (digiLockerStatus == TarapurConstants.VERIFY_NOT_STARTED) {
                                TarapurConstants.VERIFY_INITIATED
                            } else {
                                digiLockerStatus
                            }
                            digiLockerStatus = nextStatus
                            if (nextStatus != TarapurConstants.VERIFY_VERIFIED) {
                                onRecordVerificationStep(
                                    nextStatus,
                                    null,
                                    digiLockerRef.trim().ifBlank { null },
                                    null,
                                    nextMethod,
                                    "DigiLocker verification initiated! Wapas aakar Reference ID darj karein."
                                )
                            }
                            ExternalIntentHelper.openOfficialPortal(context, TarapurConstants.DIGILOCKER_PORTAL_URL)
                        },
                        border = BorderStroke(1.2.dp, colors.limeTintBorder),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("kyc_digilocker_portal_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.OpenInBrowser,
                            contentDescription = "Launch DigiLocker",
                            tint = colors.headingAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Launch DigiLocker (digilocker.gov.in)",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.headingAccent,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedTextField(
                        value = digiLockerRef,
                        onValueChange = {
                            if (it.length <= 100) digiLockerRef = it
                            if (it.trim().isNotEmpty() && digiLockerStatus != TarapurConstants.VERIFY_VERIFIED) {
                                digiLockerStatus = TarapurConstants.VERIFY_SUBMITTED
                            }
                            validationError = null
                        },
                        label = { Text("DigiLocker Issued Doc URI / Ref ID") },
                        placeholder = { Text("e.g., in.gov.uidai-ADHAR-xxxx / DigiLocker Ref") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("kyc_digilocker_ref_input")
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Step B: Aadhaar eSign Verification Flow Card
            Surface(
                color = colors.subtleSurface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.limeTintBorder, RoundedCornerShape(16.dp))
                    .testTag("kyc_aadhaar_esign_flow_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Step B: Aadhaar eSign Verification",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.headingAccent,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "UIDAI myAadhaar e-KYC aur C-DAC Aadhaar eSign",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkSecondary
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        VerificationStepBadge(status = aadhaarEsignStatus)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val nextMethod = when (verificationMethod) {
                                    "Manual ID" -> "Aadhaar eSign"
                                    "DigiLocker" -> "DigiLocker + Aadhaar eSign"
                                    else -> verificationMethod
                                }
                                verificationMethod = nextMethod
                                val nextStatus = if (aadhaarEsignStatus == TarapurConstants.VERIFY_NOT_STARTED) {
                                    TarapurConstants.VERIFY_INITIATED
                                } else {
                                    aadhaarEsignStatus
                                }
                                aadhaarEsignStatus = nextStatus
                                if (nextStatus != TarapurConstants.VERIFY_VERIFIED) {
                                    onRecordVerificationStep(
                                        null,
                                        nextStatus,
                                        null,
                                        aadhaarEsignRef.trim().ifBlank { null },
                                        nextMethod,
                                        "myAadhaar e-KYC initiated! Ref ID wapas aakar darj karein."
                                    )
                                }
                                ExternalIntentHelper.openOfficialPortal(context, TarapurConstants.UIDAI_MYAADHAAR_URL)
                            },
                            border = BorderStroke(1.2.dp, colors.limeTintBorder),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("kyc_uidai_myaadhaar_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Fingerprint,
                                contentDescription = "myAadhaar e-KYC",
                                tint = colors.headingAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "myAadhaar e-KYC",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.headingAccent,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                val nextMethod = when (verificationMethod) {
                                    "Manual ID" -> "Aadhaar eSign"
                                    "DigiLocker" -> "DigiLocker + Aadhaar eSign"
                                    else -> verificationMethod
                                }
                                verificationMethod = nextMethod
                                val nextStatus = if (aadhaarEsignStatus == TarapurConstants.VERIFY_NOT_STARTED) {
                                    TarapurConstants.VERIFY_INITIATED
                                } else {
                                    aadhaarEsignStatus
                                }
                                aadhaarEsignStatus = nextStatus
                                if (nextStatus != TarapurConstants.VERIFY_VERIFIED) {
                                    onRecordVerificationStep(
                                        null,
                                        nextStatus,
                                        null,
                                        aadhaarEsignRef.trim().ifBlank { null },
                                        nextMethod,
                                        "Aadhaar eSign initiated! Transaction ID wapas aakar darj karein."
                                    )
                                }
                                ExternalIntentHelper.openOfficialPortal(context, TarapurConstants.AADHAAR_ESIGN_PORTAL_URL)
                            },
                            border = BorderStroke(1.2.dp, colors.limeTintBorder),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("kyc_aadhaar_esign_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VerifiedUser,
                                contentDescription = "Aadhaar eSign",
                                tint = colors.headingAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Aadhaar eSign",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.headingAccent,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    OutlinedTextField(
                        value = aadhaarEsignRef,
                        onValueChange = {
                            if (it.length <= 100) aadhaarEsignRef = it
                            if (it.trim().isNotEmpty() && aadhaarEsignStatus != TarapurConstants.VERIFY_VERIFIED) {
                                aadhaarEsignStatus = TarapurConstants.VERIFY_SUBMITTED
                            }
                            validationError = null
                        },
                        label = { Text("Aadhaar eSign Transaction / VID Ref ID") },
                        placeholder = { Text("e.g., eSign Txn ID or UIDAI VID Ref") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("kyc_esign_ref_input")
                    )

                    // Self-declaration eSign consent checkbox
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.cardSurface)
                            .border(1.dp, colors.cardBorder, RoundedCornerShape(12.dp))
                            .clickable {
                                eSignConsentChecked = !eSignConsentChecked
                                if (eSignConsentChecked &&
                                    aadhaarEsignStatus == TarapurConstants.VERIFY_INITIATED
                                ) {
                                    aadhaarEsignStatus = TarapurConstants.VERIFY_SUBMITTED
                                }
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("kyc_esign_consent_checkbox"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = eSignConsentChecked,
                            onCheckedChange = { checked ->
                                eSignConsentChecked = checked
                                if (checked && aadhaarEsignStatus == TarapurConstants.VERIFY_INITIATED) {
                                    aadhaarEsignStatus = TarapurConstants.VERIFY_SUBMITTED
                                }
                            },
                            colors = CheckboxDefaults.colors(
                                checkedColor = colors.primaryActionBg,
                                checkmarkColor = colors.primaryActionFg
                            )
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Aadhaar eSign Self-Declaration: Main sweekar karta/karti hoon ki upar di gayi PAN, Aadhaar (last 4), aur Voter ID details sahi hain aur task-based kaam me authenticity verify karne ke liye upyog ki ja sakti hain.",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkPrimary
                        )
                    }
                }
            }

            if (validationError != null) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = validationError!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.errorFg,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(18.dp))

            Button(
                onClick = {
                    val cleanName = fullName.trim()
                    val cleanDigits = whatsappNumber.filter { it.isDigit() }
                    val cleanAadhaar = aadhaarLast4.filter { it.isDigit() }
                    val cleanPan = panNumber.trim().uppercase().replace(" ", "")
                    val cleanVoter = voterIdNumber.trim().uppercase().replace(" ", "")
                    val cleanDigiRef = digiLockerRef.trim()
                    val cleanEsignRef = aadhaarEsignRef.trim()

                    when {
                        cleanName.length < 2 -> {
                            validationError = "Kripya apna pura legal naam darj karein."
                        }
                        cleanDigits.length < 10 -> {
                            validationError = "Kripya sahi 10-digit WhatsApp / mobile number darj karein."
                        }
                        cleanAadhaar.isEmpty() && cleanPan.isEmpty() && cleanVoter.isEmpty() -> {
                            validationError = "Kam se kam 1 ID (PAN Card, Aadhaar last 4, ya Voter ID) darj karein."
                        }
                        cleanAadhaar.isNotEmpty() && cleanAadhaar.length != 4 -> {
                            validationError = "Aadhaar ke theek aakhiri 4 ank (digits) darj karein."
                        }
                        cleanPan.isNotEmpty() && !cleanPan.matches(Regex("^[A-Z]{5}[0-9]{4}[A-Z]$")) -> {
                            validationError = "PAN format galat hai — 10 akshar darj karein (jaise ABCDE1234F)."
                        }
                        cleanVoter.isNotEmpty() && !cleanVoter.matches(Regex("^[A-Z0-9/-]{6,20}$")) -> {
                            validationError = "Voter ID (EPIC) 6 se 20 akshar/ank ka hona chahiye."
                        }
                        else -> {
                            val resolvedDigiStatus = when {
                                digiLockerStatus == TarapurConstants.VERIFY_VERIFIED -> TarapurConstants.VERIFY_VERIFIED
                                cleanDigiRef.isNotEmpty() -> TarapurConstants.VERIFY_SUBMITTED
                                else -> digiLockerStatus
                            }
                            val resolvedEsignStatus = when {
                                aadhaarEsignStatus == TarapurConstants.VERIFY_VERIFIED -> TarapurConstants.VERIFY_VERIFIED
                                cleanEsignRef.isNotEmpty() || (eSignConsentChecked && aadhaarEsignStatus == TarapurConstants.VERIFY_INITIATED) ->
                                    TarapurConstants.VERIFY_SUBMITTED
                                else -> aadhaarEsignStatus
                            }
                            onSubmitKyc(
                                cleanName,
                                selectedArea,
                                cleanDigits,
                                cleanAadhaar,
                                cleanPan,
                                cleanVoter,
                                verificationMethod,
                                cleanDigiRef,
                                cleanEsignRef,
                                fullAddress.trim(),
                                primarySkill.trim(),
                                panDocUploaded,
                                aadhaarDocUploaded,
                                voterIdDocUploaded,
                                resolvedDigiStatus,
                                resolvedEsignStatus
                            )
                        }
                    }
                },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryActionBg,
                    contentColor = colors.primaryActionFg
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("kyc_submit_button")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = colors.primaryActionFg,
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Text(
                        text = "Save & Submit Profile KYC",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun KycDocumentUploadCard(
    title: String,
    subtitle: String,
    isUploaded: Boolean,
    previewUri: Uri?,
    uploadButtonLabel: String,
    uploadButtonTestTag: String,
    onPickDocument: () -> Unit,
    inputContent: @Composable () -> Unit
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = colors.subtleSurface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (isUploaded) colors.limeTintBorder else colors.cardBorder,
                RoundedCornerShape(16.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.inkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkSecondary
                    )
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    color = if (isUploaded) colors.successBg else colors.cardSurface,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = if (isUploaded) "Uploaded ✓" else "Optional",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isUploaded) colors.successFg else colors.inkSecondary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            inputContent()

            Surface(
                color = colors.cardSurface,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .border(
                        1.dp,
                        if (isUploaded) colors.limeTintBorder else colors.cardBorder,
                        RoundedCornerShape(12.dp)
                    )
                    .clickable(onClick = onPickDocument)
                    .testTag(uploadButtonTestTag)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (previewUri != null) {
                        AsyncImage(
                            model = previewUri,
                            contentDescription = "$title preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(Modifier.width(10.dp))
                    } else {
                        Icon(
                            imageVector = if (isUploaded) Icons.Filled.CheckCircle else Icons.Filled.AddPhotoAlternate,
                            contentDescription = uploadButtonLabel,
                            tint = if (isUploaded) colors.successFg else colors.headingAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        text = uploadButtonLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isUploaded) colors.successFg else colors.headingAccent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
internal fun VerificationStepBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalTarapurColors.current
    val (bg, fg) = when (status) {
        TarapurConstants.VERIFY_VERIFIED -> colors.successBg to colors.successFg
        TarapurConstants.VERIFY_SUBMITTED -> colors.limeTintBg to colors.limeTintFg
        TarapurConstants.VERIFY_INITIATED -> colors.warningBg to colors.warningFg
        else -> colors.cardSurface to colors.inkSecondary
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        modifier = modifier.border(1.dp, fg.copy(alpha = 0.25f), RoundedCornerShape(50))
    ) {
        Text(
            text = TarapurConstants.verificationStatusLabel(status),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
