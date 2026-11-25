package com.inryukan.mibotiquin.domain

import com.inryukan.mibotiquin.data.local.entity.MedicamentoEntity
import com.inryukan.mibotiquin.data.local.entity.RetiroBoletaEntity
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

    /** Days left before the monthly insurance cap resets, or null if there is no cap. */
    fun diasParaCierreTope(medicamento: MedicamentoEntity, hoy: LocalDate = LocalDate.now()): Int? {
        if (medicamento.topeMensualClp == null) return null
        return java.time.temporal.ChronoUnit.DAYS.between(
            hoy,
            YearMonth.from(hoy).atEndOfMonth()
        ).toInt()
    }

    /** Estimated saving on one purchase using the insurer coverage percentage. */
    fun ahorroEstimado(retiro: RetiroBoletaEntity, porcentajeCobertura: Int?): Int {
        val precio = retiro.precioNormalClp ?: return 0
        val copago = retiro.copagoPagadoClp
        return when {
            copago != null && copago < precio -> precio - copago
            porcentajeCobertura != null -> precio * porcentajeCobertura.coerceIn(0, 100) / 100
            else -> 0
        }
    }
}
