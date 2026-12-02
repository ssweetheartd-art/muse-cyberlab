package com.musecyberlab.core.nav

import com.musecyberlab.core.model.LabModules

/** A screen the app can show. Pure state — no UI toolkit involved. */
sealed interface Destination {
    data object Dashboard : Destination
    data class Module(val moduleId: String) : Destination
}

/**
 * Navigation state machine shared by Android and Desktop.
 *
 * Kept free of Compose so the navigation rules (what can open, what back
 * does) are unit-testable in plain Kotlin and identical on every platform.
 */
class Navigator {

    var current: Destination = Destination.Dashboard
        private set

    private val backStack = mutableListOf<Destination>()

    val canGoBack: Boolean
        get() = backStack.isNotEmpty()

    /** Open a module by registry id. Unknown ids are rejected. */
    fun openModule(moduleId: String): Boolean {
        if (LabModules.byId(moduleId) == null) return false
        val target = Destination.Module(moduleId)
        if (current == target) return true
        backStack.add(current)
        current = target
        return true
    }

    /** Go back one step. Returns false when already at the root. */
    fun back(): Boolean {
        if (backStack.isEmpty()) return false
        current = backStack.removeAt(backStack.lastIndex)
        return true
    }

    /** Jump straight to the dashboard, clearing history. */
    fun home() {
        backStack.clear()
        current = Destination.Dashboard
    }
}
