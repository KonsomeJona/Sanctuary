package com.takohi.sanctuary.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.takohi.sanctuary.BuildConfig
import com.takohi.sanctuary.R
import com.takohi.sanctuary.ui.components.ExplainCard
import com.takohi.sanctuary.ui.components.SectionTitle

/** Questions fréquentes, puis « À propos ». */
private val faq = listOf(
    R.string.faq_profile_q to R.string.faq_profile_a,
    R.string.faq_why_q to R.string.faq_why_a,
    R.string.faq_shortcuts_q to R.string.faq_shortcuts_a,
    R.string.faq_errors_q to R.string.faq_errors_a,
    R.string.faq_see_q to R.string.faq_see_a,
    R.string.faq_lock_q to R.string.faq_lock_a,
    R.string.faq_modes_q to R.string.faq_modes_a,
    R.string.faq_add_q to R.string.faq_add_a,
    R.string.faq_twice_q to R.string.faq_twice_a,
    R.string.faq_pause_q to R.string.faq_pause_a,
    R.string.faq_grey_q to R.string.faq_grey_a,
    R.string.faq_forgot_q to R.string.faq_forgot_a,
    R.string.faq_remove_q to R.string.faq_remove_a,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpScreen(onBack: () -> Unit, openTutorial: () -> Unit) {
    val ctx = LocalContext.current
    BackHandler(onBack = onBack)
    Scaffold(topBar = {
        TopAppBar(title = { Text(stringResource(R.string.help_title)) }, navigationIcon = {
            IconButton(onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.a11y_back)) }
        })
    }) { pad ->
        Column(Modifier.padding(pad).verticalScroll(rememberScrollState()).padding(16.dp)) {
            androidx.compose.material3.FilledTonalButton(openTutorial, Modifier.padding(bottom = 8.dp)) {
                Text(stringResource(R.string.tuto_open))
            }
            TextButton({
                runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/KonsomeJona/Sanctuary#video-tutorial"))) }
            }) { Text(stringResource(R.string.tuto_github)) }
            SectionTitle(stringResource(R.string.help_faq))
            faq.forEach { (q, a) -> ExplainCard(stringResource(q), stringResource(a)) }
            SectionTitle(stringResource(R.string.help_about))
            Text(stringResource(R.string.about_version_line, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE),
                style = MaterialTheme.typography.bodyMedium)
            Text(stringResource(R.string.about_body), style = MaterialTheme.typography.bodySmall)
            TextButton({
                runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(ctx.getString(R.string.app_privacyPolicyUrl)))) }
            }) { Text(stringResource(R.string.about_privacy)) }
            Spacer(Modifier.padding(24.dp))
        }
    }
}
