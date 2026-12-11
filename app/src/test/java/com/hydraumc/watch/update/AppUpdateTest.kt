// =============================================================================
// HYDRA-UMC-WATCH - app/src/test/java/com/hydraumc/watch/update/AppUpdateTest.kt
// Copyright (C) 2026 JuanenRac (Electro Hobby 3D) <electrohobby3d@gmail.com>
// GPL-3.0 - see LICENSE
//
// The update that comes through the phone: the messages of the shared contract, what is accepted and what the watch keeps. The transfer and the installer of
// the system are not proved here, nor on a real watch.
// =============================================================================
package com.hydraumc.watch.update

import com.hydraumc.watch.transport.KeyValueStore
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

@RunWith(RobolectricTestRunner::class)
class AppUpdateTest {
    private val contract = JSONObject(File("../docs/watch_relay_contract.json").readText()).getJSONObject("appUpdate")
    private val sha = "0123456789abcdef".repeat(4)
    private val offer = AppOffer("0.3.9", 32, 3916586, sha)

    private fun bytes(json: JSONObject) = json.toString().encodeToByteArray()

    @Test
    fun theMessagesAreTheOnesOfTheSharedContract() {
        val paths = contract.getJSONObject("paths")
        assertEquals(paths.getString("offer"), AppUpdatePaths.OFFER)
        assertEquals(paths.getString("request"), AppUpdatePaths.REQUEST)
        assertEquals(paths.getString("apk"), AppUpdatePaths.APK)
        assertEquals(paths.getString("failed"), AppUpdatePaths.FAILED)
        assertEquals(offer, AppUpdateCodec.offer(bytes(contract.getJSONObject("offer"))))
        val written = contract.getJSONObject("request")
        val sent = JSONObject(AppUpdateCodec.request(32))
        assertEquals(written.keys().asSequence().toSet(), sent.keys().asSequence().toSet())
        for (key in written.keys()) assertEquals(written.get(key).toString(), sent.get(key).toString())
        val reasons = contract.getJSONArray("failedReasons")
        for (i in 0 until reasons.length()) {
            val message = JSONObject().put("type", "app_update_failed").put("protocolVersion", 1).put("reason", reasons.getString(i))
            assertEquals(reasons.getString(i), AppUpdateCodec.failure(bytes(message)))
        }
    }

    @Test
    fun anOfferThatIsNotWellFormedIsIgnored() {
        fun changed(key: String, value: Any) = bytes(JSONObject(contract.getJSONObject("offer").toString()).put(key, value))
        for (wrong in listOf(changed("type", "x"), changed("protocolVersion", 2), changed("versionCode", 0), changed("size", 0), changed("size", AppUpdateCodec.MAX_BYTES + 1), changed("sha256", "short"), changed("versionName", "../x"), "junk".encodeToByteArray(), ByteArray(2000))) {
            assertNull(AppUpdateCodec.offer(wrong))
        }
        assertNull(AppUpdateCodec.failure("""{"type":"app_update_failed","protocolVersion":1,"reason":"other"}""".encodeToByteArray()))
    }

    @Test
    fun aFileIsAcceptedOnlyWhenEverythingHolds() {
        val signers = setOf("cd".repeat(32))
        val installed = ApkFacts("com.hydraumc.control", 31, signers)
        val good = ApkFacts("com.hydraumc.control", 32, signers)
        assertEquals(ApkVerdict.OK, AppUpdateGate.verify(offer, sha, good, installed))
        assertEquals(ApkVerdict.DIGEST_MISMATCH, AppUpdateGate.verify(offer, "00".repeat(32), good, installed))
        assertEquals(ApkVerdict.NOT_AN_APK, AppUpdateGate.verify(offer, sha, null, installed))
        assertEquals(ApkVerdict.OTHER_PACKAGE, AppUpdateGate.verify(offer, sha, good.copy(packageName = "com.other"), installed))
        assertEquals(ApkVerdict.OTHER_SIGNER, AppUpdateGate.verify(offer, sha, good.copy(signerSha256 = setOf("ee".repeat(32))), installed))
        assertEquals(ApkVerdict.OTHER_SIGNER, AppUpdateGate.verify(offer, sha, good.copy(signerSha256 = emptySet()), installed.copy(signerSha256 = emptySet())))
        assertEquals(ApkVerdict.NOT_THE_OFFERED_VERSION, AppUpdateGate.verify(offer, sha, good.copy(versionCode = 40), installed))
        assertEquals(ApkVerdict.NOT_NEWER, AppUpdateGate.verify(offer, sha, good, installed.copy(versionCode = 32)))
    }

    private class Memory : KeyValueStore {
        private val texts = mutableMapOf<String, Pair<String, Long>>()
        override fun put(key: String, value: String, at: Long) { texts[key] = value to at }
        override fun getString(key: String): String? = texts[key]?.first
        override fun getLong(key: String): Long? = texts[key]?.second
        override fun remove(key: String) { texts.remove(key) }
    }

    @Test
    fun onlyANewerVersionIsKeptAndAStuckTransferCanBeAskedAgain() {
        var clock = 1_000L
        val memory = Memory()
        val store = AppUpdateStore(memory, installedVersionCode = 31, waitMs = 100, now = { clock })
        assertNull(store.load())
        assertNull(store.move(AppUpdateStage.WAITING))
        store.offered(offer.copy(versionCode = 31))
        assertNull(store.load())
        store.offered(offer)
        assertEquals(AppUpdateStage.OFFERED, store.load()?.stage)
        store.move(AppUpdateStage.WAITING)
        // the phone says it again on every connection: what is going on is not undone
        store.offered(offer)
        assertEquals(AppUpdateStage.WAITING, store.load()?.stage)
        clock += 100
        assertEquals(AppUpdateStage.FAILED, store.load()?.stage)
        store.offered(offer)
        assertEquals(AppUpdateStage.OFFERED, store.load()?.stage)
        store.move(AppUpdateStage.READY)
        // once the app itself is that version, nothing is offered any more
        assertNull(AppUpdateStore(memory, installedVersionCode = 32, now = { clock }).load())
        assertNull(store.load())
    }
}
