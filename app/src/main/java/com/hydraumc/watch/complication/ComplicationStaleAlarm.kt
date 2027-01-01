// =============================================================================
// HYDRA-UMC-WATCH - app/src/main/java/com/hydraumc/watch/complication/ComplicationStaleAlarm.kt
// Copyright (C) 2026 JuanenRac (Electro Hobby 3D) <electrohobby3d@gmail.com>
// GPL-3.0 - see LICENSE
// =============================================================================
package com.hydraumc.watch.complication

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * The face is only redrawn when asked, so a number would stay on it for hours after it stopped being true. This alarm asks
 * for a new reading right after the state kept on the watch expires, and the face then shows "?". One alarm at a time.
 */
object ComplicationStaleAlarm {
    /** A little after the limit, so the reading made then is already outdated. */
    private const val MARGIN_MS = 1_000L

    /** When to ask again for a state received at [receivedAtMs] that expires after [staleAfterMs]. */
    fun dueAtMs(receivedAtMs: Long, staleAfterMs: Long): Long = receivedAtMs + staleAfterMs + MARGIN_MS

    fun schedule(context: Context, receivedAtMs: Long, staleAfterMs: Long) {
        runCatching {
            val alarms = context.getSystemService(AlarmManager::class.java) ?: return
            val wake = PendingIntent.getBroadcast(
                context,
                5,
                Intent(context, ComplicationStaleReceiver::class.java),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, dueAtMs(receivedAtMs, staleAfterMs), wake)
        }
    }
}

class ComplicationStaleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        RobotsComplicationService.requestUpdate(context)
        com.hydraumc.watch.tile.RobotsTileService.requestUpdate(context)
    }
}
