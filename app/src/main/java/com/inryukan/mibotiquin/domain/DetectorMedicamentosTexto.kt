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

/** Pure multi-medicine matcher used by the predictor and the OCR analyzer. */
object DetectorMedicamentosTexto {

    fun detectar(
        texto: String,
        entradas: List<EntradaDiccionarioTexto>,
        limite: Int = 10
    ): List<MedicamentoDetectadoTexto> {
        val encontrados = linkedMapOf<String, MedicamentoDetectadoTexto>()
        texto.lines()
            .map { it.trim() }
            .filter { it.length >= 6 }
            .forEach { linea ->
                val normalizada = NormalizadorTexto.normalizar(linea)
                entradas.forEach { entrada ->
                    val nombre = NormalizadorTexto.normalizar(entrada.nombre)
                    val principio = NormalizadorTexto.normalizar(entrada.principioActivo)
                    val coincide = (nombre.length >= 4 && normalizada.contains(nombre)) ||
                        (principio.length >= 5 && normalizada.contains(principio))
                    val clave = NormalizadorTexto.normalizar(entrada.nombre)
                    if (coincide && !encontrados.containsKey(clave)) {
                        val dosis = NormalizadorTexto.extraerDosis(linea)
                        val presentacion = NormalizadorTexto.extraerPresentacion(linea)
                        val presentacionFinal = listOfNotNull(dosis, presentacion).joinToString(" · ")
                            .ifBlank { entrada.presentaciones.firstOrNull().orEmpty() }
                        encontrados[clave] = MedicamentoDetectadoTexto(
                            nombre = entrada.nombre,
                            principioActivo = entrada.principioActivo,
                            presentacion = presentacionFinal
                        )
                    }
                }
            }
        return encontrados.values.take(limite)
    }
}
