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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AppRegistration
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TravelExplore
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
import com.example.data.BiharBhumiCategory
import com.example.data.BiharBhumiServiceItem
import com.example.data.HindiGuideStep
import com.example.data.JameenDirectoryData
import com.example.data.OfficialLandPortalTile
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestCardDark
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import com.example.util.ExternalIntentHelper

@Composable
fun JameenPortalDirectorySection() {
    val context = LocalContext.current
    val colors = LocalTarapurColors.current

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var expandedCategoryIds by remember {
        mutableStateOf(setOf(JameenDirectoryData.BIHAR_BHUMI_CATEGORIES.first().id))
    }

    val filteredCategories = remember(searchQuery) {
        JameenDirectoryData.filterBiharBhumiCategories(searchQuery)
    }
    val isSearching = searchQuery.isNotBlank()

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. TOP QUICK-LAUNCH OFFICIAL LAND PORTALS GRID (6 .gov.in portals + Parimarjan Plus)
        Surface(
            color = BrightLimeGreen,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("jameen_quick_portals_hero")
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
                            imageVector = Icons.Filled.Landscape,
                            contentDescription = "बिहार सरकार जमीन पोर्टल",
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "बिहार सरकार जमीन पोर्टल (.gov.in)",
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "सभी 6 आधिकारिक भूमि पोर्टल • जिला मुंगेर • अंचल तारापुर",
                            style = MaterialTheme.typography.labelSmall,
                            color = DeepForestGreen.copy(alpha = 0.85f),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // 2-Column Quick-Launch Grid for all 6 official portals
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    JameenDirectoryData.OFFICIAL_LAND_PORTALS.chunked(2).forEach { rowPortals ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowPortals.forEach { portal ->
                                OfficialLandPortalGridTile(
                                    portal = portal,
                                    icon = iconForLandPortal(portal.id),
                                    onClick = {
                                        ExternalIntentHelper.openOfficialPortal(context, portal.url)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Keep Parimarjan Plus direct portal launch button intact right below the 6-grid
                Surface(
                    color = PureWhite,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            ExternalIntentHelper.openOfficialPortal(
                                context,
                                JameenDirectoryData.PARIMARJAN_PLUS_URL
                            )
                        }
                        .testTag("jameen_parimarjan_plus_quick_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(DeepForestGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoFixHigh,
                                contentDescription = "परिमार्जन प्लस",
                                tint = BrightLimeGreen,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "परिमार्जन प्लस (Parimarjan Plus)",
                                style = MaterialTheme.typography.labelLarge,
                                color = DeepForestGreen,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "ऑनलाइन जमाबंदी त्रुटि सुधार • parimarjanplus.bihar.gov.in",
                                style = MaterialTheme.typography.labelSmall,
                                color = DeepForestGreen.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.OpenInBrowser,
                            contentDescription = "Open Parimarjan Plus",
                            tint = DeepForestGreen,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // 2. BIHAR BHUMI COMPLETE DIRECTORY (Search + Quick Login/Grievance + 4 Expandable Hindi Categories)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "बिहार भूमि — संपूर्ण सेवा डायरेक्टरी",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "biharbhumi.bihar.gov.in/Biharbhumi/",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkSecondary
                    )
                }
            }

            // Quick Buttons: नागरिक लॉगिन & जन शिकायत पोर्टल
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        ExternalIntentHelper.openOfficialPortal(
                            context,
                            JameenDirectoryData.BIHAR_BHUMI_URL
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryActionBg,
                        contentColor = colors.primaryActionFg
                    ),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("bihar_bhumi_citizen_login_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Login,
                        contentDescription = "नागरिक लॉगिन",
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "नागरिक लॉगिन",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = {
                        ExternalIntentHelper.openOfficialPortal(
                            context,
                            JameenDirectoryData.BIHAR_BHUMI_URL
                        )
                    },
                    border = BorderStroke(1.2.dp, colors.limeTintBorder),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("bihar_bhumi_jan_shikayat_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Campaign,
                        contentDescription = "जन शिकायत पोर्टल",
                        tint = colors.headingAccent,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "जन शिकायत पोर्टल",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Hindi Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = "जमीन सेवा खोजें: म्यूटेशन, ई-मापी, कैथी, परिमार्जन, लगान, नक्शा...",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "जमीन सेवा खोजें",
                        tint = colors.headingAccent
                    )
                },
                trailingIcon = {
                    if (isSearching) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier.testTag("jameen_search_clear")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "खोज हटाएं",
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
                    .testTag("jameen_search_input")
            )

            // 4 Expandable Hindi Category Cards (or empty state)
            if (filteredCategories.isEmpty()) {
                Surface(
                    color = colors.cardSurface,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.cardBorder, RoundedCornerShape(18.dp))
                        .testTag("jameen_search_empty")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "कोई सेवा नहीं मिली",
                            tint = colors.inkSecondary,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "\"$searchQuery\" के लिए कोई जमीन सेवा नहीं मिली",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.inkPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "खोजें: म्यूटेशन, जमाबंदी, परिमार्जन, लगान, LPC, ई-मापी, कैथी, RCMS, कॉज लिस्ट",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkSecondary
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { searchQuery = "" },
                            border = BorderStroke(1.dp, colors.cardBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("jameen_search_reset_button")
                        ) {
                            Text(
                                text = "खोज रीसेट करें",
                                color = colors.headingAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            } else {
                filteredCategories.forEach { match ->
                    val expanded = isSearching || expandedCategoryIds.contains(match.category.id)
                    BiharBhumiCategoryAccordionCard(
                        category = match.category,
                        visibleServices = match.matchedServices,
                        isSearching = isSearching,
                        expanded = expanded,
                        icon = iconForBhumiCategory(match.category.id),
                        onToggleExpand = {
                            if (!isSearching) {
                                expandedCategoryIds = if (expandedCategoryIds.contains(match.category.id)) {
                                    expandedCategoryIds - match.category.id
                                } else {
                                    expandedCategoryIds + match.category.id
                                }
                            }
                        },
                        onOpenServiceUrl = { url ->
                            ExternalIntentHelper.openOfficialPortal(context, url)
                        }
                    )
                }
            }
        }

        // 3. बिहार भू-अभिलेख — सत्यापित प्रति (Public Login + Dashboard + 4-Step Guide)
        BhuAbhilekhCertifiedCopyCard(
            onOpenPublicLogin = {
                ExternalIntentHelper.openOfficialPortal(context, JameenDirectoryData.BHU_ABHILEKH_URL)
            },
            onOpenDashboard = {
                ExternalIntentHelper.openOfficialPortal(
                    context,
                    JameenDirectoryData.BHU_ABHILEKH_DASHBOARD_URL
                )
            }
        )

        // 4. अपना खाता देखें — अधिकार अभिलेख / RoR 2025 (Direct Button + 4-Step Hindi Guide)
        ApnaKhataRorCard(
            onOpenApnaKhata = {
                ExternalIntentHelper.openOfficialPortal(context, JameenDirectoryData.APNA_KHATA_ROR_URL)
            }
        )
    }
}

@Composable
private fun OfficialLandPortalGridTile(
    portal: OfficialLandPortalTile,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = DeepForestGreen,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .heightIn(min = 92.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("jameen_quick_portal_${portal.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(BrightLimeGreen.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = portal.hindiTitle,
                        tint = BrightLimeGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Surface(
                    color = BrightLimeGreen,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = portal.badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = DeepForestGreen,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = portal.hindiTitle,
                style = MaterialTheme.typography.titleSmall,
                color = PureWhite,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 2.dp)
            ) {
                Text(
                    text = portal.englishSubtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = BrightLimeGreen,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Open ${portal.hindiTitle}",
                    tint = BrightLimeGreen,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun BiharBhumiCategoryAccordionCard(
    category: BiharBhumiCategory,
    visibleServices: List<BiharBhumiServiceItem>,
    isSearching: Boolean,
    expanded: Boolean,
    icon: ImageVector,
    onToggleExpand: () -> Unit,
    onOpenServiceUrl: (String) -> Unit
) {
    val colors = LocalTarapurColors.current
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "bhumi_cat_arrow_${category.id}"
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
            .testTag("bhumi_category_card_${category.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header Row (48dp+ touch target)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !isSearching, onClick = onToggleExpand)
                    .padding(14.dp)
                    .testTag("bhumi_category_header_${category.id}"),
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
                        contentDescription = category.hindiTitle,
                        tint = BrightLimeGreen,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = category.hindiTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.inkPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = category.subtitle,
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
                            text = if (isSearching) "${visibleServices.size} मिली" else "${category.services.size} सेवाएं",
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
                            contentDescription = if (expanded) "छिपाएं" else "खोलें",
                            tint = colors.headingAccent,
                            modifier = Modifier
                                .size(22.dp)
                                .rotate(arrowRotation)
                        )
                    }
                }
            }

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
                        BiharBhumiServiceRow(
                            index = idx + 1,
                            service = service,
                            onClick = { onOpenServiceUrl(service.url) }
                        )
                    }

                    Spacer(Modifier.height(4.dp))

                    Button(
                        onClick = { onOpenServiceUrl(category.portalUrl) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primaryActionBg,
                            contentColor = colors.primaryActionFg
                        ),
                        shape = RoundedCornerShape(13.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("bhumi_category_open_${category.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.OpenInBrowser,
                            contentDescription = "बिहार भूमि पोर्टल खोलें",
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = "बिहार भूमि पोर्टल खोलें",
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
private fun BiharBhumiServiceRow(
    index: Int,
    service: BiharBhumiServiceItem,
    onClick: () -> Unit
) {
    val colors = LocalTarapurColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(colors.subtleSurface)
            .border(1.dp, colors.cardBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = service.title,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkPrimary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (service.isNew) {
                    Surface(
                        color = BrightLimeGreen,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "NEW",
                            style = MaterialTheme.typography.labelSmall,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                }
            }
            if (service.directPortalLabel != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = service.directPortalLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.width(6.dp))

        Icon(
            imageVector = Icons.Filled.OpenInBrowser,
            contentDescription = "पोर्टल खोलें",
            tint = colors.headingAccent,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun BhuAbhilekhCertifiedCopyCard(
    onOpenPublicLogin: () -> Unit,
    onOpenDashboard: () -> Unit
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(22.dp))
            .testTag("bhu_abhilekh_certified_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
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
                        imageVector = Icons.Filled.QrCode2,
                        contentDescription = "बिहार भू-अभिलेख सत्यापित प्रति",
                        tint = BrightLimeGreen,
                        modifier = Modifier.size(23.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = colors.limeTintBg,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "डिजिटल हस्ताक्षरित QR Code प्रति",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.limeTintFg,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "बिहार भू-अभिलेख — सत्यापित प्रति",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "bhuabhilekh.bihar.gov.in/bhu-lekh/",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkSecondary
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Direct Buttons: Public Login & Dashboard
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOpenPublicLogin,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryActionBg,
                        contentColor = colors.primaryActionFg
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("bhu_abhilekh_public_login_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Login,
                        contentDescription = "Public Login",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Public Login",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onOpenDashboard,
                    border = BorderStroke(1.2.dp, colors.limeTintBorder),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("bhu_abhilekh_dashboard_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Dashboard,
                        contentDescription = "Dashboard",
                        tint = colors.headingAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Dashboard",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Key Services Box
            Surface(
                color = colors.subtleSurface,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "मुख्य सेवाएं:",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.ExtraBold
                    )
                    JameenDirectoryData.BHU_ABHILEKH_SERVICES.forEach { bullet ->
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = colors.headingAccent,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(15.dp)
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = bullet,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkPrimary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = "सत्यापित प्रति निकालने के 4 आसान चरण:",
                style = MaterialTheme.typography.labelLarge,
                color = colors.headingAccent,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                JameenDirectoryData.BHU_ABHILEKH_STEPS.forEach { step ->
                    CompactHindiGuideStepRow(step = step)
                }
            }
        }
    }
}

@Composable
private fun ApnaKhataRorCard(
    onOpenApnaKhata: () -> Unit
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(22.dp))
            .testTag("apna_khata_ror_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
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
                        imageVector = Icons.Filled.MenuBook,
                        contentDescription = "अपना खाता देखें अधिकार अभिलेख RoR 2025",
                        tint = BrightLimeGreen,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = colors.limeTintBg,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "RoR 2025 • ऑनलाइन खतियान",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.limeTintFg,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "अपना खाता देखें — अधिकार अभिलेख / RoR 2025",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "land.bihar.gov.in/Ror2025/RoR.aspx",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkSecondary
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = "ऑनलाइन खतियान देखने के 4 आसान चरण:",
                style = MaterialTheme.typography.labelLarge,
                color = colors.headingAccent,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                JameenDirectoryData.APNA_KHATA_STEPS.forEach { step ->
                    CompactHindiGuideStepRow(step = step)
                }
            }

            Spacer(Modifier.height(14.dp))

            Button(
                onClick = onOpenApnaKhata,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryActionBg,
                    contentColor = colors.primaryActionFg
                ),
                shape = RoundedCornerShape(13.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("apna_khata_ror_open_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.OpenInBrowser,
                    contentDescription = "अपना खाता देखें (RoR 2025)",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "अपना खाता देखें (RoR 2025 पोर्टल खोलें)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun CompactHindiGuideStepRow(
    step: HindiGuideStep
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
                .size(24.dp)
                .clip(CircleShape)
                .background(BrightLimeGreen),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${step.number}",
                style = MaterialTheme.typography.labelSmall,
                color = DeepForestGreen,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = step.title,
                style = MaterialTheme.typography.labelLarge,
                color = colors.inkPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = step.detail,
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary
            )
        }
    }
}

private fun iconForLandPortal(id: String): ImageVector = when (id) {
    "bihar_bhumi" -> Icons.Filled.AccountBalance
    "bhu_abhilekh" -> Icons.Filled.Description
    "apna_khata_ror" -> Icons.Filled.MenuBook
    "bhu_naksha" -> Icons.Filled.Map
    "bhu_lagan" -> Icons.Filled.ReceiptLong
    else -> Icons.Filled.TravelExplore
}

private fun iconForBhumiCategory(id: String): ImageVector = when (id) {
    "dakhil_kharij" -> Icons.Filled.AppRegistration
    "jamabandi_lagan_lpc" -> Icons.Filled.FactCheck
    "naksha_emapi_kaithi" -> Icons.Filled.Map
    else -> Icons.Filled.Gavel
}
