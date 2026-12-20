package com.takohi.sanctuary.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.selection.toggleable
import com.takohi.sanctuary.R
import com.takohi.sanctuary.core.Vault
import com.takohi.sanctuary.policy.Policies
import com.takohi.sanctuary.policy.Policy
import com.takohi.sanctuary.ui.components.Caveat
import com.takohi.sanctuary.ui.components.SectionTitle

/** Toutes les protections, rangées par famille, chacune avec son explication et son effet secondaire. */
@Composable
fun ProtectionsScreen(vault: Vault, modifier: Modifier) {
    val ctx = LocalContext.current
    var tick by remember { mutableIntStateOf(0) }
    LazyColumn(modifier.padding(horizontal = 16.dp)) {
        item {
            Text(stringResource(R.string.prot_intro), style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 12.dp))
            OutlinedButton({
                val n = Policies.applyRecommended(vault)
                Toast.makeText(ctx, ctx.getString(R.string.chk_recommended_done, n), Toast.LENGTH_SHORT).show()
                tick++
            }, Modifier.fillMaxWidth().padding(top = 8.dp)) { Text(stringResource(R.string.chk_recommended_action)) }
        }
        Policies.byCategory().forEach { (cat, list) ->
            item(key = cat.name) {
                SectionTitle(stringResource(cat.title))
                Text(stringResource(cat.intro), style = MaterialTheme.typography.bodySmall)
            }
            items(list, key = { it.id }) { p -> PolicyRow(vault, p, tick) { tick++ } }
        }
        item { Spacer(Modifier.padding(24.dp)) }
    }
}

@Composable
private fun PolicyRow(vault: Vault, p: Policy, tick: Int, changed: () -> Unit) {
    val ctx = LocalContext.current
    val available = p.available()
    val on = remember(tick, p.id) { if (available) runCatching { p.read(vault) }.getOrDefault(false) else false }
    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Column(Modifier
            .toggleable(on, enabled = available, role = Role.Switch) { v ->
                runCatching { p.write(vault, v) }.onFailure {
                    Toast.makeText(ctx, ctx.getString(R.string.prot_error, it.message ?: ""), Toast.LENGTH_LONG).show()
                }
                changed()
            }
            .padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(p.title), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(8.dp))
                Switch(on, null, enabled = available)
            }
            Text(stringResource(p.explanation), style = MaterialTheme.typography.bodySmall)
            if (p.caveat != null) Caveat(stringResource(p.caveat))
            Row {
                if (p.recommended) AssistChip({}, { Text(stringResource(R.string.prot_recommended)) })
                if (!available) {
                    Spacer(Modifier.width(6.dp))
                    AssistChip({}, { Text(stringResource(R.string.prot_needs_android, androidName(p.minSdk))) }, enabled = false)
                }
            }
        }
    }
}

/** Numéro de version Android affiché à l'utilisateur pour un niveau d'API. */
fun androidName(api: Int): String = when (api) {
    24 -> "7"; 25 -> "7.1"; 26 -> "8"; 27 -> "8.1"; 28 -> "9"; 29 -> "10"; 30 -> "11"; 31 -> "12"
    32 -> "12L"; 33 -> "13"; 34 -> "14"; 35 -> "15"; 36 -> "16"; else -> "API $api"
}
