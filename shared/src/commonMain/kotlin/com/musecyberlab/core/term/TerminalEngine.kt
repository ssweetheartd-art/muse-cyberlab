package com.musecyberlab.core.term

import com.musecyberlab.core.AppInfo
import com.musecyberlab.core.data.formatTimestamp
import com.musecyberlab.core.model.ActivityEntry
import com.musecyberlab.core.model.CapabilityReport
import com.musecyberlab.core.model.LabModules

/** Everything the terminal is allowed to see: this app's own data, nothing else. */
data class TerminalContext(
    val reports: List<CapabilityReport>,
    val activity: List<ActivityEntry>,
    val deviceInfo: List<Pair<String, String>>
)

/**
 * A safe command interpreter over the app's own data.
 *
 * This is deliberately NOT a shell: it recognises a small fixed command
 * set, reads only the capability reports, the activity log and the
 * platform-supplied device facts, and cannot execute anything.
 */
object TerminalEngine {

    val COMMANDS: List<Pair<String, String>> = listOf(
        "help" to "show this list",
        "capabilities" to "the live hardware capability report",
        "modules" to "the eleven lab modules",
        "activity [n]" to "the last n activity entries (default 5)",
        "device" to "facts about this device, as reported by the platform",
        "about" to "what this app is",
        "clear" to "clear the terminal output"
    )

    fun isClearCommand(input: String): Boolean = input.trim().lowercase() == "clear"

    fun execute(input: String, context: TerminalContext): List<String> {
        val parts = input.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (parts.isEmpty()) return emptyList()
        val command = parts[0].lowercase()
        val args = parts.drop(1)
        return when (command) {
            "help" -> COMMANDS.map { "${it.first} — ${it.second}" } +
                "Commands only read this app's own data. This is not a device shell."
            "capabilities", "caps" ->
                if (context.reports.isEmpty()) listOf("No capability report available.")
                else context.reports.map { report ->
                    "${report.kind.name} — ${report.state.name}${if (report.detail.isNotEmpty()) " — ${report.detail}" else ""}"
                }
            "modules" -> LabModules.ALL.map { "${it.number}. ${it.title} — ${it.summary}" }
            "activity" -> {
                val count = args.firstOrNull()?.toIntOrNull()?.coerceIn(1, 50) ?: 5
                val recent = context.activity.take(count)
                if (recent.isEmpty()) listOf("The activity log is empty.")
                else recent.map { entry ->
                    "[${formatTimestamp(entry.timestampMillis)}] ${if (entry.simulated) "SIMULATED" else "REAL"} · ${entry.title}"
                }
            }
            "device" ->
                if (context.deviceInfo.isEmpty()) listOf("No device information was supplied by this platform build.")
                else context.deviceInfo.map { "${it.first}: ${it.second}" }
            "about" -> listOf(
                "${AppInfo.NAME} — ${AppInfo.TAGLINE}",
                "A cybersecurity education and device-diagnostics toolkit.",
                "Real where the hardware allows it, simulated only where labelled, unavailable rather than faked."
            )
            else -> listOf("Unknown command '$command' — type 'help'.")
        }
    }
}
