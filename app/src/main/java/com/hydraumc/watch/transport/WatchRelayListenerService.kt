// =============================================================================
// HYDRA-UMC-WATCH - Paired-phone relay message listener
// Copyright (C) 2026 JuanenRac (Electro Hobby 3D) <electrohobby3d@gmail.com>
// GPL-3.0 - see LICENSE
// =============================================================================
package com.hydraumc.watch.transport

import android.content.Intent
import com.google.android.gms.tasks.Tasks
import com.google.android.gms.wearable.ChannelClient
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.Wearable
import com.google.android.gms.wearable.WearableListenerService
import com.hydraumc.watch.WatchConfig
import com.hydraumc.watch.complication.ComplicationStaleAlarm
import com.hydraumc.watch.complication.RobotsComplicationService
import com.hydraumc.watch.tile.RobotsTileService
import com.hydraumc.watch.haptics.HapticAlertPlayer
import com.hydraumc.watch.protocol.SyncMessage
import com.hydraumc.watch.protocol.parseSyncMessage
import com.hydraumc.watch.update.AppUpdateAndroid
import com.hydraumc.watch.update.AppUpdateCodec
import com.hydraumc.watch.update.AppUpdatePaths
import com.hydraumc.watch.update.AppUpdateStage
import java.util.concurrent.TimeUnit

const val ACTION_WATCH_RELAY_MESSAGE = "com.hydraumc.watch.RELAY_MESSAGE"
const val EXTRA_WATCH_RELAY_MESSAGE = "message"

class WatchRelayListenerService : WearableListenerService() {
    /** The phone writes the app the person asked for into a channel; reading it takes a while, so it is done away from the thread that receives the alerts. */
    override fun onChannelOpened(channel: ChannelClient.Channel) {
        if (channel.path != AppUpdatePaths.APK) return
        val context = applicationContext
        Thread {
            val channels = Wearable.getChannelClient(context)
            runCatching { Tasks.await(channels.getInputStream(channel), 30, TimeUnit.SECONDS).use { AppUpdateAndroid.receive(context, it) } }
            channels.close(channel)
        }.start()
    }

    /** The version the server holds, or why the phone could not send it. Returns whether the message was one of the update. */
    private fun handleAppUpdate(event: MessageEvent): Boolean {
        when (event.path) {
            AppUpdatePaths.OFFER -> AppUpdateCodec.offer(event.data)?.let { AppUpdateAndroid.store(this).offered(it) }
            AppUpdatePaths.FAILED -> if (AppUpdateCodec.failure(event.data) != null) AppUpdateAndroid.store(this).move(AppUpdateStage.FAILED)
            else -> return false
        }
        AppUpdateAndroid.changed(this)
        return true
    }

    override fun onMessageReceived(event: MessageEvent) {
        if (handleAppUpdate(event)) return
        // Real routing decision (path filter -> parse -> message-type
        // filter) lives in WatchRelayRouting.decide() - pure, unit-tested
        // on a plain JVM - this class is now only the thin, untestable-
        // by-necessity Android glue that hands it real MessageEvent bytes
        // and broadcasts whatever it decides to keep.
        val config = WatchConfig.load(this)
        val decided = WatchRelayRouting.decide(event.path, event.data, alertsEnabled = config.alertsEnabled, releaseNoticeEnabled = config.releaseNoticeEnabled) ?: return
        // The one-use confirmation token lives only in the broadcast to a live screen: what is stored or held has none.
        val raw = WatchRelayRouting.withoutConfirmationToken(decided)
        val message0 = runCatching { parseSyncMessage(raw) }.getOrNull()
        if (message0 is SyncMessage.PresenceStatus) {
            // what the server said to a heartbeat: only the running presence uses it
            PresenceLinkHolder.link.onStatus(message0.result == "confirmed", System.currentTimeMillis())
            return
        }
        if (message0 is SyncMessage.WatchSettings) {
            if (!config.acceptPhoneSettings) return
            PhoneSettingsStore(SharedPrefsKeyValueStore(this, PhoneSettingsStore.STORE_NAME)).save(message0)
            // a presence switched off from the phone stops the heartbeat that is running
            if (!message0.presence && PresenceHeartbeatService.running) PresenceHeartbeatService.stop(this)
            RobotsTileService.requestUpdate(this)
            if (RelayInboxHolder.inbox.screenAttached) {
                sendBroadcast(
                    Intent(ACTION_WATCH_RELAY_MESSAGE)
                        .setPackage(packageName)
                        .putExtra(EXTRA_WATCH_RELAY_MESSAGE, raw),
                )
            }
            return
        }
        if (message0 is SyncMessage.Alert) {
            handleAlert(message0, raw)
            return
        }
        if (message0 is SyncMessage.ReleaseNotice) {
            // kept apart from the last reply or status: it is a line for the next time the screen opens, silent, never a notification
            runCatching { ReleaseNoticeStore(SharedPrefsKeyValueStore(this, ReleaseNoticeStore.STORE_NAME)).save(message0.version) }
            if (RelayInboxHolder.inbox.screenAttached) {
                sendBroadcast(
                    Intent(ACTION_WATCH_RELAY_MESSAGE)
                        .setPackage(packageName)
                        .putExtra(EXTRA_WATCH_RELAY_MESSAGE, raw),
                )
            }
            return
        }
        if (message0 is SyncMessage.CanOtaProgressStatus || message0 is SyncMessage.StopRestoredStatus || message0 is SyncMessage.SafetyLimitsStatus) {
            // live state only (flash progress, stop restored after a restart): it is not kept (it would replace the last reply or status), not held for a later screen and not notified
            if (RelayInboxHolder.inbox.screenAttached) {
                sendBroadcast(
                    Intent(ACTION_WATCH_RELAY_MESSAGE)
                        .setPackage(packageName)
                        .putExtra(EXTRA_WATCH_RELAY_MESSAGE, raw),
                )
            }
            return
        }
        // The last reply or status is kept on the watch, so a screen created later, a tile or a complication can show it.
        runCatching { LastRelayStore(SharedPrefsKeyValueStore(this)).save(raw) }
        if (message0 is SyncMessage.SystemStatus) {
            ComplicationStaleAlarm.schedule(this, System.currentTimeMillis(), config.complicationStaleAfterMs)
            RobotsComplicationService.requestUpdate(this)
            RobotsTileService.requestUpdate(this)
        }
        // With the screen gone (the wrist was lowered and the activity destroyed) the broadcast below has no receiver:
        // the message is held for the next time the screen is created (see RelayInbox) and shown as a notification.
        val held = RelayInboxHolder.inbox.holdIfNoScreen(raw)
        if (held) {
            runCatching {
                val message = parseSyncMessage(raw)
                RelayNotifier(this).notifyIfNeeded(message, screenAttached = RelayInboxHolder.inbox.screenAttached)
            }
        }
        // a live screen gets the original (with the token, if any); everything kept above had it removed
        sendBroadcast(
            Intent(ACTION_WATCH_RELAY_MESSAGE)
                .setPackage(packageName)
                .putExtra(EXTRA_WATCH_RELAY_MESSAGE, if (RelayInboxHolder.inbox.screenAttached) decided else raw),
        )
    }

    /** An alert the phone pushed: a vibration by severity (the screen does it itself when it exists) and the notification. */
    private fun handleAlert(alert: SyncMessage.Alert, raw: String) {
        val screen = RelayInboxHolder.inbox.screenAttached
        val notifier = RelayNotifier(this)
        AlertNotifier(this).present(alert, screenAttached = screen, permissionGranted = notifier.permissionGranted())
        if (!screen) {
            runCatching { HapticAlertPlayer(applicationContext).play(alert.severity) }
            RelayInboxHolder.inbox.holdIfNoScreen(raw)
            return
        }
        sendBroadcast(
            Intent(ACTION_WATCH_RELAY_MESSAGE)
                .setPackage(packageName)
                .putExtra(EXTRA_WATCH_RELAY_MESSAGE, raw),
        )
    }
}
