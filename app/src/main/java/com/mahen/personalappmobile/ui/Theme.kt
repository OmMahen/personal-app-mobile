package com.mahen.personalappmobile.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val PersonalAppColors = lightColorScheme(
    primary = Color(0xFF4F46E5),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E7FF),
    onPrimaryContainer = Color(0xFF24206B),
    secondary = Color(0xFF0F766E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCFBF1),
    onSecondaryContainer = Color(0xFF134E4A),
    background = Color(0xFFF7F8FC),
    onBackground = Color(0xFF171923),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF171923),
    surfaceVariant = Color(0xFFF0F1F7),
    onSurfaceVariant = Color(0xFF555B6E),
    outline = Color(0xFFD9DCE7),
    error = Color(0xFFB42318)
)

@Composable
fun PersonalAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PersonalAppColors,
        content = content
    )
}
