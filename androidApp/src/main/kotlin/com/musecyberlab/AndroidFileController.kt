package com.musecyberlab

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.musecyberlab.core.files.AppFileEntry
import com.musecyberlab.core.files.buildActivityReport
import com.musecyberlab.core.model.ActivityEntry
import java.io.File

/**
 * File access for the File Manager — strictly the app's own storage.
 *
 * Lists the app's internal files directory and its databases directory,
 * and writes the activity report export into files/exports. It never
 * touches shared storage and needs no storage permission, by design.
 */
class AndroidFileController(private val context: Context) {

    val entries = mutableStateListOf<AppFileEntry>()

    var exportResult by mutableStateOf<String?>(null)
        private set

    val storageNote: String =
        "Showing only MUSE CyberLab's own storage — its internal files and its database. The app cannot browse the rest of your phone, and it does not ask to."

    init {
        refresh()
    }

    fun refresh() {
        val found = mutableListOf<AppFileEntry>()
        collect(context.filesDir, "", found)
        val dbDir = context.getDatabasePath("cyberlab.db").parentFile
        if (dbDir != null) collect(dbDir, "databases/", found)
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
            val dir = File(context.filesDir, "exports").apply { mkdirs() }
            val file = File(dir, "activity-report.txt")
            file.writeText(buildActivityReport(activity, System.currentTimeMillis()))
            exportResult = "Report written: exports/activity-report.txt (${activity.size} entries)."
        } catch (e: Exception) {
            exportResult = "Export failed: ${e.message ?: "unknown error"}"
        }
        refresh()
    }
}
