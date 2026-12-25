package com.example.ui.components

import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.TarapurConstants

@Immutable
data class FriendlyCategoryStyle(
    val hindiLabel: String,
    val emoji: String,
    val accent: Color,
    val containerLight: Color,
    val containerDark: Color,
    val icon: ImageVector
) {
    fun containerColor(isDark: Boolean): Color = if (isDark) containerDark else containerLight
}

object FriendlyCategoryVisuals {
    val quickHelp = FriendlyCategoryStyle(
        hindiLabel = "तुरंत मदद",
        emoji = "⚡",
        accent = Color(0xFFD97706),
        containerLight = Color(0xFFFEF3C7),
        containerDark = Color(0xFF3A280A),
        icon = Icons.Filled.Bolt
    )
    val pickupDelivery = FriendlyCategoryStyle(
        hindiLabel = "सामान लाना",
        emoji = "📦",
        accent = Color(0xFF2563EB),
        containerLight = Color(0xFFDBEAFE),
        containerDark = Color(0xFF13294A),
        icon = Icons.Filled.LocalShipping
    )
    val repairTech = FriendlyCategoryStyle(
        hindiLabel = "मरम्मत काम",
        emoji = "🔧",
        accent = Color(0xFF7C3AED),
        containerLight = Color(0xFFEDE9FE),
        containerDark = Color(0xFF2A194B),
        icon = Icons.Filled.Build
    )
    val urgentBlood = FriendlyCategoryStyle(
        hindiLabel = "खून चाहिए",
        emoji = "🩸",
        accent = Color(0xFFDC2626),
        containerLight = Color(0xFFFEE2E2),
        containerDark = Color(0xFF451518),
        icon = Icons.Filled.Bloodtype
    )
    val general = FriendlyCategoryStyle(
        hindiLabel = "मदद",
        emoji = "🤝",
        accent = Color(0xFF059669),
        containerLight = Color(0xFFD1FAE5),
        containerDark = Color(0xFF103527),
        icon = Icons.Filled.Handshake
    )

    fun forCategory(category: String): FriendlyCategoryStyle = when (category) {
        TarapurConstants.CATEGORY_QUICK_HELP -> quickHelp
        TarapurConstants.CATEGORY_PICKUP_DELIVERY -> pickupDelivery
        TarapurConstants.CATEGORY_REPAIR_TECH -> repairTech
        TarapurConstants.CATEGORY_URGENT_BLOOD -> urgentBlood
        else -> general
    }

    fun shortHindiPill(category: String): String = when (category) {
        "All" -> "सभी"
        TarapurConstants.CATEGORY_QUICK_HELP -> "⚡ तुरंत मदद"
        TarapurConstants.CATEGORY_PICKUP_DELIVERY -> "📦 सामान"
        TarapurConstants.CATEGORY_REPAIR_TECH -> "🔧 मरम्मत"
        TarapurConstants.CATEGORY_URGENT_BLOOD -> "🩸 खून"
        else -> category
    }
}

/**
 * Tactile spring scale press animation so cards and buttons feel lively and responsive.
 */
fun Modifier.bouncyClickable(
    pressedScale: Float = 0.95f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 450f),
        label = "bouncy_press_scale"
    )
    this
        .scale(scale)
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
}

/**
 * Subtle breathing live indicator dot for active helpers, urgent blood, and voice AI.
 */
@Composable
fun LivePulseDot(
    color: Color,
    dotSize: Dp = 8.dp,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "live_pulse_dot")
    val pulseScale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_scale"
    )
    val pulseAlpha by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_alpha"
    )

    Box(
        modifier = modifier.size(dotSize * 2f),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(dotSize)
                .scale(pulseScale)
                .clip(CircleShape)
                .background(color.copy(alpha = pulseAlpha))
        )
        Box(
            modifier = Modifier
                .size(dotSize)
                .clip(CircleShape)
                .background(color)
        )
    }
}
