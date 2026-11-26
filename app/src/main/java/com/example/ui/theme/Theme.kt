package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Immutable
data class TarapurExtendedColors(
    val isDark: Boolean,
    val canvas: Color,
    val cardSurface: Color,
    val subtleSurface: Color,
    val cardBorder: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val inkTertiary: Color,
    val headingAccent: Color,
    val primaryActionBg: Color,
    val primaryActionFg: Color,
    val limeTintBg: Color,
    val limeTintFg: Color,
    val limeTintBorder: Color,
    val whatsappBg: Color,
    val whatsappFg: Color,
    val successBg: Color,
    val successFg: Color,
    val warningBg: Color,
    val warningFg: Color,
    val errorBg: Color,
    val errorFg: Color,
    val headerBorder: Color
)

private val LightExtendedColors = TarapurExtendedColors(
    isDark = false,
    canvas = CanvasOffWhite,
    cardSurface = PureWhite,
    subtleSurface = SoftMintSurface,
    cardBorder = CardOutline,
    inkPrimary = InkPrimary,
    inkSecondary = InkSecondary,
    inkTertiary = InkTertiary,
    headingAccent = DeepForestGreen,
    primaryActionBg = DeepForestGreen,
    primaryActionFg = BrightLimeGreen,
    limeTintBg = LimeSoftTint,
    limeTintFg = DeepForestGreen,
    limeTintBorder = BrightLimeGreen,
    whatsappBg = WhatsAppSoftBg,
    whatsappFg = WhatsAppGreen,
    successBg = StatusSuccessBg,
    successFg = StatusSuccess,
    warningBg = StatusAmberBg,
    warningFg = StatusAmber,
    errorBg = StatusErrorBg,
    errorFg = StatusError,
    headerBorder = ForestElevated
)

private val DarkExtendedColors = TarapurExtendedColors(
    isDark = true,
    canvas = DarkCanvas,
    cardSurface = DarkCardSurface,
    subtleSurface = DarkSurfaceVariant,
    cardBorder = DarkCardOutline,
    inkPrimary = DarkInkPrimary,
    inkSecondary = DarkInkSecondary,
    inkTertiary = DarkInkTertiary,
    headingAccent = BrightLimeGreen,
    primaryActionBg = BrightLimeGreen,
    primaryActionFg = DeepForestGreen,
    limeTintBg = DarkLimeTintBg,
    limeTintFg = BrightLimeGreen,
    limeTintBorder = DarkLimeTintBorder,
    whatsappBg = DarkWhatsAppSoftBg,
    whatsappFg = DarkWhatsAppGreen,
    successBg = DarkStatusSuccessBg,
    successFg = DarkStatusSuccess,
    warningBg = DarkStatusAmberBg,
    warningFg = DarkStatusAmber,
    errorBg = DarkStatusErrorBg,
    errorFg = DarkStatusError,
    headerBorder = DarkCardOutline
)

val LocalTarapurColors = staticCompositionLocalOf { LightExtendedColors }

private val TarapurLightColorScheme = lightColorScheme(
    primary = DeepForestGreen,
    onPrimary = PureWhite,
    primaryContainer = LimeSoftTint,
    onPrimaryContainer = DeepForestGreen,
    secondary = BrightLimeGreen,
    onSecondary = DeepForestGreen,
    secondaryContainer = ForestCardDark,
    onSecondaryContainer = BrightLimeGreen,
    tertiary = WhatsAppGreen,
    onTertiary = PureWhite,
    background = CanvasOffWhite,
    onBackground = InkPrimary,
    surface = PureWhite,
    onSurface = InkPrimary,
    surfaceVariant = SoftMintSurface,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = CanvasOffWhite,
    surfaceContainer = SoftMintSurface,
    surfaceContainerHigh = Color(0xFFE7EFEA),
    surfaceContainerHighest = Color(0xFFDBE7E0),
    inverseSurface = DeepForestGreen,
    inverseOnSurface = PureWhite,
    inversePrimary = BrightLimeGreen,
    outline = CardOutline,
    outlineVariant = LimeBorder,
    error = StatusError,
    onError = PureWhite,
    errorContainer = StatusErrorBg,
    onErrorContainer = StatusError
)

private val TarapurDarkColorScheme = darkColorScheme(
    primary = BrightLimeGreen,
    onPrimary = DeepForestGreen,
    primaryContainer = DarkLimeTintBg,
    onPrimaryContainer = BrightLimeGreen,
    secondary = BrightLimeGreen,
    onSecondary = DeepForestGreen,
    secondaryContainer = ForestElevated,
    onSecondaryContainer = BrightLimeGreen,
    tertiary = DarkWhatsAppGreen,
    onTertiary = DeepForestGreen,
    background = DarkCanvas,
    onBackground = DarkInkPrimary,
    surface = DarkCardSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkSecondary,
    surfaceContainerLowest = Color(0xFF07110C),
    surfaceContainerLow = DarkCanvas,
    surfaceContainer = DarkCardSurface,
    surfaceContainerHigh = DarkSurfaceVariant,
    surfaceContainerHighest = ForestElevated,
    inverseSurface = CanvasOffWhite,
    inverseOnSurface = DeepForestGreen,
    inversePrimary = DeepForestGreen,
    outline = DarkCardOutline,
    outlineVariant = DarkLimeTintBorder,
    error = DarkStatusError,
    onError = DeepForestGreen,
    errorContainer = DarkStatusErrorBg,
    onErrorContainer = DarkStatusError
)

private val TarapurShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TarapurTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> TarapurDarkColorScheme
        else -> TarapurLightColorScheme
    }

    val extendedColors = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val base = if (darkTheme) DarkExtendedColors else LightExtendedColors
        base.copy(
            canvas = colorScheme.background,
            cardSurface = colorScheme.surfaceContainerLow,
            subtleSurface = colorScheme.surfaceContainer,
            cardBorder = colorScheme.outlineVariant,
            inkPrimary = colorScheme.onSurface,
            inkSecondary = colorScheme.onSurfaceVariant,
            headingAccent = colorScheme.primary,
            primaryActionBg = colorScheme.primary,
            primaryActionFg = colorScheme.onPrimary,
            limeTintBg = colorScheme.primaryContainer,
            limeTintFg = colorScheme.onPrimaryContainer,
            limeTintBorder = colorScheme.primary.copy(alpha = 0.45f)
        )
    } else {
        if (darkTheme) DarkExtendedColors else LightExtendedColors
    }

    CompositionLocalProvider(LocalTarapurColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = TarapurShapes,
            content = content
        )
    }
}
