package com.inryukan.mibotiquin

import com.inryukan.mibotiquin.domain.CicloCalculator
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class CicloCalculatorTest {

    private fun millis(fecha: LocalDate): Long =
        fecha.atTime(9, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    @Test
    fun `ciclo simple sin dia de corte`() {
        val ultimo = LocalDate.of(2026, 1, 15)
        val resultado = CicloCalculator.proximoRetiro(millis(ultimo), 30, LocalDate.of(2026, 1, 15))
        assertEquals(LocalDate.of(2026, 2, 14), resultado)
    }

    @Test
    fun `si la fecha ya paso se muestra hoy`() {
        val ultimo = LocalDate.of(2026, 1, 15)
        val resultado = CicloCalculator.proximoRetiro(millis(ultimo), 30, LocalDate.of(2026, 5, 10))
        assertEquals(LocalDate.of(2026, 5, 10), resultado)
    }

    @Test
    fun `etiqueta de urgencia`() {
        val hoy = LocalDate.of(2026, 5, 10)
        assertEquals("Disponible hoy", CicloCalculator.etiquetaUrgencia(hoy, hoy))
        assertEquals("Faltan 5 días", CicloCalculator.etiquetaUrgencia(hoy.plusDays(5), hoy))
    }
}
