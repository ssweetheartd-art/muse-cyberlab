package com.musecyberlab.core.data

import com.musecyberlab.core.model.ActivityEntry

/** In-memory filtering for the Activity screen. Pure — unit-tested. */
fun filterEntries(entries: List<ActivityEntry>, moduleId: String?): List<ActivityEntry> =
    if (moduleId == null) entries else entries.filter { it.moduleId == moduleId }

/** Module ids present in [entries], in the order they first appear. */
fun modulesPresent(entries: List<ActivityEntry>): List<String> =
    entries.map { it.moduleId }.distinct()
