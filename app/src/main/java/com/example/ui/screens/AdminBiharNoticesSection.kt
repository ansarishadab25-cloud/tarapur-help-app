package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BiharNoticeAlert
import com.example.data.BiharNoticeCategory
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite

private val ADMIN_OFFICIAL_URL_PRESETS = listOf(
    "PMS Online" to "https://pmsonline.bihar.gov.in/",
    "MedhaSoft" to "https://medhasoft.bihar.gov.in/",
    "MU Notices" to "https://mungeruniversity.ac.in/AllNotification",
    "MU Results" to "https://mungeruniversity.ac.in/page/Result",
    "BTSC Updates" to "https://btsc.bihar.gov.in/latest-update",
    "BPSC" to "https://bpsc.bihar.gov.in/",
    "BSSC" to "https://bssc.bihar.gov.in/",
    "CSBC Police" to "https://csbc.bihar.gov.in/NewsGroup.htm",
    "Udyami" to "https://udyami.bihar.gov.in/",
    "7 Nischay" to "https://www.7nishchay-yuvaupmission.bihar.gov.in/"
)

@Composable
fun AdminBiharNoticesHeaderCard(
    noticeCount: Int,
    pinnedCount: Int,
    isBusy: Boolean,
    onAddNewNotice: () -> Unit
) {
    val colors = LocalTarapurColors.current
    Card(
        colors = CardDefaults.cardColors(containerColor = DeepForestGreen),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, colors.headerBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_notices_header_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(BrightLimeGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Campaign,
                        contentDescription = "Manage Live Bihar Notices",
                        tint = DeepForestGreen,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Live Bihar / Tarapur Notice Alerts",
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "$noticeCount Total • $pinnedCount Pinned • Official .gov.in / .ac.in Only",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrightLimeGreen
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Yahan se live deadlines, Munger University notices, ya Tarapur alerts add/edit/pin karein. Sabhi users ko turant Sarkari Seva Hub me dikhenge.",
                style = MaterialTheme.typography.bodySmall,
                color = PureWhite.copy(alpha = 0.88f)
            )
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onAddNewNotice,
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrightLimeGreen,
                    contentColor = DeepForestGreen
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_add_notice_btn")
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Add Notice Alert",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Add Live Notice Alert",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminBiharNoticeItemCard(
    notice: BiharNoticeAlert,
    isBusy: Boolean,
    onEdit: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleActive: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = LocalTarapurColors.current
    Card(
        colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = if (notice.pinned) 1.5.dp else 1.dp,
            color = if (notice.pinned) colors.limeTintBorder else colors.cardBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_notice_card_${notice.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = colors.limeTintBg,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = notice.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.limeTintFg,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                if (notice.pinned) {
                    Surface(color = BrightLimeGreen, shape = RoundedCornerShape(6.dp)) {
                        Text(
                            text = "PINNED",
                            style = MaterialTheme.typography.labelSmall,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                if (notice.urgent) {
                    Surface(color = Color(0xFFC62828), shape = RoundedCornerShape(6.dp)) {
                        Text(
                            text = "URGENT",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                if (!notice.active) {
                    Surface(color = colors.subtleSurface, shape = RoundedCornerShape(6.dp)) {
                        Text(
                            text = "HIDDEN",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkSecondary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            Text(
                text = notice.title,
                style = MaterialTheme.typography.titleSmall,
                color = colors.inkPrimary,
                fontWeight = FontWeight.ExtraBold
            )

            if (notice.deadlineText.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Deadline: ${notice.deadlineText}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.warningFg,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(4.dp))

            Text(
                text = notice.summary,
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary
            )

            if (notice.officialUrl.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = notice.officialUrl,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.headingAccent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(10.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onTogglePin,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("admin_notice_pin_${notice.id}")
                ) {
                    Icon(Icons.Filled.PushPin, contentDescription = "Pin toggle", modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (notice.pinned) "Unpin" else "Pin", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onEdit,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("admin_notice_edit_${notice.id}")
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit notice", modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Edit", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onToggleActive,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("admin_notice_active_${notice.id}")
                ) {
                    Icon(
                        imageVector = if (notice.active) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = "Visibility toggle",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(if (notice.active) "Hide" else "Publish", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onDelete,
                    enabled = !isBusy,
                    border = BorderStroke(1.dp, colors.errorFg.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("admin_notice_delete_${notice.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Delete notice",
                        tint = colors.errorFg,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Delete", color = colors.errorFg, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun AdminBiharNoticeEditorDialog(
    existingNotice: BiharNoticeAlert?,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        noticeId: String?,
        title: String,
        summary: String,
        category: String,
        deadlineText: String,
        officialUrl: String,
        urgent: Boolean,
        pinned: Boolean,
        active: Boolean
    ) -> Unit
) {
    val colors = LocalTarapurColors.current
    var title by remember(existingNotice?.id) { mutableStateOf(existingNotice?.title.orEmpty()) }
    var summary by remember(existingNotice?.id) { mutableStateOf(existingNotice?.summary.orEmpty()) }
    var category by remember(existingNotice?.id) {
        mutableStateOf(existingNotice?.category ?: BiharNoticeCategory.SCHOLARSHIP)
    }
    var deadlineText by remember(existingNotice?.id) { mutableStateOf(existingNotice?.deadlineText.orEmpty()) }
    var officialUrl by remember(existingNotice?.id) { mutableStateOf(existingNotice?.officialUrl.orEmpty()) }
    var urgent by remember(existingNotice?.id) { mutableStateOf(existingNotice?.urgent ?: false) }
    var pinned by remember(existingNotice?.id) { mutableStateOf(existingNotice?.pinned ?: true) }
    var active by remember(existingNotice?.id) { mutableStateOf(existingNotice?.active ?: true) }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.cardSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.testTag("admin_notice_editor_dialog"),
        title = {
            Text(
                text = if (existingNotice == null) "Add Live Bihar/Tarapur Notice" else "Edit Notice Alert",
                style = MaterialTheme.typography.titleMedium,
                color = colors.headingAccent,
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (validationError != null) {
                    Surface(
                        color = colors.errorBg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = validationError!!,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.errorFg,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Text(
                    text = "Category",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BiharNoticeCategory.ALL_CATEGORIES.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.primaryActionBg,
                                selectedLabelColor = colors.primaryActionFg
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        validationError = null
                    },
                    label = { Text("Notice Title (3–140 chars)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_notice_title_input")
                )

                OutlinedTextField(
                    value = summary,
                    onValueChange = {
                        summary = it
                        validationError = null
                    },
                    label = { Text("Details / Instructions (Hindi or English)") },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_notice_summary_input")
                )

                OutlinedTextField(
                    value = deadlineText,
                    onValueChange = { deadlineText = it },
                    label = { Text("Deadline / Date (Optional)") },
                    placeholder = { Text("e.g., 12 Nov – 30 Nov 2026") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_notice_deadline_input")
                )

                OutlinedTextField(
                    value = officialUrl,
                    onValueChange = {
                        officialUrl = it
                        validationError = null
                    },
                    label = { Text("Official Portal URL (.gov.in / .ac.in / .nic.in)") },
                    placeholder = { Text("https://pmsonline.bihar.gov.in/") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_notice_url_input")
                )

                Text(
                    text = "Quick Official Portal Presets:",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkSecondary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ADMIN_OFFICIAL_URL_PRESETS.forEach { (label, presetUrl) ->
                        FilterChip(
                            selected = officialUrl.trim() == presetUrl,
                            onClick = {
                                officialUrl = presetUrl
                                validationError = null
                            },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                NoticeToggleRow(
                    label = "Pin to Top (सबसे ऊपर पिन करें)",
                    checked = pinned,
                    onCheckedChange = { pinned = it },
                    testTag = "admin_notice_pin_switch"
                )
                NoticeToggleRow(
                    label = "Urgent Deadline Highlight (लाल अलर्ट)",
                    checked = urgent,
                    onCheckedChange = { urgent = it },
                    testTag = "admin_notice_urgent_switch"
                )
                NoticeToggleRow(
                    label = "Live & Visible to All Users",
                    checked = active,
                    onCheckedChange = { active = it },
                    testTag = "admin_notice_active_switch"
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val t = title.trim()
                    val s = summary.trim()
                    val u = officialUrl.trim()
                    when {
                        t.length !in 3..140 -> validationError = "Title 3 se 140 akshar ke beech hona chahiye."
                        s.length !in 5..600 -> validationError = "Details 5 se 600 akshar ke beech honi chahiye."
                        u.isNotEmpty() && !BiharNoticeCategory.OFFICIAL_URL_REGEX.matches(u) -> {
                            validationError = "Sirf verified HTTPS (.gov.in / .ac.in / .nic.in) link allowed hai."
                        }
                        else -> onSave(
                            existingNotice?.id,
                            t,
                            s,
                            category,
                            deadlineText.trim(),
                            u,
                            urgent,
                            pinned,
                            active
                        )
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrightLimeGreen,
                    contentColor = DeepForestGreen
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("admin_notice_save_btn")
            ) {
                Text(
                    text = if (existingNotice == null) "Publish Notice" else "Save Changes",
                    fontWeight = FontWeight.ExtraBold
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.height(48.dp)
            ) {
                Text("Cancel", color = colors.inkSecondary, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun NoticeToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val colors = LocalTarapurColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = colors.inkPrimary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
