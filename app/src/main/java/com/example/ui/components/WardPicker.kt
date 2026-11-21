package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.TarapurConstants
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LocalTarapurColors

@Composable
fun WardDropdownField(
    selectedWard: String,
    onSelectWard: (String) -> Unit,
    label: String = "Tarapur Ward / Area (PIN 813221)",
    placeholder: String = "Select your Ward (01–17) or Rural / Gram Panchayat",
    testTag: String = "ward_dropdown_field",
    modifier: Modifier = Modifier
) {
    val colors = LocalTarapurColors.current
    var showPicker by remember { mutableStateOf(false) }

    if (showPicker) {
        WardPickerBottomSheet(
            selectedWard = selectedWard,
            includeAllOption = false,
            onDismiss = { showPicker = false },
            onSelectWard = { picked ->
                onSelectWard(picked)
                showPicker = false
            }
        )
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = colors.inkPrimary,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(6.dp))
        Surface(
            color = colors.subtleSurface,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
                .clip(RoundedCornerShape(14.dp))
                .clickable { showPicker = true }
                .testTag(testTag)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.limeTintBg)
                        .border(1.dp, colors.limeTintBorder, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = "Selected Tarapur ward",
                        tint = colors.limeTintFg,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    if (selectedWard.isBlank()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.inkTertiary
                        )
                    } else {
                        val englishPart = selectedWard.substringBefore(" (").trim()
                        val hindiPart = selectedWard.substringAfter(" (", "").removeSuffix(")").trim()
                        Text(
                            text = englishPart,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.inkPrimary,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (hindiPart.isNotBlank()) {
                            Text(
                                text = hindiPart,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = "Open Tarapur 17-ward dropdown",
                    tint = colors.headingAccent,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WardPickerBottomSheet(
    selectedWard: String,
    includeAllOption: Boolean = false,
    allOptionLabel: String = "All Areas",
    onDismiss: () -> Unit,
    onSelectWard: (String) -> Unit
) {
    val colors = LocalTarapurColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }

    val filteredAreas = remember(searchQuery, includeAllOption, allOptionLabel) {
        val q = searchQuery.trim().lowercase()
        val base = if (includeAllOption) {
            listOf(allOptionLabel) + TarapurConstants.AREAS
        } else {
            TarapurConstants.AREAS
        }
        if (q.isEmpty()) base else base.filter { it.lowercase().contains(q) }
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
                .padding(horizontal = 18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Select Tarapur Ward / Area",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Tarapur Nagar Panchayat • 17 Wards • PIN ${TarapurConstants.PIN_CODE} • Pop. ${TarapurConstants.NAGAR_PANCHAYAT_POPULATION}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkSecondary
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("ward_picker_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close ward selector",
                        tint = colors.inkSecondary
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = "Search ward no., mohalla, or Hindi name...",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkTertiary
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search wards",
                        tint = colors.headingAccent,
                        modifier = Modifier.size(19.dp)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Clear ward search",
                                tint = colors.inkSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = colors.inkPrimary,
                    unfocusedTextColor = colors.inkPrimary,
                    focusedContainerColor = colors.subtleSurface,
                    unfocusedContainerColor = colors.subtleSurface,
                    focusedBorderColor = colors.headingAccent,
                    unfocusedBorderColor = colors.cardBorder,
                    cursorColor = colors.headingAccent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ward_picker_search_input")
            )

            Spacer(Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                contentPadding = PaddingValues(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(filteredAreas, key = { _, item -> item }) { idx, area ->
                    val isSelected = selectedWard.equals(area, ignoreCase = true)
                    WardOptionRow(
                        area = area,
                        isSelected = isSelected,
                        isAllOption = includeAllOption && area == allOptionLabel,
                        onClick = { onSelectWard(area) },
                        testTag = "ward_option_$idx"
                    )
                }
            }
        }
    }
}

@Composable
private fun WardOptionRow(
    area: String,
    isSelected: Boolean,
    isAllOption: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val colors = LocalTarapurColors.current
    val badgeText = when {
        isAllOption -> "ALL"
        area.startsWith("Ward ") -> area.substringBefore(":").trim()
        else -> "RURAL"
    }
    val remainder = when {
        isAllOption -> "All 17 Wards & Tarapur Block Villages"
        area.startsWith("Ward ") -> area.substringAfter(":").trim()
        else -> area
    }
    val englishTitle = remainder.substringBefore(" (").trim()
    val hindiSubtitle = remainder.substringAfter(" (", "").removeSuffix(")").trim()

    Surface(
        color = if (isSelected) colors.primaryActionBg else colors.subtleSurface,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) BrightLimeGreen else colors.cardBorder,
                shape = RoundedCornerShape(14.dp)
            )
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = if (isSelected) {
                    if (colors.isDark) DeepForestGreen else BrightLimeGreen
                } else {
                    colors.limeTintBg
                },
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) {
                        if (colors.isDark) BrightLimeGreen else DeepForestGreen
                    } else {
                        colors.limeTintFg
                    },
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = englishTitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isSelected) colors.primaryActionFg else colors.inkPrimary,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                )
                if (hindiSubtitle.isNotBlank()) {
                    Text(
                        text = hindiSubtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) {
                            colors.primaryActionFg.copy(alpha = 0.85f)
                        } else {
                            colors.inkSecondary
                        }
                    )
                }
            }
            if (isSelected) {
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Selected",
                    tint = colors.primaryActionFg,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
