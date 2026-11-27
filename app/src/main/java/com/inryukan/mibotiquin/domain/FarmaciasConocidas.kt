package com.inryukan.mibotiquin.domain

/**
 * Local catalogue of Chilean pharmacy chains. The OCR often reads "GIRO:
 * FARMACIA Y SUPERMERCADO" (a business category) instead of the actual brand,
 * so a known chain in the text always wins over the generic line.
 */
object FarmaciasConocidas {

    private val cadenas = listOf(
        "FARMACIAS AHUMADA" to "Farmacias Ahumada",
        "AHUMADA" to "Farmacias Ahumada",
        "SALCOBRAND" to "Salcobrand",
        "CRUZ VERDE" to "Cruz Verde",
        "FARMACIAS EL AMOR" to "Farmacias El Amor",
        "EL AMOR" to "Farmacias El Amor",
        "FARMACIAS LA REINA" to "Farmacias La Reina",
        "FARMACIAS SAN JOSE" to "Farmacias San José",
        "SAN JOSE" to "Farmacias San José",
        "FARMACIAS UDI" to "Farmacias UDI",
        "FARMACIAS MAIPO" to "Farmacias Maipo",
        "FARMACIAS CENTRAL" to "Farmacias Central",
        "NOVASALUD" to "Farmacias Novasalud",
        "FARMACIAS SIMILARES" to "Farmacias Similares",
        "FARMACIAS SAN JOAQUIN" to "Farmacias San Joaquín"
    )

    private val patrones = cadenas
        .sortedByDescending { (alias, _) -> alias.length }
        .map { (alias, nombre) ->
            Regex("""\b${Regex.escape(NormalizadorTexto.normalizar(alias))}\b""") to nombre
        }

    fun detectar(texto: String): String? {
        val normalizado = NormalizadorTexto.normalizar(texto).replace('_', ' ')
        return patrones.firstNotNullOfOrNull { (patron, nombre) ->
            nombre.takeIf { patron.containsMatchIn(normalizado) }
        }
    }
}
