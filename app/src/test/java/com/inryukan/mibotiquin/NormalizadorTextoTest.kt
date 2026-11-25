package com.inryukan.mibotiquin

import com.inryukan.mibotiquin.data.model.Bioequivalente
import com.inryukan.mibotiquin.domain.NormalizadorTexto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NormalizadorTextoTest {

    private val catalogo = listOf(
        Bioequivalente("Losartán", "Losartán Kalman", "50 mg x 30 comprimidos", true, 1290),
        Bioequivalente("Atorvastatina", "Atorvastatina Sandoz", "20 mg x 30 comprimidos", true, 2180),
        Bioequivalente("Omeprazol", "Prilosec 20 mg", "20 mg x 30 cápsulas", false, 11450)
    )

    @Test
    fun `normaliza acentos y mayusculas`() {
        assertEquals("atorvastatina sandoz 20 mg", NormalizadorTexto.normalizar("Atorvastatina Sandoz 20 mg"))
    }

    @Test
    fun `extrae dosis y presentacion`() {
        val texto = "Losartán Kalman 50 mg x 30 comprimidos"
        assertEquals("50 MG", NormalizadorTexto.extraerDosis(texto))
        assertEquals("30 comprimidos", NormalizadorTexto.extraerPresentacion(texto))
    }

    @Test
    fun `encuentra medicamento por marca en texto de boleta`() {
        val texto = "FARMACIA CENTRAL\nLOSARTAN KALMAN 50 MG X 30 COMPRIMIDOS\nTOTAL 12.990"
        val resultado = NormalizadorTexto.buscarCoincidencias(texto, catalogo)
        assertTrue(resultado.isNotEmpty())
        assertEquals("Losartán Kalman", resultado.first().marcaComercial)
    }

    @Test
    fun `encuentra medicamento por principio activo en envase`() {
        val texto = "PRINCIPIO ACTIVO: OMEPRAZOL 20 mg"
        val resultado = NormalizadorTexto.buscarCoincidencias(texto, catalogo)
        assertTrue(resultado.any { it.bioequivalente.not() })
    }
}
