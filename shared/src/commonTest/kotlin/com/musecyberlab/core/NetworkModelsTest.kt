package com.musecyberlab.core

import com.musecyberlab.core.net.DnsResult
import com.musecyberlab.core.net.NetworkInfo
import com.musecyberlab.core.net.PingResult
import com.musecyberlab.core.net.cleanSsid
import com.musecyberlab.core.net.describeDns
import com.musecyberlab.core.net.describePing
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NetworkModelsTest {

    @Test
    fun ssidCleaningHandlesAndroidQuirks() {
        assertEquals("HomeWiFi", cleanSsid("\"HomeWiFi\""))
        assertEquals("HomeWiFi", cleanSsid("HomeWiFi"))
        assertNull(cleanSsid("<unknown ssid>"))
        assertNull(cleanSsid("\"<unknown ssid>\""))
        assertNull(cleanSsid(""))
        assertNull(cleanSsid(null))
    }

    @Test
    fun pingDescriptionsArePlainAndHonest() {
        val ok = describePing(PingResult("192.168.1.1", reachable = true, timeMillis = 4))
        assertTrue(ok.contains("192.168.1.1"))
        assertTrue(ok.contains("4 ms"))
        val noAnswer = describePing(PingResult("192.168.1.1", reachable = false, timeMillis = null))
        assertTrue(noAnswer.contains("did not answer"))
        val failed = describePing(PingResult("192.168.1.1", reachable = false, timeMillis = null, error = "no route"))
        assertTrue(failed.contains("could not run"))
    }

    @Test
    fun dnsDescriptionsCoverOutcomes() {
        val ok = describeDns(DnsResult("dns.google", listOf("8.8.8.8", "8.8.4.4"), timeMillis = 21))
        assertTrue(ok.contains("8.8.8.8"))
        assertTrue(ok.contains("working"))
        val failed = describeDns(DnsResult("dns.google", emptyList(), timeMillis = 5, error = "timeout"))
        assertTrue(failed.contains("failed"))
        val empty = describeDns(DnsResult("dns.google", emptyList(), timeMillis = 5))
        assertTrue(empty.contains("no addresses"))
    }

    @Test
    fun networkInfoBuildsActivityEntry() {
        val info = NetworkInfo(
            transportLabel = "WiFi",
            ipAddresses = listOf("192.168.1.42"),
            gateway = "192.168.1.1",
            dnsServers = listOf("192.168.1.1", "8.8.8.8"),
            isValidated = true
        )
        val entry = info.toActivityEntry(9L, 1234L)
        assertEquals("network", entry.moduleId)
        assertTrue(entry.detail.contains("192.168.1.42"))
        assertTrue(entry.detail.contains("gateway 192.168.1.1"))
        assertTrue(entry.detail.contains("2 DNS"))
    }
}
