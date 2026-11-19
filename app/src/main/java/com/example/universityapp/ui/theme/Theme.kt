package com.example.universityapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = IndigoLight,
    onPrimary = Color.White,
    primaryContainer = IndigoDark,
    onPrimaryContainer = IndigoLight,
    secondary = CyanLight,
    onSecondary = Color(0xFF082F49),
    secondaryContainer = CyanDark,
    onSecondaryContainer = CyanLight,
    tertiary = Amber,
    background = Color(0xFF0B0D17),
    surface = Color(0xFF12142A),
    surfaceVariant = Color(0xFF1E2140),
    onSurface = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFFA3ADC2),
    outline = Color(0xFF3E4263)
)

private val LightColorScheme = lightColorScheme(
    primary = Indigo,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E7FF),
    onPrimaryContainer = IndigoDark,
    secondary = Cyan,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = CyanDark,
    tertiary = Amber,
    background = Color(0xFFF7F7FB),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFEEF0F8),
    onSurface = Color(0xFF1A1C2E),
    onSurfaceVariant = Color(0xFF5B6079),
    outline = Color(0xFFC7CADF)
)

@Composable
fun UniversityAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}