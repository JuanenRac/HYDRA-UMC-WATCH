// =============================================================================
// HYDRA-UMC-WATCH - app/src/test/java/com/hydraumc/watch/transport/SafetyLimitsWatchTest.kt
// Copyright (C) 2026 JuanenRac (Electro Hobby 3D) <electrohobby3d@gmail.com>
// GPL-3.0-or-later - see LICENSE
// =============================================================================
package com.hydraumc.watch.transport

import com.hydraumc.watch.protocol.SyncMessage
import com.hydraumc.watch.protocol.SyncMessageParseException
import com.hydraumc.watch.protocol.parseSyncMessage
import com.hydraumc.watch.protocol.toJson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/** The four safety limits on the wrist: the messages, the routing of the answer and the two taps that change one. */
class SafetyLimitsWatchTest {
    private val status = SyncMessage.SafetyLimitsStatus(
        protocolVersion = 1,
        armRequired = true,
        requireControllerId = false,
        motionEnabled = false,
        motionMaxPreset = "slow",
        auditSeconds = 10,
    )

    private fun refused(raw: String): Boolean = try {
        parseSyncMessage(raw)
        false
    } catch (_: SyncMessageParseException) {
        true
    }

    @Test
    fun `a status of the safety limits is written and read back`() {
        assertEquals(status, parseSyncMessage(status.toJson()))
        val withOutcome = status.copy(outcome = "needs_phone")
        assertEquals(withOutcome, parseSyncMessage(withOutcome.toJson()))
    }

    @Test
    fun `a status that is not what the contract says is refused`() {
        assertTrue(refused(status.copy(protocolVersion = 2).toJson()))
        assertTrue(refused(status.copy(motionMaxPreset = "turbo").toJson()))
        assertTrue(refused(status.copy(auditSeconds = 3601).toJson()))
        assertTrue(refused(status.copy(auditSeconds = -1).toJson()))
        assertTrue(refused(status.copy(outcome = "done").toJson()))
        assertTrue(refused("""{"type":"safety_limits_status","protocolVersion":1,"armRequired":"yes","requireControllerId":false,"motionEnabled":false,"motionMaxPreset":"slow","auditSeconds":1}"""))
        assertTrue(refused("""{"type":"safety_limits_status","protocolVersion":1}"""))
    }

    @Test
    fun `a change names one of the four limits with a value that belongs to it`() {
        val ok = SyncMessage.SafetyLimitsChange(1, "watch-safety-1", "armRequired", "true")
        assertEquals(ok, parseSyncMessage(ok.toJson()))
        val preset = SyncMessage.SafetyLimitsChange(1, "a", "motionMaxPreset", "medium")
        assertEquals(preset, parseSyncMessage(preset.toJson()))
        assertTrue(refused(ok.copy(field = "jogMaxAmount").toJson()))
        assertTrue(refused(ok.copy(value = "maybe").toJson()))
        assertTrue(refused(preset.copy(value = "turbo").toJson()))
        assertTrue(refused(preset.copy(value = "true").toJson()))
        assertTrue(refused(ok.copy(requestId = "a b").toJson()))
        assertTrue(refused(ok.copy(protocolVersion = 2).toJson()))
    }

    @Test
    fun `the answer is forwarded only on its own path`() {
        val raw = status.toJson().encodeToByteArray()
        assertEquals(status.toJson(), WatchRelayRouting.decide(WatchRelayPaths.SAFETY_LIMITS, raw))
        assertNull(WatchRelayRouting.decide(WatchRelayPaths.SERVER_SECURITY, raw))
        assertNull(WatchRelayRouting.decide(WatchRelayPaths.SYSTEM_STATUS, raw))
        // a change travels from the watch to the phone: it is never accepted as a message for the screen
        val change = SyncMessage.SafetyLimitsChange(1, "a", "armRequired", "true").toJson().encodeToByteArray()
        assertNull(WatchRelayRouting.decide(WatchRelayPaths.SAFETY_LIMITS, change))
    }

    @Test
    fun `the next value of a limit flips a flag and steps the preset towards the safer one`() {
        val gate = SafetyChangeConfirmation()
        assertEquals("false", gate.nextValue("armRequired", status))
        assertEquals("true", gate.nextValue("requireControllerId", status))
        assertEquals("true", gate.nextValue("motionEnabled", status))
        assertEquals("slow", gate.nextValue("motionMaxPreset", status))
        assertEquals("slow", gate.nextValue("motionMaxPreset", status.copy(motionMaxPreset = "medium")))
        assertEquals("medium", gate.nextValue("motionMaxPreset", status.copy(motionMaxPreset = "fast")))
    }

    @Test
    fun `two taps on the same limit send the change once and a stray tap sends nothing`() {
        val gate = SafetyChangeConfirmation(secondTapWindowMs = 6_000L, minGapMs = 500L)
        assertTrue(gate.tap("armRequired", status, 1_000L, companionAvailable = true) is SafetyTapResult.FirstTap)
        assertEquals("armRequired", gate.armed(1_100L))
        assertTrue(gate.tap("armRequired", status, 1_200L, companionAvailable = true) is SafetyTapResult.TooFast)
        val confirmed = gate.tap("armRequired", status, 2_000L, companionAvailable = true) as SafetyTapResult.Confirmed
        assertEquals("armRequired", confirmed.change.field)
        assertEquals("false", confirmed.change.value)
        assertNull(gate.armed(2_100L))
        // the release is used up: the next tap starts again
        assertTrue(gate.tap("armRequired", status, 2_200L, companionAvailable = true) is SafetyTapResult.FirstTap)
    }

    @Test
    fun `a tap on another limit, or after the window, starts again`() {
        val gate = SafetyChangeConfirmation(secondTapWindowMs = 6_000L, minGapMs = 500L)
        gate.tap("armRequired", status, 1_000L, companionAvailable = true)
        assertTrue(gate.tap("motionEnabled", status, 2_000L, companionAvailable = true) is SafetyTapResult.FirstTap)
        assertTrue(gate.tap("motionEnabled", status, 9_000L, companionAvailable = true) is SafetyTapResult.FirstTap)
        assertNull(gate.armed(20_000L))
    }

    @Test
    fun `without the phone companion nothing is armed or sent`() {
        val gate = SafetyChangeConfirmation()
        assertTrue(gate.tap("armRequired", status, 1_000L, companionAvailable = false) is SafetyTapResult.CompanionMissing)
        assertNull(gate.armed(1_001L))
    }

    @Test
    fun `a value that changed between the taps does not confirm the old one`() {
        val gate = SafetyChangeConfirmation()
        gate.tap("armRequired", status, 1_000L, companionAvailable = true)
        // the phone answered in between and the limit is now off: the next value is on, so the tap arms again instead of sending
        val result = gate.tap("armRequired", status.copy(armRequired = false), 2_000L, companionAvailable = true)
        if (result !is SafetyTapResult.FirstTap) fail("expected a first tap, got $result")
    }
}
