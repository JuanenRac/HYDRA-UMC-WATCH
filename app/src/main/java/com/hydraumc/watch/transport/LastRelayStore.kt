// =============================================================================
// HYDRA-UMC-WATCH - app/src/main/java/com/hydraumc/watch/transport/LastRelayStore.kt
// Copyright (C) 2026 JuanenRac (Electro Hobby 3D) <electrohobby3d@gmail.com>
// GPL-3.0 - see LICENSE
// =============================================================================
package com.hydraumc.watch.transport

import com.hydraumc.watch.protocol.SyncMessage
import com.hydraumc.watch.protocol.parseSyncMessage

/** The little storage the last message lives in (the preferences of the app on the watch, a map in the tests). */
interface KeyValueStore {
    fun getString(key: String): String?
    fun getLong(key: String): Long?
    fun put(key: String, text: String, number: Long)
    fun remove(key: String)
}

/**
 * Keeps the last system status and, apart from it, the last assistant reply that reached the watch, each with the instant it
 * arrived, so a screen that is created later (the wrist was lowered and the activity destroyed), a tile or a complication can
 * show them: an answer of the assistant never wipes the state of the plant or its alarm. What is read back carries its original
 * time: it is shown as the last known state and marked outdated by the same rule as a live one, never as if it had just
 * arrived. A message older than [maxAgeMs] is dropped instead. Pure Kotlin, so it is checked on a plain JVM.
 */
class LastRelayStore(
    private val store: KeyValueStore,
    private val maxAgeMs: Long = 24 * 60 * 60_000L,
    private val now: () -> Long = System::currentTimeMillis,
) {
    init {
        require(maxAgeMs > 0) { "maxAgeMs must be positive" }
    }

    /** Remembers [raw] when it is a reply or a status; any other message is not kept. Returns whether it was kept. */
    fun save(raw: String): Boolean {
        val key = when (runCatching { parseSyncMessage(raw) }.getOrNull()) {
            is SyncMessage.SystemStatus -> KEY_STATUS
            is SyncMessage.AssistantReply -> KEY_REPLY
            else -> return false
        }
        // the one-use confirmation token is never written to storage
        store.put(key, WatchRelayRouting.withoutConfirmationToken(raw), now())
        return true
    }

    /** The last system status kept and when it arrived, or null. */
    fun loadStatus(): Pair<SyncMessage, Long>? = read(KEY_STATUS)

    /** The last assistant reply kept and when it arrived, or null. */
    fun loadReply(): Pair<SyncMessage, Long>? = read(KEY_REPLY)

    /** The newest of the two, or null when there is none. */
    fun load(): Pair<SyncMessage, Long>? = listOfNotNull(loadStatus(), loadReply()).maxByOrNull { it.second }

    private fun read(key: String): Pair<SyncMessage, Long>? {
        val raw = store.getString(key) ?: return null
        val at = store.getLong(key) ?: return null
        if (now() - at >= maxAgeMs || at > now()) {
            store.remove(key)
            return null
        }
        val message = runCatching { parseSyncMessage(raw) }.getOrNull()
        if (message == null) {
            store.remove(key)
            return null
        }
        return message to at
    }

    fun clear() {
        store.remove(KEY_STATUS)
        store.remove(KEY_REPLY)
    }

    private companion object {
        const val KEY_STATUS = "last_system_status"
        const val KEY_REPLY = "last_assistant_reply"
    }
}
