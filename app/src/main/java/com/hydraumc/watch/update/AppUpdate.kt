// =============================================================================
// HYDRA-UMC-WATCH - app/src/main/java/com/hydraumc/watch/update/AppUpdate.kt
// Copyright (C) 2026 JuanenRac (Electro Hobby 3D) <electrohobby3d@gmail.com>
// GPL-3.0 - see LICENSE
//
// The update of this app that comes from the server of the cell, through the phone. The watch has no session with the server: the phone says which version
// the server holds, the person presses the button, the phone downloads it and writes it to the watch. Nothing is installed without that press, and the file
// is installed only when it matches the announced SHA-256, is this app, is signed with the same certificate as the installed one and is newer; Android
// verifies the signature and asks the person once more. Pure Kotlin (and org.json), so the rules are tested on the JVM.
// The messages are in docs/watch_relay_contract.json, section `appUpdate`, which the phone app keeps too.
// =============================================================================
package com.hydraumc.watch.update

import com.hydraumc.watch.transport.KeyValueStore
import org.json.JSONObject

object AppUpdatePaths {
    const val OFFER = "/hydra-umc/app-update/offer/v1"
    const val REQUEST = "/hydra-umc/app-update/request/v1"
    const val APK = "/hydra-umc/app-update/apk/v1"
    const val FAILED = "/hydra-umc/app-update/failed/v1"
}

data class AppOffer(val versionName: String, val versionCode: Long, val size: Long, val sha256: String)

/** What a received APK says of itself, as the package manager of Android reads it. */
data class ApkFacts(val packageName: String, val versionCode: Long, val signerSha256: Set<String>)

enum class ApkVerdict { OK, DIGEST_MISMATCH, NOT_AN_APK, OTHER_PACKAGE, OTHER_SIGNER, NOT_NEWER, NOT_THE_OFFERED_VERSION }

object AppUpdateCodec {
    const val PROTOCOL_VERSION = 1

    /** No watch app of the family is near this size; a bigger one is not received. */
    const val MAX_BYTES = 100L * 1024 * 1024
    private const val MAX_MESSAGE_BYTES = 1024
    private val SHA256 = Regex("^[0-9a-f]{64}$")
    private val VERSION = Regex("^[0-9A-Za-z._+-]{1,40}$")
    private val REASONS = setOf("server", "verify", "transfer")

    private fun message(data: ByteArray, type: String): JSONObject? = runCatching {
        require(data.size <= MAX_MESSAGE_BYTES)
        JSONObject(data.decodeToString()).takeIf { it.getString("type") == type && it.getInt("protocolVersion") == PROTOCOL_VERSION }
    }.getOrNull()

    fun offer(data: ByteArray): AppOffer? {
        val json = message(data, "app_update_offer") ?: return null
        val offer = runCatching { AppOffer(json.getString("versionName"), json.getLong("versionCode"), json.getLong("size"), json.getString("sha256")) }.getOrNull() ?: return null
        return offer.takeIf { VERSION.matches(it.versionName) && it.versionCode > 0 && it.size in 1..MAX_BYTES && SHA256.matches(it.sha256) }
    }

    fun request(versionCode: Long): String = JSONObject().put("type", "app_update_request").put("protocolVersion", PROTOCOL_VERSION).put("versionCode", versionCode).toString()

    /** Why the phone could not send the app, or null when the message is not that. */
    fun failure(data: ByteArray): String? = message(data, "app_update_failed")?.optString("reason")?.takeIf { it in REASONS }
}

object AppUpdateGate {
    fun verify(offer: AppOffer, actualSha256: String, facts: ApkFacts?, installed: ApkFacts): ApkVerdict = when {
        !offer.sha256.equals(actualSha256, ignoreCase = true) -> ApkVerdict.DIGEST_MISMATCH
        facts == null -> ApkVerdict.NOT_AN_APK
        facts.packageName != installed.packageName -> ApkVerdict.OTHER_PACKAGE
        installed.signerSha256.isEmpty() || facts.signerSha256 != installed.signerSha256 -> ApkVerdict.OTHER_SIGNER
        facts.versionCode != offer.versionCode -> ApkVerdict.NOT_THE_OFFERED_VERSION
        facts.versionCode <= installed.versionCode -> ApkVerdict.NOT_NEWER
        else -> ApkVerdict.OK
    }
}

/** Where the update stands: offered by the phone, asked for by the person, received and verified, or failed. */
enum class AppUpdateStage { OFFERED, WAITING, READY, FAILED }

data class AppUpdateStatus(val stage: AppUpdateStage, val offer: AppOffer)

/**
 * Keeps the update on the watch, so a screen created later shows it. Only a version newer than the installed one is kept, and a transfer that did not end in
 * [waitMs] is shown as failed so that the person can ask again.
 */
class AppUpdateStore(
    private val store: KeyValueStore,
    private val installedVersionCode: Long,
    private val waitMs: Long = 5 * 60_000L,
    private val now: () -> Long = System::currentTimeMillis,
) {
    fun load(): AppUpdateStatus? {
        val raw = store.getString(KEY) ?: return null
        val status = runCatching {
            val json = JSONObject(raw)
            AppUpdateStatus(
                AppUpdateStage.valueOf(json.getString("stage")),
                AppOffer(json.getString("versionName"), json.getLong("versionCode"), json.getLong("size"), json.getString("sha256")),
            )
        }.getOrNull()
        if (status == null || status.offer.versionCode <= installedVersionCode) {
            clear()
            return null
        }
        val since = store.getLong(KEY) ?: 0L
        return if (status.stage == AppUpdateStage.WAITING && now() - since >= waitMs) status.copy(stage = AppUpdateStage.FAILED) else status
    }

    /** What the phone offers. A version that is not newer than the installed one removes what was kept; the one already being received or ready stays. */
    fun offered(offer: AppOffer) {
        val kept = load()
        if (offer.versionCode <= installedVersionCode) {
            clear()
            return
        }
        if (kept != null && kept.offer == offer && kept.stage != AppUpdateStage.FAILED) return
        save(AppUpdateStatus(AppUpdateStage.OFFERED, offer))
    }

    /** Moves what is kept to [stage]; returns it, or null when nothing is kept. */
    fun move(stage: AppUpdateStage): AppUpdateStatus? = load()?.copy(stage = stage)?.also(::save)

    fun clear() = store.remove(KEY)

    private fun save(status: AppUpdateStatus) {
        val json = JSONObject()
            .put("stage", status.stage.name)
            .put("versionName", status.offer.versionName)
            .put("versionCode", status.offer.versionCode)
            .put("size", status.offer.size)
            .put("sha256", status.offer.sha256)
        store.put(KEY, json.toString(), now())
    }

    companion object {
        const val STORE_NAME = "app_update"
        private const val KEY = "update"
    }
}
