package com.musecyberlab.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.musecyberlab.core.data.filterEntries
import com.musecyberlab.core.data.formatTimestamp
import com.musecyberlab.core.data.modulesPresent
import com.musecyberlab.core.model.ActivityEntry
import com.musecyberlab.core.model.LabModule
import com.musecyberlab.core.model.LabModules

/**
 * Activity & Reports — the persistent log of everything the labs have
 * done, read from SQLite. Entries carry their reality honestly: REAL for
 * hardware-backed results, SIMULATED for anything a simulator produced.
 */
@Composable
fun ActivityScreen(
    module: LabModule,
    entries: List<ActivityEntry>,
    onClear: () -> Unit,
    onBack: () -> Unit
) {
    var filter by remember { mutableStateOf<String?>(null) }
    val visible = filterEntries(entries, filter)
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
            Text(
                "${entries.size} recorded event(s), stored on this device. Newest first.",
                style = MaterialTheme.typography.bodyLarge,
                color = CyberLabColors.TextMuted
            )
            Spacer(Modifier.height(14.dp))

            Row {
                FilterChip("All", filter == null) { filter = null }
                modulesPresent(entries).forEach { moduleId ->
                    Spacer(Modifier.width(8.dp))
                    FilterChip(LabModules.byId(moduleId)?.title ?: moduleId, filter == moduleId) {
                        filter = moduleId
                    }
                }
            }
            Spacer(Modifier.height(10.dp))

            if (entries.isNotEmpty()) {
                Button(
                    onClick = onClear,
                    colors = ButtonDefaults.buttonColors(containerColor = CyberLabColors.Orange)
                ) { Text("Clear history", color = CyberLabColors.Background) }
                Spacer(Modifier.height(16.dp))
            }
        }

        if (visible.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CyberLabColors.Panel),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            if (entries.isEmpty()) "Nothing recorded yet" else "Nothing in this filter",
                            style = MaterialTheme.typography.titleMedium,
                            color = CyberLabColors.TextPrimary
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            if (entries.isEmpty()) {
                                "Use the labs — scan an NFC tag, run a BLE scan, transmit an IR frame — and their results will be kept here."
                            } else {
                                "No entries from this module yet."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = CyberLabColors.TextMuted
                        )
                    }
                }
            }
        } else {
            items(visible, key = { it.id }) { entry ->
                EntryCard(entry)
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun FilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) CyberLabColors.ElectricBlue else CyberLabColors.Panel
        )
    ) {
        Text(label, color = if (selected) CyberLabColors.Background else CyberLabColors.TextPrimary)
    }
}

@Composable
private fun EntryCard(entry: ActivityEntry) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CyberLabColors.Panel),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row {
                Text(
                    if (entry.simulated) "SIMULATED" else "REAL",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (entry.simulated) CyberLabColors.Orange else CyberLabColors.Teal
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    LabModules.byId(entry.moduleId)?.title ?: entry.moduleId,
                    style = MaterialTheme.typography.labelLarge,
                    color = CyberLabColors.ElectricBlue
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    formatTimestamp(entry.timestampMillis),
                    style = MaterialTheme.typography.labelLarge,
                    color = CyberLabColors.TextMuted
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(entry.title, style = MaterialTheme.typography.titleMedium, color = CyberLabColors.TextPrimary)
            if (entry.detail.isNotEmpty()) {
                Text(entry.detail, style = MaterialTheme.typography.bodyMedium, color = CyberLabColors.TextMuted)
            }
        }
    }
}
