package com.musecyberlab.core.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Brand palette from the product brief: deep black, charcoal, electric blue / teal, subtle orange. */
object CyberLabColors {
    val Background = Color(0xFF05070A)
    val Panel = Color(0xFF12161C)
    val ElectricBlue = Color(0xFF2E9BFF)
    val Teal = Color(0xFF17C3B2)
    val Orange = Color(0xFFFF8C42)
    val TextPrimary = Color(0xFFE8EEF4)
    val TextMuted = Color(0xFF8A97A5)
}

@Composable
fun CyberLabTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = CyberLabColors.ElectricBlue,
            secondary = CyberLabColors.Teal,
            tertiary = CyberLabColors.Orange,
            background = CyberLabColors.Background,
            surface = CyberLabColors.Panel,
            onBackground = CyberLabColors.TextPrimary,
            onSurface = CyberLabColors.TextPrimary
        ),
        content = content
    )
}
