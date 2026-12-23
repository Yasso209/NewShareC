package com.newsharec.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Midnight = Color(0xFF0A0E13)
private val DeepSurface = Color(0xFF101820)
private val Teal = Color(0xFF2EE6C8)
private val LightTeal = Color(0xFF0E806F)

private val DarkColors = darkColorScheme(
    primary = Teal, onPrimary = Color(0xFF05231E),
    secondary = Color(0xFF98B8B2), background = Midnight,
    onBackground = Color(0xFFF3F6F8), surface = DeepSurface,
    onSurface = Color(0xFFF3F6F8), surfaceVariant = Color(0xFF1B2831),
    onSurfaceVariant = Color(0xFFB1BEC9)
)
private val LightColors = lightColorScheme(
    primary = LightTeal, onPrimary = Color.White,
    secondary = Color(0xFF4D6962), background = Color(0xFFF4F7F6),
    onBackground = Color(0xFF17211F), surface = Color.White,
    onSurface = Color(0xFF17211F), surfaceVariant = Color(0xFFE6EFEC),
    onSurfaceVariant = Color(0xFF4D625B)
)

@Composable
fun NewShareCTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkTheme) DarkColors else LightColors, content = content)
}