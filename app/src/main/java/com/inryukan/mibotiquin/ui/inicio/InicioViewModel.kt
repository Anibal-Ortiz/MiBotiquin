package com.inryukan.mibotiquin.ui.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inryukan.mibotiquin.data.local.entity.MedicamentoEntity
import com.inryukan.mibotiquin.data.local.entity.RecetaEntity
import com.inryukan.mibotiquin.data.local.entity.RetiroBoletaEntity
import com.inryukan.mibotiquin.data.preferences.UserPreferencesDataStore
import com.inryukan.mibotiquin.data.repository.BotiquinRepository
import com.inryukan.mibotiquin.domain.CicloCalculator
import com.inryukan.mibotiquin.util.Fechas
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class TratamientoItem(
    val medicamento: MedicamentoEntity,
    val ultimoRetiro: RetiroBoletaEntity?,
    val proximoRetiro: LocalDate,
    val urgencia: String,
    val codigoValor: String?,
    val formatoOrdinal: Int?
)

data class RecetaItem(
    val receta: RecetaEntity,
    val tratamientos: List<TratamientoItem>,
    val urgencia: String,
    val proximoRetiro: String?
)

data class InicioUiState(
    val totalRetiros: Int = 0,
    val proximoRetiro: String? = null,
    val recetas: List<RecetaItem> = emptyList(),
    val isPro: Boolean = false
)

class InicioViewModel(
    private val repository: BotiquinRepository,
    preferences: UserPreferencesDataStore
) : ViewModel() {

    private val hoy = LocalDate.now()

    val uiState: StateFlow<InicioUiState> = combine(
        repository.observeRecetas(),
        repository.observeRecetaMedicamentos(),
        repository.observeMedicamentos(),
        repository.observeRetiros(),
        preferences.isPro
    ) { recetas, vinculos, medicamentos, retiros, isPro ->
        val medicamentosPorId = medicamentos.associateBy { it.id }
        val retirosPorClave = retiros
            .groupBy { it.recetaId to it.medicamentoId }
            .mapValues { (_, lista) -> lista.maxByOrNull { it.fechaRetiroMillis } }
        val vinculosPorReceta = vinculos.groupBy { it.recetaId }

        val items = recetas.map { receta ->
            val tratamientos = vinculosPorReceta[receta.id].orEmpty()
                .sortedBy { it.orden }
                .mapNotNull { vinculo ->
                    val medicamento = medicamentosPorId[vinculo.medicamentoId] ?: return@mapNotNull null
                    val ultimo = retirosPorClave[receta.id to medicamento.id]
                    val proximo = if (ultimo == null) {
                        hoy
                    } else {
                        java.time.Instant.ofEpochMilli(ultimo.proximoRetiroMillis)
                            .atZone(java.time.ZoneId.systemDefault()).toLocalDate()
                    }
                    TratamientoItem(
                        medicamento = medicamento,
                        ultimoRetiro = ultimo,
                        proximoRetiro = proximo,
                        urgencia = CicloCalculator.etiquetaUrgencia(proximo, hoy),
                        codigoValor = ultimo?.codigoBarrasValor,
                        formatoOrdinal = ultimo?.codigoBarrasFormato
                    )
                }
                .sortedWith(compareBy<TratamientoItem> { it.proximoRetiro }
                    .thenBy { it.medicamento.nombreComercial })

            val primero = tratamientos.minByOrNull { it.proximoRetiro }?.proximoRetiro
            RecetaItem(
                receta = receta,
                tratamientos = tratamientos,
                urgencia = primero?.let { CicloCalculator.etiquetaUrgencia(it, hoy) }
                    ?: "Sin medicamentos",
                proximoRetiro = primero?.let { Fechas.texto(it) }
            )
        }.sortedWith(
            compareBy<RecetaItem> { item ->
                item.tratamientos.minByOrNull { it.proximoRetiro }?.proximoRetiro ?: LocalDate.MAX
            }.thenByDescending { it.receta.fechaEmisionMillis }
        )

        InicioUiState(
            totalRetiros = retiros.size,
            proximoRetiro = items.firstNotNullOfOrNull { it.proximoRetiro },
            recetas = items,
            isPro = isPro
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = InicioUiState()
    )

    fun eliminarReceta(id: Long) {
        viewModelScope.launch { repository.eliminarReceta(id) }
    }

    fun asignarFoto(retiroId: Long, ruta: String) {
        viewModelScope.launch { repository.actualizarRutaImagenBoleta(retiroId, ruta) }
    }

    fun quitarFoto(retiroId: Long) {
        viewModelScope.launch { repository.quitarFotoBoleta(retiroId) }
    }
}
