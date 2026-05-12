package com.kashtakala.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFD7CCC8),
    secondary = Color(0xFFBCAAA4),
    tertiary = Color(0xFF8D6E63)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF8D6E63),
    secondary = Color(0xFF6D4C41),
    tertiary = Color(0xFF4E342E),
    background = Color(0xFFFBF9F8)
)

@Composable
fun KashtaKalaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
