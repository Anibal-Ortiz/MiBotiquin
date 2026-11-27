package com.inryukan.mibotiquin.util

import com.inryukan.mibotiquin.domain.RegexBoleta
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object Fechas {

    private val formatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    private val meses = mapOf(
        "ene" to 1, "feb" to 2, "mar" to 3, "abr" to 4, "may" to 5, "jun" to 6,
        "jul" to 7, "ago" to 8, "sep" to 9, "sept" to 9, "oct" to 10,
        "nov" to 11, "dic" to 12
    )

    fun texto(fecha: LocalDate): String = fecha.format(formatter)

    fun texto(millis: Long): String =
        Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate().format(formatter)

    fun aMillis(texto: String, hora: Int = 9): Long? {
        val limpio = texto.trim()
        if (limpio.isBlank()) return null

        runCatching { LocalDate.parse(limpio, formatter) }
            .getOrNull()
            ?.let { return it.atTime(hora, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() }

        RegexBoleta.FECHA_TEXTO.find(limpio)?.let { match ->
            val numeros = Regex("""\d+""").findAll(match.value).map { it.value.toInt() }.toList()
            val mesNombre = Regex("""[a-z]+""", RegexOption.IGNORE_CASE).find(match.value)?.value?.lowercase()
            val mes = meses[mesNombre] ?: return null
            val dia = numeros.getOrNull(0) ?: return null
            val anio = numeros.getOrNull(1) ?: return null
            val anioCompleto = if (anio < 100) 2000 + anio else anio
            return runCatching { LocalDate.of(anioCompleto, mes, dia) }
                .getOrNull()
                ?.atTime(hora, 0)
                ?.atZone(ZoneId.systemDefault())
                ?.toInstant()
                ?.toEpochMilli()
        }
        return null
    }

    fun aLas9(fecha: LocalDate): Long = fecha.atTime(9, 0)
        .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    fun inicioMes(fecha: LocalDate = LocalDate.now()): Long =
        fecha.withDayOfMonth(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    fun finMes(fecha: LocalDate = LocalDate.now()): Long =
        YearMonth.from(fecha).atEndOfMonth().atTime(23, 59, 59)
            .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
}
