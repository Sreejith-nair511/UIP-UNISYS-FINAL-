package com.example.digitalstethoscope.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val AppColorScheme = darkColorScheme(
    primary = CyberBlue,
    onPrimary = DarkBg,
    primaryContainer = DarkCard,
    onPrimaryContainer = CyberBlue,
    secondary = NeonGreen,
    onSecondary = DarkBg,
    secondaryContainer = DarkCardAlt,
    onSecondaryContainer = NeonGreen,
    tertiary = WarningAmber,
    background = DarkBg,
    onBackground = TextPrimary,
    surface = DarkSurface,
    onSurface = TextPrimary,
    surfaceVariant = DarkCard,
    onSurfaceVariant = TextSecondary,
    error = CriticalRed,
    onError = TextPrimary,
    outline = PanelBorder
)

@Composable
fun DigitalStethoscopeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = Typography,
        content = content
    )
}
