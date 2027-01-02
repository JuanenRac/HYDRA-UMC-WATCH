// =============================================================================
// HYDRA-UMC-WATCH - app/src/main/java/com/hydraumc/watch/transport/PhoneSettingsStore.kt
// Copyright (C) 2026 JuanenRac (Electro Hobby 3D) <electrohobby3d@gmail.com>
// GPL-3.0 - see LICENSE
// =============================================================================
package com.hydraumc.watch.transport

import com.hydraumc.watch.WatchConfig
import com.hydraumc.watch.protocol.SyncMessage
import com.hydraumc.watch.protocol.parseSyncMessage
import com.hydraumc.watch.protocol.toJson

/** The switches the phone sent, kept as the message that carried them. */
class PhoneSettingsStore(private val store: KeyValueStore) {
    fun save(settings: SyncMessage.WatchSettings) {
        store.put(KEY, settings.toJson(), 0L)
    }

    /** The settings of the file with what the phone sent put over them; the file alone when it refuses the phone or nothing valid is kept. */
    fun applyTo(config: WatchConfig): WatchConfig {
        if (!config.acceptPhoneSettings) return config
        val raw = store.getString(KEY) ?: return config
        val kept = runCatching { parseSyncMessage(raw) }.getOrNull() as? SyncMessage.WatchSettings ?: return config
        return config.copy(alertsEnabled = kept.alerts, presenceEnabled = kept.presence, confirmEnabled = kept.confirm, tileEnabled = kept.tile)
    }

    companion object {
        const val STORE_NAME = "phone_settings"
        private const val KEY = "switches"
    }
}
