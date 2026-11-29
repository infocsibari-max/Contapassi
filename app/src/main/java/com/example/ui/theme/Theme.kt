package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ObsidianColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = ObsidianInk,
    primaryContainer = Color(0xFF3A2E17),
    onPrimaryContainer = ChampagneGoldBright,
    secondary = JewelAmethyst,
    onSecondary = ObsidianBg,
    secondaryContainer = Color(0xFF2F2544),
    onSecondaryContainer = Color(0xFFE6DAFF),
    tertiary = JewelEmerald,
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = IvoryText,
    surface = ObsidianSurface,
    onSurface = IvoryText,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = IvoryTextMuted,
    surfaceContainerLowest = Color(0xFF0B0A0E),
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceHigh,
    surfaceContainerHigh = ObsidianSurfaceHighest,
    outline = ObsidianOutline,
    outlineVariant = Color(0xFF2B2536),
    error = ErrorCoral,
    onError = ObsidianBg
)

private val AlabasterColorScheme = lightColorScheme(
    primary = BurnishedGold,
    onPrimary = Color.White,
    primaryContainer = BurnishedGoldContainer,
    onPrimaryContainer = Color(0xFF311F00),
    secondary = Color(0xFF5D468A),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEBE2FF),
    onSecondaryContainer = Color(0xFF26144D),
    tertiary = Color(0xFF1B7A58),
    onTertiary = Color.White,
    background = AlabasterBg,
    onBackground = EspressoText,
    surface = AlabasterSurface,
    onSurface = EspressoText,
    surfaceVariant = AlabasterSurfaceHigh,
    onSurfaceVariant = EspressoTextMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFDFBF7),
    surfaceContainer = AlabasterSurfaceHigh,
    surfaceContainerHigh = AlabasterSurfaceHighest,
    outline = AlabasterOutline,
    outlineVariant = Color(0xFFEAE1D4),
    error = ErrorCoralDark,
    onError = Color.White
)

private val AtelierShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun PersonaOrganizerTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ObsidianColorScheme else AlabasterColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AtelierShapes,
        content = content
    )
}
