package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FormTemplateCategory
import com.example.data.SarkariSevaData
import com.example.data.TarapurConstants
import com.example.data.TarapurFormTemplatesData
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import com.example.util.A4PrintHelper
import com.example.util.ExternalIntentHelper

@Composable
fun TarapurFormPrintCenter(
    defaultName: String,
    defaultMobile: String,
    defaultWardOrArea: String,
    initialTemplateId: String?,
    initialSubTypeIndex: Int,
    onConsumeInitialTemplate: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val colors = LocalTarapurColors.current
    val todayDate = remember { SarkariSevaData.todayFormatted() }

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf(FormTemplateCategory.ALL) }
    var selectedTemplateId by rememberSaveable {
        mutableStateOf(initialTemplateId ?: TarapurFormTemplatesData.TEMPLATE_RTPS)
    }
    var selectedSubTypeIndex by rememberSaveable { mutableIntStateOf(initialSubTypeIndex) }
    var showFullA4PreviewDialog by rememberSaveable { mutableStateOf(false) }

    var applicantName by rememberSaveable { mutableStateOf(defaultName) }
    var fatherOrGuardianName by rememberSaveable { mutableStateOf("") }
    var selectedWard by rememberSaveable {
        mutableStateOf(defaultWardOrArea.ifBlank { TarapurConstants.AREAS.first() })
    }
    var mobileNumber by rememberSaveable { mutableStateOf(defaultMobile) }
    var extraDetails by rememberSaveable { mutableStateOf("") }
    var wardMenuExpanded by remember { mutableStateOf(false) }

    var hasUserEditedWard by rememberSaveable { mutableStateOf(false) }

    // Respect and sync pre-filled user profile defaults
    LaunchedEffect(defaultName, defaultMobile, defaultWardOrArea) {
        if (applicantName.isBlank() && defaultName.isNotBlank()) applicantName = defaultName
        if (mobileNumber.isBlank() && defaultMobile.isNotBlank()) mobileNumber = defaultMobile
        if (!hasUserEditedWard && defaultWardOrArea.isNotBlank()) {
            selectedWard = defaultWardOrArea
        }
    }

    // Handle deep-link jumps from Education & Welfare printable letter shortcuts
    LaunchedEffect(initialTemplateId, initialSubTypeIndex) {
        if (!initialTemplateId.isNullOrBlank()) {
            searchQuery = ""
            selectedCategory = FormTemplateCategory.ALL
            selectedTemplateId = initialTemplateId
            selectedSubTypeIndex = initialSubTypeIndex
            onConsumeInitialTemplate()
        }
    }

    val activeTemplate = remember(selectedTemplateId) {
        TarapurFormTemplatesData.findTemplate(selectedTemplateId)
    }
    val safeSubTypeIndex = selectedSubTypeIndex.coerceIn(0, activeTemplate.subTypeOptions.lastIndex)
    val activeSubType = activeTemplate.subTypeOptions[safeSubTypeIndex]

    val generatedDraft = remember(
        activeTemplate.id,
        applicantName,
        fatherOrGuardianName,
        selectedWard,
        mobileNumber,
        activeSubType,
        extraDetails,
        todayDate
    ) {
        activeTemplate.builder(
            applicantName.trim().ifBlank { "[आपका पूरा नाम]" },
            fatherOrGuardianName.trim().ifBlank { "[पिता / पति का नाम]" },
            selectedWard.trim().ifBlank { "Ward 01, Tarapur" },
            mobileNumber.trim().ifBlank { "[मोबाइल नंबर]" },
            activeSubType,
            extraDetails.trim(),
            todayDate
        )
    }

    var editableA4Text by rememberSaveable { mutableStateOf(generatedDraft) }
    var isManuallyEdited by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(generatedDraft) {
        if (!isManuallyEdited) {
            editableA4Text = generatedDraft
        }
    }

    LaunchedEffect(activeTemplate.id, safeSubTypeIndex) {
        isManuallyEdited = false
        editableA4Text = generatedDraft
    }

    val filteredTemplates = remember(selectedCategory, searchQuery) {
        val q = searchQuery.trim().lowercase()
        TarapurFormTemplatesData.TEMPLATES.filter { template ->
            val matchesCategory = selectedCategory == FormTemplateCategory.ALL ||
                template.category == selectedCategory
            val matchesSearch = q.isBlank() ||
                template.titleHindi.lowercase().contains(q) ||
                template.titleEnglish.lowercase().contains(q) ||
                template.category.label.lowercase().contains(q) ||
                template.subTypeOptions.any { it.lowercase().contains(q) }
            matchesCategory && matchesSearch
        }
    }

    val triggerPrintA4 = {
        A4PrintHelper.printA4Document(
            context = context,
            documentTitle = "Tarapur_${activeTemplate.id}",
            hindiHeaderTitle = activeTemplate.titleHindi,
            bodyText = editableA4Text,
            onError = onShowMessage
        )
    }

    // Full A4 Document Sheet Preview Modal
    if (showFullA4PreviewDialog) {
        FullA4PreviewDialog(
            titleHindi = activeTemplate.titleHindi,
            bodyText = editableA4Text,
            onDismiss = { showFullA4PreviewDialog = false },
            onPrintA4Pdf = {
                showFullA4PreviewDialog = false
                triggerPrintA4()
            }
        )
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.testTag("tarapur_form_print_center")
    ) {
        // Hero Header Material Card
        Card(
            colors = CardDefaults.cardColors(containerColor = BrightLimeGreen),
            shape = RoundedCornerShape(22.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DeepForestGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Print,
                            contentDescription = "Tarapur Form Print Center",
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Tarapur Form Print Center (A4 PDF)",
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "RTPS • जमीन (Jameen) • नगर पंचायत • बिजली / राशन • कॉलेज",
                            style = MaterialTheme.typography.labelSmall,
                            color = DeepForestGreen.copy(alpha = 0.88f),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "फॉर्म चुनें, विवरण भरें, लाइव A4 प्रीव्यू देखें/एडिट करें और Android PrintManager से सीधे A4 PDF डाउनलोड या प्रिंट करें।",
                    style = MaterialTheme.typography.bodySmall,
                    color = DeepForestGreen.copy(alpha = 0.92f)
                )
            }
        }

        // Step 1: Search & Categorized Form Picker Card
        Card(
            colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, colors.cardBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "1. बिहार / तारापुर फॉर्म चुनें (RTPS, जमीन, नगर पंचायत व अन्य)",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("फॉर्म खोजें: RTPS, Mutation, Vanshavali, Street Light...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search forms",
                            tint = colors.headingAccent
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Clear search"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("form_center_search_input")
                )

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FormTemplateCategory.entries.forEach { category ->
                        val selected = category == selectedCategory
                        FilterChip(
                            selected = selected,
                            onClick = { selectedCategory = category },
                            label = {
                                Text(
                                    text = category.label,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.primaryActionBg,
                                selectedLabelColor = colors.primaryActionFg,
                                containerColor = colors.subtleSurface,
                                labelColor = colors.inkPrimary
                            ),
                            modifier = Modifier.testTag("form_cat_${category.name.lowercase()}")
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                if (filteredTemplates.isEmpty()) {
                    Surface(
                        color = colors.subtleSurface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "कोई फॉर्म नहीं मिला।",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.inkSecondary
                            )
                            TextButton(
                                onClick = {
                                    searchQuery = ""
                                    selectedCategory = FormTemplateCategory.ALL
                                }
                            ) {
                                Text("सभी फॉर्म दिखाएं")
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        filteredTemplates.forEach { template ->
                            val selected = template.id == activeTemplate.id
                            Surface(
                                color = if (selected) colors.limeTintBg else colors.subtleSurface,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) colors.limeTintBorder else colors.cardBorder,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        selectedTemplateId = template.id
                                        selectedSubTypeIndex = 0
                                        extraDetails = ""
                                    }
                                    .testTag("form_template_${template.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Description,
                                        contentDescription = template.titleHindi,
                                        tint = if (selected) colors.limeTintFg else colors.headingAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = template.titleHindi,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) colors.limeTintFg else colors.inkPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = template.titleEnglish,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.inkSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Surface(
                                        color = if (selected) colors.primaryActionBg else colors.cardSurface,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = template.category.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) colors.primaryActionFg else colors.inkSecondary,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Step 2: Citizen Form Details Card
        Card(
            colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, colors.cardBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "2. अपना विवरण भरें (तारापुर - 813221)",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.weight(1f)
                    )
                    if (defaultName.isNotBlank() || defaultMobile.isNotBlank()) {
                        TextButton(
                            onClick = {
                                if (defaultName.isNotBlank()) applicantName = defaultName
                                if (defaultMobile.isNotBlank()) mobileNumber = defaultMobile
                                if (defaultWardOrArea.isNotBlank()) {
                                    selectedWard = defaultWardOrArea
                                    hasUserEditedWard = false
                                }
                                isManuallyEdited = false
                                onShowMessage("प्रोफ़ाइल विवरण फॉर्म में भर दिया गया है")
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("form_fill_from_profile_btn")
                        ) {
                            Text(
                                text = "Use Profile",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.headingAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (activeTemplate.subTypeOptions.size > 1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        activeTemplate.subTypeOptions.forEachIndexed { idx, option ->
                            val selected = idx == safeSubTypeIndex
                            FilterChip(
                                selected = selected,
                                onClick = { selectedSubTypeIndex = idx },
                                label = {
                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colors.primaryActionBg,
                                    selectedLabelColor = colors.primaryActionFg,
                                    containerColor = colors.subtleSurface,
                                    labelColor = colors.inkPrimary
                                )
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = applicantName,
                    onValueChange = {
                        applicantName = it
                        isManuallyEdited = false
                    },
                    label = { Text("आवेदक का पूरा नाम (Full Name)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("form_input_name")
                )

                OutlinedTextField(
                    value = fatherOrGuardianName,
                    onValueChange = {
                        fatherOrGuardianName = it
                        isManuallyEdited = false
                    },
                    label = { Text("पिता / पति / अभिभावक का नाम") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("form_input_father")
                )

                Box(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        color = colors.subtleSurface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { wardMenuExpanded = true }
                            .testTag("form_ward_selector")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "वार्ड (01–17) / ग्राम पंचायत • तारापुर, मुंगेर (813221)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.inkSecondary
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = selectedWard,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.inkPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = "Select Ward",
                                tint = colors.headingAccent
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = wardMenuExpanded,
                        onDismissRequest = { wardMenuExpanded = false },
                        modifier = Modifier.heightIn(max = 320.dp)
                    ) {
                        TarapurConstants.AREAS.forEach { ward ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = ward,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = if (ward == selectedWard) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    selectedWard = ward
                                    hasUserEditedWard = true
                                    isManuallyEdited = false
                                    wardMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = mobileNumber,
                    onValueChange = {
                        mobileNumber = it
                        isManuallyEdited = false
                    },
                    label = { Text("मोबाइल नंबर (Mobile Number)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("form_input_mobile")
                )

                OutlinedTextField(
                    value = extraDetails,
                    onValueChange = {
                        extraDetails = it
                        isManuallyEdited = false
                    },
                    label = { Text(activeTemplate.extraFieldLabel) },
                    placeholder = { Text(activeTemplate.extraFieldHint) },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("form_input_extra")
                )
            }
        }

        // Step 3: Live Editable A4 Preview + Download/Print A4 PDF Card
        Card(
            colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, colors.cardBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "Editable A4 Preview",
                            tint = colors.headingAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "3. लाइव A4 प्रीव्यू व एडिट",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.headingAccent,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isManuallyEdited) {
                            TextButton(
                                onClick = {
                                    isManuallyEdited = false
                                    editableA4Text = generatedDraft
                                    onShowMessage("फॉर्म टेम्पलेट रीसेट हो गया")
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = "Reset draft",
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(3.dp))
                                Text("Reset", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        TextButton(
                            onClick = { showFullA4PreviewDialog = true },
                            modifier = Modifier.testTag("form_full_preview_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Visibility,
                                contentDescription = "Full A4 Preview",
                                tint = colors.headingAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Preview",
                                color = colors.headingAccent,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Text(
                    text = "डाउनलोड / प्रिंट करने से पहले नीचे के A4 पेज में कोई भी लाइन सीधे एडिट करें या 'Preview' दबाकर फुल A4 शीट देखें।",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkSecondary
                )

                Spacer(Modifier.height(10.dp))

                // Crisp White A4 Paper Sheet Preview
                Surface(
                    color = PureWhite,
                    shape = RoundedCornerShape(14.dp),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, DeepForestGreen.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "A4 PRINT PREVIEW",
                                style = MaterialTheme.typography.labelSmall,
                                color = DeepForestGreen,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Tarapur • 813221",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF4F6358),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = editableA4Text,
                            onValueChange = {
                                editableA4Text = it
                                isManuallyEdited = true
                            },
                            textStyle = MaterialTheme.typography.bodySmall.copy(
                                color = Color(0xFF121815),
                                lineHeight = 20.sp
                            ),
                            minLines = 12,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = PureWhite,
                                unfocusedContainerColor = PureWhite,
                                focusedTextColor = Color(0xFF121815),
                                unfocusedTextColor = Color(0xFF121815),
                                focusedBorderColor = DeepForestGreen,
                                unfocusedBorderColor = Color(0xFFD5DFD9),
                                cursorColor = DeepForestGreen
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("form_a4_editable_preview")
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Primary CTA: Download / Print A4 PDF (Android PrintManager)
                Button(
                    onClick = triggerPrintA4,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrightLimeGreen,
                        contentColor = DeepForestGreen
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("form_print_a4_pdf_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Print,
                        contentDescription = "Print or Save as PDF",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Print / Save as PDF",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Secondary Actions: Copy Text & Share on WhatsApp
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val copied = A4PrintHelper.copyToClipboard(
                                context = context,
                                label = activeTemplate.titleHindi,
                                text = editableA4Text
                            )
                            onShowMessage(
                                if (copied) "पूरा फॉर्म कॉपी हो गया है!"
                                else if (!com.example.util.SecurityGuard.isCopyPasteAllowed()) {
                                    com.example.util.SecurityGuard.COPY_BLOCKED_MESSAGE_HINDI
                                } else {
                                    "कॉपी नहीं हो पाया"
                                }
                            )
                        },
                        border = BorderStroke(1.dp, colors.cardBorder),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("form_copy_text_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Copy Text",
                            tint = colors.headingAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Copy Text",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.headingAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = {
                            A4PrintHelper.shareOnWhatsApp(
                                context = context,
                                text = editableA4Text
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.whatsappBg,
                            contentColor = colors.whatsappFg
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .border(1.dp, colors.whatsappFg.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .testTag("form_share_whatsapp_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = "Share on WhatsApp",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "WhatsApp Share",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                // 4th Action: Open Official Portal
                OutlinedButton(
                    onClick = {
                        ExternalIntentHelper.openOfficialPortal(context, activeTemplate.officialPortalUrl)
                    },
                    border = BorderStroke(1.dp, colors.headingAccent.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("form_open_official_portal_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = "Open Official Portal",
                        tint = colors.headingAccent,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Open Official Portal (${activeTemplate.officialPortalLabel})",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun FullA4PreviewDialog(
    titleHindi: String,
    bodyText: String,
    onDismiss: () -> Unit,
    onPrintA4Pdf: () -> Unit
) {
    val colors = LocalTarapurColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.cardSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.testTag("full_a4_preview_dialog"),
        title = {
            Column {
                Text(
                    text = "A4 प्रिंट प्रीव्यू",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = titleHindi,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkSecondary
                )
            }
        },
        text = {
            Surface(
                color = PureWhite,
                shape = RoundedCornerShape(12.dp),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .border(1.5.dp, DeepForestGreen.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp)
                ) {
                    Text(
                        text = titleHindi,
                        style = MaterialTheme.typography.titleSmall,
                        color = DeepForestGreen,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "तारापुर, मुंगेर, बिहार - 813221",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF4F6358)
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        thickness = 1.5.dp,
                        color = DeepForestGreen
                    )
                    Text(
                        text = bodyText,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFF111111),
                            lineHeight = 20.sp
                        )
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onPrintA4Pdf,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrightLimeGreen,
                    contentColor = DeepForestGreen
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("preview_dialog_print_btn")
            ) {
                Icon(
                    imageVector = Icons.Filled.Print,
                    contentDescription = "Print or Save as PDF",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Print / Save as PDF",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.height(48.dp)
            ) {
                Text("Close", color = colors.inkSecondary, fontWeight = FontWeight.Bold)
            }
        }
    )
}
