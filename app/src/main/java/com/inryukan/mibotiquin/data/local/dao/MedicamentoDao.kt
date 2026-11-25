package com.inryukan.mibotiquin.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.inryukan.mibotiquin.data.local.entity.MedicamentoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicamentoDao {

    @Query("SELECT * FROM medicamentos WHERE activo = 1 ORDER BY nombreComercial COLLATE NOCASE")
    fun observeActivos(): Flow<List<MedicamentoEntity>>

    @Query("SELECT * FROM medicamentos ORDER BY nombreComercial COLLATE NOCASE")
    fun observeTodos(): Flow<List<MedicamentoEntity>>

    @Query("SELECT * FROM medicamentos WHERE id = :id")
    suspend fun getById(id: Long): MedicamentoEntity?

    @Query("SELECT * FROM medicamentos WHERE activo = 1")
    suspend fun getActivos(): List<MedicamentoEntity>

    @Query("SELECT * FROM medicamentos")
    suspend fun getAll(): List<MedicamentoEntity>

    @Query("DELETE FROM medicamentos")
    suspend fun deleteAll()

    @Insert
    suspend fun insert(medicamento: MedicamentoEntity): Long

    @Update
    suspend fun update(medicamento: MedicamentoEntity)

    @Delete
    suspend fun delete(medicamento: MedicamentoEntity)
}
