// =============================================================================
// HYDRA-UMC-WATCH - app/src/main/java/com/hydraumc/watch/transport/AlertNotifier.kt
// Copyright (C) 2026 JuanenRac (Electro Hobby 3D) <electrohobby3d@gmail.com>
// GPL-3.0 - see LICENSE
// =============================================================================
package com.hydraumc.watch.transport

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.hydraumc.watch.MainActivity
import com.hydraumc.watch.R
import com.hydraumc.watch.WatchConfig
import com.hydraumc.watch.haptics.AlertSeverity
import com.hydraumc.watch.haptics.patternFor
import com.hydraumc.watch.protocol.SyncMessage

/** Shows an alert the phone forwarded as a notification, as [AlertPolicy] decides (a critical one stays until opened). */
class AlertNotifier(private val context: Context, private val config: WatchConfig = WatchConfig.load(context)) {
    /** Posts [alert] when the policy asks for a notification; returns the way it was presented. */
    fun present(alert: SyncMessage.Alert, screenAttached: Boolean, permissionGranted: Boolean): AlertPresentation {
        val presentation = AlertPolicy.presentation(alert.severity, screenAttached, permissionGranted, config.alertsCriticalPersistent)
        if (presentation == AlertPresentation.SCREEN_ONLY) return presentation
        val critical = alert.severity == AlertSeverity.CRITICAL
        ensureChannel(critical)
        val open = PendingIntent.getActivity(
            context,
            1,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val label = context.getString(
            when (alert.severity) {
                AlertSeverity.CRITICAL -> R.string.alert_critical
                AlertSeverity.WARNING -> R.string.alert_warning
                AlertSeverity.INFO -> R.string.alert_info
            },
        )
        val persistent = presentation == AlertPresentation.PERSISTENT_NOTIFICATION
        val notification = NotificationCompat.Builder(context, if (critical) CRITICAL_CHANNEL_ID else CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(label)
            .setContentText(alert.message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(alert.message))
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(open)
            .setWhen(System.currentTimeMillis())
            .setShowWhen(true)
            .setOngoing(persistent)
            .setAutoCancel(!persistent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        return try {
            NotificationManagerCompat.from(context).notify(if (critical) nextCriticalId() else NOTIFICATION_ID, notification)
            presentation
        } catch (_: SecurityException) {
            AlertPresentation.SCREEN_ONLY
        }
    }

    /** A critical alert takes the next of a few numbers, so a later alert does not replace one nobody has seen. */
    private fun nextCriticalId(): Int {
        val prefs = context.getSharedPreferences("alert_ids", Context.MODE_PRIVATE)
        val slot = prefs.getInt("next_critical", 0)
        prefs.edit().putInt("next_critical", (slot + 1) % CRITICAL_SLOTS).apply()
        return CRITICAL_NOTIFICATION_ID + slot
    }

    private fun ensureChannel(critical: Boolean) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val id = if (critical) CRITICAL_CHANNEL_ID else CHANNEL_ID
        if (manager.getNotificationChannel(id) == null) {
            val channel = NotificationChannel(id, context.getString(R.string.notification_channel_alerts), NotificationManager.IMPORTANCE_HIGH)
            if (critical) {
                channel.enableVibration(true)
                channel.vibrationPattern = patternFor(AlertSeverity.CRITICAL)
            }
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "relay_alerts"
        const val NOTIFICATION_ID = 4302
        const val CRITICAL_CHANNEL_ID = "relay_alerts_critical"
        const val CRITICAL_NOTIFICATION_ID = 4310
        const val CRITICAL_SLOTS = 5

        /** Removes every alert notification: the operator has the screen in front. */
        fun cancelAll(context: Context) {
            val manager = NotificationManagerCompat.from(context)
            manager.cancel(NOTIFICATION_ID)
            for (slot in 0 until CRITICAL_SLOTS) manager.cancel(CRITICAL_NOTIFICATION_ID + slot)
        }
    }
}
