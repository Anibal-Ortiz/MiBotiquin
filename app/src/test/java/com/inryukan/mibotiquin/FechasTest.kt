package com.inryukan.mibotiquin

import com.inryukan.mibotiquin.util.Fechas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class FechasTest {

    @Test
    fun `parsea fecha con nombre de mes`() {
        val millis = Fechas.aMillis("03-ago-26") ?: error("No se pudo parsear")
        val fecha = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
        assertEquals(LocalDate.of(2026, 8, 3), fecha)
    }

    @Test
    fun `fecha vacia no genera millis`() {
        assertNull(Fechas.aMillis(""))
    }
}
