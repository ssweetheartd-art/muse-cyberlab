package com.musecyberlab

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.musecyberlab.core.model.ActivityEntry
import com.musecyberlab.core.net.DnsResult
import com.musecyberlab.core.net.NetUiState
import com.musecyberlab.core.net.NetworkInfo
import com.musecyberlab.core.net.PingResult
import com.musecyberlab.core.net.cleanSsid
import java.net.InetAddress
import kotlin.concurrent.thread

/**
 * Android network diagnostics controller — the device's OWN connection only.
 *
 * Reads the active network's capabilities and link properties from
 * [ConnectivityManager] (transport, IP addresses, gateway, DNS servers,
 * validated/metered) plus WiFi link details when on WiFi. The two checks
 * contact exactly two things: the device's own gateway (one reachability
 * ping) and the configured DNS (one lookup of a well-known hostname).
 * There is no scanning, no port probing, and no contact with any other
 * device on the network.
 */
class AndroidNetworkController(
    private val context: Context,
    private val onActivity: (ActivityEntry) -> Unit = {}
) {

    private val connectivity =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    var uiState by mutableStateOf<NetUiState>(readState())
        private set

    var gatewayPing by mutableStateOf<PingResult?>(null)
        private set

    var dnsCheck by mutableStateOf<DnsResult?>(null)
        private set

    var checksRunning by mutableStateOf(false)
        private set

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
            refresh()
        }

        override fun onLinkPropertiesChanged(network: Network, props: android.net.LinkProperties) {
            refresh()
        }

        override fun onLost(network: Network) {
            refresh()
        }
    }

    init {
        try {
            connectivity.registerDefaultNetworkCallback(callback)
        } catch (e: Exception) {
            // Without the callback the screen still refreshes on resume.
        }
    }

    fun refresh() {
        uiState = readState()
    }

    private fun readState(): NetUiState {
        val network = connectivity.activeNetwork
            ?: return NetUiState.NoConnection("This device is not connected to any network right now.")
        val caps = connectivity.getNetworkCapabilities(network)
            ?: return NetUiState.NoConnection("The system reports a network but no details for it.")
        val props = connectivity.getLinkProperties(network)

        val transports = mutableListOf<String>()
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) transports.add("WiFi")
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) transports.add("Cellular")
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) transports.add("Ethernet")
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) transports.add("VPN")
        val onWifi = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)

        var ssid: String? = null
        var linkSpeed: Int? = null
        var rssi: Int? = null
        if (onWifi) {
            @Suppress("DEPRECATION")
            val wifi = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            @Suppress("DEPRECATION")
            val info = wifi?.connectionInfo
            if (info != null) {
                ssid = cleanSsid(info.ssid)
                linkSpeed = info.linkSpeed.takeIf { it > 0 }
                rssi = info.rssi.takeIf { it > -127 }
            }
        }

        val gateway = props?.routes
            ?.firstOrNull { it.gateway != null && it.destination?.prefixLength == 0 }
            ?.gateway?.hostAddress

        return NetUiState.Connected(
            NetworkInfo(
                transportLabel = transports.joinToString(" + ").ifEmpty { "Unknown" },
                ipAddresses = props?.linkAddresses?.mapNotNull { it.address?.hostAddress } ?: emptyList(),
                gateway = gateway,
                dnsServers = props?.dnsServers?.mapNotNull { it.hostAddress } ?: emptyList(),
                wifiSsid = ssid,
                wifiLinkSpeedMbps = linkSpeed,
                wifiRssiDbm = rssi,
                isValidated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED),
                isMetered = !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
            )
        )
    }

    /** Run the gateway ping and DNS check off the main thread. */
    fun runChecks() {
        if (checksRunning) return
        val info = (uiState as? NetUiState.Connected)?.info ?: return
        checksRunning = true
        thread(name = "net-checks") {
            gatewayPing = pingGateway(info.gateway)
            dnsCheck = resolveDns("dns.google")
            checksRunning = false
            onActivity(info.toActivityEntry(0L, System.currentTimeMillis()))
        }
    }

    private fun pingGateway(gateway: String?): PingResult {
        if (gateway == null) {
            return PingResult(
                host = "gateway",
                reachable = false,
                timeMillis = null,
                error = "This connection reports no gateway to ping."
            )
        }
        return try {
            val address = InetAddress.getByName(gateway)
            val started = System.nanoTime()
            // isReachable sends an ICMP echo where permitted, otherwise
            // falls back to a TCP echo attempt — either way it answers
            // "did the gateway respond", which is what the lab reports.
            val reachable = address.isReachable(2_000)
            val elapsed = (System.nanoTime() - started) / 1_000_000
            PingResult(host = gateway, reachable = reachable, timeMillis = if (reachable) elapsed else null)
        } catch (e: Exception) {
            PingResult(host = gateway, reachable = false, timeMillis = null, error = e.message ?: "unknown error")
        }
    }

    private fun resolveDns(hostname: String): DnsResult {
        val started = System.nanoTime()
        return try {
            val addresses = InetAddress.getAllByName(hostname).map { it.hostAddress ?: it.toString() }
            val elapsed = (System.nanoTime() - started) / 1_000_000
            DnsResult(hostname = hostname, addresses = addresses, timeMillis = elapsed)
        } catch (e: Exception) {
            val elapsed = (System.nanoTime() - started) / 1_000_000
            DnsResult(
                hostname = hostname,
                addresses = emptyList(),
                timeMillis = elapsed,
                error = e.message ?: "lookup failed"
            )
        }
    }
}
