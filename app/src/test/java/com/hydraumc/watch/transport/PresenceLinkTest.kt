// =============================================================================
// HYDRA-UMC-WATCH - app/src/test/java/com/hydraumc/watch/transport/PresenceLinkTest.kt
// Copyright (C) 2026 JuanenRac (Electro Hobby 3D) <electrohobby3d@gmail.com>
// GPL-3.0 - see LICENSE
// =============================================================================
package com.hydraumc.watch.transport

import com.hydraumc.watch.R
import com.hydraumc.watch.haptics.AlertSeverity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/** What the watch says about the plant, what it keeps on the screen and what it does with an order nobody answered. */
class PresenceLinkTest {
    @Test
    fun `with no answer from the plant the watch never says that the plant knows`() {
        val link = PresenceLink()
        link.start(nowMs = 0L, intervalMs = 5_000L)
        assertEquals(PresenceLinkState.WAITING, link.state(1_000L))
        assertEquals(PresenceLinkState.UNCONFIRMED, link.state(15_000L))
        for (state in PresenceLinkState.entries.filter { it != PresenceLinkState.CONFIRMED }) {
            assertNotEquals(R.string.presence_notification_text, PresenceHeartbeatService.presenceTextRes(state))
        }
    }

    @Test
    fun `a confirmation is good for a while only and a refusal is said`() {
        val link = PresenceLink()
        link.start(0L, 5_000L)
        link.onStatus(confirmed = true, nowMs = 1_000L)
        assertEquals(PresenceLinkState.CONFIRMED, link.state(15_999L))
        assertEquals(PresenceLinkState.UNCONFIRMED, link.state(16_000L))
        link.onStatus(confirmed = false, nowMs = 20_000L)
        assertEquals(PresenceLinkState.REFUSED, link.state(20_001L))
        link.start(30_000L, 5_000L)
        assertEquals(PresenceLinkState.WAITING, link.state(30_001L))
    }

    @Test
    fun `a confirmed order with no answer is unknown and its late answer is shown`() {
        val pending = PendingVoiceRequest(timeoutMs = 1_000L)
        pending.begin("c-1", 0L, isConfirmation = true)
        assertEquals(true, pending.isExpired(1_000L))
        assertEquals(true, pending.giveUp())
        assertEquals(false, pending.isExpired(5_000L))
        assertEquals(true, pending.accept("c-1"))
        pending.begin("t-1", 0L)
        assertEquals(false, pending.giveUp())
        assertEquals(false, pending.accept("t-1"))
    }

    @Test
    fun `a request with no answer is reported once`() {
        val deadlines = ReplyDeadlines(timeoutMs = 1_000L)
        deadlines.begin(ReplyDeadlines.LIMITS, 0L)
        assertEquals(emptyList<String>(), deadlines.expired(999L))
        assertEquals(listOf(ReplyDeadlines.LIMITS), deadlines.expired(1_000L))
        assertEquals(emptyList<String>(), deadlines.expired(2_000L))
    }

    @Test
    fun `a critical alert stays on the screen after less serious ones`() {
        val alerts = UnseenAlerts(max = 2)
        alerts.add(ShownAlert("stop", AlertSeverity.CRITICAL, 1L))
        alerts.add(ShownAlert("warn one", AlertSeverity.WARNING, 2L))
        val shown = alerts.add(ShownAlert("warn two", AlertSeverity.WARNING, 3L))
        assertEquals(listOf("warn two", "stop"), shown.map { it.text })
    }
}
