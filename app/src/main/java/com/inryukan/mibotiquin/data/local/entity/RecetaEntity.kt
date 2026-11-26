package com.inryukan.mibotiquin.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recetas")
data class RecetaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fechaEmisionMillis: Long,
    val notas: String? = null,
    val activa: Boolean = true
)
