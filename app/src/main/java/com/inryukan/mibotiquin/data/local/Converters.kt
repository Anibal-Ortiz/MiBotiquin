package com.inryukan.mibotiquin.data.local

import androidx.room.TypeConverter
import com.inryukan.mibotiquin.data.local.entity.EstadoReembolso

class Converters {

    @TypeConverter
    fun estadoToString(value: EstadoReembolso?): String? = value?.name

    @TypeConverter
    fun stringToEstado(value: String?): EstadoReembolso? =
        value?.let { runCatching { EstadoReembolso.valueOf(it) }.getOrDefault(EstadoReembolso.NO_APLICA) }
}
