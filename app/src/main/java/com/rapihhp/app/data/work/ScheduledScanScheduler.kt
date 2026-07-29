package com.rapihhp.app.data.work

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.rapihhp.app.core.model.ScheduledScanInterval
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScheduledScanScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun schedule(interval: ScheduledScanInterval) {
        val workManager = WorkManager.getInstance(context)
        if (interval == ScheduledScanInterval.DISABLED) {
            workManager.cancelUniqueWork(WORK_NAME)
            return
        }

        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(true)
            .setRequiresStorageNotLow(true)
            .build()

        val request = PeriodicWorkRequestBuilder<ScheduledScanWorker>(
            interval.days,
            TimeUnit.DAYS,
        )
            .setConstraints(constraints)
            .build()

        workManager.enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request,
        )
    }

    companion object {
        const val WORK_NAME = "ScheduledScanWork"
    }
}
