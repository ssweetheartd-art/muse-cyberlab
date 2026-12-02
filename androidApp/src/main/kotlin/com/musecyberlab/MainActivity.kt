package com.musecyberlab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.musecyberlab.core.ui.CyberLabApp

class MainActivity : ComponentActivity() {

    private lateinit var nfcController: AndroidNfcController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val reports = AndroidCapabilityProbe(applicationContext).probe()
        nfcController = AndroidNfcController(this)
        setContent {
            CyberLabApp(
                reports = reports,
                nfcState = nfcController.uiState,
                nfcScans = nfcController.scans
            )
        }
    }

    override fun onResume() {
        super.onResume()
        if (::nfcController.isInitialized) nfcController.start()
    }

    override fun onPause() {
        if (::nfcController.isInitialized) nfcController.stop()
        super.onPause()
    }
}
