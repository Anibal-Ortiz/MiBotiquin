package com.inryukan.mibotiquin.ui.inicio

import android.Manifest
import android.content.Intent
import android.os.Build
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
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.inryukan.mibotiquin.MiBotiquinApp
import com.inryukan.mibotiquin.ui.AppViewModelFactory
import com.inryukan.mibotiquin.ui.components.AdBannerBar
import com.inryukan.mibotiquin.util.Formato
import com.inryukan.mibotiquin.util.abrirAjustesAlarmasExactas
import com.inryukan.mibotiquin.util.puedeProgramarAlarmasExactas

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InicioScreen(
    app: MiBotiquinApp,
    onRegistrar: () -> Unit,
    onComparador: () -> Unit,
    onCaja: (Long) -> Unit,
    viewModel: InicioViewModel = viewModel(factory = AppViewModelFactory(app))
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val notificacionesLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    androidx.compose.runtime.DisposableEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificacionesLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        onDispose { }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("MiBotiquín CLP") },
            actions = {
                IconButton(onClick = onComparador) {
                    Icon(Icons.Default.Search, contentDescription = "Buscar bioequivalentes")
                }
            }
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            text = "Resumen del mes",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(12.dp))
                        ResumenFila("Gasto real", Formato.clp(state.gastoMesClp))
                        ResumenFila("Ahorro estimado", Formato.clp(state.ahorroEstimadoClp))
                        ResumenFila("Reembolsos pendientes", state.reembolsosPendientes.toString())
                    }
                }
            }

            if (!puedeProgramarAlarmasExactas(context)) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                text = "Para recibir avisos exactos de retiro, habilita el permiso de alarmas y recordatorios.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    context.startActivity(
                                        Intent().abrirAjustesAlarmasExactas(context).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                }
                            ) {
                                Text("Habilitar alarmas exactas")
                            }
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
                        "Tratamientos activos",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Button(onClick = onRegistrar) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.padding(4.dp))
                        Text("Registrar")
                    }
                }
            }

            if (state.tratamientos.isEmpty()) {
                item {
                    Text(
                        text = "Aún no hay tratamientos. Registra tu primer retiro para ver aquí los próximos cupos y ahorros.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            items(state.tratamientos, key = { it.medicamento.id }) { item ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(item.medicamento.nombreComercial, fontWeight = FontWeight.Bold)
                        Text(
                            "${item.medicamento.principioActivo} · ${item.medicamento.dosisPresentacion}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            item.urgencia,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text("Próximo retiro: ${com.inryukan.mibotiquin.util.Fechas.texto(item.proximoRetiro)}")
                        if (item.medicamento.requiereRecetaFisica) {
                            Text(
                                "Requiere receta física",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = { onCaja(item.medicamento.id) },
                            enabled = item.codigoValor != null
                        ) {
                            Icon(Icons.Default.QrCode, contentDescription = null)
                            Spacer(Modifier.padding(4.dp))
                            Text("Mostrar en Caja")
                        }
                    }
                }
            }
        }

        if (!state.isPro) {
            AdBannerBar()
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
        Text(valor, fontWeight = FontWeight.Bold)
    }
    Spacer(Modifier.height(6.dp))
}
