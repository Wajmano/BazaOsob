package com.wajman.bazaosob.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF1F5F5B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC4E9E4),
    onPrimaryContainer = Color(0xFF00201E),
    secondaryContainer = Color(0xFFCFE6E2),
    onSecondaryContainer = Color(0xFF06201D),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9AD1CB),
    onPrimary = Color(0xFF003733),
    primaryContainer = Color(0xFF1F4F4B),
    onPrimaryContainer = Color(0xFFC4E9E4),
    secondaryContainer = Color(0xFF324B48),
    onSecondaryContainer = Color(0xFFCFE6E2),
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content,
    )
}
