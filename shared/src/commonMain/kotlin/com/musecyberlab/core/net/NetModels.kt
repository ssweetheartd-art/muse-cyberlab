package com.musecyberlab.core.net

import com.musecyberlab.core.model.ActivityEntry

/**
 * A snapshot of the device's OWN active connection. Every field comes
 * from the platform's network APIs; unknowns stay null/empty — the lab
 * never guesses at network values.
 */
data class NetworkInfo(
    /** e.g. "WiFi", "Cellular", "WiFi + VPN". */
    val transportLabel: String,
    val ipAddresses: List<String> = emptyList(),
    val gateway: String? = null,
    val dnsServers: List<String> = emptyList(),
    val wifiSsid: String? = null,
    val wifiLinkSpeedMbps: Int? = null,
    val wifiRssiDbm: Int? = null,
    /** The system has confirmed this network reaches the internet. */
    val isValidated: Boolean = false,
    val isMetered: Boolean = false
) {
    fun toActivityEntry(id: Long, timestampMillis: Long): ActivityEntry = ActivityEntry(
        id = id,
        timestampMillis = timestampMillis,
        moduleId = "network",
        title = "Network snapshot — $transportLabel",
        detail = buildString {
            append(ipAddresses.firstOrNull() ?: "no IP")
            gateway?.let { append(" · gateway ").append(it) }
            append(" · ").append(dnsServers.size).append(" DNS server(s)")
        },
        simulated = false
    )
}

/** Result of pinging the device's OWN gateway — nothing else is ever pinged. */
data class PingResult(
    val host: String,
    val reachable: Boolean,
    val timeMillis: Long?,
    val error: String? = null
)

/** Result of resolving one well-known public hostname via the configured DNS. */
data class DnsResult(
    val hostname: String,
    val addresses: List<String>,
    val timeMillis: Long,
    val error: String? = null
)

fun describePing(result: PingResult): String = when {
    result.error != null -> "Ping to ${result.host} could not run: ${result.error}"
    result.reachable -> "Gateway ${result.host} answered in ${result.timeMillis} ms — the local network path is working."
    else -> "Gateway ${result.host} did not answer within the time limit. The router may block ping replies, or the local link is down."
}

fun describeDns(result: DnsResult): String = when {
    result.error != null -> "DNS lookup for ${result.hostname} failed: ${result.error}"
    result.addresses.isEmpty() -> "DNS returned no addresses for ${result.hostname}."
    else -> "DNS resolved ${result.hostname} to ${result.addresses.joinToString(", ")} in ${result.timeMillis} ms — name resolution is working."
}

/** Android reports the SSID quoted, or "<unknown ssid>" without location permission. */
fun cleanSsid(raw: String?): String? {
    val unquoted = raw?.trim()?.removeSurrounding("\"")
    return unquoted?.takeIf { it.isNotEmpty() && it != "<unknown ssid>" }
}

/** What the WiFi & Network Lab screen should show. */
sealed interface NetUiState {
    data class NoConnection(val reason: String) : NetUiState
    data class Connected(val info: NetworkInfo) : NetUiState
}
