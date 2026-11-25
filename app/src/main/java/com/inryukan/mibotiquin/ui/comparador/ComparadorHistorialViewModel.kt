package com.inryukan.mibotiquin.ui.comparador

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inryukan.mibotiquin.data.local.entity.EstadoReembolso
import com.inryukan.mibotiquin.data.local.entity.MedicamentoEntity
import com.inryukan.mibotiquin.data.model.Bioequivalente
import com.inryukan.mibotiquin.data.repository.BotiquinRepository
import com.inryukan.mibotiquin.data.seed.BioequivalenteSeedRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch

class ComparadorHistorialViewModel(
    private val repository: BotiquinRepository,
    private val seed: BioequivalenteSeedRepository
) : ViewModel() {

    private val query = MutableStateFlow("")

    val bioequivalentes: StateFlow<List<Bioequivalente>> = query
        .map { seed.buscar(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), seed.todos)

    val historial: StateFlow<List<com.inryukan.mibotiquin.data.local.entity.RetiroBoletaEntity>> =
        repository.observeRetiros()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _mensaje = MutableSharedFlow<String>()
    val mensaje: SharedFlow<String> = _mensaje.asSharedFlow()

    fun buscar(texto: String) {
        query.value = texto
    }

    fun marcarReembolsado(id: Long) {
        viewModelScope.launch {
            repository.actualizarEstadoRetiro(id, EstadoReembolso.REEMBOLSADO)
            _mensaje.emit("Boleta marcada como reembolsada")
        }
    }

    fun crearTratamiento(item: Bioequivalente) {
        viewModelScope.launch {
            repository.guardarMedicamento(
                MedicamentoEntity(
                    nombreComercial = item.marcaComercial,
                    principioActivo = item.principioActivo,
                    dosisPresentacion = item.presentacion,
                    esBioequivalente = item.bioequivalente,
                    requiereRecetaFisica = true
                )
            )
            _mensaje.emit("Tratamiento agregado: ${item.marcaComercial}")
        }
    }
}
