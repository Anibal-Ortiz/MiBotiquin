package com.inryukan.mibotiquin.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "codigos_medicamento",
    foreignKeys = [
        ForeignKey(
            entity = MedicamentoEntity::class,
            parentColumns = ["id"],
            childColumns = ["medicamentoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["medicamentoId"])]
)
data class CodigoMedicamentoEntity(
    @PrimaryKey
    val codigoBarrasValor: String,
    val medicamentoId: Long,
    val formatoOrdinal: Int? = null
)
