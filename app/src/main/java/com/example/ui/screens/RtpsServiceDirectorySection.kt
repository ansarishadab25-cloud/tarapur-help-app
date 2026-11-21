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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChildFriendly
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.RtpsDepartmentDirectoryItem
import com.example.data.RtpsDirectoryData
import com.example.data.RtpsQuickAction
import com.example.data.RtpsServiceItem
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestCardDark
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import com.example.util.ExternalIntentHelper

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RtpsServiceDirectorySection() {
    val context = LocalContext.current
    val colors = LocalTarapurColors.current

    var searchQuery by rememberSaveable { mutableStateOf("") }
    // Track manually expanded department IDs (first department open by default for immediate discoverability)
    var expandedDepartmentIds by remember {
        mutableStateOf(setOf(RtpsDirectoryData.DEPARTMENTS.first().id))
    }

    val filteredMatches = remember(searchQuery) {
        RtpsDirectoryData.filterDepartments(searchQuery)
    }
    val isSearching = searchQuery.isNotBlank()
    val totalServicesCount = remember {
        RtpsDirectoryData.DEPARTMENTS.sumOf { it.services.size }
    }
    val matchedServicesCount = remember(filteredMatches) {
        filteredMatches.sumOf { it.matchedServices.size }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Hero Banner + Top Hindi Citizen Tip Box ("महत्वपूर्ण सूचना")
        Surface(
            color = BrightLimeGreen,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("rtps_directory_hero_card")
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(DeepForestGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Badge,
                            contentDescription = "RTPS Service Online Bihar",
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "RTPS / Service Online Bihar",
                            style = MaterialTheme.typography.titleLarge,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "serviceonline.bihar.gov.in • ${RtpsDirectoryData.DEPARTMENTS.size} Vibhag • $totalServicesCount Sevaayein",
                            style = MaterialTheme.typography.labelSmall,
                            color = DeepForestGreen.copy(alpha = 0.85f),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Top Hindi Citizen Tip Box ("महत्वपूर्ण सूचना")
                Surface(
                    color = DeepForestGreen,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rtps_citizen_tip_box")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BrightLimeGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Campaign,
                                    contentDescription = RtpsDirectoryData.CITIZEN_TIP_HEADING,
                                    tint = DeepForestGreen,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = RtpsDirectoryData.CITIZEN_TIP_HEADING,
                                style = MaterialTheme.typography.titleSmall,
                                color = BrightLimeGreen,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        RtpsDirectoryData.CITIZEN_TIPS.forEachIndexed { idx, tip ->
                            Row(
                                verticalAlignment = Alignment.Top,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 6.dp)
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(BrightLimeGreen)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = tip,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PureWhite.copy(alpha = 0.94f),
                                    fontWeight = if (idx == 0) FontWeight.SemiBold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = {
                        ExternalIntentHelper.openOfficialPortal(context, RtpsDirectoryData.PORTAL_URL)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeepForestGreen,
                        contentColor = BrightLimeGreen
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("rtps_open_portal_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.OpenInBrowser,
                        contentDescription = "Open Official RTPS Portal",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Open Official RTPS Portal",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 2. Citizen Quick Action Buttons Card
        Surface(
            color = colors.cardSurface,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, colors.cardBorder, RoundedCornerShape(20.dp))
                .testTag("rtps_quick_actions_card")
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Citizen Quick Actions",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Official RTPS",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(10.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RtpsDirectoryData.QUICK_ACTIONS.forEach { action ->
                        RtpsQuickActionChip(
                            action = action,
                            icon = iconForQuickAction(action.id),
                            onClick = {
                                ExternalIntentHelper.openOfficialPortal(context, action.url)
                            }
                        )
                    }
                }
            }
        }

        // 3. Search Bar ("Seva khojein: Jati, Birth, Ration, Driving License, Bijli, Ayushman, Marriage...")
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(
                    text = "Seva khojein: Jati, Birth, Ration, Driving License, Bijli, Ayushman, Marriage...",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "Search RTPS services",
                    tint = colors.headingAccent
                )
            },
            trailingIcon = {
                if (isSearching) {
                    IconButton(
                        onClick = { searchQuery = "" },
                        modifier = Modifier.testTag("rtps_search_clear")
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
                focusedContainerColor = colors.cardSurface,
                unfocusedContainerColor = colors.cardSurface,
                focusedBorderColor = colors.headingAccent,
                unfocusedBorderColor = colors.cardBorder,
                focusedTextColor = colors.inkPrimary,
                unfocusedTextColor = colors.inkPrimary,
                cursorColor = colors.headingAccent
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("rtps_search_input")
        )

        // 4. Department Directory Header Row + Expand/Collapse All Control
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isSearching) {
                        "Matching Services ($matchedServicesCount)"
                    } else {
                        "Department-wise Service Directory (${RtpsDirectoryData.DEPARTMENTS.size})"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = if (isSearching) {
                        "${filteredMatches.size} vibhag me seva mili"
                    } else {
                        "Kisi bhi vibhag par tap karke sabhi sevaayein dekhein"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkSecondary
                )
            }

            if (!isSearching) {
                val allExpanded = expandedDepartmentIds.size == RtpsDirectoryData.DEPARTMENTS.size
                TextButton(
                    onClick = {
                        expandedDepartmentIds = if (allExpanded) {
                            emptySet()
                        } else {
                            RtpsDirectoryData.DEPARTMENTS.map { it.id }.toSet()
                        }
                    },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("rtps_expand_all_toggle")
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

        // 5. Filtered Expandable Department Accordion Cards (or Empty State)
        if (filteredMatches.isEmpty()) {
            Surface(
                color = colors.cardSurface,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.cardBorder, RoundedCornerShape(20.dp))
                    .testTag("rtps_empty_search_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "No matching services",
                        tint = colors.inkSecondary,
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "\"$searchQuery\" ke liye koi RTPS seva nahi mili",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.inkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Try: Jati, Birth, Ration, Bijli, Driving License, Ayushman, Marriage, Mutation, Labour",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkSecondary
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { searchQuery = "" },
                        border = BorderStroke(1.dp, colors.cardBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("rtps_reset_search_button")
                    ) {
                        Text(
                            text = "Clear Search",
                            color = colors.headingAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                filteredMatches.forEach { match ->
                    val isExpanded = isSearching || expandedDepartmentIds.contains(match.department.id)
                    RtpsDepartmentAccordionCard(
                        department = match.department,
                        visibleServices = match.matchedServices,
                        isSearching = isSearching,
                        expanded = isExpanded,
                        icon = iconForDepartment(match.department.id),
                        onToggleExpand = {
                            if (!isSearching) {
                                expandedDepartmentIds = if (expandedDepartmentIds.contains(match.department.id)) {
                                    expandedDepartmentIds - match.department.id
                                } else {
                                    expandedDepartmentIds + match.department.id
                                }
                            }
                        },
                        onApplyClick = {
                            ExternalIntentHelper.openOfficialPortal(context, match.department.portalUrl)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun RtpsQuickActionChip(
    action: RtpsQuickAction,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = colors.subtleSurface,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .border(1.dp, colors.cardBorder, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("rtps_quick_action_${action.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = action.label,
                tint = colors.headingAccent,
                modifier = Modifier.size(17.dp)
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = action.label,
                style = MaterialTheme.typography.labelMedium,
                color = colors.inkPrimary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun RtpsDepartmentAccordionCard(
    department: RtpsDepartmentDirectoryItem,
    visibleServices: List<RtpsServiceItem>,
    isSearching: Boolean,
    expanded: Boolean,
    icon: ImageVector,
    onToggleExpand: () -> Unit,
    onApplyClick: () -> Unit
) {
    val colors = LocalTarapurColors.current
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "rtps_dept_arrow_${department.id}"
    )

    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (expanded) 1.5.dp else 1.dp,
                color = if (expanded) colors.limeTintBorder else colors.cardBorder,
                shape = RoundedCornerShape(20.dp)
            )
            .testTag("rtps_dept_card_${department.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Accordion Header (min 48dp+ touch target)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !isSearching, onClick = onToggleExpand)
                    .padding(14.dp)
                    .testTag("rtps_dept_header_${department.id}"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(if (colors.isDark) colors.limeTintBg else DeepForestGreen)
                        .then(
                            if (colors.isDark) {
                                Modifier.border(1.dp, colors.limeTintBorder, RoundedCornerShape(13.dp))
                            } else {
                                Modifier
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = department.departmentName,
                        tint = BrightLimeGreen,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = department.departmentName,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.inkPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = department.shortHindiTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.width(8.dp))

                Column(horizontalAlignment = Alignment.End) {
                    Surface(
                        color = colors.limeTintBg,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.border(1.dp, colors.limeTintBorder, RoundedCornerShape(8.dp))
                    ) {
                        Text(
                            text = if (isSearching) {
                                "${visibleServices.size} match"
                            } else {
                                "${department.services.size} ${if (department.services.size == 1) "seva" else "seva"}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.limeTintFg,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    if (!isSearching) {
                        Spacer(Modifier.height(4.dp))
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = if (expanded) "Collapse ${department.departmentName}" else "Expand ${department.departmentName}",
                            tint = colors.headingAccent,
                            modifier = Modifier
                                .size(22.dp)
                                .rotate(arrowRotation)
                        )
                    }
                }
            }

            // Expandable Services Body + "Apply on Official RTPS Portal" Button
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                exit = shrinkVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = colors.cardBorder)
                    Spacer(Modifier.height(2.dp))

                    visibleServices.forEachIndexed { idx, service ->
                        RtpsServiceBulletRow(
                            index = idx + 1,
                            service = service
                        )
                    }

                    Spacer(Modifier.height(4.dp))

                    Button(
                        onClick = onApplyClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primaryActionBg,
                            contentColor = colors.primaryActionFg
                        ),
                        shape = RoundedCornerShape(13.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("rtps_dept_apply_${department.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.OpenInBrowser,
                            contentDescription = "Apply on Official RTPS Portal",
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = "Apply on Official RTPS Portal",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RtpsServiceBulletRow(
    index: Int,
    service: RtpsServiceItem
) {
    val colors = LocalTarapurColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colors.subtleSurface)
            .border(1.dp, colors.cardBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 11.dp, vertical = 9.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 1.dp)
                .size(22.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(if (colors.isDark) ForestCardDark else DeepForestGreen),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$index",
                style = MaterialTheme.typography.labelSmall,
                color = BrightLimeGreen,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = service.name,
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkPrimary,
                fontWeight = FontWeight.SemiBold
            )
            if (service.badge != null) {
                Spacer(Modifier.height(4.dp))
                Surface(
                    color = BrightLimeGreen,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = service.badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = DeepForestGreen,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

private fun iconForQuickAction(id: String): ImageVector = when (id) {
    "register_login" -> Icons.Filled.Login
    "track_status" -> Icons.Filled.TrackChanges
    "download_certificate" -> Icons.Filled.Download
    "know_eligibility" -> Icons.Filled.VerifiedUser
    else -> Icons.Filled.Gavel
}

private fun iconForDepartment(id: String): ImageVector = when (id) {
    "general_admin" -> Icons.Filled.AccountBalance
    "planning_dev" -> Icons.Filled.ChildFriendly
    "home_dept" -> Icons.Filled.Security
    "food_consumer" -> Icons.Filled.ShoppingBasket
    "energy_bijli" -> Icons.Filled.Bolt
    "health_dept" -> Icons.Filled.LocalHospital
    "revenue_land" -> Icons.Filled.Landscape
    "prohibition_registration" -> Icons.Filled.Gavel
    "transport_parivahan" -> Icons.Filled.DirectionsCar
    "labour_migrant" -> Icons.Filled.Engineering
    "agriculture_weights" -> Icons.Filled.Scale
    "tourism_dept" -> Icons.Filled.Hotel
    "environment_forest" -> Icons.Filled.Forest
    else -> Icons.Filled.WorkOutline
}
