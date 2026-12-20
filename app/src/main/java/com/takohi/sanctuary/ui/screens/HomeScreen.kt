package com.takohi.sanctuary.ui.screens

import android.Manifest
import android.app.StatusBarManager
import android.content.ComponentName
import android.content.pm.PackageManager
import android.graphics.drawable.Icon
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.takohi.sanctuary.R
import com.takohi.sanctuary.core.LockMode
import com.takohi.sanctuary.core.Prefs
import com.takohi.sanctuary.core.Vault
import com.takohi.sanctuary.managers.PasswordManager
import com.takohi.sanctuary.managers.VaultManager
import com.takohi.sanctuary.policy.Policies
import com.takohi.sanctuary.receivers.LockTileService
import com.takohi.sanctuary.ui.Tab
import com.takohi.sanctuary.ui.components.ConfirmDialog
import com.takohi.sanctuary.ui.components.ExplainCard
import com.takohi.sanctuary.ui.components.SectionTitle
import com.takohi.sanctuary.ui.components.StatusCard

/** Tableau de bord : état du coffre, bouton de verrouillage, liste de contrôle de sécurité. */
@Composable
fun HomeScreen(vault: Vault, modifier: Modifier, goTo: (Tab) -> Unit, openHelp: () -> Unit) {
    val ctx = LocalContext.current
    var tick by remember { mutableIntStateOf(0) }
    LifecycleResumeEffect(Unit) { tick++; onPauseOrDispose { } }
    val mode = remember(tick) { VaultManager(ctx).lockMode }
    val passwordSet = remember(tick) { PasswordManager(ctx).isPasswordSet }
    val rec = remember(tick) { Policies.all.filter { it.recommended && it.available() } }
    val recOn = remember(tick) { rec.count { it.readSafe(vault) } }
    var confirmLock by remember { mutableStateOf(false) }
    val notifPerm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { tick++ }
    val notifOk = remember(tick) {
        Build.VERSION.SDK_INT < 33 || ctx.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    }

    Column(modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
        StatusCard(Icons.Outlined.LockOpen, stringResource(R.string.home_open_title),
            stringResource(if (mode == LockMode.HIDE) R.string.home_open_body_hide else R.string.home_open_body_suspend),
            MaterialTheme.colorScheme.primaryContainer) {
            Button({
                if (vault.prefs.getBoolean(Prefs.CONFIRM_LOCK, true)) confirmLock = true else VaultManager(ctx).lock()
            }, Modifier.fillMaxWidth()) { Text(stringResource(R.string.home_lock_now)) }
        }

        SectionTitle(stringResource(R.string.home_checklist))
        Text(stringResource(R.string.home_checklist_intro), style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.padding(4.dp))
        CheckItem(passwordSet, R.string.chk_password, R.string.chk_password_d,
            action = R.string.chk_password_action) { PasswordManager(ctx).changePassword() }
        CheckItem(recOn == rec.size, R.string.chk_recommended, R.string.chk_recommended_d,
            detail = stringResource(R.string.chk_recommended_count, recOn, rec.size),
            action = R.string.chk_recommended_action) {
            val n = Policies.applyRecommended(vault)
            Toast.makeText(ctx, ctx.getString(R.string.chk_recommended_done, n), Toast.LENGTH_SHORT).show()
            tick++
        }
        if (Build.VERSION.SDK_INT >= 33)
            CheckItem(notifOk, R.string.chk_notifications, R.string.chk_notifications_d,
                action = R.string.chk_notifications_action) { notifPerm.launch(Manifest.permission.POST_NOTIFICATIONS) }
        if (Build.VERSION.SDK_INT >= 33)
            CheckItem(false, R.string.chk_tile, R.string.chk_tile_d, action = R.string.chk_tile_action, optional = true) {
                val sbm = ctx.getSystemService(StatusBarManager::class.java)
                if (sbm == null) Toast.makeText(ctx, R.string.chk_tile_refused, Toast.LENGTH_LONG).show()
                else sbm.requestAddTileService(
                    ComponentName(ctx, LockTileService::class.java), ctx.getString(R.string.tile_lock),
                    Icon.createWithResource(ctx, R.drawable.baseline_lock_24), ctx.mainExecutor) { r ->
                    // Codes négatifs = erreur (Android ne relie pas toujours les tuiles d'un profil professionnel).
                    if (r < 0) Toast.makeText(ctx, R.string.chk_tile_refused, Toast.LENGTH_LONG).show()
                }
            }
        else
            CheckItem(false, R.string.chk_tile, R.string.chk_tile_d_old, optional = true)

        SectionTitle(stringResource(R.string.home_understand))
        ExplainCard(stringResource(R.string.home_what_title), stringResource(R.string.home_what_body), Icons.Outlined.School)
        ExplainCard(stringResource(R.string.home_lock_vs_pw_title), stringResource(R.string.home_lock_vs_pw_body))
        TextButton(openHelp) { Text(stringResource(R.string.home_more_help)) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton({ goTo(Tab.APPS) }) { Text(stringResource(R.string.home_go_apps)) }
            TextButton({ goTo(Tab.PROTECTIONS) }) { Text(stringResource(R.string.home_go_protections)) }
        }
    }

    if (confirmLock) ConfirmDialog(
        stringResource(R.string.lock_dialog_title),
        stringResource(if (mode == LockMode.HIDE) R.string.lock_dialog_body_hide else R.string.lock_dialog_body_suspend) +
            (if (!passwordSet) "\n\n" + stringResource(R.string.lock_dialog_no_password) else ""),
        stringResource(R.string.home_lock_now), { VaultManager(ctx).lock() }, { confirmLock = false })
}

@Composable
private fun CheckItem(
    done: Boolean, title: Int, body: Int, detail: String? = null, action: Int? = null, optional: Boolean = false,
    onAction: () -> Unit = {},
) {
    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
            Icon(if (done) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                stringResource(if (done) R.string.a11y_done else R.string.a11y_todo),
                tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(title) + if (optional) " · " + stringResource(R.string.optional) else "",
                    style = MaterialTheme.typography.titleSmall)
                Text(stringResource(body), style = MaterialTheme.typography.bodySmall)
                if (detail != null) Text(detail, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                if (!done && action != null) TextButton(onAction, contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) {
                    Text(stringResource(action))
                }
            }
        }
    }
}
