package com.rayy.gemoy.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val GemoyColorScheme = lightColorScheme(
    primary = Accent,
    onPrimary = White,
    primaryContainer = AccentContainer,
    onPrimaryContainer = AccentDark,
    secondary = SoftBlue700,
    onSecondary = White,
    secondaryContainer = SoftBlue100,
    onSecondaryContainer = Ink900,
    background = White,
    onBackground = Ink900,
    surface = White,
    onSurface = Ink900,
    surfaceVariant = SoftBlue50,
    onSurfaceVariant = Ink600,
    outline = Outline,
    outlineVariant = Outline
)

/** Tema GEMOY: selalu terang (putih sebagai primer), tanpa dynamic color agar identitas warna konsisten. */
@Composable
fun GEMOYTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GemoyColorScheme,
        typography = Typography,
        content = content
    )
}
