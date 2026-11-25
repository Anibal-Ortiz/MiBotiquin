package com.inryukan.mibotiquin.domain

import com.inryukan.mibotiquin.data.model.Bioequivalente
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
    private val palabrasGenericas = setOf(
        "generico", "fndr", "laboratorio", "lab", "clp", "mg", "mcg",
        "comprimidos", "capsulas", "tabletas", "sobres", "ampollas"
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

    /** Ranks catalogue entries by how strongly their brand/ingredient appears in the OCR text. */
    fun buscarCoincidencias(texto: String, catalogo: List<Bioequivalente>): List<Bioequivalente> {
        val normalizado = normalizar(texto)
        return catalogo.mapNotNull { item ->
            val marca = normalizar(item.marcaComercial)
            val principio = normalizar(item.principioActivo)
            val tokensMarca = tokens(marca)
            val tokensPrincipio = tokens(principio)
            val coincideMarca = marca.isNotBlank() && normalizado.contains(marca)
            val coincidePrincipio = principio.isNotBlank() && normalizado.contains(principio)
            val puntosMarca = tokensMarca.count { normalizado.contains(it) }
            val puntosPrincipio = tokensPrincipio.count { normalizado.contains(it) }

            val puntos = when {
                coincideMarca -> 100 + puntosPrincipio
                coincidePrincipio && puntosMarca >= 2 -> 80 + puntosMarca
                puntosMarca >= 2 && puntosPrincipio >= 1 -> 60
                coincidePrincipio -> 40
                else -> 0
            }
            if (puntos > 0) item to puntos else null
        }
            .sortedByDescending { it.second }
            .map { it.first }
    }

    fun primerPrincipioEnTexto(texto: String, principios: List<String>): String? {
        val normalizado = normalizar(texto)
        return principios.firstOrNull { normalizado.contains(normalizar(it)) }
    }

    private fun tokens(texto: String): List<String> =
        texto.split(Regex("[^a-z0-9]+"))
            .filter { it.length >= 3 && it !in palabrasGenericas }
}
