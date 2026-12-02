package com.musecyberlab.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.musecyberlab.core.model.CapabilityKind
import com.musecyberlab.core.model.CapabilityReport
import com.musecyberlab.core.model.LabModule
import com.musecyberlab.core.nfc.NfcScan
import com.musecyberlab.core.nfc.NfcUiState

/**
 * NFC Lab (read-only). Everything shown comes from the platform reader:
 * this screen renders the live [NfcUiState] and the session [scans]; it
 * never simulates a tag.
 */
@Composable
fun NfcLabScreen(
    module: LabModule,
    reports: List<CapabilityReport>,
    state: NfcUiState,
    scans: List<NfcScan>,
    onBack: () -> Unit
) {
    val nfcReport = reports.firstOrNull { it.kind == CapabilityKind.NFC }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberLabColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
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

        if (nfcReport != null) {
            Spacer(Modifier.height(14.dp))
            StateChip(nfcReport.state)
            if (nfcReport.detail.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(nfcReport.detail, style = MaterialTheme.typography.bodyMedium, color = CyberLabColors.TextMuted)
            }
        }

        Spacer(Modifier.height(20.dp))
        when (val s = state) {
            is NfcUiState.Unavailable -> LabMessage(
                "NFC can't run here",
                s.reason
            )
            is NfcUiState.RadioOff -> LabMessage(
                "NFC is turned off",
                s.reason + " Turn NFC on in the phone's settings, then come back to this screen."
            )
            NfcUiState.Waiting -> LabMessage(
                "Ready to scan",
                "Hold an NFC tag against the back of the phone. Reading is read-only — nothing is ever written to a tag."
            )
            is NfcUiState.ReadError -> LabMessage(
                "That read didn't work",
                s.message + " Hold the tag still against the phone and try again."
            )
            is NfcUiState.TagFound -> ScanCard(s.scan)
        }

        if (scans.isNotEmpty()) {
            Spacer(Modifier.height(20.dp))
            Text("THIS SESSION — ${scans.size} SCAN(S)", style = MaterialTheme.typography.labelLarge, color = CyberLabColors.TextPrimary)
            Spacer(Modifier.height(8.dp))
            scans.forEach { scan ->
                Text(
                    "• ${scan.tag.typeLabel} — UID ${scan.tag.idHex} — ${scan.records.size} record(s)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CyberLabColors.TextMuted,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun LabMessage(title: String, body: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CyberLabColors.Panel),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = CyberLabColors.TextPrimary)
            Spacer(Modifier.height(6.dp))
            Text(body, style = MaterialTheme.typography.bodyMedium, color = CyberLabColors.TextMuted)
        }
    }
}

@Composable
private fun ScanCard(scan: NfcScan) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CyberLabColors.Panel),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(scan.tag.typeLabel, style = MaterialTheme.typography.titleMedium, color = CyberLabColors.Teal)
            Spacer(Modifier.height(6.dp))
            Text("UID: ${scan.tag.idHex}", style = MaterialTheme.typography.bodyMedium, color = CyberLabColors.TextPrimary)
            Text(
                "Technologies: ${scan.tag.technologies.joinToString(", ")}",
                style = MaterialTheme.typography.bodyMedium,
                color = CyberLabColors.TextMuted
            )
            if (scan.note.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(scan.note, style = MaterialTheme.typography.bodyMedium, color = CyberLabColors.Orange)
            }
            scan.records.forEach { record ->
                Spacer(Modifier.height(12.dp))
                Text(record.title, style = MaterialTheme.typography.labelLarge, color = CyberLabColors.ElectricBlue)
                if (record.content.isNotEmpty()) {
                    Text(record.content, style = MaterialTheme.typography.bodyLarge, color = CyberLabColors.TextPrimary)
                }
            }
        }
    }
}
