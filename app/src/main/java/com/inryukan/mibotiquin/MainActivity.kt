package com.inryukan.mibotiquin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.inryukan.mibotiquin.ui.navigation.AppNavigation
import com.inryukan.mibotiquin.ui.theme.MiBotiquinTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val medicamentoIdDesdeNotificacion = intent.getLongExtra("caja_medicamento_id", -1L)
        val rutaInicial = if (medicamentoIdDesdeNotificacion > 0) {
            "caja/$medicamentoIdDesdeNotificacion"
        } else {
            "inicio"
        }

        val app = application as MiBotiquinApp
        setContent {
            MiBotiquinTheme {
                AppNavigation(app = app, startRoute = rutaInicial)
            }
        }
    }
}
