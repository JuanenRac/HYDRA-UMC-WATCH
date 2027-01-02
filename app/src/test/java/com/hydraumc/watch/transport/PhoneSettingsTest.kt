// =============================================================================
// HYDRA-UMC-WATCH - app/src/test/java/com/hydraumc/watch/transport/PhoneSettingsTest.kt
// Copyright (C) 2026 JuanenRac (Electro Hobby 3D) <electrohobby3d@gmail.com>
// GPL-3.0 - see LICENSE
// =============================================================================
package com.hydraumc.watch.transport

import com.hydraumc.watch.WatchConfig
import com.hydraumc.watch.protocol.SyncMessage
import com.hydraumc.watch.protocol.toJson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PhoneSettingsTest {
    private class Memory : KeyValueStore {
        private val texts = HashMap<String, String>()
        private val numbers = HashMap<String, Long>()
        override fun getString(key: String): String? = texts[key]
        override fun getLong(key: String): Long? = numbers[key]
        override fun put(key: String, text: String, number: Long) {
            texts[key] = text
            numbers[key] = number
        }
        override fun remove(key: String) {
            texts.remove(key)
            numbers.remove(key)
        }
    }

    private val sent = SyncMessage.WatchSettings(protocolVersion = 1, alerts = false, presence = true, confirm = true, tile = false)

    @Test
    fun whatThePhoneSentIsPutOverTheFile() {
        val store = PhoneSettingsStore(Memory())
        assertEquals(WatchConfig(), store.applyTo(WatchConfig()))
        store.save(sent)
        val config = store.applyTo(WatchConfig())
        assertFalse(config.alertsEnabled)
        assertTrue(config.presenceEnabled)
        assertTrue(config.confirmEnabled)
        assertFalse(config.tileEnabled)
    }

    @Test
    fun aFileThatRefusesThePhoneKeepsItsOwnWord() {
        val store = PhoneSettingsStore(Memory())
        store.save(sent)
        val file = WatchConfig.parse("settings.accept_from_phone = false")
        assertEquals(file, store.applyTo(file))
    }

    @Test
    fun theSettingsAreTakenOnTheirOwnPathOnly() {
        val raw = sent.toJson().encodeToByteArray()
        assertEquals(sent.toJson(), WatchRelayRouting.decide(WatchRelayPaths.WATCH_SETTINGS, raw))
        assertNull(WatchRelayRouting.decide(WatchRelayPaths.SYSTEM_STATUS, raw))
    }

    @Test
    fun anythingThePhoneSaysCountsAsBeingThere() {
        var now = 1_000L
        val cache = LastKnownStateCache(staleAfterMs = 5_000) { now }
        assertFalse(CriticalActionGate.isAvailable(cache))
        cache.heard()
        assertTrue(CriticalActionGate.isAvailable(cache))
        now += 5_000
        assertEquals(ActionAvailability.COMPANION_HEARTBEAT_STALE, CriticalActionGate.availability(cache))
    }
}
