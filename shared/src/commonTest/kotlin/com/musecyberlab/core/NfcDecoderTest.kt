package com.musecyberlab.core

import com.musecyberlab.core.nfc.NdefDecoder
import com.musecyberlab.core.nfc.NfcScan
import com.musecyberlab.core.nfc.NfcScanLog
import com.musecyberlab.core.nfc.NfcTagInfo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NfcDecoderTest {

    @Test
    fun hexFormattingIsUppercaseAndSpaced() {
        assertEquals("04 A3 B2 9C", NdefDecoder.bytesToHex(byteArrayOf(0x04, 0xA3.toByte(), 0xB2.toByte(), 0x9C.toByte())))
        assertEquals("", NdefDecoder.bytesToHex(ByteArray(0)))
        assertEquals("00 FF", NdefDecoder.bytesToHex(byteArrayOf(0x00, 0xFF.toByte())))
    }

    @Test
    fun textRecordUtf8DecodesWithLanguage() {
        // status: UTF-8, language length 2 ("en"), then the text
        val payload = byteArrayOf(0x02) + "en".encodeToByteArray() + "Hello tag".encodeToByteArray()
        val decoded = NdefDecoder.decodeTextRecord(payload)
        assertEquals("en", decoded?.first)
        assertEquals("Hello tag", decoded?.second)
    }

    @Test
    fun textRecordUtf16Decodes() {
        // status: UTF-16 flag (0x80) + language length 2, "en", then UTF-16BE "Hi"
        val payload = byteArrayOf(0x82.toByte()) + "en".encodeToByteArray() +
            byteArrayOf(0x00, 0x48, 0x00, 0x69)
        val decoded = NdefDecoder.decodeTextRecord(payload)
        assertEquals("Hi", decoded?.second)
    }

    @Test
    fun malformedTextRecordReturnsNull() {
        assertNull(NdefDecoder.decodeTextRecord(ByteArray(0)))
        assertNull(NdefDecoder.decodeTextRecord(byteArrayOf(0x05, 0x65))) // claims 5 lang bytes, has 1
    }

    @Test
    fun uriRecordExpandsPrefixes() {
        val https = byteArrayOf(0x04) + "example.com".encodeToByteArray()
        assertEquals("https://example.com", NdefDecoder.decodeUriRecord(https))
        val www = byteArrayOf(0x01) + "openai.com".encodeToByteArray()
        assertEquals("http://www.openai.com", NdefDecoder.decodeUriRecord(www))
        val tel = byteArrayOf(0x05) + "+123".encodeToByteArray()
        assertEquals("tel:+123", NdefDecoder.decodeUriRecord(tel))
        assertNull(NdefDecoder.decodeUriRecord(ByteArray(0)))
    }

    @Test
    fun describeRecordClassifiesKinds() {
        val textPayload = byteArrayOf(0x02) + "en".encodeToByteArray() + "Hi".encodeToByteArray()
        val text = NdefDecoder.describeRecord(NdefDecoder.TNF_WELL_KNOWN, "T".encodeToByteArray(), textPayload)
        assertEquals("TEXT", text.kind)
        assertEquals("Hi", text.content)

        val uriPayload = byteArrayOf(0x03) + "example.org".encodeToByteArray()
        val uri = NdefDecoder.describeRecord(NdefDecoder.TNF_WELL_KNOWN, "U".encodeToByteArray(), uriPayload)
        assertEquals("URI", uri.kind)
        assertEquals("http://example.org", uri.content)

        val mime = NdefDecoder.describeRecord(NdefDecoder.TNF_MIME_MEDIA, "text/plain".encodeToByteArray(), byteArrayOf(1, 2, 3))
        assertEquals("MIME", mime.kind)
        assertTrue(mime.content.contains("3 bytes"))
    }

    @Test
    fun tagTypeLabelsAreFriendly() {
        assertEquals("MIFARE Classic tag", NdefDecoder.tagTypeLabel(listOf("NfcA", "MifareClassic")))
        assertEquals("NDEF tag", NdefDecoder.tagTypeLabel(listOf("NfcA", "Ndef")))
        assertEquals("FeliCa tag", NdefDecoder.tagTypeLabel(listOf("NfcF")))
        assertEquals("NFC tag", NdefDecoder.tagTypeLabel(listOf("SomethingElse")))
        assertEquals(listOf("NfcA", "Ndef"), NdefDecoder.shortTechNames(listOf("android.nfc.tech.NfcA", "android.nfc.tech.Ndef")))
    }

    @Test
    fun scanLogIsNewestFirstAndClears() {
        val log = NfcScanLog()
        val tag = NfcTagInfo("01 02", listOf("NfcA"), "NFC tag")
        log.add(NfcScan(tag, emptyList(), "", 1000L))
        log.add(NfcScan(tag, emptyList(), "", 2000L))
        assertEquals(2, log.size)
        assertEquals(2000L, log.scans.first().timestampMillis)
        val entry = log.scans.first().toActivityEntry(7L)
        assertEquals("nfc", entry.moduleId)
        assertEquals(7L, entry.id)
        assertTrue(entry.detail.contains("01 02"))
        log.clear()
        assertEquals(0, log.size)
    }
}
