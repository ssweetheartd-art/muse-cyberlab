package com.musecyberlab.core.nfc

import com.musecyberlab.core.model.ActivityEntry

/** Display-ready identity of a detected tag. No raw platform types here. */
data class NfcTagInfo(
    /** Tag UID as space-separated uppercase hex, e.g. "04 A3 B2 9C". */
    val idHex: String,
    /** Short technology names, e.g. ["NfcA", "Ndef"]. */
    val technologies: List<String>,
    /** Friendly type label, e.g. "MIFARE Classic tag". */
    val typeLabel: String
)

/** One NDEF record decoded into plain language for display. */
data class NdefRecordView(
    /** TEXT, URI, MIME, SMART POSTER, or OTHER. */
    val kind: String,
    val title: String,
    val content: String
)

/** One completed tag scan. */
data class NfcScan(
    val tag: NfcTagInfo,
    val records: List<NdefRecordView>,
    /** Note when a tag carries no readable NDEF data. */
    val note: String = "",
    val timestampMillis: Long
) {
    fun toActivityEntry(id: Long): ActivityEntry = ActivityEntry(
        id = id,
        timestampMillis = timestampMillis,
        moduleId = "nfc",
        title = "NFC scan — ${tag.typeLabel}",
        detail = buildString {
            append("UID ").append(tag.idHex)
            if (records.isNotEmpty()) append(" · ").append(records.size).append(" NDEF record(s)")
            if (note.isNotEmpty()) append(" · ").append(note)
        },
        simulated = false
    )
}

/** What the NFC Lab screen should show. Driven by the platform controller. */
sealed interface NfcUiState {
    /** No NFC hardware, or the platform cannot read tags. */
    data class Unavailable(val reason: String) : NfcUiState

    /** Hardware present but the radio is off. */
    data class RadioOff(val reason: String) : NfcUiState

    /** Reader mode is active; waiting for a tag. */
    data object Waiting : NfcUiState

    /** The most recent scan, kept on screen until the next tag. */
    data class TagFound(val scan: NfcScan) : NfcUiState

    /** A read attempt failed; [message] is written for the user, not a stack trace. */
    data class ReadError(val message: String) : NfcUiState
}

/** This session's scan history, newest first. Pure logic — unit-tested. */
class NfcScanLog {
    private val items = mutableListOf<NfcScan>()

    val scans: List<NfcScan>
        get() = items.toList()

    val size: Int
        get() = items.size

    fun add(scan: NfcScan) {
        items.add(0, scan)
    }

    fun clear() {
        items.clear()
    }
}
