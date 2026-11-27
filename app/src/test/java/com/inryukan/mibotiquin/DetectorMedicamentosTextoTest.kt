package com.inryukan.mibotiquin

import com.inryukan.mibotiquin.domain.DetectorMedicamentosTexto
import com.inryukan.mibotiquin.domain.EntradaDiccionarioTexto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DetectorMedicamentosTextoTest {

    private val entradas = listOf(
        EntradaDiccionarioTexto("Sertralina", "Sertralina", listOf("50 mg x 30 comprimidos")),
        EntradaDiccionarioTexto("Losartán", "Losartán", listOf("50 mg x 30 comprimidos")),
        EntradaDiccionarioTexto("Eutirox", "Levotiroxina", listOf("50 mcg x 100 comprimidos", "100 mcg x 100 comprimidos")),
        EntradaDiccionarioTexto("Glafornil XR", "Metformina", listOf("750 mg x 30 comprimidos")),
        EntradaDiccionarioTexto("GlafornilXR", "Metformina", listOf("750 mg x 30 comprimidos")),
        EntradaDiccionarioTexto("Alfexa", "Fexofenadina", listOf("180 mg x 30 comprimidos")),
        EntradaDiccionarioTexto("Xanax", "Alprazolam", listOf("0,5 mg x 30 comprimidos")),
        EntradaDiccionarioTexto("Prinivil", "Lisinopril", listOf("10 mg x 30 comprimidos")),
        EntradaDiccionarioTexto("Lisinopril", "Lisinopril", listOf("10 mg x 30 comprimidos")),
        EntradaDiccionarioTexto("Sertralina Sandoz", "Sertralina", listOf("50 mg x 30 comprimidos")),
        EntradaDiccionarioTexto("Sertralina Mintlab", "Sertralina", listOf("100 mg x 30 comprimidos")),
        EntradaDiccionarioTexto("Losartán Sandoz", "Losartán", listOf("50 mg x 30 comprimidos")),
        EntradaDiccionarioTexto("Glucophage", "Metformina", listOf("850 mg x 30 comprimidos"))
    )

    @Test
    fun `detecta los cinco medicamentos de la receta`() {
        val texto = """
            0430595 SERTRALINA (B) 5 01,00
            0436798 LOSARTAN (B) 50m 01,00
            2013213 (R) EUTIROX 100m 01,00
            2015001 GLAFORNIL XR (R) 01,00
            3310201 ALFEXA (B) 180mg 01,00
        """.trimIndent()

        val detectados = DetectorMedicamentosTexto.detectar(texto, entradas)

        assertEquals(5, detectados.size)
        assertEquals(
            setOf("Sertralina", "Losartán", "Eutirox", "Glafornil XR", "Alfexa"),
            detectados.map { it.nombre }.toSet()
        )
        assertTrue(detectados.none { it.nombre == "GlafornilXR" })
        assertTrue(detectados.first { it.nombre == "Alfexa" }.principioActivo == "Fexofenadina")
        assertEquals(
            "100 mcg x 100 comprimidos",
            detectados.first { it.nombre == "Eutirox" }.presentacion
        )
    }

    @Test
    fun `una linea con principio comun no genera multiples medicamentos`() {
        val texto = "0430595 SERTRALINA (B) 5 01,00"

        val detectados = DetectorMedicamentosTexto.detectar(texto, entradas)

        assertEquals(1, detectados.size)
        assertEquals("Sertralina", detectados.first().nombre)
        assertTrue(detectados.none { it.nombre.startsWith("Sertralina ") })
    }

    @Test
    fun `una linea sin coincidencias no lanza excepcion`() {
        val texto = "TOTAL BOLETA 21.990 IVA INCLUIDO"

        val detectados = DetectorMedicamentosTexto.detectar(texto, entradas)

        assertTrue(detectados.isEmpty())
    }

    @Test
    fun `detecta combinacion y segundo medicamento con OCR ruidoso`() {
        val texto = """
            0580802 LOSARTANHIDR0C ( 01,00
            3400243 BISOPRIL (B) 1.2 01,00
        """.trimIndent()

        val detectados = DetectorMedicamentosTexto.detectar(texto, entradas)

        assertEquals(
            setOf("Losartán/Hidroclorotiazida", "Bisopril"),
            detectados.map { it.nombre }.toSet()
        )
        assertEquals("Bisoprolol", detectados.first { it.nombre == "Bisopril" }.principioActivo)
        assertTrue(detectados.none { it.nombre == "Losartán" })
    }

    @Test
    fun `detecta marcas comerciales alias`() {
        val texto = """
            3310201 XANAX (B) 0,5mg 01,00
            0436798 PRINIVIL 10mg 01,00
        """.trimIndent()

        val detectados = DetectorMedicamentosTexto.detectar(texto, entradas)

        assertEquals(setOf("Xanax", "Prinivil"), detectados.map { it.nombre }.toSet())
        assertTrue(detectados.none { it.nombre == "Lisinopril" })
    }
}
