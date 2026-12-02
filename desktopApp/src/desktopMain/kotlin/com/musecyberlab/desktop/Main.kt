package com.musecyberlab.desktop

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.musecyberlab.core.AppInfo
import com.musecyberlab.core.data.ActivityRepository
import com.musecyberlab.core.data.DesktopDriverFactory
import com.musecyberlab.core.data.createDatabase
import com.musecyberlab.core.model.ActivityEntry
import com.musecyberlab.core.ui.CyberLabApp

fun main() {
    val repository = ActivityRepository(createDatabase(DesktopDriverFactory()))
    val fileController = DesktopFileController()
    val entries = mutableStateListOf<ActivityEntry>().apply { addAll(repository.all()) }
    application {
        Window(onCloseRequest = ::exitApplication, title = "${AppInfo.NAME} — ${AppInfo.TAGLINE}") {
            CyberLabApp(
                reports = DesktopCapabilityProbe().probe(),
                activityEntries = entries,
                onClearActivity = {
                    repository.clear()
                    entries.clear()
                },
                onRfidUidAnalysed = { analysis ->
                    repository.record(analysis.toActivityEntry(0L, System.currentTimeMillis()))
                    entries.clear()
                    entries.addAll(repository.all())
                },
                deviceInfo = listOf(
                    "Operating system" to System.getProperty("os.name"),
                    "OS version" to System.getProperty("os.version"),
                    "Architecture" to System.getProperty("os.arch"),
                    "Java version" to System.getProperty("java.version")
                ),
                appFiles = fileController.entries,
                filesStorageNote = fileController.storageNote,
                exportResult = fileController.exportResult,
                onFilesRefresh = { fileController.refresh() },
                onExportActivity = { fileController.exportReport(repository.all()) }
            )
        }
    }
}
