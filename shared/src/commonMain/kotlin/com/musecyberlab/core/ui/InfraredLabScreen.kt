package com.musecyberlab.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.musecyberlab.core.ir.IrSendResult
import com.musecyberlab.core.ir.encodeFrame
import com.musecyberlab.core.ir.hex2
import com.musecyberlab.core.model.CapabilityKind
import com.musecyberlab.core.model.CapabilityReport
import com.musecyberlab.core.model.LabModule

/**
 * Infrared Lab — real protocol encoding, real transmission when the
 * phone has an emitter, honest simulation when it does not. The frame
 * summary always shows the exact pattern that would be sent.
 */
@Composable
fun InfraredLabScreen(
    module: LabModule,
    reports: List<CapabilityReport>,
    hasEmitter: Boolean,
    carrierNote: String,
    lastResult: IrSendResult?,
    onTransmit: (protocol: String, address: Int, command: Int) -> Unit,
    onBack: () -> Unit
) {
    val irReport = reports.firstOrNull { it.kind == CapabilityKind.INFRARED }
    var protocol by remember { mutableStateOf("NEC") }
    var address by remember { mutableIntStateOf(0x00) }
    var command by remember { mutableIntStateOf(0x12) }
    val frame = encodeFrame(protocol, address, command)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberLabColors.Background)
            .verticalScroll(rememberScrollState())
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

        if (irReport != null) {
            Spacer(Modifier.height(14.dp))
            StateChip(irReport.state)
            if (irReport.detail.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(irReport.detail, style = MaterialTheme.typography.bodyMedium, color = CyberLabColors.TextMuted)
            }
        }
        Spacer(Modifier.height(20.dp))

        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (hasEmitter) CyberLabColors.Panel else CyberLabColors.Panel
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    if (hasEmitter) "IR emitter detected — transmissions are REAL" else "No IR emitter — simulation mode",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (hasEmitter) CyberLabColors.Teal else CyberLabColors.Orange
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    if (hasEmitter) {
                        "Point the top of the phone at your own device and transmit. " + carrierNote
                    } else {
                        "This phone cannot send infrared. You can still build frames and see exactly what a remote would send — the lab will never pretend a transmission happened."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = CyberLabColors.TextMuted
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        Text("PROTOCOL", style = MaterialTheme.typography.labelLarge, color = CyberLabColors.TextPrimary)
        Spacer(Modifier.height(8.dp))
        Row {
            listOf("NEC", "Samsung", "RC5").forEach { name ->
                Button(
                    onClick = { protocol = name },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (protocol == name) CyberLabColors.ElectricBlue else CyberLabColors.Panel
                    )
                ) {
                    Text(name, color = if (protocol == name) CyberLabColors.Background else CyberLabColors.TextPrimary)
                }
                Spacer(Modifier.width(8.dp))
            }
        }
        Text(
            when (protocol) {
                "Samsung" -> "Samsung TVs and AV gear: 4.5 ms header, address sent twice, 38 kHz carrier."
                "RC5" -> "Philips RC5: Manchester-coded bits at 36 kHz — fixed 14-bit frames, MSB first."
                else -> "The most common remote protocol: 9 ms header, address + inverse, command + inverse, 38 kHz."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = CyberLabColors.TextMuted,
            modifier = Modifier.padding(top = 8.dp)
        )

        Spacer(Modifier.height(16.dp))
        StepperRow("Address", "0x${hex2(address)}", { address = (address + 1) and 0xFF }, { address = (address - 1) and 0xFF })
        StepperRow("Command", "0x${hex2(command)}", { command = (command + 1) and 0xFF }, { command = (command - 1) and 0xFF })

        Spacer(Modifier.height(16.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = CyberLabColors.Panel),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Frame to send", style = MaterialTheme.typography.titleMedium, color = CyberLabColors.Teal)
                Spacer(Modifier.height(6.dp))
                Text(frame.description, style = MaterialTheme.typography.bodyLarge, color = CyberLabColors.TextPrimary)
                Text(
                    "Carrier ${frame.carrierHz} Hz · ${frame.pattern.size} mark/space durations · total ${"%.1f".format(frame.totalMillis)} ms",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CyberLabColors.TextMuted
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { onTransmit(protocol, address, command) },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (hasEmitter) CyberLabColors.ElectricBlue else CyberLabColors.Orange
            )
        ) {
            Text(
                if (hasEmitter) "Transmit frame" else "Simulate frame",
                color = CyberLabColors.Background
            )
        }

        val result = lastResult
        if (result != null) {
            Spacer(Modifier.height(14.dp))
            val (title, body) = when (result) {
                is IrSendResult.Transmitted -> "Transmitted" to "${result.frameDescription} — sent through the IR emitter."
                is IrSendResult.Simulated -> "Simulated only" to "${result.frameDescription} — encoded and shown, but NOT transmitted (no emitter)."
                is IrSendResult.Failed -> "Transmission failed" to "${result.frameDescription} — ${result.message}"
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberLabColors.Panel),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = CyberLabColors.TextPrimary)
                    Spacer(Modifier.height(4.dp))
                    Text(body, style = MaterialTheme.typography.bodyMedium, color = CyberLabColors.TextMuted)
                }
            }
        }
    }
}

@Composable
private fun StepperRow(label: String, value: String, onPlus: () -> Unit, onMinus: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = CyberLabColors.TextPrimary, modifier = Modifier.width(90.dp))
        Button(onClick = onMinus, colors = ButtonDefaults.buttonColors(containerColor = CyberLabColors.Panel)) {
            Text("−", color = CyberLabColors.TextPrimary)
        }
        Text(
            value,
            style = MaterialTheme.typography.titleMedium,
            color = CyberLabColors.Teal,
            modifier = Modifier.padding(horizontal = 14.dp)
        )
        Button(onClick = onPlus, colors = ButtonDefaults.buttonColors(containerColor = CyberLabColors.Panel)) {
            Text("+", color = CyberLabColors.TextPrimary)
        }
    }
}
