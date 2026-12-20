package com.takohi.sanctuary.policy

import android.app.admin.DevicePolicyManager.KEYGUARD_DISABLE_FACE
import android.app.admin.DevicePolicyManager.KEYGUARD_DISABLE_FINGERPRINT
import android.app.admin.DevicePolicyManager.KEYGUARD_DISABLE_IRIS
import android.app.admin.DevicePolicyManager.KEYGUARD_DISABLE_UNREDACTED_NOTIFICATIONS
import android.os.UserManager
import androidx.annotation.StringRes
import com.takohi.sanctuary.R
import com.takohi.sanctuary.core.Vault

/** Familles de protections, dans l'ordre d'affichage. */
enum class PolicyCategory(@StringRes val title: Int, @StringRes val intro: Int) {
    PRIVACY(R.string.cat_privacy, R.string.cat_privacy_intro),
    SHARING(R.string.cat_sharing, R.string.cat_sharing_intro),
    LOCKSCREEN(R.string.cat_lockscreen, R.string.cat_lockscreen_intro),
    APPS(R.string.cat_apps, R.string.cat_apps_intro),
}

/**
 * Une protection du coffre : ce qu'elle fait (title/explanation), son effet secondaire éventuel (caveat),
 * la version d'Android minimale et la façon de la lire/écrire via le DevicePolicyManager.
 * `recommended` = activée par le bouton « Appliquer les protections conseillées ».
 */
class Policy(
    val id: String,
    val category: PolicyCategory,
    @StringRes val title: Int,
    @StringRes val explanation: Int,
    @StringRes val caveat: Int? = null,
    val minSdk: Int = 24,
    val recommended: Boolean = false,
    val read: (Vault) -> Boolean,
    val write: (Vault, Boolean) -> Unit,
    /** Dernière version où Android accepte encore la règle d'un profil personnel. */
    val maxSdk: Int = Int.MAX_VALUE,
) {
    fun available(sdk: Int = Vault.sdk) = sdk in minSdk..maxSdk

    /** Lecture qui ne plante pas si une surcouche du fabricant refuse l'appel. */
    /** Android a retiré cette règle aux profils personnels sur cette version : on ne la montre pas. */
    fun retiredHere(sdk: Int = Vault.sdk) = sdk > maxSdk

    fun readSafe(v: Vault) = runCatching { read(v) }.getOrDefault(false)
}

/** Android 11+ réserve certaines restrictions aux appareils d'entreprise : on les cache au-delà. */
private fun Policy.withMaxSdk(max: Int) = Policy(id, category, title, explanation, caveat, minSdk, recommended, read, write, max)

private fun restriction(
    id: String, cat: PolicyCategory, key: String, @StringRes t: Int, @StringRes e: Int,
    @StringRes c: Int? = null, minSdk: Int = 24, rec: Boolean = false,
) = Policy(id, cat, t, e, c, minSdk, rec, { it.userRestriction(key) }, { v, on -> v.setUserRestriction(key, on) })

private fun keyguard(
    id: String, flags: Int, @StringRes t: Int, @StringRes e: Int, @StringRes c: Int? = null,
    minSdk: Int = 24, rec: Boolean = false,
) = Policy(id, PolicyCategory.LOCKSCREEN, t, e, c, minSdk, rec,
    { it.keyguardFeature(flags) }, { v, on -> v.setKeyguardFeature(flags, on) })

object Policies {
    val all: List<Policy> = listOf(
        // Vie privée
        Policy("camera", PolicyCategory.PRIVACY, R.string.p_camera, R.string.p_camera_d, R.string.p_camera_c,
            read = { it.dpm.getCameraDisabled(it.admin) }, write = { v, on -> v.dpm.setCameraDisabled(v.admin, on) }),
        restriction("microphone", PolicyCategory.PRIVACY, UserManager.DISALLOW_UNMUTE_MICROPHONE,
            R.string.p_microphone, R.string.p_microphone_d, R.string.p_microphone_c).withMaxSdk(29),
        restriction("location", PolicyCategory.PRIVACY, UserManager.DISALLOW_SHARE_LOCATION,
            R.string.p_location, R.string.p_location_d, R.string.p_location_c),
        Policy("screenshots", PolicyCategory.PRIVACY, R.string.p_screenshots, R.string.p_screenshots_d,
            R.string.p_screenshots_c, recommended = true,
            read = { it.dpm.getScreenCaptureDisabled(it.admin) },
            write = { v, on -> v.dpm.setScreenCaptureDisabled(v.admin, on) }),
        restriction("contentCapture", PolicyCategory.PRIVACY, UserManager.DISALLOW_CONTENT_CAPTURE,
            R.string.p_contentCapture, R.string.p_contentCapture_d, minSdk = 29, rec = true),
        restriction("contentSuggestions", PolicyCategory.PRIVACY, UserManager.DISALLOW_CONTENT_SUGGESTIONS,
            R.string.p_contentSuggestions, R.string.p_contentSuggestions_d, minSdk = 29, rec = true),
        restriction("autofill", PolicyCategory.PRIVACY, UserManager.DISALLOW_AUTOFILL,
            R.string.p_autofill, R.string.p_autofill_d, R.string.p_autofill_c, minSdk = 26),

        // Partage entre le coffre et le profil personnel
        restriction("copyPaste", PolicyCategory.SHARING, UserManager.DISALLOW_CROSS_PROFILE_COPY_PASTE,
            R.string.p_copyPaste, R.string.p_copyPaste_d, R.string.p_copyPaste_c, rec = true),
        restriction("shareInto", PolicyCategory.SHARING, UserManager.DISALLOW_SHARE_INTO_MANAGED_PROFILE,
            R.string.p_shareInto, R.string.p_shareInto_d, minSdk = 28),
        Policy("callerId", PolicyCategory.SHARING, R.string.p_callerId, R.string.p_callerId_d, recommended = true,
            read = { it.dpm.getCrossProfileCallerIdDisabled(it.admin) },
            write = { v, on -> v.dpm.setCrossProfileCallerIdDisabled(v.admin, on) }),
        Policy("contactsSearch", PolicyCategory.SHARING, R.string.p_contactsSearch, R.string.p_contactsSearch_d,
            recommended = true,
            read = { it.dpm.getCrossProfileContactsSearchDisabled(it.admin) },
            write = { v, on -> v.dpm.setCrossProfileContactsSearchDisabled(v.admin, on) }),
        Policy("bluetoothContacts", PolicyCategory.SHARING, R.string.p_bluetoothContacts, R.string.p_bluetoothContacts_d,
            recommended = true,
            read = { it.dpm.getBluetoothContactSharingDisabled(it.admin) },
            write = { v, on -> v.dpm.setBluetoothContactSharingDisabled(v.admin, on) }),
        restriction("bluetoothSharing", PolicyCategory.SHARING, UserManager.DISALLOW_BLUETOOTH_SHARING,
            R.string.p_bluetoothSharing, R.string.p_bluetoothSharing_d, minSdk = 26),
        restriction("printing", PolicyCategory.SHARING, UserManager.DISALLOW_PRINTING,
            R.string.p_printing, R.string.p_printing_d, minSdk = 28),

        Policy("keyboards", PolicyCategory.PRIVACY, R.string.p_keyboards, R.string.p_keyboards_d, R.string.p_keyboards_c,
            read = { it.dpm.getPermittedInputMethods(it.admin) != null },
            write = { v, on -> v.dpm.setPermittedInputMethods(v.admin, if (on) emptyList() else null) }),
        Policy("accessibility", PolicyCategory.PRIVACY, R.string.p_accessibility, R.string.p_accessibility_d,
            R.string.p_accessibility_c,
            read = { it.dpm.getPermittedAccessibilityServices(it.admin) != null },
            write = { v, on -> v.dpm.setPermittedAccessibilityServices(v.admin, if (on) emptyList() else null) }),

        // Écran de verrouillage
        keyguard("trustAgents", android.app.admin.DevicePolicyManager.KEYGUARD_DISABLE_TRUST_AGENTS,
            R.string.p_trustAgents, R.string.p_trustAgents_d, R.string.p_trustAgents_c),
        keyguard("lockNotifications", KEYGUARD_DISABLE_UNREDACTED_NOTIFICATIONS,
            R.string.p_lockNotifications, R.string.p_lockNotifications_d, rec = true),
        keyguard("noFingerprint", KEYGUARD_DISABLE_FINGERPRINT,
            R.string.p_noFingerprint, R.string.p_noFingerprint_d, R.string.p_noFingerprint_c),
        keyguard("noFaceIris", KEYGUARD_DISABLE_FACE or KEYGUARD_DISABLE_IRIS,
            R.string.p_noFaceIris, R.string.p_noFaceIris_d, R.string.p_noFingerprint_c, minSdk = 28),

        // Applications
        restriction("installApps", PolicyCategory.APPS, UserManager.DISALLOW_INSTALL_APPS,
            R.string.p_installApps, R.string.p_installApps_d, R.string.p_installApps_c),
        restriction("unknownSources", PolicyCategory.APPS, UserManager.DISALLOW_INSTALL_UNKNOWN_SOURCES,
            R.string.p_unknownSources, R.string.p_unknownSources_d, rec = true),
        restriction("uninstallApps", PolicyCategory.APPS, UserManager.DISALLOW_UNINSTALL_APPS,
            R.string.p_uninstallApps, R.string.p_uninstallApps_d),
        restriction("modifyAccounts", PolicyCategory.APPS, UserManager.DISALLOW_MODIFY_ACCOUNTS,
            R.string.p_modifyAccounts, R.string.p_modifyAccounts_d, R.string.p_modifyAccounts_c),
        restriction("debugging", PolicyCategory.APPS, UserManager.DISALLOW_DEBUGGING_FEATURES,
            R.string.p_debugging, R.string.p_debugging_d, rec = true),
        restriction("credentials", PolicyCategory.APPS, UserManager.DISALLOW_CONFIG_CREDENTIALS,
            R.string.p_credentials, R.string.p_credentials_d),
    )

    fun byCategory(): Map<PolicyCategory, List<Policy>> = all.filterNot { it.retiredHere() }.groupBy { it.category }

    /** Active toutes les protections conseillées disponibles sur cette version d'Android. Renvoie le nombre activé. */
    fun applyRecommended(v: Vault): Int = all.filter { it.recommended && it.available() }
        .count { p -> runCatching { if (p.read(v)) false else { p.write(v, true); true } }.getOrDefault(false) }
}
