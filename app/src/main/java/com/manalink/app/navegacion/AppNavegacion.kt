
package com.manalink.app.navegacion

import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.DrawerValue
import com.manalink.app.PantallaLogin
import com.manalink.app.modelos.Carta
import com.manalink.app.pantallas.PantallaColeccion
import com.manalink.app.pantallas.PantallaDetalle
import com.manalink.app.pantallas.PantallaLista
import com.manalink.app.pantallas.login.PantallaRecuperarPassword
import com.manalink.app.pantallas.login.PantallaRegistro
import com.manalink.app.repositorios.AuthRepository
import com.manalink.app.repositorios.ColeccionRepositorio
import kotlinx.coroutines.launch

@Composable
fun AppNavegacion(
    cartas: List<Carta>,
    coleccionRepositorio: ColeccionRepositorio
) {

    val navController = rememberNavController()
    val authRepository = remember { AuthRepository() }

    var sesionActiva by remember {
        mutableStateOf(authRepository.obtenerUsuarioActual() != null)
    }

    var irAColeccionDespuesLogin by remember {
        mutableStateOf(false)
    }

    var cartasColeccion by remember {
        mutableStateOf(coleccionRepositorio.obtenerCartas())
    }

    val drawerState = rememberDrawerState(
        initialValue = DrawerValue.Closed
    )

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = backStackEntry?.destination?.route ?: Rutas.LISTA

    val esPantallaLogin = rutaActual == Rutas.LOGIN ||
            rutaActual == Rutas.REGISTRO ||
            rutaActual == Rutas.RECUPERAR_PASSWORD

    val esNivelSuperior = rutaActual == Rutas.LISTA ||
            rutaActual == Rutas.COLECCION

    val seccionActual = when (rutaActual) {
        Rutas.COLECCION, Rutas.DETALLE_COLECCION -> Rutas.COLECCION
        else -> Rutas.LISTA
    }

    val emailUsuario = authRepository.obtenerUsuarioActual()?.email ?: ""

    // Escuchamos los cambios de autenticación de Firebase.
    DisposableEffect(authRepository) {

        val listener = authRepository.escucharEstadoSesion { activa ->
            sesionActiva = activa
        }

        onDispose {
            authRepository.dejarDeEscucharSesion(listener)
        }
    }

    // Acción común para cerrar sesión.
    val cerrarSesion = {

        scope.launch {
            drawerState.close()

            authRepository.cerrarSesion()

            navController.navigate(Rutas.LOGIN) {
                popUpTo(navController.graph.id) {
                    inclusive = true
                }
                launchSingleTop = true
            }
        }
    }

    val contenidoPrincipal: @Composable () -> Unit = {

        Scaffold(

            topBar = {
                if (!esPantallaLogin) {
                    BarraSuperior(
                        titulo = when (rutaActual) {
                            Rutas.LISTA -> "Mana Link"
                            Rutas.COLECCION -> "Mi colección"
                            Rutas.DETALLE -> "Detalle de carta"
                            Rutas.DETALLE_COLECCION -> "Carta de mi colección"
                            else -> "Mana Link"
                        },
                        esNivelSuperior = esNivelSuperior,
                        sesionActiva = sesionActiva,
                        onAbrirMenu = {
                            if (sesionActiva) {
                                scope.launch {
                                    drawerState.open()
                                }
                            } else {
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        "Inicia sesión para acceder al menú de navegación"
                                    )
                                }
                            }
                        },
                        onVolver = {
                            navController.navigateUp()
                        },
                        onIrInicio = {
                            navController.navigate(Rutas.LISTA) {
                                popUpTo(Rutas.LISTA) {
                                    inclusive = false
                                }
                                launchSingleTop = true
                            }
                        },
                        onIniciarSesion = {
                            irAColeccionDespuesLogin = false
                            navController.navigate(Rutas.LOGIN)
                        },
                        onAcercaDe = {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    "Mana Link: tu colección de Magic"
                                )
                            }
                        },
                        onAyuda = {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    "Selecciona una carta para consultar sus detalles"
                                )
                            }
                        }
                    )
                }
            },

            bottomBar = {

                if (sesionActiva &&
                    (rutaActual == Rutas.LISTA || rutaActual == Rutas.COLECCION)
                ) {

                    BarraInferior(
                        seccionActual = seccionActual,
                        onIrInicio = {
                            navController.navigate(Rutas.LISTA) {
                                popUpTo(Rutas.COLECCION) {
                                    inclusive = true
                                }
                                launchSingleTop = true
                            }
                        },
                        onIrColeccion = {
                            navController.navigate(Rutas.COLECCION) {
                                popUpTo(Rutas.LISTA) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            },

            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState)
            }

        ) { paddingValues ->

            NavHost(
                navController = navController,
                startDestination = Rutas.LISTA,
                modifier = Modifier.padding(paddingValues)
            ) {

                composable(Rutas.LOGIN) {

                    PantallaLogin(
                        onLoginCorrecto = {

                            if (irAColeccionDespuesLogin) {

                                irAColeccionDespuesLogin = false

                                navController.navigate(Rutas.COLECCION) {
                                    popUpTo(Rutas.LOGIN) {
                                        inclusive = true
                                    }
                                }

                            } else {

                                navController.navigate(Rutas.LISTA) {
                                    popUpTo(Rutas.LOGIN) {
                                        inclusive = true
                                    }
                                }
                            }
                        },
                        onIrRegistro = {
                            navController.navigate(Rutas.REGISTRO)
                        },
                        onIrRecuperarPassword = {
                            navController.navigate(Rutas.RECUPERAR_PASSWORD)
                        }
                    )
                }

                composable(Rutas.REGISTRO) {

                    PantallaRegistro(
                        onRegistroCorrecto = {
                            navController.navigate(Rutas.LISTA) {
                                popUpTo(Rutas.LOGIN) {
                                    inclusive = true
                                }
                            }
                        }
                    )
                }

                composable(Rutas.RECUPERAR_PASSWORD) {

                    PantallaRecuperarPassword(
                        onVolverLogin = {
                            navController.popBackStack()
                        }
                    )
                }

                composable(Rutas.LISTA) {

                    PantallaLista(
                        cartas = cartas,
                        onCartaSeleccionada = { carta ->
                            navController.navigate(
                                Rutas.detalle(carta.nombre)
                            )
                        }
                    )
                }

                composable(
                    route = Rutas.DETALLE,
                    arguments = listOf(
                        navArgument("nombre") {
                            type = NavType.StringType
                        }
                    )
                ) { backStackEntry ->

                    val nombre = backStackEntry.arguments?.getString("nombre")

                    val carta = cartas.firstOrNull {
                        it.nombre == nombre
                    }

                    if (carta != null) {

                        PantallaDetalle(
                            carta = carta,
                            onVolver = {
                                navController.popBackStack()
                            },
                            onAnadirColeccion = if (sesionActiva) {
                                { cartaAnadida, cantidad ->

                                    coleccionRepositorio.anadirCarta(
                                        cartaAnadida,
                                        cantidad
                                    )

                                    cartasColeccion =
                                        coleccionRepositorio.obtenerCartas()
                                }
                            } else {
                                null
                            }
                        )

                    } else {
                        androidx.compose.material3.Text(
                            text = "Carta no encontrada"
                        )
                    }
                }

                composable(Rutas.COLECCION) {

                    if (sesionActiva) {

                        PantallaColeccion(
                            cartas = cartasColeccion,
                            onCartaSeleccionada = { entrada ->

                                navController.navigate(
                                    Rutas.detalleColeccion(entrada.id)
                                )
                            }
                        )

                    } else {

                        navController.navigate(Rutas.LOGIN) {
                            popUpTo(Rutas.LISTA) {
                                inclusive = false
                            }
                            launchSingleTop = true
                        }
                    }
                }

                composable(
                    route = Rutas.DETALLE_COLECCION,
                    arguments = listOf(
                        navArgument("id") {
                            type = NavType.IntType
                        }
                    )
                ) { backStackEntry ->

                    if (sesionActiva) {

                        val id = backStackEntry.arguments?.getInt("id")

                        val entrada = coleccionRepositorio.obtenerCartas()
                            .firstOrNull {
                                it.id == id
                            }

                        if (entrada != null) {

                            PantallaDetalle(
                                carta = entrada.carta,
                                cantidad = entrada.cantidad,
                                onVolver = {
                                    navController.popBackStack()
                                },
                                onEditarCantidad = { nuevaCantidad ->

                                    coleccionRepositorio.actualizarCarta(
                                        entrada.id,
                                        entrada.carta,
                                        nuevaCantidad
                                    )

                                    cartasColeccion =
                                        coleccionRepositorio.obtenerCartas()
                                },
                                onEliminarCarta = {

                                    coleccionRepositorio.eliminarCarta(
                                        entrada.id
                                    )

                                    cartasColeccion =
                                        coleccionRepositorio.obtenerCartas()

                                    navController.popBackStack()
                                }
                            )

                        } else {

                            androidx.compose.material3.Text(
                                text = "Carta no encontrada en la colección"
                            )
                        }

                    } else {

                        navController.navigate(Rutas.LOGIN) {
                            popUpTo(Rutas.LISTA) {
                                inclusive = false
                            }
                            launchSingleTop = true
                        }
                    }
                }
            }
        }
    }

    if (sesionActiva) {

        MenuLateral(
            drawerState = drawerState,
            seccionActual = rutaActual,
            emailUsuario = emailUsuario,
            onIrInicio = {
                scope.launch {
                    drawerState.close()
                    navController.navigate(Rutas.LISTA) {
                        launchSingleTop = true
                    }
                }
            },
            onIrColeccion = {
                scope.launch {
                    drawerState.close()
                    navController.navigate(Rutas.COLECCION) {
                        launchSingleTop = true
                    }
                }
            },
            onCerrarSesion = {
                cerrarSesion()
            },
            contenido = contenidoPrincipal
        )

    } else {

        contenidoPrincipal()
    }
}
