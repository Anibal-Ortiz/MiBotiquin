package com.inryukan.mibotiquin.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

class BootCompletedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val accion = intent.action ?: return
        val esArranque = accion == Intent.ACTION_BOOT_COMPLETED ||
            accion == "android.intent.action.QUICKBOOT_POWERON" ||
            accion == "android.intent.action.LOCKED_BOOT_COMPLETED"
        if (!esArranque) return

        val trabajo = OneTimeWorkRequestBuilder<RescheduleWorker>().build()
        WorkManager.getInstance(context.applicationContext)
            .enqueueUniqueWork(TRABAJO, ExistingWorkPolicy.REPLACE, trabajo)
    }

    private companion object {
        const val TRABAJO = "reprogramar_alarmas_retiro"
    }
}
