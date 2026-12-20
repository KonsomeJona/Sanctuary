package com.takohi.sanctuary.ui.welcome

import android.app.admin.DevicePolicyManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.content.pm.CrossProfileApps
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.UserManager
import android.provider.Settings
import android.text.format.Formatter
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.PhonelinkErase
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.takohi.sanctuary.R
import com.takohi.sanctuary.SanctuaryDeviceAdminReceiver
import com.takohi.sanctuary.core.Prefs
import com.takohi.sanctuary.core.Vault
import com.takohi.sanctuary.ui.MainActivity
import com.takohi.sanctuary.ui.components.CheckListArt
import com.takohi.sanctuary.ui.components.FindItArt
import com.takohi.sanctuary.ui.components.HowItWorksArt
import com.takohi.sanctuary.ui.components.LockArt
import com.takohi.sanctuary.ui.components.ProblemScreen
import com.takohi.sanctuary.ui.components.ShortcutsArt
import com.takohi.sanctuary.ui.components.StepsArt
import com.takohi.sanctuary.ui.components.TwoSpacesArt
import com.takohi.sanctuary.ui.components.Wizard
import com.takohi.sanctuary.ui.components.WizardPage
import com.takohi.sanctuary.ui.theme.SanctuaryTheme

/**
 * Point d'entrée. Dans le coffre : ouvre directement l'app. Côté personnel : explique ce qu'est un profil
 * professionnel et ce que Sanctuary en fait, vérifie qu'Android autorise sa création (et, sinon, dit
 * précisément pourquoi et quoi faire), puis lance la création.
 */
class WelcomeActivity : ComponentActivity() {
    /** Ce que voit l'utilisateur. Les causes de refus sont distinguées pour donner la bonne explication. */
    enum class State { INTRO, EXISTING_PROFILE, UNSUPPORTED, RESTRICTED, REFUSED, ALREADY, FAILED, STARTED }

    private var state by mutableStateOf(State.INTRO)
    private var resumes by mutableIntStateOf(0)

    private val provision = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
        state = if (r.resultCode == RESULT_OK) State.STARTED else State.FAILED
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Vault(this).isProfileOwner) {
            startActivity(Intent(this, MainActivity::class.java))
            finish(); return
        }
        savedInstanceState?.getString(KEY_STATE)?.let { state = State.valueOf(it) } ?: run { state = diagnose() }
        enableEdgeToEdge()
        setContent {
            SanctuaryTheme {
                Surface(Modifier.fillMaxSize()) {
                    Column(Modifier.safeDrawingPadding()) { Screen(state) }
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_STATE, state.name)
    }

    override fun onResume() {
        super.onResume()
        // Au retour des paramètres (profil supprimé, place libérée…), on refait le diagnostic.
        resumes++ // recalcule l'espace libre affiché
        when (state) {
            State.INTRO, State.FAILED -> {}
            State.STARTED -> if (hasVault()) state = State.ALREADY
            else -> state = diagnose()
        }
    }

    /** Pourquoi Android accepterait ou refuserait un profil professionnel ici. */
    private fun diagnose(): State {
        val vault = Vault(this)
        val um = getSystemService(UserManager::class.java)
        return when {
            hasVault() -> State.ALREADY
            vault.canCreateWorkProfile -> State.INTRO
            !packageManager.hasSystemFeature(PackageManager.FEATURE_MANAGED_USERS) -> State.UNSUPPORTED
            um.hasUserRestriction(UserManager.DISALLOW_ADD_MANAGED_PROFILE) -> State.RESTRICTED
            vault.profileCount > 1 -> State.EXISTING_PROFILE
            else -> State.REFUSED
        }
    }

    /** Le profil où Sanctuary est déjà installé (Android 9+), donc le coffre s'il existe. */
    private fun ourVaultProfile(): android.os.UserHandle? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P)
        getSystemService(CrossProfileApps::class.java)?.targetUserProfiles?.firstOrNull() else null

    /** Le coffre existe-t-il déjà ? Avant Android 9, seule la mémoire de cette copie peut le dire. */
    private fun hasVault() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) ourVaultProfile() != null
        else Vault(this).prefs.getBoolean(Prefs.IS_PROVISIONED, false)

    @Composable
    private fun Screen(s: State) {
        val freeSpace = remember(resumes) { Formatter.formatShortFileSize(this, Environment.getDataDirectory().usableSpace) }
        val privateSpaceTip = if (Build.VERSION.SDK_INT >= 35) stringResource(R.string.w_tip_private_space) else null
        when (s) {
            State.INTRO -> Wizard(introPages(), R.string.w_create, ::startProvisioning)
            State.EXISTING_PROFILE -> ProblemScreen(Icons.Outlined.Work, true,
                stringResource(R.string.w_existing_title), stringResource(R.string.w_existing_what),
                stringResource(R.string.w_existing_why), stringResource(R.string.w_existing_todo), privateSpaceTip,
                actions = listOf(
                    stringResource(R.string.w_open_accounts) to { openSettings(Settings.ACTION_SYNC_SETTINGS) },
                    stringResource(R.string.w_check_again) to { state = diagnose() },
                    stringResource(R.string.w_uninstall) to ::uninstall,
                ))
            State.UNSUPPORTED -> ProblemScreen(Icons.Outlined.PhonelinkErase, true,
                stringResource(R.string.w_unsupported_title), stringResource(R.string.w_unsupported_what),
                stringResource(R.string.w_unsupported_why), stringResource(R.string.w_unsupported_todo), privateSpaceTip,
                actions = listOf(stringResource(R.string.w_uninstall) to ::uninstall))
            State.RESTRICTED -> ProblemScreen(Icons.Outlined.AdminPanelSettings, true,
                stringResource(R.string.w_restricted_title), stringResource(R.string.w_restricted_what),
                stringResource(R.string.w_restricted_why), stringResource(R.string.w_restricted_todo),
                actions = listOf(stringResource(R.string.w_check_again) to { state = diagnose() },
                    stringResource(R.string.w_uninstall) to ::uninstall))
            State.REFUSED -> ProblemScreen(Icons.Outlined.Block, true,
                stringResource(R.string.w_refused_title), stringResource(R.string.w_refused_what),
                stringResource(R.string.w_refused_why), stringResource(R.string.w_refused_todo),
                actions = listOf(stringResource(R.string.w_check_again) to { state = diagnose() },
                    stringResource(R.string.w_uninstall) to ::uninstall))
            State.FAILED -> ProblemScreen(Icons.Outlined.ErrorOutline, true,
                stringResource(R.string.w_failed_title), stringResource(R.string.w_failed_what),
                stringResource(R.string.w_failed_why, freeSpace), stringResource(R.string.w_failed_todo),
                actions = listOf(stringResource(R.string.w_try_again) to ::startProvisioning,
                    stringResource(R.string.w_open_storage) to { openSettings(Settings.ACTION_INTERNAL_STORAGE_SETTINGS) }))
            State.STARTED -> ProblemScreen(Icons.Outlined.HourglassTop, false,
                stringResource(R.string.w_started_title), stringResource(R.string.w_started_what), null,
                stringResource(R.string.w_started_todo), waiting = true,
                art = { Spacer(Modifier.height(16.dp)); FindItArt(stringResource(R.string.w_work_tab)) },
                actions = listOf(stringResource(R.string.w_close) to ::finishAffinity))
            State.ALREADY -> ProblemScreen(Icons.Outlined.CheckCircle, false,
                stringResource(R.string.w_already_title), stringResource(R.string.w_already_what), null,
                stringResource(R.string.w_already_todo),
                art = { Spacer(Modifier.height(16.dp)); FindItArt(stringResource(R.string.w_work_tab)) },
                actions = buildList {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) add(stringResource(R.string.w_open_vault) to ::openVault)
                    add(stringResource(R.string.w_uninstall) to ::uninstall)
                })
        }
    }

    @Composable
    private fun introPages(): List<WizardPage> {
        val personal = stringResource(R.string.w_art_personal)
        val sanctuary = stringResource(R.string.app_name)
        val android = stringResource(R.string.w_art_android)
        val advantages = listOf(R.string.w_adv1, R.string.w_adv2, R.string.w_adv3, R.string.w_adv4, R.string.w_adv5, R.string.w_adv6)
            .map { stringResource(it) }
        val shortcuts = listOf(R.string.sc_art_tile, R.string.sc_art_longpress, R.string.sc_art_notif, R.string.sc_art_timer)
            .map { stringResource(it) }
        val steps = listOf(R.string.w_step1, R.string.w_step2, R.string.w_step3).map { stringResource(it) }
        return listOf(
            WizardPage(R.string.w_p1_title, R.string.w_p1_body, { TwoSpacesArt(personal, sanctuary, it) }),
            WizardPage(R.string.w_how_title, R.string.w_how_body, { HowItWorksArt(personal, sanctuary, android, it) }),
            WizardPage(R.string.w_why_title, R.string.w_why_body, { }, extra = { CheckListArt(advantages, it) }),
            WizardPage(R.string.w_p2_title, R.string.w_p2_body, { LockArt() }),
            WizardPage(R.string.w_sc_title, R.string.w_sc_body, { ShortcutsArt(shortcuts) }),
            WizardPage(R.string.w_before_title, R.string.w_before_body, { StepsArt(steps) }),
        )
    }

    private fun startProvisioning() {
        val i = Intent(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE)
            .putExtra(DevicePolicyManager.EXTRA_PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME,
                SanctuaryDeviceAdminReceiver.componentName(this))
            .putExtra(DevicePolicyManager.EXTRA_PROVISIONING_LEAVE_ALL_SYSTEM_APPS_ENABLED, true)
            .putExtra(DevicePolicyManager.EXTRA_PROVISIONING_SKIP_ENCRYPTION, true)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            i.putExtra(DevicePolicyManager.EXTRA_PROVISIONING_SKIP_USER_CONSENT, true)
        // Android 13+ veut d'abord mettre à jour son module de gestion (« role holder ») ; si la mise à jour échoue
        // (hors ligne, pas de Play), la création s'arrête avec « Can't set up device » sauf si on autorise le hors ligne.
        // Mesuré le 2026-12-20 sur émulateur Android 14 : « allow offline provisioning is false » -> échec.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            i.putExtra(DevicePolicyManager.EXTRA_PROVISIONING_ALLOW_OFFLINE, true)
        try { provision.launch(i) } catch (e: Exception) { state = State.FAILED }
    }

    private fun openVault() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val user = ourVaultProfile() ?: return
        runCatching {
            getSystemService(CrossProfileApps::class.java)
                .startMainActivity(ComponentName(this, WelcomeActivity::class.java), user)
        }
    }

    private fun openSettings(action: String) {
        try { startActivity(Intent(action)) } catch (e: ActivityNotFoundException) { startActivity(Intent(Settings.ACTION_SETTINGS)) }
    }

    private fun uninstall() {
        startActivity(Intent(Intent.ACTION_DELETE, Uri.parse("package:$packageName")))
    }

    private companion object { const val KEY_STATE = "state" }
}
