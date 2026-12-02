package com.musecyberlab.core.model

/**
 * The three hardware states every capability and adapter in MUSE CyberLab
 * must report honestly. A simulated device is NEVER reported as physically
 * connected.
 */
enum class HardwareState {
    /** Real physical hardware, detected through a platform API. */
    REAL,

    /** Virtual simulation provided by the app. Clearly labelled in the UI. */
    SIMULATED,

    /** Not present, not permitted, or not accessible through any API. */
    UNAVAILABLE
}

/** Hardware domains the capability service probes at runtime. */
enum class CapabilityKind {
    NFC,
    BLUETOOTH,
    BLUETOOTH_LE,
    WIFI,
    USB_HOST,
    INFRARED
}

/**
 * Result of a single runtime capability probe.
 *
 * [hardwarePresent] records whether the device reports the hardware at all;
 * [apiAccessible] records whether this app can actually use it (permissions,
 * radio state, API surface). The two are deliberately separate: a phone model
 * shipping a feature does not guarantee the app can reach it.
 */
data class CapabilityReport(
    val kind: CapabilityKind,
    val hardwarePresent: Boolean,
    val apiAccessible: Boolean,
    val detail: String = ""
) {
    val state: HardwareState
        get() = when {
            hardwarePresent && apiAccessible -> HardwareState.REAL
            else -> HardwareState.UNAVAILABLE
        }
}
