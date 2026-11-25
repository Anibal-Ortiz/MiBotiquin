package com.inryukan.mibotiquin.ui.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inryukan.mibotiquin.data.local.entity.MedicamentoEntity
import com.inryukan.mibotiquin.data.local.entity.RetiroBoletaEntity
import com.inryukan.mibotiquin.data.preferences.UserPreferencesDataStore
import com.inryukan.mibotiquin.data.repository.BotiquinRepository
import com.inryukan.mibotiquin.domain.CicloCalculator
import com.inryukan.mibotiquin.util.Fechas
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

data class TratamientoItem(
    val medicamento: MedicamentoEntity,
    val ultimoRetiro: RetiroBoletaEntity?,
    val proximoRetiro: LocalDate,
    val urgencia: String,
    val codigoValor: String?,
    val formatoOrdinal: Int?
)

data class InicioUiState(
    val totalRetiros: Int = 0,
    val proximoRetiro: String? = null,
    val tratamientos: List<TratamientoItem> = emptyList(),
    val isPro: Boolean = false
)

class InicioViewModel(
    repository: BotiquinRepository,
    preferences: UserPreferencesDataStore
) : ViewModel() {

    private val hoy = LocalDate.now()

    val uiState: StateFlow<InicioUiState> = combine(
        repository.observeMedicamentos(),
        repository.observeRetiros(),
        preferences.isPro
    ) { medicamentos, retiros, isPro ->
        val porMedicamento = retiros.groupBy { it.medicamentoId }

        val tratamientos = medicamentos
            .filter { it.activo }
            .map { medicamento ->
                val ultimo = porMedicamento[medicamento.id]?.maxByOrNull { it.fechaRetiroMillis }
                val proximo = if (ultimo == null) {
                    hoy
                } else {
                    CicloCalculator.proximoRetiro(
                        ultimo.fechaRetiroMillis,
                        medicamento.cicloDias,
                        medicamento.diaCorteSeguro,
                        hoy
                    )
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
            .sortedWith(compareBy<TratamientoItem> { it.proximoRetiro }.thenBy { it.medicamento.nombreComercial })

        val proximoGlobal = tratamientos.minByOrNull { it.proximoRetiro }?.proximoRetiro

        InicioUiState(
            totalRetiros = retiros.size,
            proximoRetiro = proximoGlobal?.let { Fechas.texto(it) },
            tratamientos = tratamientos,
            isPro = isPro
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = InicioUiState()
    )
}
