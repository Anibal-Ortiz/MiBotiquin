package com.inryukan.mibotiquin.data.backup

import com.inryukan.mibotiquin.data.local.entity.CodigoMedicamentoEntity
import com.inryukan.mibotiquin.data.local.entity.EstadoReembolso
import com.inryukan.mibotiquin.data.local.entity.MedicamentoEntity
import com.inryukan.mibotiquin.data.local.entity.RetiroBoletaEntity
import org.json.JSONArray
import org.json.JSONObject

data class BackupPayload(
    val version: Int = 1,
    val medicamentos: List<MedicamentoEntity>,
    val retiros: List<RetiroBoletaEntity>,
    val codigos: List<CodigoMedicamentoEntity> = emptyList()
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
                    .put("principioActivo", m.principioActivo)
                    .put("dosisPresentacion", m.dosisPresentacion)
                    .put("esBioequivalente", m.esBioequivalente)
                    .put("requiereRecetaFisica", m.requiereRecetaFisica)
                    .put("cicloDias", m.cicloDias)
                    .put("diaCorteSeguro", m.diaCorteSeguro)
                    .put("porcentajeCobertura", m.porcentajeCobertura)
                    .put("topeMensualClp", m.topeMensualClp)
                    .put("activo", m.activo)
            )
        }
        root.put("medicamentos", meds)

        val retirosJson = JSONArray()
        retiros.forEach { r ->
            retirosJson.put(
                JSONObject()
                    .put("id", r.id)
                    .put("medicamentoId", r.medicamentoId)
                    .put("fechaRetiroMillis", r.fechaRetiroMillis)
                    .put("proximoRetiroMillis", r.proximoRetiroMillis)
                    .put("farmaciaNombre", r.farmaciaNombre)
                    .put("precioNormalClp", r.precioNormalClp)
                    .put("copagoPagadoClp", r.copagoPagadoClp)
                    .put("codigoBarrasValor", r.codigoBarrasValor)
                    .put("codigoBarrasFormato", r.codigoBarrasFormato)
                    .put("rutaImagenBoleta", r.rutaImagenBoleta)
                    .put("estadoReembolso", r.estadoReembolso.name)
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
                    principioActivo = o.getString("principioActivo"),
                    dosisPresentacion = o.getString("dosisPresentacion"),
                    esBioequivalente = o.getBoolean("esBioequivalente"),
                    requiereRecetaFisica = o.getBoolean("requiereRecetaFisica"),
                    cicloDias = o.getInt("cicloDias"),
                    diaCorteSeguro = o.optIntegerOrNull("diaCorteSeguro"),
                    porcentajeCobertura = o.optIntegerOrNull("porcentajeCobertura"),
                    topeMensualClp = o.optIntegerOrNull("topeMensualClp"),
                    activo = o.getBoolean("activo")
                )
            }
            val retirosJson = root.getJSONArray("retiros")
            val retiros = (0 until retirosJson.length()).map { i ->
                val o = retirosJson.getJSONObject(i)
                RetiroBoletaEntity(
                    id = o.getLong("id"),
                    medicamentoId = o.getLong("medicamentoId"),
                    fechaRetiroMillis = o.getLong("fechaRetiroMillis"),
                    proximoRetiroMillis = o.getLong("proximoRetiroMillis"),
                    farmaciaNombre = o.optStringOrNull("farmaciaNombre"),
                    precioNormalClp = o.optIntegerOrNull("precioNormalClp"),
                    copagoPagadoClp = o.optIntegerOrNull("copagoPagadoClp"),
                    codigoBarrasValor = o.optStringOrNull("codigoBarrasValor"),
                    codigoBarrasFormato = o.optIntegerOrNull("codigoBarrasFormato"),
                    rutaImagenBoleta = o.optStringOrNull("rutaImagenBoleta"),
                    estadoReembolso = runCatching {
                        EstadoReembolso.valueOf(o.optString("estadoReembolso", "NO_APLICA"))
                    }.getOrDefault(EstadoReembolso.NO_APLICA)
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
            return BackupPayload(root.optInt("version", 1), medicamentos, retiros, codigos)
        }

        private fun JSONObject.optIntegerOrNull(key: String): Int? =
            if (isNull(key)) null else optInt(key)

        private fun JSONObject.optStringOrNull(key: String): String? =
            if (isNull(key)) null else optString(key).ifBlank { null }
    }
}
