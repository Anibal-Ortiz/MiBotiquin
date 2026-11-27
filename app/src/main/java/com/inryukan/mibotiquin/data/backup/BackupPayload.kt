package com.inryukan.mibotiquin.data.backup

import com.inryukan.mibotiquin.data.local.entity.CodigoMedicamentoEntity
import com.inryukan.mibotiquin.data.local.entity.MedicamentoEntity
import com.inryukan.mibotiquin.data.local.entity.RecetaEntity
import com.inryukan.mibotiquin.data.local.entity.RecetaMedicamentoEntity
import com.inryukan.mibotiquin.data.local.entity.RetiroBoletaEntity
import org.json.JSONArray
import org.json.JSONObject

data class BackupPayload(
    val version: Int = 1,
    val medicamentos: List<MedicamentoEntity>,
    val retiros: List<RetiroBoletaEntity>,
    val codigos: List<CodigoMedicamentoEntity> = emptyList(),
    val recetas: List<RecetaEntity> = emptyList(),
    val recetaMedicamentos: List<RecetaMedicamentoEntity> = emptyList()
) {
    fun toJson(): String {
        val root = JSONObject()
        root.put("version", version)

        val meds = JSONArray()
        medicamentos.forEach { m ->
            meds.put(
                JSONObject()
                    .put("id", m.id)
                    .put("nombreComercial", m.nombreComercial)
                    .put("dosisPresentacion", m.dosisPresentacion)
                    .put("cicloDias", m.cicloDias)
                    .put("activo", m.activo)
            )
        }
        root.put("medicamentos", meds)

        val retirosJson = JSONArray()
        retiros.forEach { r ->
            retirosJson.put(
                JSONObject()
                    .put("id", r.id)
                    .put("recetaId", r.recetaId)
                    .put("medicamentoId", r.medicamentoId)
                    .put("fechaRetiroMillis", r.fechaRetiroMillis)
                    .put("proximoRetiroMillis", r.proximoRetiroMillis)
                    .put("farmaciaNombre", r.farmaciaNombre)
                    .put("codigoBarrasValor", r.codigoBarrasValor)
                    .put("codigoBarrasFormato", r.codigoBarrasFormato)
                    .put("rutaImagenBoleta", r.rutaImagenBoleta)
                    .put("cantidadCajas", r.cantidadCajas)
                    .put("comprimidosDiarios", r.comprimidosDiarios)
            )
        }
        root.put("retiros", retirosJson)

        val codigosJson = JSONArray()
        codigos.forEach { c ->
            codigosJson.put(
                JSONObject()
                    .put("codigoBarrasValor", c.codigoBarrasValor)
                    .put("medicamentoId", c.medicamentoId)
                    .put("formatoOrdinal", c.formatoOrdinal)
            )
        }
        root.put("codigos", codigosJson)

        val recetasJson = JSONArray()
        recetas.forEach { r ->
            recetasJson.put(
                JSONObject()
                    .put("id", r.id)
                    .put("fechaEmisionMillis", r.fechaEmisionMillis)
                    .put("notas", r.notas)
                    .put("activa", r.activa)
            )
        }
        root.put("recetas", recetasJson)

        val vinculosJson = JSONArray()
        recetaMedicamentos.forEach { v ->
            vinculosJson.put(
                JSONObject()
                    .put("recetaId", v.recetaId)
                    .put("medicamentoId", v.medicamentoId)
                    .put("orden", v.orden)
            )
        }
        root.put("recetaMedicamentos", vinculosJson)
        return root.toString()
    }

    companion object {
        fun fromJson(raw: String): BackupPayload {
            val root = JSONObject(raw)
            val meds = root.getJSONArray("medicamentos")
            val medicamentos = (0 until meds.length()).map { i ->
                val o = meds.getJSONObject(i)
                MedicamentoEntity(
                    id = o.getLong("id"),
                    nombreComercial = o.getString("nombreComercial"),
                    dosisPresentacion = o.getString("dosisPresentacion"),
                    cicloDias = o.getInt("cicloDias"),
                    activo = o.getBoolean("activo")
                )
            }
            val retirosJson = root.getJSONArray("retiros")
            val retiros = (0 until retirosJson.length()).map { i ->
                val o = retirosJson.getJSONObject(i)
                RetiroBoletaEntity(
                    id = o.getLong("id"),
                    recetaId = o.optLong("recetaId", 0L),
                    medicamentoId = o.getLong("medicamentoId"),
                    fechaRetiroMillis = o.getLong("fechaRetiroMillis"),
                    proximoRetiroMillis = o.getLong("proximoRetiroMillis"),
                    farmaciaNombre = o.optStringOrNull("farmaciaNombre"),
                    codigoBarrasValor = o.optStringOrNull("codigoBarrasValor"),
                    codigoBarrasFormato = o.optIntegerOrNull("codigoBarrasFormato"),
                    rutaImagenBoleta = o.optStringOrNull("rutaImagenBoleta"),
                    cantidadCajas = o.optInt("cantidadCajas", 1),
                    comprimidosDiarios = o.optInt("comprimidosDiarios", 1)
                )
            }
            val codigosArray = root.optJSONArray("codigos") ?: JSONArray()
            val codigos = (0 until codigosArray.length()).map { i ->
                val o = codigosArray.getJSONObject(i)
                CodigoMedicamentoEntity(
                    codigoBarrasValor = o.getString("codigoBarrasValor"),
                    medicamentoId = o.getLong("medicamentoId"),
                    formatoOrdinal = o.optIntegerOrNull("formatoOrdinal")
                )
            }
            val recetasArray = root.optJSONArray("recetas") ?: JSONArray()
            val recetas = (0 until recetasArray.length()).map { i ->
                val o = recetasArray.getJSONObject(i)
                RecetaEntity(
                    id = o.getLong("id"),
                    fechaEmisionMillis = o.getLong("fechaEmisionMillis"),
                    notas = o.optStringOrNull("notas"),
                    activa = o.optBoolean("activa", true)
                )
            }
            val vinculosArray = root.optJSONArray("recetaMedicamentos") ?: JSONArray()
            val recetaMedicamentos = (0 until vinculosArray.length()).map { i ->
                val o = vinculosArray.getJSONObject(i)
                RecetaMedicamentoEntity(
                    recetaId = o.getLong("recetaId"),
                    medicamentoId = o.getLong("medicamentoId"),
                    orden = o.optInt("orden", 0)
                )
            }
            return BackupPayload(
                root.optInt("version", 1),
                medicamentos,
                retiros,
                codigos,
                recetas,
                recetaMedicamentos
            )
        }

        private fun JSONObject.optIntegerOrNull(key: String): Int? =
            if (isNull(key)) null else optInt(key)

        private fun JSONObject.optStringOrNull(key: String): String? =
            if (isNull(key)) null else optString(key).ifBlank { null }
    }
}
