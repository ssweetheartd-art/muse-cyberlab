package com.musecyberlab

import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.ConsumerIrManager
import android.nfc.NfcAdapter
import com.musecyberlab.core.model.CapabilityKind
import com.musecyberlab.core.model.CapabilityReport

/**
 * Real runtime capability probe for Android.
 *
 * Every answer comes from a platform API on the actual device — never from
 * the model name. A domain is REAL only when the hardware is present AND
 * this app can use it right now (e.g. NFC hardware with the radio off is
 * reported present-but-unavailable, with the reason in the detail).
 */
class AndroidCapabilityProbe(private val context: Context) {

    fun probe(): List<CapabilityReport> = listOf(
        nfc(), bluetooth(), bluetoothLe(), wifi(), usbHost(), infrared()
    )

    private fun nfc(): CapabilityReport {
        val adapter = NfcAdapter.getDefaultAdapter(context)
        return when {
            adapter == null ->
                CapabilityReport(CapabilityKind.NFC, false, false, "No NFC hardware detected by NfcAdapter")
            !adapter.isEnabled ->
                CapabilityReport(CapabilityKind.NFC, true, false, "NFC hardware present, radio is off")
            else ->
                CapabilityReport(CapabilityKind.NFC, true, true, "NFC ready (read-only in this build)")
        }
    }

    private fun bluetooth(): CapabilityReport {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val adapter = manager?.adapter
        return when {
            adapter == null ->
                CapabilityReport(CapabilityKind.BLUETOOTH, false, false, "No Bluetooth adapter detected")
            !adapter.isEnabled ->
                CapabilityReport(CapabilityKind.BLUETOOTH, true, false, "Bluetooth adapter present, radio is off")
            else ->
                CapabilityReport(CapabilityKind.BLUETOOTH, true, true, "Bluetooth adapter ready")
        }
    }

    private fun bluetoothLe(): CapabilityReport {
        val hasFeature = context.packageManager.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE)
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val adapterReady = manager?.adapter?.isEnabled == true
        return when {
            !hasFeature ->
                CapabilityReport(CapabilityKind.BLUETOOTH_LE, false, false, "Device does not declare Bluetooth LE support")
            !adapterReady ->
                CapabilityReport(CapabilityKind.BLUETOOTH_LE, true, false, "BLE supported, Bluetooth radio is off")
            else ->
                CapabilityReport(CapabilityKind.BLUETOOTH_LE, true, true, "BLE ready for discovery")
        }
    }

    private fun wifi(): CapabilityReport {
        val hasFeature = context.packageManager.hasSystemFeature(PackageManager.FEATURE_WIFI)
        return if (hasFeature) {
            CapabilityReport(CapabilityKind.WIFI, true, true, "WiFi present — local diagnostics only")
        } else {
            CapabilityReport(CapabilityKind.WIFI, false, false, "Device does not declare WiFi support")
        }
    }

    private fun usbHost(): CapabilityReport {
        val hasFeature = context.packageManager.hasSystemFeature(PackageManager.FEATURE_USB_HOST)
        return if (hasFeature) {
            CapabilityReport(CapabilityKind.USB_HOST, true, true, "USB host mode supported")
        } else {
            CapabilityReport(CapabilityKind.USB_HOST, false, false, "Device does not declare USB host support")
        }
    }

    private fun infrared(): CapabilityReport {
        val irManager = context.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager
        val hasEmitter = irManager?.hasIrEmitter() == true
        return if (hasEmitter) {
            CapabilityReport(CapabilityKind.INFRARED, true, true, "IR emitter detected by ConsumerIrManager")
        } else {
            CapabilityReport(
                CapabilityKind.INFRARED, false, false,
                "No IR emitter detected — Infrared Lab will run in simulation"
            )
        }
    }
}
