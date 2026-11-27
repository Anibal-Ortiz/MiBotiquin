package com.inryukan.mibotiquin.ui.receta

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.inryukan.mibotiquin.ui.components.BotonCalmo
import com.inryukan.mibotiquin.ui.components.CampoHoja
import com.inryukan.mibotiquin.ui.components.CampoTexto
import com.inryukan.mibotiquin.ui.components.FondoCalmo
import com.inryukan.mibotiquin.ui.components.HojaReceta
import com.inryukan.mibotiquin.ui.components.TarjetaSuave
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

    fun abrirGaleria(clave: Long) {
        claveCamara = clave
        elegirFoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    val claveBoleta = state.lineas.firstOrNull()?.clave ?: -1L

    LaunchedEffect(recetaIdEditar) {
        if (recetaIdEditar != null) viewModel.iniciarEdicion(recetaIdEditar)
    }
    LaunchedEffect(Unit) {
        viewModel.guardado.collect { onVolver() }
    }

    FondoCalmo {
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
            TarjetaSuave {
                Text(
                    "Generar receta desde una boleta",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "La foto genera la receta completa: detecta los medicamentos y llena cada hoja automáticamente.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = { abrirCamara(claveBoleta, ModoAnalisis.BOLETA) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Tomar foto")
                    }
                    Button(onClick = { abrirGaleria(claveBoleta) }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Subir boleta")
                    }
                }
            }

            CampoTexto(
                "Farmacia",
                state.farmacia,
                onCambio = { viewModel.actualizarCabecera(CampoReceta.FARMACIA, it) }
            )
            CampoTexto(
                "Fecha de emisión (dd/MM/aaaa)",
                state.fechaEmision,
                onCambio = { viewModel.actualizarCabecera(CampoReceta.FECHA_EMISION, it) }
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
                    onCodigo = { valor, formato -> viewModel.usarCodigo(linea.clave, valor, formato) },
                    onFecha = { valor -> viewModel.usarFecha(linea.clave, valor) }
                )
            }

            BotonCalmo(
                texto = "+ Agregar medicamento",
                onClick = { viewModel.agregarLinea() },
                modifier = Modifier.fillMaxWidth()
            )

            state.mensaje?.let {
                Text(it, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            }
            state.error?.let { Text("Error: $it", color = MaterialTheme.colorScheme.error) }

            CampoTexto(
                "Notas de la receta (opcional)",
                state.notas,
                onCambio = { viewModel.actualizarCabecera(CampoReceta.NOTAS, it) },
                unaLinea = false
            )

            BotonCalmo(
                texto = if (state.guardando) "Guardando…" else "Guardar receta",
                onClick = { viewModel.guardar() },
                enabled = !state.guardando,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(24.dp))
        }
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
    onCodigo: (String, BarcodeFormat) -> Unit,
    onFecha: (String) -> Unit
) {
    val sugerencias = remember(linea.nombre, guardados, linea.nombreEscrito) {
        if (linea.nombreEscrito) app.predictor.buscar(linea.nombre, guardados) else emptyList()
    }

    HojaReceta(numero = indice + 1) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            if (puedeQuitar) {
                IconButton(onClick = onQuitar) {
                    Icon(Icons.Default.Close, contentDescription = "Quitar medicamento")
                }
            }
        }

        CampoHoja(
            etiqueta = "Nombre (escribe para ver sugerencias)",
            valor = linea.nombre,
            onCambio = { onCampo(CampoLinea.NOMBRE, it) }
        )
        linea.principioInfo?.let {
            Text(
                "Principio activo: $it",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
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

        CampoHoja(
            etiqueta = "Dosis / presentación",
            valor = linea.dosis,
            onCambio = { onCampo(CampoLinea.DOSIS, it) }
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CampoHoja(
                "Ciclo (días)", linea.cicloDias,
                { onCampo(CampoLinea.CICLO, it) },
                modifier = Modifier.weight(1f),
                tipo = KeyboardType.Number
            )
            CampoHoja(
                "Cajas", linea.cajas,
                { onCampo(CampoLinea.CAJAS, it) },
                modifier = Modifier.weight(1f),
                tipo = KeyboardType.Number
            )
            CampoHoja(
                "Comprimidos diarios", linea.comprimidosDiarios,
                { onCampo(CampoLinea.COMPRIMIDOS_DIARIOS, it) },
                modifier = Modifier.weight(1f),
                tipo = KeyboardType.Number
            )
        }

        Spacer(Modifier.height(16.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
        )
        Spacer(Modifier.height(12.dp))

        if (linea.procesando) {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.height(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Analizando imagen…")
            }
        }

        linea.analisis?.let { analisis ->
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

        Spacer(Modifier.height(12.dp))
        CampoHoja(
            etiqueta = "Fecha de retiro de la boleta (opcional)",
            valor = linea.fecha,
            onCambio = { onCampo(CampoLinea.FECHA, it) }
        )
        Spacer(Modifier.height(8.dp))
        CampoHoja(
            etiqueta = "Código de barras",
            valor = linea.codigoValor,
            onCambio = { onCampo(CampoLinea.CODIGO, it) }
        )

        Spacer(Modifier.height(14.dp))
        Button(onClick = { onCamara(ModoAnalisis.ENVASE) }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.CameraAlt, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Foto del remedio")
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
