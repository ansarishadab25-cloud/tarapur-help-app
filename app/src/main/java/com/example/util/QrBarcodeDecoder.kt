package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.NotFoundException
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.EnumMap

enum class QrPayloadType {
    OFFICIAL_BIHAR_GOV_URL,
    WEB_URL,
    DOCUMENT_TEXT
}

data class ScannedQrPayload(
    val rawValue: String,
    val type: QrPayloadType,
    val launchableUrl: String?,
    val hostDisplay: String?,
    val summaryLabel: String
)

object QrBarcodeDecoder {

    private val OFFICIAL_GOV_DOMAINS = listOf(
        ".gov.in",
        ".nic.in",
        "sbpdcl.co.in",
        "nbpdcl.co.in",
        "tarapurnagarpanchayat.in",
        "biharbhumi.bihar.gov.in",
        "serviceonline.bihar.gov.in",
        "lokshikayat.bihar.gov.in",
        "epds.bihar.gov.in",
        "jaankari.bihar.gov.in",
        "digilocker.gov.in",
        "uidai.gov.in"
    )

    private val SUPPORTED_FORMATS = listOf(
        BarcodeFormat.QR_CODE,
        BarcodeFormat.CODE_128,
        BarcodeFormat.CODE_39,
        BarcodeFormat.EAN_13,
        BarcodeFormat.EAN_8,
        BarcodeFormat.UPC_A,
        BarcodeFormat.UPC_E,
        BarcodeFormat.PDF_417,
        BarcodeFormat.DATA_MATRIX,
        BarcodeFormat.AZTEC,
        BarcodeFormat.ITF
    )

    fun parsePayload(rawText: String): ScannedQrPayload {
        val trimmed = rawText.trim()
        val candidateUrl = extractSafeHttpUrl(trimmed)
        if (candidateUrl != null) {
            val host = runCatching { Uri.parse(candidateUrl).host?.lowercase().orEmpty() }.getOrDefault("")
            val isOfficialGov = host.isNotBlank() && OFFICIAL_GOV_DOMAINS.any { domain ->
                if (domain.startsWith(".")) host.endsWith(domain) else host == domain || host.endsWith(".$domain")
            }
            return ScannedQrPayload(
                rawValue = trimmed,
                type = if (isOfficialGov) QrPayloadType.OFFICIAL_BIHAR_GOV_URL else QrPayloadType.WEB_URL,
                launchableUrl = candidateUrl,
                hostDisplay = host.ifBlank { candidateUrl },
                summaryLabel = if (isOfficialGov) {
                    "Official Bihar / Govt Portal Verified"
                } else {
                    "Web Link Detected"
                }
            )
        }
        return ScannedQrPayload(
            rawValue = trimmed,
            type = QrPayloadType.DOCUMENT_TEXT,
            launchableUrl = null,
            hostDisplay = null,
            summaryLabel = "Document / Certificate Barcode Data"
        )
    }

    private fun extractSafeHttpUrl(input: String): String? {
        if (input.isBlank()) return null
        val lower = input.lowercase()
        // Explicitly block dangerous non-web schemes
        if (lower.startsWith("javascript:") ||
            lower.startsWith("file:") ||
            lower.startsWith("content:") ||
            lower.startsWith("intent:")
        ) {
            return null
        }
        val directToken = input.split(Regex("\\s+")).firstOrNull { token ->
            val t = token.lowercase()
            t.startsWith("https://") || t.startsWith("http://")
        }
        if (directToken != null) {
            val parsed = runCatching { Uri.parse(directToken) }.getOrNull()
            if (parsed != null && !parsed.host.isNullOrBlank()) {
                return directToken
            }
        }
        // Support bare domain links printed on posters (e.g. www.serviceonline.bihar.gov.in)
        val bareToken = input.split(Regex("\\s+")).firstOrNull { token ->
            val t = token.lowercase()
            t.startsWith("www.") || t.endsWith(".gov.in") || t.contains(".gov.in/") ||
                t.endsWith(".nic.in") || t.contains(".nic.in/")
        }
        if (bareToken != null && !bareToken.contains(":")) {
            val normalized = "https://$bareToken"
            val parsed = runCatching { Uri.parse(normalized) }.getOrNull()
            if (parsed != null && !parsed.host.isNullOrBlank()) {
                return normalized
            }
        }
        return null
    }

    suspend fun decodeFromImageUri(context: Context, uri: Uri): Result<String> =
        withContext(Dispatchers.Default) {
            try {
                val bitmap = loadSafeSampledBitmap(context, uri, maxDimension = 1600)
                    ?: return@withContext Result.failure(
                        IllegalStateException("Image load nahi ho payi. Kripya clear QR photo chunein.")
                    )
                try {
                    val decoded = decodeBitmap(bitmap)
                    if (!decoded.isNullOrBlank()) {
                        Result.success(decoded)
                    } else {
                        Result.failure(
                            IllegalStateException("Is photo me koi QR code ya barcode nahi mila. Saaf aur seedha photo chunein.")
                        )
                    }
                } finally {
                    bitmap.recycle()
                }
            } catch (e: Throwable) {
                Result.failure(
                    IllegalStateException("QR image scan me samasya aayi: ${e.message ?: "Unknown error"}")
                )
            }
        }

    private fun loadSafeSampledBitmap(context: Context, uri: Uri, maxDimension: Int): Bitmap? {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sampleSize = 1
        val largest = maxOf(bounds.outWidth, bounds.outHeight)
        while (largest / sampleSize > maxDimension) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        return resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        }
    }

    private fun decodeBitmap(bitmap: Bitmap): String? {
        val width = bitmap.width
        val height = bitmap.height
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        val hints = EnumMap<DecodeHintType, Any>(DecodeHintType::class.java).apply {
            put(DecodeHintType.TRY_HARDER, true)
            put(DecodeHintType.POSSIBLE_FORMATS, SUPPORTED_FORMATS)
        }
        val reader = MultiFormatReader().apply { setHints(hints) }

        val source = RGBLuminanceSource(width, height, pixels)
        val normalBitmap = BinaryBitmap(HybridBinarizer(source))
        try {
            return reader.decodeWithState(normalBitmap).text
        } catch (_: NotFoundException) {
            // Try inverted luminance for white-on-dark posters
            reader.reset()
            return try {
                val invertedBitmap = BinaryBitmap(HybridBinarizer(source.invert()))
                reader.decodeWithState(invertedBitmap).text
            } catch (_: NotFoundException) {
                null
            }
        } finally {
            reader.reset()
        }
    }
}
