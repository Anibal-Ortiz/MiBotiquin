package com.inryukan.mibotiquin.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "retiros_boleta",
    foreignKeys = [
        ForeignKey(
            entity = MedicamentoEntity::class,
            parentColumns = ["id"],
            childColumns = ["medicamentoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["medicamentoId"]), Index(value = ["fechaRetiroMillis"])]
)
data class RetiroBoletaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val medicamentoId: Long,
    val fechaRetiroMillis: Long,
    val proximoRetiroMillis: Long,
    val farmaciaNombre: String? = null,
    val precioNormalClp: Int? = null,
    val copagoPagadoClp: Int? = null,
    val codigoBarrasValor: String? = null,
    /** ZXing BarcodeFormat ordinal, as produced by BoletaAnalyzer. */
    val codigoBarrasFormato: Int? = null,
    val rutaImagenBoleta: String? = null,
    val estadoReembolso: EstadoReembolso = EstadoReembolso.NO_APLICA
)
