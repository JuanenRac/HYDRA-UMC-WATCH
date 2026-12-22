// =============================================================================
// HYDRA-UMC-WATCH - app/src/test/java/com/hydraumc/watch/transport/PresenceAndComplicationEdgesTest.kt
// Copyright (C) 2026 JuanenRac (Electro Hobby 3D) <electrohobby3d@gmail.com>
// GPL-3.0 - see LICENSE
// =============================================================================
package com.hydraumc.watch.transport

import com.hydraumc.watch.complication.ComplicationSummary
import com.hydraumc.watch.haptics.AlertSeverity
import com.hydraumc.watch.protocol.PresenceState
import com.hydraumc.watch.protocol.SyncMessage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/** Exact limits and failure paths of the presence heartbeat, the alert policy and the complication summary. */
class PresenceAndComplicationEdgesTest {
    private fun status(robots: Int? = null, alarm: Boolean? = null) =
        SyncMessage.SystemStatus(headline = "h", detail = "d", robotsRunning = robots, alarmActive = alarm)

    private fun rejects(intervalMs: Long, enabled: Boolean = true) {
        try {
            PresenceHeartbeatPolicy(enabled = enabled, intervalMs = intervalMs)
            fail("the interval $intervalMs must be refused")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message!!.contains("interval"))
        }
    }

    @Test
    fun `the heartbeat interval is accepted from 1 to 60 seconds and refused just outside`() {
        PresenceHeartbeatPolicy(enabled = true, intervalMs = 1_000L)
        PresenceHeartbeatPolicy(enabled = true, intervalMs = 60_000L)
        rejects(999L)
        rejects(60_001L)
        rejects(0L)
        rejects(-1L)
        rejects(Long.MAX_VALUE)
        rejects(Long.MIN_VALUE)
    }

    @Test
    fun `a disabled heartbeat still refuses an interval out of range`() {
        rejects(999L, enabled = false)
        rejects(60_001L, enabled = false)
    }

    @Test
    fun `the heartbeat of one second reports one second and is due exactly at the limit`() {
        val p = PresenceHeartbeatPolicy(enabled = true, intervalMs = 1_000L)
        p.start()
        assertEquals(1, p.nextDue(0)!!.intervalSeconds)
        assertNull(p.nextDue(999))
        assertNotNull(p.nextDue(1_000))
    }

    @Test
    fun `the heartbeat of sixty seconds reports sixty seconds`() {
        val p = PresenceHeartbeatPolicy(enabled = true, intervalMs = 60_000L)
        p.start()
        assertEquals(60, p.nextDue(0)!!.intervalSeconds)
        assertNull(p.nextDue(59_999))
        assertNotNull(p.nextDue(60_000))
    }

    @Test
    fun `asking again at the same instant does not send a second heartbeat`() {
        val p = PresenceHeartbeatPolicy(enabled = true, intervalMs = 5_000L)
        p.start()
        assertNotNull(p.nextDue(7_000))
        assertNull(p.nextDue(7_000))
    }

    @Test
    fun `a clock one millisecond behind the last heartbeat sends again`() {
        val p = PresenceHeartbeatPolicy(enabled = true, intervalMs = 5_000L)
        p.start()
        p.nextDue(10_000)
        assertNotNull(p.nextDue(9_999))
    }

    @Test
    fun `stopping before starting sends nothing and does not use a sequence number`() {
        val p = PresenceHeartbeatPolicy(enabled = true, intervalMs = 5_000L)
        assertNull(p.stop(0))
        p.start()
        assertEquals(0L, p.nextDue(0)!!.sequence)
    }

    @Test
    fun `starting twice makes the first heartbeat due at once but keeps the numbers rising`() {
        val p = PresenceHeartbeatPolicy(enabled = true, intervalMs = 5_000L)
        p.start()
        assertEquals(0L, p.nextDue(0)!!.sequence)
        p.start()
        assertTrue(p.isRunning)
        assertEquals(1L, p.nextDue(1)!!.sequence)
    }

    @Test
    fun `a presence started again after a deliberate leave goes on counting`() {
        val p = PresenceHeartbeatPolicy(enabled = true, intervalMs = 5_000L)
        p.start()
        p.nextDue(0)
        val left = p.stop(1)!!
        assertEquals(PresenceState.LEFT, left.state)
        assertFalse(p.isRunning)
        p.start()
        assertTrue(p.isRunning)
        val again = p.nextDue(2)!!
        assertEquals(PresenceState.PRESENT, again.state)
        assertEquals(2L, again.sequence)
    }

    @Test
    fun `a disabled presence never runs and never counts`() {
        val p = PresenceHeartbeatPolicy(enabled = false, intervalMs = 1_000L)
        p.start()
        p.start()
        assertFalse(p.isRunning)
        assertNull(p.nextDue(0))
        assertNull(p.nextDue(Long.MAX_VALUE))
        assertNull(p.stop(0))
    }

    @Test
    fun `the left heartbeat carries the interval of the policy`() {
        val p = PresenceHeartbeatPolicy(enabled = true, intervalMs = 12_000L)
        p.start()
        assertEquals(12, p.stop(0)!!.intervalSeconds)
    }

    @Test
    fun `a notification needs the permission for every severity`() {
        for (severity in AlertSeverity.values()) {
            for (screen in listOf(true, false)) {
                for (persistent in listOf(true, false)) {
                    assertEquals(
                        AlertPresentation.SCREEN_ONLY,
                        AlertPolicy.presentation(severity, screen, false, persistent),
                    )
                }
            }
        }
    }

    @Test
    fun `an info alert is never a notification and a warning with a screen stays on it`() {
        for (screen in listOf(true, false)) {
            assertEquals(AlertPresentation.SCREEN_ONLY, AlertPolicy.presentation(AlertSeverity.INFO, screen, true, true))
            assertEquals(AlertPresentation.SCREEN_ONLY, AlertPolicy.presentation(AlertSeverity.INFO, screen, true, false))
        }
        assertEquals(AlertPresentation.SCREEN_ONLY, AlertPolicy.presentation(AlertSeverity.WARNING, true, true, false))
    }

    @Test
    fun `a critical alert is a notification with or without a screen`() {
        for (screen in listOf(true, false)) {
            assertEquals(AlertPresentation.PERSISTENT_NOTIFICATION, AlertPolicy.presentation(AlertSeverity.CRITICAL, screen, true, true))
            assertEquals(AlertPresentation.NOTIFICATION, AlertPolicy.presentation(AlertSeverity.CRITICAL, screen, true, false))
        }
    }

    @Test
    fun `an alert is outdated exactly at the limit and not one millisecond before`() {
        assertFalse(AlertPolicy.isOutdated(0, 299_999, 300_000))
        assertTrue(AlertPolicy.isOutdated(0, 300_000, 300_000))
        assertTrue(AlertPolicy.isOutdated(0, 300_001, 300_000))
    }

    @Test
    fun `an alert received at this very instant is fresh and one a millisecond ahead is outdated`() {
        assertFalse(AlertPolicy.isOutdated(5_000, 5_000, 300_000))
        assertTrue(AlertPolicy.isOutdated(5_001, 5_000, 300_000))
    }

    @Test
    fun `a limit of zero makes every alert outdated at once`() {
        assertTrue(AlertPolicy.isOutdated(5_000, 5_000, 0))
    }

    @Test
    fun `the complication age is fresh from zero up to one millisecond before the limit`() {
        val s = status(robots = 2)
        assertEquals(ComplicationSummary.Running(2), ComplicationSummary.from(s, 0, 300_000))
        assertEquals(ComplicationSummary.Running(2), ComplicationSummary.from(s, 299_999, 300_000))
        assertEquals(ComplicationSummary.Outdated, ComplicationSummary.from(s, 300_000, 300_000))
    }

    @Test
    fun `an age below zero is outdated, not a number`() {
        assertEquals(ComplicationSummary.Outdated, ComplicationSummary.from(status(robots = 2), -1, 300_000))
        assertEquals(ComplicationSummary.Outdated, ComplicationSummary.from(status(alarm = true), Long.MIN_VALUE, 300_000))
    }

    @Test
    fun `an old state is outdated even when it said alarm`() {
        assertEquals(ComplicationSummary.Outdated, ComplicationSummary.from(status(alarm = true), Long.MAX_VALUE, 300_000))
    }

    @Test
    fun `a status without an age or an age without a status is unknown`() {
        assertEquals(ComplicationSummary.Unknown, ComplicationSummary.from(status(robots = 1), null, 300_000))
        assertEquals(ComplicationSummary.Unknown, ComplicationSummary.from(null, 10, 300_000))
        assertEquals(ComplicationSummary.Unknown, ComplicationSummary.from(null, null, 300_000))
    }

    @Test
    fun `an alarm that is false or unsaid does not hide the robot count`() {
        assertEquals(ComplicationSummary.Running(4), ComplicationSummary.from(status(robots = 4, alarm = false), 10, 300_000))
        assertEquals(ComplicationSummary.Running(4), ComplicationSummary.from(status(robots = 4, alarm = null), 10, 300_000))
    }

    @Test
    fun `an alarm wins over the count and needs no count`() {
        assertEquals(ComplicationSummary.Alarm, ComplicationSummary.from(status(robots = 4, alarm = true), 10, 300_000))
        assertEquals(ComplicationSummary.Alarm, ComplicationSummary.from(status(robots = null, alarm = true), 10, 300_000))
    }

    @Test
    fun `no alarm and no count is unknown`() {
        assertEquals(ComplicationSummary.Unknown, ComplicationSummary.from(status(alarm = false), 10, 300_000))
        assertEquals(ComplicationSummary.Unknown, ComplicationSummary.from(status(), 10, 300_000))
    }

    @Test
    fun `the short text of every summary`() {
        assertEquals("-", ComplicationSummary.Unknown.shortText())
        assertEquals("?", ComplicationSummary.Outdated.shortText())
        assertEquals("!", ComplicationSummary.Alarm.shortText())
        assertEquals("0", ComplicationSummary.Running(0).shortText())
        assertEquals("12", ComplicationSummary.Running(12).shortText())
        assertEquals(Int.MAX_VALUE.toString(), ComplicationSummary.Running(Int.MAX_VALUE).shortText())
    }
}
