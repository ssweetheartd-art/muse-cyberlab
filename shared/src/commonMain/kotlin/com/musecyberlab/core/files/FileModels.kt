package com.musecyberlab.core.files

import com.musecyberlab.core.data.formatTimestamp
import com.musecyberlab.core.model.ActivityEntry
import com.musecyberlab.core.model.LabModules

/** One file in the app's own storage, as reported by the platform. */
data class AppFileEntry(
    val name: String,
    val sizeBytes: Long,
    val isDirectory: Boolean,
    val modifiedMillis: Long
)

/** Human-readable sizes: "512 B", "4.2 KB", "1.3 MB". */
fun formatSize(bytes: Long): String {
    if (bytes < 0) return "unknown size"
    if (bytes < 1024) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024) return "${oneDecimal(kb)} KB"
    val mb = kb / 1024.0
    return "${oneDecimal(mb)} MB"
}

private fun oneDecimal(value: Double): String {
    val whole = value.toLong()
    val tenth = ((value - whole) * 10).toLong()
    return "$whole.$tenth"
}

/**
 * Builds the shareable activity report. Pure text generation — the
 * platform layer only writes the result to a file.
 */
fun buildActivityReport(entries: List<ActivityEntry>, generatedMillis: Long): String {
    val real = entries.count { !it.simulated }
    val simulated = entries.size - real
    val sb = StringBuilder()
    sb.appendLine("MUSE CyberLab — Activity Report")
    sb.appendLine("Generated: ${formatTimestamp(generatedMillis)}")
    sb.appendLine("Entries: ${entries.size} ($real real, $simulated simulated)")
    sb.appendLine("------------------------------------------------------------")
    for (entry in entries) {
        val module = LabModules.byId(entry.moduleId)?.title ?: entry.moduleId
        val flag = if (entry.simulated) "SIMULATED" else "REAL"
        sb.appendLine("[${formatTimestamp(entry.timestampMillis)}] [$flag] $module — ${entry.title}")
        if (entry.detail.isNotEmpty()) {
            sb.appendLine("    ${entry.detail}")
        }
    }
    if (entries.isEmpty()) {
        sb.appendLine("No activity recorded yet.")
    }
    sb.appendLine("------------------------------------------------------------")
    sb.appendLine("REAL entries come from hardware-backed results. SIMULATED entries")
    sb.appendLine("are labelled simulations or educational exercises — never real reads.")
    return sb.toString()
}
