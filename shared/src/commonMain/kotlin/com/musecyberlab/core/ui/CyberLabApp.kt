package com.musecyberlab.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.musecyberlab.core.AppInfo
import com.musecyberlab.core.model.CapabilityKind
import com.musecyberlab.core.model.CapabilityReport
import com.musecyberlab.core.model.HardwareState
import com.musecyberlab.core.model.LabModule
import com.musecyberlab.core.model.LabModules
import com.musecyberlab.core.model.ModuleStatus
import com.musecyberlab.core.nav.Destination
import com.musecyberlab.core.nav.Navigator
import com.musecyberlab.core.ble.BleDevice
import com.musecyberlab.core.ble.BleUiState
import com.musecyberlab.core.ir.IrSendResult
import com.musecyberlab.core.model.ActivityEntry
import com.musecyberlab.core.net.DnsResult
import com.musecyberlab.core.net.NetUiState
import com.musecyberlab.core.net.PingResult
import com.musecyberlab.core.rfid.UidAnalysis
import com.musecyberlab.core.term.TerminalContext
import com.musecyberlab.core.files.AppFileEntry
import com.musecyberlab.core.usb.UsbDeviceInfo
import com.musecyberlab.core.nfc.NfcScan
import com.musecyberlab.core.nfc.NfcUiState

/**
 * Root of the shared UI: owns the [Navigator] and renders the dashboard or
 * the open module. Platform apps supply the live capability [reports] from
 * their own runtime probes — the UI never invents hardware state.
 * The NFC Lab's live state arrives via [nfcState] / [nfcScans] from the
 * platform reader; platforms without a reader keep the honest defaults.
 */
@Composable
fun CyberLabApp(
    reports: List<CapabilityReport>,
    nfcState: NfcUiState = NfcUiState.Unavailable("This platform has no NFC reader in this build"),
    nfcScans: List<NfcScan> = emptyList(),
    bleState: BleUiState = BleUiState.Unavailable("This platform has no Bluetooth scanner in this build"),
    bleDevices: List<BleDevice> = emptyList(),
    onBleStart: () -> Unit = {},
    onBleStop: () -> Unit = {},
    onBlePermission: () -> Unit = {},
    netState: NetUiState = NetUiState.NoConnection("This platform has no network diagnostics in this build"),
    gatewayPing: PingResult? = null,
    dnsCheck: DnsResult? = null,
    netChecksRunning: Boolean = false,
    onRunNetChecks: () -> Unit = {},
    irHasEmitter: Boolean = false,
    irCarrierNote: String = "",
    irLastResult: IrSendResult? = null,
    onIrTransmit: (protocol: String, address: Int, command: Int) -> Unit = { _, _, _ -> },
    usbHostSupported: Boolean = false,
    usbDevices: List<UsbDeviceInfo> = emptyList(),
    usbPermissionEvent: String? = null,
    onUsbRefresh: () -> Unit = {},
    onUsbRequestPermission: (deviceName: String) -> Unit = {},
    activityEntries: List<ActivityEntry> = emptyList(),
    onClearActivity: () -> Unit = {},
    onRfidUidAnalysed: (UidAnalysis) -> Unit = {},
    deviceInfo: List<Pair<String, String>> = emptyList(),
    appFiles: List<AppFileEntry> = emptyList(),
    filesStorageNote: String = "",
    exportResult: String? = null,
    onFilesRefresh: () -> Unit = {},
    onExportActivity: () -> Unit = {}
) {
    val navigator = remember { Navigator() }
    var current by remember { mutableStateOf<Destination>(Destination.Dashboard) }

    fun sync() {
        current = navigator.current
    }

    CyberLabTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = CyberLabColors.Background) {
            when (val dest = current) {
                Destination.Dashboard -> DashboardScreen(
                    reports = reports,
                    onOpenModule = { id -> if (navigator.openModule(id)) sync() }
                )
                is Destination.Module -> {
                    val module = LabModules.byId(dest.moduleId)
                    if (module == null) {
                        navigator.home(); sync()
                    } else if (module.id == "nfc") {
                        NfcLabScreen(
                            module = module,
                            reports = reports,
                            state = nfcState,
                            scans = nfcScans,
                            onBack = { if (navigator.back()) sync() }
                        )
                    } else if (module.id == "bluetooth") {
                        BluetoothLabScreen(
                            module = module,
                            reports = reports,
                            state = bleState,
                            devices = bleDevices,
                            onStartScan = onBleStart,
                            onStopScan = onBleStop,
                            onRequestPermission = onBlePermission,
                            onBack = { if (navigator.back()) sync() }
                        )
                    } else if (module.id == "network") {
                        NetworkLabScreen(
                            module = module,
                            reports = reports,
                            state = netState,
                            gatewayPing = gatewayPing,
                            dnsCheck = dnsCheck,
                            checksRunning = netChecksRunning,
                            onRunChecks = onRunNetChecks,
                            onBack = { if (navigator.back()) sync() }
                        )
                    } else if (module.id == "infrared") {
                        InfraredLabScreen(
                            module = module,
                            reports = reports,
                            hasEmitter = irHasEmitter,
                            carrierNote = irCarrierNote,
                            lastResult = irLastResult,
                            onTransmit = onIrTransmit,
                            onBack = { if (navigator.back()) sync() }
                        )
                    } else if (module.id == "usb") {
                        UsbLabScreen(
                            module = module,
                            reports = reports,
                            hostSupported = usbHostSupported,
                            devices = usbDevices,
                            permissionEvent = usbPermissionEvent,
                            onRefresh = onUsbRefresh,
                            onRequestPermission = onUsbRequestPermission,
                            onBack = { if (navigator.back()) sync() }
                        )
                    } else if (module.id == "activity") {
                        ActivityScreen(
                            module = module,
                            entries = activityEntries,
                            onClear = onClearActivity,
                            onBack = { if (navigator.back()) sync() }
                        )
                    } else if (module.id == "rfid") {
                        RfidLabScreen(
                            module = module,
                            onUidAnalysed = onRfidUidAnalysed,
                            onBack = { if (navigator.back()) sync() }
                        )
                    } else if (module.id == "terminal") {
                        TerminalScreen(
                            module = module,
                            context = TerminalContext(reports, activityEntries, deviceInfo),
                            onBack = { if (navigator.back()) sync() }
                        )
                    } else if (module.id == "files") {
                        FileManagerScreen(
                            module = module,
                            files = appFiles,
                            storageNote = filesStorageNote,
                            exportResult = exportResult,
                            onRefresh = onFilesRefresh,
                            onExport = onExportActivity,
                            onBack = { if (navigator.back()) sync() }
                        )
                    } else if (module.id == "subghz") {
                        SubGhzLabScreen(
                            module = module,
                            onBack = { if (navigator.back()) sync() }
                        )
                    } else if (module.id == "gpio") {
                        GpioLabScreen(
                            module = module,
                            onBack = { if (navigator.back()) sync() }
                        )
                    } else {
                        ModuleScreen(
                            module = module,
                            reports = reports,
                            onBack = { if (navigator.back()) sync() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun StateChip(state: HardwareState) {
    val (label, color) = when (state) {
        HardwareState.REAL -> "REAL" to CyberLabColors.Teal
        HardwareState.SIMULATED -> "SIMULATED" to CyberLabColors.Orange
        HardwareState.UNAVAILABLE -> "UNAVAILABLE" to CyberLabColors.TextMuted
    }
    Surface(shape = RoundedCornerShape(50), color = color.copy(alpha = 0.16f)) {
        Text(
            label,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun DashboardScreen(reports: List<CapabilityReport>, onOpenModule: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberLabColors.Background)
            .padding(20.dp)
    ) {
        Text(AppInfo.NAME, style = MaterialTheme.typography.headlineMedium, color = CyberLabColors.ElectricBlue)
        Text(AppInfo.TAGLINE, style = MaterialTheme.typography.titleMedium, color = CyberLabColors.Teal)
        Spacer(Modifier.height(4.dp))
        Text(
            "Build ${AppInfo.VERSION} — ${ModuleStatus.liveDomainCount(reports)} of ${reports.size} hardware domains live",
            style = MaterialTheme.typography.bodyMedium,
            color = CyberLabColors.TextMuted
        )

        Spacer(Modifier.height(16.dp))
        Text("DEVICE CAPABILITIES", style = MaterialTheme.typography.labelLarge, color = CyberLabColors.TextPrimary)
        Spacer(Modifier.height(8.dp))
        CapabilityPanel(reports)

        Spacer(Modifier.height(16.dp))
        Text("LABORATORIES", style = MaterialTheme.typography.labelLarge, color = CyberLabColors.TextPrimary)
        Spacer(Modifier.height(8.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(LabModules.ALL) { module ->
                ModuleCard(module, reports, onOpenModule)
            }
        }
    }
}

@Composable
private fun CapabilityPanel(reports: List<CapabilityReport>) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CyberLabColors.Panel),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            if (reports.isEmpty()) {
                Text(
                    "No capability probe has run on this platform yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CyberLabColors.TextMuted
                )
            }
            reports.forEach { report ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            report.kind.displayName(),
                            style = MaterialTheme.typography.bodyLarge,
                            color = CyberLabColors.TextPrimary
                        )
                        if (report.detail.isNotEmpty()) {
                            Text(
                                report.detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberLabColors.TextMuted
                            )
                        }
                    }
                    StateChip(report.state)
                }
            }
        }
    }
}

@Composable
private fun ModuleCard(module: LabModule, reports: List<CapabilityReport>, onOpenModule: (String) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CyberLabColors.Panel),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().clickable { onOpenModule(module.id) }
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                "${module.number}. ${module.title}",
                style = MaterialTheme.typography.titleSmall,
                color = CyberLabColors.TextPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                module.summary,
                style = MaterialTheme.typography.bodySmall,
                color = CyberLabColors.TextMuted
            )
            val state = ModuleStatus.stateFor(module, reports)
            if (state != null) {
                Spacer(Modifier.height(8.dp))
                StateChip(state)
            }
        }
    }
}

internal fun CapabilityKind.displayName(): String = when (this) {
    CapabilityKind.NFC -> "NFC"
    CapabilityKind.BLUETOOTH -> "Bluetooth"
    CapabilityKind.BLUETOOTH_LE -> "Bluetooth LE"
    CapabilityKind.WIFI -> "WiFi"
    CapabilityKind.USB_HOST -> "USB Host"
    CapabilityKind.INFRARED -> "Infrared"
}
