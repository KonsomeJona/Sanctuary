package com.takohi.sanctuary.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.takohi.sanctuary.R
import com.takohi.sanctuary.core.Vault
import com.takohi.sanctuary.ui.components.FindItArt
import com.takohi.sanctuary.ui.components.ShortcutsArt
import com.takohi.sanctuary.ui.components.StepsArt
import com.takohi.sanctuary.ui.components.SuccessArt
import com.takohi.sanctuary.ui.components.Wizard
import com.takohi.sanctuary.ui.components.WizardPage

/** Premier lancement dans le coffre : confirmer que tout a marché, montrer où le trouver, ses raccourcis et la suite. */
@Composable
fun OnboardingScreen(@Suppress("UNUSED_PARAMETER") vault: Vault, onDone: () -> Unit) {
    val workTab = stringResource(R.string.w_work_tab)
    val shortcuts = listOf(R.string.sc_art_tile, R.string.sc_art_longpress, R.string.sc_art_notif, R.string.sc_art_timer)
        .map { stringResource(it) }
    val next = listOf(R.string.ob_next1, R.string.ob_next2, R.string.ob_next3).map { stringResource(it) }
    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.safeDrawingPadding()) {
            Wizard(listOf(
                WizardPage(R.string.ob_title, R.string.ob_body, { SuccessArt() }),
                WizardPage(R.string.ob_badge_title, R.string.ob_find_body, { FindItArt(workTab) }),
                WizardPage(R.string.w_sc_title, R.string.ob_sc_body, { ShortcutsArt(shortcuts) }),
                WizardPage(R.string.ob_next_title, R.string.ob_next_body, { StepsArt(next) }),
            ), R.string.ob_start, onDone)
        }
    }
}
