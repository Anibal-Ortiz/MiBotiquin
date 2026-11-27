package com.inryukan.mibotiquin

import com.inryukan.mibotiquin.domain.RegexBoleta
import org.junit.Assert.assertEquals
import org.junit.Test

class RegexBoletaTest {

    @Test
    fun `extrae fechas chilenas en ambos formatos`() {
        val texto = "Fecha 15/01/2026 y 16-02-26 y 123/01/2026"
        assertEquals(listOf("15/01/2026", "16-02-26"), RegexBoleta.fechas(texto))
    }

    @Test
    fun `extrae fechas con nombre de mes`() {
        val texto = "FECHA PROX. DESPACHO: 03-ago-26 y 09-JUL-26"
        assertEquals(listOf("03/08/26", "09/07/26"), RegexBoleta.fechas(texto))
    }

    @Test
    fun `extrae montos CLP con puntos de miles`() {
        val texto = "Total $ 12.990 y copago 1.500 y 999"
        assertEquals(listOf("$ 12.990", "1.500"), RegexBoleta.montos(texto))
    }
}
