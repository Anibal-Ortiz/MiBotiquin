package com.inryukan.mibotiquin.ui.registrar

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import com.inryukan.mibotiquin.MiBotiquinApp
import com.inryukan.mibotiquin.ui.AppViewModelFactory
import com.inryukan.mibotiquin.domain.ModoAnalisis
import com.inryukan.mibotiquin.ui.components.CampoTexto
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrarRetiroScreen(
    app: MiBotiquinApp,
    onVolver: () -> Unit,
    viewModel: RegistrarRetiroViewModel = viewModel(factory = AppViewModelFactory(app))
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }
    var modoFoto by remember { mutableStateOf(ModoAnalisis.BOLETA) }
    val uriFoto = remember { mutableStateOf<Uri?>(null) }

    val tomarFoto = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { exito ->
        if (exito) uriFoto.value?.let { viewModel.analizar(it, modoFoto) }
    }
    val permisoCamara = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) uriFoto.value?.let { tomarFoto.launch(it) }
    }
    val elegirFoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.analizar(uri)
    }

    fun abrirCamara(modo: ModoAnalisis) {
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

    LaunchedEffect(Unit) {
        viewModel.guardado.collect { onVolver() }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Registrar retiro") },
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
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = it }
            ) {
                OutlinedTextField(
                    value = state.nombre,
                    onValueChange = { viewModel.actualizar(Campo.NOMBRE, it) },
                    label = { Text("Medicamento (selecciona o escribe uno nuevo)") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable, enabled = true).fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    state.medicamentos.forEach { medicamento ->
                        DropdownMenuItem(
                            text = { Text(medicamento.nombreComercial) },
                            onClick = {
                                viewModel.seleccionarMedicamento(medicamento.id)
                                expanded = false
                            }
                        )
                    }
                }
            }

            CampoTexto("Principio activo", state.principio, onCambio = { viewModel.actualizar(Campo.PRINCIPIO, it) })
            CampoTexto("Dosis / presentación", state.dosis, onCambio = { viewModel.actualizar(Campo.DOSIS, it) })

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CampoTexto(
                    "Ciclo (días)", state.cicloDias,
                    { viewModel.actualizar(Campo.CICLO, it) },
                    modifier = Modifier.weight(1f),
                    tipo = KeyboardType.Number
                )
                CampoTexto(
                    "Día corte (1-31)", state.diaCorte,
                    { viewModel.actualizar(Campo.DIA_CORTE, it) },
                    modifier = Modifier.weight(1f),
                    tipo = KeyboardType.Number
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CampoTexto(
                    "Cobertura %", state.cobertura,
                    { viewModel.actualizar(Campo.COBERTURA, it) },
                    modifier = Modifier.weight(1f),
                    tipo = KeyboardType.Number
                )
                CampoTexto(
                    "Tope mensual CLP", state.tope,
                    { viewModel.actualizar(Campo.TOPE, it) },
                    modifier = Modifier.weight(1f),
                    tipo = KeyboardType.Number
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = state.esBioequivalente,
                    onCheckedChange = { viewModel.cambiarBool("bio", it) }
                )
                Text("Bioequivalente")
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = state.requiereReceta,
                    onCheckedChange = { viewModel.cambiarBool("receta", it) }
                )
                Text("Requiere receta física")
            }

            Text("Boleta", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { abrirCamara(ModoAnalisis.BOLETA) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null)
                    Spacer(Modifier.padding(4.dp))
                    Text("Tomar foto")
                }
                Button(
                    onClick = {
                        elegirFoto.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                    Spacer(Modifier.padding(4.dp))
                    Text("Subir boleta")
                }
            }

            Button(
                onClick = { abrirCamara(ModoAnalisis.ENVASE) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = null)
                Spacer(Modifier.padding(4.dp))
                Text("Foto del envase (extraer medicamento)")
            }

            if (state.procesando) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.height(20.dp))
                    Spacer(Modifier.padding(8.dp))
                    Text("Analizando imagen con OCR y lectura de códigos…")
                }
            }

            state.analisis?.let { analisis ->
                analisis.medicamentoSugerido?.let { sugerencia ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            Text(
                                "Medicamento detectado (revisa antes de usar)",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Spacer(Modifier.padding(4.dp))
                            FilterChip(
                                selected = state.nombre == sugerencia.nombreComercial,
                                onClick = { viewModel.aplicarSugerencia() },
                                label = {
                                    Text(
                                        listOfNotNull(
                                            sugerencia.nombreComercial.ifBlank { null },
                                            sugerencia.principioActivo.ifBlank { null },
                                            sugerencia.dosisPresentacion.ifBlank { null }
                                        ).joinToString(" · ")
                                    )
                                }
                            )
                            Text(
                                "Evidencia: ${sugerencia.evidencia}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
                if (analisis.codigos.isNotEmpty()) {
                    Text("Códigos detectados (toca para usar uno)", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(analisis.codigos) { codigo ->
                            FilterChip(
                                selected = state.codigoValor == codigo.valor,
                                onClick = { viewModel.usarCodigo(codigo.valor, codigo.formato) },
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
                                selected = state.fecha == fecha.replace('-', '/'),
                                onClick = { viewModel.usarFecha(fecha) },
                                label = { Text(fecha) }
                            )
                        }
                    }
                }
                if (analisis.montos.isNotEmpty()) {
                    Text("Montos detectados (CLP)", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(analisis.montos) { monto ->
                            FilterChip(
                                selected = state.precioNormal == monto.replace("$", "").trim(),
                                onClick = { viewModel.usarMonto(monto) },
                                label = { Text(monto) }
                            )
                        }
                    }
                }
            }

            CampoTexto("Fecha de retiro (dd/MM/aaaa)", state.fecha, { viewModel.actualizar(Campo.FECHA, it) })
            CampoTexto("Farmacia", state.farmacia, onCambio = { viewModel.actualizar(Campo.FARMACIA, it) })
            CampoTexto(
                "Precio normal CLP", state.precioNormal,
                { viewModel.actualizar(Campo.PRECIO, it) },
                tipo = KeyboardType.Number
            )
            CampoTexto(
                "Copago pagado CLP", state.copago,
                { viewModel.actualizar(Campo.COPAGO, it) },
                tipo = KeyboardType.Number
            )
            CampoTexto("Código de barras", state.codigoValor, onCambio = { viewModel.actualizar(Campo.CODIGO, it) })

            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(
                    checked = state.pendienteReembolso,
                    onCheckedChange = { viewModel.cambiarBool("reembolso", it) }
                )
                Spacer(Modifier.padding(4.dp))
                Text("Pendiente de reembolso en seguro")
            }

            state.error?.let { Text("Error: $it", color = MaterialTheme.colorScheme.error) }

            Button(
                onClick = { viewModel.guardar() },
                enabled = !state.guardando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.guardando) CircularProgressIndicator(modifier = Modifier.height(20.dp))
                Spacer(Modifier.padding(4.dp))
                Text("Guardar retiro y programar recordatorios")
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
