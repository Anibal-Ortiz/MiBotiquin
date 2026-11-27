package com.inryukan.mibotiquin.ui.receta

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.zxing.BarcodeFormat
import com.inryukan.mibotiquin.data.local.entity.MedicamentoEntity
import com.inryukan.mibotiquin.data.local.entity.RecetaEntity
import com.inryukan.mibotiquin.data.repository.BotiquinRepository
import com.inryukan.mibotiquin.data.repository.LineaRecetaParaGuardar
import com.inryukan.mibotiquin.domain.AlarmScheduler
import com.inryukan.mibotiquin.domain.BoletaAnalysisResult
import com.inryukan.mibotiquin.domain.BoletaAnalyzer
import com.inryukan.mibotiquin.domain.CoberturaCalculator
import com.inryukan.mibotiquin.domain.ModoAnalisis
import com.inryukan.mibotiquin.domain.NormalizadorTexto
import com.inryukan.mibotiquin.util.Fechas
import com.inryukan.mibotiquin.util.PresentacionParser
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class CampoLinea { NOMBRE, DOSIS, CICLO, CAJAS, COMPRIMIDOS_DIARIOS, FECHA, FARMACIA, CODIGO }
enum class CampoReceta { FECHA_EMISION, NOTAS, FARMACIA }

data class LineaUi(
    val clave: Long,
    val medicamentoId: Long? = null,
    val nombre: String = "",
    /** True only when the user typed the name; OCR-filled names never show autocomplete. */
    val nombreEscrito: Boolean = false,
    val dosis: String = "",
    val cicloDias: String = "30",
    val cajas: String = "1",
    val comprimidosDiarios: String = "1",
    val fecha: String = "",
    val farmacia: String = "",
    val codigoValor: String = "",
    val codigoFormato: BarcodeFormat? = null,
    val rutaImagen: String? = null,
    val analisis: BoletaAnalysisResult? = null,
    val principioInfo: String? = null,
    val procesando: Boolean = false
)

private data class MedicamentoDetectadoUi(
    val nombre: String,
    val principio: String,
    val presentacion: String,
    val medicamentoId: Long?
)

data class RecetaUiState(
    val medicamentosGuardados: List<MedicamentoEntity> = emptyList(),
    val lineas: List<LineaUi> = listOf(LineaUi(clave = 1)),
    val fechaEmision: String = Fechas.texto(java.time.LocalDate.now()),
    val notas: String = "",
    val farmacia: String = "",
    val editandoRecetaId: Long? = null,
    val guardando: Boolean = false,
    val mensaje: String? = null,
    val error: String? = null
)

class RecetaViewModel(
    private val repository: BotiquinRepository,
    private val analyzer: BoletaAnalyzer,
    private val alarmScheduler: AlarmScheduler
) : ViewModel() {

    private val _state = MutableStateFlow(RecetaUiState())
    val state: StateFlow<RecetaUiState> = _state.asStateFlow()

    private val _guardado = MutableSharedFlow<Long>()
    val guardado: SharedFlow<Long> = _guardado.asSharedFlow()

    private var siguienteClave = 2L

    init {
        viewModelScope.launch {
            repository.observeMedicamentos().collect { medicamentos ->
                _state.update { it.copy(medicamentosGuardados = medicamentos) }
            }
        }
    }

    fun actualizarLinea(clave: Long, campo: CampoLinea, valor: String) {
        _state.update { s ->
            s.copy(
                lineas = s.lineas.map { linea ->
                    if (linea.clave != clave) return@map linea
                    when (campo) {
                        CampoLinea.NOMBRE -> linea.copy(nombre = valor, nombreEscrito = true)
                        CampoLinea.DOSIS -> linea.copy(dosis = valor)
                        CampoLinea.CICLO -> linea.copy(cicloDias = valor)
                        CampoLinea.CAJAS -> linea.copy(cajas = valor)
                        CampoLinea.COMPRIMIDOS_DIARIOS -> linea.copy(comprimidosDiarios = valor)
                        CampoLinea.FECHA -> linea.copy(fecha = valor)
                        CampoLinea.FARMACIA -> linea.copy(farmacia = valor)
                        CampoLinea.CODIGO -> linea.copy(
                            codigoValor = valor,
                            codigoFormato = linea.codigoFormato ?: BarcodeFormat.CODE_128
                        )
                    }
                },
                error = null
            )
        }
    }

    fun actualizarCabecera(campo: CampoReceta, valor: String) {
        _state.update { s ->
            when (campo) {
                CampoReceta.FECHA_EMISION -> s.copy(fechaEmision = valor)
                CampoReceta.NOTAS -> s.copy(notas = valor)
                CampoReceta.FARMACIA -> s.copy(farmacia = valor)
            }
        }
    }

    fun agregarLinea() {
        _state.update { s -> s.copy(lineas = s.lineas + LineaUi(clave = siguienteClave++)) }
    }

    fun quitarLinea(clave: Long) {
        _state.update { s ->
            if (s.lineas.size == 1) return@update s
            s.copy(lineas = s.lineas.filterNot { it.clave == clave })
        }
    }

    fun aplicarPrediccion(
        clave: Long,
        nombre: String,
        presentacion: String,
        principioActivo: String,
        medicamentoId: Long?
    ) {
        _state.update { s ->
            s.copy(
                lineas = s.lineas.map { linea ->
                    if (linea.clave != clave) return@map linea
                    linea.copy(
                        medicamentoId = medicamentoId,
                        nombre = nombre,
                        nombreEscrito = false,
                        dosis = presentacion.ifBlank { linea.dosis },
                        cicloDias = PresentacionParser.cicloDesdePresentacion(presentacion)?.toString()
                            ?: linea.cicloDias,
                        principioInfo = principioActivo.ifBlank { null }
                    )
                }
            )
        }
    }

    fun usarCodigo(clave: Long, valor: String, formato: BarcodeFormat) {
        _state.update { s ->
            s.copy(lineas = s.lineas.map { linea ->
                if (linea.clave == clave) linea.copy(codigoValor = valor, codigoFormato = formato)
                else linea
            })
        }
    }

    fun usarFecha(clave: Long, valor: String) {
        _state.update { s ->
            s.copy(lineas = s.lineas.map { linea ->
                if (linea.clave == clave) linea.copy(fecha = valor.replace('-', '/'))
                else linea
            })
        }
    }

    private fun aplicarDetectado(linea: LineaUi, detectado: MedicamentoDetectadoUi): LineaUi {
        val ciclo = PresentacionParser.cicloDesdePresentacion(detectado.presentacion)?.toString()
            ?: linea.cicloDias
        return linea.copy(
            medicamentoId = detectado.medicamentoId,
            nombre = detectado.nombre,
            nombreEscrito = false,
            dosis = detectado.presentacion.ifBlank { linea.dosis },
            cicloDias = ciclo,
            principioInfo = detectado.principio.ifBlank { null }
        )
    }

    fun analizar(clave: Long, uri: Uri, modo: ModoAnalisis) {
        viewModelScope.launch {
            marcarProcesando(clave, true)
            runCatching { analyzer.analizar(uri, modo) }
                .onSuccess { resultado ->
                    if (modo == ModoAnalisis.BOLETA) {
                        resultado.fechaEmision?.let {
                            actualizarCabecera(CampoReceta.FECHA_EMISION, it)
                        }
                        resultado.farmaciaSugerida?.let {
                            actualizarCabecera(CampoReceta.FARMACIA, it)
                        }
                    }
                    val detectados = resultado.medicamentosDetectados.map {
                        MedicamentoDetectadoUi(it.nombre, it.principioActivo, it.presentacion, null)
                    }.toMutableList()

                    resultado.codigos.forEach { codigo ->
                        repository.medicamentoPorCodigo(codigo.valor)?.let { med ->
                            val nombreGuardado = NormalizadorTexto.normalizar(med.nombreComercial)
                            val clavesDetectadas = detectados
                                .flatMap { listOf(it.nombre, it.principio) }
                                .map { NormalizadorTexto.normalizar(it) }
                                .filter { it.length >= 5 }
                            val esDuplicado = clavesDetectadas.any { clave ->
                                clave == nombreGuardado ||
                                    (nombreGuardado.length >= 5 &&
                                        (clave.contains(nombreGuardado) || nombreGuardado.contains(clave)))
                            }
                            if (!esDuplicado) {
                                detectados += MedicamentoDetectadoUi(
                                    nombre = med.nombreComercial,
                                    principio = "",
                                    presentacion = med.dosisPresentacion,
                                    medicamentoId = med.id
                                )
                            }
                        }
                    }

                    val fechaGeneral = resultado.fechas.firstOrNull()?.replace('-', '/')
                    fun fechaDe(indiceMedicamento: Int): String? =
                        resultado.fechasPorMedicamento.getOrNull(indiceMedicamento)
                            ?.takeIf { it.isNotBlank() }
                            ?.replace('-', '/')
                            ?: fechaGeneral
                    val fecha = fechaDe(0)
                    val farmacia = resultado.farmaciaSugerida
                    val codigos = resultado.codigos
                    val primera = detectados.firstOrNull()
                    val clavesNuevas = detectados.drop(1).indices.map { siguienteClave++ }

                    _state.update { s ->
                        val lineas = s.lineas.toMutableList()
                        val indice = lineas.indexOfFirst { it.clave == clave }
                        if (indice >= 0) {
                            val base = lineas[indice].copy(
                                analisis = resultado,
                                rutaImagen = resultado.rutaImagen,
                                procesando = false,
                                codigoValor = codigos.firstOrNull()?.valor ?: lineas[indice].codigoValor,
                                codigoFormato = codigos.firstOrNull()?.formato ?: lineas[indice].codigoFormato,
                                fecha = fecha ?: lineas[indice].fecha,
                                farmacia = farmacia ?: lineas[indice].farmacia
                            )
                            lineas[indice] = if (primera != null) aplicarDetectado(base, primera) else base

                            detectados.drop(1).forEachIndexed { indiceDetectado, detectado ->
                                val codigo = codigos.getOrNull(indiceDetectado + 1) ?: codigos.firstOrNull()
                                val lineaNueva = LineaUi(
                                    clave = clavesNuevas[indiceDetectado],
                                    analisis = resultado,
                                    rutaImagen = resultado.rutaImagen,
                                    fecha = fechaDe(indiceDetectado + 1).orEmpty(),
                                    farmacia = farmacia.orEmpty(),
                                    codigoValor = codigo?.valor.orEmpty(),
                                    codigoFormato = codigo?.formato
                                )
                                lineas += aplicarDetectado(lineaNueva, detectado)
                            }
                        }
                        s.copy(
                            lineas = lineas,
                            mensaje = if (detectados.size > 1) {
                                "Se detectaron ${detectados.size} medicamentos en la boleta"
                            } else {
                                null
                            }
                        )
                    }
                }
                .onFailure { error ->
                    android.util.Log.e("RecetaViewModel", "Error al analizar imagen", error)
                    marcarProcesando(clave, false)
                    _state.update { it.copy(error = error.message ?: "No se pudo analizar la imagen") }
                }
        }
    }

    private fun marcarProcesando(clave: Long, procesando: Boolean) {
        _state.update { s ->
            s.copy(lineas = s.lineas.map { linea ->
                if (linea.clave == clave) linea.copy(procesando = procesando) else linea
            })
        }
    }

    fun iniciarEdicion(recetaId: Long) {
        viewModelScope.launch {
            val receta = repository.receta(recetaId) ?: return@launch
            val lineas = repository.lineasDeReceta(recetaId).mapIndexed { indice, linea ->
                val retiro = linea.retiro
                LineaUi(
                    clave = siguienteClave++,
                    medicamentoId = linea.medicamento.id,
                    nombre = linea.medicamento.nombreComercial,
                    dosis = linea.medicamento.dosisPresentacion,
                    cicloDias = linea.medicamento.cicloDias.toString(),
                    cajas = (retiro?.cantidadCajas ?: 1).toString(),
                    comprimidosDiarios = (retiro?.comprimidosDiarios ?: 1).toString(),
                    fecha = retiro?.let { Fechas.texto(it.fechaRetiroMillis) }.orEmpty(),
                    farmacia = retiro?.farmaciaNombre.orEmpty(),
                    codigoValor = retiro?.codigoBarrasValor.orEmpty(),
                    codigoFormato = retiro?.codigoBarrasFormato?.let { ordinal ->
                        BarcodeFormat.entries.getOrNull(ordinal)
                    },
                    rutaImagen = retiro?.rutaImagenBoleta
                )
            }.ifEmpty { listOf(LineaUi(clave = siguienteClave++)) }

            _state.update { s ->
                s.copy(
                    fechaEmision = Fechas.texto(receta.fechaEmisionMillis),
                    notas = receta.notas.orEmpty(),
                    farmacia = lineas.firstNotNullOfOrNull {
                        it.farmacia.takeIf { nombre -> nombre.isNotBlank() }
                    }.orEmpty(),
                    editandoRecetaId = recetaId,
                    lineas = lineas
                )
            }
        }
    }

    fun guardar() {
        val s = _state.value
        val lineasValidas = s.lineas.filter { it.nombre.isNotBlank() }
        if (lineasValidas.isEmpty()) {
            _state.update { it.copy(error = "Agrega al menos un medicamento con nombre") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(guardando = true, error = null) }
            runCatching {
                val fechaEmision = Fechas.aMillis(s.fechaEmision) ?: System.currentTimeMillis()
                val receta = RecetaEntity(
                    id = s.editandoRecetaId ?: 0,
                    fechaEmisionMillis = fechaEmision,
                    notas = s.notas.trim().ifBlank { null },
                    activa = true
                )
                val lineas = lineasValidas.mapIndexed { indice, linea ->
                    val ciclo = linea.cicloDias.toIntOrNull()?.coerceIn(1, 365) ?: 30
                    val cajas = linea.cajas.toIntOrNull()?.coerceIn(1, 20) ?: 1
                    val diarios = linea.comprimidosDiarios.toIntOrNull()?.coerceIn(1, 20) ?: 1
                    val diasCobertura = CoberturaCalculator.dias(linea.dosis, cajas, diarios, ciclo)
                    val fechaBoleta = Fechas.aMillis(linea.fecha)
                    val fechaMillis = fechaBoleta ?: System.currentTimeMillis()
                    val proximoMillis = if (fechaBoleta != null) {
                        Fechas.aLas9(
                            java.time.Instant.ofEpochMilli(fechaBoleta)
                                .atZone(java.time.ZoneId.systemDefault()).toLocalDate()
                        )
                    } else {
                        Fechas.aLas9(java.time.LocalDate.now().plusDays(diasCobertura.toLong()))
                    }
                    val codigos: MutableList<Pair<String, Int?>> =
                        (linea.analisis?.codigos?.map { it.valor.trim() to it.formato.ordinal }
                            ?: emptyList()).toMutableList()
                    if (linea.codigoValor.isNotBlank()) {
                        codigos += linea.codigoValor.trim() to linea.codigoFormato?.ordinal
                    }
                    LineaRecetaParaGuardar(
                        medicamento = MedicamentoEntity(
                            id = linea.medicamentoId ?: 0,
                            nombreComercial = linea.nombre.trim(),
                            dosisPresentacion = linea.dosis.trim().ifBlank { "Sin dosis especificada" },
                            cicloDias = ciclo
                        ),
                        orden = indice,
                        fechaRetiroMillis = fechaMillis,
                        proximoRetiroMillis = proximoMillis,
                        cantidadCajas = cajas,
                        comprimidosDiarios = diarios,
                        farmaciaNombre = s.farmacia.trim().ifBlank { null },
                        codigoBarrasValor = linea.codigoValor.trim().ifBlank { null },
                        codigoBarrasFormato = linea.codigoFormato?.ordinal,
                        rutaImagenBoleta = linea.rutaImagen,
                        codigos = codigos
                    )
                }
                val guardada = repository.guardarReceta(receta, lineas, s.editandoRecetaId)
                guardada.retiros.forEach { (retiro, medicamento) ->
                    alarmScheduler.programar(retiro, medicamento)
                }
                guardada.recetaId
            }.onSuccess { id ->
                _state.update { it.copy(guardando = false) }
                _guardado.emit(id)
            }.onFailure { error ->
                _state.update { it.copy(guardando = false, error = error.message ?: "No se pudo guardar la receta") }
            }
        }
    }
}
