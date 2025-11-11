package com.educacion.domangame.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFFA2D2FF),    // Pastel Blue
    secondary = Color(0xFFFFAFCC),  // Pastel Pink
    tertiary = Color(0xFFCDB4DB),   // Pastel Lavender
    primaryContainer = Color(0xFFBDE0FE),   // Pastel Mint
    secondaryContainer = Color(0xFFFFC8DD), // Pastel Peach
    background = Color(0xFFFFF8F8), // Pastel Background
    surface = Color(0xFFF8F9FF),    // Pastel Surface
    error = Color(0xFFFFAFB0),      // Pastel Coral
    onPrimary = Color(0xFF2D3748),  // Gris oscuro
    onSecondary = Color(0xFF4A5568), // Gris medio
    onBackground = Color(0xFF2D3748),
    onSurface = Color(0xFF2D3748),
    onError = Color(0xFF7B341E)     // Marrón oscuro para contraste
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF7BA7CC),    // Versión oscura de Pastel Blue
    secondary = Color(0xFFCC8CA3),  // Versión oscura de Pastel Pink
    tertiary = Color(0xFFA592B5),   // Versión oscura de Pastel Lavender
    primaryContainer = Color(0xFF8FB8DC),
    secondaryContainer = Color(0xFFD99BAD),
    background = Color(0xFF1A1D24),
    surface = Color(0xFF232734),
    error = Color(0xFFD97777),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White,
)

@Composable
fun DomanLearningAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view)
                .isAppearanceLightStatusBars = darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}