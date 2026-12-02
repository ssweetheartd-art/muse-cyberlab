package com.musecyberlab.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.musecyberlab.core.model.CapabilityReport
import com.musecyberlab.core.model.LabModule
import com.musecyberlab.core.model.ModuleKind
import com.musecyberlab.core.model.ModuleStatus

/**
 * A module's home screen. Until a lab is actually built, this screen says so
 * plainly and shows the module's live hardware state — no fake tools, no
 * pretend functionality.
 */
@Composable
fun ModuleScreen(module: LabModule, reports: List<CapabilityReport>, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberLabColors.Background)
            .padding(20.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("← Dashboard", color = CyberLabColors.ElectricBlue)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "${module.number}. ${module.title}",
            style = MaterialTheme.typography.headlineSmall,
            color = CyberLabColors.TextPrimary
        )
        Spacer(Modifier.height(6.dp))
        Text(module.summary, style = MaterialTheme.typography.bodyLarge, color = CyberLabColors.TextMuted)

        val state = ModuleStatus.stateFor(module, reports)
        if (state != null) {
            Spacer(Modifier.height(14.dp))
            StateChip(state)
        }

        val report = ModuleStatus.reportFor(module, reports)
        if (report != null && report.detail.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Text(report.detail, style = MaterialTheme.typography.bodyMedium, color = CyberLabColors.TextMuted)
        }

        Spacer(Modifier.height(20.dp))
        Text(
            when (ModuleStatus.kindOf(module)) {
                ModuleKind.HARDWARE ->
                    "This laboratory is not built yet. Its screen, tools and live hardware " +
                        "integration arrive in a later milestone — the state above is the " +
                        "real result of this device's capability probe."
                ModuleKind.VIRTUAL ->
                    "This is a virtual laboratory by design: it will teach and simulate " +
                        "without radio hardware. It is not built yet and arrives in a " +
                        "later milestone."
                ModuleKind.SOFTWARE ->
                    "This built-in tool is not built yet. It arrives in a later milestone."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = CyberLabColors.TextPrimary
        )
    }
}
