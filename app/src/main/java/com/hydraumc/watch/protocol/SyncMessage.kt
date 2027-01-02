// =============================================================================
// HYDRA-UMC-WATCH - app/src/main/java/com/hydraumc/watch/protocol/SyncMessage.kt
// Copyright (C) 2026 JuanenRac (Electro Hobby 3D) <electrohobby3d@gmail.com>
// GPL-3.0 - see LICENSE
// =============================================================================
package com.hydraumc.watch.protocol

import com.hydraumc.common.SemanticVersion
import com.hydraumc.watch.haptics.AlertSeverity
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

private const val CURRENT_PROTOCOL_VERSION = 1
private const val MAX_ALERT_MESSAGE_LENGTH = 280
private const val MAX_VOICE_TRANSCRIPT_LENGTH = 500
private const val MAX_ASSISTANT_TEXT_LENGTH = 500
private const val MAX_STATUS_HEADLINE_LENGTH = 80
private const val MAX_STATUS_DETAIL_LENGTH = 280
private const val MAX_LOWERED_SWITCHES = 16
private const val MAX_SECURITY_COUNT = 100_000
private const val MAX_CONFIRMATION_VALIDITY_SECONDS = 300
private const val MAX_ROBOTS_RUNNING = 10_000

/** The phases of a flash cycle of a board, named as the server writes them. */
val CANOTA_PHASES = listOf("connecting", "entering_bootloader", "erasing_fram", "transferring", "verifying", "rebooting", "done", "error")
/** What a version number of a release looks like: two to four groups of digits (0.5.2, 0.8.0.1). */
private val releaseVersionPattern = Regex("^[0-9]{1,4}(\\.[0-9]{1,4}){1,3}$")
private val confirmationTokenPattern = Regex("^[A-Za-z0-9._~+/=-]{16,1024}$")
private val switchIdPattern = Regex("^[A-Za-z]{1,24}\\.[A-Za-z]{1,32}$")

/** The presets of the motion request of version 2.0, from the slowest to the fastest. */
val SAFETY_PRESETS = listOf("slow", "medium", "fast")
/** The four safety limits the watch can read and change (the phone applies a change only when it does not lower a protection). */
val SAFETY_FIELDS = listOf("armRequired", "requireControllerId", "motionEnabled", "motionMaxPreset")
/** What became of a change: done, left to the phone because it would lower a protection, or not accepted. */
val SAFETY_OUTCOMES = listOf("applied", "needs_phone", "refused")
private const val MAX_AUDIT_SECONDS = 3600
/** What the server said to a presence heartbeat. */
val PRESENCE_RESULTS = listOf("confirmed", "refused")

/**
 * No message of this protocol comes near this size; refusing a longer one before
 * it is parsed keeps a deeply nested or huge document from exhausting the stack.
 */
private const val MAX_RAW_MESSAGE_LENGTH = 8 * 1024
private val requestIdPattern = Regex("^[A-Za-z0-9_-]{1,64}$")

/** Priority displayed as a colour/icon and optionally a haptic pattern. */
@Serializable
enum class WatchStatusLevel {
    NOMINAL,
    ATTENTION,
    WARNING,
    CRITICAL,
    OFFLINE,
}

/** Whether the operator is in the cell or has ended the presence on purpose. */
@Serializable
enum class PresenceState {
    PRESENT,
    LEFT,
}

/**
 * The message shapes carried over the "WebSocket Sync" arrow in README.md's
 * Wearable Sync Flow diagram, between HYDRA-UMC-SERVER and this watch app.
 * Defining and (de)serializing them correctly is real, testable work
 * independent of actually opening the socket - that transport wiring is
 * still future work and intentionally outside this protocol-only component.
 */
@Serializable
sealed class SyncMessage {
    /**
     * Watch -> cognitive gateway: already-recognized operator speech.
     * Raw audio never travels through this control protocol; it stays on the
     * watch/approved STT engine and only bounded text enters the AI flow.
     */
    @Serializable
    @SerialName("voice_turn")
    data class VoiceTurn(
        val requestId: String,
        val transcript: String,
        val locale: String,
    ) : SyncMessage()

    /**
     * Cognitive gateway -> watch: an AI/system answer that can be rendered
     * as text and spoken by the local Wear OS TTS engine.
     *
     * [errorCode] is the fix for this class's own real localization
     * gap. This class's own [text] field is free-form: for a real AI reply
     * it is already correctly localized upstream (Voice UI/the LLM answers
     * in the request's own [VoiceTurn.locale]) - but WatchVoiceRelayService
     * (HYDRA-UMC-ANDROID-CONTROL, the phone-side sender of this exact
     * message) also uses this SAME field for its own SYSTEM fallback text
     * (a connection timeout, no paired Server session, ...), which it
     * generates itself, in English, with no access to the watch's own
     * locale. [errorCode] separates those two real cases instead of
     * conflating them: a stable, NEVER-translated protocol identifier
     * (`errorCodeToStringRes()`'s own known set) that this watch, not the
     * phone, resolves to a real localized string using its own strings.xml
     * (already real 7-language resources - see `getString(R.string...)`
     * calls throughout MainActivity.kt). `null` (the default, and every
     * real AI reply) means "trust [text] as already-correct localized
     * content", matching this field's original, unchanged behavior. A
     * sender-known code this watch build doesn't yet recognize falls back
     * to [text] as well, rather than failing the whole message - a real
     * forward-compatibility concern given the phone and watch app are
     * updated independently.
     */
    @Serializable
    @SerialName("assistant_reply")
    data class AssistantReply(
        val requestId: String,
        val text: String,
        val level: WatchStatusLevel = WatchStatusLevel.ATTENTION,
        val speak: Boolean = true,
        val requiresConfirmation: Boolean = false,
        val errorCode: String? = null,
        /**
         * The one-use token that completes a reply with [requiresConfirmation] (see [VoiceConfirm]). It is held in the memory of
         * the screen only, for [confirmationValiditySeconds] at most, and never stored, notified or spoken.
         */
        val confirmationToken: String? = null,
        val confirmationValiditySeconds: Int? = null,
    ) : SyncMessage()

    /**
     * Server -> watch: compact, glanceable state card independent of chat.
     * [errorCode] is the same mechanism as [AssistantReply]'s own -
     * see that field's header comment.
     */
    @Serializable
    @SerialName("system_status")
    data class SystemStatus(
        val headline: String,
        val detail: String,
        val level: WatchStatusLevel = WatchStatusLevel.ATTENTION,
        val speak: Boolean = false,
        val errorCode: String? = null,
        /** How many robots the phone reports as running, or null when it does not say (shown by the complication). */
        val robotsRunning: Int? = null,
        /** Whether an alarm is active on the plant, or null when the phone does not say. */
        val alarmActive: Boolean? = null,
        /** Whether the server is stopped only because it restarted while stopped, or null when the phone does not know. */
        val stopRestored: Boolean? = null,
    ) : SyncMessage()

    /**
     * Phone -> watch: what the server said to the presence heartbeat number [sequence]: [result] is `confirmed` (the server took it) or
     * `refused` (the server or the phone does not register the presence). No message at all means nobody knows.
     */
    @Serializable
    @SerialName("presence_status")
    data class PresenceStatus(
        val protocolVersion: Int,
        val sequence: Long,
        val result: String,
    ) : SyncMessage()

    /**
     * Phone -> watch: reports the paired Android Control version and whether
     * it found a newer stable GitHub Release. It is status-only: a Wear OS
     * package is never downloaded or installed through this protocol.
     */
    @Serializable
    @SerialName("companion_version_status")
    data class CompanionVersionStatus(
        val protocolVersion: Int,
        val appVersion: String,
        val updateAvailable: Boolean,
    ) : SyncMessage()

    /**
     * Phone -> watch: what the server's security options and its connection history say, to be READ on the wrist. Nothing in it can change
     * anything: the watch has no way to write an option, and the sender is the paired phone, which reads them as an administrator.
     * [loweredSwitches] are the `section.key` ids of the options that are on their value that lowers the protection of the server (the
     * watch resolves each to a sentence in its own language, and shows an id it does not know as it is); [lockedSwitches] is how many
     * options the environment of the server fixes; [activeClients] and [failedLogins] come from the history of connections.
     */
    @Serializable
    @SerialName("server_security_status")
    data class ServerSecurityStatus(
        val protocolVersion: Int,
        val loweredSwitches: List<String> = emptyList(),
        val lockedSwitches: Int = 0,
        val activeClients: Int = 0,
        val failedLogins: Int = 0,
    ) : SyncMessage()

    /**
     * Phone -> watch: the live progress of a flash cycle of a board (the phone read it from the server, which sends it only to administrators).
     * It is read on the wrist and nothing in it can start or stop a flash. [phase] is one of [CANOTA_PHASES]; [percent] is 0 to 100, or null when
     * the phone has no number. It is not kept: it is shown only while the screen is open.
     */
    @Serializable
    @SerialName("canota_progress_status")
    data class CanOtaProgressStatus(
        val protocolVersion: Int,
        val phase: String,
        val percent: Int? = null,
    ) : SyncMessage()

    /**
     * Phone -> watch: whether the server is stopped only because it restarted while stopped (the phone read it from the server). It is a line on the
     * screen and nothing in it can release the stop; [restored] false clears the line. It is not kept: it is shown only while the screen is open.
     */
    @Serializable
    @SerialName("stop_restored_status")
    data class StopRestoredStatus(
        val protocolVersion: Int,
        val restored: Boolean,
    ) : SyncMessage()

    /**
     * Phone -> watch: a newer release of the apps exists (the phone read the release feed and decided; the watch has no network access). It is shown
     * as a line and nothing in it can download or install anything. [version] is the number of the release, two to four groups of digits.
     */
    @Serializable
    @SerialName("release_notice")
    data class ReleaseNotice(
        val protocolVersion: Int,
        val version: String,
    ) : SyncMessage()

    /**
     * Phone -> watch: the four switches of the watch app, sent only when the person presses the button on the phone. The watch
     * keeps them over its own settings file, unless that file says `settings.accept_from_phone = false`. Turning presence on only
     * offers the button: the operator still starts it on the watch.
     */
    @Serializable
    @SerialName("watch_settings")
    data class WatchSettings(
        val protocolVersion: Int,
        val alerts: Boolean,
        val presence: Boolean,
        val confirm: Boolean,
        val tile: Boolean,
    ) : SyncMessage()

    /**
     * Watch -> phone: the operator wears the watch and is in the cell. Sent every few seconds while the presence option is on; the
     * phone passes it on and the server (not this watch) decides what a lost heartbeat means. [state] is LEFT when the operator
     * ended the presence on purpose, so a deliberate leave is told apart from a loss.
     */
    @Serializable
    @SerialName("presence_heartbeat")
    data class PresenceHeartbeat(
        val protocolVersion: Int = CURRENT_PROTOCOL_VERSION,
        val sequence: Long,
        val intervalSeconds: Int,
        val state: PresenceState = PresenceState.PRESENT,
    ) : SyncMessage()

    /**
     * Watch -> phone: the operator confirmed, with two deliberate taps on the watch, the order of the reply [confirms]. [requestId] is
     * new: the answer comes back as an assistant reply with it. The phone sends the confirmation to the server only if it has a session
     * and the reservation of the robot; the watch cannot make a robot move by itself.
     */
    @Serializable
    @SerialName("voice_confirm")
    data class VoiceConfirm(
        val requestId: String,
        val confirms: String,
        val confirmationToken: String,
    ) : SyncMessage()

    /**
     * Phone -> watch: four safety limits of the server as it holds them (whether the jog must be armed, whether a reservation must name its
     * controller, whether the motion request of version 2.0 is on and the highest preset it allows) and, after a change of the watch, what
     * became of it in [outcome]: `applied`, `needs_phone` (the change would lower a protection, so it is made in the app) or `refused`.
     */
    @Serializable
    @SerialName("safety_limits_status")
    data class SafetyLimitsStatus(
        val protocolVersion: Int,
        val armRequired: Boolean,
        val requireControllerId: Boolean,
        val motionEnabled: Boolean,
        val motionMaxPreset: String,
        val auditSeconds: Int,
        val outcome: String? = null,
    ) : SyncMessage()

    /**
     * Watch -> phone: one of the four limits set to a value, after two deliberate taps on the watch. [field] is one of [SAFETY_FIELDS]; [value] is
     * `true` or `false`, or a preset for `motionMaxPreset`. The phone applies it only when it does not lower a protection.
     */
    @Serializable
    @SerialName("safety_limits_change")
    data class SafetyLimitsChange(
        val protocolVersion: Int,
        val requestId: String,
        val field: String,
        val value: String,
    ) : SyncMessage()

    /** Watch -> server: the dedicated emergency button was pressed. */
    @Serializable
    @SerialName("estop_command")
    object EStopCommand : SyncMessage()

    /** Server -> watch: an alert to surface (and vibrate) on the wrist. */
    @Serializable
    @SerialName("alert")
    data class Alert(val severity: AlertSeverity, val message: String) : SyncMessage()
}

class SyncMessageParseException(message: String) : Exception(message)

private val json = Json {
    ignoreUnknownKeys = true
    // an enum value a newer sender adds (a new status level) falls back to the
    // property's default instead of dropping the whole message
    coerceInputValues = true
    classDiscriminator = "type"
}

/** Serializes a [SyncMessage] to the wire format (a `type`-discriminated JSON object). */
fun SyncMessage.toJson(): String = json.encodeToString(SyncMessage.serializer(), this)

/**
 * Parses a wire-format JSON string into a [SyncMessage].
 *
 * Deliberately hand-checks the `type` discriminator itself rather than
 * trusting the polymorphic deserializer's own error message, so a
 * malformed/unknown message from a future protocol version fails with a
 * message this app's own log/UI can show verbatim instead of a raw
 * kotlinx.serialization stack trace.
 */
fun parseSyncMessage(raw: String): SyncMessage {
    if (raw.length > MAX_RAW_MESSAGE_LENGTH) {
        throw SyncMessageParseException("message too long (${raw.length} characters)")
    }
    val element = try {
        json.parseToJsonElement(raw)
    } catch (exc: Exception) {
        throw SyncMessageParseException("malformed JSON: ${exc.message}")
    }
    val obj = element as? JsonObject
        ?: throw SyncMessageParseException("expected a JSON object, got: $raw")
    val typeElement = obj["type"] ?: throw SyncMessageParseException("missing 'type' field: $raw")
    val type = (typeElement as? JsonPrimitive)?.content
        ?: throw SyncMessageParseException("'type' must be a text, got: $raw")
    if (type !in setOf(
            "voice_turn",
            "assistant_reply",
            "system_status",
            "companion_version_status",
            "server_security_status",
            "canota_progress_status",
            "stop_restored_status",
            "release_notice",
            "watch_settings",
            "safety_limits_status",
            "safety_limits_change",
            "estop_command",
            "alert",
            "presence_heartbeat",
            "presence_status",
            "voice_confirm",
        )
    ) {
        throw SyncMessageParseException("unknown message type '$type'")
    }
    val decoded = try {
        json.decodeFromJsonElement(SyncMessage.serializer(), element)
    } catch (exc: Exception) {
        throw SyncMessageParseException("malformed '$type' message: ${exc.message}")
    }
    // validated before the cut: a text of blanks must not become "blanks…" and pass
    validateProtocolMessage(decoded)
    return truncateLongReply(decoded)
}

/**
 * The Server accepts assistant answers up to 600 characters while this watch
 * shows 500: a longer answer is cut with an ellipsis instead of being dropped
 * whole (an answer that vanishes leaves the operator on "sending" forever).
 */
private fun truncateLongReply(message: SyncMessage): SyncMessage {
    if (message is SyncMessage.AssistantReply && message.text.length > MAX_ASSISTANT_TEXT_LENGTH) {
        return message.copy(text = message.text.take(MAX_ASSISTANT_TEXT_LENGTH - 1) + "…")
    }
    return message
}

/** Rejects messages that are syntactically valid but unsafe or incompatible. */
private fun validateProtocolMessage(message: SyncMessage) {
    when (message) {
        is SyncMessage.VoiceTurn -> {
            if (!requestIdPattern.matches(message.requestId)) {
                throw SyncMessageParseException("invalid voice request ID")
            }
            if (message.transcript.isBlank() || message.transcript.length > MAX_VOICE_TRANSCRIPT_LENGTH) {
                throw SyncMessageParseException("voice transcript must contain 1-$MAX_VOICE_TRANSCRIPT_LENGTH characters")
            }
            if (message.locale.length !in 2..35) {
                throw SyncMessageParseException("voice locale must contain 2-35 characters")
            }
        }
        is SyncMessage.AssistantReply -> {
            if (!requestIdPattern.matches(message.requestId)) {
                throw SyncMessageParseException("invalid assistant request ID")
            }
            // a text over the limit is cut afterwards (truncateLongReply), not refused
            if (message.text.isBlank()) {
                throw SyncMessageParseException("assistant text must contain 1-$MAX_ASSISTANT_TEXT_LENGTH characters")
            }
            if (message.confirmationToken != null && !confirmationTokenPattern.matches(message.confirmationToken)) {
                throw SyncMessageParseException("invalid confirmation token")
            }
            if (message.confirmationValiditySeconds != null && message.confirmationValiditySeconds !in 1..MAX_CONFIRMATION_VALIDITY_SECONDS) {
                throw SyncMessageParseException("confirmation validity must be from 1 to $MAX_CONFIRMATION_VALIDITY_SECONDS seconds")
            }
        }
        is SyncMessage.SystemStatus -> {
            if (message.headline.isBlank() || message.headline.length > MAX_STATUS_HEADLINE_LENGTH) {
                throw SyncMessageParseException("status headline must contain 1-$MAX_STATUS_HEADLINE_LENGTH characters")
            }
            if (message.detail.length > MAX_STATUS_DETAIL_LENGTH) {
                throw SyncMessageParseException("status detail must contain at most $MAX_STATUS_DETAIL_LENGTH characters")
            }
            if (message.robotsRunning != null && message.robotsRunning !in 0..MAX_ROBOTS_RUNNING) {
                throw SyncMessageParseException("robots running must be from 0 to $MAX_ROBOTS_RUNNING")
            }
        }
        is SyncMessage.CompanionVersionStatus -> {
            if (message.protocolVersion != CURRENT_PROTOCOL_VERSION) {
                throw SyncMessageParseException(
                    "unsupported companion protocol version ${message.protocolVersion}",
                )
            }
            // The phone app's own criterion (shared module): 3 or 4 numeric components, no pre-release label.
            // On the wire the version is bare, so a "v" prefix is not accepted here.
            if (message.appVersion != message.appVersion.trim() || message.appVersion.startsWith("v") || SemanticVersion.parseStable(message.appVersion) == null) {
                throw SyncMessageParseException("invalid companion app version '${message.appVersion}'")
            }
        }
        is SyncMessage.ServerSecurityStatus -> {
            if (message.protocolVersion != CURRENT_PROTOCOL_VERSION) {
                throw SyncMessageParseException("unsupported security status protocol version ${message.protocolVersion}")
            }
            if (message.loweredSwitches.size > MAX_LOWERED_SWITCHES || message.loweredSwitches.toSet().size != message.loweredSwitches.size) {
                throw SyncMessageParseException("security status lists at most $MAX_LOWERED_SWITCHES different switches")
            }
            if (message.loweredSwitches.any { !switchIdPattern.matches(it) }) {
                throw SyncMessageParseException("security status has a switch id that is not section.key")
            }
            if (listOf(message.lockedSwitches, message.activeClients, message.failedLogins).any { it !in 0..MAX_SECURITY_COUNT }) {
                throw SyncMessageParseException("security status counts must be from 0 to $MAX_SECURITY_COUNT")
            }
        }
        is SyncMessage.SafetyLimitsStatus -> {
            if (message.protocolVersion != CURRENT_PROTOCOL_VERSION) {
                throw SyncMessageParseException("unsupported safety limits protocol version ${message.protocolVersion}")
            }
            if (message.motionMaxPreset !in SAFETY_PRESETS) {
                throw SyncMessageParseException("safety limits have a preset this watch does not know")
            }
            if (message.auditSeconds !in 0..MAX_AUDIT_SECONDS) {
                throw SyncMessageParseException("safety limits audit seconds must be from 0 to $MAX_AUDIT_SECONDS")
            }
            if (message.outcome != null && message.outcome !in SAFETY_OUTCOMES) {
                throw SyncMessageParseException("safety limits have an outcome this watch does not know")
            }
        }
        is SyncMessage.SafetyLimitsChange -> {
            if (message.protocolVersion != CURRENT_PROTOCOL_VERSION) {
                throw SyncMessageParseException("unsupported safety limits protocol version ${message.protocolVersion}")
            }
            if (!requestIdPattern.matches(message.requestId)) {
                throw SyncMessageParseException("invalid safety limits change request ID")
            }
            if (message.field !in SAFETY_FIELDS) {
                throw SyncMessageParseException("a safety limit the watch cannot change")
            }
            val allowed = if (message.field == "motionMaxPreset") SAFETY_PRESETS else listOf("true", "false")
            if (message.value !in allowed) {
                throw SyncMessageParseException("a value that does not belong to the safety limit")
            }
        }
        is SyncMessage.CanOtaProgressStatus -> {
            if (message.protocolVersion != CURRENT_PROTOCOL_VERSION) {
                throw SyncMessageParseException("unsupported flash progress protocol version ${message.protocolVersion}")
            }
            if (message.phase !in CANOTA_PHASES) {
                throw SyncMessageParseException("flash progress has a phase this watch does not know")
            }
            if (message.percent != null && message.percent !in 0..100) {
                throw SyncMessageParseException("flash progress percent must be from 0 to 100")
            }
        }
        is SyncMessage.StopRestoredStatus -> {
            if (message.protocolVersion != CURRENT_PROTOCOL_VERSION) {
                throw SyncMessageParseException("unsupported stop notice protocol version ${message.protocolVersion}")
            }
        }
        is SyncMessage.ReleaseNotice -> {
            if (message.protocolVersion != CURRENT_PROTOCOL_VERSION) {
                throw SyncMessageParseException("unsupported release notice protocol version ${message.protocolVersion}")
            }
            if (!releaseVersionPattern.matches(message.version)) {
                throw SyncMessageParseException("release notice version must be two to four groups of digits")
            }
        }
        is SyncMessage.WatchSettings -> {
            if (message.protocolVersion != CURRENT_PROTOCOL_VERSION) {
                throw SyncMessageParseException("unsupported watch settings protocol version ${message.protocolVersion}")
            }
        }
        is SyncMessage.Alert -> {
            if (message.message.isBlank() || message.message.length > MAX_ALERT_MESSAGE_LENGTH) {
                throw SyncMessageParseException("alert message must contain 1-$MAX_ALERT_MESSAGE_LENGTH characters")
            }
        }
        is SyncMessage.PresenceHeartbeat -> {
            if (message.protocolVersion != CURRENT_PROTOCOL_VERSION) {
                throw SyncMessageParseException("unsupported presence protocol version ${message.protocolVersion}")
            }
            if (message.sequence < 0 || message.intervalSeconds !in 1..60) {
                throw SyncMessageParseException("presence needs a sequence from 0 and an interval from 1 to 60 seconds")
            }
        }
        is SyncMessage.PresenceStatus -> {
            if (message.protocolVersion != CURRENT_PROTOCOL_VERSION) {
                throw SyncMessageParseException("unsupported presence status protocol version ${message.protocolVersion}")
            }
            if (message.sequence < 0 || message.result !in PRESENCE_RESULTS) {
                throw SyncMessageParseException("a presence status needs a sequence from 0 and a known result")
            }
        }
        is SyncMessage.VoiceConfirm -> {
            if (!requestIdPattern.matches(message.requestId) || !requestIdPattern.matches(message.confirms)) {
                throw SyncMessageParseException("invalid voice confirmation request ID")
            }
            if (!confirmationTokenPattern.matches(message.confirmationToken)) {
                throw SyncMessageParseException("invalid confirmation token")
            }
        }
        SyncMessage.EStopCommand -> Unit
    }
}
