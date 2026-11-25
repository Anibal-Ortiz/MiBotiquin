package com.inryukan.mibotiquin.ui.caja

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.zxing.BarcodeFormat
import com.inryukan.mibotiquin.data.repository.BotiquinRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CajaUiState(
    val nombreMedicamento: String = "",
    val dosis: String = "",
    val codigoValor: String = "",
    val formato: BarcodeFormat = BarcodeFormat.CODE_128,
    val rutaImagen: String? = null,
    val farmacia: String? = null,
    val cargando: Boolean = true
)

class CajaViewModel(private val repository: BotiquinRepository) : ViewModel() {

    private val _state = MutableStateFlow(CajaUiState())
    val state: StateFlow<CajaUiState> = _state.asStateFlow()

    fun cargar(medicamentoId: Long) {
        viewModelScope.launch {
            _state.update { it.copy(cargando = true) }
            val medicamento = repository.medicamento(medicamentoId)
            val retiro = repository.ultimoRetiro(medicamentoId)
            _state.update { s ->
                s.copy(
                    nombreMedicamento = medicamento?.nombreComercial ?: "Medicamento",
                    dosis = medicamento?.dosisPresentacion.orEmpty(),
                    codigoValor = retiro?.codigoBarrasValor ?: "",
                    formato = retiro?.codigoBarrasFormato?.let { ordinal ->
                        BarcodeFormat.entries.getOrNull(ordinal)
                    } ?: BarcodeFormat.CODE_128,
                    rutaImagen = retiro?.rutaImagenBoleta,
                    farmacia = retiro?.farmaciaNombre,
                    cargando = false
                )
            }
        }
    }
}
