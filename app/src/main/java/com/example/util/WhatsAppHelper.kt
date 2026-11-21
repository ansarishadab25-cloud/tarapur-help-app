package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object WhatsAppHelper {
    fun openWhatsAppChat(
        context: Context,
        rawPhoneNumber: String,
        taskTitle: String,
        area: String
    ) {
        val digits = rawPhoneNumber.filter { it.isDigit() }
        val normalizedPhone = when {
            digits.length == 10 -> "91$digits"
            digits.length >= 11 -> digits
            else -> "919800001122"
        }
        val message = "Namaste! I saw your task \"$taskTitle\" ($area, Tarapur 813221) on Tarapur Help & Seva. I would like to help."
        launchWhatsApp(context, normalizedPhone, message)
    }

    fun openHelplineWhatsApp(
        context: Context,
        rawPhoneNumber: String,
        message: String = "Namaste! Main Tarapur (813221) ka niwasi hoon. Nagar Panchayat civic seva / shikayat ke sambandh me sahayata chahiye."
    ) {
        val digits = rawPhoneNumber.filter { it.isDigit() }
        val normalizedPhone = when {
            digits.length == 10 -> "91$digits"
            digits.length >= 11 -> digits
            else -> "919401674074"
        }
        launchWhatsApp(context, normalizedPhone, message)
    }

    private fun launchWhatsApp(
        context: Context,
        normalizedPhone: String,
        message: String
    ) {
        val uri = Uri.parse("https://wa.me/$normalizedPhone?text=${Uri.encode(message)}")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(
                context,
                "No app found to open WhatsApp link (wa.me/$normalizedPhone)",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
