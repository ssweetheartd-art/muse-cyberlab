package com.musecyberlab.core.data

import app.cash.sqldelight.db.SqlDriver
import com.musecyberlab.core.model.ActivityEntry
import com.musecyberlab.db.Activity
import com.musecyberlab.db.CyberLabDatabase

/** Supplies the platform SQLite driver (Android / JDBC desktop). */
interface DatabaseDriverFactory {
    fun createDriver(): SqlDriver
}

fun createDatabase(factory: DatabaseDriverFactory): CyberLabDatabase =
    CyberLabDatabase(factory.createDriver())

/**
 * The app-wide activity log, backed by SQLite via SQLDelight.
 * Every lab records through here; the Activity screen reads from here.
 * The database assigns ids — an entry's own id field is ignored on record.
 */
class ActivityRepository(private val database: CyberLabDatabase) {

    private val queries get() = database.activityQueries

    fun record(entry: ActivityEntry) {
        queries.insert(
            timestampMillis = entry.timestampMillis,
            moduleId = entry.moduleId,
            title = entry.title,
            detail = entry.detail,
            simulated = if (entry.simulated) 1L else 0L
        )
    }

    fun all(): List<ActivityEntry> = queries.selectAll().executeAsList().map { it.toEntry() }

    fun byModule(moduleId: String): List<ActivityEntry> =
        queries.selectByModule(moduleId).executeAsList().map { it.toEntry() }

    fun count(): Long = queries.countAll().executeAsOne()

    fun clear() {
        queries.deleteAll()
    }

    private fun Activity.toEntry(): ActivityEntry = ActivityEntry(
        id = id,
        timestampMillis = timestampMillis,
        moduleId = moduleId,
        title = title,
        detail = detail,
        simulated = simulated != 0L
    )
}
