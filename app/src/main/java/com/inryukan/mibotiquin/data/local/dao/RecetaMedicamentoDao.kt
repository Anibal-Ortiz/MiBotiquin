package com.inryukan.mibotiquin.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.inryukan.mibotiquin.data.local.entity.RecetaMedicamentoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecetaMedicamentoDao {

    @Query("SELECT * FROM receta_medicamento ORDER BY recetaId, orden")
    fun observeTodas(): Flow<List<RecetaMedicamentoEntity>>

    @Query("SELECT * FROM receta_medicamento WHERE recetaId = :recetaId ORDER BY orden")
    suspend fun porReceta(recetaId: Long): List<RecetaMedicamentoEntity>

    @Query("SELECT * FROM receta_medicamento")
    suspend fun getAll(): List<RecetaMedicamentoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(vinculos: List<RecetaMedicamentoEntity>)

    @Query("DELETE FROM receta_medicamento WHERE recetaId = :recetaId")
    suspend fun deletePorReceta(recetaId: Long)

    @Query("DELETE FROM receta_medicamento")
    suspend fun deleteAll()
}
