package com.inryukan.mibotiquin.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.inryukan.mibotiquin.MiBotiquinApp
import com.inryukan.mibotiquin.ui.ajustes.AjustesViewModel
import com.inryukan.mibotiquin.ui.caja.CajaViewModel
import com.inryukan.mibotiquin.ui.comparador.ComparadorHistorialViewModel
import com.inryukan.mibotiquin.ui.inicio.InicioViewModel
import com.inryukan.mibotiquin.ui.registrar.RegistrarRetiroViewModel

@Suppress("UNCHECKED_CAST")
class AppViewModelFactory(private val app: MiBotiquinApp) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(InicioViewModel::class.java) ->
            InicioViewModel(app.repository, app.preferences) as T
        modelClass.isAssignableFrom(RegistrarRetiroViewModel::class.java) ->
            RegistrarRetiroViewModel(app.repository, app.boletaAnalyzer, app.alarmScheduler) as T
        modelClass.isAssignableFrom(ComparadorHistorialViewModel::class.java) ->
            ComparadorHistorialViewModel(app.repository, app.seedRepository) as T
        modelClass.isAssignableFrom(CajaViewModel::class.java) ->
            CajaViewModel(app.repository) as T
        modelClass.isAssignableFrom(AjustesViewModel::class.java) ->
            AjustesViewModel(app.preferences, app.backupManager) as T
        else -> throw IllegalArgumentException("ViewModel no soportado: ${modelClass.name}")
    }
}
