package com.takohi.sanctuary.managers

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import android.webkit.WebView
import android.widget.Toast
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.takohi.sanctuary.R
import com.takohi.sanctuary.core.LockMode
import com.takohi.sanctuary.core.Prefs
import com.takohi.sanctuary.core.Vault
import com.takohi.sanctuary.database.SanctuaryDatabase
import com.takohi.sanctuary.database.synchronizeLocked
import com.takohi.sanctuary.database.vaultMutex
import kotlinx.coroutines.sync.withLock
import com.takohi.sanctuary.receivers.LockVaultReceiver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Verrouillage du coffre : masque (ou met en pause) les apps du profil puis verrouille le profil.
 * Le déverrouillage a lieu quand l'utilisateur rouvre Sanctuary (il a donc passé le code du coffre).
 */
class VaultManager(context: Context) {
    private val vault = Vault(context)
    private val ctx = vault.context

    val isLocked: Boolean get() = vault.prefs.getBoolean(Prefs.IS_LOCKED, false)
    val lockMode: LockMode get() = LockMode.from(vault.prefs.getString(Prefs.LOCK_MODE, null))

    /**
     * Paquets jamais masqués : Sanctuary, le fournisseur WebView (le masquer casse les autres apps), le clavier actif
     * et le VPN imposé. Chrome n'est protégé que lorsqu'il sert de WebView (Android 7 à 9).
     */
    fun protectedPackages(): Set<String> {
        val s = mutableSetOf(ctx.packageName, "com.google.android.webview")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WebView.getCurrentWebViewPackage()?.packageName?.let { s += it }
        else s += "com.android.chrome"
        android.provider.Settings.Secure.getString(ctx.contentResolver, android.provider.Settings.Secure.DEFAULT_INPUT_METHOD)
            ?.substringBefore('/')?.let { s += it }
        runCatching { vault.dpm.getAlwaysOnVpnPackage(vault.admin) }.getOrNull()?.let { s += it }
        return s
    }

    /** Verrouille. `done` est appelé une fois les apps masquées (sert au récepteur pour finir son goAsync). */
    fun lock(done: () -> Unit = {}) {
        // Ne pas re-verrouiller : la liste des apps visibles serait perdue.
        if (isLocked || !vault.isProfileOwner) { done(); return }
        LocalBroadcastManager.getInstance(ctx).sendBroadcast(Intent(ACTION_EXIT))
        val mode = lockMode
        vault.prefs.edit().putBoolean(Prefs.IS_LOCKED, true).putString(KEY_LOCKED_WITH, mode.key).apply()
        cancelAutoRelock()
        NotificationManager(ctx).showLockNotification(false)
        Toast.makeText(ctx, if (mode == LockMode.HIDE) R.string.toast_locked_hidden else R.string.toast_locked_paused,
            Toast.LENGTH_SHORT).show()

        CoroutineScope(Dispatchers.IO).launch {
          try { vaultMutex.withLock {
            synchronizeLocked(ctx)
            val skip = protectedPackages()
            val pkgs = SanctuaryDatabase.getInstance(ctx).applicationDao().getVisibleOnly()
                .map { it.packageName }.filter { it !in skip }
            when (mode) {
                LockMode.HIDE -> pkgs.forEach { vault.dpm.setApplicationHidden(vault.admin, it, true) }
                LockMode.SUSPEND -> vault.dpm.setPackagesSuspended(vault.admin, pkgs.toTypedArray(), true)
            }
            lockProfile()
          } } finally { withContext(Dispatchers.Main) { done() } }
        }
    }

    /**
     * Verrouille le coffre. Avec un code propre au coffre (Android 9+ le dit), Android 8+ peut aussi retirer la clé de
     * chiffrement de la mémoire : les données redeviennent illisibles jusqu'au code. Sinon, verrouillage simple.
     */
    private fun lockProfile() {
        val separate = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && !vault.dpm.isUsingUnifiedPassword(vault.admin)
        if (separate) runCatching {
            vault.dpm.lockNow(android.app.admin.DevicePolicyManager.FLAG_EVICT_CREDENTIAL_ENCRYPTION_KEY); return
        }
        vault.dpm.lockNow()
    }

    fun unlock() {
        if (!vault.isProfileOwner) return
        if (!isLocked) { scheduleAutoRelock(); return }
        val mode = LockMode.from(vault.prefs.getString(KEY_LOCKED_WITH, null))
        CoroutineScope(Dispatchers.IO).launch { vaultMutex.withLock {
            val pkgs = SanctuaryDatabase.getInstance(ctx).applicationDao().getVisibleOnly().map { it.packageName }
            when (mode) {
                LockMode.HIDE -> pkgs.forEach { vault.dpm.setApplicationHidden(vault.admin, it, false) }
                LockMode.SUSPEND -> vault.dpm.setPackagesSuspended(vault.admin, pkgs.toTypedArray(), false)
            }
            vault.prefs.edit().putBoolean(Prefs.IS_LOCKED, false).apply()
            withContext(Dispatchers.Main) {
                Toast.makeText(ctx, R.string.toast_unlocked, Toast.LENGTH_SHORT).show()
                scheduleAutoRelock()
                NotificationManager(ctx).showLockNotification(vault.prefs.getBoolean(Prefs.LOCK_NOTIFICATION, false))
            }
        } }
    }

    /** Re-verrouillage automatique N minutes après l'ouverture (0 = désactivé). Alarme non exacte : aucune permission. */
    fun scheduleAutoRelock() {
        val min = vault.prefs.getInt(Prefs.AUTO_RELOCK_MIN, 0)
        cancelAutoRelock()
        if (min <= 0) return
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, SystemClock.elapsedRealtime() + min * 60_000L, relockIntent())
    }

    fun cancelAutoRelock() {
        (ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(relockIntent())
    }

    private fun relockIntent(): PendingIntent = PendingIntent.getBroadcast(
        ctx, 7, Intent(ctx, LockVaultReceiver::class.java),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )

    companion object {
        const val ACTION_EXIT = "com.takohi.sanctuary.EXIT"
        private const val KEY_LOCKED_WITH = "locked_with"
    }
}
