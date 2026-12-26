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
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.runtime.LaunchedEffect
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
        mutableStateOf(TarapurConstants.stripCountryCode91(profile?.whatsappNumber))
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

    // Per-document local photo picker previews (never uploaded to server — privacy-safe local check only)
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
                ?: "Manual ID"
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
    var showEsignSheet by remember { mutableStateOf(false) }
    var showOptionalDigitalFlow by remember {
        mutableStateOf(
            digiLockerStatus != TarapurConstants.VERIFY_NOT_STARTED ||
                aadhaarEsignStatus != TarapurConstants.VERIFY_NOT_STARTED ||
                digiLockerRef.isNotBlank() ||
                aadhaarEsignRef.isNotBlank()
        )
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    var didSyncInitialProfile by remember { mutableStateOf(profile != null) }

    // Sync live Firestore profile updates into fields that are still blank / unedited so
    // opening the modal while profile is loading never leaves stale statuses or empty inputs.
    LaunchedEffect(profile) {
        if (profile == null) return@LaunchedEffect
        val firstLoadFromNull = !didSyncInitialProfile
        if (firstLoadFromNull) {
            didSyncInitialProfile = true
            val remoteArea = profile.kycArea?.takeIf { it in TarapurConstants.AREAS }
                ?: profile.preferredArea.takeIf { it in TarapurConstants.AREAS }
            if (remoteArea != null) selectedArea = remoteArea
            val remoteMethod = profile.kycVerificationMethod?.takeIf { it in TarapurConstants.KYC_VERIFICATION_METHODS }
            if (remoteMethod != null && verificationMethod == "Manual ID") {
                verificationMethod = remoteMethod
            }
            if (profile.digiLockerStatus != TarapurConstants.VERIFY_NOT_STARTED ||
                profile.aadhaarEsignStatus != TarapurConstants.VERIFY_NOT_STARTED ||
                !profile.kycDigiLockerRef.isNullOrBlank() ||
                !profile.kycAadhaarEsignRef.isNullOrBlank()
            ) {
                showOptionalDigitalFlow = true
            }
        }
        if (fullName.isBlank()) {
            fullName = profile.kycFullName?.takeIf { it.isNotBlank() }
                ?: profile.displayName.takeIf { it.isNotBlank() }
                ?: fallbackName
        }
        if (whatsappNumber.isBlank() && profile.whatsappNumber.isNotBlank()) {
            whatsappNumber = TarapurConstants.stripCountryCode91(profile.whatsappNumber)
        }
        if (fullAddress.isBlank() && !profile.kycFullAddress.isNullOrBlank()) {
            fullAddress = profile.kycFullAddress
        }
        if (primarySkill.isBlank() && !profile.kycPrimarySkill.isNullOrBlank()) {
            primarySkill = profile.kycPrimarySkill
        }
        if (panNumber.isBlank() && !profile.kycPanNumber.isNullOrBlank()) {
            panNumber = profile.kycPanNumber
        }
        if (aadhaarLast4.isBlank()) {
            val savedAadhaar = profile.kycAadhaarLast4?.takeIf { it.isNotBlank() }
                ?: if (profile.kycIdType == "Aadhaar Card") profile.kycIdLast4.orEmpty() else ""
            if (savedAadhaar.isNotBlank()) aadhaarLast4 = savedAadhaar
        }
        if (voterIdNumber.isBlank() && !profile.kycVoterIdNumber.isNullOrBlank()) {
            voterIdNumber = profile.kycVoterIdNumber
        }
        if (digiLockerRef.isBlank() && !profile.kycDigiLockerRef.isNullOrBlank()) {
            digiLockerRef = profile.kycDigiLockerRef
        }
        if (aadhaarEsignRef.isBlank() && !profile.kycAadhaarEsignRef.isNullOrBlank()) {
            aadhaarEsignRef = profile.kycAadhaarEsignRef
        }
        val remoteDigi = profile.digiLockerStatus.takeIf { it in TarapurConstants.VERIFICATION_STEP_STATUSES }
        if (remoteDigi == TarapurConstants.VERIFY_VERIFIED ||
            (digiLockerStatus == TarapurConstants.VERIFY_NOT_STARTED && remoteDigi != null && remoteDigi != TarapurConstants.VERIFY_NOT_STARTED)
        ) {
            digiLockerStatus = remoteDigi
        }
        val remoteEsign = profile.aadhaarEsignStatus.takeIf { it in TarapurConstants.VERIFICATION_STEP_STATUSES }
        if (remoteEsign == TarapurConstants.VERIFY_VERIFIED ||
            (aadhaarEsignStatus == TarapurConstants.VERIFY_NOT_STARTED && remoteEsign != null && remoteEsign != TarapurConstants.VERIFY_NOT_STARTED)
        ) {
            aadhaarEsignStatus = remoteEsign
        }
        if (aadhaarEsignStatus == TarapurConstants.VERIFY_SUBMITTED ||
            aadhaarEsignStatus == TarapurConstants.VERIFY_VERIFIED ||
            aadhaarEsignRef.isNotBlank()
        ) {
            eSignConsentChecked = true
        }
    }

    val isCurrentlyVerified = profile?.kycStatus == "VERIFIED"
    val step1Done = fullName.trim().length >= 2 && whatsappNumber.filter { it.isDigit() }.length >= 10
    val step2Done = aadhaarLast4.filter { it.isDigit() }.length == 4 ||
        panNumber.trim().length == 10 ||
        voterIdNumber.trim().length >= 6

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
                            text = "प्रोफ़ाइल KYC सत्यापन",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.headingAccent,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "आसान 2-स्टेप प्रक्रिया — बस नाम, नंबर और 1 ID",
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

            // Simple 3-Step Visual Progress Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KycStepPill(
                    label = "1. जानकारी",
                    done = step1Done,
                    modifier = Modifier.weight(1f)
                )
                KycStepPill(
                    label = "2. कोई 1 ID",
                    done = step2Done,
                    modifier = Modifier.weight(1f)
                )
                KycStepPill(
                    label = "3. जमा करें",
                    done = step1Done && step2Done,
                    modifier = Modifier.weight(1f)
                )
            }

            // Warning when already VERIFIED so user doesn't accidentally reset their badge
            if (isCurrentlyVerified) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    color = colors.warningBg,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.warningFg.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .testTag("kyc_verified_warning_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = "Warning",
                            tint = colors.warningFg,
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "आपका KYC पहले से सत्यापित है! अगर आप बदलाव सेव करेंगे, तो Admin की दोबारा जाँच तक आपका बैज 'जाँच में' हो जाएगा।",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.warningFg,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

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
                        text = "आपका डेटा सुरक्षित है: आधार के केवल आख़िरी 4 अंक लिए जाते हैं। कोई भी ID फ़ोटो सर्वर पर अपलोड नहीं होती।",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkPrimary
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Section 1: Basic Helper Details
            Text(
                text = "1. बुनियादी जानकारी (ज़रूरी)",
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
                label = { Text("पूरा नाम (ID के अनुसार)") },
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
                    val digits = input.filter { it.isDigit() }
                    whatsappNumber = if (digits.length > 10 && digits.startsWith("91")) {
                        TarapurConstants.stripCountryCode91(digits)
                    } else {
                        digits.take(10)
                    }
                    validationError = null
                },
                label = { Text("WhatsApp / मोबाइल नंबर (10 अंक)") },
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
                label = "तारापुर वार्ड / गाँव (PIN 813221)",
                testTag = "kyc_ward_dropdown"
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = fullAddress,
                onValueChange = {
                    if (it.length <= 200) fullAddress = it
                    validationError = null
                },
                label = { Text("पूरा पता / पास की पहचान (वैकल्पिक)") },
                placeholder = { Text("मोहल्ला, गली, लैंडमार्क, तारापुर 813221") },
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
                label = { Text("आपका काम / हुनर (वैकल्पिक)") },
                placeholder = { Text("जैसे इलेक्ट्रिशियन, प्लंबर, डिलीवरी, ड्राइवर, मदद") },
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
                    text = "2. पहचान पत्र (कोई 1 ID ज़रूरी)",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Text(
                text = "आधार (सिर्फ़ आख़िरी 4 अंक), PAN या Voter ID में से कोई एक भरें। फ़ोटो चुनना वैकल्पिक है — फ़ोटो केवल आपके फ़ोन में ही रहती है।",
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary
            )

            Spacer(Modifier.height(10.dp))

            // 2A. PAN Card
            KycDocumentUploadCard(
                title = "PAN कार्ड",
                subtitle = "10 अक्षर/अंक का PAN नंबर",
                isUploaded = panDocUploaded,
                previewUri = panPhotoUri,
                uploadButtonLabel = if (panDocUploaded) "फ़ोटो चुना गया ✓ (बदलने के लिए टैप करें)" else "PAN फ़ोटो चुनें (वैकल्पिक — सिर्फ़ फ़ोन में)",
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
                    label = { Text("PAN नंबर (10 अक्षर)") },
                    placeholder = { Text("जैसे ABCDE1234F") },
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
                title = "आधार कार्ड (सुरक्षित मास्क)",
                subtitle = "सिर्फ़ आख़िरी 4 अंक ही सेव होते हैं",
                isUploaded = aadhaarDocUploaded,
                previewUri = aadhaarPhotoUri,
                uploadButtonLabel = if (aadhaarDocUploaded) "फ़ोटो चुना गया ✓ (बदलने के लिए टैप करें)" else "आधार फ़ोटो चुनें (वैकल्पिक — सिर्फ़ फ़ोन में)",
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
                    label = { Text("आधार के आख़िरी 4 अंक") },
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
                title = "वोटर ID (EPIC कार्ड)",
                subtitle = "चुनाव आयोग पहचान पत्र संख्या",
                isUploaded = voterIdDocUploaded,
                previewUri = voterIdPhotoUri,
                uploadButtonLabel = if (voterIdDocUploaded) "फ़ोटो चुना गया ✓ (बदलने के लिए टैप करें)" else "वोटर ID फ़ोटो चुनें (वैकल्पिक — सिर्फ़ फ़ोन में)",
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
                    label = { Text("वोटर ID / EPIC नंबर") },
                    placeholder = { Text("जैसे ABC1234567") },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("kyc_voter_id_input")
                )
            }

            Spacer(Modifier.height(16.dp))

            // Section 3 (Collapsible Optional): DigiLocker & Aadhaar eSign Verification Flow
            Surface(
                color = colors.subtleSurface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.cardBorder, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { showOptionalDigitalFlow = !showOptionalDigitalFlow }
                    .testTag("kyc_optional_digital_toggle")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Fingerprint,
                            contentDescription = null,
                            tint = colors.headingAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "DigiLocker / Aadhaar eSign (वैकल्पिक)",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.headingAccent,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "सिर्फ़ एक्स्ट्रा भरोसे के लिए — इसके बिना भी KYC जमा हो जाएगा",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkSecondary
                            )
                        }
                    }
                    Icon(
                        imageVector = if (showOptionalDigitalFlow) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = if (showOptionalDigitalFlow) "Hide optional verification" else "Show optional verification",
                        tint = colors.headingAccent
                    )
                }
            }

            AnimatedVisibility(visible = showOptionalDigitalFlow) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Spacer(Modifier.height(10.dp))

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
                                text = "स्टेप A: DigiLocker सत्यापन",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.headingAccent,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "PAN / आधार / वोटर ID की पुष्टि करें",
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
                                    "DigiLocker शुरू हुआ! वापस आकर Reference ID यहाँ भरें।"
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
                            text = "DigiLocker खोलें (digilocker.gov.in)",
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
                        label = { Text("DigiLocker Doc URI / रेफ़रेंस ID") },
                        placeholder = { Text("जैसे in.gov.uidai-ADHAR-xxxx") },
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
                                text = "स्टेप B: Aadhaar eSign सत्यापन",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.headingAccent,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "UIDAI myAadhaar e-KYC व C-DAC eSign",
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
                                        "myAadhaar e-KYC शुरू हुआ! वापस आकर Reference ID भरें।"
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
                            onClick = { showEsignSheet = true },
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
                                contentDescription = "e-Hastakshar / eSign",
                                tint = colors.headingAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "e-Hastakshar",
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
                        label = { Text("Aadhaar eSign Transaction / VID रेफ़रेंस") },
                        placeholder = { Text("जैसे eSign Txn ID या UIDAI VID Ref") },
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
                            text = "स्व-घोषणा: ऊपर भरी गई मेरी ID जानकारी (PAN, आधार के आख़िरी 4 अंक या वोटर ID) सही है और मदद वाले कामों की जाँच के लिए उपयोग की जा सकती है।",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkPrimary
                        )
                    }
                }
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
                            validationError = "कृपया अपना पूरा नाम लिखें।"
                        }
                        cleanDigits.length !in 10..15 -> {
                            validationError = "कृपया सही 10 अंकों का WhatsApp / मोबाइल नंबर लिखें।"
                        }
                        cleanAadhaar.isEmpty() && cleanPan.isEmpty() && cleanVoter.isEmpty() -> {
                            validationError = "कम से कम 1 ID (आधार के आख़िरी 4 अंक, PAN या वोटर ID) भरें।"
                        }
                        cleanAadhaar.isNotEmpty() && cleanAadhaar.length != 4 -> {
                            validationError = "आधार के केवल आख़िरी 4 अंक लिखें।"
                        }
                        cleanPan.isNotEmpty() && !cleanPan.matches(Regex("^[A-Z]{5}[0-9]{4}[A-Z]$")) -> {
                            validationError = "PAN नंबर सही नहीं है — 10 अक्षर/अंक लिखें (जैसे ABCDE1234F)।"
                        }
                        cleanVoter.isNotEmpty() && !cleanVoter.matches(Regex("^[A-Z0-9/-]{6,20}$")) -> {
                            validationError = "वोटर ID (EPIC) 6 से 20 अक्षर/अंक का होना चाहिए।"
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
                        text = if (isCurrentlyVerified) "दोबारा जाँच के लिए भेजें" else "KYC सेव करें और जमा करें",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    if (showEsignSheet) {
        EsignHastaksharSheet(
            initialReference = aadhaarEsignRef,
            initialConsentChecked = eSignConsentChecked,
            onDismiss = { showEsignSheet = false },
            onPortalLaunched = { modeLabel, _ ->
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
                        "Aadhaar eSign ($modeLabel) शुरू हुआ! वापस आकर Transaction ID सेव करें।"
                    )
                }
            },
            onSaveReference = { refId, modeLabel, consent ->
                val nextMethod = when (verificationMethod) {
                    "Manual ID" -> "Aadhaar eSign"
                    "DigiLocker" -> "DigiLocker + Aadhaar eSign"
                    else -> verificationMethod
                }
                verificationMethod = nextMethod
                aadhaarEsignRef = refId
                eSignConsentChecked = consent
                val nextStatus = if (aadhaarEsignStatus == TarapurConstants.VERIFY_VERIFIED) {
                    TarapurConstants.VERIFY_VERIFIED
                } else {
                    TarapurConstants.VERIFY_SUBMITTED
                }
                aadhaarEsignStatus = nextStatus
                onRecordVerificationStep(
                    null,
                    nextStatus,
                    null,
                    refId,
                    nextMethod,
                    "e-Hastakshar ($modeLabel) रेफ़रेंस सेव हो गया! KYC सबमिट करके Admin जाँच पूरी करवाएँ।"
                )
                showEsignSheet = false
            }
        )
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
                        text = if (isUploaded) "फ़ोटो चुना ✓" else "वैकल्पिक",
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
private fun KycStepPill(
    label: String,
    done: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = if (done) colors.successBg else colors.subtleSurface,
        shape = RoundedCornerShape(50),
        modifier = modifier.border(
            1.dp,
            if (done) colors.successFg.copy(alpha = 0.35f) else colors.cardBorder,
            RoundedCornerShape(50)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (done) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = colors.successFg,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (done) colors.successFg else colors.inkSecondary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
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
