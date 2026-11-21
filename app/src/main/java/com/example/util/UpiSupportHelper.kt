package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.util.Base64
import android.util.Log
import com.example.data.SupportUpiSettings
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import java.io.ByteArrayOutputStream
import kotlin.math.max

object UpiSupportHelper {
    private const val TAG = "UpiSupportHelper"
    private const val TRANSACTION_NOTE = "Support Tarapur Help"
    val QUICK_AMOUNTS = listOf(11, 21, 51, 101)

    /**
     * Builds the exact UPI payment URI:
     * upi://pay?pa=BHARATPE.0104652875@indus&pn=MOHAMMAD%20SHADAB%20AFTAB%20ANSARI&am=<amount>&cu=INR&tn=Support%20Tarapur%20Help
     * When [amountInr] is null/blank, omits `am` so the user can scan and enter any amount in their UPI app.
     */
    fun buildUpiPaymentUri(
        settings: SupportUpiSettings,
        amountInr: String?
    ): String {
        val pa = settings.deepLinkUpiId.trim().ifBlank { SupportUpiSettings.DEFAULT_DEEP_LINK_UPI_ID }
        val pn = Uri.encode(settings.receiverName.trim().ifBlank { SupportUpiSettings.DEFAULT_RECEIVER_NAME })
        val tn = Uri.encode(TRANSACTION_NOTE)
        val cleanAmount = amountInr?.trim()?.filter { it.isDigit() }?.toIntOrNull()?.takeIf { it > 0 }
        return if (cleanAmount != null) {
            "upi://pay?pa=$pa&pn=$pn&am=$cleanAmount&cu=INR&tn=$tn"
        } else {
            "upi://pay?pa=$pa&pn=$pn&cu=INR&tn=$tn"
        }
    }

    /**
     * Launches any installed UPI app (PhonePe, Google Pay, Paytm, BHIM, etc.).
     * Returns true if an activity accepted the intent, false otherwise.
     */
    fun launchUpiApp(context: Context, upiUri: String): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(upiUri)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(intent, "Pay via UPI App (PhonePe / GPay / Paytm)").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(chooser)
                true
            } else {
                // Attempt direct startActivity as fallback on Android 11+ package visibility
                context.startActivity(intent)
                true
            }
        } catch (e: Exception) {
            Log.w(TAG, "No UPI app available to handle deep link: ${e.message}")
            false
        }
    }

    /**
     * Generates a crisp, scannable UPI QR code Bitmap using ZXing.
     */
    fun generateQrBitmap(content: String, sizePx: Int = 512): Bitmap? {
        return try {
            val hints = mapOf(
                EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
                EncodeHintType.MARGIN to 2,
                EncodeHintType.CHARACTER_SET to "UTF-8"
            )
            val bitMatrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
            val width = bitMatrix.width
            val height = bitMatrix.height
            val pixels = IntArray(width * height)
            for (y in 0 until height) {
                val offset = y * width
                for (x in 0 until width) {
                    pixels[offset + x] = if (bitMatrix[x, y]) Color.BLACK else Color.WHITE
                }
            }
            Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
                setPixels(pixels, 0, width, 0, 0, width, height)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to generate QR bitmap", e)
            null
        }
    }

    /**
     * Compresses an Admin-picked QR image from Android Photo Picker into a compact Base64 string
     * safe to store in Firestore (<= 300KB). Zero storage permissions required.
     */
    fun encodeQrUriToBase64(context: Context, imageUri: Uri): String? {
        return try {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(imageUri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            val maxDim = max(boundsOpts.outWidth, boundsOpts.outHeight)
            var sampleSize = 1
            while (maxDim / sampleSize > 900) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = context.contentResolver.openInputStream(imageUri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return null

            val targetMax = 440
            val scale = targetMax.toFloat() / max(decoded.width, decoded.height).coerceAtLeast(1)
            val finalBitmap = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    decoded,
                    (decoded.width * scale).toInt().coerceAtLeast(1),
                    (decoded.height * scale).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                decoded
            }

            val out = ByteArrayOutputStream()
            finalBitmap.compress(Bitmap.CompressFormat.JPEG, 82, out)
            val bytes = out.toByteArray()
            if (finalBitmap != decoded) finalBitmap.recycle()
            decoded.recycle()

            val encoded = Base64.encodeToString(bytes, Base64.NO_WRAP)
            if (encoded.length <= 340_000) encoded else null
        } catch (e: Exception) {
            Log.e(TAG, "Failed to encode custom QR image", e)
            null
        }
    }

    fun decodeBase64ToBitmap(base64: String): Bitmap? {
        if (base64.isBlank()) return null
        return try {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (e: Exception) {
            Log.w(TAG, "Failed to decode custom QR bitmap: ${e.message}")
            null
        }
    }
}
