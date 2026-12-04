package com.adit.nurquran.presentation.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Emerald = Color(0xFF0D5B4C)
private val Gold = Color(0xFFD5B56A)
private val Midnight = Color(0xFF071B1A)
private val SurfaceGlass = Color(0xFF12312E)

@Composable
fun NurQuranTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Gold,
            onPrimary = Midnight,
            secondary = Color(0xFF7CC9A7),
            onSecondary = Midnight,
            background = Midnight,
            onBackground = Color(0xFFF2F0E8),
            surface = SurfaceGlass,
            onSurface = Color(0xFFF2F0E8),
            surfaceVariant = Emerald,
            onSurfaceVariant = Color(0xFFD5E5DC),
            outline = Color(0xFF47766A)
        ),
        content = content
    )
}
