package com.inryukan.mibotiquin.domain

import java.text.Normalizer
import java.util.Locale

/** Pure text helpers used to turn OCR output into medication suggestions. */
object NormalizadorTexto {

    private val marcasDiakriticas = Regex("\\p{M}")
    private val dosisRegex = Regex(
        """\b\d+(?:[.,]\d+)?\s*(?:mg|mcg|µg|ug|g|ui)\b""",
        RegexOption.IGNORE_CASE
    )
    private val presentacionRegex = Regex(
        """\b\d+\s*(?:comprimidos?|capsulas?|tabletas?|ampollas?|sobres?|ml)\b""",
        RegexOption.IGNORE_CASE
    )

    fun normalizar(texto: String): String =
        Normalizer.normalize(texto, Normalizer.Form.NFD)
            .replace(marcasDiakriticas, "")
            .lowercase(Locale.ROOT)

    fun extraerDosis(texto: String): String? =
        dosisRegex.find(normalizar(texto))?.value
            ?.replace("µg", "mcg")
            ?.replace("ug", "mcg")
            ?.uppercase(Locale.ROOT)

    fun extraerPresentacion(texto: String): String? =
        presentacionRegex.find(normalizar(texto))?.value
}
