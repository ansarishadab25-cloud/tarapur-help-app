package com.example.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import android.util.Log
import androidx.core.content.ContextCompat
import kotlin.math.roundToInt

/**
 * Privacy-safe, 100% free foreground GPS tracker using Android LocationManager.
 * Immediately triggers an active one-shot fix (API 30+) on both GPS and Network providers
 * so indoor phones share their real coordinates quickly, then keeps updating every ~10 seconds
 * while explicitly enabled by the user for an ACCEPTED active task.
 */
class LiveLocationTracker {

    private var locationManager: LocationManager? = null
    private var activeListener: LocationListener? = null
    private var lastDispatchedMillis: Long = 0L

    @SuppressLint("MissingPermission")
    fun startTracking(
        context: Context,
        intervalMs: Long = 10_000L,
        onLocationUpdate: (lat: Double, lng: Double) -> Unit,
        onError: (String) -> Unit
    ): Boolean {
        stopTracking()

        val appContext = context.applicationContext
        if (!hasLocationPermission(appContext)) {
            onError("लाइव लोकेशन के लिए लोकेशन अनुमति (Permission) ज़रूरी है।")
            return false
        }

        val manager = appContext.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        if (manager == null) {
            onError("इस फ़ोन पर GPS सेवा उपलब्ध नहीं है।")
            return false
        }

        val gpsEnabled = runCatching { manager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)
        val networkEnabled = runCatching { manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)
        val passiveEnabled = runCatching { manager.isProviderEnabled(LocationManager.PASSIVE_PROVIDER) }.getOrDefault(false)

        if (!gpsEnabled && !networkEnabled && !passiveEnabled) {
            onError("कृपया फ़ोन का GPS / लोकेशन चालू करें।")
            return false
        }

        locationManager = manager
        lastDispatchedMillis = 0L

        fun emitIfValid(loc: Location?, force: Boolean = false) {
            if (loc == null || !loc.latitude.isFinite() || !loc.longitude.isFinite()) return
            if (loc.latitude !in -90.0..90.0 || loc.longitude !in -180.0..180.0) return
            val now = System.currentTimeMillis()
            if (force || now - lastDispatchedMillis >= 8_000L || lastDispatchedMillis == 0L) {
                lastDispatchedMillis = now
                onLocationUpdate(loc.latitude, loc.longitude)
            }
        }

        // 1. Emit freshest last-known fix right away if available
        val bestLastKnown = listOfNotNull(
            if (gpsEnabled) runCatching { manager.getLastKnownLocation(LocationManager.GPS_PROVIDER) }.getOrNull() else null,
            if (networkEnabled) runCatching { manager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER) }.getOrNull() else null,
            runCatching { manager.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER) }.getOrNull()
        ).maxByOrNull { it.time }
        if (bestLastKnown != null) {
            emitIfValid(bestLastKnown, force = true)
        }

        // 2. Actively request an immediate fresh hardware/network fix on Android 11+ (critical indoors)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val executor = ContextCompat.getMainExecutor(appContext)
            if (networkEnabled) {
                runCatching {
                    manager.getCurrentLocation(LocationManager.NETWORK_PROVIDER, null, executor) { loc ->
                        emitIfValid(loc, force = lastDispatchedMillis == 0L)
                    }
                }.onFailure { Log.w(TAG, "getCurrentLocation NETWORK failed", it) }
            }
            if (gpsEnabled) {
                runCatching {
                    manager.getCurrentLocation(LocationManager.GPS_PROVIDER, null, executor) { loc ->
                        emitIfValid(loc, force = lastDispatchedMillis == 0L)
                    }
                }.onFailure { Log.w(TAG, "getCurrentLocation GPS failed", it) }
            }
        }

        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                emitIfValid(location, force = false)
            }

            override fun onLocationChanged(locations: MutableList<Location>) {
                locations.lastOrNull()?.let { emitIfValid(it, force = false) }
            }

            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
        }

        activeListener = listener

        var attachedAny = false
        if (gpsEnabled) {
            runCatching {
                manager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    intervalMs,
                    0f,
                    listener,
                    Looper.getMainLooper()
                )
                attachedAny = true
            }.onFailure { Log.w(TAG, "Unable to attach GPS_PROVIDER", it) }
        }
        if (networkEnabled) {
            runCatching {
                manager.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER,
                    intervalMs,
                    0f,
                    listener,
                    Looper.getMainLooper()
                )
                attachedAny = true
            }.onFailure { Log.w(TAG, "Unable to attach NETWORK_PROVIDER", it) }
        }
        if (!attachedAny && passiveEnabled) {
            runCatching {
                manager.requestLocationUpdates(
                    LocationManager.PASSIVE_PROVIDER,
                    intervalMs,
                    0f,
                    listener,
                    Looper.getMainLooper()
                )
                attachedAny = true
            }.onFailure { Log.w(TAG, "Unable to attach PASSIVE_PROVIDER", it) }
        }

        if (!attachedAny) {
            stopTracking()
            onError("GPS अपडेट शुरू नहीं हो सके। फ़ोन की Location सेटिंग्स जाँचें।")
            return false
        }

        return true
    }

    fun stopTracking() {
        val mgr = locationManager
        val listener = activeListener
        if (mgr != null && listener != null) {
            runCatching { mgr.removeUpdates(listener) }
        }
        activeListener = null
        locationManager = null
        lastDispatchedMillis = 0L
    }

    companion object {
        private const val TAG = "LiveLocationTracker"

        fun hasLocationPermission(context: Context): Boolean {
            val fine = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            val coarse = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            return fine || coarse
        }

        fun calculateDistanceMeters(
            lat1: Double,
            lng1: Double,
            lat2: Double,
            lng2: Double
        ): Float {
            val results = FloatArray(1)
            Location.distanceBetween(lat1, lng1, lat2, lng2, results)
            return results[0].coerceAtLeast(0f)
        }

        fun formatDistanceHindi(distanceMeters: Float, isViewerCreator: Boolean): String {
            val subject = if (isViewerCreator) "मददगार" else "काम की जगह"
            return if (distanceMeters < 1000f) {
                val meters = distanceMeters.roundToInt().coerceAtLeast(1)
                "$subject अभी $meters m दूर है"
            } else {
                val km = distanceMeters / 1000f
                val formatted = String.format(java.util.Locale.US, "%.1f", km)
                "$subject अभी $formatted km दूर है"
            }
        }

        fun formatUpdatedAgo(updatedAtMillis: Long?, nowMillis: Long = System.currentTimeMillis()): String {
            if (updatedAtMillis == null || updatedAtMillis <= 0L) return "GPS का इंतज़ार..."
            val diffSec = ((nowMillis - updatedAtMillis) / 1000L).coerceAtLeast(0L)
            return when {
                diffSec < 5L -> "अभी अपडेट हुआ"
                diffSec < 60L -> "${diffSec}s पहले"
                diffSec < 3600L -> "${diffSec / 60L}m पहले"
                else -> "${diffSec / 3600L}h पहले"
            }
        }
    }
}
