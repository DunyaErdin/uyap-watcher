package com.erdin.uyapwatcher.boot

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.erdin.uyapwatcher.alerts.RecoverAlertsWorker

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val result = RecoverAlertsWorker.enqueue(context, repost = true).result
        val pending = goAsync()
        result.addListener({ pending.finish() }, Runnable::run)
    }
}
