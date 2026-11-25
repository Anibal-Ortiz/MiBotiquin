package com.inryukan.mibotiquin.data.seed

import android.content.Context
import com.inryukan.mibotiquin.data.model.Bioequivalente
import com.inryukan.mibotiquin.domain.NormalizadorTexto
import org.json.JSONArray

/** Loads the bundled reference price list from assets/bioequivalentes_seed.json. */
class BioequivalenteSeedRepository(private val context: Context) {

    val todos: List<Bioequivalente> by lazy { cargar() }

    fun buscar(query: String): List<Bioequivalente> {
        val q = query.trim()
        if (q.isBlank()) return todos
        return todos.filter {
            it.principioActivo.contains(q, ignoreCase = true) ||
                it.marcaComercial.contains(q, ignoreCase = true) ||
                it.presentacion.contains(q, ignoreCase = true)
        }
    }

    /** Catalogue entries whose brand or active ingredient appears in OCR text. */
    fun buscarEnTexto(texto: String): List<Bioequivalente> =
        NormalizadorTexto.buscarCoincidencias(texto, todos)

    private fun cargar(): List<Bioequivalente> {
        val raw = context.assets.open("bioequivalentes_seed.json").bufferedReader().use { it.readText() }
        val array = JSONArray(raw)
        return (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            Bioequivalente(
                principioActivo = item.getString("principioActivo"),
                marcaComercial = item.getString("marcaComercial"),
                presentacion = item.getString("presentacion"),
                bioequivalente = item.getBoolean("bioequivalente"),
                precioReferencialCenabast = item.getInt("precioReferencialCenabast")
            )
        }
    }
}
