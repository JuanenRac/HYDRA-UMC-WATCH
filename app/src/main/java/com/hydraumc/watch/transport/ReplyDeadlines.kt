// =============================================================================
// HYDRA-UMC-WATCH - app/src/main/java/com/hydraumc/watch/transport/ReplyDeadlines.kt
// Copyright (C) 2026 JuanenRac (Electro Hobby 3D) <electrohobby3d@gmail.com>
// GPL-3.0 - see LICENSE
// =============================================================================
package com.hydraumc.watch.transport

/** The requests to the phone that still wait for their answer, each with its time limit. Pure Kotlin, the caller supplies the clock. */
class ReplyDeadlines(private val timeoutMs: Long = 15_000L) {
    private val started = HashMap<String, Long>()

    fun begin(key: String, nowMs: Long) {
        started[key] = nowMs
    }

    /** The answer to [key] arrived (or it failed). Returns whether it was being waited on. */
    fun done(key: String): Boolean = started.remove(key) != null

    fun isPending(key: String): Boolean = key in started

    /** The requests whose time ran out; each is reported once. */
    fun expired(nowMs: Long): List<String> {
        val late = started.filterValues { nowMs - it >= timeoutMs }.keys.toList()
        late.forEach { started.remove(it) }
        return late
    }

    companion object {
        const val LIMITS = "limits"
        const val SECURITY = "security"
        const val STATUS = "status"
    }
}
