package com.musecyberlab.core.data

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.musecyberlab.db.CyberLabDatabase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Android driver factory: a real on-device SQLite file. */
class AndroidDriverFactory(private val context: Context) : DatabaseDriverFactory {
    override fun createDriver(): SqlDriver =
        AndroidSqliteDriver(CyberLabDatabase.Schema, context, "cyberlab.db")
}

actual fun formatTimestamp(timestampMillis: Long): String =
    SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(Date(timestampMillis))
