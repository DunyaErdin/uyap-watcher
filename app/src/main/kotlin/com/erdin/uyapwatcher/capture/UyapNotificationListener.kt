package com.erdin.uyapwatcher.capture

import android.app.Notification
import android.os.SystemClock
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import java.util.Locale

class UyapNotificationListener : NotificationListenerService() {

    private var lastFingerprint: String? = null
    private var lastFingerprintAt: Long = 0L

    override fun onListenerConnected() {
        super.onListenerConnected()
        Log.i(TAG, "Notification listener connected")
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != GOOGLE_MESSAGES_PACKAGE) {
            return
        }

        val extras = sbn.notification.extras

        val title = extras
            .getCharSequence(Notification.EXTRA_TITLE)
            ?.toString()
            ?.trim()
            .orEmpty()

        val normalText = extras
            .getCharSequence(Notification.EXTRA_TEXT)
            ?.toString()
            ?.trim()
            .orEmpty()

        val bigText = extras
            .getCharSequence(Notification.EXTRA_BIG_TEXT)
            ?.toString()
            ?.trim()
            .orEmpty()

        val text = bigText.ifBlank { normalText }

        // Google Messages kendi servis notification'larını da yayınlıyor.
        if (title.isBlank() || text.isBlank()) {
            return
        }

        if (text.equals(
                "Mesajlar arka planda çalışıyor",
                ignoreCase = true
            )
        ) {
            return
        }

        if (!isUyapSender(title)) {
            return
        }

        // Aynı SMS notification update olarak birkaç kez gelebilir.
        val fingerprint = "$title\n$text"
            .lowercase(Locale.ROOT)

        val now = SystemClock.elapsedRealtime()

        if (
            fingerprint == lastFingerprint &&
            now - lastFingerprintAt < DUPLICATE_WINDOW_MS
        ) {
            return
        }

        lastFingerprint = fingerprint
        lastFingerprintAt = now

        Log.i(
            TAG,
            """
            UYAP SMS captured
            sender=$title
            text=$text
            """.trimIndent()
        )
    }

    private fun isUyapSender(title: String): Boolean {
        val normalized = title
            .uppercase(Locale.ROOT)
            .replace(" ", "")
            .replace("-", "")
            .replace("(", "")
            .replace(")", "")

        return normalized == "4060" ||
            normalized.contains("UYAP")
    }

    companion object {
        private const val TAG = "UyapWatcher"

        private const val GOOGLE_MESSAGES_PACKAGE =
            "com.google.android.apps.messaging"

        private const val DUPLICATE_WINDOW_MS = 10_000L
    }
}
