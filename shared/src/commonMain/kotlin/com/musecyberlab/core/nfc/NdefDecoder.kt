package com.musecyberlab.core.nfc

/**
 * NDEF decoding in pure Kotlin, shared by every platform and unit-tested.
 *
 * The platform layer hands over the raw pieces of each record (TNF, type
 * bytes, payload bytes, exactly as Android's NdefRecord exposes them) and
 * this decoder does all interpretation: hex formatting, RTD Text (NFC
 * Forum Text Record Type Definition), RTD URI prefix expansion, and
 * friendly labels. Read-only: nothing here can write to a tag.
 */
object NdefDecoder {

    // Type Name Format values, mirroring android.nfc.NdefRecord.
    const val TNF_EMPTY = 0
    const val TNF_WELL_KNOWN = 1
    const val TNF_MIME_MEDIA = 2
    const val TNF_ABSOLUTE_URI = 3
    const val TNF_EXTERNAL_TYPE = 4
    const val TNF_UNKNOWN = 5

    private val HEX = "0123456789ABCDEF"

    fun bytesToHex(bytes: ByteArray): String {
        if (bytes.isEmpty()) return ""
        val sb = StringBuilder(bytes.size * 3 - 1)
        bytes.forEachIndexed { i, b ->
            if (i > 0) sb.append(' ')
            val v = b.toInt() and 0xFF
            sb.append(HEX[v shr 4]).append(HEX[v and 0x0F])
        }
        return sb.toString()
    }

    /** Friendly label for a tag from its technology class names. */
    fun tagTypeLabel(technologies: List<String>): String = when {
        technologies.contains("MifareClassic") -> "MIFARE Classic tag"
        technologies.contains("MifareUltralight") -> "MIFARE Ultralight tag"
        technologies.contains("NfcBarcode") -> "NFC barcode tag"
        technologies.contains("Ndef") -> "NDEF tag"
        technologies.contains("IsoDep") -> "ISO 14443-4 tag"
        technologies.contains("NfcF") -> "FeliCa tag"
        technologies.contains("NfcV") -> "ISO 15693 tag"
        else -> "NFC tag"
    }

    fun shortTechNames(techList: List<String>): List<String> =
        techList.map { it.substringAfterLast('.') }

    /**
     * Decode an RTD Text payload. Returns (language, text) or null when the
     * payload is malformed. Status byte: bit 7 = UTF-16, bits 5..0 =
     * language-code length.
     */
    fun decodeTextRecord(payload: ByteArray): Pair<String, String>? {
        if (payload.isEmpty()) return null
        val status = payload[0].toInt() and 0xFF
        val utf16 = status and 0x80 != 0
        val langLength = status and 0x3F
        if (payload.size < 1 + langLength) return null
        val language = payload.copyOfRange(1, 1 + langLength).decodeToString()
        val textBytes = payload.copyOfRange(1 + langLength, payload.size)
        val text = if (utf16) decodeUtf16(textBytes) else textBytes.decodeToString()
        return language to text
    }

    private fun decodeUtf16(bytes: ByteArray): String {
        // Skip a byte-order mark when present; default to big-endian per RTD.
        var start = 0
        var littleEndian = false
        if (bytes.size >= 2) {
            val b0 = bytes[0].toInt() and 0xFF
            val b1 = bytes[1].toInt() and 0xFF
            if (b0 == 0xFE && b1 == 0xFF) {
                start = 2
            } else if (b0 == 0xFF && b1 == 0xFE) {
                start = 2
                littleEndian = true
            }
        }
        val sb = StringBuilder()
        var i = start
        while (i + 1 < bytes.size) {
            val hi = if (littleEndian) bytes[i + 1].toInt() and 0xFF else bytes[i].toInt() and 0xFF
            val lo = if (littleEndian) bytes[i].toInt() and 0xFF else bytes[i + 1].toInt() and 0xFF
            sb.append(((hi shl 8) or lo).toChar())
            i += 2
        }
        return sb.toString()
    }

    // NFC Forum RTD URI abbreviation table (codes 0x00–0x23).
    private val URI_PREFIXES = arrayOf(
        "", "http://www.", "https://www.", "http://", "https://", "tel:",
        "mailto:", "ftp://anonymous:anonymous@", "ftp://ftp.", "ftps://",
        "sftp://", "smb://", "nfs://", "ftp://", "dav://", "news:",
        "telnet://", "imap:", "rtsp://", "urn:", "pop:", "sip:", "sips:",
        "tftp:", "btspp://", "btl2cap://", "btgoep://", "tcpobex://",
        "irdaobex://", "file://", "urn:epc:id:", "urn:epc:tag:",
        "urn:epc:pat:", "urn:epc:raw:", "urn:epc:", "urn:nfc:"
    )

    /** Decode an RTD URI payload (prefix byte + UTF-8 remainder). */
    fun decodeUriRecord(payload: ByteArray): String? {
        if (payload.isEmpty()) return null
        val code = payload[0].toInt() and 0xFF
        if (code >= URI_PREFIXES.size) return null
        val rest = payload.copyOfRange(1, payload.size).decodeToString()
        return URI_PREFIXES[code] + rest
    }

    /** Turn one raw NDEF record into a display view. */
    fun describeRecord(tnf: Int, type: ByteArray, payload: ByteArray): NdefRecordView {
        val typeName = type.decodeToString()
        return when {
            tnf == TNF_WELL_KNOWN && typeName == "T" -> {
                val decoded = decodeTextRecord(payload)
                if (decoded != null) {
                    NdefRecordView("TEXT", "Text record (${decoded.first})", decoded.second)
                } else {
                    NdefRecordView("TEXT", "Text record", "Could not be decoded")
                }
            }
            tnf == TNF_WELL_KNOWN && typeName == "U" -> {
                val uri = decodeUriRecord(payload)
                if (uri != null) {
                    NdefRecordView("URI", "Link / URI record", uri)
                } else {
                    NdefRecordView("URI", "Link / URI record", "Could not be decoded")
                }
            }
            tnf == TNF_WELL_KNOWN && typeName == "Sp" ->
                NdefRecordView("SMART POSTER", "Smart Poster record", "Contains a link and title — open the URI record inside for details")
            tnf == TNF_MIME_MEDIA ->
                NdefRecordView("MIME", "Media record ($typeName)", "${payload.size} bytes of $typeName data (not displayed)")
            tnf == TNF_ABSOLUTE_URI ->
                NdefRecordView("URI", "Link / URI record", typeName)
            tnf == TNF_EMPTY ->
                NdefRecordView("OTHER", "Empty record", "")
            else ->
                NdefRecordView("OTHER", "Record (type: ${typeName.ifEmpty { "unknown" }})", "Raw payload: ${payload.size} bytes")
        }
    }
}
