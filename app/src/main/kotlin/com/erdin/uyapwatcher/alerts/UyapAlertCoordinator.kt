package com.erdin.uyapwatcher.alerts

import android.content.Context
import android.util.Log
import java.security.MessageDigest

object UyapAlertCoordinator {

    private const val TAG = "UyapWatcher"

    @Synchronized
    fun capture(
        context: Context,
        sender: String,
        text: String,
        receivedAt: Long,
        fastTest: Boolean = false
    ) {
        val normalizedText = text.trim()

        if (normalizedText.isBlank()) {
            return
        }

        val eventId =
            fingerprint(
                sender,
                normalizedText,
                if (fastTest) receivedAt else receivedAt / 60_000L
            )

        if (UyapAlertStore.hasSeen(context, eventId)) {
            return
        }

        val persisted =
            UyapAlertStore.save(
                context,
                eventId,
                normalizedText,
                receivedAt,
                fastTest
            )

        if (!persisted) {
            Log.e(
                TAG,
                "Failed to persist UYAP alert"
            )
            return
        }

        UyapNotifier.show(
            context,
            eventId,
            normalizedText
        )

        ReminderScheduler.schedule(
            context,
            eventId,
            receivedAt,
            fastTest
        )

        Log.i(
            TAG,
            "UYAP alert stored id=${eventId.take(12)}"
        )
    }

    @Synchronized
    fun remind(context: Context, eventId: String, stage: Int) {
        val alert = UyapAlertStore.getPending(context, eventId)
        if (alert == null) {
            ReminderScheduler.cancel(context, eventId)
            return
        }
        UyapNotifier.show(context, eventId, alert.text, reminderStage = stage)
        Log.i(TAG, "UYAP reminder posted id=${eventId.take(12)} stage=$stage")
    }

    @Synchronized
    fun recover(context: Context, eventId: String, repost: Boolean) {
        val alert = UyapAlertStore.getPending(context, eventId) ?: return
        if (repost) {
            UyapNotifier.show(context, eventId, alert.text, reminderStage = 1)
            Log.i(TAG, "UYAP alert restored id=${eventId.take(12)}")
        }
        ReminderScheduler.schedule(context, eventId, alert.receivedAt, alert.fastTest)
    }

    @Synchronized
    fun acknowledge(context: Context, eventId: String): Boolean {
        if (!UyapAlertStore.acknowledge(context, eventId)) {
            Log.e(TAG, "Failed to persist UYAP acknowledgment")
            return false
        }
        ReminderScheduler.cancel(context, eventId)
        UyapNotifier.cancel(context, eventId)
        Log.i(TAG, "UYAP alert acknowledged id=${eventId.take(12)}")
        return true
    }

    private fun fingerprint(
        sender: String,
        text: String,
        timeKey: Long
    ): String {
        val input =
            "$sender|$text|$timeKey"

        val digest =
            MessageDigest
                .getInstance("SHA-256")
                .digest(input.toByteArray())

        return digest.joinToString("") {
            "%02x".format(it)
        }
    }
}
