package com.inryukan.mibotiquin

import com.inryukan.mibotiquin.domain.CoberturaCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class CoberturaCalculatorTest {

    private val caja = "50 mg x 30 comprimidos"

    @Test
    fun `una caja de 30 comprimidos diarios dura 30 dias`() {
        assertEquals(30, CoberturaCalculator.dias(caja, 1, 1))
    }

    @Test
    fun `dos cajas de 30 comprimidos diarios duran 60 dias`() {
        assertEquals(60, CoberturaCalculator.dias(caja, 2, 1))
    }

    @Test
    fun `dos cajas de 30 con dos comprimidos diarios duran 30 dias`() {
        assertEquals(30, CoberturaCalculator.dias(caja, 2, 2))
    }

    @Test
    fun `sin presentacion usa el ciclo de respaldo`() {
        assertEquals(30, CoberturaCalculator.dias("sin dosis", 3, 1, 30))
    }
}
