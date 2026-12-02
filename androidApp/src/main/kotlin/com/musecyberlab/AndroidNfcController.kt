package com.musecyberlab

import android.app.Activity
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.Ndef
import android.nfc.tech.NdefFormatable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.musecyberlab.core.model.ActivityEntry
import com.musecyberlab.core.nfc.NdefDecoder
import com.musecyberlab.core.nfc.NdefRecordView
import com.musecyberlab.core.nfc.NfcScan
import com.musecyberlab.core.nfc.NfcScanLog
import com.musecyberlab.core.nfc.NfcTagInfo
import com.musecyberlab.core.nfc.NfcUiState

/**
 * Android NFC reader-mode controller — READ-ONLY.
 *
 * Uses [NfcAdapter.enableReaderMode] so tags are read while the lab is on
 * screen, with no intent filters and no writing of any kind: the code only
 * ever calls read paths (`cachedNdefMessage` / `Ndef.get` + read). It never
 * calls `Ndef.writeNdefMessage`, `NdefFormatable.format`, or any
 * authentication API, per the product brief's safety rules.
 *
 * All decoding is delegated to the shared [NdefDecoder]; this class only
 * moves bytes from the Android APIs into plain models.
 */
class AndroidNfcController(
    private val activity: Activity,
    private val onActivity: (ActivityEntry) -> Unit = {}
) {

    private val adapter: NfcAdapter? = NfcAdapter.getDefaultAdapter(activity)

    var uiState by mutableStateOf<NfcUiState>(initialState())
        private set

    private val scanLog = NfcScanLog()

    /** Session scans, newest first — observable by Compose. */
    val scans = mutableStateListOf<NfcScan>()

    private fun initialState(): NfcUiState = when {
        adapter == null -> NfcUiState.Unavailable("No NFC hardware was detected on this device.")
        adapter.isEnabled != true -> NfcUiState.RadioOff("NFC hardware is present on this device.")
        else -> NfcUiState.Waiting
    }

    fun start() {
        val ad = adapter ?: return
        if (!ad.isEnabled) {
            uiState = NfcUiState.RadioOff("NFC hardware is present on this device.")
            return
        }
        ad.enableReaderMode(
            activity,
            { tag -> onTagDiscovered(tag) },
            NfcAdapter.FLAG_READER_NFC_A or
                NfcAdapter.FLAG_READER_NFC_B or
                NfcAdapter.FLAG_READER_NFC_F or
                NfcAdapter.FLAG_READER_NFC_V or
                NfcAdapter.FLAG_READER_NO_PLATFORM_SOUNDS,
            null
        )
        if (uiState !is NfcUiState.TagFound) uiState = NfcUiState.Waiting
    }

    fun stop() {
        adapter?.disableReaderMode(activity)
    }

    private fun onTagDiscovered(tag: Tag) {
        try {
            val techs = NdefDecoder.shortTechNames(tag.techList.toList())
            val info = NfcTagInfo(
                idHex = NdefDecoder.bytesToHex(tag.id ?: ByteArray(0)),
                technologies = techs,
                typeLabel = NdefDecoder.tagTypeLabel(techs)
            )
            val (records, note) = readRecords(tag)
            val scan = NfcScan(
                tag = info,
                records = records,
                note = note,
                timestampMillis = System.currentTimeMillis()
            )
            scanLog.add(scan)
            scans.clear()
            scans.addAll(scanLog.scans)
            uiState = NfcUiState.TagFound(scan)
            onActivity(scan.toActivityEntry(0L))
        } catch (e: Exception) {
            uiState = NfcUiState.ReadError("The tag moved away or its data could not be read.")
        }
    }

    /** Read NDEF records if the tag carries them. Returns (records, note). */
    private fun readRecords(tag: Tag): Pair<List<NdefRecordView>, String> {
        val ndef = Ndef.get(tag)
        if (ndef == null) {
            val note = if (NdefFormatable.get(tag) != null) {
                "This tag could hold NDEF data but is not formatted. Formatting writes to the tag, so this read-only lab leaves it untouched."
            } else {
                "No NDEF data on this tag. It may use a format this read-only lab does not decode — nothing was written or changed."
            }
            return emptyList<NdefRecordView>() to note
        }
        var message = ndef.cachedNdefMessage
        if (message == null) {
            ndef.connect()
            try {
                message = ndef.ndefMessage
            } finally {
                ndef.close()
            }
        }
        if (message == null) {
            return emptyList<NdefRecordView>() to
                "The tag is NDEF-capable but holds no message right now."
        }
        val views = message.records.map { record ->
            NdefDecoder.describeRecord(
                tnf = record.tnf.toInt(),
                type = record.type ?: ByteArray(0),
                payload = record.payload ?: ByteArray(0)
            )
        }
        return views to ""
    }
}
