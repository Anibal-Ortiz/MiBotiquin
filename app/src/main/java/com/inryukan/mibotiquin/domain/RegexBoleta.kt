package com.inryukan.mibotiquin.domain

object RegexBoleta {
    val FECHA_CHILENA: Regex = Regex("""\b\d{2}[/-]\d{2}[/-]\d{2,4}\b""")
    val MONTO_CLP: Regex = Regex("""\$?\s?\d{1,3}(\.\d{3})+""")

    fun fechas(texto: String): List<String> = FECHA_CHILENA.findAll(texto).map { it.value }.distinct().toList()

    fun montos(texto: String): List<String> =
        MONTO_CLP.findAll(texto).map { it.value.trim() }.distinct().toList()
}
