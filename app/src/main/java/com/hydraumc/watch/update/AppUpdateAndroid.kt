// =============================================================================
// HYDRA-UMC-WATCH - app/src/main/java/com/hydraumc/watch/update/AppUpdateAndroid.kt
// Copyright (C) 2026 JuanenRac (Electro Hobby 3D) <electrohobby3d@gmail.com>
// GPL-3.0 - see LICENSE
//
// The Android side of the update that comes through the phone (AppUpdate.kt): receiving the file, reading its certificate and handing it to the package
// installer of the system. Not tried on a real watch.
// =============================================================================
package com.hydraumc.watch.update

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.os.Build
import com.hydraumc.watch.BuildConfig
import com.hydraumc.watch.transport.SharedPrefsKeyValueStore
import java.io.File
import java.io.InputStream
import java.security.MessageDigest

/** Sent inside the app whenever the state of the update changes, so the screen reads it again. */
const val ACTION_APP_UPDATE_CHANGED = "com.hydraumc.watch.APP_UPDATE_CHANGED"

object AppUpdateAndroid {
    fun store(context: Context): AppUpdateStore =
        AppUpdateStore(SharedPrefsKeyValueStore(context, AppUpdateStore.STORE_NAME), BuildConfig.VERSION_CODE.toLong())

    fun apkFile(context: Context): File = File(File(context.cacheDir, "updates").apply { mkdirs() }, "HYDRA-UMC-WATCH-update.apk")

    fun changed(context: Context) = context.sendBroadcast(Intent(ACTION_APP_UPDATE_CHANGED).setPackage(context.packageName))

    /**
     * Writes what the phone sends into the cache and keeps it only when it passes every check ([AppUpdateGate.verify]). Returns whether it is ready to install.
     * A file nobody asked for is not read.
     */
    fun receive(context: Context, input: InputStream): Boolean {
        val store = store(context)
        val status = store.load()?.takeIf { it.stage == AppUpdateStage.WAITING } ?: return false
        val file = apkFile(context)
        val ok = runCatching {
            val digest = MessageDigest.getInstance("SHA-256")
            var received = 0L
            file.outputStream().use { output ->
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                while (true) {
                    val read = input.read(buffer)
                    if (read == -1) break
                    received += read
                    check(received <= status.offer.size) { "longer than announced" }
                    output.write(buffer, 0, read)
                    digest.update(buffer, 0, read)
                }
            }
            val sha256 = digest.digest().joinToString("") { "%02x".format(it) }
            received == status.offer.size && AppUpdateGate.verify(status.offer, sha256, facts(context, file), installed(context)) == ApkVerdict.OK
        }.getOrDefault(false)
        if (!ok) file.delete()
        store.move(if (ok) AppUpdateStage.READY else AppUpdateStage.FAILED)
        changed(context)
        return ok
    }

    private fun facts(context: Context, apk: File): ApkFacts? =
        context.packageManager.getPackageArchiveInfo(apk.absolutePath, PackageManager.GET_SIGNING_CERTIFICATES)?.let(::factsOf)

    private fun installed(context: Context): ApkFacts =
        factsOf(context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES))

    private fun factsOf(info: PackageInfo): ApkFacts = ApkFacts(
        packageName = info.packageName,
        versionCode = info.longVersionCode,
        signerSha256 = info.signingInfo?.apkContentsSigners.orEmpty().map { certificate ->
            MessageDigest.getInstance("SHA-256").digest(certificate.toByteArray()).joinToString("") { "%02x".format(it) }
        }.toSet(),
    )

    /** Hands the verified file to the installer of the system, which asks the person. Returns false when it could not be handed over. */
    fun install(context: Context): Boolean = runCatching {
        val file = apkFile(context)
        check(file.isFile)
        val installer = context.packageManager.packageInstaller
        val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)
        params.setAppPackageName(context.packageName)
        val id = installer.createSession(params)
        installer.openSession(id).use { session ->
            session.openWrite("update.apk", 0, file.length()).use { output ->
                file.inputStream().use { it.copyTo(output) }
                session.fsync(output)
            }
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0)
            val result = PendingIntent.getBroadcast(context, id, Intent(context, AppUpdateInstallReceiver::class.java), flags)
            session.commit(result.intentSender)
        }
        true
    }.getOrDefault(false)
}

/** What the system says of the installation: it first asks to show its confirmation to the person; a refusal leaves the update to be tried again. */
class AppUpdateInstallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                @Suppress("DEPRECATION")
                val confirm = intent.getParcelableExtra<Intent>(Intent.EXTRA_INTENT) ?: return
                runCatching { context.startActivity(confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            }
            // a finished installation replaces the app: nothing left to do
            PackageInstaller.STATUS_SUCCESS -> Unit
            else -> {
                AppUpdateAndroid.store(context).move(AppUpdateStage.FAILED)
                AppUpdateAndroid.changed(context)
            }
        }
    }
}
