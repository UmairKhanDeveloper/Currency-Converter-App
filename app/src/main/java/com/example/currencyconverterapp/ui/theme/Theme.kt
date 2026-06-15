package com.example.currencyconverterapp.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val FxLightColorScheme = lightColorScheme(
    primary = Color(0xFF1A2B56),
    onPrimary = Color.White,
    secondary = Color(0xFFC5A059),
    onSecondary = Color.White,
    background = Color(0xFFF2F4F7),
    onBackground = Color(0xFF1A2B56),
    surface = Color.White,
    onSurface = Color(0xFF1A2B56),
    surfaceVariant = Color(0xFFEBF0F5),
    onSurfaceVariant = Color(0xFF8B95A5),
    error = Color(0xFFE74C3C),
    onError = Color.White
)

private val FxDarkColorScheme = darkColorScheme(
    primary = Color(0xFFC5A059),
    onPrimary = Color(0xFF1A2B56),
    secondary = Color(0xFFC5A059),
    onSecondary = Color(0xFF1A2B56),
    background = Color(0xFF0F1729),
    onBackground = Color(0xFFE8ECF1),
    surface = Color(0xFF1A2B48),
    onSurface = Color(0xFFE8ECF1),
    surfaceVariant = Color(0xFF1A2744),
    onSurfaceVariant = Color(0xFF9AA8BC),
    error = Color(0xFFE74C3C),
    onError = Color.White
)

@Composable
fun CurrencyConverterAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) FxPalette.Dark else FxPalette.Light
    val colorScheme = if (darkTheme) FxDarkColorScheme else FxLightColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = palette.background.toArgb()
            window.navigationBarColor = palette.surface.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalFxPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
