package com.treemonitoring.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = Green80, onPrimary = Green10, primaryContainer = Green30, onPrimaryContainer = Green90,
    secondary = Earth80, onSecondary = Earth10, secondaryContainer = Earth30, onSecondaryContainer = Earth90,
    tertiary = Blue80, onTertiary = Blue10, tertiaryContainer = Blue30, onTertiaryContainer = Blue90,
    error = Red80, onError = Red10, errorContainer = Red30, onErrorContainer = Red90,
    background = Grey10, onBackground = Grey90, surface = Grey10, onSurface = Grey90,
    surfaceVariant = Grey30, onSurfaceVariant = Grey80, outline = Grey60
)

private val LightColorScheme = lightColorScheme(
    primary = Green40, onPrimary = White, primaryContainer = Green90, onPrimaryContainer = Green10,
    secondary = Earth40, onSecondary = White, secondaryContainer = Earth90, onSecondaryContainer = Earth10,
    tertiary = Blue40, onTertiary = White, tertiaryContainer = Blue90, onTertiaryContainer = Blue10,
    error = Red40, onError = White, errorContainer = Red90, onErrorContainer = Red10,
    background = Grey99, onBackground = Grey10, surface = Grey99, onSurface = Grey10,
    surfaceVariant = Grey90, onSurfaceVariant = Grey40, outline = Grey60
)

/** The app's own greens on every phone, for contrast in sunlight. */
@Composable
fun TreeMonitoringTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
