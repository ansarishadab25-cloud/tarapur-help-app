package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.LocalGovtServiceEntry
import com.example.data.SarkariServiceDirectoryData
import com.example.data.ShikayatTarget
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LocalTarapurColors
import com.example.util.ExternalIntentHelper

@Composable
fun SarkariServiceDirectorySection(
    onOpenShikayat: (ShikayatTarget) -> Unit
) {
    val context = LocalContext.current
    val colors = LocalTarapurColors.current

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("All") }
    var expandedIds by remember {
        mutableStateOf(
            setOf(SarkariServiceDirectoryData.SERVICES.first().id)
        )
    }

    val filteredServices = remember(searchQuery, selectedCategory) {
        SarkariServiceDirectoryData.filterServices(searchQuery, selectedCategory)
    }
    val isFiltering = searchQuery.isNotBlank() || selectedCategory != "All"

    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(22.dp))
            .testTag("sarkari_service_directory_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Section Title + Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DeepForestGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccountBalance,
                            contentDescription = "Local Government Service Directory",
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "सरकारी सेवा व फॉर्म डायरेक्टरी",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.inkPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "संपर्क जानकारी • आवश्यक कागजात • डायरेक्ट ऑफिशियल फॉर्म",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkSecondary
                        )
                    }
                }

                Surface(
                    color = BrightLimeGreen,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "${filteredServices.size}/${SarkariServiceDirectoryData.SERVICES.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = DeepForestGreen,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Live Search Input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = "सेवा, कागजात या ऑफिस खोजें (Jati, Mutation, Ration, Bijli, Pension...)",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search local government services",
                        tint = colors.headingAccent
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier.testTag("sarkari_directory_search_clear")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Clear search",
                                tint = colors.inkSecondary
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colors.subtleSurface,
                    unfocusedContainerColor = colors.subtleSurface,
                    focusedBorderColor = colors.headingAccent,
                    unfocusedBorderColor = colors.cardBorder,
                    focusedTextColor = colors.inkPrimary,
                    unfocusedTextColor = colors.inkPrimary,
                    cursorColor = colors.headingAccent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sarkari_directory_search_input")
            )

            // Category Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SarkariServiceDirectoryData.CATEGORIES.forEach { category ->
                    val selected = selectedCategory == category
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCategory = category },
                        label = {
                            Text(
                                text = category,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        },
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
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("sarkari_directory_cat_${category.lowercase().replace(" ", "_")}")
                    )
                }
            }

            // Directory Count + Expand/Collapse Control
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isFiltering) {
                        "${filteredServices.size} सेवाएँ मिलीं"
                    } else {
                        "तारापुर की ${filteredServices.size} प्रमुख स्थानीय सरकारी सेवाएँ"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.Bold
                )

                if (!isFiltering && filteredServices.isNotEmpty()) {
                    val allExpanded = expandedIds.size == filteredServices.size
                    TextButton(
                        onClick = {
                            expandedIds = if (allExpanded) {
                                emptySet()
                            } else {
                                filteredServices.map { it.id }.toSet()
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("sarkari_directory_expand_all")
                    ) {
                        Text(
                            text = if (allExpanded) "Collapse All" else "Expand All",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.headingAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Filtered Service Cards or Empty State
            if (filteredServices.isEmpty()) {
                Surface(
                    color = colors.subtleSurface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.cardBorder, RoundedCornerShape(16.dp))
                        .testTag("sarkari_directory_empty_state")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "No services matched",
                            tint = colors.inkSecondary,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "कोई मेल खाती सरकारी सेवा नहीं मिली",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.inkPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Try: Jati, Aay, Niwas, Ration, Mutation, Bijli, Pension, Birth, Tax",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkSecondary
                        )
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = {
                                searchQuery = ""
                                selectedCategory = "All"
                            },
                            border = BorderStroke(1.dp, colors.cardBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("sarkari_directory_reset_btn")
                        ) {
                            Text(
                                text = "सभी सेवाएँ दिखाएँ",
                                color = colors.headingAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    filteredServices.forEach { service ->
                        val isExpanded = searchQuery.isNotBlank() ||
                            expandedIds.contains(service.id) ||
                            (selectedCategory != "All" && filteredServices.size <= 3)

                        LocalGovtServiceCard(
                            service = service,
                            expanded = isExpanded,
                            canCollapse = searchQuery.isBlank(),
                            onToggleExpand = {
                                expandedIds = if (expandedIds.contains(service.id)) {
                                    expandedIds - service.id
                                } else {
                                    expandedIds + service.id
                                }
                            },
                            onCallClick = { phone ->
                                ExternalIntentHelper.dialHelpline(context, phone)
                            },
                            onEmailShikayatClick = {
                                onOpenShikayat(SarkariServiceDirectoryData.buildShikayatTarget(service))
                            },
                            onOpenFormClick = { url ->
                                ExternalIntentHelper.openOfficialPortal(context, url)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LocalGovtServiceCard(
    service: LocalGovtServiceEntry,
    expanded: Boolean,
    canCollapse: Boolean,
    onToggleExpand: () -> Unit,
    onCallClick: (String) -> Unit,
    onEmailShikayatClick: () -> Unit,
    onOpenFormClick: (String) -> Unit
) {
    val colors = LocalTarapurColors.current
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "service_card_arrow_${service.id}"
    )

    Surface(
        color = colors.subtleSurface,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (expanded) 1.5.dp else 1.dp,
                color = if (expanded) colors.limeTintBorder else colors.cardBorder,
                shape = RoundedCornerShape(18.dp)
            )
            .testTag("sarkari_service_card_${service.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Card Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = canCollapse, onClick = onToggleExpand)
                    .padding(14.dp)
                    .testTag("sarkari_service_header_${service.id}"),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = colors.limeTintBg,
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.border(1.dp, colors.limeTintBorder, RoundedCornerShape(6.dp))
                        ) {
                            Text(
                                text = service.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.limeTintFg,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = service.processingSummary,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = service.titleHindi,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.inkPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = service.titleEnglish,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = service.officeName,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkSecondary
                    )
                }

                if (canCollapse) {
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = if (expanded) "Collapse ${service.titleEnglish}" else "Expand ${service.titleEnglish}",
                        tint = colors.headingAccent,
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .size(22.dp)
                            .rotate(arrowRotation)
                    )
                }
            }

            // Expandable Contact Info + Requirements + Official Form Links
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                exit = shrinkVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = colors.cardBorder)

                    // 1. Local Office & Contact Info
                    Surface(
                        color = colors.cardSurface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.VerifiedUser,
                                    contentDescription = null,
                                    tint = colors.headingAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "स्थानीय संपर्क एवं कार्यालय (Contact Info)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.headingAccent,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Text(
                                text = service.contactOfficer,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = null,
                                    tint = colors.inkSecondary,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(14.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = service.officeAddress,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.inkSecondary
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (!service.contactPhone.isNullOrBlank()) {
                                    OutlinedButton(
                                        onClick = { onCallClick(service.contactPhone) },
                                        border = BorderStroke(1.dp, colors.cardBorder),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("service_call_${service.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Call,
                                            contentDescription = "Call ${service.contactPhone}",
                                            tint = colors.headingAccent,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = "Call ${service.contactPhone}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.headingAccent,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                if (!service.contactEmail.isNullOrBlank()) {
                                    OutlinedButton(
                                        onClick = onEmailShikayatClick,
                                        border = BorderStroke(1.dp, colors.cardBorder),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("service_email_${service.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Email,
                                            contentDescription = "Email ${service.contactEmail}",
                                            tint = colors.headingAccent,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = "Email / शिकायत",
                                            style = MaterialTheme.typography.labelSmall,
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

                    // 2. Application Requirements Checklist
                    Surface(
                        color = colors.cardSurface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Description,
                                    contentDescription = null,
                                    tint = colors.headingAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "आवेदन हेतु आवश्यक कागजात व शर्तें (Requirements)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.headingAccent,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            service.requirements.forEach { req ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = colors.whatsappFg,
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(14.dp)
                                    )
                                    Spacer(Modifier.width(7.dp))
                                    Text(
                                        text = req,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.inkPrimary
                                    )
                                }
                            }
                        }
                    }

                    // 3. Direct Links to Official Forms
                    Button(
                        onClick = { onOpenFormClick(service.officialFormUrl) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrightLimeGreen,
                            contentColor = DeepForestGreen
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("service_form_primary_${service.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.OpenInBrowser,
                            contentDescription = service.officialFormLabel,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = service.officialFormLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    if (!service.secondaryFormLabel.isNullOrBlank() && !service.secondaryFormUrl.isNullOrBlank()) {
                        OutlinedButton(
                            onClick = { onOpenFormClick(service.secondaryFormUrl) },
                            border = BorderStroke(1.dp, colors.headingAccent.copy(alpha = 0.45f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("service_form_secondary_${service.id}")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = service.secondaryFormLabel,
                                tint = colors.headingAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = service.secondaryFormLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.headingAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
