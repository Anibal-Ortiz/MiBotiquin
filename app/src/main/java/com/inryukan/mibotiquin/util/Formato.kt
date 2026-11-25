package com.inryukan.mibotiquin.util

import java.text.NumberFormat
import java.util.Locale

object Formato {
    private val formatoClp: NumberFormat = NumberFormat.getNumberInstance(Locale.forLanguageTag("es-CL"))

    fun clp(valor: Int?): String = "$" + formatoClp.format(valor ?: 0)

    fun entero(texto: String): Int? = texto.trim().toIntOrNull()
}
