package com.inryukan.mibotiquin.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.inryukan.mibotiquin.MiBotiquinApp
import com.inryukan.mibotiquin.ui.ajustes.AjustesRespaldoScreen
import com.inryukan.mibotiquin.ui.caja.CajaModalScreen
import com.inryukan.mibotiquin.ui.inicio.InicioScreen
import com.inryukan.mibotiquin.ui.receta.RecetaScreen

const val RUTA_INICIO = "inicio"
const val RUTA_RECETAS = "recetas"
const val RUTA_AJUSTES = "ajustes"
const val RUTA_CAJA = "caja/{medicamentoId}"
const val RUTA_EDITAR_RECETA = "receta/{recetaId}"

private data class Destino(val ruta: String, val etiqueta: String, val icono: androidx.compose.ui.graphics.vector.ImageVector)

@Composable
fun AppNavigation(app: MiBotiquinApp, startRoute: String = RUTA_INICIO) {
    val navController: NavHostController = rememberNavController()
    val entrada by navController.currentBackStackEntryAsState()
    val rutaActual = entrada?.destination?.route

    val destinos = listOf(
        Destino(RUTA_INICIO, "Inicio", Icons.Default.Home),
        Destino(RUTA_RECETAS, "Recetas", Icons.Default.Add),
        Destino(RUTA_AJUSTES, "Ajustes", Icons.Default.Settings)
    )
    val mostrarBarra = rutaActual in destinos.map { it.ruta }

    Scaffold(
        bottomBar = {
            if (mostrarBarra) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    destinos.forEach { destino ->
                        NavigationBarItem(
                            selected = rutaActual == destino.ruta,
                            onClick = {
                                navController.navigate(destino.ruta) {
                                    popUpTo(RUTA_INICIO) { inclusive = false }
                                    launchSingleTop = true
                                }
                            },
                            icon = { Icon(destino.icono, contentDescription = destino.etiqueta) },
                            label = { Text(destino.etiqueta) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startRoute,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(RUTA_INICIO) {
                InicioScreen(
                    app = app,
                    onRegistrar = { navController.navigate(RUTA_RECETAS) },
                    onCaja = { id -> navController.navigate("caja/$id") },
                    onEditar = { id -> navController.navigate("receta/$id") }
                )
            }
            composable(RUTA_RECETAS) {
                RecetaScreen(app = app, onVolver = { navController.popBackStack() })
            }
            composable(RUTA_EDITAR_RECETA) { entradaEdicion ->
                val id = entradaEdicion.arguments?.getString("recetaId")?.toLongOrNull() ?: 0L
                RecetaScreen(
                    app = app,
                    recetaIdEditar = id,
                    onVolver = { navController.popBackStack() }
                )
            }
            composable(RUTA_AJUSTES) {
                AjustesRespaldoScreen(app = app)
            }
            composable(RUTA_CAJA) { entradaCaja ->
                val id = entradaCaja.arguments?.getString("medicamentoId")?.toLongOrNull() ?: 0L
                CajaModalScreen(
                    app = app,
                    medicamentoId = id,
                    onCerrar = {
                        if (navController.previousBackStackEntry != null) {
                            navController.popBackStack()
                        } else {
                            navController.navigate(RUTA_INICIO) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    }
                )
            }
        }
    }
}
