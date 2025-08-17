package com.nightlight.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = AccentWarmOrange,
    onPrimary = PrimaryBlack,
    primaryContainer = AccentWarmOrange,
    onPrimaryContainer = PrimaryBlack,
    
    secondary = SecondaryDarkGray,
    onSecondary = TextPrimary,
    secondaryContainer = SecondaryDarkGray,
    onSecondaryContainer = TextPrimary,
    
    tertiary = TextSecondary,
    onTertiary = PrimaryBlack,
    tertiaryContainer = TextSecondary,
    onTertiaryContainer = PrimaryBlack,
    
    error = Color(0xFFFF5722),
    onError = TextPrimary,
    errorContainer = Color(0xFFFF5722),
    onErrorContainer = TextPrimary,
    
    background = PrimaryBlack,
    onBackground = TextPrimary,
    
    surface = PrimaryBlack,
    onSurface = TextPrimary,
    surfaceVariant = SecondaryDarkGray,
    onSurfaceVariant = TextSecondary,
    
    outline = TextSecondary,
    outlineVariant = SecondaryDarkGray,
)

private val LightColorScheme = lightColorScheme(
    primary = AccentWarmOrange,
    onPrimary = PrimaryBlack,
    primaryContainer = AccentWarmOrange,
    onPrimaryContainer = PrimaryBlack,
    
    secondary = SecondaryDarkGray,
    onSecondary = TextPrimary,
    secondaryContainer = SecondaryDarkGray,
    onSecondaryContainer = TextPrimary,
    
    tertiary = TextSecondary,
    onTertiary = PrimaryBlack,
    tertiaryContainer = TextSecondary,
    onTertiaryContainer = PrimaryBlack,
    
    error = Color(0xFFFF5722),
    onError = TextPrimary,
    errorContainer = Color(0xFFFF5722),
    onErrorContainer = TextPrimary,
    
    background = PrimaryBlack,
    onBackground = TextPrimary,
    
    surface = PrimaryBlack,
    onSurface = TextPrimary,
    surfaceVariant = SecondaryDarkGray,
    onSurfaceVariant = TextSecondary,
    
    outline = TextSecondary,
    outlineVariant = SecondaryDarkGray,
)

@Composable
fun NightLightTheme(
    darkTheme: Boolean = true, // Always use dark theme
    content: @Composable () -> Unit
) {
    // Always use dark theme for Night Light app
    val nightLightColorScheme = DarkColorScheme
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = PrimaryBlack.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = nightLightColorScheme,
        typography = Typography,
        content = content
    )
}
