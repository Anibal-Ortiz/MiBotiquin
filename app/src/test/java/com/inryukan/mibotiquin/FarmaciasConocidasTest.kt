package com.inryukan.mibotiquin

import com.inryukan.mibotiquin.domain.FarmaciasConocidas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FarmaciasConocidasTest {

    @Test
    fun `detecta la cadena aunque el giro diga farmacia y supermercado`() {
        val texto = """
            SALCOBRAND S.A. RUT76.031071-9
            AVDA OHIGGINS N9581L-27 QUILICUR
            GIRO: FARMACIA Y SUPERMERCADO
        """.trimIndent()

        assertEquals("Salcobrand", FarmaciasConocidas.detectar(texto))
    }

    @Test
    fun `el giro por si solo no es una farmacia`() {
        assertNull(FarmaciasConocidas.detectar("GIRO: FARMACIA Y SUPERMERCADO"))
    }

    @Test
    fun `reconoce la cadena cuando el OCR usa guion bajo`() {
        assertEquals("Salcobrand", FarmaciasConocidas.detectar("SALCOBRAND_S,A"))
    }

    @Test
    fun `reconoce otras cadenas chilenas`() {
        assertEquals("Cruz Verde", FarmaciasConocidas.detectar("CRUZ VERDE FARMACIAS"))
        assertEquals("Farmacias Ahumada", FarmaciasConocidas.detectar("FARMACIAS AHUMADA S.A."))
    }
}
