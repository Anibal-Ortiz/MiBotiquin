package com.inryukan.mibotiquin.domain

data class EntradaDiccionarioTexto(
    val nombre: String,
    val principioActivo: String,
    val presentaciones: List<String>
)

data class MedicamentoDetectadoTexto(
    val nombre: String,
    val principioActivo: String,
    val presentacion: String
)

/**
 * Picks at most one dictionary entry per OCR line. With a large dictionary,
 * matching every entry that shares an active ingredient would create many
 * duplicate lines for a single product.
 */
object DetectorMedicamentosTexto {

    fun detectar(
        texto: String,
        entradas: List<EntradaDiccionarioTexto>,
        limite: Int = 10
    ): List<MedicamentoDetectadoTexto> {
        val resultados = linkedMapOf<String, MedicamentoDetectadoTexto>()

        texto.lines()
            .map { it.trim() }
            .filter { it.length >= 6 }
            .forEach { linea ->
                val normalizada = NormalizadorTexto.normalizar(linea)
                val mejor = AliasOCR.detectar(normalizada)
                    ?: mejorCoincidencia(normalizada, entradas)
                    ?: return@forEach
                val clave = NormalizadorTexto.normalizar(mejor.nombre)
                if (clave.isBlank() || resultados.containsKey(clave)) return@forEach

                val presentacion = presentacionPara(linea, mejor)
                resultados[clave] = MedicamentoDetectadoTexto(
                    nombre = mejor.nombre,
                    principioActivo = mejor.principioActivo,
                    presentacion = presentacion
                )
            }

        return resultados.values.take(limite)
    }

    private fun presentacionPara(
        linea: String,
        entrada: EntradaDiccionarioTexto
    ): String {
        val dosis = NormalizadorTexto.extraerDosis(linea)
        if (!dosis.isNullOrBlank()) return dosis

        val numerosLinea = Regex("""\d+""").findAll(linea).map { it.value }.toSet()
        return entrada.presentaciones.firstOrNull { presentacion ->
            val primerNumero = Regex("""\d+""").find(presentacion)?.value
            primerNumero != null && numerosLinea.contains(primerNumero)
        } ?: entrada.presentaciones.firstOrNull().orEmpty()
    }

    private fun mejorCoincidencia(
        lineaNormalizada: String,
        entradas: List<EntradaDiccionarioTexto>
    ): EntradaDiccionarioTexto? {
        val porNombre = entradas
            .filter { entrada ->
                val nombre = NormalizadorTexto.normalizar(entrada.nombre)
                nombre.length >= 4 && lineaNormalizada.contains(nombre)
            }
            .maxByOrNull { NormalizadorTexto.normalizar(it.nombre).length }

        if (porNombre != null) return porNombre

        return entradas
            .filter { entrada ->
                val principio = NormalizadorTexto.normalizar(entrada.principioActivo)
                principio.length >= 5 && lineaNormalizada.contains(principio)
            }
            .maxWithOrNull(
                compareBy<EntradaDiccionarioTexto> { entrada ->
                    NormalizadorTexto.normalizar(entrada.nombre) ==
                        NormalizadorTexto.normalizar(entrada.principioActivo)
                }.thenBy { NormalizadorTexto.normalizar(it.nombre).length }
            )
    }
}
