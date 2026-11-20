package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val MagicDayColorScheme = lightColorScheme(
    primary = EnchantedViolet,
    onPrimary = Color.White,
    primaryContainer = SoftLilac,
    onPrimaryContainer = EnchantedVioletDark,
    secondary = StardustGold,
    onSecondary = DeepIndigoInk,
    secondaryContainer = ButtercreamGold,
    onSecondaryContainer = DeepIndigoInk,
    tertiary = RainbowTeal,
    onTertiary = Color.White,
    tertiaryContainer = SoftMint,
    onTertiaryContainer = DeepIndigoInk,
    background = SoftPearlCream,
    onBackground = DeepIndigoInk,
    surface = CloudWhite,
    onSurface = DeepIndigoInk,
    surfaceVariant = SoftLilac,
    onSurfaceVariant = PlumSlate,
    outline = SoftCardBorder,
    error = SoftErrorRose,
    onError = Color.White,
    errorContainer = SoftErrorContainer,
    onErrorContainer = SoftErrorRose,
)

private val MagicBedtimeColorScheme = darkColorScheme(
    primary = MoonlitLavender,
    onPrimary = DeepIndigoInk,
    primaryContainer = TwilightCardSurface,
    onPrimaryContainer = MoonlitWhite,
    secondary = StardustGoldBright,
    onSecondary = DeepIndigoInk,
    secondaryContainer = Color(0xFF453678),
    onSecondaryContainer = ButtercreamGold,
    tertiary = RainbowTeal,
    onTertiary = DeepIndigoInk,
    tertiaryContainer = Color(0xFF1F4E5B),
    onTertiaryContainer = SoftMint,
    background = TwilightSkyTop,
    onBackground = MoonlitWhite,
    surface = TwilightCardSurface,
    onSurface = MoonlitWhite,
    surfaceVariant = Color(0xFF392E6E),
    onSurfaceVariant = MoonlitLavender,
    outline = TwilightBorder,
    error = Color(0xFFFDA4AF),
    onError = DeepIndigoInk,
)

val MagicTaskShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun MagicTaskTheme(
    bedtimeMode: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (bedtimeMode) MagicBedtimeColorScheme else MagicDayColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = MagicTaskTypography,
        shapes = MagicTaskShapes,
        content = content,
    )
}
