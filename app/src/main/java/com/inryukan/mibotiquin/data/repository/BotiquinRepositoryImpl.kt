package com.inryukan.mibotiquin.data.repository

import androidx.room.withTransaction
import com.inryukan.mibotiquin.data.backup.BackupPayload
import com.inryukan.mibotiquin.data.local.AppDatabase
import com.inryukan.mibotiquin.data.local.entity.CodigoMedicamentoEntity
import com.inryukan.mibotiquin.data.local.entity.EstadoReembolso
import com.inryukan.mibotiquin.data.local.entity.MedicamentoEntity
import com.inryukan.mibotiquin.data.local.entity.RetiroBoletaEntity
import kotlinx.coroutines.flow.Flow

class BotiquinRepositoryImpl(private val database: AppDatabase) : BotiquinRepository {

    private val medicamentoDao = database.medicamentoDao()
    private val retiroDao = database.retiroDao()
    private val codigoDao = database.codigoMedicamentoDao()

    override fun observeMedicamentos(): Flow<List<MedicamentoEntity>> = medicamentoDao.observeTodos()

    override fun observeRetiros(): Flow<List<RetiroBoletaEntity>> = retiroDao.observeHistorial()

    override fun observeRetirosDelMes(desde: Long, hasta: Long): Flow<List<RetiroBoletaEntity>> =
        retiroDao.observeEntre(desde, hasta)

    override fun observeUltimoRetiro(medicamentoId: Long): Flow<RetiroBoletaEntity?> =
        retiroDao.observeUltimoPorMedicamento(medicamentoId)

    override suspend fun medicamento(id: Long): MedicamentoEntity? = medicamentoDao.getById(id)

    override suspend fun retiro(id: Long): RetiroBoletaEntity? = retiroDao.getById(id)

    override suspend fun ultimoRetiro(medicamentoId: Long): RetiroBoletaEntity? =
        retiroDao.ultimoPorMedicamento(medicamentoId)

    override suspend fun guardarMedicamento(medicamento: MedicamentoEntity): Long =
        medicamentoDao.insert(medicamento)

    override suspend fun guardarRetiro(retiro: RetiroBoletaEntity): Long = retiroDao.insert(retiro)

    override suspend fun actualizarEstadoRetiro(id: Long, estado: EstadoReembolso) =
        retiroDao.setEstado(id, estado)

    override suspend fun retirosProximos(desde: Long, hasta: Long): List<RetiroBoletaEntity> =
        retiroDao.proximosEntre(desde, hasta)

    override suspend fun guardarAsociacionCodigo(
        codigo: String,
        medicamentoId: Long,
        formatoOrdinal: Int?
    ) = codigoDao.insertar(CodigoMedicamentoEntity(codigo, medicamentoId, formatoOrdinal))

    override suspend fun medicamentoPorCodigo(codigo: String): MedicamentoEntity? =
        codigoDao.medicamentoIdPorCodigo(codigo)?.let { medicamentoDao.getById(it) }

    override suspend fun exportarDatos(): BackupPayload = database.withTransaction {
        BackupPayload(
            medicamentos = medicamentoDao.getAll(),
            retiros = retiroDao.getAll(),
            codigos = codigoDao.getAll()
        )
    }

    override suspend fun importarDatos(payload: BackupPayload) = database.withTransaction {
        retiroDao.deleteAll()
        codigoDao.deleteAll()
        medicamentoDao.deleteAll()
        payload.medicamentos.forEach { medicamentoDao.insert(it) }
        retiroDao.insertAll(payload.retiros)
        codigoDao.insertAll(payload.codigos)
    }
}
