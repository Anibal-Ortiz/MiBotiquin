package com.inryukan.mibotiquin

import com.inryukan.mibotiquin.util.PresentacionParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PresentacionParserTest {

    @Test
    fun `cien comprimidos da ciclo cien`() {
        assertEquals(100, PresentacionParser.cicloDesdePresentacion("100 comprimidos"))
    }

    @Test
    fun `toma la cantidad de la presentacion`() {
        assertEquals(30, PresentacionParser.cicloDesdePresentacion("50 mg x 30 comprimidos"))
        assertEquals(20, PresentacionParser.cicloDesdePresentacion("500 mg x 20 cápsulas"))
        assertEquals(60, PresentacionParser.cicloDesdePresentacion("1000 mg x 60 grageas"))
    }

    @Test
    fun `sin unidades contables no sugiere ciclo`() {
        assertNull(PresentacionParser.cicloDesdePresentacion("100 mg/mL x 20 mL gotas"))
    }
}
