package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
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
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TarapurConstants
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateTaskWizardSheet(
    initialCategory: String = TarapurConstants.CATEGORY_QUICK_HELP,
    defaultWhatsapp: String = "",
    defaultArea: String = TarapurConstants.AREAS.first(),
    isSubmitting: Boolean,
    postedSuccess: Boolean = false,
    onViewPostedTasks: () -> Unit = {},
    onDismiss: () -> Unit,
    onSubmitTask: (
        title: String,
        description: String,
        category: String,
        budgetInr: Int,
        whatsappNumber: String,
        endDate: String,
        area: String,
        bloodGroup: String,
        hospitalName: String
    ) -> Unit
) {
    val colors = LocalTarapurColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    // Steps: 1 = Describe, 2 = Budget/Date/WhatsApp, 3 = Location Map, 4 = Preview
    var currentStep by remember { mutableIntStateOf(1) }

    // Step 1 fields
    var taskText by remember { mutableStateOf("") }
    var extraDetails by remember { mutableStateOf("") }
    var showExtraDetails by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(initialCategory) }
    var selectedBloodGroup by remember { mutableStateOf("O+") }
    var hospitalName by remember { mutableStateOf("Anumandal Hospital Tarapur") }
    val isBloodHelp = selectedCategory == TarapurConstants.CATEGORY_URGENT_BLOOD

    // Step 2 fields
    var budgetText by remember {
        mutableStateOf(if (initialCategory == TarapurConstants.CATEGORY_URGENT_BLOOD) "0" else "500")
    }
    var whatsappText by remember { mutableStateOf(TarapurConstants.stripCountryCode91(defaultWhatsapp)) }
    var selectedEndDate by remember {
        mutableStateOf(if (initialCategory == TarapurConstants.CATEGORY_URGENT_BLOOD) "Urgent • Today" else "Tomorrow")
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var showBudgetEditor by remember { mutableStateOf(false) }

    // Step 3 fields
    var selectedArea by remember {
        mutableStateOf(if (defaultArea in TarapurConstants.AREAS) defaultArea else TarapurConstants.AREAS.first())
    }
    var areaSearchQuery by remember { mutableStateOf("") }
    var locationMessage by remember { mutableStateOf<String?>(null) }

    var validationError by remember { mutableStateOf<String?>(null) }

    val derivedTitle = taskText.trim().lineSequence().firstOrNull().orEmpty().trim().take(100)
    val derivedDescription = buildString {
        append(taskText.trim())
        if (extraDetails.trim().isNotBlank()) {
            append("\n")
            append(extraDetails.trim())
        }
    }.take(500)

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val fmt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                            selectedEndDate = fmt.format(Date(millis))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("चुनें", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("रद्द करें")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    ModalBottomSheet(
        onDismissRequest = {
            if (postedSuccess) onViewPostedTasks() else onDismiss()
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
                .padding(horizontal = 20.dp, vertical = 6.dp)
        ) {
            if (postedSuccess) {
                TaskPostedSuccessContent(
                    area = selectedArea,
                    title = derivedTitle.ifBlank { "नया काम" },
                    onViewPostedTasks = onViewPostedTasks
                )
            } else {
                // Close button (top-right subtle)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (currentStep == 4) "काम की जाँच करें" else "मदद माँगें",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.inkSecondary,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("wizard_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "बंद करें",
                            tint = colors.inkSecondary
                        )
                    }
                }

                // Lime-outlined Pill Stepper (1 - 2 - 3) or Check Badge on Step 3/4
                if (currentStep in 1..2) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        WizardPillStepper(currentStep = currentStep)
                    }
                } else {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .border(2.dp, BrightLimeGreen, CircleShape)
                                .background(colors.cardSurface)
                                .padding(5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF1A8F32)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Ready",
                                    tint = PureWhite,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                when (currentStep) {
                    // STEP 1: Distraction-free task prompt (inspired by Screenshot 000009)
                    1 -> {
                        Text(
                            text = "क्या काम करवाना है?",
                            style = MaterialTheme.typography.headlineSmall,
                            color = colors.inkPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "सीधे आसान शब्दों में लिखें",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(14.dp))

                        // Compact 1-row category pills
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CategoryEmojiPill(
                                emoji = "⚡",
                                label = "तुरंत मदद",
                                selected = selectedCategory == TarapurConstants.CATEGORY_QUICK_HELP,
                                onClick = {
                                    selectedCategory = TarapurConstants.CATEGORY_QUICK_HELP
                                    if (budgetText == "0") budgetText = "500"
                                    validationError = null
                                },
                                modifier = Modifier.testTag("wizard_cat_quick_help")
                            )
                            CategoryEmojiPill(
                                emoji = "📦",
                                label = "सामान",
                                selected = selectedCategory == TarapurConstants.CATEGORY_PICKUP_DELIVERY,
                                onClick = {
                                    selectedCategory = TarapurConstants.CATEGORY_PICKUP_DELIVERY
                                    if (budgetText == "0") budgetText = "500"
                                    validationError = null
                                },
                                modifier = Modifier.testTag("wizard_cat_pickup")
                            )
                            CategoryEmojiPill(
                                emoji = "🔧",
                                label = "मरम्मत",
                                selected = selectedCategory == TarapurConstants.CATEGORY_REPAIR_TECH,
                                onClick = {
                                    selectedCategory = TarapurConstants.CATEGORY_REPAIR_TECH
                                    if (budgetText == "0") budgetText = "500"
                                    validationError = null
                                },
                                modifier = Modifier.testTag("wizard_cat_repair")
                            )
                            CategoryEmojiPill(
                                emoji = "🩸",
                                label = "ब्लड (मुफ़्त)",
                                isUrgent = true,
                                selected = isBloodHelp,
                                onClick = {
                                    selectedCategory = TarapurConstants.CATEGORY_URGENT_BLOOD
                                    budgetText = "0"
                                    selectedEndDate = "Urgent • Today"
                                    validationError = null
                                },
                                modifier = Modifier.testTag("wizard_cat_urgent_blood")
                            )
                        }

                        // Emergency Blood Group & Hospital Drawer
                        AnimatedVisibility(visible = isBloodHelp) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (colors.isDark) Color(0xFF3A1515) else Color(0xFFFFF1F1))
                                    .border(1.dp, Color(0xFFD32F2F).copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                                    .padding(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Bloodtype,
                                        contentDescription = "Blood",
                                        tint = Color(0xFFC62828),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "₹0 मुफ़्त सेवा — ब्लड ग्रुप चुनें",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (colors.isDark) Color(0xFFFFCDD2) else Color(0xFFB71C1C),
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    TarapurConstants.BLOOD_GROUPS.forEach { group ->
                                        val selected = selectedBloodGroup == group
                                        FilterChip(
                                            selected = selected,
                                            onClick = {
                                                selectedBloodGroup = group
                                                validationError = null
                                            },
                                            label = { Text(group, fontWeight = FontWeight.ExtraBold) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = Color(0xFFC62828),
                                                selectedLabelColor = PureWhite,
                                                containerColor = colors.cardSurface,
                                                labelColor = colors.inkPrimary
                                            ),
                                            modifier = Modifier.testTag(
                                                "wizard_blood_group_${group.replace("+", "pos").replace("-", "neg")}"
                                            )
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = hospitalName,
                                    onValueChange = {
                                        if (it.length <= 120) hospitalName = it
                                        validationError = null
                                    },
                                    label = { Text("अस्पताल का नाम") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Filled.LocalHospital,
                                            contentDescription = "Hospital",
                                            tint = Color(0xFFC62828)
                                        )
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("wizard_hospital_input")
                                )
                            }
                        }

                        // Open, centered distraction-free typing area
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 190.dp)
                                .padding(horizontal = 8.dp, vertical = 20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (taskText.isEmpty()) {
                                Text(
                                    text = if (isBloodHelp) {
                                        "जैसे: $selectedBloodGroup ब्लड की तुरंत ज़रूरत है (1 यूनिट)"
                                    } else {
                                        "जैसे: तारापुर बाज़ार से दवा घर पहुँचानी है"
                                    },
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = colors.inkTertiary.copy(alpha = 0.65f),
                                    textAlign = TextAlign.Center
                                )
                            }
                            BasicTextField(
                                value = taskText,
                                onValueChange = {
                                    if (it.length <= 100) taskText = it
                                    validationError = null
                                },
                                textStyle = TextStyle(
                                    color = colors.inkPrimary,
                                    fontSize = 24.sp,
                                    lineHeight = 32.sp,
                                    fontWeight = FontWeight.Normal,
                                    textAlign = TextAlign.Center
                                ),
                                cursorBrush = SolidColor(Color(0xFF00A878)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("wizard_title_input")
                            )
                        }

                        // Optional extra details toggle
                        TextButton(
                            onClick = { showExtraDetails = !showExtraDetails },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                text = if (showExtraDetails) "अतिरिक्त जानकारी छुपाएँ" else "+ और जानकारी / लैंडमार्क जोड़ें (वैकल्पिक)",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.headingAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        AnimatedVisibility(visible = showExtraDetails) {
                            OutlinedTextField(
                                value = extraDetails,
                                onValueChange = {
                                    if (it.length <= 390) extraDetails = it
                                    validationError = null
                                },
                                label = { Text("खास निर्देश / लैंडमार्क") },
                                placeholder = { Text("दुकान का नाम, समय, या कोई ज़रूरी बात...") },
                                minLines = 2,
                                maxLines = 4,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                                    .testTag("wizard_desc_input")
                            )
                        }

                        Spacer(Modifier.height(8.dp))
                        val charCount = taskText.trim().length
                        val readyCount = charCount >= 5
                        Text(
                            text = if (readyCount) {
                                "बढ़िया! ($charCount/100 अक्षर)"
                            } else {
                                "कम से कम 5 अक्षर लिखें ($charCount/100)"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (readyCount) Color(0xFF0E9F3E) else colors.inkSecondary,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // STEP 2: Budget Card + End Date Card + WhatsApp (inspired by Screenshot 000021)
                    2 -> {
                        Text(
                            text = "बजट और समय चुनें",
                            style = MaterialTheme.typography.headlineSmall,
                            color = colors.inkPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "सही जानकारी से जल्दी मदद मिलती है",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(16.dp))

                        if (isBloodHelp) {
                            Surface(
                                color = if (colors.isDark) Color(0xFF3A1515) else Color(0xFFFFF1F1),
                                shape = RoundedCornerShape(22.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, Color(0xFFD32F2F).copy(alpha = 0.5f), RoundedCornerShape(22.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "ब्लड सहायता (मुफ़्त सेवा)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color(0xFFC62828),
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "₹ 0",
                                        style = MaterialTheme.typography.displaySmall,
                                        color = Color(0xFFC62828),
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "$selectedBloodGroup • $hospitalName",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.inkSecondary
                                    )
                                }
                            }
                        } else {
                            // Budget Card (Screenshot 000021 exact spirit)
                            Surface(
                                color = colors.subtleSurface,
                                shape = RoundedCornerShape(22.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, colors.cardBorder, RoundedCornerShape(22.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "बजट / मेहनताना",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.inkPrimary,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = "₹ ${budgetText.ifBlank { "0" }}",
                                        style = MaterialTheme.typography.displaySmall,
                                        color = Color(0xFF1A9D36),
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { showBudgetEditor = !showBudgetEditor }
                                            .padding(horizontal = 12.dp, vertical = 2.dp)
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = if (showBudgetEditor) "नीचे अपनी रकम लिखें" else "बदलने के लिए रकम पर टैप करें",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.inkTertiary
                                    )

                                    AnimatedVisibility(visible = showBudgetEditor) {
                                        OutlinedTextField(
                                            value = budgetText,
                                            onValueChange = { input ->
                                                budgetText = input.filter { it.isDigit() }.take(6)
                                                validationError = null
                                            },
                                            label = { Text("अपनी रकम लिखें (₹50 – ₹1,00,000)") },
                                            prefix = { Text("₹ ", fontWeight = FontWeight.Bold, color = colors.headingAccent) },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 10.dp)
                                                .testTag("wizard_budget_input")
                                        )
                                    }

                                    Spacer(Modifier.height(14.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        TarapurConstants.QUICK_BUDGETS.forEach { amount ->
                                            val selected = budgetText == amount.toString()
                                            Surface(
                                                color = if (selected) BrightLimeGreen else colors.cardSurface,
                                                shape = RoundedCornerShape(50),
                                                modifier = Modifier
                                                    .border(
                                                        1.dp,
                                                        if (selected) Color(0xFF7CB518) else colors.cardBorder,
                                                        RoundedCornerShape(50)
                                                    )
                                                    .clip(RoundedCornerShape(50))
                                                    .clickable {
                                                        budgetText = amount.toString()
                                                        validationError = null
                                                    }
                                                    .testTag("budget_chip_$amount")
                                            ) {
                                                Text(
                                                    text = if (amount == 1000) "₹1,000" else "₹$amount",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = if (selected) DeepForestGreen else colors.inkPrimary,
                                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        // End Date Card (Screenshot 000021 exact spirit)
                        Surface(
                            color = colors.subtleSurface,
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, colors.cardBorder, RoundedCornerShape(22.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "कब तक चाहिए?",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.inkPrimary,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(Modifier.height(10.dp))
                                Surface(
                                    color = colors.cardSurface,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { showDatePicker = true }
                                        .testTag("wizard_pick_date_button")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = friendlyEndDateLabel(selectedEndDate),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color(0xFF1A9D36),
                                            fontWeight = FontWeight.Bold
                                        )
                                        Icon(
                                            imageVector = Icons.Filled.CalendarMonth,
                                            contentDescription = "तारीख चुनें",
                                            tint = colors.inkSecondary
                                        )
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        "Today" to "आज",
                                        "Tomorrow" to "कल",
                                        "Within 3 Days" to "3 दिन में"
                                    ).forEach { (value, label) ->
                                        val selected = selectedEndDate == value
                                        Surface(
                                            color = if (selected) DeepForestGreen else colors.cardSurface,
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier
                                                .weight(1f)
                                                .border(
                                                    1.dp,
                                                    if (selected) DeepForestGreen else colors.cardBorder,
                                                    RoundedCornerShape(50)
                                                )
                                                .clip(RoundedCornerShape(50))
                                                .clickable { selectedEndDate = value }
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (selected) BrightLimeGreen else colors.inkPrimary,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(vertical = 8.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        OutlinedTextField(
                            value = whatsappText,
                            onValueChange = { input ->
                                val digits = input.filter { it.isDigit() }
                                whatsappText = if (digits.length > 10 && digits.startsWith("91")) {
                                    TarapurConstants.stripCountryCode91(digits)
                                } else {
                                    digits.take(10)
                                }
                                validationError = null
                            },
                            label = { Text("WhatsApp / कॉल नंबर (पहले छिपा रहेगा)") },
                            prefix = { Text("+91 ", fontWeight = FontWeight.SemiBold, color = colors.headingAccent) },
                            placeholder = { Text("10 अंकों का नंबर") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("wizard_whatsapp_input")
                        )
                    }

                    // STEP 3: Free OpenStreetMap Location Picker + Ward search (inspired by Screenshot 000104)
                    3 -> {
                        Text(
                            text = "काम की जगह चुनें",
                            style = MaterialTheme.typography.headlineSmall,
                            color = colors.inkPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "अपना वार्ड खोजें या मैप पर जगह देखें (सटीक पता छिपा रहता है)",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(12.dp))

                        OutlinedTextField(
                            value = areaSearchQuery,
                            onValueChange = { areaSearchQuery = it },
                            placeholder = { Text("वार्ड या मोहल्ला खोजें (जैसे: राजगुरु, गोगाचक)") },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = "Search ward",
                                    tint = colors.inkSecondary
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("wizard_area_search_input")
                        )

                        Spacer(Modifier.height(12.dp))

                        TarapurLocationPickerCard(
                            selectedArea = selectedArea,
                            height = 240.dp,
                            onLocationFeedback = { msg -> locationMessage = msg }
                        )

                        if (!locationMessage.isNullOrBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = locationMessage!!,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.headingAccent,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(Modifier.height(12.dp))

                        val filteredAreas = remember(areaSearchQuery) {
                            val q = areaSearchQuery.trim()
                            if (q.isEmpty()) TarapurConstants.AREAS.take(6)
                            else TarapurConstants.AREAS.filter { it.contains(q, ignoreCase = true) }
                        }
                        if (filteredAreas.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                filteredAreas.forEach { area ->
                                    val selected = selectedArea == area
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            selectedArea = area
                                            validationError = null
                                        },
                                        label = {
                                            Text(
                                                text = TarapurConstants.shortAreaLabel(area),
                                                fontWeight = FontWeight.Bold
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = BrightLimeGreen,
                                            selectedLabelColor = DeepForestGreen,
                                            containerColor = colors.subtleSurface,
                                            labelColor = colors.inkPrimary
                                        )
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                        }

                        WardDropdownField(
                            selectedWard = selectedArea,
                            onSelectWard = { area ->
                                selectedArea = area
                                validationError = null
                            },
                            label = "सभी 17 वार्ड व गाँव की सूची",
                            testTag = "wizard_ward_dropdown"
                        )
                    }

                    // STEP 4: Clean Preview Screen (inspired by Screenshot 000117)
                    else -> {
                        TarapurMiniMapPreviewCard(
                            area = selectedArea,
                            height = 148.dp
                        )

                        Spacer(Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = derivedTitle.ifBlank { "नया काम" },
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = colors.inkPrimary,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = TarapurConstants.compactAreaTitle(selectedArea),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.inkSecondary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            IconButton(
                                onClick = { currentStep = 1 },
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.subtleSurface)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = "बदलें",
                                    tint = colors.headingAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        // Two Pastel Summary Tiles: Price Range & Task Ends In
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = if (colors.isDark) Color(0xFF132D1E) else Color(0xFFECFDF3),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .border(
                                        1.dp,
                                        if (colors.isDark) Color(0xFF28593D) else Color(0xFFBBF7D0),
                                        RoundedCornerShape(16.dp)
                                    )
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = "बजट",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.inkSecondary
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = if (isBloodHelp) "₹0 मुफ़्त" else "₹${budgetText.ifBlank { "500" }}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = if (isBloodHelp) Color(0xFFC62828) else Color(0xFF15803D),
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                            Surface(
                                color = if (colors.isDark) Color(0xFF132638) else Color(0xFFEFF6FF),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .border(
                                        1.dp,
                                        if (colors.isDark) Color(0xFF244564) else Color(0xFFBFDBFE),
                                        RoundedCornerShape(16.dp)
                                    )
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = "कब तक",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.inkSecondary
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = friendlyEndDateLabel(selectedEndDate),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.inkPrimary,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        Text(
                            text = "काम का विवरण",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.inkPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = derivedDescription,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.inkSecondary
                        )
                        if (isBloodHelp) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "ब्लड ग्रुप: $selectedBloodGroup • अस्पताल: $hospitalName",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFFC62828),
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        // Warm Yellow Privacy Box (Screenshot 000117)
                        Surface(
                            color = if (colors.isDark) Color(0xFF332D12) else Color(0xFFFFFBE6),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    1.dp,
                                    if (colors.isDark) Color(0xFF6B5B19) else Color(0xFFFFE58F),
                                    RoundedCornerShape(16.dp)
                                )
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = "Privacy",
                                    tint = Color(0xFFD48806),
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "आपका नाम, मोबाइल नंबर और सटीक लोकेशन पहले छिपा रहता है — जब आप किसी मददगार को स्वीकार करेंगे तभी दिखेगा।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (colors.isDark) Color(0xFFFFF1B8) else Color(0xFF5C4B00),
                                    fontWeight = FontWeight.Medium
                                )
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
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(Modifier.height(18.dp))

                // Sticky Bottom Action Bar: Back / Edit square button + Wide Bright Lime CTA
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentStep == 4) {
                        OutlinedButton(
                            onClick = {
                                validationError = null
                                currentStep = 1
                            },
                            border = BorderStroke(1.2.dp, colors.cardBorder),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("wizard_back_button")
                        ) {
                            Text(
                                text = "बदलें",
                                color = colors.inkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                validationError = null
                                if (currentStep > 1) currentStep -= 1 else onDismiss()
                            },
                            border = BorderStroke(1.2.dp, colors.cardBorder),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier
                                .size(54.dp)
                                .testTag("wizard_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "पीछे",
                                tint = colors.inkPrimary
                            )
                        }
                    }

                    Button(
                        onClick = {
                            when (currentStep) {
                                1 -> {
                                    when {
                                        isBloodHelp && hospitalName.trim().length < 2 ->
                                            validationError = "कृपया अस्पताल का नाम लिखें।"
                                        derivedTitle.length < 3 ->
                                            validationError = "कृपया कम से कम 3 अक्षर लिखें।"
                                        derivedDescription.length < 5 ->
                                            validationError = "कृपया थोड़ा सा और विवरण लिखें (कम से कम 5 अक्षर)।"
                                        else -> {
                                            validationError = null
                                            currentStep = 2
                                        }
                                    }
                                }
                                2 -> {
                                    val amount = if (isBloodHelp) 0 else (budgetText.toIntOrNull() ?: 0)
                                    val digits = whatsappText.filter { it.isDigit() }
                                    when {
                                        !isBloodHelp && (amount < 50 || amount > 100000) ->
                                            validationError = "बजट ₹50 से ₹1,00,000 के बीच होना चाहिए।"
                                        digits.length !in 10..15 ->
                                            validationError = "कृपया सही 10 अंकों का WhatsApp / कॉल नंबर लिखें।"
                                        selectedEndDate.isBlank() ->
                                            validationError = "कृपया तारीख चुनें।"
                                        else -> {
                                            validationError = null
                                            currentStep = 3
                                        }
                                    }
                                }
                                3 -> {
                                    if (selectedArea !in TarapurConstants.AREAS) {
                                        validationError = "कृपया तारापुर का कोई वार्ड चुनें।"
                                    } else {
                                        validationError = null
                                        currentStep = 4
                                    }
                                }
                                else -> {
                                    val amount = if (isBloodHelp) 0 else (budgetText.toIntOrNull() ?: 500)
                                    onSubmitTask(
                                        derivedTitle,
                                        derivedDescription,
                                        selectedCategory,
                                        amount,
                                        whatsappText.filter { it.isDigit() },
                                        selectedEndDate,
                                        selectedArea,
                                        if (isBloodHelp) selectedBloodGroup else "",
                                        if (isBloodHelp) hospitalName.trim() else ""
                                    )
                                }
                            }
                        },
                        enabled = !isSubmitting,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrightLimeGreen,
                            contentColor = DeepForestGreen
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("wizard_next_submit_button")
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = DeepForestGreen,
                                strokeWidth = 2.5.dp
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("पोस्ट हो रहा है...", fontWeight = FontWeight.ExtraBold)
                        } else {
                            Text(
                                text = when (currentStep) {
                                    1, 2 -> "आगे बढ़ें"
                                    3 -> "प्रीव्यू देखें"
                                    else -> "मुफ़्त में पोस्ट करें"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
private fun TaskPostedSuccessContent(
    area: String,
    title: String,
    onViewPostedTasks: () -> Unit
) {
    val colors = LocalTarapurColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .testTag("wizard_success_view"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TarapurMiniMapPreviewCard(
            area = area,
            height = 170.dp,
            showCommunityPins = true
        )

        Spacer(Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .size(66.dp)
                .clip(CircleShape)
                .background(BrightLimeGreen)
                .border(4.dp, Color(0xFF7CB518).copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = "Success",
                tint = DeepForestGreen,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(Modifier.height(14.dp))

        Text(
            text = "काम पोस्ट हो गया!",
            style = MaterialTheme.typography.headlineSmall,
            color = colors.inkPrimary,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = colors.headingAccent,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Admin की छोटी जाँच के बाद आपका काम आस-पास के लोगों को दिखने लगेगा।",
            style = MaterialTheme.typography.bodySmall,
            color = colors.inkSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(14.dp))

        Surface(
            color = colors.warningBg,
            shape = RoundedCornerShape(50),
            modifier = Modifier.border(1.dp, colors.warningFg.copy(alpha = 0.45f), RoundedCornerShape(50))
        ) {
            Text(
                text = "स्थिति: Admin जाँच में (आमतौर पर 30–60 मिनट)",
                style = MaterialTheme.typography.labelMedium,
                color = colors.warningFg,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
            )
        }

        Spacer(Modifier.height(20.dp))

        Text(
            text = "मेरा काम देखें",
            style = MaterialTheme.typography.titleMedium.copy(textDecoration = TextDecoration.Underline),
            color = colors.inkPrimary,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onViewPostedTasks)
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("wizard_view_posted_tasks_btn")
        )

        Spacer(Modifier.height(10.dp))

        Button(
            onClick = onViewPostedTasks,
            colors = ButtonDefaults.buttonColors(
                containerColor = BrightLimeGreen,
                contentColor = DeepForestGreen
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("मेरे काम पर जाएँ", fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun WizardPillStepper(currentStep: Int) {
    val colors = LocalTarapurColors.current
    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(50),
        modifier = Modifier.border(1.5.dp, BrightLimeGreen, RoundedCornerShape(50))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (step in 1..3) {
                val activeOrDone = step <= currentStep
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(if (activeOrDone) BrightLimeGreen else colors.subtleSurface),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$step",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (activeOrDone) DeepForestGreen else colors.inkSecondary,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                if (step < 3) {
                    Box(
                        modifier = Modifier
                            .width(34.dp)
                            .height(2.5.dp)
                            .background(
                                if (step < currentStep) BrightLimeGreen else colors.cardBorder
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryEmojiPill(
    emoji: String,
    label: String,
    selected: Boolean,
    isUrgent: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalTarapurColors.current
    val bg = when {
        selected && isUrgent -> Color(0xFFC62828)
        selected -> DeepForestGreen
        isUrgent -> if (colors.isDark) Color(0xFF3A1515) else Color(0xFFFFF1F1)
        else -> colors.subtleSurface
    }
    val fg = when {
        selected && isUrgent -> PureWhite
        selected -> BrightLimeGreen
        isUrgent -> Color(0xFFC62828)
        else -> colors.inkPrimary
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        modifier = modifier
            .border(
                1.dp,
                when {
                    selected && isUrgent -> Color(0xFFFF8A80)
                    selected -> BrightLimeGreen
                    isUrgent -> Color(0xFFD32F2F).copy(alpha = 0.4f)
                    else -> colors.cardBorder
                },
                RoundedCornerShape(50)
            )
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = emoji, fontSize = 14.sp)
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = fg,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

internal fun friendlyEndDateLabel(raw: String): String = when (raw) {
    "Today" -> "आज (Today)"
    "Tomorrow" -> "कल (Tomorrow)"
    "Within 3 Days" -> "3 दिन में"
    "Urgent • Today" -> "तुरंत • आज"
    else -> raw
}
