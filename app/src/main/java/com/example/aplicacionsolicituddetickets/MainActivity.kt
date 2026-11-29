package com.example.aplicacionsolicituddetickets

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.aplicacionsolicituddetickets.ui.theme.AplicacionSolicitudDeTicketsTheme
import kotlinx.coroutines.launch

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally

object Rutas {
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val DETALLE = "detalle/{ticketId}"
    fun detalle(id: Int) = "detalle/$id"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AplicacionSolicitudDeTicketsTheme {
                AppPrincipal()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppPrincipal() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val usuario = authViewModel.usuarioActual
    // Si ya había sesión guardada, abre directo en Inicio (se calcula una sola vez)
    val destinoInicial = remember { if (authViewModel.usuarioActual != null) Pantalla.Inicio.ruta else Rutas.LOGIN }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val pantallas = listOf(
        Pantalla.Inicio,
        Pantalla.NuevoTicket,
        Pantalla.MisTickets
    )
    val entrada by navController.currentBackStackEntryAsState()
    val rutaActual = entrada?.destination?.route
    val mostrarBarras = rutaActual != null && rutaActual != Rutas.LOGIN && rutaActual != Rutas.REGISTRO

    val irA: (String) -> Unit = { ruta ->
        navController.navigate(ruta) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val cerrarSesion: () -> Unit = {
        authViewModel.cerrarSesion()
        navController.navigate(Rutas.LOGIN) {
            popUpTo(navController.graph.id) { inclusive = true }
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = mostrarBarras,
        drawerContent = {
            ModalDrawerSheet {
                Text(
                    text = "Hola, ${usuario?.nombre ?: ""}",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(16.dp)
                )
                HorizontalDivider()
                pantallas.forEach { p ->
                    NavigationDrawerItem(
                        label = { Text(p.titulo) },
                        icon = { Icon(p.icono, contentDescription = p.titulo) },
                        selected = rutaActual == p.ruta,
                        onClick = {
                            scope.launch { drawerState.close() }
                            irA(p.ruta)
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }
                HorizontalDivider()
                NavigationDrawerItem(
                    label = { Text("Cerrar sesión") },
                    icon = {
                        Icon(
                            Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Cerrar sesión"
                        )
                    },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        cerrarSesion()
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                if (mostrarBarras) {
                    TopAppBar(
                        title = { Text("Tickets de mantención") },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            titleContentColor = MaterialTheme.colorScheme.onPrimary,
                            navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                            actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, contentDescription = "Menú")
                            }
                        },
                        actions = {
                            IconButton(onClick = cerrarSesion) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ExitToApp,
                                    contentDescription = "Cerrar sesión"
                                )
                            }
                        }
                    )
                }
            },
            bottomBar = {
                if (mostrarBarras) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.primary) {
                        pantallas.forEach { p ->
                            NavigationBarItem(
                                selected = rutaActual == p.ruta,
                                onClick = { irA(p.ruta) },
                                icon = { Icon(p.icono, contentDescription = p.titulo) },
                                label = { Text(p.titulo) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onSecondary,
                                    selectedTextColor = MaterialTheme.colorScheme.secondary,
                                    indicatorColor = MaterialTheme.colorScheme.secondary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    unselectedTextColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }
            }
        ) { padding ->
            NavHost(
                navController = navController,
                startDestination = destinoInicial,
                modifier = Modifier.padding(padding),
                enterTransition = { fadeIn(tween(300)) + slideInHorizontally(tween(300)) { it / 8 } },
                exitTransition = { fadeOut(tween(300)) },
                popEnterTransition = { fadeIn(tween(300)) },
                popExitTransition = { fadeOut(tween(300)) + slideOutHorizontally(tween(300)) { it / 8 } }
            ) {
                composable(Rutas.LOGIN) {
                    PantallaLogin(
                        authViewModel = authViewModel,
                        onSesionIniciada = {
                            navController.navigate(Pantalla.Inicio.ruta) {
                                popUpTo(Rutas.LOGIN) { inclusive = true }
                            }
                        },
                        onIrARegistro = { navController.navigate(Rutas.REGISTRO) }
                    )
                }
                composable(Rutas.REGISTRO) {
                    PantallaRegistro(
                        authViewModel = authViewModel,
                        onRegistrado = { navController.popBackStack() },
                        onIrALogin = { navController.popBackStack() }
                    )
                }
                composable(Pantalla.Inicio.ruta) {
                    val u = authViewModel.usuarioActual
                    if (u != null) {
                        PantallaInicio(
                            usuario = u,
                            onNuevoTicket = { irA(Pantalla.NuevoTicket.ruta) },
                            onVerTicket = { navController.navigate(Rutas.detalle(it)) },
                            onVerTodos = { irA(Pantalla.MisTickets.ruta) }
                        )
                    }
                }
                composable(Pantalla.NuevoTicket.ruta) {
                    val u = authViewModel.usuarioActual
                    if (u != null) {
                        PantallaNuevoTicket(
                            usuario = u,
                            onCreado = { irA(Pantalla.MisTickets.ruta) }
                        )
                    }
                }
                composable(Pantalla.MisTickets.ruta) {
                    val u = authViewModel.usuarioActual
                    if (u != null) {
                        PantallaMisTickets(
                            usuario = u,
                            onVerTicket = { navController.navigate(Rutas.detalle(it)) }
                        )
                    }
                }
                composable(
                    route = Rutas.DETALLE,
                    arguments = listOf(navArgument("ticketId") { type = NavType.IntType })
                ) { entrada ->
                    val u = authViewModel.usuarioActual
                    val id = entrada.arguments?.getInt("ticketId") ?: 0
                    if (u != null) {
                        PantallaDetalleTicket(
                            ticketId = id,
                            usuario = u,
                            onVolver = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PantallaTemporal(nombre: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(nombre)
    }
}