package com.musecyberlab.core

import com.musecyberlab.core.model.CapabilityKind
import com.musecyberlab.core.model.CapabilityReport
import com.musecyberlab.core.model.HardwareState
import com.musecyberlab.core.model.LabModules
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class FoundationTest {

    @Test
    fun moduleRegistryContainsAllElevenModules() {
        assertEquals(11, LabModules.ALL.size)
        assertEquals((1..11).toList(), LabModules.ALL.map { it.number })
    }

    @Test
    fun simulatedIsNeverReal() {
        val report = CapabilityReport(
            kind = CapabilityKind.NFC,
            hardwarePresent = false,
            apiAccessible = false,
            detail = "No NFC hardware"
        )
        assertEquals(HardwareState.UNAVAILABLE, report.state)
        assertNotEquals(HardwareState.REAL, report.state)
    }

    @Test
    fun realRequiresHardwareAndApiAccess() {
        val partial = CapabilityReport(CapabilityKind.BLUETOOTH_LE, hardwarePresent = true, apiAccessible = false)
        assertEquals(HardwareState.UNAVAILABLE, partial.state)
        val full = CapabilityReport(CapabilityKind.BLUETOOTH_LE, hardwarePresent = true, apiAccessible = true)
        assertEquals(HardwareState.REAL, full.state)
    }

    @Test
    fun productIdentityIsSet() {
        assertTrue(AppInfo.NAME.contains("CyberLab"))
        assertEquals("com.musecyberlab", AppInfo.ANDROID_PACKAGE)
    }
}
