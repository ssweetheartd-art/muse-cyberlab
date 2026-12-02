package com.musecyberlab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.musecyberlab.core.ui.CyberLabApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val reports = AndroidCapabilityProbe(applicationContext).probe()
        setContent {
            CyberLabApp(reports)
        }
    }
}
