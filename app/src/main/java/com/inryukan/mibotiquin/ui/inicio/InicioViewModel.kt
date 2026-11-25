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
    val gastoMesClp: Int = 0,
    val ahorroEstimadoClp: Int = 0,
    val reembolsosPendientes: Int = 0,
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
        repository.observeRetirosDelMes(Fechas.inicioMes(hoy), Fechas.finMes(hoy)),
        preferences.isPro
    ) { medicamentos, retiros, delMes, isPro ->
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
                var urgencia = CicloCalculator.etiquetaUrgencia(proximo, hoy)
                val cierre = CicloCalculator.diasParaCierreTope(medicamento, hoy)
                if (cierre != null && cierre in 0..7 && ultimo != null) {
                    urgencia += " · Tope seguro cierra en $cierre días"
                }
                TratamientoItem(
                    medicamento = medicamento,
                    ultimoRetiro = ultimo,
                    proximoRetiro = proximo,
                    urgencia = urgencia,
                    codigoValor = ultimo?.codigoBarrasValor,
                    formatoOrdinal = ultimo?.codigoBarrasFormato
                )
            }
            .sortedWith(compareBy<TratamientoItem> { it.proximoRetiro }.thenBy { it.medicamento.nombreComercial })

        val idsPorMedicamento = medicamentos.associateBy { it.id }
        val gasto = delMes.sumOf { it.copagoPagadoClp ?: it.precioNormalClp ?: 0 }
        val ahorro = delMes.sumOf { retiro ->
            CicloCalculator.ahorroEstimado(
                retiro,
                idsPorMedicamento[retiro.medicamentoId]?.porcentajeCobertura
            )
        }
        val pendientes = retiros.count { it.estadoReembolso.name == "PENDIENTE_SEGURO" }

        InicioUiState(
            gastoMesClp = gasto,
            ahorroEstimadoClp = ahorro,
            reembolsosPendientes = pendientes,
            tratamientos = tratamientos,
            isPro = isPro
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = InicioUiState()
    )
}
