package com.erdin.uyapwatcher.alerts

import android.content.Context

object UyapAlertStore {

    private const val PREFS = "uyap_alerts"
    private const val PENDING_SUFFIX = ".pending"

    data class PendingAlert(val text: String, val receivedAt: Long, val fastTest: Boolean)

    fun hasSeen(context: Context, eventId: String): Boolean =
        prefs(context).contains(pendingKey(eventId))

    fun save(
        context: Context,
        eventId: String,
        text: String,
        receivedAt: Long,
        fastTest: Boolean
    ): Boolean {
        return prefs(context).edit()
            .putBoolean(pendingKey(eventId), true)
            .putString(textKey(eventId), text)
            .putLong(receivedKey(eventId), receivedAt)
            .putBoolean(fastTestKey(eventId), fastTest)
            .commit()
    }

    fun pendingIds(context: Context): List<String> =
        prefs(context).all.entries.mapNotNull { (key, value) ->
            if (key.endsWith(PENDING_SUFFIX) && value == true) {
                key.removeSuffix(PENDING_SUFFIX)
            } else {
                null
            }
        }

    fun getPending(context: Context, eventId: String): PendingAlert? {
        val prefs = prefs(context)
        if (!prefs.getBoolean(pendingKey(eventId), false)) return null

        return PendingAlert(
            text = prefs.getString(textKey(eventId), null) ?: return null,
            receivedAt = prefs.getLong(receivedKey(eventId), 0L),
            fastTest = prefs.getBoolean(fastTestKey(eventId), false)
        )
    }

    fun acknowledge(
        context: Context,
        eventId: String
    ): Boolean =
        prefs(context)
            .edit()
            .putBoolean(pendingKey(eventId), false)
            .remove(textKey(eventId))
            .remove(receivedKey(eventId))
            .remove(fastTestKey(eventId))
            .commit()

    private fun prefs(context: Context) =
        context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        )

    private fun pendingKey(id: String) =
        "$id$PENDING_SUFFIX"

    private fun textKey(id: String) =
        "$id.text"

    private fun receivedKey(id: String) =
        "$id.received"

    private fun fastTestKey(id: String) =
        "$id.fastTest"
}
