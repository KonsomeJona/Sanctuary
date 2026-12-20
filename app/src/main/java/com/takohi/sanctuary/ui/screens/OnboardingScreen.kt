package com.takohi.sanctuary.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.takohi.sanctuary.R
import com.takohi.sanctuary.core.Vault
import com.takohi.sanctuary.ui.components.ExplainCard

/** Premier lancement dans le coffre : confirmer que tout a marché et montrer comment s'y retrouver. */
@Composable
fun OnboardingScreen(vault: Vault, onDone: () -> Unit) {
    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Outlined.CheckCircle, null, Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.ob_title), style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
            Spacer(Modifier.height(12.dp))
            Text(stringResource(R.string.ob_body), style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(16.dp))
            ExplainCard(stringResource(R.string.ob_badge_title), stringResource(R.string.ob_badge_body), Icons.Outlined.Work, startOpen = true)
            ExplainCard(stringResource(R.string.ob_apps_title), stringResource(R.string.ob_apps_body))
            ExplainCard(stringResource(R.string.ob_next_title), stringResource(R.string.ob_next_body))
            Spacer(Modifier.height(20.dp))
            Button(onDone, Modifier.fillMaxWidth()) { Text(stringResource(R.string.ob_start)) }
        }
    }
}
