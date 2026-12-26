package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.TarapurConstants
import com.example.util.ExternalIntentHelper
import kotlinx.coroutines.delay

private val EsignTopIndigo = Color(0xFF473DA8)
private val EsignMidPurple = Color(0xFF6B48B3)
private val EsignDeepBanner = Color(0xFF3A2D87)
private val EsignLightBanner = Color(0xFF8B5EC4)
private val EsignAccentPurple = Color(0xFF7B50B4)
private val EsignSoftBg = Color(0xFFF3F3F7)
private val EsignConsentBg = Color(0xFFF4F4F6)
private val EsignGold = Color(0xFFE9BE2E)
private val EsignCdacBlue = Color(0xFF0E6BB8)
private val EsignOrange = Color(0xFFEF6C00)
private val EsignNavy = Color(0xFF1A237E)
private val EsignBorderGray = Color(0xFFD6D3E2)

/**
 * Purple indigo e-Sign / eHastakshar reference helper screen modeled on the familiar
 * C-DAC eSign flow (3 tabs: Aadhaar Number / Virtual ID / UID Token, Aadhaar OTP / T-OTP,
 * Get OTP, countdown status bar, language switch, and consent checkbox).
 *
 * Security & UIDAI honesty: This app is NOT a licensed ASP/ESP portal. It never collects
 * or stores a user's full 12-digit Aadhaar number or live OTP — tapping "Get OTP" opens
 * the official C-DAC eSign portal so authentication happens strictly on esign.cdac.in /
 * UIDAI, and the user saves only their Reference / Transaction ID here.
 */
@Composable
fun EsignHastaksharSheet(
    initialReference: String = "",
    initialConsentChecked: Boolean = false,
    onDismiss: () -> Unit,
    onPortalLaunched: (methodLabel: String, portalUrl: String) -> Unit,
    onSaveReference: (referenceId: String, modeLabel: String, consentChecked: Boolean) -> Unit
) {
    val context = LocalContext.current
    var isHindi by rememberSaveable { mutableStateOf(false) }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0=Aadhaar, 1=Virtual ID, 2=UID Token
    var idInput by rememberSaveable { mutableStateOf("") }
    var showIdInput by rememberSaveable { mutableStateOf(false) }
    var selectedOtpMode by rememberSaveable { mutableIntStateOf(0) } // 0=Aadhaar OTP, 1=Aadhaar T-OTP
    var referenceId by rememberSaveable { mutableStateOf(initialReference) }
    var showRefInput by rememberSaveable { mutableStateOf(true) }
    var consentChecked by rememberSaveable { mutableStateOf(initialConsentChecked) }
    var secondsLeft by rememberSaveable { mutableIntStateOf(300) }
    var timerRunning by rememberSaveable { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(timerRunning) {
        while (timerRunning && secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        }
        if (secondsLeft == 0) {
            timerRunning = false
        }
    }

    val mins = (secondsLeft / 60).toString().padStart(2, '0')
    val secs = (secondsLeft % 60).toString().padStart(2, '0')

    val tabLabels = if (isHindi) {
        listOf("आधार\nनंबर", "वर्चुअल\nID", "UID\nटोकन")
    } else {
        listOf("Aadhaar\nNumber", "Virtual\nID", "UID\nToken")
    }

    val modeLabel = when (selectedTab) {
        1 -> "Virtual ID"
        2 -> "UID Token"
        else -> "Aadhaar Last-4"
    }
    val otpLabel = if (selectedOtpMode == 1) "Aadhaar T-OTP" else "Aadhaar OTP"

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(EsignSoftBg)
                .imePadding()
                .testTag("esign_hastakshar_dialog")
        ) {
            // 1. Indigo Top Bar ("←  e-Sign")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(listOf(EsignTopIndigo, EsignMidPurple))
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 6.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("esign_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = if (isHindi) "पीछे जाएँ" else "Back",
                        tint = Color.White
                    )
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    text = if (isHindi) "e-Sign • ई-हस्ताक्षर" else "e-Sign",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                )
            }

            // 2. Scrollable Body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
            ) {
                // Status & Countdown Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (timerRunning) {
                            if (isHindi) "e-Sign स्थिति जाँच.. ( $mins : $secs )"
                            else "Checking e-Sign status.. ( $mins : $secs )"
                        } else {
                            if (isHindi) "e-Sign रेफ़रेंस सहायक ( $mins : $secs )"
                            else "e-Sign Portal Helper ( $mins : $secs )"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF1F2333),
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    if (timerRunning) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color(0xFF0E6F64),
                            strokeWidth = 2.2.dp
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(EsignAccentPurple.copy(alpha = 0.45f))
                        )
                    }
                }

                // 3. Clean Non-Impersonating Partner Wordmark Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left circular C-DAC style reference badge
                    Surface(
                        color = EsignCdacBlue,
                        shape = CircleShape,
                        border = BorderStroke(3.dp, EsignGold),
                        modifier = Modifier.size(56.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "सी-डैक",
                                color = Color.White,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 9.sp
                            )
                            Text(
                                text = "eSIGN",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                lineHeight = 11.sp
                            )
                            Text(
                                text = "LINK",
                                color = EsignGold,
                                fontSize = 7.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 8.sp
                            )
                        }
                    }

                    // Center stylized eHastākshar • हस्ताक्षर wordmark
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = EsignOrange.copy(alpha = 0.14f),
                                shape = CircleShape,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "e",
                                        color = EsignOrange,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                            Spacer(Modifier.width(4.dp))
                            Column {
                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(SpanStyle(color = EsignOrange, fontWeight = FontWeight.ExtraBold)) {
                                            append("Hast")
                                        }
                                        withStyle(SpanStyle(color = Color(0xFF4A4A55), fontWeight = FontWeight.Bold)) {
                                            append("ākshar")
                                        }
                                    },
                                    fontSize = 13.sp,
                                    lineHeight = 14.sp
                                )
                                Text(
                                    text = "हस्ताक्षर",
                                    color = EsignNavy,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    lineHeight = 19.sp
                                )
                            }
                            Spacer(Modifier.width(3.dp))
                            Icon(
                                imageVector = Icons.Filled.EditNote,
                                contentDescription = null,
                                tint = EsignOrange,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .width(102.dp)
                                .height(2.dp)
                                .background(EsignGold)
                        )
                    }

                    // Right clean shield pill (NOT official Govt Ashoka Emblem)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(58.dp)
                    ) {
                        Surface(
                            color = Color(0xFFF0EDF9),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, EsignBorderGray),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Shield,
                                    contentDescription = "Official Portal Redirect",
                                    tint = EsignTopIndigo,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "PORTAL\n.gov.in",
                            color = Color(0xFF333648),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            lineHeight = 9.sp
                        )
                    }
                }

                // 4. Purple Gradient Service Banner + Language Switcher
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(listOf(EsignDeepBanner, EsignLightBanner))
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isHindi) "CDAC ई-हस्ताक्षर" else "CDAC's eSign Service",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (isHindi) "आधिकारिक पोर्टल सहायक" else "Official portal helper",
                            color = Color.White.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { isHindi = !isHindi }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("esign_lang_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Translate,
                            contentDescription = "Switch language",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (isHindi) "हिंदी" else "English",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // 5. Elevated White Form Card
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(14.dp),
                    shadowElevation = 2.dp,
                    border = BorderStroke(1.dp, EsignBorderGray.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // 3 Segmented Tabs (Aadhaar Number / Virtual ID / UID Token)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .border(1.dp, EsignAccentPurple.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
                        ) {
                            tabLabels.forEachIndexed { index, label ->
                                val selected = selectedTab == index
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(62.dp)
                                        .background(if (selected) EsignAccentPurple else Color.White)
                                        .then(
                                            if (index > 0) {
                                                Modifier.border(
                                                    width = 0.5.dp,
                                                    color = EsignAccentPurple.copy(alpha = 0.45f)
                                                )
                                            } else Modifier
                                        )
                                        .clickable {
                                            selectedTab = index
                                            idInput = ""
                                            errorText = null
                                        }
                                        .padding(horizontal = 4.dp)
                                        .testTag("esign_tab_$index"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        color = if (selected) Color.White else EsignAccentPurple,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 19.sp
                                    )
                                }
                            }
                        }

                        // Clear honest safety note (never collect full 12-digit Aadhaar or OTP here)
                        Surface(
                            color = Color(0xFFF6F2FC),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, EsignAccentPurple.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (isHindi) {
                                    "सुरक्षा नियम: पूरा 12-अंक आधार नंबर या असली OTP यहाँ न डालें। 'Get OTP' दबाने पर आधिकारिक esign.cdac.in पोर्टल खुलेगा — वहाँ से OTP डालकर केवल अपनी Reference / Txn ID नीचे सेव करें।"
                                } else {
                                    "Safety note: Do NOT enter your full 12-digit Aadhaar or live OTP in this app. Tapping 'Get OTP' opens the official esign.cdac.in portal — authenticate there and save only your Reference / Txn ID below."
                                },
                                color = Color(0xFF42316B),
                                style = MaterialTheme.typography.labelSmall,
                                lineHeight = 16.sp,
                                modifier = Modifier.padding(10.dp)
                            )
                        }

                        // Field 1: Person icon + Masked Last-4 / VID / Token hint + Eye toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = null,
                                tint = EsignAccentPurple,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            OutlinedTextField(
                                value = idInput,
                                onValueChange = { raw ->
                                    val filtered = when (selectedTab) {
                                        0 -> raw.filter { it.isDigit() }.take(4)
                                        else -> raw.take(24)
                                    }
                                    idInput = filtered
                                    errorText = null
                                },
                                label = {
                                    Text(
                                        text = when (selectedTab) {
                                            0 -> if (isHindi) "आधार के आखिरी 4 अंक (वैकल्पिक)" else "Aadhaar Last 4 Digits (Optional)"
                                            1 -> if (isHindi) "Virtual ID रेफ़रेंस (masked)" else "Virtual ID Reference (Masked)"
                                            else -> if (isHindi) "UID Token रेफ़रेंस" else "UID Token Reference"
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                placeholder = {
                                    Text(
                                        text = when (selectedTab) {
                                            0 -> "XXXX (4 digits)"
                                            1 -> "VID Ref"
                                            else -> "Token Ref"
                                        }
                                    )
                                },
                                singleLine = true,
                                visualTransformation = if (showIdInput) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = if (selectedTab == 0) KeyboardType.Number else KeyboardType.Text
                                ),
                                trailingIcon = {
                                    IconButton(onClick = { showIdInput = !showIdInput }) {
                                        Icon(
                                            imageVector = if (showIdInput) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                            contentDescription = if (showIdInput) "Hide" else "Show",
                                            tint = Color(0xFF3E3B4B)
                                        )
                                    }
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = EsignAccentPurple,
                                    unfocusedBorderColor = EsignBorderGray,
                                    focusedLabelColor = EsignAccentPurple,
                                    cursorColor = EsignAccentPurple,
                                    focusedTextColor = Color(0xFF1F2333),
                                    unfocusedTextColor = Color(0xFF1F2333)
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("esign_id_ref_input")
                            )
                        }

                        // Radio Selector Row (Aadhaar OTP / Aadhaar T-OTP) + Purple "Get OTP" Button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { selectedOtpMode = 0 }
                            ) {
                                RadioButton(
                                    selected = selectedOtpMode == 0,
                                    onClick = { selectedOtpMode = 0 },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = EsignAccentPurple,
                                        unselectedColor = Color(0xFF6B6E7D)
                                    ),
                                    modifier = Modifier.size(34.dp)
                                )
                                Text(
                                    text = if (isHindi) "आधार\nOTP" else "Aadhaar\nOTP",
                                    color = Color(0xFF232635),
                                    style = MaterialTheme.typography.bodySmall,
                                    lineHeight = 15.sp
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { selectedOtpMode = 1 }
                            ) {
                                RadioButton(
                                    selected = selectedOtpMode == 1,
                                    onClick = { selectedOtpMode = 1 },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = EsignAccentPurple,
                                        unselectedColor = Color(0xFF6B6E7D)
                                    ),
                                    modifier = Modifier.size(34.dp)
                                )
                                Text(
                                    text = if (isHindi) "आधार\nT-OTP" else "Aadhaar\nT-OTP",
                                    color = Color(0xFF232635),
                                    style = MaterialTheme.typography.bodySmall,
                                    lineHeight = 15.sp
                                )
                            }

                            Button(
                                onClick = {
                                    secondsLeft = 300
                                    timerRunning = true
                                    errorText = null
                                    onPortalLaunched("$modeLabel • $otpLabel", TarapurConstants.AADHAAR_ESIGN_PORTAL_URL)
                                    ExternalIntentHelper.openOfficialPortal(
                                        context,
                                        TarapurConstants.AADHAAR_ESIGN_PORTAL_URL
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EsignAccentPurple,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .heightIn(min = 50.dp)
                                    .testTag("esign_get_otp_portal_button")
                            ) {
                                Text(
                                    text = if (isHindi) "Get\nOTP" else "Get\nOTP",
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 16.sp
                                )
                            }
                        }

                        HorizontalDivider(color = EsignBorderGray.copy(alpha = 0.55f))

                        // Field 2: Lock icon + eSign Transaction / Reference ID + Eye toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null,
                                tint = EsignAccentPurple,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            OutlinedTextField(
                                value = referenceId,
                                onValueChange = {
                                    if (it.length <= 100) referenceId = it
                                    errorText = null
                                },
                                label = {
                                    Text(
                                        text = if (isHindi) {
                                            "eSign Transaction / Reference ID"
                                        } else {
                                            "Enter eSign Txn / Reference ID"
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                placeholder = {
                                    Text(
                                        text = if (isHindi) {
                                            "पोर्टल से मिली Txn ID (OTP नहीं)"
                                        } else {
                                            "Portal Txn ID (Not Aadhaar OTP)"
                                        }
                                    )
                                },
                                singleLine = true,
                                visualTransformation = if (showRefInput) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { showRefInput = !showRefInput }) {
                                        Icon(
                                            imageVector = if (showRefInput) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                            contentDescription = if (showRefInput) "Hide" else "Show",
                                            tint = Color(0xFF3E3B4B)
                                        )
                                    }
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = EsignAccentPurple,
                                    unfocusedBorderColor = EsignBorderGray,
                                    focusedLabelColor = EsignAccentPurple,
                                    cursorColor = EsignAccentPurple,
                                    focusedTextColor = Color(0xFF1F2333),
                                    unfocusedTextColor = Color(0xFF1F2333)
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("esign_txn_ref_input")
                            )
                        }

                        // Consent Box styled after screenshot
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(EsignConsentBg)
                                .border(1.dp, EsignBorderGray.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                                .clickable { consentChecked = !consentChecked }
                                .padding(horizontal = 8.dp, vertical = 10.dp)
                                .testTag("esign_consent_box"),
                            verticalAlignment = Alignment.Top
                        ) {
                            Checkbox(
                                checked = consentChecked,
                                onCheckedChange = { consentChecked = it },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = EsignAccentPurple,
                                    checkmarkColor = Color.White,
                                    uncheckedColor = Color(0xFF5D5A6B)
                                ),
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isHindi) {
                                    "मैं सहमति देता/देती हूँ कि मैं आधिकारिक C-DAC / UIDAI पोर्टल पर स्वयं सत्यापन करूँगा/करूँगी और इस ऐप में केवल अपनी eSign Reference / Transaction ID सेव कर रहा/रही हूँ।"
                                } else {
                                    "I hereby state that I have no objection in authenticating myself on the official C-DAC / UIDAI portal and saving only my eSign Reference / Transaction ID in Tarapur Help & Seva."
                                },
                                color = Color(0xFF232635),
                                style = MaterialTheme.typography.bodySmall,
                                lineHeight = 18.sp
                            )
                        }

                        if (errorText != null) {
                            Text(
                                text = errorText!!,
                                color = Color(0xFFC62828),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        // Primary Purple Action Button
                        Button(
                            onClick = {
                                val cleanRef = referenceId.trim()
                                val cleanId = idInput.trim()
                                when {
                                    !consentChecked -> {
                                        errorText = if (isHindi) {
                                            "कृपया पहले ऊपर सहमति बॉक्स पर टिक करें।"
                                        } else {
                                            "Please check the consent box above."
                                        }
                                    }
                                    cleanRef.length < 4 -> {
                                        errorText = if (isHindi) {
                                            "कृपया आधिकारिक पोर्टल से मिली eSign Transaction / Reference ID (कम से कम 4 अक्षर) भरें।"
                                        } else {
                                            "Please enter a valid eSign Transaction / Reference ID (min 4 characters)."
                                        }
                                    }
                                    else -> {
                                        val finalRef = if (cleanId.isNotEmpty() && !cleanRef.contains(cleanId)) {
                                            "$modeLabel ($cleanId) • $cleanRef"
                                        } else {
                                            cleanRef
                                        }
                                        onSaveReference(finalRef.take(100), "$modeLabel • $otpLabel", true)
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EsignTopIndigo,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("esign_save_reference_button")
                        ) {
                            Text(
                                text = if (isHindi) "e-Hastakshar रेफ़रेंस सेव करें" else "Save e-Sign Reference",
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Direct UIDAI myAadhaar helper link
                        TextButton(
                            onClick = {
                                onPortalLaunched("myAadhaar e-KYC", TarapurConstants.UIDAI_MYAADHAAR_URL)
                                ExternalIntentHelper.openOfficialPortal(
                                    context,
                                    TarapurConstants.UIDAI_MYAADHAAR_URL
                                )
                            },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = null,
                                tint = EsignTopIndigo,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isHindi) "UIDAI myAadhaar पोर्टल खोलें" else "Open Official myAadhaar Portal",
                                color = EsignTopIndigo,
                                fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }

                Spacer(Modifier.height(22.dp))
            }
        }
    }
}
