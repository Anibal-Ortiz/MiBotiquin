package com.inryukan.mibotiquin.ui.inicio

import android.Manifest
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.inryukan.mibotiquin.MiBotiquinApp
import com.inryukan.mibotiquin.ui.AppViewModelFactory
import com.inryukan.mibotiquin.ui.components.AdBannerBar
import com.inryukan.mibotiquin.ui.components.BotonCalmo
import com.inryukan.mibotiquin.ui.components.FondoCalmo
import com.inryukan.mibotiquin.ui.components.TarjetaReceta
import com.inryukan.mibotiquin.ui.components.TextoManuscrito
import com.inryukan.mibotiquin.ui.components.TarjetaSuave
import com.inryukan.mibotiquin.util.Fechas
import com.inryukan.mibotiquin.util.abrirAjustesAlarmasExactas
import com.inryukan.mibotiquin.util.puedeProgramarAlarmasExactas
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InicioScreen(
    app: MiBotiquinApp,
    onRegistrar: () -> Unit,
    onCaja: (Long) -> Unit,
    onEditar: (Long) -> Unit,
    viewModel: InicioViewModel = viewModel(factory = AppViewModelFactory(app))
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var recetaABorrar by remember { mutableStateOf<Long?>(null) }
    var fotoAmpliada by remember { mutableStateOf<Pair<String, Long>?>(null) }
    var retiroFoto by remember { mutableStateOf<Long?>(null) }

    val elegirFoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            retiroFoto?.let { id ->
                val archivo = File(context.filesDir, "boletas/receta_${id}_${System.currentTimeMillis()}.jpg")
                archivo.parentFile?.mkdirs()
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { entrada ->
                        FileOutputStream(archivo).use { salida -> entrada.copyTo(salida) }
                    }
                    viewModel.asignarFoto(id, archivo.absolutePath)
                }
            }
        }
    }

    fun abrirFoto(ruta: String?, retiroId: Long?) {
        if (ruta.isNullOrBlank()) {
            retiroFoto = retiroId
            elegirFoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        } else if (retiroId != null) {
            fotoAmpliada = ruta to retiroId
        }
    }
    val notificacionesLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    DisposableEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificacionesLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        onDispose { }
    }

    FondoCalmo {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = {
                    Text(
                        "MiBotiquín",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    TarjetaSuave {
                        Text(
                            "Tu botiquín, en calma",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(10.dp))
                        ResumenFila("Retiros registrados", state.totalRetiros.toString())
                        ResumenFila("Próximo retiro", state.proximoRetiro ?: "Sin retiros registrados")
                    }
                }

                if (!puedeProgramarAlarmasExactas(context)) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                contentColor = MaterialTheme.colorScheme.onErrorContainer
                            )
                        ) {
                            Column(Modifier.padding(18.dp)) {
                                Text(
                                    "Activa los recordatorios para no olvidar tus retiros.",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Spacer(Modifier.height(10.dp))
                                BotonCalmo(texto = "Habilitar alarmas", onClick = {
                                    context.startActivity(
                                        Intent().abrirAjustesAlarmasExactas(context)
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                })
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Recetas activas",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        BotonCalmo(texto = "Nueva receta", onClick = onRegistrar)
                    }
                }

                if (state.recetas.isEmpty()) {
                    item {
                        TarjetaSuave {
                            Text(
                                "Todavía no hay recetas. Registra una para ver aquí sus medicamentos y próximos cupos.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(12.dp))
                            BotonCalmo(texto = "Registrar mi primera receta", onClick = onRegistrar)
                        }
                    }
                }

                items(state.recetas, key = { it.receta.id }) { receta ->
                    var expandida by remember(receta.receta.id) { mutableStateOf(false) }
                    val conCodigo = receta.tratamientos.firstOrNull { it.codigoValor != null }
                    val conFoto = receta.tratamientos.firstOrNull {
                        it.ultimoRetiro?.rutaImagenBoleta?.isNotBlank() == true
                    }
                    val farmacia = receta.tratamientos.firstNotNullOfOrNull {
                        it.ultimoRetiro?.farmaciaNombre?.takeIf { nombre -> nombre.isNotBlank() }
                    }
                    val retiroFotoId = conFoto?.ultimoRetiro?.id
                        ?: conCodigo?.ultimoRetiro?.id
                        ?: receta.tratamientos.firstOrNull()?.ultimoRetiro?.id
                    val rutaFoto = conFoto?.ultimoRetiro?.rutaImagenBoleta

                    TarjetaReceta(
                        farmacia = farmacia,
                        cabecera = {
                            Column {
                                TextoManuscrito(
                                    texto = "Próximo retiro: ${receta.proximoRetiro ?: "—"}",
                                    tamaño = 21.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                TextoManuscrito(
                                    texto = "Receta del ${Fechas.texto(receta.receta.fechaEmisionMillis)}",
                                    tamaño = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                receta.receta.notas?.let { nota ->
                                    if (nota.isNotBlank()) {
                                        TextoManuscrito(
                                            texto = nota,
                                            tamaño = 15.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    ) {
                        if (!expandida) {
                            receta.tratamientos.forEach { tratamiento ->
                                TextoManuscrito(
                                    texto = "${tratamiento.medicamento.nombreComercial} · ${tratamiento.medicamento.dosisPresentacion}",
                                    tamaño = 22.sp
                                )
                                Spacer(Modifier.height(6.dp))
                            }
                        } else {
                            TextoManuscrito(
                                texto = "${receta.tratamientos.size} medicamento(s) · ${receta.urgencia}",
                                tamaño = 18.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            receta.tratamientos.forEach { tratamiento ->
                                Column(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(top = 10.dp)
                                ) {
                                    TextoManuscrito(
                                        texto = tratamiento.medicamento.nombreComercial,
                                        tamaño = 25.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    TextoManuscrito(
                                        texto = tratamiento.medicamento.dosisPresentacion,
                                        tamaño = 19.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    TextoManuscrito(
                                        texto = "${tratamiento.urgencia} · Próximo: ${Fechas.texto(tratamiento.proximoRetiro)}",
                                        tamaño = 18.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        AccionesReceta(
                            expandida = expandida,
                            codigo = conCodigo?.codigoValor,
                            rutaFoto = rutaFoto,
                            onToggleExpand = { expandida = !expandida },
                            onCodigo = { conCodigo?.let { onCaja(it.medicamento.id) } },
                            onEditar = { onEditar(receta.receta.id) },
                            onBorrar = { recetaABorrar = receta.receta.id },
                            onFoto = { abrirFoto(rutaFoto, retiroFotoId) }
                        )
                    }
                }
            }

            recetaABorrar?.let { id ->
                AlertDialog(
                    onDismissRequest = { recetaABorrar = null },
                    title = { Text("Eliminar receta") },
                    text = { Text("¿Eliminar la receta? Se borrarán también sus medicamentos, retiros y códigos asociados.") },
                    confirmButton = {
                        TextButton(onClick = {
                            viewModel.eliminarReceta(id)
                            recetaABorrar = null
                        }) { Text("Eliminar") }
                    },
                    dismissButton = {
                        TextButton(onClick = { recetaABorrar = null }) { Text("Cancelar") }
                    }
                )
            }

            fotoAmpliada?.let { (ruta, retiroId) ->
                AlertDialog(
                    onDismissRequest = { fotoAmpliada = null },
                    title = { Text("Foto de la boleta") },
                    confirmButton = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = {
                                viewModel.quitarFoto(retiroId)
                                fotoAmpliada = null
                            }) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Quitar foto",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                            TextButton(onClick = { fotoAmpliada = null }) { Text("Cerrar") }
                        }
                    },
                    text = {
                        val bitmap = remember(ruta) { BitmapFactory.decodeFile(ruta)?.asImageBitmap() }
                        if (bitmap != null) {
                            Image(
                                bitmap = bitmap,
                                contentDescription = "Foto de la boleta",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(320.dp),
                                contentScale = ContentScale.Fit
                            )
                        } else {
                            Text("No se pudo abrir la foto")
                        }
                    }
                )
            }

            if (!state.isPro) {
                AdBannerBar()
            }
        }
    }
}

/** Barcode, photo and edit/delete actions shown in both collapsed and expanded cards. */
@Composable
private fun AccionesReceta(
    expandida: Boolean,
    codigo: String?,
    rutaFoto: String?,
    onToggleExpand: () -> Unit,
    onCodigo: () -> Unit,
    onEditar: () -> Unit,
    onBorrar: () -> Unit,
    onFoto: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onFoto) {
                val bitmap = if (rutaFoto.isNullOrBlank()) null
                else remember(rutaFoto) { BitmapFactory.decodeFile(rutaFoto)?.asImageBitmap() }
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = "Ver foto de la boleta",
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(Icons.Default.AddAPhoto, contentDescription = "Agregar foto")
                }
            }
            IconButton(onClick = onCodigo, enabled = !codigo.isNullOrBlank()) {
                SimboloBarras()
            }
        }
        Spacer(Modifier.weight(1f))
        Row {
            IconButton(onClick = onEditar) {
                Icon(Icons.Default.Edit, contentDescription = "Editar receta")
            }
            IconButton(onClick = onBorrar) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Eliminar receta",
                    tint = MaterialTheme.colorScheme.error
                )
            }
            IconButton(onClick = onToggleExpand) {
                Icon(
                    if (expandida) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expandida) "Contraer receta" else "Expandir receta"
                )
            }
        }
    }
}

/** Small barcode glyph; tapping it opens the receta barcode at full size in Caja. */
@Composable
private fun SimboloBarras() {
    Row(
        modifier = Modifier.semantics { contentDescription = "Mostrar código de barras" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        listOf(2, 1, 3, 1, 2, 1, 3, 1).forEach { ancho ->
            Box(
                Modifier
                    .width(ancho.dp)
                    .height(18.dp)
                    .background(MaterialTheme.colorScheme.primary)
            )
        }
    }
}

@Composable
private fun ResumenFila(etiqueta: String, valor: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(etiqueta, style = MaterialTheme.typography.bodyMedium)
        Text(valor, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
    Spacer(Modifier.height(6.dp))
}
