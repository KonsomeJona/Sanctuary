package com.takohi.sanctuary.receivers

import android.app.PendingIntent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.takohi.sanctuary.R
import com.takohi.sanctuary.core.CrossProfile
import com.takohi.sanctuary.core.Vault
import com.takohi.sanctuary.managers.VaultManager

/**
 * Tuile des réglages rapides : un appui verrouille Sanctuary. Android n'affiche que les tuiles du profil
 * personnel : c'est donc la copie personnelle qui la porte et qui transmet l'ordre au profil (voir [CrossProfile]).
 */
class LockTileService : TileService() {
    override fun onStartListening() {
        super.onStartListening()
        val tile = qsTile ?: return
        val inProfile = Vault(this).isProfileOwner
        when {
            inProfile -> {
                val locked = VaultManager(this).isLocked
                tile.state = if (locked) Tile.STATE_INACTIVE else Tile.STATE_ACTIVE
                tile.label = getString(if (locked) R.string.tile_locked else R.string.tile_lock)
            }
            CrossProfile.hasProfile(this) -> { tile.state = Tile.STATE_ACTIVE; tile.label = getString(R.string.tile_lock) }
            else -> { tile.state = Tile.STATE_UNAVAILABLE; tile.label = getString(R.string.tile_lock) }
        }
        tile.updateTile()
    }

    // L'appel par Intent n'est utilisé qu'avant Android 14, où il reste la seule voie.
    @android.annotation.SuppressLint("StartActivityAndCollapseDeprecated")
    override fun onClick() {
        super.onClick()
        if (Vault(this).isProfileOwner) { VaultManager(this).lock(); onStartListening(); return }
        if (!CrossProfile.hasProfile(this)) return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
                startActivityAndCollapse(PendingIntent.getActivity(this, 0, CrossProfile.lockIntent(), PendingIntent.FLAG_IMMUTABLE))
            else @Suppress("DEPRECATION") startActivityAndCollapse(CrossProfile.lockIntent())
        }
    }
}
