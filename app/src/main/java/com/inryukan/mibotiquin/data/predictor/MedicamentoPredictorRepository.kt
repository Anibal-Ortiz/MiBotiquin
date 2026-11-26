package com.inryukan.mibotiquin.data.predictor

import android.content.Context
import com.inryukan.mibotiquin.data.local.entity.MedicamentoEntity
import com.inryukan.mibotiquin.domain.NormalizadorTexto
import org.json.JSONArray

data class SugerenciaPredictor(
    val nombre: String,
    val principioActivo: String,
    val presentacion: String,
    val desdeRoom: Boolean
)

/**
 * Local, offline autocomplete. Its dictionary is authored for this app and is
 * not derived from any government dataset. Room entries always come first.
 */
class MedicamentoPredictorRepository(context: Context) {

    private val aplicacion = context.applicationContext
    private val diccionario: List<EntradaDiccionario> by lazy { cargarDiccionario() }

    fun buscar(query: String, guardados: List<MedicamentoEntity>): List<SugerenciaPredictor> {
        val consulta = NormalizadorTexto.normalizar(query.trim())
        if (consulta.length < 2) return emptyList()

        val delUsuario = guardados
            .filter { NormalizadorTexto.normalizar(it.nombreComercial).contains(consulta) }
            .map { medicamento ->
                SugerenciaPredictor(
                    nombre = medicamento.nombreComercial,
                    principioActivo = principioDe(medicamento.nombreComercial),
                    presentacion = medicamento.dosisPresentacion,
                    desdeRoom = true
                )
            }

        val delDiccionario = diccionario
            .filter { entrada ->
                NormalizadorTexto.normalizar(entrada.nombre).contains(consulta) ||
                    NormalizadorTexto.normalizar(entrada.principioActivo).contains(consulta)
            }
            .take(MAX_SUGERENCIAS)
            .map { entrada ->
                SugerenciaPredictor(
                    nombre = entrada.nombre,
                    principioActivo = entrada.principioActivo,
                    presentacion = entrada.presentaciones.firstOrNull().orEmpty(),
                    desdeRoom = false
                )
            }

        return (delUsuario + delDiccionario)
            .distinctBy { NormalizadorTexto.normalizar(it.nombre) }
            .take(MAX_SUGERENCIAS)
    }

    /** All distinct dictionary medicines mentioned in OCR text (one per detected line). */
    fun sugerirVariosDesdeTexto(texto: String): List<SugerenciaPredictor> {
        val encontrados = linkedMapOf<String, SugerenciaPredictor>()
        texto.lines()
            .map { it.trim() }
            .filter { it.length >= 6 }
            .forEach { linea ->
                val normalizada = NormalizadorTexto.normalizar(linea)
                diccionario.forEach { entrada ->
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
                        encontrados[clave] = SugerenciaPredictor(
                            nombre = entrada.nombre,
                            principioActivo = entrada.principioActivo,
                            presentacion = presentacionFinal,
                            desdeRoom = false
                        )
                    }
                }
            }
        return encontrados.values.take(MAX_SUGERENCIAS)
    }

    /** Best dictionary match for OCR text, used by the boleta analyzer. */
    fun sugerirDesdeTexto(texto: String): SugerenciaPredictor? {
        val normalizado = NormalizadorTexto.normalizar(texto)
        val coincidencia = diccionario.firstOrNull { entrada ->
            val nombre = NormalizadorTexto.normalizar(entrada.nombre)
            val principio = NormalizadorTexto.normalizar(entrada.principioActivo)
            (nombre.length >= 5 && normalizado.contains(nombre)) ||
                (principio.length >= 5 && normalizado.contains(principio))
        } ?: return null
        return SugerenciaPredictor(
            nombre = coincidencia.nombre,
            principioActivo = coincidencia.principioActivo,
            presentacion = coincidencia.presentaciones.firstOrNull().orEmpty(),
            desdeRoom = false
        )
    }

    private fun principioDe(nombre: String): String =
        diccionario.firstOrNull {
            NormalizadorTexto.normalizar(it.nombre) == NormalizadorTexto.normalizar(nombre)
        }?.principioActivo.orEmpty()

    private fun cargarDiccionario(): List<EntradaDiccionario> {
        val crudo = aplicacion.assets.open(ARCHIVO).bufferedReader().use { it.readText() }
        val arreglo = JSONArray(crudo)
        return (0 until arreglo.length()).map { i ->
            val objeto = arreglo.getJSONObject(i)
            val presentaciones = objeto.getJSONArray("presentaciones")
            EntradaDiccionario(
                nombre = objeto.getString("nombre"),
                principioActivo = objeto.getString("principioActivo"),
                presentaciones = (0 until presentaciones.length()).map { p -> presentaciones.getString(p) }
            )
        }
    }

    private data class EntradaDiccionario(
        val nombre: String,
        val principioActivo: String,
        val presentaciones: List<String>
    )

    private companion object {
        const val ARCHIVO = "diccionario_predictor.json"
        const val MAX_SUGERENCIAS = 10
    }
}
