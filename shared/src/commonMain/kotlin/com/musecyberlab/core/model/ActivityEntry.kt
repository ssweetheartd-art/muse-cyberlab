package com.musecyberlab.core.model

/**
 * One entry in the activity history. Stored locally (SQLite) from the
 * storage milestone onward; the model lives in shared code so Android,
 * Windows and exports all agree on the shape.
 */
data class ActivityEntry(
    val id: Long,
    val timestampMillis: Long,
    val moduleId: String,
    val title: String,
    val detail: String = "",
    /** True when the entry came from a simulator, not real hardware. */
    val simulated: Boolean = false
)
