package com.musecyberlab.core

import com.musecyberlab.core.files.buildActivityReport
import com.musecyberlab.core.files.formatSize
import com.musecyberlab.core.model.ActivityEntry
import com.musecyberlab.core.model.CapabilityKind
import com.musecyberlab.core.model.CapabilityReport
import com.musecyberlab.core.term.TerminalContext
import com.musecyberlab.core.term.TerminalEngine
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TerminalAndFilesTest {

    private val context = TerminalContext(
        reports = listOf(
            CapabilityReport(CapabilityKind.NFC, hardwarePresent = true, apiAccessible = true, detail = "NfcAdapter enabled"),
            CapabilityReport(CapabilityKind.INFRARED, hardwarePresent = false, apiAccessible = false, detail = "No IR emitter")
        ),
        activity = listOf(
            ActivityEntry(1, 5000L, "nfc", "NFC scan — NDEF tag", "UID 04", simulated = false),
            ActivityEntry(2, 4000L, "rfid", "RFID Lab — UID analysis (educational)", "typed input", simulated = true)
        ),
        deviceInfo = listOf("Model" to "TECNO CAMON 30")
    )

    @Test
    fun helpListsCommandsAndTheHonestNote() {
        val out = TerminalEngine.execute("help", context)
        assertTrue(out.any { it.startsWith("capabilities") })
        assertTrue(out.any { it.contains("not a device shell") })
    }

    @Test
    fun capabilitiesReflectsLiveStates() {
        val out = TerminalEngine.execute("capabilities", context)
        assertTrue(out[0].contains("NFC"))
        assertTrue(out[0].contains("REAL"))
        assertTrue(out[1].contains("UNAVAILABLE"))
    }

    @Test
    fun activityHonoursCountAndFlags() {
        val one = TerminalEngine.execute("activity 1", context)
        assertEquals(1, one.size)
        assertTrue(one[0].contains("REAL"))
        val both = TerminalEngine.execute("activity", context)
        assertEquals(2, both.size)
        assertTrue(both[1].contains("SIMULATED"))
    }

    @Test
    fun deviceAndUnknownCommands() {
        assertEquals(listOf("Model: TECNO CAMON 30"), TerminalEngine.execute("device", context))
        val unknown = TerminalEngine.execute("rm -rf", context)
        assertTrue(unknown[0].contains("Unknown command"))
        assertTrue(TerminalEngine.isClearCommand("  Clear "))
        assertTrue(TerminalEngine.execute("", context).isEmpty())
    }

    @Test
    fun sizeFormatting() {
        assertEquals("0 B", formatSize(0))
        assertEquals("512 B", formatSize(512))
        assertEquals("1.0 KB", formatSize(1024))
        assertEquals("1.5 KB", formatSize(1536))
        assertEquals("1.0 MB", formatSize(1024 * 1024))
        assertEquals("unknown size", formatSize(-5))
    }

    @Test
    fun reportBuilderCountsAndLabels() {
        val report = buildActivityReport(context.activity, 6000L)
        assertTrue(report.contains("Entries: 2 (1 real, 1 simulated)"))
        assertTrue(report.contains("[REAL] NFC Lab"))
        assertTrue(report.contains("[SIMULATED] RFID Lab"))
        assertTrue(report.contains("never real reads"))
        val empty = buildActivityReport(emptyList(), 6000L)
        assertTrue(empty.contains("No activity recorded yet."))
    }
}
