package com.example.ui.components

import android.annotation.SuppressLint
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalPolice
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.PinDrop
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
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
import kotlin.math.roundToInt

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
    val filteredLandmarks = remember(selectedCategory) {
        if (selectedCategory == TarapurMapCategory.ALL) {
            TarapurMapServicesData.LANDMARKS
        } else {
            TarapurMapServicesData.LANDMARKS.filter { it.category == selectedCategory }
        }
    }

    var selectedLandmark by remember {
        mutableStateOf(
            filteredLandmarks.firstOrNull() ?: TarapurMapServicesData.LANDMARKS.first()
        )
    }

    LaunchedEffect(selectedCategory) {
        if (filteredLandmarks.none { it.id == selectedLandmark.id }) {
            filteredLandmarks.firstOrNull()?.let { selectedLandmark = it }
        }
    }

    // Live interactive Google Map by default when online, with 1-tap toggle to All-Pins Interactive Canvas (works offline too)
    var useLiveGoogleMap by remember(isOnline) { mutableStateOf(isOnline) }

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
                            text = "तारापुर सेवा मानचित्र (Google Maps)",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Tarapur, Munger • PIN 813221 • ${filteredLandmarks.size} Verified Landmarks",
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
                                locationQuery = selectedLandmark.mapQuery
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
                            contentDescription = "Open in Google Maps app",
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Dual Map Mode Toggle: Live Google Maps vs All Tarapur Pins Map
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = if (useLiveGoogleMap) BrightLimeGreen else ForestCardDark,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                1.dp,
                                if (useLiveGoogleMap) BrightLimeGreen else ForestElevated,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { useLiveGoogleMap = true }
                            .testTag("tarapur_map_mode_google")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Map,
                                contentDescription = "Live Google Maps",
                                tint = if (useLiveGoogleMap) DeepForestGreen else BrightLimeGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Live Google Map",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (useLiveGoogleMap) DeepForestGreen else PureWhite,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    Surface(
                        color = if (!useLiveGoogleMap) BrightLimeGreen else ForestCardDark,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                1.dp,
                                if (!useLiveGoogleMap) BrightLimeGreen else ForestElevated,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { useLiveGoogleMap = false }
                            .testTag("tarapur_map_mode_pins")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PinDrop,
                                contentDescription = "All Tarapur Pins Map",
                                tint = if (!useLiveGoogleMap) DeepForestGreen else BrightLimeGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "All 813221 Pins",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (!useLiveGoogleMap) DeepForestGreen else PureWhite,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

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

            // Main Scrollable Map + Selected Info Card + Landmark Directory
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Interactive Map Viewport
                item {
                    Surface(
                        color = colors.cardSurface,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .border(1.5.dp, colors.limeTintBorder, RoundedCornerShape(20.dp))
                            .clip(RoundedCornerShape(20.dp))
                            .testTag("tarapur_map_viewport")
                    ) {
                        if (useLiveGoogleMap && isOnline) {
                            LiveGoogleMapEmbedView(
                                landmark = selectedLandmark,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            InteractiveTarapurPinCanvas(
                                landmarks = filteredLandmarks,
                                selectedLandmark = selectedLandmark,
                                onSelectLandmark = { selectedLandmark = it },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }

                // Selected Landmark Detailed Action Card
                item {
                    SelectedLandmarkInfoCard(
                        landmark = selectedLandmark,
                        onCall = { ExternalIntentHelper.dialHelpline(context, selectedLandmark.phone) },
                        onDirections = {
                            ExternalIntentHelper.openGoogleMapsTurnByTurn(
                                context = context,
                                latitude = selectedLandmark.latitude,
                                longitude = selectedLandmark.longitude,
                                label = selectedLandmark.nameEnglish
                            )
                        }
                    )
                }

                // Directory Heading
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Tap Landmark to Focus Pin (${filteredLandmarks.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.headingAccent,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "PIN 813221",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkSecondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Clickable Landmark Cards List
                items(items = filteredLandmarks, key = { it.id }) { landmark ->
                    val isSelected = landmark.id == selectedLandmark.id
                    TarapurLandmarkListItem(
                        landmark = landmark,
                        isSelected = isSelected,
                        onSelect = { selectedLandmark = landmark },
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

                item {
                    Spacer(Modifier.navigationBarsPadding().height(12.dp))
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun LiveGoogleMapEmbedView(
    landmark: TarapurMapLandmark,
    modifier: Modifier = Modifier
) {
    val embedUrl = remember(landmark.id) {
        val query = Uri.encode("${landmark.nameEnglish}, Tarapur, Munger, Bihar 813221")
        "https://maps.google.com/maps?q=${landmark.latitude},${landmark.longitude}+($query)&hl=hi&z=16&ie=UTF8&iwloc=B&output=embed"
    }

    Box(modifier = modifier) {
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.loadWithOverviewMode = true
                    settings.useWideViewPort = true
                    settings.builtInZoomControls = true
                    settings.displayZoomControls = false
                    settings.cacheMode = WebSettings.LOAD_DEFAULT
                    webViewClient = WebViewClient()
                    webChromeClient = WebChromeClient()
                    loadUrl(embedUrl)
                }
            },
            update = { webView ->
                if (webView.tag != embedUrl) {
                    webView.tag = embedUrl
                    webView.loadUrl(embedUrl)
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Subtle live pin label overlay
        Surface(
            color = DeepForestGreen.copy(alpha = 0.9f),
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
                .border(1.dp, BrightLimeGreen.copy(alpha = 0.6f), RoundedCornerShape(50))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = BrightLimeGreen,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = landmark.nameEnglish,
                    style = MaterialTheme.typography.labelSmall,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun InteractiveTarapurPinCanvas(
    landmarks: List<TarapurMapLandmark>,
    selectedLandmark: TarapurMapLandmark,
    onSelectLandmark: (TarapurMapLandmark) -> Unit,
    modifier: Modifier = Modifier
) {
    // Bounding box tightly framing Tarapur town (813221)
    val minLat = 25.1038
    val maxLat = 25.1095
    val minLng = 86.6510
    val maxLng = 86.6572

    BoxWithConstraints(
        modifier = modifier
            .background(Color(0xFF142A1E))
            .testTag("tarapur_interactive_pin_canvas")
    ) {
        val boxW = maxWidth
        val boxH = maxHeight

        // Styled Tarapur Town Road Grid (SH-22 Sultanganj-Deoghar Road, Thana Rd, Block Rd)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Subtle geographic grid lines
            val gridColor = Color(0xFF1F3E2D)
            for (i in 1..5) {
                val x = w * i / 6f
                drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1.5f)
            }
            for (j in 1..4) {
                val y = h * j / 5f
                drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.5f)
            }

            // Main Highway SH-22 (Sultanganj - Tarapur - Deoghar Road)
            drawLine(
                color = Color(0xFF3A6B4C),
                start = Offset(w * 0.16f, h * 0.08f),
                end = Offset(w * 0.86f, h * 0.90f),
                strokeWidth = 14f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = BrightLimeGreen.copy(alpha = 0.55f),
                start = Offset(w * 0.16f, h * 0.08f),
                end = Offset(w * 0.86f, h * 0.90f),
                strokeWidth = 2.5f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))
            )

            // Cross Road: Hospital Road -> Shahid Chowk -> Block Campus
            drawLine(
                color = Color(0xFF2D533C),
                start = Offset(w * 0.12f, h * 0.56f),
                end = Offset(w * 0.90f, h * 0.42f),
                strokeWidth = 10f,
                cap = StrokeCap.Round
            )

            // Gazipur / Nagar Panchayat Road
            drawLine(
                color = Color(0xFF274A36),
                start = Offset(w * 0.24f, h * 0.20f),
                end = Offset(w * 0.54f, h * 0.88f),
                strokeWidth = 8f,
                cap = StrokeCap.Round
            )
        }

        // Town Label Badge
        Surface(
            color = DeepForestGreen.copy(alpha = 0.88f),
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
                .border(1.dp, BrightLimeGreen.copy(alpha = 0.5f), RoundedCornerShape(50))
        ) {
            Text(
                text = "Tarapur 813221 • SH-22 & Shahid Chowk (Tap any Pin)",
                style = MaterialTheme.typography.labelSmall,
                color = BrightLimeGreen,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }

        // Plotted Interactive Pins for all filtered landmarks
        landmarks.forEach { landmark ->
            val normX = ((landmark.longitude - minLng) / (maxLng - minLng)).coerceIn(0.08, 0.92).toFloat()
            val normY = (1.0 - (landmark.latitude - minLat) / (maxLat - minLat)).coerceIn(0.16, 0.88).toFloat()
            val isSelected = landmark.id == selectedLandmark.id
            val pinColor = categoryPinColor(landmark.category)
            val pinSize = if (isSelected) 38.dp else 30.dp

            Box(
                modifier = Modifier
                    .offset {
                        val pxX = (boxW.toPx() * normX - pinSize.toPx() / 2f).roundToInt()
                        val pxY = (boxH.toPx() * normY - pinSize.toPx() / 2f).roundToInt()
                        IntOffset(pxX, pxY)
                    }
                    .size(pinSize)
                    .clip(CircleShape)
                    .background(if (isSelected) BrightLimeGreen else pinColor)
                    .border(
                        width = if (isSelected) 3.dp else 1.5.dp,
                        color = PureWhite,
                        shape = CircleShape
                    )
                    .clickable { onSelectLandmark(landmark) }
                    .testTag("tarapur_canvas_pin_${landmark.id}"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryPinIcon(landmark.category),
                    contentDescription = landmark.nameEnglish,
                    tint = if (isSelected) DeepForestGreen else PureWhite,
                    modifier = Modifier.size(if (isSelected) 20.dp else 15.dp)
                )
            }
        }
    }
}

@Composable
private fun SelectedLandmarkInfoCard(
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
            .border(1.5.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
            .testTag("tarapur_selected_landmark_card")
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

            // 1-Tap Call & 1-Tap Google Maps Directions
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
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("tarapur_map_call_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Call,
                        contentDescription = "Call Helpline",
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = landmark.phoneLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onDirections,
                    border = BorderStroke(1.5.dp, colors.headingAccent),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("tarapur_map_directions_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Directions,
                        contentDescription = "Google Maps Directions",
                        tint = colors.headingAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Directions (रास्ता)",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun TarapurLandmarkListItem(
    landmark: TarapurMapLandmark,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onCall: () -> Unit,
    onDirections: () -> Unit
) {
    val colors = LocalTarapurColors.current
    val accent = categoryPinColor(landmark.category)

    Surface(
        color = if (isSelected) colors.limeTintBg else colors.cardSurface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) colors.limeTintBorder else colors.cardBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onSelect)
            .testTag("tarapur_map_list_item_${landmark.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryPinIcon(landmark.category),
                    contentDescription = landmark.nameEnglish,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = landmark.nameHindi,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.inkPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = landmark.address,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = landmark.phoneLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
            IconButton(
                onClick = onCall,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Call,
                    contentDescription = "Call ${landmark.nameEnglish}",
                    tint = colors.headingAccent,
                    modifier = Modifier.size(19.dp)
                )
            }
            IconButton(
                onClick = onDirections,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Directions,
                    contentDescription = "Directions to ${landmark.nameEnglish}",
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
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
