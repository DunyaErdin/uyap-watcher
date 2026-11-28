package com.erdin.uyapwatcher.alerts

import android.content.Context

object UyapAlertStore {

    private const val PREFS = "uyap_alerts"

    fun save(
        context: Context,
        eventId: String,
        text: String,
        receivedAt: Long
    ): Boolean {
        val prefs = prefs(context)

        if (isPending(context, eventId)) {
            return false
        }

        return prefs.edit()
            .putBoolean(pendingKey(eventId), true)
            .putString(textKey(eventId), text)
            .putLong(receivedKey(eventId), receivedAt)
            .commit()
    }

    fun isPending(
        context: Context,
        eventId: String
    ): Boolean =
        prefs(context)
            .getBoolean(pendingKey(eventId), false)

    fun getText(
        context: Context,
        eventId: String
    ): String? =
        prefs(context)
            .getString(textKey(eventId), null)

    fun acknowledge(
        context: Context,
        eventId: String
    ) {
        prefs(context)
            .edit()
            .remove(pendingKey(eventId))
            .remove(textKey(eventId))
            .remove(receivedKey(eventId))
            .commit()
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        )

    private fun pendingKey(id: String) =
        "$id.pending"

    private fun textKey(id: String) =
        "$id.text"

    private fun receivedKey(id: String) =
        "$id.received"
}
