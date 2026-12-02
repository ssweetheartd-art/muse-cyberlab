package com.musecyberlab.core.model

/**
 * The laboratory modules of MUSE CyberLab, as defined in the product brief.
 * The registry is shared code: Android, Windows and tests all read the same
 * catalogue, so navigation can never drift between platforms.
 */
data class LabModule(
    val id: String,
    val number: Int,
    val title: String,
    val summary: String,
    /** True when the module can work with real hardware on some platform. */
    val supportsRealHardware: Boolean
)

object LabModules {
    val ALL: List<LabModule> = listOf(
        LabModule("nfc", 1, "NFC Lab", "Read NFC tags and NDEF records with the phone's built-in NFC.", true),
        LabModule("rfid", 2, "RFID Lab", "Educational RFID laboratory with virtual tag simulation.", false),
        LabModule("subghz", 3, "Sub-GHz Lab", "Radio-frequency education and simulated signal analysis.", false),
        LabModule("infrared", 4, "Infrared Lab", "IR protocol education and virtual remote profiles.", true),
        LabModule("bluetooth", 5, "Bluetooth Lab", "Discover and inspect nearby Bluetooth LE devices.", true),
        LabModule("network", 6, "WiFi & Network Lab", "Local network information and authorized diagnostics.", true),
        LabModule("usb", 7, "USB Lab", "USB device detection, descriptors and diagnostics.", true),
        LabModule("gpio", 8, "GPIO Lab", "Virtual development boards and pin simulation.", false),
        LabModule("files", 9, "File Manager", "Store, search, import and export scan reports.", false),
        LabModule("terminal", 10, "Terminal", "Safe local diagnostic terminal.", false),
        LabModule("activity", 11, "Activity & Reports", "Timestamped activity logs and exportable reports.", false)
    )

    fun byId(id: String): LabModule? = ALL.firstOrNull { it.id == id }
}
