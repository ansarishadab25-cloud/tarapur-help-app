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
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Info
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CivicComplaint
import com.example.data.HelpTask
import com.example.data.HelperApplication
import com.example.data.TarapurConstants
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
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

fun buildRealTarapurUpdates(
    postedTasks: List<HelpTask>,
    incomingApplications: List<HelperApplication>,
    myApplications: List<HelperApplication>,
    complaints: List<CivicComplaint>
): List<TarapurUpdateItem> {
    val fmt = SimpleDateFormat("d/M/yyyy", Locale.getDefault())
    val items = mutableListOf<TarapurUpdateItem>()

    incomingApplications.take(10).forEach { app ->
        val dateText = app.createdAt?.toDate()?.let { fmt.format(it) } ?: "अभी"
        items.add(
            TarapurUpdateItem(
                id = "incoming_${app.id}_${app.status}",
                title = "${app.helperName.ifBlank { "मददगार" }} ने मदद के लिए कहा",
                body = when (app.status) {
                    TarapurConstants.APP_STATUS_ACCEPTED -> "स्वीकार हो गया • लाइव लोकेशन उपलब्ध: ${app.taskTitle}"
                    TarapurConstants.APP_STATUS_COMPLETED -> "काम पूरा हो गया: ${app.taskTitle}"
                    else -> "आपके काम पर नया आवेदन: ${app.taskTitle}"
                },
                dateLabel = dateText,
                icon = Icons.Filled.Handshake,
                targetSubTab = 1
            )
        )
    }

    postedTasks.take(10).forEach { task ->
        val dateText = task.updatedAt?.toDate()?.let { fmt.format(it) }
            ?: task.createdAt?.toDate()?.let { fmt.format(it) }
            ?: "अभी"
        val statusMsg = when (task.status.lowercase()) {
            TarapurConstants.TASK_STATUS_APPROVED -> "आपका काम अब तारापुर में लाइव है।"
            TarapurConstants.TASK_STATUS_COMPLETED -> "यह काम पूरा हो चुका है।"
            else -> "Admin की जाँच चल रही है (आमतौर पर 30–60 मिनट)।"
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

    myApplications.take(8).forEach { app ->
        val dateText = app.createdAt?.toDate()?.let { fmt.format(it) } ?: "अभी"
        val msg = when (app.status) {
            TarapurConstants.APP_STATUS_ACCEPTED -> "बधाई! काम वाले ने आपको चुन लिया — अब लाइव ट्रैकिंग चालू कर सकते हैं।"
            TarapurConstants.APP_STATUS_COMPLETED -> "धन्यवाद! यह मदद पूरी दर्ज हो गई।"
            else -> "आपका आवेदन भेज दिया गया है — जवाब का इंतज़ार है।"
        }
        items.add(
            TarapurUpdateItem(
                id = "myapp_${app.id}_${app.status}",
                title = "मेरी मदद: ${app.taskTitle}",
                body = msg,
                dateLabel = dateText,
                icon = Icons.Filled.Handshake,
                targetSubTab = 0
            )
        )
    }

    complaints.take(6).forEach { complaint ->
        val dateText = complaint.createdAt?.toDate()?.let { fmt.format(it) } ?: "सेव"
        items.add(
            TarapurUpdateItem(
                id = "complaint_${complaint.id}_${complaint.status}",
                title = "शिकायत: ${complaint.title}",
                body = "${complaint.department} • स्थिति: ${complaint.status}",
                dateLabel = dateText,
                icon = Icons.Filled.Description,
                targetSubTab = 2
            )
        )
    }

    if (items.isEmpty()) {
        items.add(
            TarapurUpdateItem(
                id = "welcome_tip",
                title = "तारापुर मदद केंद्र तैयार है",
                body = "कोई काम पोस्ट करते ही या किसी मददगार का जवाब आते ही सारी सूचनाएँ यहाँ दिखेंगी।",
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
            // Deep Forest Green Header matching Screenshots 000248 & 000301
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
                            contentDescription = "बंद करें",
                            tint = PureWhite
                        )
                    }
                    Text(
                        text = "सूचनाएँ",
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
                        text = if (unreadCount > 0) "सब पढ़ा हुआ" else "सब पढ़ा हुआ ✓",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (unreadCount > 0) BrightLimeGreen else PureWhite.copy(alpha = 0.6f),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 240.dp, max = 520.dp),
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
