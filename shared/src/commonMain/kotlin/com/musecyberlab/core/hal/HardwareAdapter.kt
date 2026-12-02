package com.musecyberlab.core.hal

import com.musecyberlab.core.model.HardwareState

/**
 * Hardware Abstraction Layer contract.
 *
 * Every hardware domain (NFC, BLE, USB, IR, future ESP32 / CC1101 / PN532
 * adapters) implements this interface three ways:
 *
 *  1. a real implementation backed by platform APIs or an attached adapter,
 *  2. a virtual simulator for education and for platforms without hardware,
 *  3. an "unsupported" resolution when neither exists.
 *
 * [state] must always tell the truth: simulators report
 * [HardwareState.SIMULATED], never [HardwareState.REAL].
 */
interface HardwareAdapter {
    /** Stable adapter id, e.g. "nfc-android", "nfc-simulated". */
    val id: String

    /** Human-readable adapter name for the device manager. */
    val displayName: String

    /** The honest current state of this adapter. */
    val state: HardwareState

    /** Short status line for dashboards, e.g. "Ready", "Radio off". */
    fun statusDetail(): String
}

/** A do-nothing adapter used where a domain has no implementation yet. */
class UnsupportedAdapter(
    override val id: String,
    override val displayName: String,
    private val reason: String
) : HardwareAdapter {
    override val state: HardwareState = HardwareState.UNAVAILABLE
    override fun statusDetail(): String = reason
}
