package com.takohi.sanctuary.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.takohi.sanctuary.R
import com.takohi.sanctuary.core.Prefs
import com.takohi.sanctuary.core.Vault
import com.takohi.sanctuary.managers.VaultManager
import com.takohi.sanctuary.ui.screens.AppsScreen
import com.takohi.sanctuary.ui.screens.HelpScreen
import com.takohi.sanctuary.ui.screens.HomeScreen
import com.takohi.sanctuary.ui.screens.OnboardingScreen
import com.takohi.sanctuary.ui.screens.ProtectionsScreen
import com.takohi.sanctuary.ui.screens.SettingsScreen
import com.takohi.sanctuary.ui.screens.TutorialScreen
import com.takohi.sanctuary.ui.theme.SanctuaryTheme

enum class Tab(val label: Int, val icon: ImageVector) {
    HOME(R.string.tab_home, Icons.Outlined.Home),
    APPS(R.string.tab_apps, Icons.Outlined.Apps),
    PROTECTIONS(R.string.tab_protections, Icons.Outlined.Shield),
    SETTINGS(R.string.tab_settings, Icons.Outlined.Settings),
}

/** Écran principal, ouvert depuis le coffre (icône avec la mallette). */
class MainActivity : ComponentActivity() {
    private val exitReceiver = object : BroadcastReceiver() {
        override fun onReceive(c: Context, i: Intent) = finishAffinity()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val vault = Vault(this)
        if (!vault.isProfileOwner) { // ouvert côté personnel par erreur
            startActivity(Intent(this, com.takohi.sanctuary.ui.welcome.WelcomeActivity::class.java))
            finish(); return
        }
        vault.prefs.edit().putBoolean(Prefs.IS_PROVISIONED, true).apply()
        com.takohi.sanctuary.core.CrossProfile.installInProfile(this)
        requestedTab = tabFrom(intent)
        enableEdgeToEdge()
        setContent { SanctuaryTheme { App(vault, requestedTab) { requestedTab = null } } }
    }

    /** Onglet demandé par un raccourci de l'icône, consommé une fois affiché. */
    private var requestedTab by mutableStateOf<Tab?>(null)

    private fun tabFrom(i: Intent?) = i?.getStringExtra(EXTRA_TAB)?.let { n -> Tab.entries.firstOrNull { it.name == n } }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        tabFrom(intent)?.let { requestedTab = it }
    }

    companion object { const val EXTRA_TAB = "tab" }

    override fun onResume() {
        super.onResume()
        // Ouvrir Sanctuary = avoir passé le code du coffre : on rend les apps (aussi au retour, si un verrouillage
        // a eu lieu en arrière-plan pendant que cet écran restait en mémoire).
        VaultManager(this).unlock()
    }

    override fun onStart() {
        super.onStart()
        LocalBroadcastManager.getInstance(this).registerReceiver(exitReceiver, IntentFilter(VaultManager.ACTION_EXIT))
    }

    override fun onStop() {
        super.onStop()
        LocalBroadcastManager.getInstance(this).unregisterReceiver(exitReceiver)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun App(vault: Vault, requested: Tab?, consumed: () -> Unit) {
    var onboarded by rememberSaveable { mutableStateOf(vault.prefs.getBoolean(Prefs.ONBOARDED, false)) }
    if (!onboarded) {
        OnboardingScreen(vault) {
            vault.prefs.edit().putBoolean(Prefs.ONBOARDED, true).apply()
            onboarded = true
        }
        return
    }
    var tab by rememberSaveable { mutableStateOf(requested ?: Tab.HOME) }
    var help by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(requested) { if (requested != null) { tab = requested; help = false; consumed() } }
    var tutorial by rememberSaveable { mutableStateOf(false) }
    if (tutorial) { TutorialScreen(onBack = { tutorial = false }); return }
    if (help) { HelpScreen(onBack = { help = false }, openTutorial = { tutorial = true }); return }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(if (tab == Tab.HOME) R.string.app_name else tab.label)) },
                actions = {
                    IconButton({ help = true }) { Icon(Icons.AutoMirrored.Outlined.HelpOutline, stringResource(R.string.help_title)) }
                },
            )
        },
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { t ->
                    NavigationBarItem(selected = tab == t, onClick = { tab = t },
                        icon = { Icon(t.icon, null) }, label = { Text(stringResource(t.label)) })
                }
            }
        },
    ) { pad ->
        val m = Modifier.padding(pad)
        when (tab) {
            Tab.HOME -> HomeScreen(vault, m, goTo = { tab = it }, openHelp = { help = true }, openTutorial = { tutorial = true })
            Tab.APPS -> AppsScreen(vault, m)
            Tab.PROTECTIONS -> ProtectionsScreen(vault, m)
            Tab.SETTINGS -> SettingsScreen(vault, m)
        }
    }
}
