package com.inryukan.mibotiquin.domain

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

object CicloCalculator {

    fun proximoRetiro(
        ultimoRetiroMillis: Long,
        cicloDias: Int,
        hoy: LocalDate = LocalDate.now()
    ): LocalDate {
        val base = Instant.ofEpochMilli(ultimoRetiroMillis)
            .atZone(ZoneId.systemDefault()).toLocalDate()
            .plusDays(cicloDias.coerceAtLeast(1).toLong())
        return if (base.isBefore(hoy)) hoy else base
    }

    fun etiquetaUrgencia(proximo: LocalDate, hoy: LocalDate = LocalDate.now()): String {
        val dias = java.time.temporal.ChronoUnit.DAYS.between(hoy, proximo).toInt()
        return when {
            dias <= 0 -> "Disponible hoy"
            dias == 1 -> "Falta 1 día"
            else -> "Faltan $dias días"
        }
    }
}
