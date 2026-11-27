package com.inryukan.mibotiquin.ui.inicio

import android.Manifest
import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.QrCode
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.inryukan.mibotiquin.MiBotiquinApp
import com.inryukan.mibotiquin.ui.AppViewModelFactory
import com.inryukan.mibotiquin.ui.components.AdBannerBar
import com.inryukan.mibotiquin.ui.components.BotonCalmo
import com.inryukan.mibotiquin.ui.components.FondoCalmo
import com.inryukan.mibotiquin.ui.components.TarjetaReceta
import com.inryukan.mibotiquin.ui.components.TarjetaSuave
import com.inryukan.mibotiquin.util.Fechas
import com.inryukan.mibotiquin.util.abrirAjustesAlarmasExactas
import com.inryukan.mibotiquin.util.puedeProgramarAlarmasExactas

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
                        "MiBotiquín CLP",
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
                    TarjetaReceta(
                        cabecera = {
                            Column {
                                Text(
                                    "Receta del ${Fechas.texto(receta.receta.fechaEmisionMillis)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                receta.receta.notas?.let { nota ->
                                    if (nota.isNotBlank()) {
                                        Text(nota, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    ) {
                        Text(
                            "${receta.tratamientos.size} medicamento(s) · ${receta.urgencia}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )

                        receta.tratamientos.forEach { tratamiento ->
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp)
                            ) {
                                Text(tratamiento.medicamento.nombreComercial, fontWeight = FontWeight.SemiBold)
                                Text(
                                    tratamiento.medicamento.dosisPresentacion,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    "${tratamiento.urgencia} · Próximo: ${Fechas.texto(tratamiento.proximoRetiro)}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Spacer(Modifier.height(8.dp))
                                BotonCalmo(
                                    texto = "Mostrar en Caja",
                                    onClick = { onCaja(tratamiento.medicamento.id) },
                                    enabled = tratamiento.codigoValor != null
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            BotonCalmo(texto = "Editar receta", onClick = { onEditar(receta.receta.id) })
                            IconButton(onClick = { recetaABorrar = receta.receta.id }) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Eliminar receta",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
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

            if (!state.isPro) {
                AdBannerBar()
            }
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
