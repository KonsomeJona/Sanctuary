package com.takohi.sanctuary.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.takohi.sanctuary.managers.VaultManager

/** Verrouillage depuis la notification ou le re-verrouillage automatique : garde le processus en vie jusqu'à la fin. */
class LockVaultReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        VaultManager(context).lock { pending.finish() }
    }
}
