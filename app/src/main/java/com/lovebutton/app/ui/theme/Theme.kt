package com.lovebutton.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LoveColors = lightColorScheme(
    primary = Color(0xFFD85C87),
    onPrimary = Color.White,
    secondary = Color(0xFFB85A7B),
    background = Color(0xFFFFF8F5),
    surface = Color(0xFFFFFBFA),
    onBackground = Color(0xFF66384A),
    onSurface = Color(0xFF66384A)
)

@Composable
fun LoveButtonTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LoveColors,
        content = content
    )
}
