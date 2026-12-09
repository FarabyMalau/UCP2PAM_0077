package com.example.ternakku.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF1B5E20),           // Hijau Tua Peternakan
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC8E6C9),  // Hijau Lembut
    onPrimaryContainer = Color(0xFF0A330E),
    secondary = Color(0xFF5D4037),         // Cokelat Tanah Hangat
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD7CCC8),
    onSecondaryContainer = Color(0xFF281812),
    background = Color(0xFFF6F8F5),        // Putih Kehijauan Bersih
    surface = Color.White,
    surfaceVariant = Color(0xFFE8EFE7),
    error = Color(0xFFB3261E),
    errorContainer = Color(0xFFFFDAD6)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF81C784),
    onPrimary = Color(0xFF003910),
    primaryContainer = Color(0xFF1B5E20),
    onPrimaryContainer = Color(0xFFC8E6C9),
    secondary = Color(0xFFBCAAA4),
    onSecondary = Color(0xFF321E18),
    background = Color(0xFF121612),
    surface = Color(0xFF1B201B)
)

@Composable
fun TernakKUTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}