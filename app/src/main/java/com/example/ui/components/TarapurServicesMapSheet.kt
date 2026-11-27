package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalPolice
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.TarapurMapCategory
import com.example.data.TarapurMapLandmark
import com.example.data.TarapurMapServicesData
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestCardDark
import com.example.ui.theme.ForestElevated
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import com.example.util.ExternalIntentHelper

@Suppress("UNUSED_PARAMETER")
@Composable
fun TarapurServicesMapScreen(
    isOnline: Boolean,
    initialCategory: TarapurMapCategory = TarapurMapCategory.ALL,
    onNavigateBack: () -> Unit
) {
    BackHandler(onBack = onNavigateBack)

    val context = LocalContext.current
    val colors = LocalTarapurColors.current

    var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredLandmarks = remember(selectedCategory, searchQuery) {
        val byCategory = if (selectedCategory == TarapurMapCategory.ALL) {
            TarapurMapServicesData.LANDMARKS
        } else {
            TarapurMapServicesData.LANDMARKS.filter { it.category == selectedCategory }
        }
        val cleanQuery = searchQuery.trim()
        if (cleanQuery.isBlank()) {
            byCategory
        } else {
            byCategory.filter { landmark ->
                landmark.nameHindi.contains(cleanQuery, ignoreCase = true) ||
                    landmark.nameEnglish.contains(cleanQuery, ignoreCase = true) ||
                    landmark.address.contains(cleanQuery, ignoreCase = true) ||
                    landmark.highlights.contains(cleanQuery, ignoreCase = true) ||
                    landmark.category.label.contains(cleanQuery, ignoreCase = true)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas)
            .testTag("tarapur_services_map_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
        ) {
            // Deep Forest Green Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                    .background(DeepForestGreen)
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(ForestElevated)
                            .testTag("tarapur_map_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "तारापुर प्रमुख स्थान व रास्ता",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Tarapur (PIN 813221) • ${filteredLandmarks.size} Verified Locations",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrightLimeGreen,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = {
                            ExternalIntentHelper.openGoogleMapsDirections(
                                context = context,
                                locationQuery = "Tarapur, Munger, Bihar 813221"
                            )
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(ForestElevated)
                            .testTag("tarapur_map_open_external_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.OpenInBrowser,
                            contentDescription = "Open Tarapur in Google Maps app",
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Fast Search Field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = "Search Hospital, Thana, Block, BDO, NP, SBI, Post...",
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.65f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search locations",
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(19.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Clear search",
                                    tint = PureWhite.copy(alpha = 0.8f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite,
                        focusedContainerColor = ForestCardDark,
                        unfocusedContainerColor = ForestCardDark,
                        focusedBorderColor = BrightLimeGreen,
                        unfocusedBorderColor = ForestElevated,
                        cursorColor = BrightLimeGreen
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tarapur_map_search_input")
                )

                Spacer(Modifier.height(10.dp))

                // Category Filter Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TarapurMapCategory.entries.forEach { cat ->
                        val selected = selectedCategory == cat
                        FilterChip(
                            selected = selected,
                            onClick = { selectedCategory = cat },
                            label = {
                                Text(
                                    text = cat.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrightLimeGreen,
                                selectedLabelColor = DeepForestGreen,
                                containerColor = ForestElevated,
                                labelColor = PureWhite
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = PureWhite.copy(alpha = 0.2f),
                                selectedBorderColor = BrightLimeGreen
                            ),
                            modifier = Modifier.testTag("tarapur_map_cat_${cat.id}")
                        )
                    }
                }
            }

            // Clean, Fast Directory List of Tarapur (PIN 813221) Essential Locations
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("tarapur_locations_list"),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Surface(
                        color = colors.limeTintBg,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, colors.limeTintBorder, RoundedCornerShape(14.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = "Tarapur PIN 813221",
                                tint = colors.limeTintFg,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Hospital • Police/SDPO • Block/CO/BDO/SDO/DCLR • Nagar Panchayat • 7 Banks & India Post — 1-Tap Call व Google Maps रास्ता",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.limeTintFg,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (filteredLandmarks.isEmpty()) {
                    item {
                        Surface(
                            color = colors.cardSurface,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, colors.cardBorder, RoundedCornerShape(16.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "कोई स्थान नहीं मिला",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.inkPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "कृपया सर्च हटाकर सभी Tarapur 813221 स्थान देखें।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(items = filteredLandmarks, key = { it.id }) { landmark ->
                        TarapurLocationCard(
                            landmark = landmark,
                            onCall = { ExternalIntentHelper.dialHelpline(context, landmark.phone) },
                            onDirections = {
                                ExternalIntentHelper.openGoogleMapsTurnByTurn(
                                    context = context,
                                    latitude = landmark.latitude,
                                    longitude = landmark.longitude,
                                    label = landmark.nameEnglish
                                )
                            }
                        )
                    }
                }

                item {
                    Spacer(Modifier.navigationBarsPadding().height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun TarapurLocationCard(
    landmark: TarapurMapLandmark,
    onCall: () -> Unit,
    onDirections: () -> Unit
) {
    val colors = LocalTarapurColors.current
    val accent = categoryPinColor(landmark.category)

    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(20.dp))
            .testTag("tarapur_map_card_${landmark.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(accent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = categoryPinIcon(landmark.category),
                        contentDescription = landmark.category.label,
                        tint = PureWhite,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = accent.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "${landmark.category.label} • ${landmark.category.hindiLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = landmark.nameHindi,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.inkPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = landmark.nameEnglish,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = "Address",
                    tint = colors.headingAccent,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = landmark.address,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkPrimary,
                    fontWeight = FontWeight.Medium
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = "Timings",
                    tint = colors.inkSecondary,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = landmark.timings,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkSecondary
                )
            }

            Text(
                text = landmark.highlights,
                style = MaterialTheme.typography.labelSmall,
                color = colors.headingAccent,
                fontWeight = FontWeight.SemiBold
            )

            // 1-Tap Call & 1-Tap "Google Maps me Rasta Dekhein"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onCall,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryActionBg,
                        contentColor = colors.primaryActionFg
                    ),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(0.9f)
                        .heightIn(min = 48.dp)
                        .testTag("tarapur_map_call_${landmark.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Call,
                        contentDescription = "Call ${landmark.nameEnglish}",
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = landmark.phoneLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }

                OutlinedButton(
                    onClick = onDirections,
                    border = BorderStroke(1.5.dp, colors.headingAccent),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1.1f)
                        .heightIn(min = 48.dp)
                        .testTag("tarapur_map_directions_${landmark.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Directions,
                        contentDescription = "Google Maps directions to ${landmark.nameEnglish}",
                        tint = colors.headingAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Google Maps me Rasta Dekhein",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

private fun categoryPinIcon(category: TarapurMapCategory): ImageVector = when (category) {
    TarapurMapCategory.HOSPITAL -> Icons.Filled.LocalHospital
    TarapurMapCategory.POLICE -> Icons.Filled.LocalPolice
    TarapurMapCategory.BLOCK_GOV -> Icons.Filled.AccountBalance
    TarapurMapCategory.NAGAR_PANCHAYAT -> Icons.Filled.LocationCity
    TarapurMapCategory.BANKS_POST -> Icons.Filled.AccountBalance
    TarapurMapCategory.CSC_SEVA -> Icons.Filled.Computer
    TarapurMapCategory.ALL -> Icons.Filled.LocationOn
}

private fun categoryPinColor(category: TarapurMapCategory): Color = when (category) {
    TarapurMapCategory.HOSPITAL -> Color(0xFFC62828)
    TarapurMapCategory.POLICE -> Color(0xFF1565C0)
    TarapurMapCategory.BLOCK_GOV -> Color(0xFF1B5E20)
    TarapurMapCategory.NAGAR_PANCHAYAT -> Color(0xFF00695C)
    TarapurMapCategory.BANKS_POST -> Color(0xFFEF6C00)
    TarapurMapCategory.CSC_SEVA -> Color(0xFF6A1B9A)
    TarapurMapCategory.ALL -> DeepForestGreen
}
