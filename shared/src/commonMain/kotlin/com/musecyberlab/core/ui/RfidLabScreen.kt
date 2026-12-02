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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.musecyberlab.core.model.LabModule
import com.musecyberlab.core.rfid.CARD_FAMILIES
import com.musecyberlab.core.rfid.CardFamily
import com.musecyberlab.core.rfid.MifareClassic1K
import com.musecyberlab.core.rfid.RFID_LESSONS
import com.musecyberlab.core.rfid.UidAnalysis
import com.musecyberlab.core.rfid.analyseUid
import com.musecyberlab.core.rfid.byteToHex

/**
 * RFID Lab — educational and virtual by design, labelled SIMULATED.
 *
 * A phone cannot read 125 kHz or UHF cards at all, so this lab teaches
 * the technology instead of pretending to scan: the card families, the
 * MIFARE Classic memory map, and a UID analyser that does real maths on
 * whatever the user types. Real HF cards belong to the NFC Lab.
 */
@Composable
fun RfidLabScreen(
    module: LabModule,
    onUidAnalysed: (UidAnalysis) -> Unit,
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
            Spacer(Modifier.height(10.dp))
            Text(
                "SIMULATED — EDUCATIONAL",
                style = MaterialTheme.typography.labelLarge,
                color = CyberLabColors.Orange
            )
            Text(
                "Nothing in this lab reads a real card. Your phone has no 125 kHz or UHF radio; for real 13.56 MHz cards, use the NFC Lab.",
                style = MaterialTheme.typography.bodyMedium,
                color = CyberLabColors.TextMuted
            )
            Spacer(Modifier.height(20.dp))
            SectionTitle("Card families")
            Spacer(Modifier.height(8.dp))
        }
        items(CARD_FAMILIES) { family ->
            FamilyCard(family)
            Spacer(Modifier.height(10.dp))
        }
        item {
            Spacer(Modifier.height(10.dp))
            SectionTitle("UID analyser")
            Spacer(Modifier.height(6.dp))
            Text(
                "Type any card UID in hex (4, 7 or 10 bytes) — the analysis is computed for real, on your input.",
                style = MaterialTheme.typography.bodyMedium,
                color = CyberLabColors.TextMuted
            )
            Spacer(Modifier.height(8.dp))
            UidAnalyser(onUidAnalysed)
            Spacer(Modifier.height(20.dp))
            SectionTitle("Memory map — MIFARE Classic 1K")
            Spacer(Modifier.height(6.dp))
            Text(
                "${MifareClassic1K.SECTORS} sectors × ${MifareClassic1K.BLOCKS_PER_SECTOR} blocks × ${MifareClassic1K.BYTES_PER_BLOCK} bytes = ${MifareClassic1K.totalBytes} bytes, of which ${MifareClassic1K.dataBytes} are user data. Tap a sector to inspect its blocks.",
                style = MaterialTheme.typography.bodyMedium,
                color = CyberLabColors.TextMuted
            )
            Spacer(Modifier.height(8.dp))
        }
        item { MemoryMapExplorer() }
        item {
            Spacer(Modifier.height(20.dp))
            SectionTitle("Lessons")
            Spacer(Modifier.height(8.dp))
        }
        items(RFID_LESSONS) { lesson ->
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

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleLarge, color = CyberLabColors.TextPrimary)
}

@Composable
private fun FamilyCard(family: CardFamily) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CyberLabColors.Panel),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(family.name, style = MaterialTheme.typography.titleMedium, color = CyberLabColors.Teal)
            Spacer(Modifier.height(4.dp))
            Text(
                "${family.frequency} · ${family.standards} · range ${family.typicalRange}",
                style = MaterialTheme.typography.bodyMedium,
                color = CyberLabColors.TextPrimary
            )
            Text(
                if (family.phoneCanRead) "Your phone can read these — in the NFC Lab." else "Your phone cannot read these.",
                style = MaterialTheme.typography.bodyMedium,
                color = if (family.phoneCanRead) CyberLabColors.Teal else CyberLabColors.Orange
            )
            Spacer(Modifier.height(4.dp))
            Text(family.note, style = MaterialTheme.typography.bodyMedium, color = CyberLabColors.TextMuted)
        }
    }
}

@Composable
private fun UidAnalyser(onUidAnalysed: (UidAnalysis) -> Unit) {
    var input by remember { mutableStateOf("") }
    var analysis by remember { mutableStateOf<UidAnalysis?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    Column {
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            label = { Text("UID in hex, e.g. 04 A3 B2 C1") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                val result = analyseUid(input)
                if (result == null) {
                    analysis = null
                    error = "That is not a valid UID — enter hex bytes only, 4, 7 or 10 of them."
                } else {
                    analysis = result
                    error = null
                    onUidAnalysed(result)
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = CyberLabColors.ElectricBlue)
        ) { Text("Analyse UID", color = CyberLabColors.Background) }
        if (error != null) {
            Spacer(Modifier.height(8.dp))
            Text(error!!, style = MaterialTheme.typography.bodyMedium, color = CyberLabColors.Orange)
        }
        val result = analysis
        if (result != null) {
            Spacer(Modifier.height(10.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberLabColors.Panel),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(result.uidHex, style = MaterialTheme.typography.titleMedium, color = CyberLabColors.Teal)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "${result.byteCount} bytes · ${result.sizeLabel}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberLabColors.TextPrimary
                    )
                    if (result.manufacturerNote != null) {
                        Text(result.manufacturerNote, style = MaterialTheme.typography.bodyMedium, color = CyberLabColors.TextMuted)
                    }
                    if (result.expectedBcc != null) {
                        Text(
                            "Expected BCC checksum: ${byteToHex(result.expectedBcc.toByte())}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CyberLabColors.TextMuted
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(result.summary, style = MaterialTheme.typography.bodyMedium, color = CyberLabColors.TextMuted)
                }
            }
        }
    }
}

@Composable
private fun MemoryMapExplorer() {
    var selectedSector by remember { mutableStateOf(0) }
    Column {
        for (sector in 0 until MifareClassic1K.SECTORS) {
            val firstBlock = sector * MifareClassic1K.BLOCKS_PER_SECTOR
            Button(
                onClick = { selectedSector = sector },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedSector == sector) CyberLabColors.ElectricBlue else CyberLabColors.Panel
                ),
                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
            ) {
                Text(
                    "Sector $sector — blocks $firstBlock–${firstBlock + 3}",
                    color = if (selectedSector == sector) CyberLabColors.Background else CyberLabColors.TextPrimary
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        val first = selectedSector * MifareClassic1K.BLOCKS_PER_SECTOR
        Card(
            colors = CardDefaults.cardColors(containerColor = CyberLabColors.Panel),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Sector $selectedSector",
                    style = MaterialTheme.typography.titleMedium,
                    color = CyberLabColors.Teal
                )
                Spacer(Modifier.height(6.dp))
                for (block in first until first + MifareClassic1K.BLOCKS_PER_SECTOR) {
                    Text(
                        "Block $block",
                        style = MaterialTheme.typography.labelLarge,
                        color = CyberLabColors.ElectricBlue
                    )
                    Text(
                        MifareClassic1K.blockRole(block),
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberLabColors.TextMuted
                    )
                    Spacer(Modifier.height(6.dp))
                }
                Row {
                    Text(
                        "Reminder: this is the published layout of the chip — not a read of any card.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberLabColors.Orange
                    )
                }
            }
        }
    }
}
