package com.inryukan.mibotiquin.ui.ajustes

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.inryukan.mibotiquin.MiBotiquinApp
import com.inryukan.mibotiquin.ui.AppViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AjustesRespaldoScreen(
    app: MiBotiquinApp,
    viewModel: AjustesViewModel = viewModel(factory = AppViewModelFactory(app))
) {
    val isPro by viewModel.isPro.collectAsStateWithLifecycle()
    var mensaje by remember { mutableStateOf<String?>(null) }

    val exportar = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/zip")
    ) { uri -> if (uri != null) viewModel.exportar(uri) { mensaje = it } }

    val importar = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) viewModel.importar(uri) { mensaje = it } }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(title = { Text("Ajustes y respaldo") })

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Respaldo completo", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Incluye la base de datos y todas las fotos de boletas en un archivo .zip")
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { exportar.launch("mibotiquin_respaldo.zip") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Exportar respaldo")
                    }
                    Button(
                        onClick = { importar.launch(arrayOf("application/zip", "application/octet-stream")) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Importar respaldo")
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("MiBotiquín Pro", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(checked = isPro, onCheckedChange = { viewModel.setPro(it) })
                        Spacer(Modifier.padding(4.dp))
                        Text(if (isPro) "Sin anuncios activado" else "Versión con anuncios")
                    }
                    Text("Compra única simulada: el estado se guarda en DataStore." +
                        " Esta demo usa únicamente IDs de prueba oficiales de AdMob.")
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Aviso legal", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Esta aplicación es una herramienta personal de organización de compras y recordatorios; " +
                            "no constituye consejo médico ni reemplaza la receta emitida por un profesional de la salud."
                    )
                }
            }

            mensaje?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
        }
    }
}
