// =============================================================================
// HYDRA-UMC-WATCH - app/src/main/java/com/hydraumc/watch/transport/UnseenAlerts.kt
// Copyright (C) 2026 JuanenRac (Electro Hobby 3D) <electrohobby3d@gmail.com>
// GPL-3.0 - see LICENSE
// =============================================================================
package com.hydraumc.watch.transport

import com.hydraumc.watch.haptics.AlertSeverity

/** One alert on the screen. */
data class ShownAlert(val text: String, val severity: AlertSeverity, val receivedAtMs: Long)

/**
 * The short list of alerts on the screen, newest first. A critical one is never pushed out by a less serious one: when the
 * list is full the oldest non-critical alert leaves first. Pure Kotlin.
 */
class UnseenAlerts(private val max: Int = 3) {
    private val items = ArrayList<ShownAlert>()

    fun add(alert: ShownAlert): List<ShownAlert> {
        items.add(0, alert)
        while (items.size > max) {
            val drop = items.indexOfLast { it.severity != AlertSeverity.CRITICAL }
            items.removeAt(if (drop >= 0) drop else items.lastIndex)
        }
        return items.toList()
    }
}
