package com.example.ui.components

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.net.http.SslError
import android.text.TextUtils
import android.view.MotionEvent
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.data.TarapurConstants
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import org.json.JSONObject

/**
 * 100% Free OpenStreetMap + Leaflet interactive location preview/picker for Tarapur (813221).
 * Note: Exact GPS coordinates are NOT written to public Firestore task documents; only the
 * selected Tarapur Ward / Gram Panchayat name is saved for privacy.
 */
@Composable
fun TarapurLocationPickerCard(
    selectedArea: String,
    height: Dp = 250.dp,
    onLocationFeedback: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = LocalTarapurColors.current
    val (wardLat, wardLng) = remember(selectedArea) { approximateTarapurWardCoords(selectedArea) }
    var centerLat by remember(wardLat, wardLng) { mutableDoubleStateOf(wardLat) }
    var centerLng by remember(wardLat, wardLng) { mutableDoubleStateOf(wardLng) }
    var usingGps by remember(wardLat, wardLng) { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            val loc = getLastKnownLocationSafe(context)
            if (loc != null && loc.latitude.isFinite() && loc.longitude.isFinite()) {
                centerLat = loc.latitude
                centerLng = loc.longitude
                usingGps = true
                onLocationFeedback("आपकी लोकेशन मैप पर सेट हो गई! नीचे से वार्ड भी जाँच लें।")
            } else {
                onLocationFeedback("GPS सिग्नल नहीं मिला — नीचे से अपना वार्ड चुन लें।")
            }
        } else {
            onLocationFeedback("लोकेशन अनुमति नहीं मिली — आप नीचे से अपना वार्ड चुन सकते हैं।")
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(22.dp))
            .border(1.2.dp, colors.cardBorder, RoundedCornerShape(22.dp))
            .background(Color(0xFF1A2F26))
            .testTag("wizard_location_map_card")
    ) {
        TarapurStyledFallbackMapCanvas(
            modifier = Modifier.fillMaxSize(),
            isDark = true
        )

        PickerLeafletWebView(
            lat = centerLat,
            lng = centerLng,
            label = TarapurConstants.shortAreaLabel(selectedArea),
            interactive = true,
            modifier = Modifier.fillMaxSize()
        )

        // Floating Center Pin (matching clean picker design)
        Box(
            modifier = Modifier.align(Alignment.Center),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.LocationOn,
                contentDescription = "Selected area pin",
                tint = Color(0xFFD32F2F),
                modifier = Modifier
                    .padding(bottom = 26.dp)
                    .size(44.dp)
            )
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF000000).copy(alpha = 0.35f))
            )
        }

        // Top Floating Bright Lime "Use Current Location" pill button
        Surface(
            color = BrightLimeGreen,
            shape = RoundedCornerShape(50),
            shadowElevation = 4.dp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 12.dp)
                .clip(RoundedCornerShape(50))
                .clickable {
                    val hasFine = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                    val hasCoarse = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                    if (hasFine || hasCoarse) {
                        val loc = getLastKnownLocationSafe(context)
                        if (loc != null && loc.latitude.isFinite() && loc.longitude.isFinite()) {
                            centerLat = loc.latitude
                            centerLng = loc.longitude
                            usingGps = true
                            onLocationFeedback("आपकी लोकेशन मैप पर सेट हो गई!")
                        } else {
                            onLocationFeedback("GPS बंद या सिग्नल कमज़ोर है — नीचे से अपना वार्ड चुन लें।")
                        }
                    } else {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                }
                .testTag("wizard_use_current_location_btn")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.MyLocation,
                    contentDescription = "Use Current Location",
                    tint = DeepForestGreen,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (usingGps) "लोकेशन अपडेट हो गई ✓" else "मेरी लोकेशन लें",
                    style = MaterialTheme.typography.labelMedium,
                    color = DeepForestGreen,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        // Bottom Ward Badge
        Surface(
            color = DeepForestGreen.copy(alpha = 0.90f),
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp)
                .border(1.dp, BrightLimeGreen.copy(alpha = 0.45f), RoundedCornerShape(50))
        ) {
            Text(
                text = "📍 ${TarapurConstants.compactAreaTitle(selectedArea)}",
                style = MaterialTheme.typography.labelSmall,
                color = BrightLimeGreen,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }
    }
}

/**
 * Compact non-interactive map preview used on the Task Preview and Task Posted Success screens.
 * Renders a crisp styled Tarapur road-grid canvas beneath a lightweight OSM Leaflet tile map so
 * it still looks polished when offline.
 */
@Composable
fun TarapurMiniMapPreviewCard(
    area: String,
    height: Dp = 175.dp,
    showCommunityPins: Boolean = false,
    modifier: Modifier = Modifier
) {
    val (lat, lng) = remember(area) { approximateTarapurWardCoords(area) }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(20.dp))
            .background(if (showCommunityPins) Color(0xFFE7F2EA) else Color(0xFF1A2E3A))
    ) {
        TarapurStyledFallbackMapCanvas(
            modifier = Modifier.fillMaxSize(),
            isDark = !showCommunityPins,
            showDecorativePins = showCommunityPins
        )

        if (!showCommunityPins) {
            PickerLeafletWebView(
                lat = lat,
                lng = lng,
                label = TarapurConstants.shortAreaLabel(area),
                interactive = false,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Subtle center pin
        Box(
            modifier = Modifier.align(Alignment.Center),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.LocationOn,
                contentDescription = "Task area",
                tint = Color(0xFFD32F2F),
                modifier = Modifier
                    .padding(bottom = 20.dp)
                    .size(38.dp)
            )
        }

        Surface(
            color = DeepForestGreen.copy(alpha = 0.88f),
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp)
        ) {
            Text(
                text = "तारापुर • ${TarapurConstants.shortAreaLabel(area)} (813221)",
                style = MaterialTheme.typography.labelSmall,
                color = BrightLimeGreen,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun TarapurStyledFallbackMapCanvas(
    modifier: Modifier = Modifier,
    isDark: Boolean,
    showDecorativePins: Boolean = false
) {
    val bgTop = if (isDark) Color(0xFF1C303D) else Color(0xFFE3F2EC)
    val bgBottom = if (isDark) Color(0xFF12232B) else Color(0xFFD2E9DA)
    val roadMain = if (isDark) Color(0xFF395866) else PureWhite.copy(alpha = 0.90f)
    val roadSub = if (isDark) Color(0xFF28424F) else PureWhite.copy(alpha = 0.60f)
    val ringColor = BrightLimeGreen.copy(alpha = if (isDark) 0.22f else 0.35f)

    Canvas(
        modifier = modifier.background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
    ) {
        val w = size.width
        val h = size.height

        // Subtle local streets
        for (i in 1..6) {
            val y = h * (i / 7f)
            drawLine(roadSub, Offset(0f, y), Offset(w, y + if (i % 2 == 0) -14f else 18f), strokeWidth = 3f)
        }
        for (i in 1..5) {
            val x = w * (i / 6f)
            drawLine(roadSub, Offset(x, 0f), Offset(x + if (i % 2 == 0) 18f else -12f, h), strokeWidth = 3f)
        }

        // Main Tarapur–Shahpur–Sultanpur style curved road paths
        val mainRoad1 = Path().apply {
            moveTo(0f, h * 0.72f)
            cubicTo(w * 0.3f, h * 0.56f, w * 0.62f, h * 0.44f, w, h * 0.28f)
        }
        val mainRoad2 = Path().apply {
            moveTo(w * 0.24f, 0f)
            cubicTo(w * 0.36f, h * 0.35f, w * 0.58f, h * 0.65f, w * 0.74f, h)
        }
        drawPath(mainRoad1, color = roadMain, style = Stroke(width = 9f))
        drawPath(mainRoad2, color = roadMain, style = Stroke(width = 8f))

        // Coverage ring around center
        drawCircle(
            color = ringColor,
            radius = minOf(w, h) * 0.36f,
            center = Offset(w / 2f, h / 2f)
        )
        drawCircle(
            color = BrightLimeGreen.copy(alpha = 0.45f),
            radius = minOf(w, h) * 0.36f,
            center = Offset(w / 2f, h / 2f),
            style = Stroke(width = 2.5f)
        )

        if (showDecorativePins) {
            val points = listOf(
                0.30f to 0.32f, 0.42f to 0.24f, 0.62f to 0.28f,
                0.70f to 0.45f, 0.36f to 0.62f, 0.58f to 0.66f,
                0.24f to 0.50f, 0.66f to 0.60f, 0.48f to 0.35f
            )
            points.forEach { (px, py) ->
                val c = Offset(w * px, h * py)
                drawCircle(color = PureWhite, radius = 9f, center = c)
                drawCircle(color = Color(0xFF2E3192), radius = 6.5f, center = c)
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
private fun PickerLeafletWebView(
    lat: Double,
    lng: Double,
    label: String,
    interactive: Boolean,
    modifier: Modifier = Modifier
) {
    val safeLat = if (lat.isFinite() && lat in -90.0..90.0) lat else TarapurConstants.TARAPUR_DEFAULT_LAT
    val safeLng = if (lng.isFinite() && lng in -180.0..180.0) lng else TarapurConstants.TARAPUR_DEFAULT_LNG
    val safeLabelJs = JSONObject.quote(TextUtils.htmlEncode(label.take(40)))
    var loaded by remember { mutableStateOf(false) }

    val html = remember(safeLat, safeLng, safeLabelJs, interactive) {
        buildPickerLeafletHtml(safeLat, safeLng, safeLabelJs, interactive)
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            WebView(ctx).apply {
                setBackgroundColor(android.graphics.Color.TRANSPARENT)
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = false
                    allowFileAccess = false
                    allowContentAccess = false
                    mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    setSupportZoom(interactive)
                    builtInZoomControls = false
                    displayZoomControls = false
                }
                webChromeClient = WebChromeClient()
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                        return true
                    }

                    override fun onReceivedSslError(view: WebView?, handler: SslErrorHandler?, error: SslError?) {
                        handler?.cancel()
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        loaded = true
                    }
                }
                if (interactive) {
                    setOnTouchListener { v, event ->
                        when (event.actionMasked) {
                            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE ->
                                v.parent?.requestDisallowInterceptTouchEvent(true)
                            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                                v.parent?.requestDisallowInterceptTouchEvent(false)
                        }
                        false
                    }
                } else {
                    setOnTouchListener { _, _ -> true }
                }
                loadDataWithBaseURL(
                    "https://tile.openstreetmap.org",
                    html,
                    "text/html",
                    "UTF-8",
                    null
                )
            }
        },
        update = { view ->
            if (loaded) {
                view.evaluateJavascript(
                    "if (window.movePickerTo) { window.movePickerTo($safeLat, $safeLng); }",
                    null
                )
            }
        },
        onRelease = { view ->
            view.stopLoading()
            view.destroy()
        }
    )
}

private fun buildPickerLeafletHtml(
    lat: Double,
    lng: Double,
    labelJs: String,
    interactive: Boolean
): String {
    val dragJs = if (interactive) "true" else "false"
    return """
        <!DOCTYPE html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
          <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" onerror="this.onerror=null;this.href='https://cdn.jsdelivr.net/npm/leaflet@1.9.4/dist/leaflet.css';" />
          <style>
            html, body, #map {
              margin: 0; padding: 0; width: 100%; height: 100%;
              background: transparent;
              -webkit-user-select: none; user-select: none; -webkit-touch-callout: none;
            }
            .leaflet-container { background: transparent; }
          </style>
        </head>
        <body>
          <div id="map"></div>
          <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
          <script>
            document.addEventListener('contextmenu', function(e) { e.preventDefault(); });
            document.addEventListener('copy', function(e) { e.preventDefault(); });
            document.addEventListener('cut', function(e) { e.preventDefault(); });
            document.addEventListener('selectstart', function(e) { e.preventDefault(); });
            try {
              var map = L.map('map', {
                zoomControl: false,
                attributionControl: false,
                dragging: $dragJs,
                touchZoom: $dragJs,
                scrollWheelZoom: false,
                doubleClickZoom: $dragJs
              }).setView([$lat, $lng], 15);
              L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', { maxZoom: 18 }).addTo(map);
              window.movePickerTo = function(newLat, newLng) {
                if (typeof newLat === 'number' && typeof newLng === 'number' && isFinite(newLat) && isFinite(newLng)) {
                  map.setView([newLat, newLng], 15, { animate: true });
                }
              };
              map.whenReady(function() { map.invalidateSize(); });
              var _label = $labelJs;
            } catch (e) {}
          </script>
        </body>
        </html>
    """.trimIndent()
}

private fun getLastKnownLocationSafe(context: Context): Location? {
    return try {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
        providers.mapNotNull { provider ->
            try {
                if (manager.isProviderEnabled(provider)) manager.getLastKnownLocation(provider) else null
            } catch (_: SecurityException) {
                null
            }
        }.maxByOrNull { it.time }
    } catch (_: Exception) {
        null
    }
}

/**
 * Approximate local neighborhood centers within Tarapur (PIN 813221) so picking a ward
 * smoothly centers the free OpenStreetMap preview without querying any paid geocoding API.
 */
internal fun approximateTarapurWardCoords(area: String): Pair<Double, Double> {
    val baseLat = TarapurConstants.TARAPUR_DEFAULT_LAT
    val baseLng = TarapurConstants.TARAPUR_DEFAULT_LNG
    val wardNum = Regex("Ward\\s+(\\d{1,2})").find(area)?.groupValues?.get(1)?.toIntOrNull()
    return if (wardNum != null && wardNum in 1..17) {
        val offsetLat = ((wardNum % 5) - 2) * 0.0022
        val offsetLng = (((wardNum / 5) % 4) - 1.5) * 0.0025
        (baseLat + offsetLat) to (baseLng + offsetLng)
    } else if (area.startsWith("Rural")) {
        (baseLat - 0.0065) to (baseLng + 0.0055)
    } else {
        baseLat to baseLng
    }
}
