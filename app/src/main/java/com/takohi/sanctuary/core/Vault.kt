package com.takohi.sanctuary.core

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.os.UserManager
import androidx.preference.PreferenceManager
import com.takohi.sanctuary.SanctuaryDeviceAdminReceiver

/** Accès commun au DevicePolicyManager et au composant administrateur du coffre. */
class Vault(context: Context) {
    val context: Context = context.applicationContext
    val dpm: DevicePolicyManager = SanctuaryDeviceAdminReceiver.devicePolicyManager(this.context)
    val admin: ComponentName = SanctuaryDeviceAdminReceiver.componentName(this.context)
    val prefs: SharedPreferences = PreferenceManager.getDefaultSharedPreferences(this.context)

    /** Vrai quand l'app tourne DANS le coffre (profil professionnel dont elle est propriétaire). */
    val isProfileOwner: Boolean get() = dpm.isProfileOwnerApp(context.packageName)

    /** Côté profil personnel : Android autorise-t-il la création d'un profil professionnel ? */
    val canCreateWorkProfile: Boolean
        get() = dpm.isProvisioningAllowed(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE)

    /** Nombre de profils de l'utilisateur (personnel + professionnels) visibles depuis ce profil. */
    val profileCount: Int
        get() = (context.getSystemService(Context.USER_SERVICE) as UserManager).userProfiles.size

    fun userRestriction(key: String): Boolean = dpm.getUserRestrictions(admin).getBoolean(key, false)

    fun setUserRestriction(key: String, on: Boolean) {
        if (on) dpm.addUserRestriction(admin, key) else dpm.clearUserRestriction(admin, key)
    }

    fun keyguardFeature(flags: Int): Boolean = dpm.getKeyguardDisabledFeatures(admin) and flags == flags

    fun setKeyguardFeature(flags: Int, on: Boolean) {
        val cur = dpm.getKeyguardDisabledFeatures(admin)
        dpm.setKeyguardDisabledFeatures(admin, if (on) cur or flags else cur and flags.inv())
    }

    /** Nom affiché du coffre (badge « professionnel », écrans système). */
    var name: String
        get() = prefs.getString(Prefs.VAULT_NAME, null) ?: "Sanctuary"
        set(value) {
            val v = value.trim().ifEmpty { "Sanctuary" }
            prefs.edit().putString(Prefs.VAULT_NAME, v).apply()
            dpm.setProfileName(admin, v)
            dpm.setOrganizationName(admin, v)
        }

    companion object {
        val sdk: Int get() = Build.VERSION.SDK_INT
    }
}

/** Clés des préférences, réunies ici pour éviter les fautes de frappe entre écrans. */
object Prefs {
    const val IS_LOCKED = "is_locked"
    const val IS_PROVISIONED = "is_provisioned"
    const val LOCK_MODE = "lock_mode"              // "hide" | "suspend"
    const val AUTO_RELOCK_MIN = "auto_relock_min"  // 0 = jamais
    const val LOCK_NOTIFICATION = "show_lock_notification"
    const val VAULT_NAME = "vault_name"
    const val ONBOARDED = "onboarded_v2"
    const val CONFIRM_LOCK = "confirm_lock"
}

enum class LockMode(val key: String) {
    /** Les apps disparaissent de l'écran d'accueil et ne tournent plus. */
    HIDE("hide"),
    /** Les apps restent visibles, grisées ; elles ne s'ouvrent plus et ne notifient plus. */
    SUSPEND("suspend");

    companion object {
        fun from(key: String?) = entries.firstOrNull { it.key == key } ?: HIDE
    }
}
