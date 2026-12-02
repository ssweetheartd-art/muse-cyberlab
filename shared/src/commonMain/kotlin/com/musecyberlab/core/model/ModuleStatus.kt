package com.musecyberlab.core.model

/** How a lab module relates to hardware. */
enum class ModuleKind {
    /** Works with a real hardware domain probed at runtime. */
    HARDWARE,

    /** A virtual / educational laboratory by design (Flipper-style sim). */
    VIRTUAL,

    /** A built-in software tool of the app itself. */
    SOFTWARE
}

/**
 * Maps each module to its kind and, for hardware modules, to the capability
 * domain that decides its live state. Pure logic — unit-tested.
 */
object ModuleStatus {

    fun kindOf(module: LabModule): ModuleKind = when (module.id) {
        "nfc", "bluetooth", "network", "usb", "infrared" -> ModuleKind.HARDWARE
        "rfid", "subghz", "gpio" -> ModuleKind.VIRTUAL
        else -> ModuleKind.SOFTWARE
    }

    fun capabilityKindOf(module: LabModule): CapabilityKind? = when (module.id) {
        "nfc" -> CapabilityKind.NFC
        "bluetooth" -> CapabilityKind.BLUETOOTH_LE
        "network" -> CapabilityKind.WIFI
        "usb" -> CapabilityKind.USB_HOST
        "infrared" -> CapabilityKind.INFRARED
        else -> null
    }

    fun reportFor(module: LabModule, reports: List<CapabilityReport>): CapabilityReport? {
        val kind = capabilityKindOf(module) ?: return null
        return reports.firstOrNull { it.kind == kind }
    }

    /**
     * The honest state shown on a module's card:
     * hardware modules mirror their live probe, virtual labs are SIMULATED,
     * software tools carry no hardware state (null).
     */
    fun stateFor(module: LabModule, reports: List<CapabilityReport>): HardwareState? =
        when (kindOf(module)) {
            ModuleKind.HARDWARE -> reportFor(module, reports)?.state ?: HardwareState.UNAVAILABLE
            ModuleKind.VIRTUAL -> HardwareState.SIMULATED
            ModuleKind.SOFTWARE -> null
        }

    /** How many probed hardware domains are live (REAL) right now. */
    fun liveDomainCount(reports: List<CapabilityReport>): Int =
        reports.count { it.state == HardwareState.REAL }
}
