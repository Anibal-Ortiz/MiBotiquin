package com.inryukan.mibotiquin.util

import android.app.Activity
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.ContextWrapper
import android.net.Uri
import android.os.Build
import android.provider.Settings

fun Context.findActivity(): Activity {
    var current = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    error("No Activity found in this context")
}

fun puedeProgramarAlarmasExactas(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
    val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    return manager.canScheduleExactAlarms()
}

fun Intent.abrirAjustesAlarmasExactas(context: Context): Intent {
    val uri = Uri.parse("package:${context.packageName}")
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        this.setAction(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).setData(uri)
    } else {
        this.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).setData(uri)
    }
}
