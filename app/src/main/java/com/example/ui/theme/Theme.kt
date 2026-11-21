package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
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
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) TarapurDarkColorScheme else TarapurLightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalTarapurColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = TarapurShapes,
            content = content
        )
    }
}
