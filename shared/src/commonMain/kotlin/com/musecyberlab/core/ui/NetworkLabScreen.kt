package com.musecyberlab.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.musecyberlab.core.model.CapabilityKind
import com.musecyberlab.core.model.CapabilityReport
import com.musecyberlab.core.model.LabModule
import com.musecyberlab.core.net.DnsResult
import com.musecyberlab.core.net.NetUiState
import com.musecyberlab.core.net.PingResult
import com.musecyberlab.core.net.describeDns
import com.musecyberlab.core.net.describePing

/**
 * WiFi & Network Lab — diagnostics of the device's OWN connection only:
 * link properties from the system, a ping to its own gateway, and one
 * DNS resolution check. Nothing scans or probes other devices.
 */
@Composable
fun NetworkLabScreen(
    module: LabModule,
    reports: List<CapabilityReport>,
    state: NetUiState,
    gatewayPing: PingResult?,
    dnsCheck: DnsResult?,
    checksRunning: Boolean,
    onRunChecks: () -> Unit,
    onBack: () -> Unit
) {
    val wifiReport = reports.firstOrNull { it.kind == CapabilityKind.WIFI }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberLabColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("← Dashboard", color = CyberLabColors.ElectricBlue)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "${module.number}. ${module.title}",
            style = MaterialTheme.typography.headlineSmall,
            color = CyberLabColors.TextPrimary
        )
        Spacer(Modifier.height(6.dp))
        Text(module.summary, style = MaterialTheme.typography.bodyLarge, color = CyberLabColors.TextMuted)

        if (wifiReport != null) {
            Spacer(Modifier.height(14.dp))
            StateChip(wifiReport.state)
            if (wifiReport.detail.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(wifiReport.detail, style = MaterialTheme.typography.bodyMedium, color = CyberLabColors.TextMuted)
            }
        }
        Spacer(Modifier.height(20.dp))

        when (val s = state) {
            is NetUiState.NoConnection -> NetMessage(
                "No active connection",
                s.reason
            )
            is NetUiState.Connected -> {
                val info = s.info
                Card(
                    colors = CardDefaults.cardColors(containerColor = CyberLabColors.Panel),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(info.transportLabel, style = MaterialTheme.typography.titleMedium, color = CyberLabColors.Teal)
                        Spacer(Modifier.height(8.dp))
                        InfoLine("IP address(es)", info.ipAddresses.joinToString(", ").ifEmpty { "—" })
                        InfoLine("Gateway", info.gateway ?: "—")
                        InfoLine("DNS server(s)", info.dnsServers.joinToString(", ").ifEmpty { "—" })
                        if (info.wifiSsid != null) InfoLine("WiFi network", info.wifiSsid)
                        if (info.wifiLinkSpeedMbps != null) InfoLine("WiFi link speed", "${info.wifiLinkSpeedMbps} Mbps")
                        if (info.wifiRssiDbm != null) InfoLine("WiFi signal", "${info.wifiRssiDbm} dBm")
                        InfoLine(
                            "Internet confirmed by system",
                            if (info.isValidated) "Yes" else "Not confirmed"
                        )
                        InfoLine("Metered connection", if (info.isMetered) "Yes" else "No")
                    }
                }

                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onRunChecks,
                    enabled = !checksRunning,
                    colors = ButtonDefaults.buttonColors(containerColor = CyberLabColors.ElectricBlue)
                ) {
                    Text(if (checksRunning) "Running checks…" else "Run checks", color = CyberLabColors.Background)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Checks: ping your own gateway, and resolve one public hostname through your DNS. Nothing else is contacted.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberLabColors.TextMuted
                )

                if (gatewayPing != null) {
                    Spacer(Modifier.height(14.dp))
                    NetMessage("Gateway check", describePing(gatewayPing))
                }
                if (dnsCheck != null) {
                    Spacer(Modifier.height(10.dp))
                    NetMessage("DNS check", describeDns(dnsCheck))
                }
            }
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Text(label, style = MaterialTheme.typography.labelLarge, color = CyberLabColors.ElectricBlue)
    Text(value, style = MaterialTheme.typography.bodyLarge, color = CyberLabColors.TextPrimary)
    Spacer(Modifier.height(6.dp))
}

@Composable
private fun NetMessage(title: String, body: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CyberLabColors.Panel),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = CyberLabColors.TextPrimary)
            Spacer(Modifier.height(6.dp))
            Text(body, style = MaterialTheme.typography.bodyMedium, color = CyberLabColors.TextMuted)
        }
    }
}
