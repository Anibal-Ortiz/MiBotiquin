package com.inryukan.mibotiquin.ui.receta

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.zxing.BarcodeFormat
import com.inryukan.mibotiquin.MiBotiquinApp
import com.inryukan.mibotiquin.data.local.entity.MedicamentoEntity
import com.inryukan.mibotiquin.data.predictor.SugerenciaPredictor
import com.inryukan.mibotiquin.domain.ModoAnalisis
import com.inryukan.mibotiquin.ui.AppViewModelFactory
import com.inryukan.mibotiquin.ui.components.CampoTexto
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecetaScreen(
    app: MiBotiquinApp,
    onVolver: () -> Unit,
    recetaIdEditar: Long? = null,
    viewModel: RecetaViewModel = viewModel(factory = AppViewModelFactory(app))
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var claveCamara by remember { mutableStateOf(-1L) }
    var modoFoto by remember { mutableStateOf(ModoAnalisis.BOLETA) }
    val uriFoto = remember { mutableStateOf<Uri?>(null) }

    val tomarFoto = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { exito ->
        if (exito) uriFoto.value?.let { viewModel.analizar(claveCamara, it, modoFoto) }
    }
    val permisoCamara = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) uriFoto.value?.let { tomarFoto.launch(it) }
    }
    val elegirFoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.analizar(claveCamara, uri, ModoAnalisis.BOLETA)
    }

    fun abrirCamara(clave: Long, modo: ModoAnalisis) {
        claveCamara = clave
        modoFoto = modo
        val archivo = File(context.filesDir, "boletas/camara_${System.currentTimeMillis()}.jpg")
        archivo.parentFile?.mkdirs()
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo)
        uriFoto.value = uri
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            permisoCamara.launch(Manifest.permission.CAMERA)
        } else {
            tomarFoto.launch(uri)
        }
    }

    LaunchedEffect(recetaIdEditar) {
        if (recetaIdEditar != null) viewModel.iniciarEdicion(recetaIdEditar)
    }
    LaunchedEffect(Unit) {
        viewModel.guardado.collect { onVolver() }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(if (state.editandoRecetaId != null) "Editar receta" else "Registrar receta") },
            navigationIcon = {
                IconButton(onClick = onVolver) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CampoTexto(
                "Fecha de emisión (dd/MM/aaaa)",
                state.fechaEmision,
                onCambio = { viewModel.actualizarCabecera(CampoReceta.FECHA_EMISION, it) }
            )
            CampoTexto(
                "Notas de la receta (opcional)",
                state.notas,
                onCambio = { viewModel.actualizarCabecera(CampoReceta.NOTAS, it) },
                unaLinea = false
            )

            Text(
                "Medicamentos de la receta (${state.lineas.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            state.lineas.forEachIndexed { indice, linea ->
                LineaCard(
                    app = app,
                    linea = linea,
                    indice = indice,
                    guardados = state.medicamentosGuardados,
                    puedeQuitar = state.lineas.size > 1,
                    onCampo = { campo, valor -> viewModel.actualizarLinea(linea.clave, campo, valor) },
                    onPrediccion = { nombre, dosis, principio, medicamentoId ->
                        viewModel.aplicarPrediccion(linea.clave, nombre, dosis, principio, medicamentoId)
                    },
                    onQuitar = { viewModel.quitarLinea(linea.clave) },
                    onCamara = { modo -> abrirCamara(linea.clave, modo) },
                    onGaleria = {
                        claveCamara = linea.clave
                        elegirFoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onCodigo = { valor, formato -> viewModel.usarCodigo(linea.clave, valor, formato) },
                    onFecha = { valor -> viewModel.usarFecha(linea.clave, valor) }
                )
            }

            Button(onClick = { viewModel.agregarLinea() }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.padding(4.dp))
                Text("Agregar medicamento")
            }

            state.mensaje?.let {
                Text(it, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            }
            state.error?.let { Text("Error: $it", color = MaterialTheme.colorScheme.error) }

            Button(
                onClick = { viewModel.guardar() },
                enabled = !state.guardando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.guardando) CircularProgressIndicator(modifier = Modifier.height(20.dp))
                Spacer(Modifier.padding(4.dp))
                Text("Guardar receta")
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun LineaCard(
    app: MiBotiquinApp,
    linea: LineaUi,
    indice: Int,
    guardados: List<MedicamentoEntity>,
    puedeQuitar: Boolean,
    onCampo: (CampoLinea, String) -> Unit,
    onPrediccion: (String, String, String, Long?) -> Unit,
    onQuitar: () -> Unit,
    onCamara: (ModoAnalisis) -> Unit,
    onGaleria: () -> Unit,
    onCodigo: (String, BarcodeFormat) -> Unit,
    onFecha: (String) -> Unit
) {
    val sugerencias = remember(linea.nombre, guardados) {
        app.predictor.buscar(linea.nombre, guardados)
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Medicamento ${indice + 1}", fontWeight = FontWeight.Bold)
                if (puedeQuitar) {
                    IconButton(onClick = onQuitar) {
                        Icon(Icons.Default.Close, contentDescription = "Quitar medicamento")
                    }
                }
            }

            OutlinedTextField(
                value = linea.nombre,
                onValueChange = { onCampo(CampoLinea.NOMBRE, it) },
                label = { Text("Nombre (escribe para ver sugerencias)") },
                modifier = Modifier.fillMaxWidth()
            )
            linea.principioInfo?.let {
                Text("Principio activo: $it", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            }
            if (sugerencias.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(sugerencias) { sugerencia ->
                        SugerenciaChip(sugerencia) {
                            onPrediccion(
                                sugerencia.nombre,
                                sugerencia.presentacion,
                                sugerencia.principioActivo,
                                if (sugerencia.desdeRoom) guardados.firstOrNull {
                                    it.nombreComercial == sugerencia.nombre
                                }?.id else null
                            )
                        }
                    }
                }
            }

            CampoTexto("Dosis / presentación", linea.dosis, onCambio = { onCampo(CampoLinea.DOSIS, it) })
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CampoTexto(
                    "Ciclo (días)", linea.cicloDias,
                    { onCampo(CampoLinea.CICLO, it) },
                    modifier = Modifier.weight(1f),
                    tipo = KeyboardType.Number
                )
                CampoTexto(
                    "Cajas", linea.cajas,
                    { onCampo(CampoLinea.CAJAS, it) },
                    modifier = Modifier.weight(1f),
                    tipo = KeyboardType.Number
                )
                CampoTexto(
                    "Comprimidos diarios", linea.comprimidosDiarios,
                    { onCampo(CampoLinea.COMPRIMIDOS_DIARIOS, it) },
                    modifier = Modifier.weight(1f),
                    tipo = KeyboardType.Number
                )
            }

            Text("Boleta", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = { onCamara(ModoAnalisis.BOLETA) }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null)
                    Spacer(Modifier.padding(4.dp))
                    Text("Tomar foto")
                }
                Button(onClick = onGaleria, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                    Spacer(Modifier.padding(4.dp))
                    Text("Subir boleta")
                }
            }
            Button(onClick = { onCamara(ModoAnalisis.ENVASE) }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.CameraAlt, contentDescription = null)
                Spacer(Modifier.padding(4.dp))
                Text("Foto del envase")
            }

            if (linea.procesando) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.height(20.dp))
                    Spacer(Modifier.padding(8.dp))
                    Text("Analizando imagen…")
                }
            }

            linea.analisis?.let { analisis ->
                analisis.medicamentoSugerido?.let { sugerencia ->
                    Text(
                        "OCR sugiere: ${sugerencia.nombreComercial} · ${sugerencia.dosisPresentacion}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                if (analisis.codigos.isNotEmpty()) {
                    Text("Códigos detectados", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(analisis.codigos) { codigo ->
                            FilterChip(
                                selected = linea.codigoValor == codigo.valor,
                                onClick = { onCodigo(codigo.valor, codigo.formato) },
                                label = { Text("${codigo.valor} · ${codigo.formatoNombre}") }
                            )
                        }
                    }
                }
                if (analisis.fechas.isNotEmpty()) {
                    Text("Fechas detectadas", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(analisis.fechas) { fecha ->
                            FilterChip(
                                selected = linea.fecha == fecha.replace('-', '/'),
                                onClick = { onFecha(fecha) },
                                label = { Text(fecha) }
                            )
                        }
                    }
                }
            }

            CampoTexto("Fecha de retiro de la boleta (opcional)", linea.fecha, onCambio = { onCampo(CampoLinea.FECHA, it) })
            CampoTexto("Farmacia", linea.farmacia, onCambio = { onCampo(CampoLinea.FARMACIA, it) })
            CampoTexto("Código de barras", linea.codigoValor, onCambio = { onCampo(CampoLinea.CODIGO, it) })
        }
    }
}

@Composable
private fun SugerenciaChip(sugerencia: SugerenciaPredictor, onClick: () -> Unit) {
    FilterChip(
        selected = false,
        onClick = onClick,
        label = {
            Text(
                listOfNotNull(
                    sugerencia.nombre,
                    sugerencia.principioActivo.ifBlank { null },
                    sugerencia.presentacion.ifBlank { null }
                ).joinToString(" · ")
            )
        }
    )
}
