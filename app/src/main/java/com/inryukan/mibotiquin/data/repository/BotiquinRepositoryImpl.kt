package com.inryukan.mibotiquin.data.repository

import androidx.room.withTransaction
import com.inryukan.mibotiquin.data.backup.BackupPayload
import com.inryukan.mibotiquin.data.local.AppDatabase
import com.inryukan.mibotiquin.data.local.entity.CodigoMedicamentoEntity
import com.inryukan.mibotiquin.data.local.entity.MedicamentoEntity
import com.inryukan.mibotiquin.data.local.entity.RecetaEntity
import com.inryukan.mibotiquin.data.local.entity.RecetaMedicamentoEntity
import com.inryukan.mibotiquin.data.local.entity.RetiroBoletaEntity
import kotlinx.coroutines.flow.Flow

class BotiquinRepositoryImpl(private val database: AppDatabase) : BotiquinRepository {

    private val medicamentoDao = database.medicamentoDao()
    private val retiroDao = database.retiroDao()
    private val codigoDao = database.codigoMedicamentoDao()
    private val recetaDao = database.recetaDao()
    private val recetaMedicamentoDao = database.recetaMedicamentoDao()

    override fun observeMedicamentos(): Flow<List<MedicamentoEntity>> = medicamentoDao.observeTodos()

    override fun observeRetiros(): Flow<List<RetiroBoletaEntity>> = retiroDao.observeHistorial()

    override fun observeRetirosDelMes(desde: Long, hasta: Long): Flow<List<RetiroBoletaEntity>> =
        retiroDao.observeEntre(desde, hasta)

    override fun observeUltimoRetiro(medicamentoId: Long): Flow<RetiroBoletaEntity?> =
        retiroDao.observeUltimoPorMedicamento(medicamentoId)

    override fun observeRecetas(): Flow<List<RecetaEntity>> = recetaDao.observeTodas()

    override fun observeRecetaMedicamentos(): Flow<List<RecetaMedicamentoEntity>> =
        recetaMedicamentoDao.observeTodas()

    override suspend fun medicamento(id: Long): MedicamentoEntity? = medicamentoDao.getById(id)

    override suspend fun retiro(id: Long): RetiroBoletaEntity? = retiroDao.getById(id)

    override suspend fun actualizarRutaImagenBoleta(retiroId: Long, ruta: String) =
        retiroDao.actualizarRutaImagen(retiroId, ruta)

    override suspend fun quitarFotoBoleta(retiroId: Long) =
        retiroDao.quitarRutaImagen(retiroId)

    override suspend fun ultimoRetiro(medicamentoId: Long): RetiroBoletaEntity? =
        retiroDao.ultimoPorMedicamento(medicamentoId)

    override suspend fun guardarMedicamento(medicamento: MedicamentoEntity): Long =
        medicamentoDao.insert(medicamento)

    override suspend fun actualizarMedicamento(medicamento: MedicamentoEntity) =
        medicamentoDao.update(medicamento)

    override suspend fun eliminarMedicamento(id: Long) {
        medicamentoDao.getById(id)?.let { medicamentoDao.delete(it) }
    }

    override suspend fun guardarRetiro(retiro: RetiroBoletaEntity): Long = retiroDao.insert(retiro)

    override suspend fun retirosProximos(desde: Long, hasta: Long): List<RetiroBoletaEntity> =
        retiroDao.proximosEntre(desde, hasta)

    override suspend fun guardarAsociacionCodigo(
        codigo: String,
        medicamentoId: Long,
        formatoOrdinal: Int?
    ) = codigoDao.insertar(CodigoMedicamentoEntity(codigo, medicamentoId, formatoOrdinal))

    override suspend fun medicamentoPorCodigo(codigo: String): MedicamentoEntity? =
        codigoDao.medicamentoIdPorCodigo(codigo)?.let { medicamentoDao.getById(it) }

    override suspend fun guardarReceta(
        receta: RecetaEntity,
        lineas: List<LineaRecetaParaGuardar>,
        recetaIdEditar: Long?
    ): RecetaGuardada = database.withTransaction {
        val recetaId = if (recetaIdEditar != null) {
            recetaDao.update(receta.copy(id = recetaIdEditar))
            retiroDao.deletePorReceta(recetaIdEditar)
            recetaMedicamentoDao.deletePorReceta(recetaIdEditar)
            recetaIdEditar
        } else {
            recetaDao.insert(receta)
        }

        val retirosGuardados = mutableListOf<Pair<RetiroBoletaEntity, MedicamentoEntity>>()
        val vinculos = mutableListOf<RecetaMedicamentoEntity>()

        lineas.forEach { linea ->
            val medicamento = if (linea.medicamento.id != 0L) {
                medicamentoDao.update(linea.medicamento)
                linea.medicamento
            } else {
                val id = medicamentoDao.insert(linea.medicamento)
                linea.medicamento.copy(id = id)
            }
            val retiro = RetiroBoletaEntity(
                recetaId = recetaId,
                medicamentoId = medicamento.id,
                fechaRetiroMillis = linea.fechaRetiroMillis,
                proximoRetiroMillis = linea.proximoRetiroMillis,
                cantidadCajas = linea.cantidadCajas,
                comprimidosDiarios = linea.comprimidosDiarios,
                farmaciaNombre = linea.farmaciaNombre,
                codigoBarrasValor = linea.codigoBarrasValor,
                codigoBarrasFormato = linea.codigoBarrasFormato,
                rutaImagenBoleta = linea.rutaImagenBoleta
            )
            val retiroId = retiroDao.insert(retiro)
            retirosGuardados += retiro.copy(id = retiroId) to medicamento
            vinculos += RecetaMedicamentoEntity(recetaId, medicamento.id, linea.orden)

            linea.codigos.distinctBy { it.first }.filter { it.first.isNotBlank() }
                .forEach { (valor, formato) ->
                    codigoDao.insertar(CodigoMedicamentoEntity(valor, medicamento.id, formato))
                }
        }
        recetaMedicamentoDao.insertAll(vinculos)
        RecetaGuardada(recetaId, retirosGuardados)
    }

    override suspend fun receta(id: Long): RecetaEntity? = recetaDao.getById(id)

    override suspend fun lineasDeReceta(recetaId: Long): List<LineaRecetaGuardada> =
        recetaMedicamentoDao.porReceta(recetaId).mapNotNull { vinculo ->
            val medicamento = medicamentoDao.getById(vinculo.medicamentoId) ?: return@mapNotNull null
            LineaRecetaGuardada(
                medicamento = medicamento,
                retiro = retiroDao.porRecetaYMedicamento(recetaId, medicamento.id),
                orden = vinculo.orden
            )
        }

    override suspend fun eliminarReceta(id: Long) = recetaDao.delete(id)

    override suspend fun exportarDatos(): BackupPayload = database.withTransaction {
        BackupPayload(
            medicamentos = medicamentoDao.getAll(),
            retiros = retiroDao.getAll(),
            codigos = codigoDao.getAll(),
            recetas = recetaDao.getAll(),
            recetaMedicamentos = recetaMedicamentoDao.getAll()
        )
    }

    override suspend fun importarDatos(payload: BackupPayload) = database.withTransaction {
        retiroDao.deleteAll()
        recetaMedicamentoDao.deleteAll()
        codigoDao.deleteAll()
        medicamentoDao.deleteAll()
        recetaDao.deleteAll()

        payload.recetas.forEach { recetaDao.insert(it) }
        payload.medicamentos.forEach { medicamentoDao.insert(it) }
        payload.recetaMedicamentos.forEach { recetaMedicamentoDao.insertAll(listOf(it)) }
        retiroDao.insertAll(payload.retiros)
        codigoDao.insertAll(payload.codigos)
    }
}
