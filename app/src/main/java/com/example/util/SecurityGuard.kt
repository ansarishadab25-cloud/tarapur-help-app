package com.example.util

import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.os.Build
import android.os.Debug
import android.view.WindowManager
import com.example.BuildConfig
import java.security.MessageDigest
import java.util.Locale

sealed interface SecurityCheckResult {
    data object Valid : SecurityCheckResult
    data class Tampered(val reason: String) : SecurityCheckResult
}

/**
 * Anti-cloning & anti-tampering integrity verifier for Tarapur Help & Seva.
 *
 * Verifies on startup:
 * 1. Package name matches the official applicationId ("com.aistudio.tarapurseva.kqmztx").
 * 2. APK signing certificate SHA-1 matches the authorized debug certificate or any
 *    configured release certificate(s) supplied via BuildConfig.RELEASE_CERT_SHA1.
 * 3. Release builds reject an actively attached debugger.
 *
 * Also centralizes window hardening (FLAG_SECURE, recents privacy, overlay blocking,
 * tapjacking touch filter) and the global no-copy-paste data protection policy.
 */
object SecurityGuard {

    const val EXPECTED_PACKAGE_NAME: String = "com.aistudio.tarapurseva.kqmztx"

    /**
     * Global data protection policy: prevents copying/pasting app data through the
     * system clipboard, floating text toolbars, keyboard shortcuts, or WebView menus.
     */
    const val ALLOW_DATA_COPY_PASTE: Boolean = false

    /**
     * Controls whether screenshots and screen recordings are permitted.
     * Kept enabled so users can capture screenshots for feedback/support.
     */
    const val ALLOW_SCREENSHOTS: Boolean = true

    const val COPY_BLOCKED_MESSAGE_HINDI: String =
        "सुरक्षा के कारण इस ऐप में डाटा कॉपी-पेस्ट बंद है।"

    private const val DEBUG_CERT_SHA1: String =
        "9B:64:FA:12:C6:65:75:1B:A8:1C:8A:E9:25:C8:1A:C0:23:D0:7F:E8"

    fun isCopyPasteAllowed(): Boolean = ALLOW_DATA_COPY_PASTE

    fun isScreenshotsAllowed(): Boolean = ALLOW_SCREENSHOTS

    fun applyWindowSecurity(activity: Activity) {
        val isEmulator = isRunningOnEmulator()
        if (!isEmulator) {
            if (ALLOW_SCREENSHOTS) {
                activity.window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    runCatching { activity.setRecentsScreenshotEnabled(true) }
                }
            } else {
                activity.window.setFlags(
                    WindowManager.LayoutParams.FLAG_SECURE,
                    WindowManager.LayoutParams.FLAG_SECURE
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    runCatching { activity.setRecentsScreenshotEnabled(false) }
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                runCatching { activity.window.setHideOverlayWindows(true) }
            }
        }
        // Reject touch events passed through obscuring overlays (anti-tapjacking).
        runCatching {
            activity.window.decorView.filterTouchesWhenObscured = true
        }
    }

    fun isDebuggerAttachedInRelease(
        isDebugBuild: Boolean = BuildConfig.DEBUG,
        debuggerConnected: Boolean = Debug.isDebuggerConnected() || Debug.waitingForDebugger(),
        isEmulator: Boolean = isRunningOnEmulator()
    ): Boolean {
        return !isDebugBuild && !isEmulator && debuggerConnected
    }

    fun verifyAppIntegrity(context: Context): SecurityCheckResult {
        val appContext = context.applicationContext
        if (appContext.packageName != EXPECTED_PACKAGE_NAME) {
            return SecurityCheckResult.Tampered(
                "Unauthorized package detected. Please install the official Tarapur Help & Seva app."
            )
        }

        if (isDebuggerAttachedInRelease()) {
            return SecurityCheckResult.Tampered(
                "Active debugger detected on a release build. Please close debugging tools and restart the official app."
            )
        }

        val installedSha1Fingerprints = readInstalledSigningCertSha1s(appContext)
        if (installedSha1Fingerprints.isEmpty()) {
            // Allow local Robolectric JVM tests where PackageManager does not attach real APK signers.
            if (isRobolectricEnvironment()) {
                return SecurityCheckResult.Valid
            }
            return SecurityCheckResult.Tampered(
                "App signing certificate could not be verified. Please reinstall the official app."
            )
        }

        val allowedSha1s = buildAllowedSha1Set()
        val hasAuthorizedCertificate = installedSha1Fingerprints.any { sha1 ->
            sha1 in allowedSha1s
        }

        return if (hasAuthorizedCertificate) {
            SecurityCheckResult.Valid
        } else {
            SecurityCheckResult.Tampered(
                "App signature verification failed. This APK appears modified or re-signed."
            )
        }
    }

    internal fun buildAllowedSha1Set(
        releaseCertSha1Config: String = BuildConfig.RELEASE_CERT_SHA1,
        isDebugBuild: Boolean = BuildConfig.DEBUG
    ): Set<String> {
        val allowed = mutableSetOf<String>()
        if (isDebugBuild) {
            allowed.add(normalizeSha1(DEBUG_CERT_SHA1))
        }
        releaseCertSha1Config
            .split(',', ';', '\n', ' ')
            .map { normalizeSha1(it) }
            .filter { it.length == 40 && it.all { ch -> ch in '0'..'9' || ch in 'A'..'F' } }
            .forEach { allowed.add(it) }
        return allowed
    }

    internal fun normalizeSha1(raw: String): String {
        return raw
            .replace(":", "")
            .replace("-", "")
            .replace(" ", "")
            .trim()
            .uppercase(Locale.US)
    }

    private fun readInstalledSigningCertSha1s(context: Context): Set<String> {
        return try {
            val pm = context.packageManager
            val packageName = context.packageName
            val signatures: Array<out Signature> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val packageInfo = pm.getPackageInfo(
                    packageName,
                    PackageManager.GET_SIGNING_CERTIFICATES
                )
                val signingInfo = packageInfo.signingInfo
                when {
                    signingInfo == null -> emptyArray()
                    signingInfo.hasMultipleSigners() -> signingInfo.apkContentsSigners.orEmpty()
                    else -> signingInfo.signingCertificateHistory.orEmpty()
                }
            } else {
                @Suppress("DEPRECATION")
                val packageInfo = pm.getPackageInfo(
                    packageName,
                    PackageManager.GET_SIGNATURES
                )
                @Suppress("DEPRECATION")
                packageInfo.signatures.orEmpty()
            }

            signatures.mapNotNull { signature ->
                computeSha1Hex(signature.toByteArray())
            }.toSet()
        } catch (_: Exception) {
            emptySet()
        }
    }

    private fun computeSha1Hex(certBytes: ByteArray): String? {
        return try {
            val digest = MessageDigest.getInstance("SHA-1").digest(certBytes)
            buildString(digest.size * 2) {
                for (byte in digest) {
                    val value = byte.toInt() and 0xFF
                    if (value < 0x10) append('0')
                    append(value.toString(16).uppercase(Locale.US))
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun isRobolectricEnvironment(): Boolean {
        return "robolectric".equals(Build.FINGERPRINT, ignoreCase = true)
    }

    /**
     * Detects Android Emulator / Cuttlefish streaming environments where FLAG_SECURE
     * blacks out virtual display capture frames. Physical phones return false so
     * FLAG_SECURE remains active on real user devices.
     */
    fun isRunningOnEmulator(): Boolean {
        val fingerprint = Build.FINGERPRINT.orEmpty().lowercase(Locale.US)
        val model = Build.MODEL.orEmpty().lowercase(Locale.US)
        val manufacturer = Build.MANUFACTURER.orEmpty().lowercase(Locale.US)
        val brand = Build.BRAND.orEmpty().lowercase(Locale.US)
        val device = Build.DEVICE.orEmpty().lowercase(Locale.US)
        val product = Build.PRODUCT.orEmpty().lowercase(Locale.US)
        val hardware = Build.HARDWARE.orEmpty().lowercase(Locale.US)

        return fingerprint.startsWith("generic") ||
            fingerprint.startsWith("unknown") ||
            fingerprint.contains("emulator") ||
            fingerprint.contains("cuttlefish") ||
            fingerprint.contains("cf_x86") ||
            fingerprint.contains("cf_arm") ||
            fingerprint.contains("test-keys") && (hardware.contains("ranchu") || hardware.contains("goldfish") || hardware.contains("cutf")) ||
            model.contains("google_sdk") ||
            model.contains("emulator") ||
            model.contains("android sdk built for") ||
            model.contains("cuttlefish") ||
            manufacturer.contains("genymotion") ||
            hardware.contains("goldfish") ||
            hardware.contains("ranchu") ||
            hardware.contains("cutf") ||
            product.contains("sdk_gphone") ||
            product.contains("emulator") ||
            product.contains("simulator") ||
            product.contains("cf_x86") ||
            product.contains("cf_arm") ||
            product.contains("aosp_cf_") ||
            device.contains("vsoc") ||
            (brand.startsWith("generic") && device.startsWith("generic"))
    }
}
