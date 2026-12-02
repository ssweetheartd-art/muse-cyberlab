package com.musecyberlab.core.data

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.musecyberlab.db.CyberLabDatabase
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Desktop driver factory: a SQLite file under the user's home directory
 * (~/.musecyberlab/cyberlab.db). The schema is created on first run —
 * detected by checking sqlite_master rather than assuming.
 */
class DesktopDriverFactory : DatabaseDriverFactory {
    override fun createDriver(): SqlDriver {
        val dir = File(System.getProperty("user.home"), ".musecyberlab").apply { mkdirs() }
        val file = File(dir, "cyberlab.db")
        val driver = JdbcSqliteDriver("jdbc:sqlite:${file.absolutePath}")
        val hasTable = driver.executeQuery(
            null,
            "SELECT COUNT(*) FROM sqlite_master WHERE type = 'table' AND name = 'activity'",
            { cursor ->
                val count = if (cursor.next().value) cursor.getLong(0) ?: 0L else 0L
                QueryResult.Value(count)
            },
            0
        ).value > 0
        if (!hasTable) {
            CyberLabDatabase.Schema.create(driver)
        }
        return driver
    }
}

actual fun formatTimestamp(timestampMillis: Long): String =
    SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(Date(timestampMillis))
