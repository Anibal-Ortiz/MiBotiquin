package com.inryukan.mibotiquin

import com.inryukan.mibotiquin.domain.NormalizadorTexto
import org.junit.Assert.assertEquals
import org.junit.Test

class NormalizadorTextoTest {

    @Test
    fun `normaliza acentos y mayusculas`() {
        assertEquals(
            "atorvastatina sandoz 20 mg",
            NormalizadorTexto.normalizar("Atorvastatina Sandoz 20 mg")
        )
    }

    @Test
    fun `extrae dosis`() {
        assertEquals("50 MG", NormalizadorTexto.extraerDosis("Losartán Kalman 50 mg x 30 comprimidos"))
        assertEquals("100 MCG", NormalizadorTexto.extraerDosis("Levotiroxina 100 mcg x 100 comprimidos"))
    }

    @Test
    fun `extrae presentacion`() {
        assertEquals(
            "30 comprimidos",
            NormalizadorTexto.extraerPresentacion("Losartán Kalman 50 mg x 30 comprimidos")
        )
    }
}
