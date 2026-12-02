package com.musecyberlab.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.musecyberlab.core.AppInfo
import com.musecyberlab.core.model.LabModules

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

/**
 * Milestone 1 home screen: branded splash-to-home placeholder that proves
 * the shared module is linked and renders the real module catalogue.
 * The full dashboard arrives in Milestone 2.
 */
@Composable
fun CyberLabHome() {
    CyberLabTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(CyberLabColors.Background)
                .padding(24.dp)
        ) {
            Text(AppInfo.NAME, style = MaterialTheme.typography.headlineMedium, color = CyberLabColors.ElectricBlue)
            Text(AppInfo.TAGLINE, style = MaterialTheme.typography.titleMedium, color = CyberLabColors.Teal)
            Text(
                "Foundation build ${AppInfo.VERSION} — ${LabModules.ALL.size} laboratory modules registered.",
                style = MaterialTheme.typography.bodyMedium,
                color = CyberLabColors.TextMuted,
                modifier = Modifier.padding(top = 16.dp, bottom = 16.dp)
            )
            LabModules.ALL.forEach { module ->
                Text(
                    "▸ ${module.title}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = CyberLabColors.TextPrimary,
                    modifier = Modifier.padding(vertical = 3.dp)
                )
            }
        }
    }
}
