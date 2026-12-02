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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.musecyberlab.core.gpio.GPIO_LESSONS
import com.musecyberlab.core.gpio.GpioBoardState
import com.musecyberlab.core.gpio.PinLevel
import com.musecyberlab.core.gpio.PinMode
import com.musecyberlab.core.gpio.ledLit
import com.musecyberlab.core.gpio.readLevel
import com.musecyberlab.core.model.LabModule
import kotlinx.coroutines.delay

/**
 * GPIO Lab — a virtual pin board, honestly SIMULATED.
 *
 * The behaviour model is the real one: outputs drive, inputs read an
 * external signal, pull-ups hold undriven inputs HIGH, and a plain
 * undriven input floats. When the ESP32 adapter arrives through the
 * HAL, this screen's model is what the hardware will follow.
 */
@Composable
fun GpioLabScreen(module: LabModule, onBack: () -> Unit) {
    var board by remember { mutableStateOf(GpioBoardState.create(8)) }
    var blinkingPin by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(blinkingPin) {
        val pin = blinkingPin ?: return@LaunchedEffect
        while (true) {
            val current = board.pin(pin)
            board = board.withOutput(pin, if (current.outputLevel == PinLevel.HIGH) PinLevel.LOW else PinLevel.HIGH)
            delay(600)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberLabColors.Background)
            .padding(20.dp)
    ) {
        item {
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
            Spacer(Modifier.height(10.dp))
            Text(
                "SIMULATED — VIRTUAL BOARD",
                style = MaterialTheme.typography.labelLarge,
                color = CyberLabColors.Orange
            )
            Text(
                "No physical pins are attached. This board models real GPIO behaviour so the skills transfer when the ESP32 adapter arrives.",
                style = MaterialTheme.typography.bodyMedium,
                color = CyberLabColors.TextMuted
            )
            Spacer(Modifier.height(20.dp))
        }
        items(board.pins, key = { it.number }) { pin ->
            val level = readLevel(pin)
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberLabColors.Panel),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row {
                        Text(
                            "GPIO ${pin.number}",
                            style = MaterialTheme.typography.titleMedium,
                            color = CyberLabColors.Teal
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            when {
                                ledLit(pin) -> "LED ON"
                                pin.mode == PinMode.OUTPUT -> "LED off"
                                else -> ""
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = if (ledLit(pin)) CyberLabColors.Orange else CyberLabColors.TextMuted
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Reads: " + when (level) {
                            PinLevel.HIGH -> "HIGH"
                            PinLevel.LOW -> "LOW"
                            null -> "FLOATING — nothing is driving this input"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberLabColors.TextPrimary
                    )
                    Spacer(Modifier.height(8.dp))
                    Row {
                        ModeButton("Input", pin.mode == PinMode.INPUT) {
                            board = board.withMode(pin.number, PinMode.INPUT)
                        }
                        Spacer(Modifier.width(6.dp))
                        ModeButton("Pull-up", pin.mode == PinMode.INPUT_PULLUP) {
                            board = board.withMode(pin.number, PinMode.INPUT_PULLUP)
                        }
                        Spacer(Modifier.width(6.dp))
                        ModeButton("Output", pin.mode == PinMode.OUTPUT) {
                            board = board.withMode(pin.number, PinMode.OUTPUT)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    if (pin.mode == PinMode.OUTPUT) {
                        Row {
                            Button(
                                onClick = {
                                    board = board.withOutput(
                                        pin.number,
                                        if (pin.outputLevel == PinLevel.HIGH) PinLevel.LOW else PinLevel.HIGH
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CyberLabColors.ElectricBlue)
                            ) {
                                Text(
                                    if (pin.outputLevel == PinLevel.HIGH) "Drive LOW" else "Drive HIGH",
                                    color = CyberLabColors.Background
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = { blinkingPin = if (blinkingPin == pin.number) null else pin.number },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (blinkingPin == pin.number) CyberLabColors.Orange else CyberLabColors.Panel
                                )
                            ) {
                                Text(
                                    if (blinkingPin == pin.number) "Stop blink" else "Blink",
                                    color = if (blinkingPin == pin.number) CyberLabColors.Background else CyberLabColors.TextPrimary
                                )
                            }
                        }
                    } else {
                        Row {
                            ModeButton("Wire HIGH", pin.inputSignal == PinLevel.HIGH) {
                                board = board.withInputSignal(pin.number, PinLevel.HIGH)
                            }
                            Spacer(Modifier.width(6.dp))
                            ModeButton("Wire LOW", pin.inputSignal == PinLevel.LOW) {
                                board = board.withInputSignal(pin.number, PinLevel.LOW)
                            }
                            Spacer(Modifier.width(6.dp))
                            ModeButton("Disconnect", pin.inputSignal == null) {
                                board = board.withInputSignal(pin.number, null)
                            }
                        }
                        Text(
                            "The wire controls simulate whatever you connect to the pin — a button, a sensor, another chip.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CyberLabColors.TextMuted
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        item {
            Spacer(Modifier.height(10.dp))
            Text("Lessons", style = MaterialTheme.typography.titleLarge, color = CyberLabColors.TextPrimary)
            Spacer(Modifier.height(8.dp))
        }
        items(GPIO_LESSONS) { lesson ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberLabColors.Panel),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(lesson.title, style = MaterialTheme.typography.titleMedium, color = CyberLabColors.Teal)
                    Spacer(Modifier.height(6.dp))
                    Text(lesson.body, style = MaterialTheme.typography.bodyMedium, color = CyberLabColors.TextMuted)
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun ModeButton(label: String, selected: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) CyberLabColors.ElectricBlue else CyberLabColors.Panel
        )
    ) {
        Text(label, color = if (selected) CyberLabColors.Background else CyberLabColors.TextPrimary)
    }
}
