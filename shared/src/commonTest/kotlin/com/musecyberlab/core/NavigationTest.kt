package com.musecyberlab.core

import com.musecyberlab.core.model.CapabilityKind
import com.musecyberlab.core.model.CapabilityReport
import com.musecyberlab.core.model.HardwareState
import com.musecyberlab.core.model.LabModules
import com.musecyberlab.core.model.ModuleKind
import com.musecyberlab.core.model.ModuleStatus
import com.musecyberlab.core.nav.Destination
import com.musecyberlab.core.nav.Navigator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NavigationTest {

    @Test
    fun navigatorStartsAtDashboard() {
        val nav = Navigator()
        assertEquals(Destination.Dashboard, nav.current)
        assertFalse(nav.canGoBack)
    }

    @Test
    fun openModuleNavigatesAndBackReturns() {
        val nav = Navigator()
        assertTrue(nav.openModule("nfc"))
        assertEquals(Destination.Module("nfc"), nav.current)
        assertTrue(nav.canGoBack)
        assertTrue(nav.back())
        assertEquals(Destination.Dashboard, nav.current)
        assertFalse(nav.back())
    }

    @Test
    fun unknownModuleIsRejected() {
        val nav = Navigator()
        assertFalse(nav.openModule("does-not-exist"))
        assertEquals(Destination.Dashboard, nav.current)
    }

    @Test
    fun moduleKindsAreHonest() {
        val nfc = LabModules.byId("nfc")!!
        val rfid = LabModules.byId("rfid")!!
        val files = LabModules.byId("files")!!
        assertEquals(ModuleKind.HARDWARE, ModuleStatus.kindOf(nfc))
        assertEquals(ModuleKind.VIRTUAL, ModuleStatus.kindOf(rfid))
        assertEquals(ModuleKind.SOFTWARE, ModuleStatus.kindOf(files))
    }

    @Test
    fun moduleStateMirrorsProbeForHardwareSimulatedForVirtual() {
        val nfc = LabModules.byId("nfc")!!
        val rfid = LabModules.byId("rfid")!!
        val files = LabModules.byId("files")!!
        val live = listOf(CapabilityReport(CapabilityKind.NFC, hardwarePresent = true, apiAccessible = true))
        assertEquals(HardwareState.REAL, ModuleStatus.stateFor(nfc, live))
        assertEquals(HardwareState.UNAVAILABLE, ModuleStatus.stateFor(nfc, emptyList()))
        assertEquals(HardwareState.SIMULATED, ModuleStatus.stateFor(rfid, emptyList()))
        assertNull(ModuleStatus.stateFor(files, live))
    }

    @Test
    fun liveDomainCountCountsOnlyReal() {
        val reports = listOf(
            CapabilityReport(CapabilityKind.NFC, hardwarePresent = true, apiAccessible = true),
            CapabilityReport(CapabilityKind.WIFI, hardwarePresent = true, apiAccessible = false),
            CapabilityReport(CapabilityKind.USB_HOST, hardwarePresent = false, apiAccessible = false)
        )
        assertEquals(1, ModuleStatus.liveDomainCount(reports))
    }
}
