package com.inryukan.mibotiquin.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.inryukan.mibotiquin.domain.AlarmScheduler
import com.inryukan.mibotiquin.domain.Notificaciones

class RetiroAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val titulo = intent.getStringExtra(AlarmScheduler.EXTRA_TITULO) ?: "Retiro de medicamento"
        val texto = intent.getStringExtra(AlarmScheduler.EXTRA_TEXTO).orEmpty()
        val canal = intent.getStringExtra(AlarmScheduler.EXTRA_CANAL) ?: Notificaciones.CHANNEL_RETIRO
        val medicamentoId = intent.getLongExtra(AlarmScheduler.EXTRA_MEDICAMENTO_ID, -1L)
        val requestCode = intent.getIntExtra(AlarmScheduler.EXTRA_REQUEST_CODE, 0)

        Notificaciones.mostrar(
            context = context.applicationContext,
            requestCode = requestCode,
            titulo = titulo,
            texto = texto,
            canal = canal,
            medicamentoId = medicamentoId.takeIf { it > 0 }
        )
    }
}
