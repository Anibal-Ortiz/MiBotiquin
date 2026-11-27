package com.inryukan.mibotiquin.util

/** Default cycle suggestion taken from the units in a presentation (e.g. "100 comprimidos" -> 100). */
object PresentacionParser {

    private val unidades = Regex(
        """\b(\d+)\s*(?:comprimidos?|cápsulas?|capsulas?|grageas?|tabletas?|supositorios?|óvulos?|ovulos?|sobres?)\b""",
        RegexOption.IGNORE_CASE
    )

    fun comprimidosPorCaja(texto: String): Int? =
        unidades.find(texto)
            ?.groupValues
            ?.getOrNull(1)
            ?.toIntOrNull()
            ?.takeIf { it in 1..365 }

    fun cicloDesdePresentacion(texto: String): Int? = comprimidosPorCaja(texto)
}
