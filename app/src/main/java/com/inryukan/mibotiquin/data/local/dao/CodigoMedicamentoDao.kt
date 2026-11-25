package com.inryukan.mibotiquin.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.inryukan.mibotiquin.data.local.entity.CodigoMedicamentoEntity

@Dao
interface CodigoMedicamentoDao {

    @Query("SELECT medicamentoId FROM codigos_medicamento WHERE codigoBarrasValor = :codigo LIMIT 1")
    suspend fun medicamentoIdPorCodigo(codigo: String): Long?

    @Query("SELECT * FROM codigos_medicamento")
    suspend fun getAll(): List<CodigoMedicamentoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(asociacion: CodigoMedicamentoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(asociaciones: List<CodigoMedicamentoEntity>)

    @Query("DELETE FROM codigos_medicamento")
    suspend fun deleteAll()
}
