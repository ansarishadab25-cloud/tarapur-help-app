package com.example.ui.components

import android.provider.Settings
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.LocalTarapurColors

/**
 * Calm, slow-drifting ambient aurora background inspired by Tarapur's
 * Deep Forest Green & soft lime civic palette.
 *
 * Uses very long, gentle oscillation cycles (18–28s) for a serene feel with
 * minimal GPU overhead, and automatically falls back to a static gradient
 * when system animations are disabled.
 */
@Composable
fun TarapurAmbientBackground(
    modifier: Modifier = Modifier,
    forceDark: Boolean? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = LocalTarapurColors.current
    val isDark = forceDark ?: colors.isDark
    val context = LocalContext.current

    val animationsEnabled = remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) > 0f
        }.getOrDefault(true)
    }

    val driftA: Float
    val driftB: Float
    val driftC: Float

    if (animationsEnabled) {
        val transition = rememberInfiniteTransition(label = "tarapur_ambient_bg")
        val animA by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 19_000, easing = EaseInOutSine),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ambient_orb_a"
        )
        val animB by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 24_000, easing = EaseInOutSine),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ambient_orb_b"
        )
        val animC by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 29_000, easing = EaseInOutSine),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ambient_orb_c"
        )
        driftA = animA
        driftB = animB
        driftC = animC
    } else {
        driftA = 0.35f
        driftB = 0.6f
        driftC = 0.25f
    }

    val baseColors = remember(isDark) {
        if (isDark) {
            listOf(
                Color(0xFF04100B),
                Color(0xFF081D14),
                Color(0xFF05130E)
            )
        } else {
            listOf(
                Color(0xFFF6FAF5),
                Color(0xFFECF4EE),
                Color(0xFFF4F7F2)
            )
        }
    }

    val orbAColor = remember(isDark) {
        if (isDark) BrightLimeGreen.copy(alpha = 0.11f) else BrightLimeGreen.copy(alpha = 0.18f)
    }
    val orbBColor = remember(isDark) {
        if (isDark) Color(0xFF1E6A4A).copy(alpha = 0.30f) else Color(0xFF52B788).copy(alpha = 0.12f)
    }
    val orbCColor = remember(isDark) {
        if (isDark) Color(0xFF0E4A3E).copy(alpha = 0.26f) else Color(0xFF95D5B2).copy(alpha = 0.16f)
    }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawRect(
                brush = Brush.verticalGradient(
                    colors = baseColors,
                    startY = 0f,
                    endY = h
                )
            )

            // Slow top-right lime mist orb
            val centerA = Offset(
                x = w * (0.86f - 0.22f * driftA),
                y = h * (0.14f + 0.10f * driftA)
            )
            val radiusA = maxOf(w, h) * 0.48f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(orbAColor, Color.Transparent),
                    center = centerA,
                    radius = radiusA
                ),
                radius = radiusA,
                center = centerA
            )

            // Slow mid-left forest/sage orb
            val centerB = Offset(
                x = w * (0.12f + 0.24f * driftB),
                y = h * (0.50f - 0.12f * driftB)
            )
            val radiusB = maxOf(w, h) * 0.56f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(orbBColor, Color.Transparent),
                    center = centerB,
                    radius = radiusB
                ),
                radius = radiusB,
                center = centerB
            )

            // Slow bottom-right cool mint/teal orb
            val centerC = Offset(
                x = w * (0.80f - 0.30f * driftC),
                y = h * (0.86f - 0.14f * driftC)
            )
            val radiusC = maxOf(w, h) * 0.52f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(orbCColor, Color.Transparent),
                    center = centerC,
                    radius = radiusC
                ),
                radius = radiusC,
                center = centerC
            )
        }

        content()
    }
}
