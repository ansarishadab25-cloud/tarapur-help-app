package com.example.ui.components

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.OpenInBrowser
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.SarkariSevaData
import com.example.data.ShikayatTarget
import com.example.data.TarapurConstants
import com.example.ui.AiShikayatUiState
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LocalTarapurColors
import com.example.util.ExternalIntentHelper
import com.example.util.HindiVoiceRecognizer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartShikayatModal(
    target: ShikayatTarget,
    defaultName: String,
    defaultMobile: String,
    defaultWardOrArea: String,
    isGuest: Boolean,
    isSubmitting: Boolean,
    aiShikayatState: AiShikayatUiState,
    onGenerateAiShikayat: (
        problemText: String,
        applicantName: String,
        mobileNumber: String,
        wardOrVillage: String,
        currentDepartmentHint: String
    ) -> Unit,
    onResetAiShikayat: () -> Unit,
    onDismiss: () -> Unit,
    onShowMessage: (String) -> Unit,
    onRequireLoginToSave: () -> Unit,
    onSaveToFirestore: (
        title: String,
        department: String,
        area: String,
        details: String,
        citizenName: String,
        citizenMobile: String,
        officerEmail: String,
        portalUrl: String,
        status: String,
        onSaved: () -> Unit
    ) -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val colors = LocalTarapurColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Active target can be automatically updated by Gemini AI or switched manually by the user
    var activeTarget by remember(target) { mutableStateOf(target) }
    var aiOfficerReason by remember(target) { mutableStateOf(target.prefilledAiReason) }
    var showOfficerSwitcher by remember(target) { mutableStateOf(false) }

    var applicantName by remember(target) { mutableStateOf(defaultName) }
    var mobileNumber by remember(target) { mutableStateOf(TarapurConstants.stripCountryCode91(defaultMobile)) }
    var wardOrVillage by remember(target) { mutableStateOf(defaultWardOrArea) }
    var problemDetails by remember(target) { mutableStateOf(target.defaultProblemDetails) }
    var hasUserEditedProblem by remember(target) { mutableStateOf(target.defaultProblemDetails.isBlank() || !target.prefilledHindiLetter.isNullOrBlank()) }

    var editableSubject by remember(target) { mutableStateOf(target.hindiSubject) }
    var isCustomOrAiLetter by remember(target) { mutableStateOf(!target.prefilledHindiLetter.isNullOrBlank()) }
    var editableLetter by remember(target) {
        mutableStateOf(
            target.prefilledHindiLetter?.takeIf { it.isNotBlank() }
                ?: SarkariSevaData.generateFormalHindiLetter(
                    target = target,
                    applicantName = defaultName,
                    mobile = TarapurConstants.stripCountryCode91(defaultMobile),
                    wardOrVillage = defaultWardOrArea,
                    problemDetails = target.defaultProblemDetails
                )
        )
    }

    var validationError by remember(target) { mutableStateOf<String?>(null) }
    var savedOnce by remember(target) { mutableStateOf(false) }

    // Voice recognition state (Hindi / Hinglish)
    var isListening by remember { mutableStateOf(false) }
    var partialSpeechText by remember { mutableStateOf("") }
    var voiceError by remember { mutableStateOf<String?>(null) }

    val canUseSystemVoiceDialog = remember(context) {
        HindiVoiceRecognizer.canLaunchSystemVoiceDialog(context)
    }

    val systemVoiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { activityResult ->
        isListening = false
        if (activityResult.resultCode == Activity.RESULT_OK) {
            val cleanSpoken = activityResult.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
            if (cleanSpoken.isNotBlank()) {
                voiceError = null
                validationError = null
                problemDetails = if (!hasUserEditedProblem && problemDetails == target.defaultProblemDetails) {
                    hasUserEditedProblem = true
                    cleanSpoken.take(900)
                } else if (problemDetails.isBlank()) {
                    hasUserEditedProblem = true
                    cleanSpoken.take(900)
                } else {
                    hasUserEditedProblem = true
                    "${problemDetails.trim()} $cleanSpoken".take(900)
                }
            }
        }
    }

    val voiceRecognizer = remember(context) {
        HindiVoiceRecognizer(
            context = context,
            onListeningChanged = { listening ->
                isListening = listening
            },
            onPartialText = { partial ->
                partialSpeechText = partial
            },
            onFinalText = { spokenText ->
                voiceError = null
                validationError = null
                val cleanSpoken = spokenText.trim()
                if (cleanSpoken.isNotBlank()) {
                    problemDetails = if (!hasUserEditedProblem && problemDetails == target.defaultProblemDetails) {
                        hasUserEditedProblem = true
                        cleanSpoken.take(900)
                    } else if (problemDetails.isBlank()) {
                        hasUserEditedProblem = true
                        cleanSpoken.take(900)
                    } else {
                        hasUserEditedProblem = true
                        "${problemDetails.trim()} $cleanSpoken".take(900)
                    }
                }
            },
            onError = { errMessage ->
                voiceError = errMessage
            },
            onFallbackToSystemDialog = {
                if (canUseSystemVoiceDialog) {
                    try {
                        systemVoiceLauncher.launch(
                            HindiVoiceRecognizer.buildRecognitionIntent(
                                callingPackage = context.packageName,
                                promptHindi = "अपनी शिकायत हिंदी या हिंग्लिश में बोलें..."
                            )
                        )
                    } catch (_: Exception) {
                        voiceError = "Voice popup khul nahi paya. Kripya neeche type karein."
                    }
                }
            }
        )
    }

    val isVoiceSupported = remember(voiceRecognizer) { voiceRecognizer.isAvailable }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            voiceError = null
            voiceRecognizer.startListening()
        } else {
            voiceError = "Mic permission nahi mili. Koi baat nahi — aap Hindi ya Hinglish me apni samasya neeche type kar sakte hain."
        }
    }

    DisposableEffect(voiceRecognizer) {
        onDispose {
            voiceRecognizer.destroy()
            onResetAiShikayat()
        }
    }

    // Keep standard template letter synchronized until the user edits it manually or Gemini generates an AI draft
    LaunchedEffect(activeTarget, applicantName, mobileNumber, wardOrVillage, problemDetails, isCustomOrAiLetter) {
        if (!isCustomOrAiLetter) {
            editableLetter = SarkariSevaData.generateFormalHindiLetter(
                target = activeTarget,
                applicantName = applicantName,
                mobile = mobileNumber,
                wardOrVillage = wardOrVillage,
                problemDetails = problemDetails
            )
            editableSubject = activeTarget.hindiSubject
        }
    }

    // Auto-fill recommended Officer, Email, Portal, Subject, and Formal Hindi Letter on Gemini AI success
    LaunchedEffect(aiShikayatState) {
        if (aiShikayatState is AiShikayatUiState.Success) {
            val aiResult = aiShikayatState.result
            val officer = aiResult.officer
            activeTarget = activeTarget.copy(
                departmentName = officer.departmentName,
                officerDesignationHindi = officer.hindiDesignation,
                officeAddressHindi = officer.hindiAddress,
                issueTitle = aiResult.emailSubject.take(72),
                hindiSubject = aiResult.emailSubject,
                officerEmail = officer.email,
                portalUrl = officer.portalUrl,
                portalLabel = officer.portalLabel
            )
            aiOfficerReason = aiResult.officerReason
            editableSubject = aiResult.emailSubject
            editableLetter = aiResult.hindiApplication
            isCustomOrAiLetter = true
            savedOnce = false
            validationError = null
        }
    }

    fun validateInputs(): Boolean {
        return when {
            applicantName.trim().length < 2 -> {
                validationError = "Kripya apna naam likhein (kam se kam 2 akshar)."
                false
            }
            mobileNumber.filter { it.isDigit() }.length < 10 -> {
                validationError = "Kripya sahi 10-digit mobile number darj karein."
                false
            }
            wardOrVillage.trim().length < 2 -> {
                validationError = "Kripya apna Ward No. ya Gaon / Mohalla likhein."
                false
            }
            problemDetails.trim().length < 5 && editableLetter.trim().length < 20 -> {
                validationError = "Kripya samasya ka vivaran bolkar ya likhkar batayein."
                false
            }
            else -> {
                validationError = null
                true
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = {
            voiceRecognizer.stopListening()
            onDismiss()
        },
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
            // Modal Title Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Bolkar & Smart Shikayat",
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.headingAccent
                    )
                    Text(
                        text = "Voice + Gemini AI Officer Detection & Hindi Letter",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                IconButton(
                    onClick = {
                        voiceRecognizer.stopListening()
                        onDismiss()
                    },
                    modifier = Modifier.testTag("shikayat_modal_close")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close modal",
                        tint = colors.inkSecondary
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Active Officer Summary Card (Auto-updated by Gemini AI + Manual Switcher)
            ActiveOfficerSummaryCard(
                issueTitle = activeTarget.issueTitle,
                departmentName = activeTarget.departmentName,
                officerEmail = activeTarget.officerEmail,
                aiReason = aiOfficerReason,
                showOfficerSwitcher = showOfficerSwitcher,
                onToggleOfficerSwitcher = { showOfficerSwitcher = !showOfficerSwitcher },
                onSelectManualOfficer = { picked ->
                    activeTarget = activeTarget.copy(
                        departmentName = picked.departmentName,
                        officerDesignationHindi = picked.hindiDesignation,
                        officeAddressHindi = picked.hindiAddress,
                        officerEmail = picked.email,
                        portalUrl = picked.portalUrl,
                        portalLabel = picked.portalLabel
                    )
                    aiOfficerReason = null
                    showOfficerSwitcher = false
                    savedOnce = false
                }
            )

            if (savedOnce) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    color = colors.successBg,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Saved",
                            tint = colors.successFg,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Saved under MyTasks -> Meri Shikayatein",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.successFg,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Form Inputs: Name, Mobile, Ward/Village
            OutlinedTextField(
                value = applicantName,
                onValueChange = {
                    if (it.length <= 80) applicantName = it
                    validationError = null
                },
                label = { Text("Aavedak ka Naam (Your Name)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shikayat_name_input")
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = mobileNumber,
                onValueChange = { input ->
                    mobileNumber = input.filter { it.isDigit() }.take(12)
                    validationError = null
                },
                label = { Text("Mobile Number") },
                prefix = { Text("+91 ", fontWeight = FontWeight.SemiBold, color = colors.headingAccent) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shikayat_mobile_input")
            )

            Spacer(Modifier.height(10.dp))

            WardDropdownField(
                selectedWard = if (wardOrVillage in TarapurConstants.AREAS) wardOrVillage else "",
                onSelectWard = { pickedWard ->
                    wardOrVillage = pickedWard
                    validationError = null
                },
                label = "Select Ward (Tarapur NP 17 Wards / Rural)",
                placeholder = "Tap to choose Ward 01–17 or Rural / Gram Panchayat",
                testTag = "shikayat_ward_dropdown"
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = wardOrVillage,
                onValueChange = {
                    if (it.length <= 160) wardOrVillage = it
                    validationError = null
                },
                label = { Text("Ward / Village / Mohalla (Editable)") },
                placeholder = { Text("Add house no., gali, or village if needed") },
                singleLine = false,
                maxLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shikayat_ward_input")
            )

            Spacer(Modifier.height(14.dp))

            // 1. Voice Mic Input (Hindi / Hinglish) right above Problem Details
            VoiceHindiInputSection(
                isVoiceSupported = isVoiceSupported,
                isListening = isListening,
                partialSpeechText = partialSpeechText,
                voiceError = voiceError,
                onToggleListening = {
                    if (isListening) {
                        voiceRecognizer.stopListening()
                    } else if (!isVoiceSupported) {
                        voiceError = "Is device par voice recognition uplabdh nahi hai. Kripya Hindi ya Hinglish me apni samasya neeche type karein."
                    } else {
                        val hasPermission = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasPermission) {
                            voiceError = null
                            voiceRecognizer.startListening()
                        } else {
                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }
                }
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = problemDetails,
                onValueChange = {
                    if (it.length <= 900) {
                        problemDetails = it
                        hasUserEditedProblem = true
                    }
                    validationError = null
                },
                label = { Text("Problem Details (Bolkar ya Hindi/Hinglish me likhein)") },
                placeholder = { Text("Udaharan: Ward 6 me 4 din se paani nahi aa raha hai, ya mera dakhil-kharij 2 mahine se ruka hai...") },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shikayat_details_input")
            )

            Spacer(Modifier.height(12.dp))

            // 2. Gemini AI Smart Officer Detection & Formal Hindi Application Generator
            GeminiAiGenerateSection(
                aiState = aiShikayatState,
                onGenerateClick = {
                    if (isListening) voiceRecognizer.stopListening()
                    if (problemDetails.trim().length < 4) {
                        validationError = "Pehle apni samasya mic se bolein ya box me likhein, phir AI button dabayein."
                        return@GeminiAiGenerateSection
                    }
                    validationError = null
                    onGenerateAiShikayat(
                        problemDetails.trim(),
                        applicantName.trim(),
                        mobileNumber.trim(),
                        wardOrVillage.trim(),
                        activeTarget.departmentName
                    )
                }
            )

            if (validationError != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = validationError!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.errorFg,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.height(16.dp))

            // 3. Editable Subject & Editable Formal Hindi Application
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Formal Hindi Application (Editable)",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.Bold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isCustomOrAiLetter) {
                        TextButton(
                            onClick = {
                                isCustomOrAiLetter = false
                                aiOfficerReason = null
                                onResetAiShikayat()
                            },
                            modifier = Modifier.testTag("shikayat_reset_template_button")
                        ) {
                            Text(
                                text = "Reset",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkSecondary
                            )
                        }
                    }
                    Surface(
                        color = colors.limeTintBg,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.border(1.dp, colors.limeTintBorder, RoundedCornerShape(8.dp))
                    ) {
                        Text(
                            text = if (aiOfficerReason != null) "AI Draft" else "Editable",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.limeTintFg,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = editableSubject,
                onValueChange = {
                    if (it.length <= 200) {
                        editableSubject = it
                        isCustomOrAiLetter = true
                    }
                },
                label = { Text("Email Subject (Editable)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shikayat_subject_input")
            )

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = editableLetter,
                onValueChange = {
                    if (it.length <= 4000) {
                        editableLetter = it
                        isCustomOrAiLetter = true
                    }
                },
                label = { Text("Hindi Application Text (Aap koi bhi shabd badal sakte hain)") },
                minLines = 7,
                maxLines = 14,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shikayat_hindi_preview")
            )

            Spacer(Modifier.height(16.dp))

            // Primary Action: Send Email (Guests launch mailto: directly; signed-in users also save to Firestore)
            Button(
                onClick = {
                    if (!validateInputs()) return@Button
                    val finalSubject = editableSubject.trim().ifBlank {
                        "${activeTarget.hindiSubject} - ${wardOrVillage.trim()}"
                    }
                    val finalBody = editableLetter.trim()
                    val finalTitle = editableSubject.trim().take(72).ifBlank { activeTarget.issueTitle }
                    val launchEmail = {
                        ExternalIntentHelper.sendShikayatEmail(
                            context = context,
                            recipientEmail = activeTarget.officerEmail,
                            subject = finalSubject,
                            body = finalBody
                        )
                    }
                    if (isGuest || savedOnce) {
                        launchEmail()
                    } else {
                        onSaveToFirestore(
                            finalTitle,
                            activeTarget.departmentName,
                            wardOrVillage.trim(),
                            finalBody,
                            applicantName.trim(),
                            mobileNumber.trim(),
                            activeTarget.officerEmail,
                            activeTarget.portalUrl,
                            "SUBMITTED"
                        ) {
                            savedOnce = true
                            launchEmail()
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
                    .testTag("shikayat_send_email_button")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = colors.primaryActionFg,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Saving & Opening Mail...", fontWeight = FontWeight.Bold)
                } else {
                    Icon(
                        imageVector = Icons.Filled.Email,
                        contentDescription = "Send Email",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isGuest) "Send Email Shikayat (No Login Needed)" else "Send Email & Save to Meri Shikayatein",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (isGuest) {
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onRequireLoginToSave,
                    border = BorderStroke(1.dp, colors.headingAccent.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("shikayat_guest_login_save_button")
                ) {
                    Text(
                        text = "Login to Save in Meri Shikayatein",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Secondary Row: Copy Application + Open Official Portal
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        if (com.example.ui.security.tryCopyOrNotifyBlocked(context, onShowMessage)) {
                            val finalBody = editableLetter.trim()
                            val finalTitle = editableSubject.trim().take(72).ifBlank { activeTarget.issueTitle }
                            clipboardManager.setText(AnnotatedString(finalBody))
                            onShowMessage("Hindi application copied to clipboard!")
                            if (!isGuest && !savedOnce && applicantName.trim().length >= 2 && wardOrVillage.trim().length >= 2) {
                                onSaveToFirestore(
                                    finalTitle,
                                    activeTarget.departmentName,
                                    wardOrVillage.trim(),
                                    finalBody,
                                    applicantName.trim(),
                                    mobileNumber.trim(),
                                    activeTarget.officerEmail,
                                    activeTarget.portalUrl,
                                    "DRAFT"
                                ) {
                                    savedOnce = true
                                }
                            }
                        }
                    },
                    border = BorderStroke(1.dp, colors.cardBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("shikayat_copy_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.ContentCopy,
                        contentDescription = "Copy Application",
                        tint = colors.headingAccent,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Copy Application",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }

                Button(
                    onClick = {
                        ExternalIntentHelper.openOfficialPortal(context, activeTarget.portalUrl)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (colors.isDark) colors.subtleSurface else BrightLimeGreen,
                        contentColor = if (colors.isDark) BrightLimeGreen else DeepForestGreen
                    ),
                    border = if (colors.isDark) BorderStroke(1.dp, colors.limeTintBorder) else null,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("shikayat_open_portal_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.OpenInBrowser,
                        contentDescription = "Open Official Portal",
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Official Portal",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
