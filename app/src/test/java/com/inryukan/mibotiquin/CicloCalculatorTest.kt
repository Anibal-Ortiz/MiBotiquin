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
    fun `ciclo de 30 dias sin dia de corte`() {
        val ultimo = LocalDate.of(2026, 1, 15)
        val resultado = CicloCalculator.proximoRetiro(millis(ultimo), 30, null, LocalDate.of(2026, 1, 15))
        assertEquals(LocalDate.of(2026, 2, 14), resultado)
    }

    @Test
    fun `dia de corte se respeta aun cuando cae despues del ciclo`() {
        val ultimo = LocalDate.of(2026, 1, 15)
        val resultado = CicloCalculator.proximoRetiro(millis(ultimo), 30, 1, LocalDate.of(2026, 1, 15))
        assertEquals(LocalDate.of(2026, 3, 1), resultado)
    }

    @Test
    fun `dia 31 se ajusta a meses cortos`() {
        assertEquals(LocalDate.of(2026, 2, 28), CicloCalculator.fechaConDia(LocalDate.of(2026, 2, 10), 31))
    }

    @Test
    fun `etiqueta de urgencia`() {
        val hoy = LocalDate.of(2026, 5, 10)
        assertEquals("Disponible hoy", CicloCalculator.etiquetaUrgencia(hoy, hoy))
        assertEquals("Faltan 5 días", CicloCalculator.etiquetaUrgencia(hoy.plusDays(5), hoy))
    }
}
