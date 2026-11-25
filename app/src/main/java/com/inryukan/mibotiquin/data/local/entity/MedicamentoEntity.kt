package com.inryukan.mibotiquin.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medicamentos")
data class MedicamentoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nombreComercial: String,
    val principioActivo: String,
    val dosisPresentacion: String,
    val esBioequivalente: Boolean,
    val requiereRecetaFisica: Boolean,
    val cicloDias: Int = 30,
    val diaCorteSeguro: Int? = null,
    val porcentajeCobertura: Int? = null,
    val topeMensualClp: Int? = null,
    val activo: Boolean = true
)
