package com.musecyberlab.desktop

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.musecyberlab.core.files.AppFileEntry
import com.musecyberlab.core.files.buildActivityReport
import com.musecyberlab.core.model.ActivityEntry
import java.io.File

/**
 * Desktop file access for the File Manager — only the app's own folder
 * (~/.musecyberlab), where its database already lives.
 */
class DesktopFileController {

    private val root = File(System.getProperty("user.home"), ".musecyberlab")

    val entries = mutableStateListOf<AppFileEntry>()

    var exportResult by mutableStateOf<String?>(null)
        private set

    val storageNote: String =
        "Showing only the app's own folder (~/.musecyberlab) — its database and its exports."

    init {
        refresh()
    }

    fun refresh() {
        val found = mutableListOf<AppFileEntry>()
        collect(root, "", found)
        entries.clear()
        entries.addAll(found.sortedWith(compareBy({ !it.isDirectory }, { it.name })))
    }

    private fun collect(dir: File, prefix: String, out: MutableList<AppFileEntry>) {
        val children = dir.listFiles() ?: return
        for (child in children) {
            out.add(
                AppFileEntry(
                    name = prefix + child.name,
                    sizeBytes = sizeOf(child),
                    isDirectory = child.isDirectory,
                    modifiedMillis = child.lastModified()
                )
            )
            if (child.isDirectory && prefix.isEmpty()) {
                collect(child, child.name + "/", out)
            }
        }
    }

    private fun sizeOf(file: File): Long =
        if (file.isDirectory) file.listFiles()?.sumOf { sizeOf(it) } ?: 0L else file.length()

    fun exportReport(activity: List<ActivityEntry>) {
        try {
            val dir = File(root, "exports").apply { mkdirs() }
            val file = File(dir, "activity-report.txt")
            file.writeText(buildActivityReport(activity, System.currentTimeMillis()))
            exportResult = "Report written: exports/activity-report.txt (${activity.size} entries)."
        } catch (e: Exception) {
            exportResult = "Export failed: ${e.message ?: "unknown error"}"
        }
        refresh()
    }
}
