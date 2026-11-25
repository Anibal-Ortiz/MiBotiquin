package com.inryukan.mibotiquin.domain

import android.app.NotificationChannel
import android.app.NotificationManager
import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.core.app.NotificationCompat
import com.inryukan.mibotiquin.MainActivity

object Notificaciones {

    const val CHANNEL_RETIRO = "retiro"
    const val CHANNEL_RECORDATORIO = "recordatorio"

    fun crearCanales(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java)
        val retiro = NotificationChannel(
            CHANNEL_RETIRO,
            "Retiro disponible",
            NotificationManager.IMPORTANCE_HIGH
        ).apply { description = "Aviso el día habilitado para retirar el medicamento" }

        val recordatorio = NotificationChannel(
            CHANNEL_RECORDATORIO,
            "Recordatorio preventivo",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply { description = "Aviso 3 días antes del retiro" }

        manager.createNotificationChannel(retiro)
        manager.createNotificationChannel(recordatorio)
    }

    fun mostrar(
        context: Context,
        requestCode: Int,
        titulo: String,
        texto: String,
        canal: String,
        medicamentoId: Long?
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (medicamentoId != null) putExtra("caja_medicamento_id", medicamentoId)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, canal)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setPriority(
                if (canal == CHANNEL_RETIRO) NotificationCompat.PRIORITY_HIGH
                else NotificationCompat.PRIORITY_DEFAULT
            )
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompatFacade.notify(context, requestCode, notification)
    }

    private object NotificationManagerCompatFacade {
        fun notify(context: Context, id: Int, notification: android.app.Notification) {
            androidx.core.app.NotificationManagerCompat.from(context).notify(id, notification)
        }
    }
}
