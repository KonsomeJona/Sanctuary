package com.takohi.sanctuary.core

import android.app.Activity
import android.app.StatusBarManager
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.CrossProfileApps
import android.content.pm.PackageManager
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import android.os.UserManager
import android.widget.Toast
import com.takohi.sanctuary.R
import com.takohi.sanctuary.managers.VaultManager
import com.takohi.sanctuary.receivers.LockTileService

/**
 * Pont entre les deux copies de Sanctuary (personnelle et profil).
 *
 * Android n'affiche dans le volet que les tuiles du profil personnel : la tuile « Verrouiller » est donc celle de
 * la copie personnelle, qui n'a aucun pouvoir sur le profil. Elle envoie l'action [ACTION_LOCK], qu'Android fait
 * passer au profil grâce au filtre posé par le propriétaire du profil. Dans l'autre sens, la liste de contrôle du
 * profil demande à la copie personnelle d'ajouter la tuile ([ACTION_ADD_TILE]).
 * Chaque cible n'est activée que du côté où elle a un sens, pour qu'Android ne propose jamais de choisir entre les deux.
 */
object CrossProfile {
    const val ACTION_LOCK = "me.takohi.sanctuary.action.LOCK"
    const val ACTION_ADD_TILE = "me.takohi.sanctuary.action.ADD_TILE"

    /** Côté profil (propriétaire) : filtres de passage et cible de verrouillage. Sans effet s'il échoue. */
    fun installInProfile(ctx: Context) = runCatching {
        val vault = Vault(ctx)
        if (!vault.isProfileOwner) return@runCatching
        vault.dpm.clearCrossProfileIntentFilters(vault.admin)
        vault.dpm.addCrossProfileIntentFilter(vault.admin, filter(ACTION_LOCK), DevicePolicyManager.FLAG_PARENT_CAN_ACCESS_MANAGED)
        vault.dpm.addCrossProfileIntentFilter(vault.admin, filter(ACTION_ADD_TILE), DevicePolicyManager.FLAG_MANAGED_CAN_ACCESS_PARENT)
        enable(ctx, LockFromPersonalActivity::class.java, true)
        enable(ctx, AddTileActivity::class.java, false)
    }

    /** Côté personnel : seule la cible « ajouter la tuile » est active. */
    fun installInPersonal(ctx: Context) = runCatching {
        enable(ctx, LockFromPersonalActivity::class.java, false)
        enable(ctx, AddTileActivity::class.java, true)
    }

    /** Un profil Sanctuary existe-t-il à côté de ce profil personnel ? */
    fun hasProfile(ctx: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P)
            ctx.getSystemService(CrossProfileApps::class.java)?.targetUserProfiles?.isNotEmpty() == true
        else (ctx.getSystemService(Context.USER_SERVICE) as UserManager).userProfiles.size > 1

    fun lockIntent() = Intent(ACTION_LOCK).addCategory(Intent.CATEGORY_DEFAULT).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    private fun filter(action: String) = IntentFilter(action).apply { addCategory(Intent.CATEGORY_DEFAULT) }

    private fun enable(ctx: Context, cls: Class<*>, on: Boolean) = ctx.packageManager.setComponentEnabledSetting(
        ComponentName(ctx, cls),
        if (on) PackageManager.COMPONENT_ENABLED_STATE_ENABLED else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
        PackageManager.DONT_KILL_APP)
}

/** Reçoit, dans le profil, la demande de verrouillage venue de la tuile personnelle. */
class LockFromPersonalActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Vault(this).isProfileOwner) VaultManager(this).lock { finish() } else finish()
    }
}

/** Reçoit, côté personnel, la demande d'ajout de la tuile venue de la liste de contrôle du profil. */
class AddTileActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) { refused(); return }
        val sbm = getSystemService(StatusBarManager::class.java) ?: run { refused(); return }
        runCatching {
            sbm.requestAddTileService(ComponentName(this, LockTileService::class.java), getString(R.string.tile_lock),
                Icon.createWithResource(this, R.drawable.baseline_lock_24), mainExecutor) { r ->
                if (r < 0) Toast.makeText(this, R.string.chk_tile_refused, Toast.LENGTH_LONG).show()
                finish()
            }
        }.onFailure { refused() }
    }

    private fun refused() {
        Toast.makeText(this, R.string.chk_tile_refused, Toast.LENGTH_LONG).show(); finish()
    }
}
