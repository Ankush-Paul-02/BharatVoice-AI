package com.bharatvoice.ai.core.design

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class BharatVoiceColors(
    val canvasBackground: Color = WarmOffWhite,
    val cardSurface: Color = PureWhite,
    val subtleSurface: Color = SubtleSurface,
    val border: Color = HairlineBorder,
    val primaryText: Color = NearBlack,
    val secondaryText: Color = NeutralGrey,
    val accent: Color = DeepBlue,
    val accentTint: Color = DeepBlueTint,
    val accentBorder: Color = DeepBlueBorder,
    val success: Color = SuccessGreen,
    val successTint: Color = SuccessGreenTint,
    val successBorder: Color = SuccessGreenBorder,
    val warning: Color = WarningOrange,
    val warningTint: Color = WarningOrangeTint,
    val warningBorder: Color = WarningOrangeBorder,
    val confirmationBg: Color = ConfirmationYellowBg,
    val confirmationBorder: Color = ConfirmationYellowBorder,
    val confirmationText: Color = ConfirmationYellowText,
    val danger: Color = DangerRed,
    val dangerDark: Color = DangerRedDark,
    val dangerTint: Color = DangerRedTint,
    val dangerBorder: Color = DangerRedBorder
)

val LocalBharatVoiceColors = staticCompositionLocalOf { BharatVoiceColors() }

private val BharatVoiceLightColorScheme = lightColorScheme(
    primary = DeepBlue,
    onPrimary = PureWhite,
    primaryContainer = DeepBlueTint,
    onPrimaryContainer = DeepBlue,
    secondary = NeutralGrey,
    onSecondary = PureWhite,
    secondaryContainer = SubtleSurface,
    onSecondaryContainer = NearBlack,
    tertiary = SuccessGreen,
    onTertiary = PureWhite,
    background = WarmOffWhite,
    onBackground = NearBlack,
    surface = PureWhite,
    onSurface = NearBlack,
    surfaceVariant = SubtleSurface,
    onSurfaceVariant = NeutralGrey,
    outline = HairlineBorder,
    error = DangerRed,
    onError = PureWhite,
    errorContainer = DangerRedTint,
    onErrorContainer = DangerRedDark
)

private val BharatVoiceShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BharatVoiceTheme(
    content: @Composable () -> Unit
) {
    val extendedColors = BharatVoiceColors()
    CompositionLocalProvider(LocalBharatVoiceColors provides extendedColors) {
        MaterialTheme(
            colorScheme = BharatVoiceLightColorScheme,
            typography = BharatVoiceTypography,
            shapes = BharatVoiceShapes,
            content = content
        )
    }
}

object BharatVoiceDesign {
    val colors: BharatVoiceColors
        @Composable get() = LocalBharatVoiceColors.current
}
