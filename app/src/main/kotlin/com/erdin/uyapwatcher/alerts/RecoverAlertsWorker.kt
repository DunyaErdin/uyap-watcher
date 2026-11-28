package com.erdin.uyapwatcher.alerts

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.Operation
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.workDataOf

class RecoverAlertsWorker(appContext: Context, params: WorkerParameters) :
    Worker(appContext, params) {

    override fun doWork(): Result {
        val repost = inputData.getBoolean(KEY_REPOST, false)
        for (eventId in UyapAlertStore.pendingIds(applicationContext)) {
            UyapAlertCoordinator.recover(applicationContext, eventId, repost)
        }
        return Result.success()
    }

    companion object {
        private const val KEY_REPOST = "repost"

        fun enqueue(context: Context, repost: Boolean): Operation {
            val request = OneTimeWorkRequestBuilder<RecoverAlertsWorker>()
                .setInputData(workDataOf(KEY_REPOST to repost))
                .build()
            return WorkManager.getInstance(context).enqueueUniqueWork(
                if (repost) "uyap:restore-after-boot" else "uyap:recover-reminders",
                ExistingWorkPolicy.KEEP,
                request
            )
        }
    }
}
