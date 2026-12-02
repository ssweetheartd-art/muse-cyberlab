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
import com.musecyberlab.core.model.CapabilityKind
import com.musecyberlab.core.model.CapabilityReport
import com.musecyberlab.core.model.LabModule
import com.musecyberlab.core.usb.UsbDeviceInfo
import com.musecyberlab.core.usb.UsbVendorNames
import com.musecyberlab.core.usb.formatUsbId
import com.musecyberlab.core.usb.usbClassName

/**
 * USB Lab — host enumeration and identification. Lists what is actually
 * attached, identifies each device from its descriptors, and runs
 * Android's permission handshake for a device the user chooses. No data
 * transfers happen in this build.
 */
@Composable
fun UsbLabScreen(
    module: LabModule,
    reports: List<CapabilityReport>,
    hostSupported: Boolean,
    devices: List<UsbDeviceInfo>,
    permissionEvent: String?,
    onRefresh: () -> Unit,
    onRequestPermission: (deviceName: String) -> Unit,
    onBack: () -> Unit
) {
    val usbReport = reports.firstOrNull { it.kind == CapabilityKind.USB_HOST }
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
            if (usbReport != null) {
                Spacer(Modifier.height(14.dp))
                StateChip(usbReport.state)
                if (usbReport.detail.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(usbReport.detail, style = MaterialTheme.typography.bodyMedium, color = CyberLabColors.TextMuted)
                }
            }
            Spacer(Modifier.height(20.dp))
        }

        if (!hostSupported) {
            item {
                UsbMessage(
                    "USB host mode is not available",
                    "This device does not report USB host (OTG) support, so it cannot enumerate attached USB devices. Nothing is simulated in its place."
                )
            }
        } else {
            item {
                Button(
                    onClick = onRefresh,
                    colors = ButtonDefaults.buttonColors(containerColor = CyberLabColors.ElectricBlue)
                ) { Text("Refresh device list", color = CyberLabColors.Background) }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Attach a device with an OTG adapter — the list updates when devices are plugged in or removed. Identification reads descriptors only; no data is transferred.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CyberLabColors.TextMuted
                )
                if (permissionEvent != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(permissionEvent, style = MaterialTheme.typography.bodyMedium, color = CyberLabColors.Teal)
                }
                Spacer(Modifier.height(16.dp))
            }
            if (devices.isEmpty()) {
                item {
                    UsbMessage(
                        "No USB devices attached",
                        "Nothing is plugged in right now. Connect a flash drive, keyboard, or a development board (ESP32 boards appear as Silicon Labs, QinHeng, FTDI, or Espressif devices)."
                    )
                }
            } else {
                items(devices, key = { it.deviceName }) { device ->
                    UsbDeviceCard(device, onRequestPermission)
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
private fun UsbMessage(title: String, body: String) {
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
private fun UsbDeviceCard(device: UsbDeviceInfo, onRequestPermission: (String) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CyberLabColors.Panel),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(device.displayName, style = MaterialTheme.typography.titleMedium, color = CyberLabColors.Teal)
            Spacer(Modifier.height(4.dp))
            val vendor = UsbVendorNames.nameFor(device.vendorId)
            Text(
                "VID ${formatUsbId(device.vendorId)}${if (vendor != null) " · $vendor" else ""} · PID ${formatUsbId(device.productId)}",
                style = MaterialTheme.typography.bodyMedium,
                color = CyberLabColors.TextPrimary
            )
            if (device.manufacturerName != null && device.manufacturerName != device.displayName) {
                Text("Maker: ${device.manufacturerName}", style = MaterialTheme.typography.bodyMedium, color = CyberLabColors.TextMuted)
            }
            Text(
                "Class: ${usbClassName(device.effectiveClass)}",
                style = MaterialTheme.typography.bodyMedium,
                color = CyberLabColors.TextMuted
            )
            if (device.serialNumber != null) {
                Text("Serial: ${device.serialNumber}", style = MaterialTheme.typography.bodyMedium, color = CyberLabColors.TextMuted)
            }
            if (device.interfaces.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text("Interfaces:", style = MaterialTheme.typography.labelLarge, color = CyberLabColors.ElectricBlue)
                device.interfaces.forEach { iface ->
                    Text(
                        "• #${iface.id} ${usbClassName(iface.interfaceClass)} — ${iface.endpointCount} endpoint(s)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberLabColors.TextMuted
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            if (device.hasPermission) {
                Text(
                    "USB permission: granted — this app may open the device (transfers arrive in a later milestone).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CyberLabColors.Teal
                )
            } else {
                Text(
                    "USB permission: not granted. Android asks the user before any app may open a USB device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CyberLabColors.TextMuted
                )
                Spacer(Modifier.height(6.dp))
                Button(
                    onClick = { onRequestPermission(device.deviceName) },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberLabColors.ElectricBlue)
                ) { Text("Request permission", color = CyberLabColors.Background) }
            }
        }
    }
}
