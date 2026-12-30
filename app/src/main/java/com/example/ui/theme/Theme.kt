package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class PocketPilotExtendedColors(
    val navyHero: Color,
    val navySidebar: Color,
    val onNavy: Color,
    val onNavyMuted: Color,
    val emerald: Color,
    val emeraldContainer: Color,
    val onEmeraldContainer: Color,
    val aiBlue: Color,
    val aiContainer: Color,
    val aiBorder: Color,
    val onAiContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val onDangerContainer: Color
)

private val LightExtendedColors = PocketPilotExtendedColors(
    navyHero = NavyPrimary,
    navySidebar = NavyPrimary,
    onNavy = OnNavy,
    onNavyMuted = OnNavyMuted,
    emerald = EmeraldBright,
    emeraldContainer = EmeraldContainer,
    onEmeraldContainer = OnEmeraldContainer,
    aiBlue = BlueBright,
    aiContainer = BlueContainer,
    aiBorder = BlueBorder,
    onAiContainer = OnBlueContainer,
    warning = AmberWarning,
    warningContainer = AmberContainer,
    onWarningContainer = OnAmberContainer,
    danger = CrimsonError,
    dangerContainer = CrimsonContainer,
    onDangerContainer = OnCrimsonContainer
)

private val DarkExtendedColors = PocketPilotExtendedColors(
    navyHero = Color(0xFF152E54),
    navySidebar = Color(0xFF0C1829),
    onNavy = Color(0xFFF1F5F9),
    onNavyMuted = Color(0xFF9FB2CC),
    emerald = EmeraldLight,
    emeraldContainer = Color(0xFF0A3628),
    onEmeraldContainer = Color(0xFF6EE7B7),
    aiBlue = Color(0xFF60A5FA),
    aiContainer = Color(0xFF132645),
    aiBorder = Color(0xFF1E3A6E),
    onAiContainer = Color(0xFFBFDBFE),
    warning = Color(0xFFFBBF24),
    warningContainer = Color(0xFF3E2A08),
    onWarningContainer = Color(0xFFFDE68A),
    danger = Color(0xFFF87171),
    dangerContainer = Color(0xFF451217),
    onDangerContainer = Color(0xFFFECACA)
)

private val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = OnNavy,
    primaryContainer = LightSurfaceContainerHigh,
    onPrimaryContainer = NavyPrimary,
    secondary = EmeraldPrimary,
    onSecondary = Color.White,
    secondaryContainer = EmeraldContainer,
    onSecondaryContainer = OnEmeraldContainer,
    tertiary = BlueTertiary,
    onTertiary = Color.White,
    tertiaryContainer = BlueContainer,
    onTertiaryContainer = OnBlueContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceVariant,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = CrimsonError,
    onError = Color.White,
    errorContainer = CrimsonContainer,
    onErrorContainer = OnCrimsonContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF93C5FD),
    onPrimary = NavyDeep,
    primaryContainer = NavyContainer,
    onPrimaryContainer = Color(0xFFE0EDFF),
    secondary = EmeraldLight,
    onSecondary = Color(0xFF003826),
    secondaryContainer = Color(0xFF0A3628),
    onSecondaryContainer = Color(0xFF6EE7B7),
    tertiary = Color(0xFF60A5FA),
    onTertiary = NavyDeep,
    tertiaryContainer = Color(0xFF132645),
    onTertiaryContainer = Color(0xFFBFDBFE),
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceVariant,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF451217),
    onErrorContainer = Color(0xFFFECACA)
)

val PocketPilotShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

object PocketPilotThemeTokens {
    val colors: PocketPilotExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalExtendedColors.current
}

@Composable
fun PocketPilotTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PocketPilotTypography,
            shapes = PocketPilotShapes,
            content = content
        )
    }
}
