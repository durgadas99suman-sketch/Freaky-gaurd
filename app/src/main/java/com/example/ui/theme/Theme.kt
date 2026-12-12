package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val FreakyGuardDarkColorScheme = darkColorScheme(
    primary = ElectricOrange,
    onPrimary = OnElectricOrange,
    primaryContainer = ElectricOrangeContainer,
    onPrimaryContainer = ElectricOrangeBright,
    secondary = LightningAmber,
    onSecondary = ObsidianVoid,
    secondaryContainer = LightningAmberContainer,
    onSecondaryContainer = LightningAmber,
    tertiary = SafeEmerald,
    onTertiary = ObsidianVoid,
    tertiaryContainer = SafeEmeraldContainer,
    onTertiaryContainer = SafeEmerald,
    error = CrimsonAlert,
    onError = ChalkWhite,
    errorContainer = CrimsonAlertContainer,
    onErrorContainer = CrimsonAlert,
    background = ObsidianVoid,
    onBackground = ChalkWhite,
    surface = ObsidianSurface,
    onSurface = ChalkWhite,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = SteelMuted,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianElevated,
    outline = ObsidianOutline,
    outlineVariant = ObsidianElevated,
)

val FreakyGuardShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun FreakyGuardTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = FreakyGuardDarkColorScheme,
        typography = FreakyGuardTypography,
        shapes = FreakyGuardShapes,
        content = content,
    )
}
