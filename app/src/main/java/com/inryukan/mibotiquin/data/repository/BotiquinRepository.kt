package com.inryukan.mibotiquin.data.repository

import com.inryukan.mibotiquin.data.backup.BackupPayload
import com.inryukan.mibotiquin.data.local.entity.EstadoReembolso
import com.inryukan.mibotiquin.data.local.entity.MedicamentoEntity
import com.inryukan.mibotiquin.data.local.entity.RetiroBoletaEntity
import kotlinx.coroutines.flow.Flow

interface BotiquinRepository {

    fun observeMedicamentos(): Flow<List<MedicamentoEntity>>
    fun observeRetiros(): Flow<List<RetiroBoletaEntity>>
    fun observeRetirosDelMes(desde: Long, hasta: Long): Flow<List<RetiroBoletaEntity>>
    fun observeUltimoRetiro(medicamentoId: Long): Flow<RetiroBoletaEntity?>

    suspend fun medicamento(id: Long): MedicamentoEntity?
    suspend fun retiro(id: Long): RetiroBoletaEntity?
    suspend fun ultimoRetiro(medicamentoId: Long): RetiroBoletaEntity?
    suspend fun guardarMedicamento(medicamento: MedicamentoEntity): Long
    suspend fun guardarRetiro(retiro: RetiroBoletaEntity): Long
    suspend fun actualizarEstadoRetiro(id: Long, estado: EstadoReembolso)
    suspend fun retirosProximos(desde: Long, hasta: Long): List<RetiroBoletaEntity>

    suspend fun guardarAsociacionCodigo(codigo: String, medicamentoId: Long, formatoOrdinal: Int?)
    suspend fun medicamentoPorCodigo(codigo: String): MedicamentoEntity?

    suspend fun exportarDatos(): BackupPayload
    suspend fun importarDatos(payload: BackupPayload)
}
