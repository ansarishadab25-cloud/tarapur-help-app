package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AppRegistration
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.LandGlossaryTerm
import com.example.data.LandProcessStep
import com.example.data.SarkariSevaData
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestCardDark
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite

@Composable
fun LandGuideSection() {
    val colors = LocalTarapurColors.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Section Header Banner
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "जमीन की जानकारी और गाइड (Land Guide)",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.headingAccent,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "तारापुर अंचल के नागरिकों के लिए सरल हिंदी मार्गदर्शन",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkSecondary
                )
            }
        }

        // 1. Expandable Hindi Land Glossary Card
        ExpandableLandGlossaryCard(
            terms = SarkariSevaData.LAND_GLOSSARY_TERMS
        )

        // 2. Visual 4-Step Flow Card ("जमीन जांच से रसीद तक का सही क्रम")
        LandProcessFlowCard(
            steps = SarkariSevaData.LAND_PROCESS_STEPS
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExpandableLandGlossaryCard(
    terms: List<LandGlossaryTerm>
) {
    val colors = LocalTarapurColors.current
    var expanded by rememberSaveable { mutableStateOf(false) }
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "glossary_arrow_rotation"
    )

    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(22.dp))
            .testTag("land_glossary_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Clickable Header Row (minimum 48dp+ touch target)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(16.dp)
                    .testTag("land_glossary_toggle"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(if (colors.isDark) colors.limeTintBg else DeepForestGreen)
                        .then(
                            if (colors.isDark) {
                                Modifier.border(1.dp, colors.limeTintBorder, RoundedCornerShape(13.dp))
                            } else {
                                Modifier
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.MenuBook,
                        contentDescription = "जमीन के शब्दों का सरल मतलब",
                        tint = BrightLimeGreen,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "जमीन के शब्दों का सरल मतलब",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.inkPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Land Glossary • ${terms.size} जरूरी शब्द (${if (expanded) "छिपाएं" else "पढ़ने के लिए टैप करें"})",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkSecondary
                    )
                }

                Spacer(Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(colors.limeTintBg)
                        .border(1.dp, colors.limeTintBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = if (expanded) "Collapse glossary" else "Expand glossary",
                        tint = colors.limeTintFg,
                        modifier = Modifier
                            .size(22.dp)
                            .rotate(arrowRotation)
                    )
                }
            }

            // Preview pills when collapsed so users immediately see what's inside
            if (!expanded) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expanded = true }
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    terms.forEach { term ->
                        Surface(
                            color = colors.subtleSurface,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.border(1.dp, colors.cardBorder, RoundedCornerShape(50))
                        ) {
                            Text(
                                text = term.hindiTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.headingAccent,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // Expandable Hindi Glossary Body
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                exit = shrinkVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = colors.cardBorder)
                    Spacer(Modifier.height(2.dp))
                    terms.forEachIndexed { index, term ->
                        GlossaryTermRow(
                            index = index + 1,
                            term = term
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlossaryTermRow(
    index: Int,
    term: LandGlossaryTerm
) {
    val colors = LocalTarapurColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.subtleSurface)
            .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
            .padding(12.dp)
            .testTag("glossary_term_${term.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = colors.primaryActionBg,
                shape = RoundedCornerShape(7.dp)
            ) {
                Text(
                    text = "$index",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.primaryActionFg,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
            Text(
                text = "${term.hindiTitle} (${term.englishSubtitle})",
                style = MaterialTheme.typography.titleSmall,
                color = colors.headingAccent,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = term.hindiMeaning,
            style = MaterialTheme.typography.bodySmall,
            color = colors.inkPrimary
        )
    }
}

@Composable
private fun LandProcessFlowCard(
    steps: List<LandProcessStep>
) {
    val colors = LocalTarapurColors.current
    Surface(
        color = DeepForestGreen,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (colors.isDark) {
                    Modifier.border(1.dp, colors.cardBorder, RoundedCornerShape(24.dp))
                } else {
                    Modifier
                }
            )
            .testTag("land_process_flow_card")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Card Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(BrightLimeGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Route,
                        contentDescription = "4-step land process flow",
                        tint = DeepForestGreen,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "जमीन जांच से रसीद तक का सही क्रम",
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "4-Step Official Flow • Tarapur Anchal",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrightLimeGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Vertical Timeline Steps
            steps.forEachIndexed { idx, step ->
                val isLast = idx == steps.lastIndex
                LandProcessStepRow(
                    step = step,
                    icon = iconForLandStep(step.stepNumber),
                    isLast = isLast
                )
            }
        }
    }
}

@Composable
private fun LandProcessStepRow(
    step: LandProcessStep,
    icon: ImageVector,
    isLast: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .testTag("land_flow_step_${step.stepNumber}")
    ) {
        // Left timeline indicator (Numbered Lime badge + vertical connector line)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(36.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(BrightLimeGreen),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${step.stepNumber}",
                    style = MaterialTheme.typography.labelLarge,
                    color = DeepForestGreen,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.5.dp)
                        .weight(1f)
                        .fillMaxHeight()
                        .background(BrightLimeGreen.copy(alpha = 0.45f))
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        // Right step content card
        Surface(
            color = ForestCardDark,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 0.dp else 12.dp)
                .border(1.dp, BrightLimeGreen.copy(alpha = 0.22f), RoundedCornerShape(16.dp))
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(BrightLimeGreen.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = step.title,
                        tint = BrightLimeGreen,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Step ${step.stepNumber}: ${step.title}",
                        style = MaterialTheme.typography.titleSmall,
                        color = BrightLimeGreen,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = step.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite.copy(alpha = 0.92f)
                    )
                }
            }
        }
    }
}

private fun iconForLandStep(stepNumber: Int): ImageVector = when (stepNumber) {
    1 -> Icons.Filled.Search
    2 -> Icons.Filled.Description
    3 -> Icons.Filled.AppRegistration
    else -> Icons.Filled.ReceiptLong
}
