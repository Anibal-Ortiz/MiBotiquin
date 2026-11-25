package com.inryukan.mibotiquin.data.model

data class Bioequivalente(
    val principioActivo: String,
    val marcaComercial: String,
    val presentacion: String,
    val bioequivalente: Boolean,
    val precioReferencialCenabast: Int
)
