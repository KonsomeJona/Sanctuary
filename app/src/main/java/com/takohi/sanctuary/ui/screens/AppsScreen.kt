package com.takohi.sanctuary.ui.screens

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.Shop
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.takohi.sanctuary.R
import com.takohi.sanctuary.core.Vault
import com.takohi.sanctuary.database.Application
import com.takohi.sanctuary.database.SanctuaryDatabase
import com.takohi.sanctuary.database.SystemApplication
import com.takohi.sanctuary.database.synchronizeApplications
import com.takohi.sanctuary.ui.components.Caveat
import com.takohi.sanctuary.ui.components.ConfirmDialog
import com.takohi.sanctuary.ui.components.ExplainCard
import com.takohi.sanctuary.ui.components.SectionTitle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class Lists(
    val vault: List<Application> = emptyList(),
    val personal: List<Pair<String, String>> = emptyList(),
    val system: List<SystemApplication> = emptyList(),
    val loading: Boolean = true,
)

/** Les apps du coffre : les afficher/masquer une à une, en ajouter depuis Play, le profil perso ou le système. */
@Composable
fun AppsScreen(vault: Vault, modifier: Modifier) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var confirm by remember { mutableStateOf<Triple<String, String, () -> Unit>?>(null) }
    androidx.lifecycle.compose.LifecycleResumeEffect(Unit) { tick++; onPauseOrDispose { } }
    val protectedPkgs = remember { com.takohi.sanctuary.managers.VaultManager(ctx).protectedPackages() }
    val lists by produceState(Lists(), tick) {
        value = withContext(Dispatchers.IO) {
            synchronizeApplications(ctx)
            val db = SanctuaryDatabase.getInstance(ctx)
            Lists(db.applicationDao().getAll().filter { !it.deleted && it.packageName !in protectedPkgs }, personalOnlyApps(ctx),
                db.systemApplicationDao().getAll().filter { !it.enabled }, false)
        }
    }

    LazyColumn(modifier.padding(horizontal = 16.dp)) {
        item {
            Text(stringResource(R.string.apps_intro), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 12.dp))
            Button({ openPlay(ctx) }, Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Icon(Icons.Outlined.Shop, null); Spacer(Modifier.width(8.dp)); Text(stringResource(R.string.apps_play))
            }
            SectionTitle(stringResource(R.string.apps_in_vault, lists.vault.size))
            Text(stringResource(R.string.apps_in_vault_d), style = MaterialTheme.typography.bodySmall)
        }
        if (lists.loading) item { androidx.compose.material3.LinearProgressIndicator(Modifier.fillMaxWidth().padding(8.dp)) }
        if (!lists.loading && lists.vault.isEmpty()) item { Text(stringResource(R.string.apps_none), Modifier.padding(8.dp)) }
        items(lists.vault, key = { "v" + it.packageName }) { app ->
            ListItem(
                headlineContent = { Text(app.label) },
                supportingContent = { Text(stringResource(if (app.hidden) R.string.apps_hidden_always else R.string.apps_visible)) },
                leadingContent = { AppIcon(ctx, app.packageName) },
                trailingContent = {
                    Switch(!app.hidden, { visible ->
                        scope.launch {
                            withContext(Dispatchers.IO) {
                                if (vault.dpm.setApplicationHidden(vault.admin, app.packageName, !visible) || visible)
                                    SanctuaryDatabase.getInstance(ctx).applicationDao().update(app.copy(hidden = !visible))
                            }
                            tick++
                        }
                    })
                },
            )
        }

        item {
            SectionTitle(stringResource(R.string.apps_copy_title))
            if (Build.VERSION.SDK_INT < 28) Caveat(stringResource(R.string.prot_needs_android, "9"))
            else Text(stringResource(R.string.apps_copy_d), style = MaterialTheme.typography.bodySmall)
        }
        if (Build.VERSION.SDK_INT >= 28) {
            if (!lists.loading && lists.personal.isEmpty()) item { Text(stringResource(R.string.apps_copy_none), Modifier.padding(8.dp)) }
            items(lists.personal, key = { "p" + it.first }) { (pkg, label) ->
                ListItem(headlineContent = { Text(label) }, supportingContent = { Text(pkg) },
                    leadingContent = { Icon(Icons.Outlined.Android, null) },
                    trailingContent = {
                        TextButton({
                            confirm = Triple(ctx.getString(R.string.apps_copy_confirm_t, label), ctx.getString(R.string.apps_copy_confirm_d)) {
                                scope.launch {
                                    val ok = withContext(Dispatchers.IO) {
                                        runCatching { vault.dpm.installExistingPackage(vault.admin, pkg) }.getOrDefault(false)
                                    }
                                    Toast.makeText(ctx, ctx.getString(if (ok) R.string.apps_copy_ok else R.string.apps_copy_fail, label),
                                        Toast.LENGTH_SHORT).show()
                                    tick++
                                }
                            }
                        }) { Text(stringResource(R.string.apps_copy_action)) }
                    })
            }
        }

        item {
            SectionTitle(stringResource(R.string.apps_system_title))
            Text(stringResource(R.string.apps_system_d), style = MaterialTheme.typography.bodySmall)
        }
        if (!lists.loading && lists.system.isEmpty()) item { Text(stringResource(R.string.apps_system_none), Modifier.padding(8.dp)) }
        items(lists.system, key = { "s" + it.packageName }) { app ->
            ListItem(headlineContent = { Text(app.label) }, supportingContent = { Text(app.packageName) },
                trailingContent = {
                    TextButton({
                        confirm = Triple(ctx.getString(R.string.apps_system_confirm_t, app.label), ctx.getString(R.string.apps_system_confirm_d)) {
                            scope.launch {
                                val ok = withContext(Dispatchers.IO) {
                                    runCatching { vault.dpm.enableSystemApp(vault.admin, app.packageName) }.isSuccess.also {
                                        if (it) SanctuaryDatabase.getInstance(ctx).systemApplicationDao().update(app.copy(enabled = true))
                                    }
                                }
                                if (!ok) Toast.makeText(ctx, ctx.getString(R.string.apps_copy_fail, app.label), Toast.LENGTH_SHORT).show()
                                tick++
                            }
                        }
                    }) { Text(stringResource(R.string.apps_system_action)) }
                })
        }
        item {
            Spacer(Modifier.padding(8.dp))
            ExplainCard(stringResource(R.string.apps_help_title), stringResource(R.string.apps_help_body))
            Spacer(Modifier.padding(24.dp))
        }
    }

    confirm?.let { (t, d, go) -> ConfirmDialog(t, d, stringResource(R.string.confirm), go, { confirm = null }) }
}

@Composable
private fun AppIcon(ctx: Context, pkg: String) {
    val bmp = remember(pkg) {
        runCatching { ctx.packageManager.getApplicationIcon(pkg).toBitmap(96, 96).asImageBitmap() }.getOrNull()
    }
    if (bmp != null) Image(bmp, null, Modifier.size(40.dp)) else Icon(Icons.Outlined.Android, null, Modifier.size(40.dp))
}

/** Apps installées dans le profil personnel mais pas dans le coffre (copiables sans Play Store, Android 9+). */
@SuppressLint("QueryPermissionsNeeded")
private fun personalOnlyApps(ctx: Context): List<Pair<String, String>> {
    if (Build.VERSION.SDK_INT < 28) return emptyList()
    val pm = ctx.packageManager
    return pm.getInstalledApplications(PackageManager.MATCH_UNINSTALLED_PACKAGES)
        .filter { it.flags and ApplicationInfo.FLAG_INSTALLED == 0 && it.flags and ApplicationInfo.FLAG_SYSTEM == 0 }
        .map { it.packageName to it.loadLabel(pm).toString() }
        .sortedBy { it.second.lowercase() }
}

private fun openPlay(ctx: Context) {
    val i = ctx.packageManager.getLaunchIntentForPackage("com.android.vending")
    if (i != null) ctx.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    else Toast.makeText(ctx, R.string.apps_play_missing, Toast.LENGTH_LONG).show()
}
