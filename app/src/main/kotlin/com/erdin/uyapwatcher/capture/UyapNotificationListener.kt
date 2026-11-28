package com.erdin.uyapwatcher.capture

import android.app.Notification
import android.os.SystemClock
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.erdin.uyapwatcher.alerts.RecoverAlertsWorker
import com.erdin.uyapwatcher.alerts.UyapAlertCoordinator
import java.util.Locale

class UyapNotificationListener : NotificationListenerService() {

    private var lastFingerprint: String? = null
    private var lastFingerprintAt: Long = 0L

    override fun onListenerConnected() {
        super.onListenerConnected()

        RecoverAlertsWorker.enqueue(applicationContext, repost = false)

        Log.i(
            TAG,
            "Notification listener connected"
        )
    }

    override fun onNotificationPosted(
        sbn: StatusBarNotification
    ) {
        if (
            sbn.packageName !=
            GOOGLE_MESSAGES_PACKAGE
        ) {
            return
        }

        val extras =
            sbn.notification.extras

        val title =
            extras
                .getCharSequence(
                    Notification.EXTRA_TITLE
                )
                ?.toString()
                ?.trim()
                .orEmpty()

        val normalText =
            extras
                .getCharSequence(
                    Notification.EXTRA_TEXT
                )
                ?.toString()
                ?.trim()
                .orEmpty()

        val bigText =
            extras
                .getCharSequence(
                    Notification.EXTRA_BIG_TEXT
                )
                ?.toString()
                ?.trim()
                .orEmpty()

        val text =
            bigText.ifBlank {
                normalText
            }

        if (
            title.isBlank() ||
            text.isBlank()
        ) {
            return
        }

        if (
            text.equals(
                "Mesajlar arka planda çalışıyor",
                ignoreCase = true
            )
        ) {
            return
        }

        if (!isUyapSender(title)) {
            return
        }

        val fingerprint =
            "$title\n$text"
                .lowercase(Locale.ROOT)

        val now =
            SystemClock.elapsedRealtime()

        if (
            fingerprint == lastFingerprint &&
            now - lastFingerprintAt <
            DUPLICATE_WINDOW_MS
        ) {
            return
        }

        lastFingerprint = fingerprint
        lastFingerprintAt = now

        UyapAlertCoordinator.capture(
            applicationContext,
            sender = title,
            text = text,
            receivedAt = sbn.postTime
        )

        // Hukuki mesaj içeriğini logcat'e yazmıyoruz.
        Log.i(
            TAG,
            "UYAP SMS accepted"
        )
    }

    private fun isUyapSender(
        title: String
    ): Boolean {
        val normalized =
            title
                .uppercase(Locale.ROOT)
                .replace(" ", "")
                .replace("-", "")
                .replace("(", "")
                .replace(")", "")

        return normalized == "4060" ||
            normalized.contains("UYAP")
    }

    companion object {
        private const val TAG =
            "UyapWatcher"

        private const val GOOGLE_MESSAGES_PACKAGE =
            "com.google.android.apps.messaging"

        private const val DUPLICATE_WINDOW_MS =
            10_000L
    }
}
