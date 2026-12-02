package com.musecyberlab.core

import com.musecyberlab.core.data.filterEntries
import com.musecyberlab.core.data.modulesPresent
import com.musecyberlab.core.model.ActivityEntry
import kotlin.test.Test
import kotlin.test.assertEquals

class ActivityFilterTest {

    private val entries = listOf(
        ActivityEntry(1, 3000L, "nfc", "scan", "", simulated = false),
        ActivityEntry(2, 2000L, "infrared", "sim", "", simulated = true),
        ActivityEntry(3, 1000L, "nfc", "scan 2", "", simulated = false)
    )

    @Test
    fun filterByModuleOrAll() {
        assertEquals(3, filterEntries(entries, null).size)
        assertEquals(2, filterEntries(entries, "nfc").size)
        assertEquals(0, filterEntries(entries, "usb").size)
        assertEquals(listOf(1L, 3L), filterEntries(entries, "nfc").map { it.id })
    }

    @Test
    fun modulesPresentKeepsFirstSeenOrder() {
        assertEquals(listOf("nfc", "infrared"), modulesPresent(entries))
        assertEquals(emptyList(), modulesPresent(emptyList()))
    }
}
