package com.rava.music.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkScheme = darkColorScheme(
    primary = Amber,
    onPrimary = Ink,
    primaryContainer = Color(0xFF3A2A14),
    onPrimaryContainer = Amber,
    secondary = Sky,
    onSecondary = Ink,
    tertiary = Coral,
    onTertiary = Ink,
    background = Ink,
    onBackground = Mist,
    surface = InkRaised,
    onSurface = Mist,
    surfaceVariant = InkHigh,
    onSurfaceVariant = Slate,
    outline = Color(0xFF33343F),
    outlineVariant = Color(0xFF23252E),
    error = Color(0xFFFF6B6B),
    scrim = Color(0xCC000000),
)

private val LightScheme = lightColorScheme(
    primary = Color(0xFFB4540A),
    onPrimary = Color.White,
    secondary = Color(0xFF0369A1),
    background = Color(0xFFF7F4EF),
    surface = Color(0xFFFFFDF9),
    tertiary = Color(0xFFC2410C),
)

/**
 * The app is designed dark-first: glass surfaces need a rich, dark backdrop
 * to read as glass. Light mode keeps the same structure with a lighter base.
 */
@Composable
fun RavaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkScheme else LightScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as android.app.Activity).window
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = RavaTypography,
        content = content,
    )
}
