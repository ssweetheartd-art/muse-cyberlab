package com.musecyberlab.core.ir

import com.musecyberlab.core.model.ActivityEntry

/**
 * Infrared protocol encoders — pure logic, fully unit-tested.
 *
 * A pattern is alternating mark (LED on) / space (LED off) durations in
 * microseconds, always starting with a mark — exactly the format
 * Android's ConsumerIrManager.transmit expects.
 */
data class IrFrame(
    val protocol: String,
    val carrierHz: Int,
    val pattern: IntArray,
    val description: String
) {
    val totalMicros: Int get() = pattern.sum()
    val totalMillis: Double get() = totalMicros / 1000.0

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is IrFrame) return false
        return protocol == other.protocol && carrierHz == other.carrierHz &&
            pattern.contentEquals(other.pattern)
    }

    override fun hashCode(): Int {
        var result = protocol.hashCode()
        result = 31 * result + carrierHz
        result = 31 * result + pattern.contentHashCode()
        return result
    }
}

/** Outcome of a transmit action — real, simulated, or failed, never blurred. */
sealed interface IrSendResult {
    val frameDescription: String

    data class Transmitted(override val frameDescription: String) : IrSendResult
    data class Simulated(override val frameDescription: String) : IrSendResult
    data class Failed(override val frameDescription: String, val message: String) : IrSendResult

    fun toActivityEntry(id: Long, timestampMillis: Long): ActivityEntry = when (this) {
        is Transmitted -> ActivityEntry(
            id, timestampMillis, "infrared", "IR transmitted", frameDescription, simulated = false
        )
        is Simulated -> ActivityEntry(
            id, timestampMillis, "infrared", "IR pattern simulated (no emitter)", frameDescription, simulated = true
        )
        is Failed -> ActivityEntry(
            id, timestampMillis, "infrared", "IR transmission failed", "$frameDescription — $message", simulated = false
        )
    }
}

/**
 * NEC protocol (38 kHz): 9 ms header mark, 4.5 ms space, then address,
 * inverse address, command, inverse command — each LSB-first with a
 * 560 µs mark and a 560 µs (0) or 1690 µs (1) space — and a final mark.
 */
object NecEncoder {
    const val CARRIER_HZ = 38_000

    private const val HEADER_MARK = 9_000
    private const val HEADER_SPACE = 4_500
    private const val BIT_MARK = 560
    private const val ZERO_SPACE = 560
    private const val ONE_SPACE = 1_690

    fun encode(address: Int, command: Int): IrFrame {
        val bytes = listOf(
            address and 0xFF,
            (address and 0xFF) xor 0xFF,
            command and 0xFF,
            (command and 0xFF) xor 0xFF
        )
        return IrFrame(
            protocol = "NEC",
            carrierHz = CARRIER_HZ,
            pattern = frame(bytes, HEADER_MARK, HEADER_SPACE),
            description = "NEC · address 0x${hex2(address)} · command 0x${hex2(command)}"
        )
    }

    /** Extended NEC: 16-bit address sent low byte then high byte (no inverse). */
    fun encodeExtended(address16: Int, command: Int): IrFrame {
        val bytes = listOf(
            address16 and 0xFF,
            (address16 shr 8) and 0xFF,
            command and 0xFF,
            (command and 0xFF) xor 0xFF
        )
        return IrFrame(
            protocol = "NEC (extended)",
            carrierHz = CARRIER_HZ,
            pattern = frame(bytes, HEADER_MARK, HEADER_SPACE),
            description = "NEC extended · address 0x${hex2((address16 shr 8) and 0xFF)}${hex2(address16 and 0xFF)} · command 0x${hex2(command)}"
        )
    }

    /** The short repeat frame sent while a button is held. */
    fun repeatFrame(): IrFrame = IrFrame(
        protocol = "NEC",
        carrierHz = CARRIER_HZ,
        pattern = intArrayOf(HEADER_MARK, 2_250, BIT_MARK),
        description = "NEC repeat frame"
    )

    internal fun frame(bytes: List<Int>, headerMark: Int, headerSpace: Int): IntArray {
        val out = ArrayList<Int>(2 + bytes.size * 16 + 1)
        out.add(headerMark)
        out.add(headerSpace)
        for (byte in bytes) {
            for (bit in 0 until 8) {
                out.add(BIT_MARK)
                out.add(if ((byte shr bit) and 1 == 1) ONE_SPACE else ZERO_SPACE)
            }
        }
        out.add(BIT_MARK)
        return out.toIntArray()
    }
}

/**
 * Samsung protocol (38 kHz): 4.5 ms / 4.5 ms header, then address sent
 * TWICE (not inverted), command, inverse command, final mark. Bit timing
 * matches NEC.
 */
object SamsungEncoder {
    const val CARRIER_HZ = 38_000

    fun encode(address: Int, command: Int): IrFrame {
        val addr = address and 0xFF
        val bytes = listOf(addr, addr, command and 0xFF, (command and 0xFF) xor 0xFF)
        return IrFrame(
            protocol = "Samsung",
            carrierHz = CARRIER_HZ,
            pattern = NecEncoder.frame(bytes, 4_500, 4_500),
            description = "Samsung · address 0x${hex2(address)} · command 0x${hex2(command)}"
        )
    }
}

/**
 * RC5 protocol (36 kHz, Philips): Manchester-coded, MSB-first. 14 bits —
 * two start bits (always 1), one toggle bit, 5-bit address, 6-bit
 * command. Each bit lasts 1778 µs: a logical 1 is space-then-mark, a
 * logical 0 is mark-then-space (889 µs halves). Adjacent equal halves
 * merge into longer durations. The first half-bit is always line idle
 * (the start bit's space), so — as real transmitters do — it is omitted
 * from the pattern, which therefore totals 24,003 µs and starts with a
 * mark, ready for ConsumerIrManager.
 */
object Rc5Encoder {
    const val CARRIER_HZ = 36_000
    const val HALF_BIT = 889

    fun encode(address: Int, command: Int, toggle: Boolean = false): IrFrame {
        val bits = ArrayList<Int>(14)
        bits.add(1) // start bit 1
        bits.add(1) // start bit 2 (field bit in RC5X, kept 1 here)
        bits.add(if (toggle) 1 else 0)
        for (bit in 4 downTo 0) bits.add((address shr bit) and 1)
        for (bit in 5 downTo 0) bits.add((command shr bit) and 1)

        // Expand to half-bit states: true = mark (on), false = space (off).
        val halves = ArrayList<Boolean>(28)
        for (bit in bits) {
            if (bit == 1) {
                halves.add(false); halves.add(true)
            } else {
                halves.add(true); halves.add(false)
            }
        }
        // Merge runs of equal states into durations.
        val pattern = ArrayList<Int>()
        var run = 1
        for (i in 1 until halves.size) {
            if (halves[i] == halves[i - 1]) {
                run++
            } else {
                pattern.add(run * HALF_BIT)
                run = 1
            }
        }
        pattern.add(run * HALF_BIT)
        // halves[0] is the start bit's space (line idle) — drop that run.
        pattern.removeAt(0)

        return IrFrame(
            protocol = "RC5",
            carrierHz = CARRIER_HZ,
            pattern = pattern.toIntArray(),
            description = "RC5 · address ${address and 0x1F} · command ${command and 0x3F} · toggle ${if (toggle) 1 else 0}"
        )
    }
}

/** Encode with the named protocol ("NEC", "Samsung", "RC5"). */
fun encodeFrame(protocol: String, address: Int, command: Int): IrFrame = when (protocol) {
    "Samsung" -> SamsungEncoder.encode(address, command)
    "RC5" -> Rc5Encoder.encode(address, command)
    else -> NecEncoder.encode(address, command)
}

fun hex2(value: Int): String {
    val hex = "0123456789ABCDEF"
    val v = value and 0xFF
    return "${hex[v shr 4]}${hex[v and 0x0F]}"
}
