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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.musecyberlab.core.model.LabModule
import com.musecyberlab.core.term.TerminalContext
import com.musecyberlab.core.term.TerminalEngine

/**
 * Terminal — a safe command interpreter over the app's own data.
 * It is not a shell and cannot execute anything; the banner says so.
 */
@Composable
fun TerminalScreen(
    module: LabModule,
    context: TerminalContext,
    onBack: () -> Unit
) {
    val lines = remember {
        mutableStateListOf(
            "MUSE CyberLab terminal — safe local diagnostics.",
            "This is not a device shell: commands only read this app's own data.",
            "Type 'help' for the command list."
        )
    }
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    LaunchedEffect(lines.size) {
        if (lines.isNotEmpty()) listState.animateScrollToItem(lines.size - 1)
    }

    fun run() {
        val command = input.trim()
        if (command.isEmpty()) return
        input = ""
        if (TerminalEngine.isClearCommand(command)) {
            lines.clear()
            return
        }
        lines.add("> $command")
        lines.addAll(TerminalEngine.execute(command, context))
    }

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
        Spacer(Modifier.height(12.dp))
        LazyColumn(state = listState, modifier = Modifier.weight(1f).fillMaxWidth()) {
            items(lines) { line ->
                Text(
                    line,
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    color = if (line.startsWith(">")) CyberLabColors.Teal else CyberLabColors.TextPrimary
                )
                Spacer(Modifier.height(2.dp))
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("Command") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = { run() },
                colors = ButtonDefaults.buttonColors(containerColor = CyberLabColors.ElectricBlue)
            ) { Text("Run", color = CyberLabColors.Background) }
        }
    }
}
