package com.musecyberlab.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.musecyberlab.core.model.LabModule
import com.musecyberlab.core.subghz.MODULATIONS
import com.musecyberlab.core.subghz.SUBGHZ_BANDS
import com.musecyberlab.core.subghz.SUBGHZ_LESSONS
import com.musecyberlab.core.subghz.quarterWaveCm
import com.musecyberlab.core.subghz.wavelengthMeters

/**
 * Sub-GHz Lab — educational and simulated by necessity: no phone radio
 * covers these bands. The physics shown (wavelength, antenna length)
 * is computed for real; nothing is received or transmitted.
 */
@Composable
fun SubGhzLabScreen(module: LabModule, onBack: () -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberLabColors.Background)
            .padding(20.dp)
    ) {
        item {
            TextButton(onClick = onBack) {
                Text("← Dashboard", color = CyberLabColors.ElectricBlue)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "${module.number}. ${module.title}",
                style = MaterialTheme.typography.headlineSmall,
                color = CyberLabColors.TextPrimary
            )
            Spacer(Modifier.height(6.dp))
            Text(module.summary, style = MaterialTheme.typography.bodyLarge, color = CyberLabColors.TextMuted)
            Spacer(Modifier.height(10.dp))
            Text(
                "SIMULATED — EDUCATIONAL",
                style = MaterialTheme.typography.labelLarge,
                color = CyberLabColors.Orange
            )
            Text(
                "Your phone has no receiver or transmitter for these bands, so this lab teaches them and computes their physics. Nothing here captures, replays, or transmits a signal.",
                style = MaterialTheme.typography.bodyMedium,
                color = CyberLabColors.TextMuted
            )
            Spacer(Modifier.height(20.dp))
            Text("The bands", style = MaterialTheme.typography.titleLarge, color = CyberLabColors.TextPrimary)
            Spacer(Modifier.height(8.dp))
        }
        items(SUBGHZ_BANDS) { band ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberLabColors.Panel),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(band.name, style = MaterialTheme.typography.titleMedium, color = CyberLabColors.Teal)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "${band.region} · ${band.typicalUses}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberLabColors.TextPrimary
                    )
                    Text(
                        "Wavelength ${oneDecimal(wavelengthMeters(band.frequencyMhz))} m · quarter-wave antenna ≈ ${oneDecimal(quarterWaveCm(band.frequencyMhz))} cm",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberLabColors.ElectricBlue
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(band.note, style = MaterialTheme.typography.bodyMedium, color = CyberLabColors.TextMuted)
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        item {
            Spacer(Modifier.height(10.dp))
            Text("How they speak — modulations", style = MaterialTheme.typography.titleLarge, color = CyberLabColors.TextPrimary)
            Spacer(Modifier.height(8.dp))
        }
        items(MODULATIONS) { modulation ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberLabColors.Panel),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(modulation.name, style = MaterialTheme.typography.titleMedium, color = CyberLabColors.Teal)
                    Spacer(Modifier.height(4.dp))
                    Text(modulation.howItWorks, style = MaterialTheme.typography.bodyMedium, color = CyberLabColors.TextMuted)
                    Text(
                        "Used by: ${modulation.whereUsed}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberLabColors.TextPrimary
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        item {
            Spacer(Modifier.height(10.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberLabColors.Panel),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("The road to real hardware", style = MaterialTheme.typography.titleMedium, color = CyberLabColors.Teal)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "A CC1101 transceiver covers roughly 300–928 MHz and is the classic companion chip for this band. In MUSE CyberLab it would arrive as a USB or ESP32-bridged adapter through the HAL — at which point this lab's badge turns REAL for the frequencies the hardware confirms, and stays honest about the rest. Transmission, if ever added, stays inside licence-free bands and local rules.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberLabColors.TextMuted
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            Text("Lessons", style = MaterialTheme.typography.titleLarge, color = CyberLabColors.TextPrimary)
            Spacer(Modifier.height(8.dp))
        }
        items(SUBGHZ_LESSONS) { lesson ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberLabColors.Panel),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(lesson.title, style = MaterialTheme.typography.titleMedium, color = CyberLabColors.Teal)
                    Spacer(Modifier.height(6.dp))
                    Text(lesson.body, style = MaterialTheme.typography.bodyMedium, color = CyberLabColors.TextMuted)
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

private fun oneDecimal(value: Double): String {
    val whole = value.toLong()
    val tenth = ((value - whole) * 10).toLong()
    return "$whole.$tenth"
}
