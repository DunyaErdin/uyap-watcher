package com.erdin.uyapwatcher.alerts

import android.content.Context
import android.util.Log
import java.security.MessageDigest

object UyapAlertCoordinator {

    private const val TAG = "UyapWatcher"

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
                receivedAt
            )

        if (UyapAlertStore.isPending(
                context,
                eventId
            )
        ) {
            return
        }

        val persisted =
            UyapAlertStore.save(
                context,
                eventId,
                normalizedText,
                receivedAt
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
            fastTest
        )

        Log.i(
            TAG,
            "UYAP alert stored id=${eventId.take(12)}"
        )
    }

    private fun fingerprint(
        sender: String,
        text: String,
        receivedAt: Long
    ): String {
        // Aynı notification update'lerinin aynı event olması için
        // timestamp'i dakika bucket'ına indiriyoruz.
        val minuteBucket =
            receivedAt / 60_000L

        val input =
            "$sender|$text|$minuteBucket"

        val digest =
            MessageDigest
                .getInstance("SHA-256")
                .digest(input.toByteArray())

        return digest.joinToString("") {
            "%02x".format(it)
        }
    }
}
