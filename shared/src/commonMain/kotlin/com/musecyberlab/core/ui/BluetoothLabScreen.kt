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
import com.musecyberlab.core.ble.BleDevice
import com.musecyberlab.core.ble.BleServiceNames
import com.musecyberlab.core.ble.BleUiState
import com.musecyberlab.core.ble.signalLabel
import com.musecyberlab.core.model.CapabilityKind
import com.musecyberlab.core.model.CapabilityReport
import com.musecyberlab.core.model.LabModule

/**
 * Bluetooth Lab — real BLE discovery. The device list renders exactly
 * what the platform scanner reports; nothing is simulated or padded.
 * Actions (scan start/stop, permission request) are platform callbacks.
 */
@Composable
fun BluetoothLabScreen(
    module: LabModule,
    reports: List<CapabilityReport>,
    state: BleUiState,
    devices: List<BleDevice>,
    onStartScan: () -> Unit,
    onStopScan: () -> Unit,
    onRequestPermission: () -> Unit,
    onBack: () -> Unit
) {
    val bleReport = reports.firstOrNull { it.kind == CapabilityKind.BLUETOOTH_LE }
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
            if (bleReport != null) {
                Spacer(Modifier.height(14.dp))
                StateChip(bleReport.state)
                if (bleReport.detail.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(bleReport.detail, style = MaterialTheme.typography.bodyMedium, color = CyberLabColors.TextMuted)
                }
            }
            Spacer(Modifier.height(20.dp))
        }

        when (val s = state) {
            is BleUiState.Unavailable -> item { BleMessage("Bluetooth can't run here", s.reason) }
            is BleUiState.RadioOff -> item {
                BleMessage(
                    "Bluetooth is turned off",
                    s.reason + " Turn Bluetooth on in the phone's settings, then come back to this screen."
                )
            }
            is BleUiState.PermissionRequired -> item {
                BleMessage("Permission needed", s.reason)
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onRequestPermission,
                    colors = ButtonDefaults.buttonColors(containerColor = CyberLabColors.ElectricBlue)
                ) { Text("Grant Bluetooth permission", color = CyberLabColors.Background) }
                Spacer(Modifier.height(16.dp))
            }
            is BleUiState.PermissionDenied -> item {
                BleMessage(
                    "Permission denied",
                    s.reason + " You can grant it later in the phone's Settings → Apps → MUSE CyberLab → Permissions."
                )
            }
            is BleUiState.ScanFailed -> item {
                BleMessage("The scan didn't start", s.message + " Check Bluetooth is on and try again.")
            }
            is BleUiState.Active -> {
                item {
                    if (s.scanning) {
                        Button(
                            onClick = onStopScan,
                            colors = ButtonDefaults.buttonColors(containerColor = CyberLabColors.Orange)
                        ) { Text("Stop scan", color = CyberLabColors.Background) }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Scanning… ${devices.size} device(s) found. Devices not seen for 30 seconds drop off the list.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CyberLabColors.TextMuted
                        )
                    } else {
                        Button(
                            onClick = onStartScan,
                            colors = ButtonDefaults.buttonColors(containerColor = CyberLabColors.ElectricBlue)
                        ) { Text("Start BLE scan", color = CyberLabColors.Background) }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Discovery only: the lab listens to advertisements from devices around you. It does not connect to anything in this build.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CyberLabColors.TextMuted
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                }
                items(devices, key = { it.address }) { device ->
                    DeviceCard(device)
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
private fun BleMessage(title: String, body: String) {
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
private fun DeviceCard(device: BleDevice) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CyberLabColors.Panel),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(device.displayName, style = MaterialTheme.typography.titleMedium, color = CyberLabColors.Teal)
            Spacer(Modifier.height(4.dp))
            Text(device.address, style = MaterialTheme.typography.bodyMedium, color = CyberLabColors.TextMuted)
            Text(
                "RSSI ${device.rssi} dBm — ${signalLabel(device.rssi)} · seen ${device.seenCount}×" +
                    if (device.connectable) " · connectable" else "",
                style = MaterialTheme.typography.bodyMedium,
                color = CyberLabColors.TextPrimary
            )
            if (device.serviceUuids.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text("Advertised services:", style = MaterialTheme.typography.labelLarge, color = CyberLabColors.ElectricBlue)
                device.serviceUuids.forEach { uuid ->
                    Text(
                        "• ${BleServiceNames.describe(uuid)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberLabColors.TextMuted
                    )
                }
            }
            if (device.manufacturerDataPresent) {
                Text(
                    "Carries manufacturer data (not decoded).",
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberLabColors.TextMuted
                )
            }
        }
    }
}
