package com.inryukan.mibotiquin.domain

object RegexBoleta {

    val FECHA_CHILENA: Regex = Regex("""\b\d{2}[/-]\d{2}[/-]\d{2,4}\b""")

    /** Fechas tipo "03-ago-26", habituales en las boletas de farmacia chilenas. */
    val FECHA_TEXTO: Regex = Regex(
        """\b\d{1,2}\s*[-/]\s*(ene|feb|mar|abr|may|jun|jul|ago|sep|sept|oct|nov|dic)[a-z]*\s*[-/]\s*\d{2,4}\b""",
        RegexOption.IGNORE_CASE
    )

    val MONTO_CLP: Regex = Regex("""\$?\s?\d{1,3}(\.\d{3})+""")

    fun fechas(texto: String): List<String> =
        (FECHA_TEXTO.findAll(texto).map { normalizarFechaTexto(it.value) } +
            FECHA_CHILENA.findAll(texto).map { it.value })
            .distinct()
            .toList()

    fun montos(texto: String): List<String> =
        MONTO_CLP.findAll(texto).map { it.value.trim() }.distinct().toList()

    private val meses = mapOf(
        "ene" to 1, "feb" to 2, "mar" to 3, "abr" to 4, "may" to 5, "jun" to 6,
        "jul" to 7, "ago" to 8, "sep" to 9, "sept" to 9, "oct" to 10,
        "nov" to 11, "dic" to 12
    )

    private fun normalizarFechaTexto(valor: String): String {
        val numeros = Regex("""\d+""").findAll(valor).map { it.value.toInt() }.toList()
        val mes = meses[Regex("""[a-z]+""", RegexOption.IGNORE_CASE).find(valor)?.value?.lowercase()]
            ?: return valor
        val dia = numeros.getOrNull(0) ?: return valor
        val anio = numeros.getOrNull(1) ?: return valor
        return "${dia.toString().padStart(2, '0')}/${mes.toString().padStart(2, '0')}/$anio"
    }
}
