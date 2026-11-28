package com.erdin.uyapwatcher.alerts

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

object ReminderScheduler {

    private val productionDelaysSeconds =
        listOf(
            30L * 60L,
            2L * 60L * 60L,
            6L * 60L * 60L
        )

    private val testDelaysSeconds =
        listOf(
            20L,
            40L,
            60L
        )

    fun schedule(
        context: Context,
        eventId: String,
        fastTest: Boolean = false
    ) {
        val delays =
            if (fastTest) {
                testDelaysSeconds
            } else {
                productionDelaysSeconds
            }

        delays.forEachIndexed {
                index,
                delaySeconds ->

            val stage = index + 1

            val request =
                OneTimeWorkRequestBuilder<ReminderWorker>()
                    .setInitialDelay(
                        delaySeconds,
                        TimeUnit.SECONDS
                    )
                    .setInputData(
                        workDataOf(
                            ReminderWorker.KEY_EVENT_ID to eventId,
                            ReminderWorker.KEY_STAGE to stage
                        )
                    )
                    .addTag(tag(eventId))
                    .build()

            WorkManager
                .getInstance(context)
                .enqueueUniqueWork(
                    workName(eventId, stage),
                    ExistingWorkPolicy.REPLACE,
                    request
                )
        }
    }

    fun cancel(
        context: Context,
        eventId: String
    ) {
        WorkManager
            .getInstance(context)
            .cancelAllWorkByTag(tag(eventId))
    }

    private fun tag(eventId: String) =
        "uyap:$eventId"

    private fun workName(
        eventId: String,
        stage: Int
    ) =
        "uyap:$eventId:$stage"
}
