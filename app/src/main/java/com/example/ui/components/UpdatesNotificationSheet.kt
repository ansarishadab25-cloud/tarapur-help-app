package com.example.ui.components

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.HelpTask
import com.example.data.HelperApplication
import com.example.data.TarapurConstants
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import com.example.util.TarapurAlertNotifier
import com.example.util.isEnglishMode
import com.example.util.tr
import java.text.SimpleDateFormat
import java.util.Locale

data class TarapurUpdateItem(
    val id: String,
    val title: String,
    val body: String,
    val dateLabel: String,
    val icon: ImageVector,
    val targetSubTab: Int
)

object UpdatesReadStore {
    private const val PREFS = "tarapur_updates_prefs"
    private const val KEY_READ_IDS = "read_update_ids"

    fun loadReadIds(context: Context): Set<String> {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getStringSet(KEY_READ_IDS, emptySet())
            ?.toSet()
            .orEmpty()
    }

    fun saveReadIds(context: Context, ids: Set<String>) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putStringSet(KEY_READ_IDS, ids.take(200).toSet())
            .apply()
    }
}

/**
 * Pure Help-only updates feed (no complaints or fake promo spam).
 */
fun buildRealTarapurUpdates(
    postedTasks: List<HelpTask>,
    incomingApplications: List<HelperApplication>,
    myApplications: List<HelperApplication>,
    isEnglish: Boolean = false
): List<TarapurUpdateItem> {
    val fmt = SimpleDateFormat("d/M/yyyy", Locale.getDefault())
    val items = mutableListOf<TarapurUpdateItem>()

    incomingApplications.take(12).forEach { app ->
        val dateText = app.createdAt?.toDate()?.let { fmt.format(it) } ?: if (isEnglish) "Now" else "अभी"
        val name = app.helperName.ifBlank { if (isEnglish) "Helper" else "मददगार" }
        items.add(
            TarapurUpdateItem(
                id = "incoming_${app.id}_${app.status}",
                title = if (isEnglish) "$name offered to help" else "$name ने मदद के लिए कहा",
                body = when (app.status) {
                    TarapurConstants.APP_STATUS_ACCEPTED ->
                        if (isEnglish) "Accepted • Live location ready: ${app.taskTitle}"
                        else "स्वीकार हो गया • लाइव लोकेशन उपलब्ध: ${app.taskTitle}"
                    TarapurConstants.APP_STATUS_COMPLETED ->
                        if (isEnglish) "Completed: ${app.taskTitle}"
                        else "काम पूरा हो गया: ${app.taskTitle}"
                    else ->
                        if (isEnglish) "New request on: ${app.taskTitle}"
                        else "आपके काम पर नया आवेदन: ${app.taskTitle}"
                },
                dateLabel = dateText,
                icon = Icons.Filled.Handshake,
                targetSubTab = 1
            )
        )
    }

    postedTasks.take(12).forEach { task ->
        val dateText = task.updatedAt?.toDate()?.let { fmt.format(it) }
            ?: task.createdAt?.toDate()?.let { fmt.format(it) }
            ?: if (isEnglish) "Now" else "अभी"
        val statusMsg = when (task.status.lowercase()) {
            TarapurConstants.TASK_STATUS_APPROVED ->
                if (isEnglish) "Your task is live in Tarapur." else "आपका काम अब तारापुर में लाइव है।"
            TarapurConstants.TASK_STATUS_COMPLETED ->
                if (isEnglish) "Task marked completed." else "यह काम पूरा हो चुका है।"
            else ->
                if (isEnglish) "Under Admin review (usually 30–60 mins)." else "Admin की जाँच चल रही है (आमतौर पर 30–60 मिनट)।"
        }
        items.add(
            TarapurUpdateItem(
                id = "task_${task.id}_${task.status.lowercase()}",
                title = task.title,
                body = statusMsg,
                dateLabel = dateText,
                icon = Icons.Filled.Assignment,
                targetSubTab = 1
            )
        )
    }

    myApplications.take(10).forEach { app ->
        val dateText = app.createdAt?.toDate()?.let { fmt.format(it) } ?: if (isEnglish) "Now" else "अभी"
        val msg = when (app.status) {
            TarapurConstants.APP_STATUS_ACCEPTED ->
                if (isEnglish) "Accepted! You can start live location now."
                else "बधाई! काम वाले ने आपको चुन लिया — अब लाइव लोकेशन चालू कर सकते हैं।"
            TarapurConstants.APP_STATUS_COMPLETED ->
                if (isEnglish) "Thank you! Marked completed."
                else "धन्यवाद! यह मदद पूरी दर्ज हो गई।"
            else ->
                if (isEnglish) "Sent — waiting for poster to accept."
                else "आपका आवेदन भेज दिया गया है — जवाब का इंतज़ार है।"
        }
        items.add(
            TarapurUpdateItem(
                id = "myapp_${app.id}_${app.status}",
                title = if (isEnglish) "Helping: ${app.taskTitle}" else "मेरी मदद: ${app.taskTitle}",
                body = msg,
                dateLabel = dateText,
                icon = Icons.Filled.Handshake,
                targetSubTab = 0
            )
        )
    }

    if (items.isEmpty()) {
        items.add(
            TarapurUpdateItem(
                id = "welcome_tip",
                title = if (isEnglish) "Help alerts are ready" else "मदद सूचनाएँ तैयार हैं",
                body = if (isEnglish) {
                    "When someone offers help or accepts you, your phone will ring right here."
                } else {
                    "जब कोई मदद करेगा या आपको चुनेगा, तो फ़ोन रिंग के साथ यहीं सूचना आएगी।"
                },
                dateLabel = "तारापुर 813221",
                icon = Icons.Filled.Info,
                targetSubTab = 1
            )
        )
    }
    return items
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdatesNotificationSheet(
    items: List<TarapurUpdateItem>,
    readIds: Set<String>,
    onMarkAllRead: () -> Unit,
    onOpenItem: (TarapurUpdateItem) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isEnglish = isEnglishMode()
    val colors = LocalTarapurColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val unreadCount = remember(items, readIds) { items.count { it.id !in readIds } }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.subtleSurface,
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .testTag("updates_notification_sheet")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DeepForestGreen)
                    .padding(horizontal = 10.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = tr("बंद करें", "Close"),
                            tint = PureWhite
                        )
                    }
                    Text(
                        text = tr("मदद सूचनाएँ", "Help Updates"),
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                TextButton(
                    onClick = onMarkAllRead,
                    enabled = unreadCount > 0,
                    modifier = Modifier.testTag("updates_mark_all_read_btn")
                ) {
                    Text(
                        text = if (unreadCount > 0) tr("सब पढ़ा हुआ", "Mark all read") else tr("सब पढ़ा हुआ ✓", "All read ✓"),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (unreadCount > 0) BrightLimeGreen else PureWhite.copy(alpha = 0.6f),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // 1-tap Ring Alert Test Row
            Surface(
                color = colors.limeTintBg,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp)
                    .border(1.dp, colors.limeTintBorder, RoundedCornerShape(14.dp))
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                        TarapurAlertNotifier.testRingNotification(context, isEnglish)
                    }
                    .testTag("updates_ring_test_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Filled.NotificationsActive,
                            contentDescription = tr("रिंग टेस्ट", "Ring test"),
                            tint = colors.limeTintFg,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = tr("रिंग और नोटिफिकेशन टेस्ट करें", "Test Ring & Notification"),
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.limeTintFg,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = tr("टेस्ट →", "Test →"),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.headingAccent,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 240.dp, max = 480.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items, key = { it.id }) { item ->
                    val isUnread = item.id !in readIds
                    Surface(
                        color = colors.cardSurface,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                if (isUnread) colors.limeTintBorder else colors.cardBorder,
                                RoundedCornerShape(18.dp)
                            )
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpenItem(item) }
                            .testTag("update_item_${item.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(BrightLimeGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = null,
                                    tint = DeepForestGreen,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.inkPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = item.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(5.dp))
                                Text(
                                    text = item.dateLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.inkTertiary
                                )
                            }
                            if (isUnread) {
                                Spacer(Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFF6D00)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "1",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PureWhite,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
