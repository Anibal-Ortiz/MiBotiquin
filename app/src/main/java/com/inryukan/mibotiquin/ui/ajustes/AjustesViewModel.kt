package com.inryukan.mibotiquin.ui.ajustes

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inryukan.mibotiquin.data.backup.BackupManager
import com.inryukan.mibotiquin.data.preferences.UserPreferencesDataStore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AjustesViewModel(
    private val preferences: UserPreferencesDataStore,
    private val backupManager: BackupManager
) : ViewModel() {

    val isPro: StateFlow<Boolean> = preferences.isPro.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        false
    )

    fun setPro(activo: Boolean) {
        viewModelScope.launch { preferences.setIsPro(activo) }
    }

    fun exportar(destino: Uri, onResultado: (String) -> Unit) {
        viewModelScope.launch {
            val mensaje = runCatching { backupManager.exportar(destino) }
                .fold(
                    onSuccess = { "Respaldo exportado correctamente" },
                    onFailure = { "Error al exportar: ${it.message.orEmpty()}" }
                )
            onResultado(mensaje)
        }
    }

    fun importar(origen: Uri, onResultado: (String) -> Unit) {
        viewModelScope.launch {
            val mensaje = runCatching { backupManager.importar(origen) }
                .fold(
                    onSuccess = { "Respaldo importado correctamente" },
                    onFailure = { "Error al importar: ${it.message.orEmpty()}" }
                )
            onResultado(mensaje)
        }
    }
}
