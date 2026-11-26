package com.inryukan.mibotiquin.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "receta_medicamento",
    primaryKeys = ["recetaId", "medicamentoId"],
    foreignKeys = [
        ForeignKey(
            entity = RecetaEntity::class,
            parentColumns = ["id"],
            childColumns = ["recetaId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MedicamentoEntity::class,
            parentColumns = ["id"],
            childColumns = ["medicamentoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["medicamentoId"])]
)
data class RecetaMedicamentoEntity(
    val recetaId: Long,
    val medicamentoId: Long,
    val orden: Int = 0
)
