package com.erdin.uyapwatcher.alerts

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import com.erdin.uyapwatcher.MainActivity

object UyapNotifier {

    private const val CHANNEL_ID = "uyap_alerts"

    fun show(
        context: Context,
        eventId: String,
        text: String,
        reminderStage: Int = 0
    ) {
        val manager =
            context.getSystemService(NotificationManager::class.java)

        ensureChannel(manager)

        val acknowledgeIntent =
            Intent(context, AckReceiver::class.java).apply {
                putExtra(AckReceiver.EXTRA_EVENT_ID, eventId)
            }

        val acknowledgePendingIntent =
            PendingIntent.getBroadcast(
                context,
                notificationId(eventId),
                acknowledgeIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
            )

        val openIntent =
            PendingIntent.getActivity(
                context,
                notificationId(eventId) + 1,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
            )

        val title =
            if (reminderStage == 0) {
                "Yeni UYAP bildirimi"
            } else {
                "UYAP bildirimi hâlâ bekliyor"
            }

        val action =
            Notification.Action.Builder(
                Icon.createWithResource(
                    context,
                    android.R.drawable.ic_menu_close_clear_cancel
                ),
                "GÖRDÜM",
                acknowledgePendingIntent
            ).build()

        val notification =
            Notification.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.stat_notify_more)
                .setContentTitle(title)
                .setContentText(text.take(120))
                .setStyle(
                    Notification.BigTextStyle()
                        .bigText(text)
                )
                .setContentIntent(openIntent)
                .addAction(action)
                .setAutoCancel(false)
                .setOnlyAlertOnce(false)
                .setCategory(Notification.CATEGORY_REMINDER)
                .setVisibility(Notification.VISIBILITY_PRIVATE)
                .build()

        manager.notify(
            notificationId(eventId),
            notification
        )
    }

    fun cancel(
        context: Context,
        eventId: String
    ) {
        context
            .getSystemService(NotificationManager::class.java)
            .cancel(notificationId(eventId))
    }

    private fun ensureChannel(
        manager: NotificationManager
    ) {
        val channel =
            NotificationChannel(
                CHANNEL_ID,
                "UYAP uyarıları",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description =
                    "Görülmesi gereken UYAP bildirimleri"

                enableVibration(true)
                setShowBadge(true)
            }

        manager.createNotificationChannel(channel)
    }

    private fun notificationId(
        eventId: String
    ): Int =
        eventId.hashCode() and 0x7fffffff
}
