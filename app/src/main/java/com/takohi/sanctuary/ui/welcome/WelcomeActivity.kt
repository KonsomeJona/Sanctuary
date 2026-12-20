package com.takohi.sanctuary.ui.welcome

import android.app.admin.DevicePolicyManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.takohi.sanctuary.R
import com.takohi.sanctuary.SanctuaryDeviceAdminReceiver
import com.takohi.sanctuary.core.Prefs
import com.takohi.sanctuary.core.Vault
import com.takohi.sanctuary.ui.MainActivity
import com.takohi.sanctuary.ui.theme.SanctuaryTheme
import kotlinx.coroutines.launch

/**
 * Point d'entrée. Dans le coffre : ouvre directement l'app. Côté personnel : explique ce qu'est Sanctuary,
 * vérifie qu'Android autorise un profil professionnel, puis lance sa création.
 */
class WelcomeActivity : ComponentActivity() {
    private enum class State { INTRO, BLOCKED, ALREADY, FAILED, STARTED }

    private var state by mutableStateOf(State.INTRO)

    private val provision = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
        state = if (r.resultCode == RESULT_OK) State.STARTED else State.FAILED
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val vault = Vault(this)
        if (vault.isProfileOwner) {
            startActivity(Intent(this, MainActivity::class.java))
            finish(); return
        }
        state = when {
            vault.prefs.getBoolean(Prefs.IS_PROVISIONED, false) && vault.profileCount > 1 -> State.ALREADY
            !vault.canCreateWorkProfile -> State.BLOCKED
            else -> State.INTRO
        }
        enableEdgeToEdge()
        setContent {
            SanctuaryTheme {
                Surface(Modifier.fillMaxSize()) {
                    Column(Modifier.safeDrawingPadding()) {
                        when (state) {
                            State.INTRO -> Intro(onCreate = ::startProvisioning)
                            State.BLOCKED -> Message(Icons.Outlined.Block, R.string.w_blocked_title,
                                if (vault.profileCount > 1) R.string.w_blocked_existing else R.string.w_blocked_device,
                                primary = R.string.w_uninstall to ::uninstall)
                            State.ALREADY -> Message(Icons.Outlined.CheckCircle, R.string.w_already_title, R.string.w_already_body,
                                primary = R.string.w_uninstall to ::uninstall)
                            State.FAILED -> Message(Icons.Outlined.ErrorOutline, R.string.w_failed_title, R.string.w_failed_body,
                                primary = R.string.w_try_again to ::startProvisioning)
                            State.STARTED -> Message(Icons.Outlined.CheckCircle, R.string.w_started_title, R.string.w_started_body,
                                primary = R.string.w_close to ::finishAffinity)
                        }
                    }
                }
            }
        }
    }

    private fun startProvisioning() {
        val i = Intent(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE)
            .putExtra(DevicePolicyManager.EXTRA_PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME,
                SanctuaryDeviceAdminReceiver.componentName(this))
            .putExtra(DevicePolicyManager.EXTRA_PROVISIONING_LEAVE_ALL_SYSTEM_APPS_ENABLED, true)
            .putExtra(DevicePolicyManager.EXTRA_PROVISIONING_SKIP_ENCRYPTION, true)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            i.putExtra(DevicePolicyManager.EXTRA_PROVISIONING_SKIP_USER_CONSENT, true)
        try { provision.launch(i) } catch (e: Exception) { state = State.FAILED }
    }

    private fun uninstall() {
        startActivity(Intent(Intent.ACTION_DELETE, Uri.parse("package:$packageName")))
    }
}

private data class Page(val icon: ImageVector, val title: Int, val body: Int)

private val pages = listOf(
    Page(Icons.Outlined.PhoneAndroid, R.string.w_p1_title, R.string.w_p1_body),
    Page(Icons.Outlined.Lock, R.string.w_p2_title, R.string.w_p2_body),
    Page(Icons.Outlined.Shield, R.string.w_p3_title, R.string.w_p3_body),
    Page(Icons.Outlined.PrivacyTip, R.string.w_p4_title, R.string.w_p4_body),
)

@Composable
private fun Intro(onCreate: () -> Unit) {
    val pager = rememberPagerState { pages.size }
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize()) {
        HorizontalPager(pager, Modifier.weight(1f)) { i ->
            val p = pages[i]
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Icon(p.icon, null, Modifier.size(72.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(20.dp))
                Text(stringResource(p.title), style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                Spacer(Modifier.height(14.dp))
                Text(stringResource(p.body), style = MaterialTheme.typography.bodyLarge)
            }
        }
        Text(stringResource(R.string.w_step, pager.currentPage + 1, pages.size),
            Modifier.fillMaxWidth(), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium)
        Row(Modifier.fillMaxWidth().padding(20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (pager.currentPage > 0)
                OutlinedButton({ scope.launch { pager.animateScrollToPage(pager.currentPage - 1) } }, Modifier.weight(1f)) {
                    Text(stringResource(R.string.w_back))
                }
            if (pager.currentPage < pages.size - 1)
                Button({ scope.launch { pager.animateScrollToPage(pager.currentPage + 1) } }, Modifier.weight(1f)) {
                    Text(stringResource(R.string.w_next))
                }
            else
                Button(onCreate, Modifier.weight(1f)) { Text(stringResource(R.string.w_create)) }
        }
    }
}

@Composable
private fun Message(icon: ImageVector, title: Int, body: Int, primary: Pair<Int, () -> Unit>) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(icon, null, Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(20.dp))
        Text(stringResource(title), style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Spacer(Modifier.height(14.dp))
        Text(stringResource(body), style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(24.dp))
        Button(primary.second, Modifier.fillMaxWidth()) { Text(stringResource(primary.first)) }
    }
}
