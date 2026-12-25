package com.example.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

/**
 * High-priority ringing notification & alert helper for Tarapur Help & Seva.
 * Creates an IMPORTANCE_HIGH channel with sound + vibration so the other phone
 * immediately rings when a helper applies, accepts, or starts live tracking.
 *
 * Note: Works immediately while the app is open or kept alive in background by Android.
 * For waking completely force-killed apps, a server-side Cloud Function + FCM is required.
 */
object TarapurAlertNotifier {
    const val CHANNEL_ID = "tarapur_help_ring_channel_v1"
    private const val CHANNEL_NAME = "Tarapur Help Alerts (Ring)"
    private const val PREFS_NAME = "tarapur_alert_prefs"
    private const val KEY_NOTIFIED_EVENTS = "notified_event_keys"
    private const val KEY_ASKED_PERMISSION = "asked_post_notif_permission"
    private const val RING_DURATION_MS = 3200L

    private var activeRingtone: Ringtone? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing != null) return

            val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val audioAttrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "मदद के नए आवेदन, स्वीकार और लाइव लोकेशन की रिंग सूचनाएँ"
                enableVibration(true)
                vibrationPattern = longArrayOf(0L, 500L, 220L, 500L, 220L, 500L)
                setSound(soundUri, audioAttrs)
                lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
                setBypassDnd(false)
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun shouldAskPermissionOnce(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return false
        if (hasNotificationPermission(context)) return false
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return !prefs.getBoolean(KEY_ASKED_PERMISSION, false)
    }

    fun markAskedPermission(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ASKED_PERMISSION, true)
            .apply()
    }

    fun loadNotifiedEventKeys(context: Context): Set<String> {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getStringSet(KEY_NOTIFIED_EVENTS, emptySet())
            ?.toSet()
            .orEmpty()
    }

    fun saveNotifiedEventKeys(context: Context, keys: Set<String>) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putStringSet(KEY_NOTIFIED_EVENTS, keys.take(250).toSet())
            .apply()
    }

    fun notifyNewHelperApplied(
        context: Context,
        helperName: String,
        taskTitle: String,
        notificationId: Int
    ) {
        val safeName = helperName.trim().ifBlank { "मददगार" }
        showRingNotification(
            context = context,
            notificationId = notificationId,
            title = "🔔 नया मददगार आया!",
            body = "$safeName ने \"$taskTitle\" में मदद के लिए आवेदन किया है।",
            playDirectRing = true
        )
    }

    fun notifyHelperAccepted(
        context: Context,
        taskTitle: String,
        notificationId: Int
    ) {
        showRingNotification(
            context = context,
            notificationId = notificationId,
            title = "✅ आपको चुन लिया गया!",
            body = "\"$taskTitle\" स्वीकार हो गया — अब लाइव लोकेशन चालू कर सकते हैं।",
            playDirectRing = true
        )
    }

    fun notifyLiveLocationArrived(
        context: Context,
        taskTitle: String,
        fromCreator: Boolean,
        notificationId: Int
    ) {
        val sender = if (fromCreator) "काम वाले" else "मददगार"
        showRingNotification(
            context = context,
            notificationId = notificationId,
            title = "📍 लाइव लोकेशन मिली!",
            body = "$sender की लाइव लोकेशन \"$taskTitle\" पर आ रही है।",
            playDirectRing = false
        )
    }

    fun testRingNotification(context: Context, isEnglish: Boolean) {
        showRingNotification(
            context = context,
            notificationId = 9901,
            title = if (isEnglish) "🔔 Tarapur Ring Test" else "🔔 तारापुर रिंग टेस्ट",
            body = if (isEnglish) {
                "Ringing help alerts are working on this phone!"
            } else {
                "इस फ़ोन पर मदद की रिंग और सूचना चालू है!"
            },
            playDirectRing = true
        )
    }

    private fun showRingNotification(
        context: Context,
        notificationId: Int,
        title: String,
        body: String,
        playDirectRing: Boolean
    ) {
        ensureChannel(context)
        if (playDirectRing) {
            playShortRingBurst(context)
            vibrateAlert(context)
        }

        if (!hasNotificationPermission(context)) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val pendingIntent = PendingIntent.getActivity(context, notificationId, intent, pendingFlags)

        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setSound(soundUri)
            .setVibrate(longArrayOf(0L, 500L, 220L, 500L, 220L, 500L))
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        }
    }

    private fun playShortRingBurst(context: Context) {
        runCatching {
            activeRingtone?.stop()
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                ?: return
            val ringtone = RingtoneManager.getRingtone(context.applicationContext, uri) ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                ringtone.audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            }
            activeRingtone = ringtone
            ringtone.play()
            mainHandler.postDelayed({
                runCatching {
                    if (activeRingtone === ringtone) {
                        ringtone.stop()
                        activeRingtone = null
                    }
                }
            }, RING_DURATION_MS)
        }
    }

    private fun vibrateAlert(context: Context) {
        runCatching {
            val pattern = longArrayOf(0L, 450L, 200L, 450L)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator?.vibrate(VibrationEffect.createWaveform(pattern, -1))
            } else {
                @Suppress("DEPRECATION")
                val v = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    v?.vibrate(VibrationEffect.createWaveform(pattern, -1))
                } else {
                    @Suppress("DEPRECATION")
                    v?.vibrate(pattern, -1)
                }
            }
        }
    }
}
