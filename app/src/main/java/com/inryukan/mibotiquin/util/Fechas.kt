package com.inryukan.mibotiquin.util

import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object Fechas {

    private val formatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    fun texto(fecha: LocalDate): String = fecha.format(formatter)

    fun texto(millis: Long): String =
        Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate().format(formatter)

    fun aMillis(texto: String, hora: Int = 9): Long? = runCatching {
        LocalDate.parse(texto.trim(), formatter).atTime(hora, 0)
            .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }.getOrNull()

    fun aLas9(fecha: LocalDate): Long = fecha.atTime(9, 0)
        .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    fun inicioMes(fecha: LocalDate = LocalDate.now()): Long =
        fecha.withDayOfMonth(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    fun finMes(fecha: LocalDate = LocalDate.now()): Long =
        YearMonth.from(fecha).atEndOfMonth().atTime(23, 59, 59)
            .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    fun diasHabilesHastaFinDeMes(fecha: LocalDate = LocalDate.now()): Int =
        java.time.temporal.ChronoUnit.DAYS.between(fecha, YearMonth.from(fecha).atEndOfMonth()).toInt()
}
