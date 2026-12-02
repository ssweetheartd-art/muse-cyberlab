package com.musecyberlab.core

import com.musecyberlab.core.ir.IrSendResult
import com.musecyberlab.core.ir.NecEncoder
import com.musecyberlab.core.ir.Rc5Encoder
import com.musecyberlab.core.ir.SamsungEncoder
import com.musecyberlab.core.ir.encodeFrame
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class IrEncoderTest {

    /** Decode a NEC-family pattern back into its 4 bytes (LSB-first). */
    private fun decodeNecFamily(pattern: IntArray): List<Int> {
        val bytes = mutableListOf<Int>()
        var index = 2 // skip header mark + space
        repeat(4) {
            var value = 0
            repeat(8) { bit ->
                val space = pattern[index + 1]
                if (space > 1_000) value = value or (1 shl bit)
                index += 2
            }
            bytes.add(value)
        }
        return bytes
    }

    @Test
    fun necFrameStructureAndTiming() {
        val frame = NecEncoder.encode(0x00, 0x00)
        assertEquals(67, frame.pattern.size)
        assertEquals(9_000, frame.pattern[0])
        assertEquals(4_500, frame.pattern[1])
        assertEquals(560, frame.pattern[66]) // final mark
        // marks: 9000 + 33*560 = 27,480; spaces: 4500 + 16*560 + 16*1690 = 40,500
        assertEquals(67_980, frame.totalMicros)
        assertEquals(38_000, frame.carrierHz)
    }

    @Test
    fun necBytesRoundTripWithInverses() {
        val frame = NecEncoder.encode(0x12, 0x34)
        assertEquals(listOf(0x12, 0x12 xor 0xFF, 0x34, 0x34 xor 0xFF), decodeNecFamily(frame.pattern))
    }

    @Test
    fun necExtendedSendsFullAddress() {
        val frame = NecEncoder.encodeExtended(0x1234, 0x56)
        assertEquals(listOf(0x34, 0x12, 0x56, 0x56 xor 0xFF), decodeNecFamily(frame.pattern))
        assertEquals("NEC (extended)", frame.protocol)
    }

    @Test
    fun necRepeatFrameIsShort() {
        val frame = NecEncoder.repeatFrame()
        assertEquals(listOf(9_000, 2_250, 560), frame.pattern.toList())
    }

    @Test
    fun samsungRepeatsAddressAndUsesShortHeader() {
        val frame = SamsungEncoder.encode(0x07, 0x02)
        assertEquals(4_500, frame.pattern[0])
        assertEquals(4_500, frame.pattern[1])
        assertEquals(listOf(0x07, 0x07, 0x02, 0x02 xor 0xFF), decodeNecFamily(frame.pattern))
    }

    @Test
    fun rc5TimingIsConstantAndStartsWithMark() {
        // After dropping the idle first half-bit, every RC5 frame totals
        // 27 half-bits * 889 = 24,003 µs regardless of content.
        for ((addr, cmd) in listOf(0 to 0, 31 to 63, 5 to 21)) {
            val frame = Rc5Encoder.encode(addr, cmd)
            assertEquals(24_003, frame.totalMicros)
            assertEquals(36_000, frame.carrierHz)
            // All durations are whole half-bits.
            assertTrue(frame.pattern.all { it % Rc5Encoder.HALF_BIT == 0 })
        }
        // Known frame: address 0, command 0, toggle 0.
        // Halves after the dropped idle space: M | S M M S M S ... ->
        // first run is a single mark half (889), then a space half (889),
        // then the start-bit-2 mark merges with the toggle-bit mark (1778).
        val known = Rc5Encoder.encode(0, 0, toggle = false)
        assertEquals(889, known.pattern[0])
        assertEquals(889, known.pattern[1])
        assertEquals(1_778, known.pattern[2])
    }

    @Test
    fun sendResultsKeepRealityLabels() {
        val sent = IrSendResult.Transmitted("NEC frame").toActivityEntry(1L, 10L)
        assertEquals(false, sent.simulated)
        val sim = IrSendResult.Simulated("NEC frame").toActivityEntry(2L, 10L)
        assertEquals(true, sim.simulated)
        assertEquals("infrared", sim.moduleId)
        val viaDispatcher = encodeFrame("RC5", 1, 2)
        assertEquals("RC5", viaDispatcher.protocol)
    }
}
