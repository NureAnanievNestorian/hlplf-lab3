package com.nestorian87.hlplf_lab3.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Orange30,
    onPrimary = Orange90,
    secondary = Sand40,
    onSecondary = Orange90,
    tertiary = Orange20,
    background = Color(0xFF16110D),
    onBackground = Color(0xFFFBEFE6),
    surface = Color(0xFF1F1711),
    onSurface = Color(0xFFFBEFE6)
)

private val LightColorScheme = lightColorScheme(
    primary = Orange40,
    onPrimary = Color.White,
    secondary = Sand40,
    onSecondary = Orange90,
    tertiary = Orange50,
    background = Orange10,
    onBackground = Color(0xFF23160B),
    surface = Color.White,
    onSurface = Color(0xFF23160B),
    surfaceVariant = Orange20,
    onSurfaceVariant = Color(0xFF5A4533),
    outline = Color(0xFFD39A5D)
)

@Composable
fun Hlplflab3Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
