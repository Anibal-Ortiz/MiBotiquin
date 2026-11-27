package com.inryukan.mibotiquin.data.repository

import com.inryukan.mibotiquin.data.backup.BackupPayload
import com.inryukan.mibotiquin.data.local.entity.MedicamentoEntity
import com.inryukan.mibotiquin.data.local.entity.RecetaEntity
import com.inryukan.mibotiquin.data.local.entity.RecetaMedicamentoEntity
import com.inryukan.mibotiquin.data.local.entity.RetiroBoletaEntity
import kotlinx.coroutines.flow.Flow

data class LineaRecetaParaGuardar(
    val medicamento: MedicamentoEntity,
    val orden: Int,
    val fechaRetiroMillis: Long,
    val proximoRetiroMillis: Long,
    val cantidadCajas: Int,
    val comprimidosDiarios: Int,
    val farmaciaNombre: String?,
    val codigoBarrasValor: String?,
    val codigoBarrasFormato: Int?,
    val rutaImagenBoleta: String?,
    val codigos: List<Pair<String, Int?>>
)

data class RecetaGuardada(
    val recetaId: Long,
    val retiros: List<Pair<RetiroBoletaEntity, MedicamentoEntity>>
)

data class LineaRecetaGuardada(
    val medicamento: MedicamentoEntity,
    val retiro: RetiroBoletaEntity?,
    val orden: Int
)

interface BotiquinRepository {

    fun observeMedicamentos(): Flow<List<MedicamentoEntity>>
    fun observeRetiros(): Flow<List<RetiroBoletaEntity>>
    fun observeRetirosDelMes(desde: Long, hasta: Long): Flow<List<RetiroBoletaEntity>>
    fun observeUltimoRetiro(medicamentoId: Long): Flow<RetiroBoletaEntity?>
    fun observeRecetas(): Flow<List<RecetaEntity>>
    fun observeRecetaMedicamentos(): Flow<List<RecetaMedicamentoEntity>>

    suspend fun medicamento(id: Long): MedicamentoEntity?
    suspend fun retiro(id: Long): RetiroBoletaEntity?
    suspend fun actualizarRutaImagenBoleta(retiroId: Long, ruta: String)
    suspend fun quitarFotoBoleta(retiroId: Long)
    suspend fun ultimoRetiro(medicamentoId: Long): RetiroBoletaEntity?
    suspend fun guardarMedicamento(medicamento: MedicamentoEntity): Long
    suspend fun actualizarMedicamento(medicamento: MedicamentoEntity)
    suspend fun eliminarMedicamento(id: Long)
    suspend fun guardarRetiro(retiro: RetiroBoletaEntity): Long
    suspend fun retirosProximos(desde: Long, hasta: Long): List<RetiroBoletaEntity>

    suspend fun guardarAsociacionCodigo(codigo: String, medicamentoId: Long, formatoOrdinal: Int?)
    suspend fun medicamentoPorCodigo(codigo: String): MedicamentoEntity?

    suspend fun guardarReceta(
        receta: RecetaEntity,
        lineas: List<LineaRecetaParaGuardar>,
        recetaIdEditar: Long? = null
    ): RecetaGuardada

    suspend fun receta(id: Long): RecetaEntity?
    suspend fun lineasDeReceta(recetaId: Long): List<LineaRecetaGuardada>
    suspend fun eliminarReceta(id: Long)

    suspend fun exportarDatos(): BackupPayload
    suspend fun importarDatos(payload: BackupPayload)
}
