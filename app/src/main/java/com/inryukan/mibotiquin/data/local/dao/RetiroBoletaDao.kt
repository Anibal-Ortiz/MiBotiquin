package com.inryukan.mibotiquin.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.inryukan.mibotiquin.data.local.entity.RetiroBoletaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RetiroBoletaDao {

    @Query("SELECT * FROM retiros_boleta ORDER BY fechaRetiroMillis DESC")
    fun observeHistorial(): Flow<List<RetiroBoletaEntity>>

    @Query("SELECT * FROM retiros_boleta WHERE fechaRetiroMillis >= :desde AND fechaRetiroMillis < :hasta ORDER BY fechaRetiroMillis DESC")
    fun observeEntre(desde: Long, hasta: Long): Flow<List<RetiroBoletaEntity>>

    @Query("SELECT * FROM retiros_boleta WHERE medicamentoId = :medicamentoId ORDER BY fechaRetiroMillis DESC LIMIT 1")
    fun observeUltimoPorMedicamento(medicamentoId: Long): Flow<RetiroBoletaEntity?>

    @Query("SELECT * FROM retiros_boleta WHERE medicamentoId = :medicamentoId ORDER BY fechaRetiroMillis DESC LIMIT 1")
    suspend fun ultimoPorMedicamento(medicamentoId: Long): RetiroBoletaEntity?

    @Query("SELECT * FROM retiros_boleta WHERE recetaId = :recetaId AND medicamentoId = :medicamentoId ORDER BY fechaRetiroMillis DESC LIMIT 1")
    suspend fun porRecetaYMedicamento(recetaId: Long, medicamentoId: Long): RetiroBoletaEntity?

    @Query("SELECT * FROM retiros_boleta WHERE recetaId = :recetaId")
    suspend fun porReceta(recetaId: Long): List<RetiroBoletaEntity>

    @Query("DELETE FROM retiros_boleta WHERE recetaId = :recetaId")
    suspend fun deletePorReceta(recetaId: Long)

    @Query("UPDATE retiros_boleta SET rutaImagenBoleta = :ruta WHERE id = :retiroId")
    suspend fun actualizarRutaImagen(retiroId: Long, ruta: String)

    @Query("UPDATE retiros_boleta SET rutaImagenBoleta = NULL WHERE id = :retiroId")
    suspend fun quitarRutaImagen(retiroId: Long)

    @Query("SELECT * FROM retiros_boleta WHERE id = :id")
    suspend fun getById(id: Long): RetiroBoletaEntity?

    @Query("SELECT * FROM retiros_boleta")
    suspend fun getAll(): List<RetiroBoletaEntity>

    @Query("SELECT * FROM retiros_boleta WHERE proximoRetiroMillis >= :desde AND proximoRetiroMillis <= :hasta")
    suspend fun proximosEntre(desde: Long, hasta: Long): List<RetiroBoletaEntity>

    @Insert
    suspend fun insert(retiro: RetiroBoletaEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(retiros: List<RetiroBoletaEntity>)

    @Update
    suspend fun update(retiro: RetiroBoletaEntity)

    @Query("DELETE FROM retiros_boleta")
    suspend fun deleteAll()
}
