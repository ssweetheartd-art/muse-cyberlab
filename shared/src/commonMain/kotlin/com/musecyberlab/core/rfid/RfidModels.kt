package com.musecyberlab.core.rfid

import com.musecyberlab.core.model.ActivityEntry

/**
 * RFID Lab knowledge base — educational models, all honestly SIMULATED.
 *
 * A phone has no 125 kHz or UHF radio, so those families can only be
 * taught, never read, by this app. HF 13.56 MHz cards ARE readable —
 * by the real NFC Lab, not by anything here. This file holds facts,
 * the MIFARE Classic memory layout, and a UID analyser that does real
 * maths on whatever the user types in.
 */

data class CardFamily(
    val name: String,
    val frequency: String,
    val standards: String,
    val typicalRange: String,
    val phoneCanRead: Boolean,
    val note: String
)

val CARD_FAMILIES: List<CardFamily> = listOf(
    CardFamily(
        name = "LF proximity cards",
        frequency = "125 kHz",
        standards = "EM4100, HID Prox",
        typicalRange = "up to ~10 cm",
        phoneCanRead = false,
        note = "Read-only cards that broadcast a fixed ID when powered by the reader's field. No encryption, no challenge-response — the ID is the whole credential, which is why UID-only door systems are weak. No phone has an LF reader."
    ),
    CardFamily(
        name = "HF smart cards (Type A)",
        frequency = "13.56 MHz",
        standards = "ISO/IEC 14443A — MIFARE Classic, Ultralight, DESFire, NTAG",
        typicalRange = "up to ~10 cm",
        phoneCanRead = true,
        note = "The NFC family. The NFC Lab reads these for real. Security varies enormously by chip: NTAG and Classic rely on memory protection, DESFire EV2/EV3 does proper AES mutual authentication."
    ),
    CardFamily(
        name = "HF smart cards (Type B)",
        frequency = "13.56 MHz",
        standards = "ISO/IEC 14443B — many national ID and payment cards",
        typicalRange = "up to ~10 cm",
        phoneCanRead = true,
        note = "Same frequency, different modulation and anti-collision. Passports and many ID cards speak 14443B (plus BAC/EAC access control on top)."
    ),
    CardFamily(
        name = "HF vicinity cards",
        frequency = "13.56 MHz",
        standards = "ISO/IEC 15693 — ICODE",
        typicalRange = "up to ~1 m with large antennas",
        phoneCanRead = false,
        note = "Library books, ski passes, asset tags. Most phones cannot read 15693 even though the frequency matches NFC — the modulation differs."
    ),
    CardFamily(
        name = "UHF tags",
        frequency = "860–960 MHz",
        standards = "EPC Gen2 / ISO 18000-6C",
        typicalRange = "1–12 m",
        phoneCanRead = false,
        note = "Supply-chain and retail inventory. Long range, bulk reading, tiny cheap tags with a 96-bit EPC. Needs a dedicated UHF reader — a future HAL adapter candidate for this toolkit."
    )
)

/** The MIFARE Classic 1K memory layout — structure only, no card data. */
object MifareClassic1K {
    const val SECTORS = 16
    const val BLOCKS_PER_SECTOR = 4
    const val BYTES_PER_BLOCK = 16
    val totalBlocks: Int get() = SECTORS * BLOCKS_PER_SECTOR
    val totalBytes: Int get() = totalBlocks * BYTES_PER_BLOCK

    /** Bytes usable for data: 3 of every 4 blocks, minus the manufacturer block. */
    val dataBytes: Int get() = (SECTORS * 3 - 1) * BYTES_PER_BLOCK

    fun isTrailerBlock(block: Int): Boolean =
        block in 0 until totalBlocks && (block + 1) % BLOCKS_PER_SECTOR == 0

    fun isManufacturerBlock(block: Int): Boolean = block == 0

    fun sectorOf(block: Int): Int = block / BLOCKS_PER_SECTOR

    fun blockRole(block: Int): String = when {
        block !in 0 until totalBlocks -> "Out of range"
        isManufacturerBlock(block) ->
            "Manufacturer block — UID, its BCC checksum, SAK and ATQA. Written at the factory, read-only forever."
        isTrailerBlock(block) ->
            "Sector trailer — Key A (6 bytes), access bits (4 bytes), Key B (6 bytes). Controls who may read or write this sector."
        else -> "Data block — 16 bytes of user data, governed by the sector trailer's access bits."
    }
}

/** Result of analysing a UID the user typed. The maths is real. */
data class UidAnalysis(
    val uidHex: String,
    val byteCount: Int,
    val sizeLabel: String,
    val manufacturerNote: String?,
    val expectedBcc: Int?,
    val summary: String
) {
    fun toActivityEntry(id: Long, timestampMillis: Long): ActivityEntry = ActivityEntry(
        id = id,
        timestampMillis = timestampMillis,
        moduleId = "rfid",
        title = "RFID Lab — UID analysis (educational)",
        detail = "$uidHex · $byteCount-byte UID · $sizeLabel — typed input analysed; no card was read",
        simulated = true
    )
}

private val UID_MANUFACTURERS = mapOf(
    0x04 to "First byte 0x04 is NXP's manufacturer code — typical of genuine MIFARE chips."
)

/**
 * Parses a hex UID (spaces and colons allowed) and analyses it.
 * Returns null for input that is not valid hex or not 4, 7 or 10 bytes.
 */
fun analyseUid(input: String): UidAnalysis? {
    val cleaned = input.replace(" ", "").replace(":", "").replace("-", "").uppercase()
    if (cleaned.isEmpty() || cleaned.length % 2 != 0) return null
    val bytes = ByteArray(cleaned.length / 2)
    for (i in bytes.indices) {
        val value = cleaned.substring(i * 2, i * 2 + 2).toIntOrNull(16) ?: return null
        bytes[i] = value.toByte()
    }
    if (bytes.size !in intArrayOf(4, 7, 10)) return null

    val sizeLabel = when (bytes.size) {
        4 -> "single-size UID"
        7 -> "double-size UID"
        else -> "triple-size UID"
    }
    val bcc = if (bytes.size == 4) {
        (bytes[0].toInt() xor bytes[1].toInt() xor bytes[2].toInt() xor bytes[3].toInt()) and 0xFF
    } else {
        null
    }
    val firstByte = bytes[0].toInt() and 0xFF
    val hex = bytes.joinToString(" ") { byteToHex(it) }
    val summary = buildString {
        append("A $sizeLabel is an identifier, not a secret: any reader in range can learn it. ")
        append("Systems that open doors for a UID alone trust something anyone can copy.")
        if (bcc != null) {
            append(" In this card's manufacturer block, the byte after the UID (the BCC) should read ${byteToHex(bcc.toByte())} — the XOR checksum of the four UID bytes.")
        }
    }
    return UidAnalysis(
        uidHex = hex,
        byteCount = bytes.size,
        sizeLabel = sizeLabel,
        manufacturerNote = UID_MANUFACTURERS[firstByte],
        expectedBcc = bcc,
        summary = summary
    )
}

fun byteToHex(b: Byte): String {
    val hex = "0123456789ABCDEF"
    val v = b.toInt() and 0xFF
    return "${hex[v shr 4]}${hex[v and 0xF]}"
}

data class RfidLesson(val title: String, val body: String)

val RFID_LESSONS: List<RfidLesson> = listOf(
    RfidLesson(
        "A UID identifies — it does not authenticate",
        "A UID is printed on the outside of the card's world: every reader can see it, and cheap hardware can copy it onto another card. Real security comes from cryptography inside the chip (a secret key that answers challenges without revealing itself), never from the UID."
    ),
    RfidLesson(
        "Why MIFARE Classic's crypto fell",
        "Classic cards protect sectors with the proprietary Crypto1 cipher — only 48 bits, and broken in public research from 2008 onward: keys can be recovered from a captured exchange. Classic survives in old installations, but no new secure system should rely on it; DESFire EV2/EV3 with AES is the modern successor."
    ),
    RfidLesson(
        "Access bits: the sector's rulebook",
        "Each sector trailer holds two keys and four access-bit bytes. Those bits decide, per block, whether reading needs Key A, writing needs Key B, and whether the trailer itself can ever be changed. A wrong access-bit pattern can lock a sector permanently — the one truly irreversible mistake in Classic programming."
    ),
    RfidLesson(
        "Frequency decides the physics",
        "125 kHz couples magnetically over centimetres and passes through most materials. 13.56 MHz is NFC's band, tuned for phones and payment terminals. UHF near 900 MHz is a true radio link — metres of range and hundreds of tags per second, but blocked by water and metal in ways LF shrugs off."
    )
)
