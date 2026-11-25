package com.inryukan.mibotiquin.ui.registrar

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.zxing.BarcodeFormat
import com.inryukan.mibotiquin.data.local.entity.MedicamentoEntity
import com.inryukan.mibotiquin.data.local.entity.RetiroBoletaEntity
import com.inryukan.mibotiquin.data.repository.BotiquinRepository
import com.inryukan.mibotiquin.domain.AlarmScheduler
import com.inryukan.mibotiquin.domain.BoletaAnalysisResult
import com.inryukan.mibotiquin.domain.BoletaAnalyzer
import com.inryukan.mibotiquin.domain.CicloCalculator
import com.inryukan.mibotiquin.domain.ModoAnalisis
import com.inryukan.mibotiquin.util.Fechas
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class Campo {
    NOMBRE, DOSIS, CICLO, DIA_CORTE, FECHA, FARMACIA, CODIGO
}

data class RegistrarUiState(
    val medicamentos: List<MedicamentoEntity> = emptyList(),
    val medicamentoSeleccionadoId: Long? = null,
    val nombre: String = "",
    val dosis: String = "",
    val cicloDias: String = "30",
    val diaCorte: String = "",
    val fecha: String = Fechas.texto(java.time.LocalDate.now()),
    val farmacia: String = "",
    val codigoValor: String = "",
    val codigoFormato: BarcodeFormat? = null,
    val rutaImagen: String? = null,
    val analisis: BoletaAnalysisResult? = null,
    val procesando: Boolean = false,
    val guardando: Boolean = false,
    val error: String? = null
)

class RegistrarRetiroViewModel(
    private val repository: BotiquinRepository,
    private val analyzer: BoletaAnalyzer,
    private val alarmScheduler: AlarmScheduler
) : ViewModel() {

    private val _state = MutableStateFlow(RegistrarUiState())
    val state: StateFlow<RegistrarUiState> = _state.asStateFlow()

    private val _guardado = MutableSharedFlow<Long>()
    val guardado: SharedFlow<Long> = _guardado.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.observeMedicamentos().collect { medicamentos ->
                _state.update { it.copy(medicamentos = medicamentos) }
            }
        }
    }

    fun actualizar(campo: Campo, valor: String) {
        _state.update { s ->
            when (campo) {
                Campo.NOMBRE -> s.copy(nombre = valor)
                Campo.DOSIS -> s.copy(dosis = valor)
                Campo.CICLO -> s.copy(cicloDias = valor)
                Campo.DIA_CORTE -> s.copy(diaCorte = valor)
                Campo.FECHA -> s.copy(fecha = valor)
                Campo.FARMACIA -> s.copy(farmacia = valor)
                Campo.CODIGO -> s.copy(
                    codigoValor = valor,
                    codigoFormato = s.codigoFormato ?: BarcodeFormat.CODE_128
                )
            }
        }
    }

    private fun aplicarMedicamento(
        estado: RegistrarUiState,
        medicamento: MedicamentoEntity,
        soloSiVacio: Boolean
    ): RegistrarUiState {
        fun texto(actual: String, nuevo: String) =
            if (!soloSiVacio || actual.isBlank()) nuevo.ifBlank { actual } else actual

        return estado.copy(
            medicamentoSeleccionadoId = medicamento.id,
            nombre = texto(estado.nombre, medicamento.nombreComercial),
            dosis = texto(estado.dosis, medicamento.dosisPresentacion),
            cicloDias = texto(estado.cicloDias, medicamento.cicloDias.toString()),
            diaCorte = texto(estado.diaCorte, medicamento.diaCorteSeguro?.toString().orEmpty())
        )
    }

    fun seleccionarMedicamento(id: Long) {
        viewModelScope.launch {
            val medicamento = repository.medicamento(id) ?: return@launch
            _state.update { aplicarMedicamento(it, medicamento, soloSiVacio = false) }
        }
    }

    /** Applies the OCR suggestion only after the user taps the suggestion chip. */
    fun aplicarSugerencia() {
        val sugerencia = _state.value.analisis?.medicamentoSugerido ?: return
        _state.update { s ->
            s.copy(
                nombre = sugerencia.nombreComercial.ifBlank { s.nombre },
                dosis = sugerencia.dosisPresentacion.ifBlank { s.dosis }
            )
        }
    }

    fun analizar(uri: Uri, modo: ModoAnalisis = ModoAnalisis.BOLETA) {
        viewModelScope.launch {
            _state.update { it.copy(procesando = true, error = null) }
            runCatching { analyzer.analizar(uri, modo) }
                .onSuccess { resultado ->
                    val conocido = resultado.codigos.firstOrNull()?.valor?.let { valor ->
                        repository.medicamentoPorCodigo(valor)
                    }
                    _state.update { s ->
                        val base = s.copy(
                            analisis = resultado,
                            rutaImagen = resultado.rutaImagen,
                            procesando = false,
                            codigoValor = resultado.codigos.firstOrNull()?.valor ?: s.codigoValor,
                            codigoFormato = resultado.codigos.firstOrNull()?.formato ?: s.codigoFormato,
                            fecha = resultado.fechas.firstOrNull()?.replace('-', '/') ?: s.fecha,
                            farmacia = resultado.farmaciaSugerida ?: s.farmacia
                        )
                        if (conocido != null) aplicarMedicamento(base, conocido, soloSiVacio = true) else base
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            procesando = false,
                            error = error.message ?: "No se pudo analizar la imagen"
                        )
                    }
                }
        }
    }

    fun usarCodigo(valor: String, formato: BarcodeFormat) {
        _state.update { it.copy(codigoValor = valor, codigoFormato = formato) }
    }

    fun usarFecha(valor: String) {
        _state.update { it.copy(fecha = valor.replace('-', '/')) }
    }

    private suspend fun guardarAsociaciones(
        codigos: List<Pair<String, Int?>>,
        medicamentoId: Long
    ) {
        codigos.distinctBy { it.first }.filter { it.first.isNotBlank() }.forEach { (valor, formato) ->
            repository.guardarAsociacionCodigo(valor, medicamentoId, formato)
        }
    }

    fun guardar() {
        val s = _state.value
        if (s.nombre.isBlank()) {
            _state.update { it.copy(error = "Ingresa el nombre del medicamento") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(guardando = true, error = null) }
            runCatching {
                val ciclo = s.cicloDias.toIntOrNull()?.coerceIn(1, 365) ?: 30
                val diaCorte = s.diaCorte.toIntOrNull()?.takeIf { it in 1..31 }
                val fechaMillis = Fechas.aMillis(s.fecha) ?: System.currentTimeMillis()
                val medicamentoId = s.medicamentoSeleccionadoId ?: repository.guardarMedicamento(
                    MedicamentoEntity(
                        nombreComercial = s.nombre.trim(),
                        dosisPresentacion = s.dosis.trim().ifBlank { "Sin dosis especificada" },
                        cicloDias = ciclo,
                        diaCorteSeguro = diaCorte
                    )
                )
                val medicamento = repository.medicamento(medicamentoId)
                    ?: error("No se pudo guardar el medicamento")
                val retiro = RetiroBoletaEntity(
                    medicamentoId = medicamentoId,
                    fechaRetiroMillis = fechaMillis,
                    proximoRetiroMillis = Fechas.aLas9(
                        CicloCalculator.proximoRetiro(fechaMillis, ciclo, diaCorte)
                    ),
                    farmaciaNombre = s.farmacia.trim().ifBlank { null },
                    codigoBarrasValor = s.codigoValor.trim().ifBlank { null },
                    codigoBarrasFormato = s.codigoFormato?.ordinal,
                    rutaImagenBoleta = s.rutaImagen
                )
                val retiroId = repository.guardarRetiro(retiro)
                val codigos: MutableList<Pair<String, Int?>> =
                    (s.analisis?.codigos?.map { it.valor.trim() to it.formato.ordinal }
                        ?: emptyList()).toMutableList()
                if (s.codigoValor.isNotBlank()) {
                    codigos.add(s.codigoValor.trim() to s.codigoFormato?.ordinal)
                }
                guardarAsociaciones(codigos, medicamentoId)
                alarmScheduler.programar(retiro.copy(id = retiroId), medicamento)
                retiroId
            }.onSuccess { id ->
                _state.update { it.copy(guardando = false) }
                _guardado.emit(id)
            }.onFailure { error ->
                _state.update {
                    it.copy(guardando = false, error = error.message ?: "No se pudo guardar el retiro")
                }
            }
        }
    }
}
