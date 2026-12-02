package com.musecyberlab.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.musecyberlab.core.data.formatTimestamp
import com.musecyberlab.core.files.AppFileEntry
import com.musecyberlab.core.files.formatSize
import com.musecyberlab.core.model.LabModule

/**
 * File Manager — the app's own storage, and nothing beyond it.
 *
 * Shows the files MUSE CyberLab itself owns (its database, its exports)
 * and writes the activity report to a shareable file. It deliberately
 * cannot browse the rest of the device.
 */
@Composable
fun FileManagerScreen(
    module: LabModule,
    files: List<AppFileEntry>,
    storageNote: String,
    exportResult: String?,
    onRefresh: () -> Unit,
    onExport: () -> Unit,
    onBack: () -> Unit
) {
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
            Spacer(Modifier.height(8.dp))
            Text(
                storageNote,
                style = MaterialTheme.typography.bodyMedium,
                color = CyberLabColors.TextMuted
            )
            Spacer(Modifier.height(14.dp))
            Row {
                Button(
                    onClick = onExport,
                    colors = ButtonDefaults.buttonColors(containerColor = CyberLabColors.ElectricBlue)
                ) { Text("Export activity report", color = CyberLabColors.Background) }
                TextButton(onClick = onRefresh) {
                    Text("Refresh", color = CyberLabColors.ElectricBlue)
                }
            }
            if (exportResult != null) {
                Spacer(Modifier.height(6.dp))
                Text(exportResult, style = MaterialTheme.typography.bodyMedium, color = CyberLabColors.Teal)
            }
            Spacer(Modifier.height(16.dp))
        }
        if (files.isEmpty()) {
            item {
                Text(
                    "No files yet — the database appears here once the app has run, and exports land here too.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CyberLabColors.TextMuted
                )
            }
        } else {
            items(files, key = { it.name }) { file ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CyberLabColors.Panel),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            if (file.isDirectory) file.name + "/" else file.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = CyberLabColors.TextPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${formatSize(file.sizeBytes)} · modified ${formatTimestamp(file.modifiedMillis)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CyberLabColors.TextMuted
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}
