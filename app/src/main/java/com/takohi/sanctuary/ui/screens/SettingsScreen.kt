package com.takohi.sanctuary.ui.screens

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.VpnService
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.takohi.sanctuary.R
import com.takohi.sanctuary.core.LockMode
import com.takohi.sanctuary.core.Prefs
import com.takohi.sanctuary.core.Vault
import com.takohi.sanctuary.managers.NotificationManager
import com.takohi.sanctuary.managers.PasswordManager
import com.takohi.sanctuary.managers.VaultManager
import com.takohi.sanctuary.ui.components.Caveat
import com.takohi.sanctuary.ui.components.ConfirmDialog
import com.takohi.sanctuary.ui.components.SectionTitle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(vault: Vault, modifier: Modifier) {
    val ctx = LocalContext.current
    val p = vault.prefs
    var tick by remember { mutableIntStateOf(0) }
    var dialog by remember { mutableStateOf<Triple<String, String, () -> Unit>?>(null) }
    var dangerDialog by remember { mutableStateOf(false) }
    val mode = remember(tick) { VaultManager(ctx).lockMode }
    val notifPerm = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) NotificationManager(ctx).showLockNotification(true)
        else {
            p.edit().putBoolean(Prefs.LOCK_NOTIFICATION, false).apply(); tick++
            Toast.makeText(ctx, R.string.set_notification_denied, Toast.LENGTH_LONG).show()
        }
    }

    Column(modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
        // --- Verrouillage
        SectionTitle(stringResource(R.string.set_lock))
        Text(stringResource(R.string.set_lock_mode), style = MaterialTheme.typography.titleSmall)
        FlowRow {
            LockMode.entries.forEach { m ->
                FilterChip(mode == m, {
                    if (VaultManager(ctx).isLocked) Toast.makeText(ctx, R.string.set_lock_mode_locked, Toast.LENGTH_SHORT).show()
                    else { p.edit().putString(Prefs.LOCK_MODE, m.key).apply(); tick++ }
                }, { Text(stringResource(if (m == LockMode.HIDE) R.string.mode_hide else R.string.mode_suspend)) },
                    Modifier.padding(end = 8.dp))
            }
        }
        Text(stringResource(if (mode == LockMode.HIDE) R.string.mode_hide_d else R.string.mode_suspend_d),
            style = MaterialTheme.typography.bodySmall)

        Spacer(Modifier.padding(6.dp))
        Text(stringResource(R.string.set_autorelock), style = MaterialTheme.typography.titleSmall)
        Text(stringResource(R.string.set_autorelock_d), style = MaterialTheme.typography.bodySmall)
        val relock = remember(tick) { p.getInt(Prefs.AUTO_RELOCK_MIN, 0) }
        FlowRow {
            listOf(0, 5, 15, 30, 60).forEach { m ->
                FilterChip(relock == m, {
                    p.edit().putInt(Prefs.AUTO_RELOCK_MIN, m).apply(); VaultManager(ctx).scheduleAutoRelock(); tick++
                }, { Text(if (m == 0) stringResource(R.string.never) else stringResource(R.string.minutes, m)) },
                    Modifier.padding(end = 8.dp))
            }
        }
        SwitchRow(R.string.set_confirm_lock, R.string.set_confirm_lock_d, remember(tick) { p.getBoolean(Prefs.CONFIRM_LOCK, true) }) {
            p.edit().putBoolean(Prefs.CONFIRM_LOCK, it).apply(); tick++
        }
        SwitchRow(R.string.set_notification, R.string.set_notification_d, remember(tick) { p.getBoolean(Prefs.LOCK_NOTIFICATION, false) }) {
            p.edit().putBoolean(Prefs.LOCK_NOTIFICATION, it).apply()
            if (it && android.os.Build.VERSION.SDK_INT >= 33 &&
                ctx.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED)
                notifPerm.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            NotificationManager(ctx).showLockNotification(it); tick++
        }

        // --- Code du coffre
        SectionTitle(stringResource(R.string.set_password))
        Text(stringResource(R.string.set_password_d), style = MaterialTheme.typography.bodySmall)
        Button({ PasswordManager(ctx).changePassword() }, Modifier.fillMaxWidth().padding(top = 6.dp)) {
            Text(stringResource(R.string.set_password_change))
        }
        OutlinedButton({
            dialog = Triple(ctx.getString(R.string.set_password_remove), ctx.getString(R.string.set_password_remove_d)) {
                val ok = PasswordManager(ctx).resetPassword()
                Toast.makeText(ctx, if (ok) R.string.reset_password_success else R.string.reset_password_error, Toast.LENGTH_LONG).show()
            }
        }, Modifier.fillMaxWidth()) { Text(stringResource(R.string.set_password_remove)) }

        Spacer(Modifier.padding(6.dp))
        Text(stringResource(R.string.set_timeout), style = MaterialTheme.typography.titleSmall)
        Text(stringResource(R.string.set_timeout_d), style = MaterialTheme.typography.bodySmall)
        val timeout = remember(tick) { (vault.dpm.getMaximumTimeToLock(vault.admin) / 60_000L).toInt() }
        FlowRow {
            listOf(0, 1, 5, 15).forEach { m ->
                FilterChip(timeout == m, {
                    vault.dpm.setMaximumTimeToLock(vault.admin, m * 60_000L); tick++
                }, { Text(if (m == 0) stringResource(R.string.system_default) else stringResource(R.string.minutes, m)) },
                    Modifier.padding(end = 8.dp))
            }
        }

        Spacer(Modifier.padding(6.dp))
        Text(stringResource(R.string.set_wipe_attempts), style = MaterialTheme.typography.titleSmall)
        Text(stringResource(R.string.set_wipe_attempts_d), style = MaterialTheme.typography.bodySmall)
        Caveat(stringResource(R.string.set_wipe_attempts_c))
        val attempts = remember(tick) { vault.dpm.getMaximumFailedPasswordsForWipe(vault.admin) }
        FlowRow {
            listOf(0, 10, 15, 20).forEach { n ->
                FilterChip(attempts == n, {
                    if (n == 0) { vault.dpm.setMaximumFailedPasswordsForWipe(vault.admin, 0); tick++ }
                    else dialog = Triple(ctx.getString(R.string.set_wipe_attempts), ctx.getString(R.string.set_wipe_attempts_confirm, n)) {
                        vault.dpm.setMaximumFailedPasswordsForWipe(vault.admin, n); tick++
                    }
                }, { Text(if (n == 0) stringResource(R.string.off) else n.toString()) }, Modifier.padding(end = 8.dp))
            }
        }

        // --- Réseau
        SectionTitle(stringResource(R.string.set_vpn))
        Text(stringResource(R.string.set_vpn_d), style = MaterialTheme.typography.bodySmall)
        val vpns = remember(tick) { vpnApps(ctx) }
        val currentVpn = remember(tick) { vault.dpm.getAlwaysOnVpnPackage(vault.admin) }
        if (vpns.isEmpty()) Text(stringResource(R.string.set_vpn_none), style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(top = 6.dp))
        FlowRow {
            FilterChip(currentVpn == null, { setVpn(ctx, vault, null); tick++ }, { Text(stringResource(R.string.off)) },
                Modifier.padding(end = 8.dp))
            vpns.forEach { (pkg, label) ->
                FilterChip(currentVpn == pkg, { setVpn(ctx, vault, pkg); tick++ }, { Text(label) }, Modifier.padding(end = 8.dp))
            }
        }
        Caveat(stringResource(R.string.set_vpn_c))

        // --- Identité
        SectionTitle(stringResource(R.string.set_name))
        Text(stringResource(R.string.set_name_d), style = MaterialTheme.typography.bodySmall)
        var name by remember { mutableStateOf(vault.name) }
        OutlinedTextField(name, { name = it.take(30) }, Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
        OutlinedButton({ vault.name = name; Toast.makeText(ctx, R.string.saved, Toast.LENGTH_SHORT).show() },
            Modifier.padding(top = 4.dp)) { Text(stringResource(R.string.save)) }

        // --- Zone dangereuse
        SectionTitle(stringResource(R.string.set_danger))
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                Text(stringResource(R.string.set_wipe_d), style = MaterialTheme.typography.bodySmall)
                Button({ dangerDialog = true }, Modifier.fillMaxWidth().padding(top = 8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                    Text(stringResource(R.string.set_wipe))
                }
            }
        }
        Spacer(Modifier.padding(24.dp))
    }

    dialog?.let { (t, d, go) -> ConfirmDialog(t, d, stringResource(R.string.confirm), go, { dialog = null }) }
    if (dangerDialog) ConfirmDialog(stringResource(R.string.set_wipe), stringResource(R.string.set_wipe_confirm),
        stringResource(R.string.set_wipe), { vault.dpm.wipeData(0) }, { dangerDialog = false }, danger = true)
}

@Composable
private fun SwitchRow(title: Int, body: Int, on: Boolean, set: (Boolean) -> Unit) {
    ListItem(
        headlineContent = { Text(stringResource(title)) },
        supportingContent = { Text(stringResource(body)) },
        trailingContent = { Switch(on, null) },
        modifier = Modifier.toggleable(on, role = Role.Switch, onValueChange = set),
    )
}

@SuppressLint("QueryPermissionsNeeded")
private fun vpnApps(ctx: Context): List<Pair<String, String>> {
    val pm = ctx.packageManager
    return pm.queryIntentServices(Intent(VpnService.SERVICE_INTERFACE), 0)
        .map { it.serviceInfo.packageName to it.serviceInfo.applicationInfo.loadLabel(pm).toString() }
        .distinctBy { it.first }
}

private fun setVpn(ctx: Context, vault: Vault, pkg: String?) {
    runCatching { vault.dpm.setAlwaysOnVpnPackage(vault.admin, pkg, pkg != null) }
        .onSuccess { Toast.makeText(ctx, R.string.saved, Toast.LENGTH_SHORT).show() }
        .onFailure { Toast.makeText(ctx, ctx.getString(R.string.prot_error, it.message ?: ""), Toast.LENGTH_LONG).show() }
}

