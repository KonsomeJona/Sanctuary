package com.takohi.sanctuary.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import com.takohi.sanctuary.core.Vault
import com.takohi.sanctuary.managers.VaultManager
import com.takohi.sanctuary.ui.welcome.WelcomeActivity

/**
 * Cible des raccourcis de l'icône (appui long) : « Verrouiller » agit sans rien afficher ; « Apps » et
 * « Protections » ouvrent l'onglet voulu. Ouvert depuis la copie personnelle, renvoie vers l'accueil.
 */
class ShortcutActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!Vault(this).isProfileOwner) {
            startActivity(Intent(this, WelcomeActivity::class.java)); finish(); return
        }
        when (val go = intent.getStringExtra(EXTRA_GO)) {
            GO_LOCK -> VaultManager(this).lock { finish() }
            else -> {
                startActivity(Intent(this, MainActivity::class.java).putExtra(MainActivity.EXTRA_TAB, go)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
                finish()
            }
        }
    }

    companion object {
        const val EXTRA_GO = "go"
        const val GO_LOCK = "lock"
    }
}
