package com.inryukan.mibotiquin.ui.caja

import android.view.WindowManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.inryukan.mibotiquin.MiBotiquinApp
import com.inryukan.mibotiquin.ui.AppViewModelFactory
import com.inryukan.mibotiquin.ui.components.CajaBarcodeDisplay
import com.inryukan.mibotiquin.ui.components.ZoomableBoletaImage
import com.inryukan.mibotiquin.util.findActivity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CajaModalScreen(
    app: MiBotiquinApp,
    medicamentoId: Long,
    onCerrar: () -> Unit,
    viewModel: CajaViewModel = viewModel(factory = AppViewModelFactory(app))
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val contexto = LocalContext.current
    val activity = remember(contexto) { runCatching { contexto.findActivity() }.getOrNull() }

    androidx.compose.runtime.LaunchedEffect(medicamentoId) {
        viewModel.cargar(medicamentoId)
    }

    DisposableEffect(activity) {
        val window = activity?.window
        val original = window?.attributes?.screenBrightness
        if (window != null) {
            val attributes = window.attributes
            attributes.screenBrightness = 1.0f
            window.attributes = attributes
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            if (window != null) {
                val attributes = window.attributes
                attributes.screenBrightness = original ?: -1f
                window.attributes = attributes
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TopAppBar(
            title = { Text("Modo caja") },
            navigationIcon = {
                IconButton(onClick = onCerrar) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Cerrar modo caja")
                }
            }
        )

        Text(
            text = state.nombreMedicamento,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 8.dp)
        )
        Text(state.dosis, style = MaterialTheme.typography.bodyMedium)

        if (state.codigoValor.isNotBlank()) {
            CajaBarcodeDisplay(
                codigoValor = state.codigoValor,
                formato = state.formato,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = state.codigoValor,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            )
        } else {
            Text(
                text = "Este medicamento no tiene código de barras registrado. Registra un retiro con su boleta para mostrarlo en caja.",
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = "Pellizca para ampliar la boleta · doble toque para restaurar",
            style = MaterialTheme.typography.labelLarge,
            color = Color.Gray
        )
        ZoomableBoletaImage(ruta = state.rutaImagen, modifier = Modifier.weight(1f))
    }
}
