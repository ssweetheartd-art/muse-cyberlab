package com.musecyberlab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableStateListOf
import com.musecyberlab.core.data.ActivityRepository
import com.musecyberlab.core.data.AndroidDriverFactory
import com.musecyberlab.core.data.createDatabase
import com.musecyberlab.core.model.ActivityEntry
import com.musecyberlab.core.ui.CyberLabApp

class MainActivity : ComponentActivity() {

    private lateinit var nfcController: AndroidNfcController
    private lateinit var bleController: AndroidBleController
    private lateinit var netController: AndroidNetworkController
    private lateinit var irController: AndroidIrController
    private lateinit var usbController: AndroidUsbController
    private lateinit var fileController: AndroidFileController
    private lateinit var activityRepository: ActivityRepository
    private val activityEntries = mutableStateListOf<ActivityEntry>()

    private fun refreshActivity() {
        if (::activityRepository.isInitialized) {
            activityEntries.clear()
            activityEntries.addAll(activityRepository.all())
        }
    }

    private fun recordActivity(entry: ActivityEntry) {
        if (::activityRepository.isInitialized) {
            activityRepository.record(entry)
            refreshActivity()
        }
    }

    private val blePermissionLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        if (::bleController.isInitialized) {
            bleController.onPermissionResult(results.values.all { it })
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val reports = AndroidCapabilityProbe(applicationContext).probe()
        activityRepository = ActivityRepository(createDatabase(AndroidDriverFactory(applicationContext)))
        refreshActivity()
        val sink: (ActivityEntry) -> Unit = { entry -> recordActivity(entry) }
        nfcController = AndroidNfcController(this, sink)
        bleController = AndroidBleController(applicationContext, sink)
        netController = AndroidNetworkController(applicationContext, sink)
        irController = AndroidIrController(applicationContext, sink)
        usbController = AndroidUsbController(applicationContext, sink)
        fileController = AndroidFileController(applicationContext)
        setContent {
            CyberLabApp(
                reports = reports,
                nfcState = nfcController.uiState,
                nfcScans = nfcController.scans,
                bleState = bleController.uiState,
                bleDevices = bleController.devices,
                onBleStart = { bleController.startScan() },
                onBleStop = { bleController.stopScan() },
                onBlePermission = {
                    blePermissionLauncher.launch(bleController.requiredPermissions())
                },
                netState = netController.uiState,
                gatewayPing = netController.gatewayPing,
                dnsCheck = netController.dnsCheck,
                netChecksRunning = netController.checksRunning,
                onRunNetChecks = { netController.runChecks() },
                irHasEmitter = irController.hasEmitter,
                irCarrierNote = irController.carrierNote,
                irLastResult = irController.lastResult,
                onIrTransmit = { protocol, address, command ->
                    irController.transmit(protocol, address, command)
                },
                usbHostSupported = usbController.hostSupported,
                usbDevices = usbController.devices,
                usbPermissionEvent = usbController.permissionEvent,
                onUsbRefresh = { usbController.refresh() },
                onUsbRequestPermission = { deviceName -> usbController.requestPermission(deviceName) },
                activityEntries = activityEntries,
                onClearActivity = {
                    activityRepository.clear()
                    refreshActivity()
                },
                onRfidUidAnalysed = { analysis ->
                    recordActivity(analysis.toActivityEntry(0L, System.currentTimeMillis()))
                },
                deviceInfo = listOf(
                    "Manufacturer" to android.os.Build.MANUFACTURER,
                    "Model" to android.os.Build.MODEL,
                    "Device" to android.os.Build.DEVICE,
                    "Android version" to android.os.Build.VERSION.RELEASE,
                    "API level" to android.os.Build.VERSION.SDK_INT.toString()
                ),
                appFiles = fileController.entries,
                filesStorageNote = fileController.storageNote,
                exportResult = fileController.exportResult,
                onFilesRefresh = { fileController.refresh() },
                onExportActivity = { fileController.exportReport(activityRepository.all()) }
            )
        }
    }

    override fun onResume() {
        super.onResume()
        if (::nfcController.isInitialized) nfcController.start()
        if (::bleController.isInitialized) bleController.refresh()
        if (::netController.isInitialized) netController.refresh()
    }

    override fun onPause() {
        if (::nfcController.isInitialized) nfcController.stop()
        if (::bleController.isInitialized) bleController.stopScan()
        super.onPause()
    }

    override fun onDestroy() {
        if (::usbController.isInitialized) usbController.close()
        super.onDestroy()
    }
}
