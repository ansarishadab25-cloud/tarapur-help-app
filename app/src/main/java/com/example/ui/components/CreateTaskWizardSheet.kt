package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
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
    var currentStep by remember { mutableIntStateOf(1) }

    // Step 1 fields
    var taskTitle by remember { mutableStateOf("") }
    var taskDescription by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(initialCategory) }
    var selectedBloodGroup by remember { mutableStateOf("O+") }
    var hospitalName by remember { mutableStateOf("Anumandal Hospital Tarapur") }
    val isBloodHelp = selectedCategory == TarapurConstants.CATEGORY_URGENT_BLOOD

    // Step 2 fields
    var budgetText by remember { mutableStateOf(if (initialCategory == TarapurConstants.CATEGORY_URGENT_BLOOD) "0" else "500") }
    var whatsappText by remember { mutableStateOf(TarapurConstants.stripCountryCode91(defaultWhatsapp)) }
    var selectedEndDate by remember {
        mutableStateOf(if (initialCategory == TarapurConstants.CATEGORY_URGENT_BLOOD) "Urgent • Today" else "Tomorrow")
    }
    var showDatePicker by remember { mutableStateOf(false) }

    // Step 3 fields
    var selectedArea by remember {
        mutableStateOf(if (defaultArea in TarapurConstants.AREAS) defaultArea else TarapurConstants.AREAS.first())
    }

    var validationError by remember { mutableStateOf<String?>(null) }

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
                    Text("Select", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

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
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (currentStep > 1) {
                        IconButton(
                            onClick = {
                                validationError = null
                                currentStep -= 1
                            },
                            modifier = Modifier.testTag("wizard_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Previous step",
                                tint = colors.headingAccent
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "Create Task",
                            style = MaterialTheme.typography.headlineSmall,
                            color = colors.headingAccent
                        )
                        Text(
                            text = when (currentStep) {
                                1 -> "Step 1 of 3 • Describe task & category"
                                2 -> "Step 2 of 3 • Budget, WhatsApp & deadline"
                                else -> "Step 3 of 3 • Select Tarapur Ward / Area"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkSecondary
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("wizard_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close wizard",
                        tint = colors.inkSecondary
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // 3-step visual progress bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (step in 1..3) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                when {
                                    step < currentStep -> colors.headingAccent
                                    step == currentStep -> BrightLimeGreen
                                    else -> colors.cardBorder
                                }
                            )
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            when (currentStep) {
                1 -> {
                    Text(
                        text = "Choose Category",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.inkPrimary
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        WizardCategoryOption(
                            label = TarapurConstants.CATEGORY_QUICK_HELP,
                            icon = Icons.Filled.Bolt,
                            selected = selectedCategory == TarapurConstants.CATEGORY_QUICK_HELP,
                            onClick = { selectedCategory = TarapurConstants.CATEGORY_QUICK_HELP },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("wizard_cat_quick_help")
                        )
                        WizardCategoryOption(
                            label = TarapurConstants.CATEGORY_PICKUP_DELIVERY,
                            icon = Icons.Filled.LocalShipping,
                            selected = selectedCategory == TarapurConstants.CATEGORY_PICKUP_DELIVERY,
                            onClick = { selectedCategory = TarapurConstants.CATEGORY_PICKUP_DELIVERY },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("wizard_cat_pickup")
                        )
                        WizardCategoryOption(
                            label = TarapurConstants.CATEGORY_REPAIR_TECH,
                            icon = Icons.Filled.Build,
                            selected = selectedCategory == TarapurConstants.CATEGORY_REPAIR_TECH,
                            onClick = { selectedCategory = TarapurConstants.CATEGORY_REPAIR_TECH },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("wizard_cat_repair")
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    // Red Urgent Blood Needed Option (₹0 / Free Voluntary Help)
                    Surface(
                        color = if (isBloodHelp) Color(0xFFC62828) else {
                            if (colors.isDark) Color(0xFF3A1515) else Color(0xFFFFF1F1)
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 1.5.dp,
                                color = if (isBloodHelp) Color(0xFFFF8A80) else Color(0xFFD32F2F).copy(alpha = 0.5f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                selectedCategory = TarapurConstants.CATEGORY_URGENT_BLOOD
                                budgetText = "0"
                                selectedEndDate = "Urgent • Today"
                                validationError = null
                            }
                            .testTag("wizard_cat_urgent_blood")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(if (isBloodHelp) PureWhite.copy(alpha = 0.2f) else Color(0xFFC62828)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Bloodtype,
                                        contentDescription = "Urgent Blood Needed",
                                        tint = PureWhite,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Urgent Blood Needed",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isBloodHelp) PureWhite else Color(0xFFB71C1C),
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "₹0 / Free Voluntary Help • Emergency Donor Alert",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isBloodHelp) PureWhite.copy(alpha = 0.9f) else colors.inkSecondary
                                    )
                                }
                            }
                            Surface(
                                color = if (isBloodHelp) PureWhite else Color(0xFFC62828),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "₹0 FREE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isBloodHelp) Color(0xFFC62828) else PureWhite,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    if (isBloodHelp) {
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "Select Required Blood Group",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color(0xFFC62828),
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            TarapurConstants.BLOOD_GROUPS.forEach { group ->
                                val selected = selectedBloodGroup == group
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        selectedBloodGroup = group
                                        validationError = null
                                    },
                                    label = {
                                        Text(
                                            text = group,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(0xFFC62828),
                                        selectedLabelColor = PureWhite,
                                        containerColor = colors.subtleSurface,
                                        labelColor = colors.inkPrimary
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = colors.cardBorder,
                                        selectedBorderColor = Color(0xFFC62828)
                                    ),
                                    modifier = Modifier.testTag("wizard_blood_group_${group.replace("+", "pos").replace("-", "neg")}")
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        OutlinedTextField(
                            value = hospitalName,
                            onValueChange = {
                                if (it.length <= 120) hospitalName = it
                                validationError = null
                            },
                            label = { Text("Hospital Name") },
                            placeholder = { Text("e.g., Anumandal Hospital Tarapur") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.LocalHospital,
                                    contentDescription = "Hospital",
                                    tint = Color(0xFFC62828)
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("wizard_hospital_input")
                        )
                    }

                    Spacer(Modifier.height(18.dp))

                    OutlinedTextField(
                        value = taskTitle,
                        onValueChange = {
                            if (it.length <= 100) taskTitle = it
                            validationError = null
                        },
                        label = { Text(if (isBloodHelp) "Blood Request Title" else "Task Title") },
                        placeholder = {
                            Text(
                                if (isBloodHelp) "e.g., Urgent $selectedBloodGroup Blood Needed (1 Unit)"
                                else "e.g., Medicine pickup from Tarapur Bazaar"
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("wizard_title_input")
                    )

                    Spacer(Modifier.height(14.dp))

                    OutlinedTextField(
                        value = taskDescription,
                        onValueChange = {
                            if (it.length <= 500) taskDescription = it
                            validationError = null
                        },
                        label = { Text(if (isBloodHelp) "Patient / Attendant Details" else "Describe your task") },
                        placeholder = {
                            Text(
                                if (isBloodHelp) "Units needed, ward/bed number, and attendant contact instructions..."
                                else "Share clear details, landmark, and what help you need..."
                            )
                        },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("wizard_desc_input")
                    )
                }

                2 -> {
                    if (isBloodHelp) {
                        Surface(
                            color = if (colors.isDark) Color(0xFF3A1515) else Color(0xFFFFF1F1),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color(0xFFD32F2F).copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bloodtype,
                                    contentDescription = "Free Voluntary Blood Help",
                                    tint = Color(0xFFC62828),
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "₹0 / Free Voluntary Help",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color(0xFFC62828),
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "Blood Group: $selectedBloodGroup • $hospitalName",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.inkSecondary
                                    )
                                }
                            }
                        }
                    } else {
                        Text(
                            text = "Budget in ₹ (INR)",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.inkPrimary
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = budgetText,
                            onValueChange = { input ->
                                budgetText = input.filter { it.isDigit() }.take(6)
                                validationError = null
                            },
                            label = { Text("Enter amount") },
                            prefix = { Text("₹ ", fontWeight = FontWeight.Bold, color = colors.headingAccent) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("wizard_budget_input")
                        )

                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Quick Budget Chips",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.inkSecondary
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TarapurConstants.QUICK_BUDGETS.forEach { amount ->
                                val selected = budgetText == amount.toString()
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        budgetText = amount.toString()
                                        validationError = null
                                    },
                                    label = {
                                        Text(
                                            text = "₹$amount",
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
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
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("budget_chip_$amount")
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    OutlinedTextField(
                        value = whatsappText,
                        onValueChange = { input ->
                            whatsappText = input.filter { it.isDigit() }.take(12)
                            validationError = null
                        },
                        label = { Text("WhatsApp Number") },
                        prefix = { Text("+91 ", fontWeight = FontWeight.SemiBold, color = colors.headingAccent) },
                        placeholder = { Text("10-digit WhatsApp number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("wizard_whatsapp_input")
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = "End Date / Needed By",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.inkPrimary
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Today", "Tomorrow", "Within 3 Days").forEach { preset ->
                            val selected = selectedEndDate == preset
                            FilterChip(
                                selected = selected,
                                onClick = { selectedEndDate = preset },
                                label = { Text(preset) },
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
                                )
                            )
                        }
                        OutlinedButton(
                            onClick = { showDatePicker = true },
                            border = BorderStroke(1.dp, colors.cardBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("wizard_pick_date_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CalendarMonth,
                                contentDescription = "Pick custom date",
                                tint = colors.headingAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (selectedEndDate !in listOf("Today", "Tomorrow", "Within 3 Days")) {
                                    selectedEndDate
                                } else {
                                    "Pick Date"
                                },
                                color = colors.headingAccent
                            )
                        }
                    }
                }

                else -> {
                    WardDropdownField(
                        selectedWard = selectedArea,
                        onSelectWard = { area ->
                            selectedArea = area
                            validationError = null
                        },
                        label = "Select Tarapur Ward / Area (PIN 813221 • 17 Wards)",
                        testTag = "wizard_ward_dropdown"
                    )

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = "Includes all 17 Wards of Tarapur Nagar Panchayat (Pop. 25,715) and Rural / Gram Panchayat villages.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkSecondary
                    )

                    Spacer(Modifier.height(18.dp))

                    // Summary Review Card
                    Surface(
                        color = colors.limeTintBg,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, colors.limeTintBorder, RoundedCornerShape(18.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Task Summary",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.limeTintFg,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = taskTitle.ifBlank { "Untitled Task" },
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.inkPrimary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (isBloodHelp) {
                                    "$selectedCategory ($selectedBloodGroup) • ₹0 Free Voluntary • $hospitalName • $selectedArea • By $selectedEndDate"
                                } else {
                                    "$selectedCategory • ₹${budgetText.ifBlank { "0" }} • $selectedArea • By $selectedEndDate"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkSecondary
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
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.height(22.dp))

            // Primary CTA Button
            Button(
                onClick = {
                    when (currentStep) {
                        1 -> {
                            val titleClean = taskTitle.trim()
                            val descClean = taskDescription.trim()
                            when {
                                isBloodHelp && hospitalName.trim().length < 2 -> validationError = "Please enter the Hospital name."
                                titleClean.length < 3 -> validationError = "Please enter a title (at least 3 characters)."
                                descClean.length < 5 -> validationError = "Please describe the details (at least 5 characters)."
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
                                !isBloodHelp && (amount < 50 || amount > 100000) -> validationError = "Budget must be between ₹50 and ₹1,00,000."
                                digits.length < 10 -> validationError = "Please enter a valid 10-digit WhatsApp / Call number."
                                selectedEndDate.isBlank() -> validationError = "Please choose when it is needed."
                                else -> {
                                    validationError = null
                                    currentStep = 3
                                }
                            }
                        }
                        else -> {
                            val amount = if (isBloodHelp) 0 else (budgetText.toIntOrNull() ?: 500)
                            onSubmitTask(
                                taskTitle.trim(),
                                taskDescription.trim(),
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
                    containerColor = colors.primaryActionBg,
                    contentColor = colors.primaryActionFg
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("wizard_next_submit_button")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = colors.primaryActionFg,
                        strokeWidth = 2.5.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Posting Task...", fontWeight = FontWeight.Bold)
                } else {
                    Text(
                        text = when (currentStep) {
                            1 -> "Continue to Budget & WhatsApp"
                            2 -> "Continue to Tarapur Ward / Area"
                            else -> "Post Task in ${TarapurConstants.shortAreaLabel(selectedArea)}"
                        },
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
private fun WizardCategoryOption(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalTarapurColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) colors.primaryActionBg else colors.subtleSurface)
            .border(
                width = 1.5.dp,
                color = if (selected) BrightLimeGreen else colors.cardBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(
                    if (selected) {
                        if (colors.isDark) DeepForestGreen else BrightLimeGreen
                    } else {
                        colors.cardSurface
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) {
                    if (colors.isDark) BrightLimeGreen else DeepForestGreen
                } else {
                    colors.headingAccent
                },
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (selected) colors.primaryActionFg else colors.inkPrimary,
            maxLines = 2
        )
    }
}
