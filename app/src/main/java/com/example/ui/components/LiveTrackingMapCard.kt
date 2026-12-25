package com.example.ui.components

import android.Manifest
import android.annotation.SuppressLint
import android.net.http.SslError
import android.text.TextUtils
import android.view.MotionEvent
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONObject
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.GpsOff
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.HelperApplication
import com.example.data.TarapurConstants
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LocalTarapurColors
import com.example.util.ExternalIntentHelper
import com.example.util.LiveLocationTracker
import kotlinx.coroutines.delay

/**
 * Privacy-safe, 100% FREE OpenStreetMap + Leaflet Live Tracking Card for ACCEPTED tasks.
 * Visible ONLY to the Task Creator and Accepted Helper on that specific application.
 */
@Composable
fun LiveTaskTrackingCard(
    application: HelperApplication,
    isViewerCreator: Boolean,
    isTrackingThisApp: Boolean,
    onStartTracking: () -> Unit,
    onStopTracking: () -> Unit,
    onPermissionDenied: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = LocalTarapurColors.current
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(application.locationUpdatedAt, isTrackingThisApp) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            onStartTracking()
        } else {
            onPermissionDenied()
        }
    }

    val helperLat = application.helperLat
    val helperLng = application.helperLng
    val creatorLat = application.creatorLat
    val creatorLng = application.creatorLng
    val hasBothCoords = helperLat != null && helperLng != null && creatorLat != null && creatorLng != null
    val hasAnyCoords = (helperLat != null && helperLng != null) || (creatorLat != null && creatorLng != null)

    val distanceBannerText = remember(helperLat, helperLng, creatorLat, creatorLng, isViewerCreator) {
        when {
            hasBothCoords -> {
                val meters = LiveLocationTracker.calculateDistanceMeters(
                    helperLat!!, helperLng!!, creatorLat!!, creatorLng!!
                )
                LiveLocationTracker.formatDistanceHindi(meters, isViewerCreator)
            }
            helperLat != null && helperLng != null -> {
                if (isViewerCreator) {
                    "Helper ki live location mil rahi hai — apni location ON karein exact doori dekhne ke liye"
                } else {
                    "Aapki live location share ho rahi hai — Task Creator ke pin ka intezaar hai"
                }
            }
            creatorLat != null && creatorLng != null -> {
                if (isViewerCreator) {
                    "Aapki task location share ho rahi hai — Helper ke GPS ON karne ka intezaar hai"
                } else {
                    "Task location pin live hai — apna GPS ON karein exact doori dekhne ke liye"
                }
            }
            else -> "Dono me se koi bhi 'Start Live Location' dabakar Tarapur live map par pin dikha sakta hai"
        }
    }

    val updatedAgoText = remember(application.locationUpdatedAt, nowMillis) {
        LiveLocationTracker.formatUpdatedAgo(application.locationUpdatedAt?.toDate()?.time, nowMillis)
    }

    // Destination for 1-tap Google Maps directions (other party's live pin -> fallback to any live pin -> Tarapur center)
    val navDestLat = if (isViewerCreator) {
        helperLat ?: creatorLat ?: TarapurConstants.TARAPUR_DEFAULT_LAT
    } else {
        creatorLat ?: helperLat ?: TarapurConstants.TARAPUR_DEFAULT_LAT
    }
    val navDestLng = if (isViewerCreator) {
        helperLng ?: creatorLng ?: TarapurConstants.TARAPUR_DEFAULT_LNG
    } else {
        creatorLng ?: helperLng ?: TarapurConstants.TARAPUR_DEFAULT_LNG
    }

    Surface(
        color = colors.subtleSurface,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.2.dp,
                color = if (isTrackingThisApp || hasAnyCoords) colors.limeTintBorder else colors.cardBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .testTag("live_tracking_card_${application.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header row: Live Tracking title + Updated X sec ago badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (isTrackingThisApp || hasAnyCoords) BrightLimeGreen else colors.inkTertiary)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = "Live Tracking • OpenStreetMap",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.inkPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Surface(
                    color = colors.cardSurface,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(1.dp, colors.cardBorder, RoundedCornerShape(50))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = "Last location update",
                            tint = colors.headingAccent,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = updatedAgoText,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkSecondary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.testTag("live_tracking_updated_${application.id}")
                        )
                    }
                }
            }

            // Live Distance Banner
            Surface(
                color = if (hasBothCoords) colors.limeTintBg else colors.cardSurface,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (hasBothCoords) colors.limeTintBorder else colors.cardBorder,
                        RoundedCornerShape(12.dp)
                    )
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.MyLocation,
                            contentDescription = "Live distance",
                            tint = if (hasBothCoords) colors.limeTintFg else colors.headingAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = distanceBannerText,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (hasBothCoords) colors.limeTintFg else colors.inkPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.testTag("live_tracking_distance_${application.id}")
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val myOk = if (isViewerCreator) {
                            creatorLat != null && creatorLng != null
                        } else {
                            helperLat != null && helperLng != null
                        }
                        val otherOk = if (isViewerCreator) {
                            helperLat != null && helperLng != null
                        } else {
                            creatorLat != null && creatorLng != null
                        }
                        Surface(
                            color = if (myOk) colors.successBg else colors.subtleSurface,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = if (myOk) "मेरा GPS: चालू ✓" else "मेरा GPS: बंद",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (myOk) colors.successFg else colors.inkSecondary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Surface(
                            color = if (otherOk) colors.successBg else colors.warningBg,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = if (otherOk) {
                                    "दूसरा GPS: मिला ✓"
                                } else {
                                    "दूसरा GPS: इंतज़ार..."
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (otherOk) colors.successFg else colors.warningFg,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            // Embedded OpenStreetMap + Leaflet WebView with offline grid backdrop
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
                    .background(DeepForestGreen)
            ) {
                LiveLeafletMapView(
                    helperLat = helperLat,
                    helperLng = helperLng,
                    creatorLat = creatorLat,
                    creatorLng = creatorLng,
                    helperLabel = application.helperName.ifBlank { "Helper" },
                    taskLabel = TarapurConstants.shortAreaLabel(application.taskArea),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                )
            }

            // Start / Stop Live Location Toggle Button
            Button(
                onClick = {
                    if (isTrackingThisApp) {
                        onStopTracking()
                    } else if (LiveLocationTracker.hasLocationPermission(context)) {
                        onStartTracking()
                    } else {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isTrackingThisApp) colors.errorFg else colors.primaryActionBg,
                    contentColor = if (isTrackingThisApp) androidx.compose.ui.graphics.Color.White else colors.primaryActionFg
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("live_tracking_toggle_${application.id}")
            ) {
                Icon(
                    imageVector = if (isTrackingThisApp) Icons.Filled.GpsOff else Icons.Filled.GpsFixed,
                    contentDescription = if (isTrackingThisApp) "Stop tracking" else "Start live location",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isTrackingThisApp) {
                        "Stop Tracking (लाइव लोकेशन बंद करें)"
                    } else {
                        "Start Live Location (लाइव लोकेशन चालू करें)"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            // 1-Tap Google Maps Directions button
            OutlinedButton(
                onClick = {
                    val dirUrl = "https://www.google.com/maps/dir/?api=1&destination=$navDestLat,$navDestLng"
                    ExternalIntentHelper.openOfficialPortal(context, dirUrl)
                },
                border = BorderStroke(1.dp, colors.limeTintBorder),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("live_tracking_directions_${application.id}")
            ) {
                Icon(
                    imageVector = Icons.Filled.Directions,
                    contentDescription = "Google Maps directions",
                    tint = colors.headingAccent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Google Maps me Rasta Dekhein",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.Bold
                )
            }

            // Privacy assurance note
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "Private GPS notice",
                    tint = colors.inkTertiary,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = "Privacy-Safe: GPS sirf Task Creator aur Accepted Helper ko dikhta hai; Complete hone par automatic band ho jata hai.",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkTertiary
                )
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
private fun LiveLeafletMapView(
    helperLat: Double?,
    helperLng: Double?,
    creatorLat: Double?,
    creatorLng: Double?,
    helperLabel: String,
    taskLabel: String,
    modifier: Modifier = Modifier
) {
    var pageLoaded by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    val latestHelperLat by rememberUpdatedState(helperLat)
    val latestHelperLng by rememberUpdatedState(helperLng)
    val latestCreatorLat by rememberUpdatedState(creatorLat)
    val latestCreatorLng by rememberUpdatedState(creatorLng)

    val safeHelperLabelJs = remember(helperLabel) {
        val cleaned = helperLabel.trim().take(32)
        JSONObject.quote(TextUtils.htmlEncode(cleaned))
    }
    val safeTaskLabelJs = remember(taskLabel) {
        val cleaned = taskLabel.trim().take(32)
        JSONObject.quote(TextUtils.htmlEncode(cleaned))
    }

    val htmlContent = remember(safeHelperLabelJs, safeTaskLabelJs) {
        buildLeafletHtml(
            defaultLat = TarapurConstants.TARAPUR_DEFAULT_LAT,
            defaultLng = TarapurConstants.TARAPUR_DEFAULT_LNG,
            helperLabelJsLiteral = safeHelperLabelJs,
            taskLabelJsLiteral = safeTaskLabelJs
        )
    }

    LaunchedEffect(pageLoaded, helperLat, helperLng, creatorLat, creatorLng) {
        val view = webViewRef ?: return@LaunchedEffect
        if (!pageLoaded) return@LaunchedEffect
        val hLatJs = formatSafeJsCoord(helperLat, -90.0, 90.0)
        val hLngJs = formatSafeJsCoord(helperLng, -180.0, 180.0)
        val cLatJs = formatSafeJsCoord(creatorLat, -90.0, 90.0)
        val cLngJs = formatSafeJsCoord(creatorLng, -180.0, 180.0)
        view.evaluateJavascript(
            "if (window.updateTarapurPins) { window.updateTarapurPins($hLatJs, $hLngJs, $cLatJs, $cLngJs); }",
            null
        )
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                settings.setGeolocationEnabled(false)
                settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                settings.cacheMode = WebSettings.LOAD_DEFAULT
                settings.setSupportZoom(true)
                settings.builtInZoomControls = false
                settings.userAgentString = "TarapurHelpSeva/1.0 (Android; Tarapur Munger Civic App)"
                isLongClickable = false
                isHapticFeedbackEnabled = false
                setOnLongClickListener { true }
                webChromeClient = WebChromeClient()
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): Boolean = true

                    override fun onReceivedSslError(
                        view: WebView?,
                        handler: SslErrorHandler?,
                        error: SslError?
                    ) {
                        handler?.cancel()
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        pageLoaded = true
                        val hLatJs = formatSafeJsCoord(latestHelperLat, -90.0, 90.0)
                        val hLngJs = formatSafeJsCoord(latestHelperLng, -180.0, 180.0)
                        val cLatJs = formatSafeJsCoord(latestCreatorLat, -90.0, 90.0)
                        val cLngJs = formatSafeJsCoord(latestCreatorLng, -180.0, 180.0)
                        view?.evaluateJavascript(
                            "if (window.updateTarapurPins) { window.updateTarapurPins($hLatJs, $hLngJs, $cLatJs, $cLngJs); }",
                            null
                        )
                    }
                }
                setOnTouchListener { v, event ->
                    when (event.actionMasked) {
                        MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                            v.parent?.requestDisallowInterceptTouchEvent(true)
                        }
                        MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                            v.parent?.requestDisallowInterceptTouchEvent(false)
                        }
                    }
                    false
                }
                loadDataWithBaseURL(
                    "https://tile.openstreetmap.org",
                    htmlContent,
                    "text/html",
                    "UTF-8",
                    null
                )
                webViewRef = this
            }
        },
        update = { view ->
            webViewRef = view
            if (pageLoaded) {
                val hLatJs = formatSafeJsCoord(helperLat, -90.0, 90.0)
                val hLngJs = formatSafeJsCoord(helperLng, -180.0, 180.0)
                val cLatJs = formatSafeJsCoord(creatorLat, -90.0, 90.0)
                val cLngJs = formatSafeJsCoord(creatorLng, -180.0, 180.0)
                view.evaluateJavascript(
                    "if (window.updateTarapurPins) { window.updateTarapurPins($hLatJs, $hLngJs, $cLatJs, $cLngJs); }",
                    null
                )
            }
        },
        onRelease = { view ->
            webViewRef = null
            view.stopLoading()
            view.destroy()
        }
    )
}

private fun formatSafeJsCoord(value: Double?, min: Double, max: Double): String {
    return if (value != null && value.isFinite() && value in min..max) {
        value.toString()
    } else {
        "null"
    }
}

private fun buildLeafletHtml(
    defaultLat: Double,
    defaultLng: Double,
    helperLabelJsLiteral: String,
    taskLabelJsLiteral: String
): String {
    return """
        <!DOCTYPE html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
          <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" onerror="this.onerror=null;this.href='https://cdn.jsdelivr.net/npm/leaflet@1.9.4/dist/leaflet.css';" />
          <style>
            html, body, #map {
              margin: 0;
              padding: 0;
              width: 100%;
              height: 100%;
              background: #112A1A;
              font-family: -apple-system, BlinkMacSystemFont, sans-serif;
              -webkit-user-select: none;
              user-select: none;
              -webkit-touch-callout: none;
            }
            .pin-helper {
              width: 30px;
              height: 30px;
              border-radius: 50%;
              background: #B8F25B;
              border: 3px solid #112A1A;
              box-shadow: 0 0 0 6px rgba(184, 242, 91, 0.38), 0 3px 8px rgba(0,0,0,0.45);
              display: flex;
              align-items: center;
              justify-content: center;
              color: #112A1A;
              font-weight: 800;
              font-size: 13px;
            }
            .pin-task {
              width: 30px;
              height: 30px;
              border-radius: 50%;
              background: #C62828;
              border: 3px solid #FFFFFF;
              box-shadow: 0 3px 8px rgba(0,0,0,0.45);
              display: flex;
              align-items: center;
              justify-content: center;
              color: #FFFFFF;
              font-weight: 800;
              font-size: 13px;
            }
            .tarapur-badge {
              position: fixed;
              bottom: 8px;
              left: 8px;
              z-index: 1000;
              background: rgba(17, 42, 26, 0.90);
              color: #B8F25B;
              padding: 4px 9px;
              border-radius: 999px;
              font-size: 11px;
              font-weight: 700;
              border: 1px solid rgba(184, 242, 91, 0.45);
            }
            .recenter-btn {
              position: fixed;
              bottom: 8px;
              right: 8px;
              z-index: 1000;
              background: rgba(17, 42, 26, 0.92);
              color: #FFFFFF;
              border: 1px solid rgba(184, 242, 91, 0.55);
              border-radius: 999px;
              padding: 5px 10px;
              font-size: 11px;
              font-weight: 700;
              cursor: pointer;
            }
            #offline-fallback {
              display: none;
              position: fixed;
              inset: 0;
              background: linear-gradient(180deg, #1A3327 0%, #112A1A 100%);
              color: #F2F7F4;
              align-items: center;
              justify-content: center;
              text-align: center;
              padding: 16px;
              font-size: 13px;
            }
          </style>
        </head>
        <body>
          <div id="map"></div>
          <div class="tarapur-badge">Tarapur Live • OSM</div>
          <button class="recenter-btn" onclick="window.recenterTarapurMap && window.recenterTarapurMap()">दोनों पिन देखें</button>
          <div id="offline-fallback">
            <div>
              <strong style="color:#B8F25B;">Tarapur Live GPS Active</strong><br/>
              <span id="fallback-coords">Center: $defaultLat, $defaultLng</span>
            </div>
          </div>
          <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
          <script>
            ['contextmenu', 'copy', 'cut', 'selectstart'].forEach(function(evt) {
              document.addEventListener(evt, function(e) { e.preventDefault(); }, false);
            });
            var defaultCenter = [$defaultLat, $defaultLng];
            var map = null;
            var helperMarker = null;
            var creatorMarker = null;
            var routeLine = null;
            var hasFittedTwoPins = false;
            var switchedTileFallback = false;
            var lastCoords = { hLat: null, hLng: null, cLat: null, cLng: null };
            var helperAnimFrame = null;

            function smoothMoveMarker(marker, targetLatLng, onStep) {
              if (helperAnimFrame) {
                cancelAnimationFrame(helperAnimFrame);
                helperAnimFrame = null;
              }
              var start = marker.getLatLng();
              var dLat = targetLatLng[0] - start.lat;
              var dLng = targetLatLng[1] - start.lng;
              if (Math.abs(dLat) < 0.000001 && Math.abs(dLng) < 0.000001) {
                marker.setLatLng(targetLatLng);
                if (onStep) onStep(targetLatLng);
                return;
              }
              var duration = 600;
              var startTime = performance.now();
              function tick(now) {
                var t = Math.min(1, (now - startTime) / duration);
                var ease = t < 0.5 ? 2 * t * t : -1 + (4 - 2 * t) * t;
                var cur = [start.lat + dLat * ease, start.lng + dLng * ease];
                marker.setLatLng(cur);
                if (onStep) onStep(cur);
                if (t < 1) {
                  helperAnimFrame = requestAnimationFrame(tick);
                } else {
                  helperAnimFrame = null;
                }
              }
              helperAnimFrame = requestAnimationFrame(tick);
            }

            function initMap() {
              if (map || typeof L === 'undefined') return;
              document.getElementById('offline-fallback').style.display = 'none';
              map = L.map('map', { zoomControl: true, attributionControl: false }).setView(defaultCenter, 14);
              var primaryTiles = L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
                maxZoom: 19
              }).addTo(map);
              var tileErrors = 0;
              primaryTiles.on('tileerror', function() {
                tileErrors += 1;
                if (!switchedTileFallback && tileErrors >= 2) {
                  switchedTileFallback = true;
                  L.tileLayer('https://{s}.basemaps.cartocdn.com/rastertiles/voyager/{z}/{x}/{y}{r}.png', {
                    subdomains: 'abcd',
                    maxZoom: 19
                  }).addTo(map);
                }
              });
              map.whenReady(function() { map.invalidateSize(); });
              if (lastCoords.hLat !== null || lastCoords.cLat !== null) {
                window.updateTarapurPins(lastCoords.hLat, lastCoords.hLng, lastCoords.cLat, lastCoords.cLng);
              }
            }

            if (typeof L === 'undefined') {
              var fallbackScript = document.createElement('script');
              fallbackScript.src = 'https://cdn.jsdelivr.net/npm/leaflet@1.9.4/dist/leaflet.js';
              fallbackScript.onload = initMap;
              fallbackScript.onerror = function() {
                document.getElementById('offline-fallback').style.display = 'flex';
              };
              document.head.appendChild(fallbackScript);
            } else {
              initMap();
            }

            window.recenterTarapurMap = function() {
              if (!map || typeof L === 'undefined') return;
              var pts = [];
              if (helperMarker) pts.push(helperMarker.getLatLng());
              if (creatorMarker) pts.push(creatorMarker.getLatLng());
              if (pts.length === 2) {
                map.fitBounds(L.latLngBounds(pts).pad(0.28), { maxZoom: 16, animate: true });
              } else if (pts.length === 1) {
                map.setView(pts[0], 15, { animate: true });
              } else {
                map.setView(defaultCenter, 14, { animate: true });
              }
            };

            window.updateTarapurPins = function(hLat, hLng, cLat, cLng) {
              lastCoords = { hLat: hLat, hLng: hLng, cLat: cLat, cLng: cLng };
              var fb = document.getElementById('fallback-coords');
              if (fb) {
                fb.innerText = 'Helper: ' + (hLat !== null ? hLat.toFixed(4) + ',' + hLng.toFixed(4) : 'Waiting') +
                               ' | Task: ' + (cLat !== null ? cLat.toFixed(4) + ',' + cLng.toFixed(4) : 'Waiting');
              }
              if (!map || typeof L === 'undefined') return;

              var helperIcon = L.divIcon({
                className: '',
                html: '<div class="pin-helper">H</div>',
                iconSize: [30, 30],
                iconAnchor: [15, 15]
              });
              var taskIcon = L.divIcon({
                className: '',
                html: '<div class="pin-task">T</div>',
                iconSize: [30, 30],
                iconAnchor: [15, 15]
              });

              var points = [];

              if (cLat !== null && cLng !== null) {
                var cPos = [cLat, cLng];
                points.push(cPos);
                if (!creatorMarker) {
                  creatorMarker = L.marker(cPos, { icon: taskIcon }).addTo(map)
                    .bindPopup('<strong>Task:</strong> ' + $taskLabelJsLiteral);
                } else {
                  creatorMarker.setLatLng(cPos);
                }
              }

              if (hLat !== null && hLng !== null) {
                var hPos = [hLat, hLng];
                points.push(hPos);
                if (!helperMarker) {
                  helperMarker = L.marker(hPos, { icon: helperIcon }).addTo(map)
                    .bindPopup('<strong>Helper:</strong> ' + $helperLabelJsLiteral);
                } else {
                  smoothMoveMarker(helperMarker, hPos, function(cur) {
                    if (routeLine && creatorMarker) {
                      var cp = creatorMarker.getLatLng();
                      routeLine.setLatLngs([[cp.lat, cp.lng], cur]);
                    }
                  });
                }
              }

              if (points.length === 2) {
                if (!routeLine) {
                  routeLine = L.polyline(points, {
                    color: '#112A1A',
                    weight: 4,
                    dashArray: '8, 6',
                    opacity: 0.85
                  }).addTo(map);
                } else {
                  routeLine.setLatLngs(points);
                }
                if (!hasFittedTwoPins) {
                  map.fitBounds(L.latLngBounds(points).pad(0.28), { maxZoom: 16, animate: true });
                  hasFittedTwoPins = true;
                }
              } else if (points.length === 1) {
                hasFittedTwoPins = false;
                map.setView(points[0], 15, { animate: true });
              }
            };
          </script>
        </body>
        </html>
    """.trimIndent()
}
