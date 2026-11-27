package com.inryukan.mibotiquin.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "retiros_boleta",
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
    indices = [
        Index(value = ["recetaId"]),
        Index(value = ["medicamentoId"]),
        Index(value = ["fechaRetiroMillis"])
    ]
)
data class RetiroBoletaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val recetaId: Long,
    val medicamentoId: Long,
    val fechaRetiroMillis: Long,
    val proximoRetiroMillis: Long,
    val farmaciaNombre: String? = null,
    val codigoBarrasValor: String? = null,
    /** ZXing BarcodeFormat ordinal, as produced by BoletaAnalyzer. */
    val codigoBarrasFormato: Int? = null,
    val rutaImagenBoleta: String? = null,
    @ColumnInfo(defaultValue = "1")
    val cantidadCajas: Int = 1,
    @ColumnInfo(defaultValue = "1")
    val comprimidosDiarios: Int = 1
)
