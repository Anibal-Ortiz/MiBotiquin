package com.inryukan.mibotiquin.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medicamentos")
data class MedicamentoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nombreComercial: String,
    val dosisPresentacion: String,
    val cicloDias: Int = 30,
    val diaCorteSeguro: Int? = null,
    val activo: Boolean = true
)
