package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalPolice
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import com.example.util.ExternalIntentHelper

private data class SosEmergencyService(
    val id: String,
    val titleHindi: String,
    val subtitle: String,
    val number: String,
    val icon: ImageVector,
    val accentColor: Color
)

private val TARAPUR_PRIMARY_SOS = listOf(
    SosEmergencyService(
        id = "police_112",
        titleHindi = "पुलिस इमरजेंसी (Police)",
        subtitle = "Tarapur Thana & Bihar Dial 112",
        number = "112",
        icon = Icons.Filled.LocalPolice,
        accentColor = Color(0xFFC62828)
    ),
    SosEmergencyService(
        id = "ambulance_102",
        titleHindi = "फ्री एम्बुलेंस (Ambulance)",
        subtitle = "24x7 Anumandal Hospital Tarapur",
        number = "102",
        icon = Icons.Filled.LocalHospital,
        accentColor = Color(0xFFAD1457)
    ),
    SosEmergencyService(
        id = "fire_101",
        titleHindi = "फायर ब्रिगेड (Fire)",
        subtitle = "Agni Shama / Fire Emergency",
        number = "101",
        icon = Icons.Filled.LocalFireDepartment,
        accentColor = Color(0xFFD84315)
    ),
    SosEmergencyService(
        id = "health_104",
        titleHindi = "स्वास्थ्य हेल्पलाइन (Health)",
        subtitle = "Doctor Advice & Hospital Help",
        number = "104",
        icon = Icons.Filled.Emergency,
        accentColor = Color(0xFF1565C0)
    )
)

private val TARAPUR_SECONDARY_HELPLINES = listOf(
    Triple("महिला हेल्पलाइन (Women)", "24x7 Safety & Protection", "181"),
    Triple("साइबर फ्रॉड (Cyber Crime)", "UPI / Bank Fraud Immediate Block", "1930"),
    Triple("तारापुर SDO कार्यालय", "Sub-Division Control (Tarapur)", "9473191395"),
    Triple("तारापुर BDO कार्यालय", "Block Office Tarapur", "9031071641"),
    Triple("बिजली इमरजेंसी (SBPDCL)", "Live Wire / Transformer Fault", "1912")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TarapurSosSheet(
    onDismiss: () -> Unit,
    onOpenUrgentBloodTask: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    val context = LocalContext.current
    val colors = LocalTarapurColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.cardSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        modifier = Modifier.testTag("tarapur_sos_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // SOS Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFC62828)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Emergency,
                            contentDescription = "Emergency SOS",
                            tint = PureWhite,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Tarapur Emergency SOS",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.inkPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "तारापुर आपातकालीन 1-Tap क्विक डायल (Police, Ambulance, Fire)",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkSecondary
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("sos_sheet_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close SOS sheet",
                        tint = colors.inkSecondary
                    )
                }
            }

            // Primary Emergency Quick-Dial Cards
            TARAPUR_PRIMARY_SOS.forEach { service ->
                Surface(
                    color = service.accentColor.copy(alpha = if (colors.isDark) 0.20f else 0.09f),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.2.dp, service.accentColor.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable {
                            ExternalIntentHelper.dialHelpline(context, service.number)
                        }
                        .testTag("sos_dial_${service.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(service.accentColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = service.icon,
                                    contentDescription = service.titleHindi,
                                    tint = PureWhite,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = service.titleHindi,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.inkPrimary,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = service.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.inkSecondary
                                )
                            }
                        }

                        Spacer(Modifier.width(8.dp))

                        Surface(
                            color = service.accentColor,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Call,
                                    contentDescription = "Dial ${service.number}",
                                    tint = PureWhite,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = service.number,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PureWhite,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }

            // Urgent Blood Donor Quick Action
            Button(
                onClick = {
                    onDismiss()
                    onOpenUrgentBloodTask()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFB71C1C),
                    contentColor = PureWhite
                ),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sos_urgent_blood_btn")
            ) {
                Icon(
                    imageVector = Icons.Filled.Bloodtype,
                    contentDescription = "Urgent Blood Request",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Urgent Blood Donor Alert Post Karein (₹0 Free)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            // Local Tarapur & Bihar Safety Numbers
            Surface(
                color = colors.subtleSurface,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.cardBorder, RoundedCornerShape(18.dp))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = "Tarapur Local Helplines",
                            tint = colors.headingAccent,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Tarapur Local & Bihar Safety Numbers",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.inkPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    TARAPUR_SECONDARY_HELPLINES.forEach { (title, subtitle, phone) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.cardSurface)
                                .border(1.dp, colors.cardBorder, RoundedCornerShape(12.dp))
                                .clickable { ExternalIntentHelper.dialHelpline(context, phone) }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("sos_secondary_$phone"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.inkPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.inkSecondary
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Call,
                                    contentDescription = "Call $phone",
                                    tint = colors.headingAccent,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = phone,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.headingAccent,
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
