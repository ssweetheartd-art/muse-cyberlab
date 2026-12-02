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
                }
            )
        }
    }
}
