package com.inryukan.mibotiquin.domain

import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

object CicloCalculator {

    /**
     * Next enabled date: the later of (last withdrawal + cicloDias) and the next
     * occurrence of diaCorteSeguro. Day 31 is clamped to the last day of short months.
     */
    fun proximoRetiro(
        ultimoRetiroMillis: Long,
        cicloDias: Int,
        diaCorteSeguro: Int?,
        hoy: LocalDate = LocalDate.now()
    ): LocalDate {
        val base = Instant.ofEpochMilli(ultimoRetiroMillis)
            .atZone(ZoneId.systemDefault()).toLocalDate()
            .plusDays(cicloDias.coerceAtLeast(1).toLong())

        val candidato = if (diaCorteSeguro == null) {
            base
        } else {
            var fecha = fechaConDia(base, diaCorteSeguro)
            while (fecha.isBefore(base)) {
                fecha = fechaConDia(fecha.plusMonths(1), diaCorteSeguro)
            }
            fecha
        }

        return if (candidato.isBefore(hoy)) hoy else candidato
    }

    fun fechaConDia(base: LocalDate, dia: Int): LocalDate {
        val diaSeguro = dia.coerceIn(1, 31)
        val diaReal = minOf(diaSeguro, YearMonth.from(base).lengthOfMonth())
        return base.withDayOfMonth(diaReal)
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
