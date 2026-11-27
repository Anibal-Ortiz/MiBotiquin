package com.inryukan.mibotiquin.domain

object RegexBoleta {

    val FECHA_CHILENA: Regex = Regex("""\b\d{2}[/-]\d{2}[/-]\d{2,4}\b""")

    /**
     * Fechas tipo "03-ago-26". El OCR de boletas confunde la "o" con un cero
     * ("03-ag0-26") y a veces pierde un guion ("03-ago 26"), por eso se aceptan
     * ambas formas y cualquier separador entre día, mes y año.
     */
    private const val MESES = "ene|feb|mar|abr|may|jun|jul|a9o|a9|ago|ag0|sep|sept|oct|nov|dic"
    val FECHA_TEXTO: Regex = Regex(
        """\b(\d{1,2})\s*[-/]?\s*($MESES)[a-z0-9]*\s*[-/]?\s*(\d{2,4})\b""",
        RegexOption.IGNORE_CASE
    )

    /** "09-Jul-" → día y mes cuando el OCR pierde el año. */
    private val FECHA_SIN_ANIO: Regex = Regex(
        """\b(\d{1,2})\s*[-/]?\s*($MESES)[a-z0-9]*\s*[-/]?\s*$""",
        RegexOption.IGNORE_CASE
    )

    val MONTO_CLP: Regex = Regex("""\$?\s?\d{1,3}(\.\d{3})+""")

    /**
     * Fecha de emisión impresa en la boleta. Cuando el OCR no captura el año
     * ("09-Jul-"), se toma prestado de otra fecha de la misma boleta.
     */
    fun fechaEmision(texto: String, anioPorDefecto: Int = java.time.LocalDate.now().year): String? {
        val linea = texto.lines().firstOrNull {
            it.contains("FECHA", ignoreCase = true) && it.contains("EMISION", ignoreCase = true)
        } ?: return null

        fechas(linea).firstOrNull()?.let { return conAnioCompleto(it, anioPorDefecto) }

        val resultado = FECHA_SIN_ANIO.find(linea) ?: return null
        val dia = resultado.groupValues[1].toIntOrNull() ?: return null
        val mes = meses[resultado.groupValues[2].lowercase().replace('0', 'o')] ?: return null
        val anio = FECHA_TEXTO.findAll(texto).firstNotNullOfOrNull {
            it.groupValues[3].takeIf { anio -> anio.isNotBlank() }
        } ?: anioPorDefecto.toString()
        return "${dia.toString().padStart(2, '0')}/${mes.toString().padStart(2, '0')}/${anioCompleto(anio)}"
    }

    private fun conAnioCompleto(fecha: String, anioPorDefecto: Int): String {
        val partes = fecha.split('/', '-')
        if (partes.size != 3) return fecha
        return "${partes[0].padStart(2, '0')}/${partes[1].padStart(2, '0')}/${anioCompleto(partes[2], anioPorDefecto)}"
    }

    private fun anioCompleto(anio: String, anioPorDefecto: Int = java.time.LocalDate.now().year): String =
        when (anio.length) {
            4 -> anio
            2 -> "20$anio"
            else -> anioPorDefecto.toString()
        }

    fun fechas(texto: String): List<String> =
        (FECHA_TEXTO.findAll(texto).map { normalizarFechaTexto(it) } +
            FECHA_CHILENA.findAll(texto).map { it.value })
            .distinct()
            .toList()

    fun montos(texto: String): List<String> =
        MONTO_CLP.findAll(texto).map { it.value.trim() }.distinct().toList()

    private val meses = mapOf(
        "ene" to 1, "feb" to 2, "mar" to 3, "abr" to 4, "may" to 5, "jun" to 6,
        "jul" to 7, "ago" to 8, "a9" to 8, "a9o" to 8,
        "sep" to 9, "sept" to 9, "oct" to 10,
        "nov" to 11, "dic" to 12
    )

    private fun normalizarFechaTexto(resultado: MatchResult): String {
        val dia = resultado.groupValues[1].toIntOrNull() ?: return resultado.value
        val mes = meses[resultado.groupValues[2].lowercase().replace('0', 'o')]
            ?: return resultado.value
        val anio = resultado.groupValues[3]
        return "${dia.toString().padStart(2, '0')}/${mes.toString().padStart(2, '0')}/$anio"
    }
}
