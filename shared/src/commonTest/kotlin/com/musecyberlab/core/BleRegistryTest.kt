package com.musecyberlab.core

import com.musecyberlab.core.ble.BleDeviceRegistry
import com.musecyberlab.core.ble.BleServiceNames
import com.musecyberlab.core.ble.signalLabel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BleRegistryTest {

    @Test
    fun signalLabelsFollowThresholds() {
        assertEquals("Very strong", signalLabel(-40))
        assertEquals("Strong", signalLabel(-60))
        assertEquals("Fair", signalLabel(-75))
        assertEquals("Weak", signalLabel(-95))
    }

    @Test
    fun serviceNamesResolveKnownUuids() {
        assertEquals(
            "Heart Rate (180D)",
            BleServiceNames.describe("0000180d-0000-1000-8000-00805f9b34fb")
        )
        assertEquals("Battery", BleServiceNames.nameFor("0000180F-0000-1000-8000-00805F9B34FB"))
        // A custom 128-bit UUID stays raw — never given an invented name.
        val custom = "12345678-1234-1234-1234-1234567890ab"
        assertNull(BleServiceNames.nameFor(custom))
        assertEquals(custom, BleServiceNames.describe(custom))
    }

    @Test
    fun advertisementsMergeByAddress() {
        val registry = BleDeviceRegistry()
        registry.onAdvertisement("AA:BB", null, -80, emptyList(), false, true, 1_000L)
        registry.onAdvertisement("AA:BB", "Heart Band", -55, listOf("0000180d-0000-1000-8000-00805f9b34fb"), false, true, 2_000L)
        assertEquals(1, registry.size)
        val device = registry.devices.single()
        assertEquals("Heart Band", device.name)
        assertEquals(-55, device.rssi)
        assertEquals(2, device.seenCount)
        assertEquals(1_000L, device.firstSeenMillis)
        assertEquals(2_000L, device.lastSeenMillis)
        assertEquals(1, device.serviceUuids.size)
    }

    @Test
    fun devicesSortByStrongestSignal() {
        val registry = BleDeviceRegistry()
        registry.onAdvertisement("11:11", "weak", -90, emptyList(), false, false, 1_000L)
        registry.onAdvertisement("22:22", "strong", -45, emptyList(), false, false, 1_000L)
        assertEquals(listOf("22:22", "11:11"), registry.devices.map { it.address })
    }

    @Test
    fun staleDevicesArePruned() {
        val registry = BleDeviceRegistry(maxAgeMillis = 30_000L)
        registry.onAdvertisement("11:11", null, -60, emptyList(), false, false, 0L)
        // A fresh advertisement 31s later prunes the stale one.
        registry.onAdvertisement("22:22", null, -60, emptyList(), false, false, 31_000L)
        assertEquals(listOf("22:22"), registry.devices.map { it.address })
    }

    @Test
    fun sessionEntrySummarisesDiscovery() {
        val registry = BleDeviceRegistry()
        registry.onAdvertisement("11:11", "Band", -60, emptyList(), false, false, 1_000L)
        val entry = registry.sessionEntry(3L, 5_000L)
        assertEquals("bluetooth", entry.moduleId)
        assertTrue(entry.detail.contains("1 device"))
        val deviceEntry = registry.devices.single().toActivityEntry(4L)
        assertTrue(deviceEntry.detail.contains("RSSI -60"))
    }
}
