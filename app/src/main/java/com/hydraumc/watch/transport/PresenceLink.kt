// =============================================================================
// HYDRA-UMC-WATCH - app/src/main/java/com/hydraumc/watch/transport/PresenceLink.kt
// Copyright (C) 2026 JuanenRac (Electro Hobby 3D) <electrohobby3d@gmail.com>
// GPL-3.0 - see LICENSE
// =============================================================================
package com.hydraumc.watch.transport

/** What the watch knows about the plant receiving the presence. */
enum class PresenceLinkState {
    /** Just switched on: no answer yet, and it is too early to call that a failure. */
    WAITING,

    /** The server took a heartbeat recently. */
    CONFIRMED,

    /** No recent answer: the plant may not know that the operator is in the cell. */
    UNCONFIRMED,

    /** The server or the phone answered that it does not register the presence. */
    REFUSED,
}

/**
 * Whether the plant knows that the operator is in the cell, from the answers the phone brings back. Only a recent `confirmed`
 * makes it CONFIRMED; silence is never taken for a yes. Pure Kotlin, the caller supplies the clock.
 */
class PresenceLink {
    private var startedAtMs = 0L
    private var freshMs = MIN_FRESH_MS
    private var answeredAtMs: Long? = null
    private var refused = false

    /** The presence starts with heartbeats every [intervalMs]: what an earlier run was told no longer counts. */
    @Synchronized
    fun start(nowMs: Long, intervalMs: Long) {
        startedAtMs = nowMs
        freshMs = maxOf(intervalMs * 3, MIN_FRESH_MS)
        answeredAtMs = null
        refused = false
    }

    @Synchronized
    fun onStatus(confirmed: Boolean, nowMs: Long) {
        answeredAtMs = nowMs
        refused = !confirmed
    }

    @Synchronized
    fun state(nowMs: Long): PresenceLinkState {
        val answered = answeredAtMs
        if (answered != null && nowMs - answered < freshMs) return if (refused) PresenceLinkState.REFUSED else PresenceLinkState.CONFIRMED
        return if (answered == null && nowMs - startedAtMs < freshMs) PresenceLinkState.WAITING else PresenceLinkState.UNCONFIRMED
    }

    companion object {
        /** An answer is good for this long at least. */
        const val MIN_FRESH_MS = 15_000L
    }
}

/** The one link the service, the listener and the screen share. */
object PresenceLinkHolder {
    val link = PresenceLink()
}
