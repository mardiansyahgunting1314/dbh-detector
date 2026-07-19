package com.treemonitoring.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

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

@Composable
fun TreeMonitoringTheme(darkTheme: Boolean = isSystemInDarkTheme(), dynamicColor: Boolean = true, content: @Composable () -> Unit) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.surface.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }
    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
