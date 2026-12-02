package com.musecyberlab.desktop

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.musecyberlab.core.AppInfo
import com.musecyberlab.core.ui.CyberLabHome

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "${AppInfo.NAME} — ${AppInfo.TAGLINE}") {
        CyberLabHome()
    }
}
