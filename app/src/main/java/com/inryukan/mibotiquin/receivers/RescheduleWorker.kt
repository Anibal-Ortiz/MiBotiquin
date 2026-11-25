package com.inryukan.mibotiquin.receivers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.inryukan.mibotiquin.MiBotiquinApp

class RescheduleWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = try {
        (applicationContext as MiBotiquinApp).alarmScheduler.reprogramarTodas()
        Result.success()
    } catch (error: Throwable) {
        Result.retry()
    }
}
