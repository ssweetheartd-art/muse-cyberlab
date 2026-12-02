package com.musecyberlab.desktop

import com.musecyberlab.core.model.CapabilityKind
import com.musecyberlab.core.model.CapabilityReport

/**
 * Capability probe for the Windows desktop build.
 *
 * The JDK exposes no standard API for NFC, BLE or IR radios, so every domain
 * is honestly UNAVAILABLE until a USB adapter (PN532, CC1101, ESP32) is
 * attached and its HAL driver lands in a later milestone.
 */
class DesktopCapabilityProbe {

    fun probe(): List<CapabilityReport> = listOf(
        unavailable(CapabilityKind.NFC, "No NFC reader attached — USB PN532 support arrives with the HAL milestone"),
        unavailable(CapabilityKind.BLUETOOTH, "Desktop Bluetooth is not probed by this build"),
        unavailable(CapabilityKind.BLUETOOTH_LE, "Desktop BLE is not probed by this build"),
        unavailable(CapabilityKind.WIFI, "Desktop WiFi diagnostics arrive with the Network Lab milestone"),
        unavailable(CapabilityKind.USB_HOST, "USB device enumeration arrives with the USB Lab milestone"),
        unavailable(CapabilityKind.INFRARED, "No IR transceiver attached")
    )

    private fun unavailable(kind: CapabilityKind, detail: String) =
        CapabilityReport(kind, hardwarePresent = false, apiAccessible = false, detail = detail)
}
