package com.musecyberlab

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.musecyberlab.core.model.ActivityEntry
import com.musecyberlab.core.ble.BleDevice
import com.musecyberlab.core.ble.BleDeviceRegistry
import com.musecyberlab.core.ble.BleUiState

/**
 * Android BLE discovery controller — DISCOVERY ONLY.
 *
 * Listens to BLE advertisements with [BluetoothLeScanner] and feeds them
 * into the shared [BleDeviceRegistry]. It never connects to a device,
 * never pairs, and never writes: no GATT calls exist in this class, per
 * the product brief (connections only where a later milestone adds them
 * deliberately, to devices the user chooses).
 *
 * Permission model: Android 12+ uses BLUETOOTH_SCAN (declared
 * neverForLocation — scan results are never used to derive location);
 * Android 11 and below require ACCESS_FINE_LOCATION for BLE results.
 */
class AndroidBleController(
    private val context: Context,
    private val onActivity: (ActivityEntry) -> Unit = {}
) {

    private val manager: BluetoothManager? =
        context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    private val adapter: BluetoothAdapter? = manager?.adapter
    private val scanner: BluetoothLeScanner? get() = adapter?.bluetoothLeScanner

    private val registry = BleDeviceRegistry()

    /** Discovered devices, strongest signal first — observable by Compose. */
    val devices = mutableStateListOf<BleDevice>()

    var uiState by mutableStateOf<BleUiState>(computeState())
        private set

    private var scanning = false
    private var permissionDenied = false
    private var failureMessage: String? = null

    fun requiredPermissions(): Array<String> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(Manifest.permission.BLUETOOTH_SCAN)
        } else {
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
        }

    fun hasPermission(): Boolean = requiredPermissions().all {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }

    fun onPermissionResult(granted: Boolean) {
        permissionDenied = !granted
        refresh()
    }

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val record = result.scanRecord
            registry.onAdvertisement(
                address = result.device.address,
                name = record?.deviceName,
                rssi = result.rssi,
                serviceUuids = record?.serviceUuids?.map { it.uuid.toString() } ?: emptyList(),
                manufacturerDataPresent = (record?.manufacturerSpecificData?.size() ?: 0) > 0,
                connectable = result.isConnectable,
                nowMillis = System.currentTimeMillis()
            )
            devices.clear()
            devices.addAll(registry.devices)
        }

        override fun onScanFailed(errorCode: Int) {
            scanning = false
            failureMessage = when (errorCode) {
                SCAN_FAILED_ALREADY_STARTED -> "A scan is already running."
                SCAN_FAILED_APPLICATION_REGISTRATION_FAILED -> "The system could not register the scan."
                SCAN_FAILED_FEATURE_UNSUPPORTED -> "BLE scanning is not supported on this device."
                SCAN_FAILED_INTERNAL_ERROR -> "An internal Bluetooth error stopped the scan."
                else -> "The scan failed (system code $errorCode)."
            }
            refresh()
        }
    }

    fun startScan() {
        val scan = scanner ?: run {
            failureMessage = "No BLE scanner is available (Bluetooth may be off)."
            refresh()
            return
        }
        if (!hasPermission()) {
            refresh()
            return
        }
        failureMessage = null
        val settings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .build()
        scan.startScan(null, settings, scanCallback)
        scanning = true
        refresh()
    }

    fun stopScan() {
        if (scanning && registry.size > 0) {
            onActivity(registry.sessionEntry(0L, System.currentTimeMillis()))
        }
        if (scanning) {
            try {
                scanner?.stopScan(scanCallback)
            } catch (e: Exception) {
                // Scanner already gone (e.g. Bluetooth switched off mid-scan).
            }
        }
        scanning = false
        refresh()
    }

    /** Session summary for the activity log (storage arrives in a later milestone). */
    fun sessionEntry(id: Long) = registry.sessionEntry(id, System.currentTimeMillis())

    fun refresh() {
        uiState = computeState()
    }

    private fun computeState(): BleUiState = when {
        adapter == null -> BleUiState.Unavailable("No Bluetooth adapter was detected on this device.")
        adapter.isEnabled != true -> BleUiState.RadioOff("Bluetooth hardware is present on this device.")
        !hasPermission() && permissionDenied -> BleUiState.PermissionDenied(
            "Without this permission Android shows no BLE scan results."
        )
        !hasPermission() -> BleUiState.PermissionRequired(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                "Android 12+ requires the Nearby devices (Bluetooth scan) permission before any BLE device can be shown."
            } else {
                "On this Android version, BLE scan results require the Location permission. The lab uses it only to receive scan results, never to track location."
            }
        )
        failureMessage != null -> BleUiState.ScanFailed(failureMessage!!)
        else -> BleUiState.Active(scanning)
    }
}
