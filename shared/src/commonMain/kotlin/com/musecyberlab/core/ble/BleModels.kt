package com.musecyberlab.core.ble

import com.musecyberlab.core.model.ActivityEntry

/**
 * One BLE device as seen in advertisements. [address] is the identity;
 * everything else is the freshest advertised data.
 */
data class BleDevice(
    val address: String,
    val name: String?,
    val rssi: Int,
    val serviceUuids: List<String> = emptyList(),
    val manufacturerDataPresent: Boolean = false,
    val connectable: Boolean = false,
    val firstSeenMillis: Long,
    val lastSeenMillis: Long,
    val seenCount: Int = 1
) {
    val displayName: String
        get() = name?.takeIf { it.isNotBlank() } ?: "Unnamed device"

    fun toActivityEntry(id: Long): ActivityEntry = ActivityEntry(
        id = id,
        timestampMillis = lastSeenMillis,
        moduleId = "bluetooth",
        title = "BLE device — $displayName",
        detail = "$address · RSSI $rssi dBm · ${serviceUuids.size} advertised service(s)",
        simulated = false
    )
}

/** Human label for an RSSI value in dBm. */
fun signalLabel(rssi: Int): String = when {
    rssi >= -50 -> "Very strong"
    rssi >= -65 -> "Strong"
    rssi >= -80 -> "Fair"
    else -> "Weak"
}

/**
 * Well-known Bluetooth SIG service names for 16-bit UUIDs, resolved from
 * full 128-bit UUID strings in the Bluetooth base-UUID form
 * (0000XXXX-0000-1000-8000-00805F9B34FB). Unknown UUIDs return null and
 * are shown raw — never given an invented name.
 */
object BleServiceNames {

    private val KNOWN = mapOf(
        "1800" to "Generic Access",
        "1801" to "Generic Attribute",
        "1802" to "Immediate Alert",
        "1803" to "Link Loss",
        "1804" to "Tx Power",
        "1805" to "Current Time",
        "1808" to "Glucose",
        "1809" to "Health Thermometer",
        "180A" to "Device Information",
        "180D" to "Heart Rate",
        "180E" to "Phone Alert Status",
        "180F" to "Battery",
        "1810" to "Blood Pressure",
        "1812" to "Human Interface Device",
        "1816" to "Cycling Speed and Cadence",
        "1818" to "Cycling Power",
        "181A" to "Environmental Sensing",
        "1822" to "Pulse Oximeter"
    )

    private val BASE_SUFFIX = "-0000-1000-8000-00805f9b34fb"

    fun shortCode(uuid: String): String? {
        val lower = uuid.lowercase()
        if (lower.length == 36 && lower.startsWith("0000") && lower.endsWith(BASE_SUFFIX)) {
            return lower.substring(4, 8).uppercase()
        }
        if (lower.length == 4) return lower.uppercase()
        return null
    }

    fun nameFor(uuid: String): String? {
        val code = shortCode(uuid) ?: return null
        return KNOWN[code]
    }

    /** "Heart Rate (180D)" when known, the raw UUID otherwise. */
    fun describe(uuid: String): String {
        val name = nameFor(uuid)
        val code = shortCode(uuid)
        return when {
            name != null && code != null -> "$name ($code)"
            else -> uuid
        }
    }
}

/**
 * Merges advertisements into one entry per address. Pure logic with the
 * clock passed in, so behaviour is fully unit-testable.
 */
class BleDeviceRegistry(private val maxAgeMillis: Long = 30_000L) {

    private val byAddress = LinkedHashMap<String, BleDevice>()

    val devices: List<BleDevice>
        get() = byAddress.values.sortedByDescending { it.rssi }

    val size: Int
        get() = byAddress.size

    fun onAdvertisement(
        address: String,
        name: String?,
        rssi: Int,
        serviceUuids: List<String>,
        manufacturerDataPresent: Boolean,
        connectable: Boolean,
        nowMillis: Long
    ) {
        val existing = byAddress[address]
        byAddress[address] = if (existing == null) {
            BleDevice(
                address = address,
                name = name,
                rssi = rssi,
                serviceUuids = serviceUuids,
                manufacturerDataPresent = manufacturerDataPresent,
                connectable = connectable,
                firstSeenMillis = nowMillis,
                lastSeenMillis = nowMillis
            )
        } else {
            existing.copy(
                name = name ?: existing.name,
                rssi = rssi,
                serviceUuids = if (serviceUuids.isNotEmpty()) serviceUuids else existing.serviceUuids,
                manufacturerDataPresent = existing.manufacturerDataPresent || manufacturerDataPresent,
                connectable = connectable,
                lastSeenMillis = nowMillis,
                seenCount = existing.seenCount + 1
            )
        }
        prune(nowMillis)
    }

    /** Drop devices not seen within the max age. */
    fun prune(nowMillis: Long) {
        val iterator = byAddress.entries.iterator()
        while (iterator.hasNext()) {
            if (nowMillis - iterator.next().value.lastSeenMillis > maxAgeMillis) {
                iterator.remove()
            }
        }
    }

    fun clear() {
        byAddress.clear()
    }

    fun sessionEntry(id: Long, timestampMillis: Long): ActivityEntry = ActivityEntry(
        id = id,
        timestampMillis = timestampMillis,
        moduleId = "bluetooth",
        title = "BLE scan session",
        detail = "$size device(s) discovered",
        simulated = false
    )
}

/** What the Bluetooth Lab screen should show. Driven by the platform controller. */
sealed interface BleUiState {
    data class Unavailable(val reason: String) : BleUiState
    data class RadioOff(val reason: String) : BleUiState
    data class PermissionRequired(val reason: String) : BleUiState
    data class PermissionDenied(val reason: String) : BleUiState
    data class ScanFailed(val message: String) : BleUiState
    data class Active(val scanning: Boolean) : BleUiState
}
