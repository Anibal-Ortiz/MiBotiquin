package com.inryukan.mibotiquin.domain

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.inryukan.mibotiquin.data.local.entity.MedicamentoEntity
import com.inryukan.mibotiquin.data.local.entity.RetiroBoletaEntity
import com.inryukan.mibotiquin.data.repository.BotiquinRepository
import com.inryukan.mibotiquin.receivers.RetiroAlarmReceiver
import com.inryukan.mibotiquin.util.Fechas
import com.inryukan.mibotiquin.util.puedeProgramarAlarmasExactas
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class AlarmScheduler(
    private val context: Context,
    private val repository: BotiquinRepository
) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun programar(retiro: RetiroBoletaEntity, medicamento: MedicamentoEntity) {
        val dia = Instant.ofEpochMilli(retiro.proximoRetiroMillis)
            .atZone(ZoneId.systemDefault()).toLocalDate()
        programarUna(Fechas.aLas9(dia), retiro, medicamento, TIPO_DIA)
        programarUna(Fechas.aLas9(dia.minusDays(3)), retiro, medicamento, TIPO_PREVENTIVO)
    }

    suspend fun reprogramarTodas() {
        val ahora = System.currentTimeMillis()
        val horizonte = ahora + 400L * 24 * 60 * 60 * 1000
        val retiros = repository.retirosProximos(ahora - 60_000L, horizonte)
        retiros.forEach { retiro ->
            repository.medicamento(retiro.medicamentoId)?.let { medicamento ->
                programar(retiro, medicamento)
            }
        }
    }

    private fun programarUna(
        millis: Long,
        retiro: RetiroBoletaEntity,
        medicamento: MedicamentoEntity,
        tipo: Int
    ) {
        if (millis <= System.currentTimeMillis()) return

        val esPreventivo = tipo == TIPO_PREVENTIVO
        val canal = if (esPreventivo) Notificaciones.CHANNEL_RECORDATORIO else Notificaciones.CHANNEL_RETIRO
        val titulo = if (esPreventivo) {
            "Retiro en 3 días: ${medicamento.nombreComercial}"
        } else {
            "Retiro disponible: ${medicamento.nombreComercial}"
        }
        val texto = buildString {
            append(medicamento.dosisPresentacion)
            retiro.farmaciaNombre?.let { append(" · ").append(it) }
            if (medicamento.requiereRecetaFisica) append(" · Lleva tu receta física")
        }

        val requestCode = baseRequestCode(retiro.id) + tipo
        val intent = Intent(context, RetiroAlarmReceiver::class.java).apply {
            putExtra(EXTRA_TITULO, titulo)
            putExtra(EXTRA_TEXTO, texto)
            putExtra(EXTRA_CANAL, canal)
            putExtra(EXTRA_MEDICAMENTO_ID, medicamento.id)
            putExtra(EXTRA_REQUEST_CODE, requestCode)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            !puedeProgramarAlarmasExactas(context)
        ) {
            // Exact alarms need special access on Android 12+; keep an inexact
            // but idle-safe alarm so the reminder is never silently lost.
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pendingIntent)
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pendingIntent)
        }
    }

    fun cancelar(retiroId: Long) {
        listOf(TIPO_DIA, TIPO_PREVENTIVO).forEach { tipo ->
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                baseRequestCode(retiroId) + tipo,
                Intent(context, RetiroAlarmReceiver::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pendingIntent)
        }
    }

    private fun baseRequestCode(retiroId: Long): Int =
        (retiroId % 1_000_000_000L).toInt() * 2

    companion object {
        const val TIPO_DIA = 0
        const val TIPO_PREVENTIVO = 1
        const val EXTRA_TITULO = "titulo"
        const val EXTRA_TEXTO = "texto"
        const val EXTRA_CANAL = "canal"
        const val EXTRA_MEDICAMENTO_ID = "medicamentoId"
        const val EXTRA_REQUEST_CODE = "requestCode"
    }
}
