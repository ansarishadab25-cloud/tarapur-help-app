package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object ExternalIntentHelper {

    internal fun isSafeExternalUrl(url: String): Boolean {
        val cleanUrl = url.trim()
        if (cleanUrl.isBlank()) return false
        if (cleanUrl.any { it.isWhitespace() || it.code < 0x20 || it.code == 0x7F }) return false
        val parsed = Uri.parse(cleanUrl)
        val scheme = parsed.scheme?.lowercase()
        val host = parsed.host
        if (scheme != "https" && scheme != "http") return false
        if (host.isNullOrBlank()) return false
        // Reject userinfo phishing patterns such as https://gov.in@evil.example
        if (!parsed.userInfo.isNullOrEmpty()) return false
        return true
    }

    internal fun areValidCoordinates(latitude: Double, longitude: Double): Boolean {
        return latitude.isFinite() &&
            longitude.isFinite() &&
            latitude in -90.0..90.0 &&
            longitude in -180.0..180.0
    }

    fun openOfficialPortal(context: Context, url: String) {
        val cleanUrl = url.trim()
        if (cleanUrl.isBlank()) return
        if (!isSafeExternalUrl(cleanUrl)) {
            Toast.makeText(
                context,
                "Invalid or unsupported portal link.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        val parsed = Uri.parse(cleanUrl)
        val intent = Intent(Intent.ACTION_VIEW, parsed).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(
                context,
                "No browser available to open $cleanUrl",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun dialHelpline(context: Context, rawPhone: String) {
        val cleaned = rawPhone.filter { it.isDigit() || it == '+' }
        if (cleaned.isBlank()) return
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleaned")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(
                context,
                "Unable to open dialer for $cleaned",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun sendShikayatEmail(
        context: Context,
        recipientEmail: String,
        subject: String,
        body: String
    ) {
        val cleanEmail = recipientEmail.trim()
        if (cleanEmail.isBlank()) return
        val mailtoUri = Uri.parse(
            "mailto:${Uri.encode(cleanEmail)}?subject=${Uri.encode(subject)}&body=${Uri.encode(body)}"
        )
        val sendToIntent = Intent(Intent.ACTION_SENDTO, mailtoUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(sendToIntent)
        } catch (_: ActivityNotFoundException) {
            val fallbackIntent = Intent(Intent.ACTION_VIEW, mailtoUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(fallbackIntent)
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(
                    context,
                    "No email app found. Please send email to $cleanEmail",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    fun openSmsComposer(
        context: Context,
        phoneNumber: String,
        body: String
    ) {
        val cleaned = phoneNumber.filter { it.isDigit() || it == '+' }
        if (cleaned.isBlank()) return
        val smsIntent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$cleaned")).apply {
            putExtra("sms_body", body)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(smsIntent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(
                context,
                "SMS app not found. Please send SMS to $cleaned",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun openGoogleMapsDirections(context: Context, locationQuery: String) {
        val cleanQuery = locationQuery.trim()
        if (cleanQuery.isBlank()) return
        val mapsUrl = "https://www.google.com/maps/search/?api=1&query=${Uri.encode(cleanQuery)}"
        openOfficialPortal(context, mapsUrl)
    }

    fun openGoogleMapsTurnByTurn(
        context: Context,
        latitude: Double,
        longitude: Double,
        label: String
    ) {
        if (!areValidCoordinates(latitude, longitude)) {
            Toast.makeText(
                context,
                "Invalid GPS coordinates.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        val destQuery = if (label.isNotBlank()) {
            Uri.encode("$label, Tarapur, Munger, Bihar 813221")
        } else {
            "$latitude,$longitude"
        }
        val directionsUrl =
            "https://www.google.com/maps/dir/?api=1&destination=$latitude,$longitude&destination_place_id=&travelmode=driving&query=$destQuery"
        val geoNavIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("google.navigation:q=$latitude,$longitude")
        ).apply {
            setPackage("com.google.android.apps.maps")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(geoNavIntent)
        } catch (_: Exception) {
            openOfficialPortal(context, directionsUrl)
        }
    }
}
