package com.takohi.sanctuary.receivers

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.takohi.sanctuary.R
import com.takohi.sanctuary.managers.VaultManager

/** Tuile des réglages rapides : un appui verrouille le coffre. Elle vit dans le profil Sanctuary. */
class LockTileService : TileService() {
    override fun onStartListening() {
        super.onStartListening()
        val tile = qsTile ?: return
        if (!com.takohi.sanctuary.core.Vault(this).isProfileOwner) {
            tile.state = Tile.STATE_UNAVAILABLE; tile.updateTile(); return
        }
        val locked = VaultManager(this).isLocked
        tile.apply {
            state = if (locked) Tile.STATE_INACTIVE else Tile.STATE_ACTIVE
            label = getString(if (locked) R.string.tile_locked else R.string.tile_lock)
            updateTile()
        }
    }

    override fun onClick() {
        super.onClick()
        VaultManager(this).lock()
        onStartListening()
    }
}
