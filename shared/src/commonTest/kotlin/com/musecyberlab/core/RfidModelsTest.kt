package com.musecyberlab.core

import com.musecyberlab.core.rfid.CARD_FAMILIES
import com.musecyberlab.core.rfid.MifareClassic1K
import com.musecyberlab.core.rfid.analyseUid
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RfidModelsTest {

    @Test
    fun classic1kLayoutMath() {
        assertEquals(64, MifareClassic1K.totalBlocks)
        assertEquals(1024, MifareClassic1K.totalBytes)
        assertEquals(752, MifareClassic1K.dataBytes)
        assertTrue(MifareClassic1K.isManufacturerBlock(0))
        assertFalse(MifareClassic1K.isManufacturerBlock(1))
        assertTrue(MifareClassic1K.isTrailerBlock(3))
        assertTrue(MifareClassic1K.isTrailerBlock(63))
        assertFalse(MifareClassic1K.isTrailerBlock(62))
        assertEquals(5, MifareClassic1K.sectorOf(23))
        assertTrue(MifareClassic1K.blockRole(0).contains("Manufacturer"))
        assertTrue(MifareClassic1K.blockRole(7).contains("Sector trailer"))
        assertTrue(MifareClassic1K.blockRole(8).contains("Data block"))
    }

    @Test
    fun uidAnalysisFourByteWithBcc() {
        // 0x04 xor 0xA3 xor 0xB2 xor 0xC1 = 0xD4
        val a = analyseUid("04 A3 B2 C1")
        assertNotNull(a)
        assertEquals(4, a.byteCount)
        assertEquals(0xD4, a.expectedBcc)
        assertNotNull(a.manufacturerNote) // 0x04 = NXP
        assertEquals("04 A3 B2 C1", a.uidHex)
    }

    @Test
    fun uidAnalysisSevenAndTenByte() {
        val seven = analyseUid("04:11:22:33:44:55:66")
        assertNotNull(seven)
        assertEquals(7, seven.byteCount)
        assertNull(seven.expectedBcc)
        val ten = analyseUid("04112233445566778899")
        assertNotNull(ten)
        assertEquals(10, ten.byteCount)
    }

    @Test
    fun uidAnalysisRejectsBadInput() {
        assertNull(analyseUid(""))
        assertNull(analyseUid("04 A3 B2"))          // 3 bytes — not a UID size
        assertNull(analyseUid("04 A3 B2 C1 D5"))    // 5 bytes — not a UID size
        assertNull(analyseUid("ZZ ZZ ZZ ZZ"))       // not hex
        assertNull(analyseUid("04 A3 B2 C"))        // odd nibble count
    }

    @Test
    fun familiesAreHonestAboutPhoneReading() {
        assertEquals(5, CARD_FAMILIES.size)
        val lf = CARD_FAMILIES.first { it.frequency == "125 kHz" }
        assertFalse(lf.phoneCanRead)
        val uhf = CARD_FAMILIES.first { it.frequency.contains("860") }
        assertFalse(uhf.phoneCanRead)
        val typeA = CARD_FAMILIES.first { it.name.contains("Type A") }
        assertTrue(typeA.phoneCanRead)
    }

    @Test
    fun analysisEntryIsSimulated() {
        val a = analyseUid("04 A3 B2 C1")!!
        val entry = a.toActivityEntry(3L, 42L)
        assertEquals("rfid", entry.moduleId)
        assertTrue(entry.simulated)
        assertTrue(entry.detail.contains("no card was read"))
    }
}
