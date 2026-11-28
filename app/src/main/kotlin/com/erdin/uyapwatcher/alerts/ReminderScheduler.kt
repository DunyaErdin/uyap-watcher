package com.erdin.uyapwatcher.alerts

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

object ReminderScheduler {

    private const val REPEAT_SECONDS = 6L * 60L * 60L

    private val productionDelaysSeconds =
        listOf(
            30L * 60L,
            2L * 60L * 60L,
            REPEAT_SECONDS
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
        receivedAt: Long,
        fastTest: Boolean
    ) {
        val delays =
            if (fastTest) {
                testDelaysSeconds
            } else {
                productionDelaysSeconds
            }

        val workManager = WorkManager.getInstance(context)
        val ageMillis = (System.currentTimeMillis() - receivedAt).coerceAtLeast(0L)

        delays.forEachIndexed { index, delaySeconds ->
            val remainingMillis = TimeUnit.SECONDS.toMillis(delaySeconds) - ageMillis
            if (remainingMillis <= 0) return@forEachIndexed
            val stage = index + 1

            val request =
                OneTimeWorkRequestBuilder<ReminderWorker>()
                    .setInitialDelay(
                        remainingMillis,
                        TimeUnit.MILLISECONDS
                    )
                    .setInputData(
                        workDataOf(
                            ReminderWorker.KEY_EVENT_ID to eventId,
                            ReminderWorker.KEY_STAGE to stage
                        )
                    )
                    .addTag(tag(eventId))
                    .build()

            workManager.enqueueUniqueWork(
                workName(eventId, stage),
                ExistingWorkPolicy.KEEP,
                request
            )
        }

        if (!fastTest) {
            val repeatMillis = TimeUnit.SECONDS.toMillis(REPEAT_SECONDS)
            val firstDelay = (2 * repeatMillis - ageMillis).coerceAtLeast(0L)
            val request = PeriodicWorkRequestBuilder<ReminderWorker>(
                REPEAT_SECONDS, TimeUnit.SECONDS
            )
                .setInitialDelay(firstDelay, TimeUnit.MILLISECONDS)
                .setInputData(
                    workDataOf(
                        ReminderWorker.KEY_EVENT_ID to eventId,
                        ReminderWorker.KEY_STAGE to 4
                    )
                )
                .addTag(tag(eventId))
                .build()

            workManager.enqueueUniquePeriodicWork(
                "uyap:$eventId:repeat",
                ExistingPeriodicWorkPolicy.KEEP,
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
