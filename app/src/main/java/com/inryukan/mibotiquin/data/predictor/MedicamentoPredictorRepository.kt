package com.inryukan.mibotiquin.data.predictor

import android.content.Context
import com.inryukan.mibotiquin.data.local.entity.MedicamentoEntity
import com.inryukan.mibotiquin.domain.DetectorMedicamentosTexto
import com.inryukan.mibotiquin.domain.EntradaDiccionarioTexto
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
    private val diccionario: List<EntradaDiccionarioTexto> by lazy { cargarDiccionario() }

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
    fun sugerirVariosDesdeTexto(texto: String): List<SugerenciaPredictor> =
        DetectorMedicamentosTexto.detectar(texto, diccionario, MAX_SUGERENCIAS).map { detectado ->
            SugerenciaPredictor(
                nombre = detectado.nombre,
                principioActivo = detectado.principioActivo,
                presentacion = detectado.presentacion,
                desdeRoom = false
            )
        }

    /** Best dictionary match for OCR text, used by the boleta analyzer. */
    fun sugerirDesdeTexto(texto: String): SugerenciaPredictor? =
        sugerirVariosDesdeTexto(texto).firstOrNull()

    private fun principioDe(nombre: String): String =
        diccionario.firstOrNull {
            NormalizadorTexto.normalizar(it.nombre) == NormalizadorTexto.normalizar(nombre)
        }?.principioActivo.orEmpty()

    private fun cargarDiccionario(): List<EntradaDiccionarioTexto> {
        val crudo = aplicacion.assets.open(ARCHIVO).bufferedReader().use { it.readText() }
        val arreglo = JSONArray(crudo)
        return (0 until arreglo.length()).map { i ->
            val objeto = arreglo.getJSONObject(i)
            val presentaciones = objeto.getJSONArray("presentaciones")
            EntradaDiccionarioTexto(
                nombre = objeto.getString("nombre"),
                principioActivo = objeto.getString("principioActivo"),
                presentaciones = (0 until presentaciones.length()).map { p -> presentaciones.getString(p) }
            )
        }
    }

    private companion object {
        const val ARCHIVO = "diccionario_predictor.json"
        const val MAX_SUGERENCIAS = 10
    }
}
