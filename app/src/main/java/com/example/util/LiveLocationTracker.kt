package com.example.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import android.util.Log
import androidx.core.content.ContextCompat
import kotlin.math.roundToInt

/**
 * Privacy-safe, 100% free foreground GPS tracker using Android LocationManager.
 * Updates every 12 seconds while explicitly enabled by the user for an ACCEPTED active task.
 */
class LiveLocationTracker {

    private var locationManager: LocationManager? = null
    private var activeListener: LocationListener? = null
    private var lastDispatchedMillis: Long = 0L

    @SuppressLint("MissingPermission")
    fun startTracking(
        context: Context,
        intervalMs: Long = 12_000L,
        onLocationUpdate: (lat: Double, lng: Double) -> Unit,
        onError: (String) -> Unit
    ): Boolean {
        stopTracking()

        val appContext = context.applicationContext
        if (!hasLocationPermission(appContext)) {
            onError("Location permission zaroori hai live tracking ke liye.")
            return false
        }

        val manager = appContext.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        if (manager == null) {
            onError("Is device par GPS service uplabdh nahi hai.")
            return false
        }

        val gpsEnabled = runCatching { manager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)
        val networkEnabled = runCatching { manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)

        if (!gpsEnabled && !networkEnabled) {
            onError("Kripya apne phone ka GPS / Location ON karein.")
            return false
        }

        locationManager = manager
        lastDispatchedMillis = 0L

        // Emit freshest last-known location immediately so map pin appears without delay
        val bestLastKnown = listOfNotNull(
            if (gpsEnabled) runCatching { manager.getLastKnownLocation(LocationManager.GPS_PROVIDER) }.getOrNull() else null,
            if (networkEnabled) runCatching { manager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER) }.getOrNull() else null,
            runCatching { manager.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER) }.getOrNull()
        ).maxByOrNull { it.time }

        if (bestLastKnown != null) {
            lastDispatchedMillis = System.currentTimeMillis()
            onLocationUpdate(bestLastKnown.latitude, bestLastKnown.longitude)
        }

        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                val now = System.currentTimeMillis()
                // Throttle Firestore writes to ~10-15s cadence
                if (now - lastDispatchedMillis >= 10_000L || lastDispatchedMillis == 0L) {
                    lastDispatchedMillis = now
                    onLocationUpdate(location.latitude, location.longitude)
                }
            }

            override fun onLocationChanged(locations: MutableList<Location>) {
                locations.lastOrNull()?.let { onLocationChanged(it) }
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

        if (!attachedAny) {
            stopTracking()
            onError("GPS updates shuru nahi ho paye. Phone location settings check karein.")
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
            val subject = if (isViewerCreator) "Helper" else "Task location"
            return if (distanceMeters < 1000f) {
                val meters = distanceMeters.roundToInt().coerceAtLeast(1)
                "$subject abhi $meters m door hai"
            } else {
                val km = distanceMeters / 1000f
                val formatted = String.format(java.util.Locale.US, "%.1f", km)
                "$subject abhi $formatted km door hai"
            }
        }

        fun formatUpdatedAgo(updatedAtMillis: Long?, nowMillis: Long = System.currentTimeMillis()): String {
            if (updatedAtMillis == null || updatedAtMillis <= 0L) return "Waiting for GPS..."
            val diffSec = ((nowMillis - updatedAtMillis) / 1000L).coerceAtLeast(0L)
            return when {
                diffSec < 5L -> "Updated just now"
                diffSec < 60L -> "Updated $diffSec sec ago"
                diffSec < 3600L -> "Updated ${diffSec / 60L} min ago"
                else -> "Updated ${diffSec / 3600L} hr ago"
            }
        }
    }
}
