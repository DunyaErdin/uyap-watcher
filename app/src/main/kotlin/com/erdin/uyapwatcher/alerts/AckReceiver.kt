package com.erdin.uyapwatcher.alerts

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

class AckReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {
        val eventId =
            intent.getStringExtra(EXTRA_EVENT_ID)
                ?: return

        UyapAlertStore.acknowledge(
            context,
            eventId
        )

        ReminderScheduler.cancel(
            context,
            eventId
        )

        UyapNotifier.cancel(
            context,
            eventId
        )

        Toast.makeText(
            context,
            "UYAP bildirimi görüldü",
            Toast.LENGTH_SHORT
        ).show()
    }

    companion object {
        const val EXTRA_EVENT_ID =
            "event_id"
    }
}
