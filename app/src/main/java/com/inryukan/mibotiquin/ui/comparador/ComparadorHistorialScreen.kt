package com.inryukan.mibotiquin.ui.comparador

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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.inryukan.mibotiquin.ui.components.AdBannerBar
import com.inryukan.mibotiquin.util.Fechas
import com.inryukan.mibotiquin.util.Formato

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComparadorHistorialScreen(
    app: MiBotiquinApp,
    viewModel: ComparadorHistorialViewModel = viewModel(factory = AppViewModelFactory(app))
) {
    val bioequivalentes by viewModel.bioequivalentes.collectAsStateWithLifecycle()
    val historial by viewModel.historial.collectAsStateWithLifecycle()
    val isPro by app.preferences.isPro.collectAsStateWithLifecycle(initialValue = false)
    var pestaña by remember { mutableIntStateOf(0) }
    var mensaje by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.mensaje.collect { mensaje = it }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(title = { Text("Comparador e historial") })

        PrimaryTabRow(selectedTabIndex = pestaña) {
            Tab(
                selected = pestaña == 0,
                onClick = { pestaña = 0 },
                text = { Text("Bioequivalentes") }
            )
            Tab(
                selected = pestaña == 1,
                onClick = { pestaña = 1 },
                text = { Text("Historial de boletas") }
            )
        }

        mensaje?.let {
            Text(
                text = it,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (pestaña == 0) {
            var consulta by remember { mutableStateOf("") }
            OutlinedTextField(
                value = consulta,
                onValueChange = {
                    consulta = it
                    viewModel.buscar(it)
                },
                label = { Text("Buscar por principio activo o marca") },
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(bioequivalentes) { item ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(item.marcaComercial, fontWeight = FontWeight.Bold)
                            Text("${item.principioActivo} · ${item.presentacion}")
                            Text(
                                text = if (item.bioequivalente) "Bioequivalente" else "Marca original",
                                color = if (item.bioequivalente) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.secondary
                            )
                            Text("Precio referencial Ley Cenabast: ${Formato.clp(item.precioReferencialCenabast)}")
                            Spacer(Modifier.height(8.dp))
                            Button(onClick = { viewModel.crearTratamiento(item) }) {
                                Text("Agregar tratamiento")
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(historial) { retiro ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Retiro ${Fechas.texto(retiro.fechaRetiroMillis)}", fontWeight = FontWeight.Bold)
                            Text(retiro.farmaciaNombre ?: "Farmacia no registrada")
                            retiro.codigoBarrasValor?.let { Text("Código: $it") }
                            Text("Próximo retiro: ${Fechas.texto(retiro.proximoRetiroMillis)}")
                        }
                    }
                }
            }
        }

        if (!isPro) {
            AdBannerBar()
        }
    }
}
