// =============================================================================
// HYDRA-UMC-WATCH - app/src/main/java/com/hydraumc/watch/transport/WatchRelayRouting.kt
// Copyright (C) 2026 JuanenRac (Electro Hobby 3D) <electrohobby3d@gmail.com>
// GPL-3.0 - see LICENSE
// =============================================================================
package com.hydraumc.watch.transport

import com.hydraumc.watch.protocol.SyncMessage
import com.hydraumc.watch.protocol.parseSyncMessage
import com.hydraumc.watch.protocol.toJson

/**
 * Real, pure routing decision for one incoming relay message - found
 * while auditing the code: [WatchRelayListenerService]
 * (the one Android-framework-coupled class under `transport/`) used to
 * inline this decision (path filter -> parse -> message-type filter)
 * directly, unlike [RelayRetryPolicy]/[LastKnownStateCache], which this
 * project's own README explains were deliberately extracted into pure,
 * JVM-testable classes for exactly this reason. Extracting the routing
 * decision the same way closes the one untested piece of message handling.
 */
object WatchRelayRouting {
    /**
     * Returns the raw message string to broadcast locally, or `null` if
     * this message should be dropped: a path this relay was never meant
     * to forward, a payload that fails to parse under the real protocol
     * contract ([parseSyncMessage]'s own validation), or a real
     * [SyncMessage] type other than [SyncMessage.AssistantReply]/
     * [SyncMessage.SystemStatus] - the only two this relay ever forwards
     * to the rest of the app, even if a future protocol version starts
     * routing other message types to these same two paths.
     */
    fun decide(path: String, rawBytes: ByteArray, alertsEnabled: Boolean = true, releaseNoticeEnabled: Boolean = true): String? {
        if (path !in setOf(WatchRelayPaths.ASSISTANT_REPLY, WatchRelayPaths.SYSTEM_STATUS, WatchRelayPaths.SERVER_SECURITY, WatchRelayPaths.ALERT, WatchRelayPaths.CANOTA_PROGRESS, WatchRelayPaths.STOP_RESTORED, WatchRelayPaths.RELEASE_NOTICE, WatchRelayPaths.SAFETY_LIMITS, WatchRelayPaths.PRESENCE_STATUS, WatchRelayPaths.WATCH_SETTINGS)) return null
        val raw = rawBytes.decodeToString()
        val message = runCatching { parseSyncMessage(raw) }.getOrNull() ?: return null
        if (message !is SyncMessage.AssistantReply && message !is SyncMessage.SystemStatus && message !is SyncMessage.ServerSecurityStatus && message !is SyncMessage.Alert && message !is SyncMessage.CanOtaProgressStatus && message !is SyncMessage.StopRestoredStatus && message !is SyncMessage.ReleaseNotice && message !is SyncMessage.SafetyLimitsStatus && message !is SyncMessage.PresenceStatus && message !is SyncMessage.WatchSettings) return null
        // alerts pushed by the phone are taken only while the option is on
        if (message is SyncMessage.Alert && !alertsEnabled) return null
        // a notice of a new release is taken only while the operator not switched off (on by default)
        if (message is SyncMessage.ReleaseNotice && !releaseNoticeEnabled) return null
        // each kind travels on its own path only: a security status is not accepted on the path of the assistant, nor the other way round
        val expected = when (message) {
            is SyncMessage.AssistantReply -> WatchRelayPaths.ASSISTANT_REPLY
            is SyncMessage.SystemStatus -> WatchRelayPaths.SYSTEM_STATUS
            is SyncMessage.Alert -> WatchRelayPaths.ALERT
            is SyncMessage.CanOtaProgressStatus -> WatchRelayPaths.CANOTA_PROGRESS
            is SyncMessage.StopRestoredStatus -> WatchRelayPaths.STOP_RESTORED
            is SyncMessage.ReleaseNotice -> WatchRelayPaths.RELEASE_NOTICE
            is SyncMessage.SafetyLimitsStatus -> WatchRelayPaths.SAFETY_LIMITS
            is SyncMessage.PresenceStatus -> WatchRelayPaths.PRESENCE_STATUS
            is SyncMessage.WatchSettings -> WatchRelayPaths.WATCH_SETTINGS
            else -> WatchRelayPaths.SERVER_SECURITY
        }
        if (path != expected) return null
        return raw
    }

    /**
     * The same message without the confirmation token: what is kept (stored, held for a later screen) never carries a
     * token, which lives only in the memory of the live screen for the short time it is valid.
     */
    fun withoutConfirmationToken(raw: String): String {
        val message = runCatching { parseSyncMessage(raw) }.getOrNull() as? SyncMessage.AssistantReply ?: return raw
        if (message.confirmationToken == null) return raw
        return message.copy(confirmationToken = null, confirmationValiditySeconds = null).toJson()
    }
}
