package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ForumVolunteer
import com.example.data.TarapurConstants
import com.example.data.UserProfile
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LocalTarapurColors

@Composable
fun ForumMinimalProfileCard(
    userProfile: UserProfile?,
    authDisplayName: String,
    availableVolunteers: List<ForumVolunteer>,
    isSubmitting: Boolean,
    onSaveForumProfile: (displayName: String, availableVolunteer: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalTarapurColors.current
    val persistedName = remember(userProfile?.displayName, authDisplayName) {
        userProfile?.displayName?.takeIf { it.isNotBlank() }
            ?: authDisplayName.takeIf { it.isNotBlank() }
            ?: "Tarapur Resident"
    }
    val persistedAvailable = userProfile?.availableVolunteer == true

    var editingName by remember { mutableStateOf(false) }
    var draftName by remember { mutableStateOf(persistedName) }
    var localAvailable by remember { mutableStateOf(persistedAvailable) }
    var nameError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(persistedName) {
        if (!editingName) {
            draftName = persistedName
        }
    }
    LaunchedEffect(persistedAvailable) {
        localAvailable = persistedAvailable
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            color = colors.cardSurface,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = if (localAvailable) 1.5.dp else 1.dp,
                    color = if (localAvailable) colors.limeTintBorder else colors.cardBorder,
                    shape = RoundedCornerShape(20.dp)
                )
                .testTag("forum_minimal_profile_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Compact Identity + Edit Display Name row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(if (localAvailable) colors.limeTintBg else colors.subtleSurface)
                                .border(
                                    1.dp,
                                    if (localAvailable) colors.limeTintBorder else colors.cardBorder,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (localAvailable) Icons.Filled.VolunteerActivism else Icons.Filled.Person,
                                contentDescription = stringResource(R.string.forum_profile_title),
                                tint = colors.headingAccent,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = persistedName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colors.inkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("forum_profile_display_name_text")
                                )
                                if (userProfile?.kycStatus == "VERIFIED") {
                                    Icon(
                                        imageVector = Icons.Filled.VerifiedUser,
                                        contentDescription = "Verified Resident",
                                        tint = colors.successFg,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                            Text(
                                text = if (localAvailable) {
                                    "Available Volunteer • Ready to help neighbors"
                                } else {
                                    "Resident • Set Display Name & volunteer status"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (localAvailable) colors.successFg else colors.inkSecondary,
                                fontWeight = if (localAvailable) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            editingName = !editingName
                            if (editingName) {
                                draftName = persistedName
                                nameError = null
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("forum_edit_display_name_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "Edit Display Name",
                            tint = colors.headingAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Inline minimal Display Name editor
                AnimatedVisibility(visible = editingName) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = draftName,
                                onValueChange = {
                                    if (it.length <= 60) {
                                        draftName = it
                                        nameError = null
                                    }
                                },
                                label = { Text(stringResource(R.string.forum_display_name_label)) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("forum_display_name_input")
                            )
                            Button(
                                onClick = {
                                    val cleaned = draftName.trim()
                                    if (cleaned.isEmpty()) {
                                        nameError = "Please enter a Display Name."
                                    } else {
                                        onSaveForumProfile(cleaned, localAvailable)
                                        editingName = false
                                    }
                                },
                                enabled = !isSubmitting,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.primaryActionBg,
                                    contentColor = colors.primaryActionFg
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("forum_save_display_name_btn")
                            ) {
                                if (isSubmitting) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = colors.primaryActionFg
                                    )
                                } else {
                                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(stringResource(R.string.forum_save_profile), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        if (nameError != null) {
                            Text(
                                text = nameError.orEmpty(),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.errorFg
                            )
                        }
                    }
                }

                HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.7f))

                // Available Volunteer Toggle Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.forum_available_volunteer_label),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.inkPrimary
                        )
                        Text(
                            text = "Show your Display Name & Ward to neighbors who need local help",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkSecondary
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Switch(
                        checked = localAvailable,
                        enabled = !isSubmitting,
                        onCheckedChange = { checked ->
                            localAvailable = checked
                            val nameToSave = draftName.trim().ifBlank { persistedName }
                            onSaveForumProfile(nameToSave, checked)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DeepForestGreen,
                            checkedTrackColor = BrightLimeGreen
                        ),
                        modifier = Modifier.testTag("forum_volunteer_switch")
                    )
                }
            }
        }

        // Available Local Volunteers Strip (PII-free: Display Name + Ward only)
        if (availableVolunteers.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.VolunteerActivism,
                        contentDescription = null,
                        tint = colors.headingAccent,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "${availableVolunteers.size} Available Local ${if (availableVolunteers.size == 1) "Volunteer" else "Volunteers"}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.inkPrimary
                    )
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.testTag("forum_available_volunteers_row")
                ) {
                    items(availableVolunteers, key = { it.id.ifBlank { it.userId } }) { volunteer ->
                        Surface(
                            color = colors.limeTintBg,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.border(
                                1.dp,
                                colors.limeTintBorder.copy(alpha = 0.55f),
                                RoundedCornerShape(50)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(colors.successFg)
                                )
                                Text(
                                    text = "${volunteer.displayName} • ${TarapurConstants.shortAreaLabel(volunteer.area)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.inkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (volunteer.kycStatus == "VERIFIED") {
                                    Icon(
                                        imageVector = Icons.Filled.VerifiedUser,
                                        contentDescription = "Verified Volunteer",
                                        tint = colors.successFg,
                                        modifier = Modifier.size(13.dp)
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
