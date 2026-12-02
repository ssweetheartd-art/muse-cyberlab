package com.musecyberlab.core.usb

import com.musecyberlab.core.model.ActivityEntry

/** One USB interface on a device, as reported by the platform. */
data class UsbInterfaceInfo(
    val id: Int,
    val interfaceClass: Int,
    val interfaceSubclass: Int,
    val interfaceProtocol: Int,
    val endpointCount: Int,
    val name: String? = null
)

/**
 * One attached USB device, identified from its descriptors. Fields the
 * platform cannot supply (e.g. a serial number withheld until the user
 * grants USB permission) stay null — never guessed.
 */
data class UsbDeviceInfo(
    /** Platform device name (Android's /dev/bus/usb path). */
    val deviceName: String,
    val vendorId: Int,
    val productId: Int,
    val deviceClass: Int,
    val deviceSubclass: Int,
    val deviceProtocol: Int,
    val manufacturerName: String? = null,
    val productName: String? = null,
    val serialNumber: String? = null,
    val interfaces: List<UsbInterfaceInfo> = emptyList(),
    val hasPermission: Boolean = false
) {
    val displayName: String
        get() = productName?.takeIf { it.isNotBlank() }
            ?: manufacturerName?.takeIf { it.isNotBlank() }
            ?: "USB device ${formatUsbId(vendorId)}:${formatUsbId(productId)}"

    /** The class that best describes the device: its own, or the first interface's. */
    val effectiveClass: Int
        get() = if (deviceClass != 0) deviceClass else interfaces.firstOrNull()?.interfaceClass ?: 0

    fun toActivityEntry(id: Long, timestampMillis: Long): ActivityEntry = ActivityEntry(
        id = id,
        timestampMillis = timestampMillis,
        moduleId = "usb",
        title = "USB device — $displayName",
        detail = "VID ${formatUsbId(vendorId)} · PID ${formatUsbId(productId)} · ${usbClassName(effectiveClass)} · ${interfaces.size} interface(s)",
        simulated = false
    )
}

/** "0x1A86" style formatting for vendor/product IDs. */
fun formatUsbId(id: Int): String {
    val hex = "0123456789ABCDEF"
    val v = id and 0xFFFF
    return "0x${hex[(v shr 12) and 0xF]}${hex[(v shr 8) and 0xF]}${hex[(v shr 4) and 0xF]}${hex[v and 0xF]}"
}

/** USB-IF device class names. Unknown codes are labelled, never invented. */
fun usbClassName(classCode: Int): String = when (classCode) {
    0x00 -> "Defined at interface level"
    0x01 -> "Audio"
    0x02 -> "Communications (CDC)"
    0x03 -> "Human Interface Device (HID)"
    0x05 -> "Physical"
    0x06 -> "Image"
    0x07 -> "Printer"
    0x08 -> "Mass Storage"
    0x09 -> "Hub"
    0x0A -> "CDC Data"
    0x0B -> "Smart Card"
    0x0D -> "Content Security"
    0x0E -> "Video"
    0x0F -> "Personal Healthcare"
    0x10 -> "Audio/Video"
    0xDC -> "Diagnostic"
    0xE0 -> "Wireless Controller"
    0xEF -> "Miscellaneous"
    0xFE -> "Application Specific"
    0xFF -> "Vendor Specific"
    else -> "Unknown class ${formatUsbId(classCode)}"
}

/**
 * A small set of very well-known USB vendor IDs, including the serial
 * bridge chips found on most ESP32/Arduino development boards — the
 * devices this toolkit will meet first. Unknown IDs return null and the
 * raw ID is shown instead.
 */
object UsbVendorNames {
    private val KNOWN = mapOf(
        0x0403 to "FTDI",
        0x045E to "Microsoft",
        0x046D to "Logitech",
        0x05AC to "Apple",
        0x0781 to "SanDisk",
        0x0951 to "Kingston",
        0x0BDA to "Realtek",
        0x10C4 to "Silicon Labs (CP210x)",
        0x1A86 to "QinHeng (CH340)",
        0x2341 to "Arduino",
        0x239A to "Adafruit",
        0x303A to "Espressif"
    )

    fun nameFor(vendorId: Int): String? = KNOWN[vendorId and 0xFFFF]
}
