package com.inryukan.mibotiquin.domain

import com.inryukan.mibotiquin.util.PresentacionParser

/** Coverage in days from boxes x units per box divided by daily units. */
object CoberturaCalculator {

    fun dias(
        presentacion: String,
        cantidadCajas: Int,
        comprimidosDiarios: Int,
        cicloFallback: Int = 30
    ): Int {
        val unidadesPorCaja = PresentacionParser.comprimidosPorCaja(presentacion)
            ?: return cicloFallback.coerceIn(1, 365)
        val cajas = cantidadCajas.coerceIn(1, 20)
        val diarios = comprimidosDiarios.coerceIn(1, 20)
        return ((unidadesPorCaja * cajas) / diarios).coerceIn(1, 365)
    }
}
