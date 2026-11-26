package com.inryukan.mibotiquin.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.inryukan.mibotiquin.data.local.entity.RecetaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecetaDao {

    @Query("SELECT * FROM recetas ORDER BY fechaEmisionMillis DESC")
    fun observeTodas(): Flow<List<RecetaEntity>>

    @Query("SELECT * FROM recetas WHERE id = :id")
    suspend fun getById(id: Long): RecetaEntity?

    @Query("SELECT * FROM recetas")
    suspend fun getAll(): List<RecetaEntity>

    @Insert
    suspend fun insert(receta: RecetaEntity): Long

    @Update
    suspend fun update(receta: RecetaEntity)

    @Query("DELETE FROM recetas WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM recetas")
    suspend fun deleteAll()
}
