package com.erdin.uyapwatcher.alerts

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters

class ReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : Worker(appContext, params) {

    override fun doWork(): Result {
        val eventId =
            inputData.getString(KEY_EVENT_ID)
                ?: return Result.failure()

        val stage =
            inputData.getInt(KEY_STAGE, 1)

        if (!UyapAlertStore.isPending(
                applicationContext,
                eventId
            )
        ) {
            return Result.success()
        }

        val text =
            UyapAlertStore.getText(
                applicationContext,
                eventId
            ) ?: return Result.success()

        UyapNotifier.show(
            applicationContext,
            eventId,
            text,
            reminderStage = stage
        )

        return Result.success()
    }

    companion object {
        const val KEY_EVENT_ID = "event_id"
        const val KEY_STAGE = "stage"
    }
}
