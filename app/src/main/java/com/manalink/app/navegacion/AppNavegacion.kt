
package com.manalink.app.navegacion

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.manalink.app.PantallaLogin
import com.manalink.app.pantallas.PantallaColeccion
import com.manalink.app.pantallas.PantallaDetalle
import com.manalink.app.pantallas.PantallaLista
import com.manalink.app.modelos.Carta
import com.manalink.app.pantallas.login.PantallaRecuperarPassword
import com.manalink.app.pantallas.login.PantallaRegistro
import com.manalink.app.repositorios.AuthRepository
import com.manalink.app.repositorios.ColeccionRepositorio

@Composable
fun AppNavegacion(
    cartas: List<Carta>,
    coleccionRepositorio: ColeccionRepositorio
) {

    val navController = rememberNavController()

    val authRepository = remember {
        AuthRepository()
    }

    var sesionActiva by remember {
        mutableStateOf(authRepository.obtenerUsuarioActual() != null)
    }

    var irAColeccionDespuesLogin by remember {
        mutableStateOf(false)
    }

    var cartasColeccion by remember {
        mutableStateOf(coleccionRepositorio.obtenerCartas())
    }


    NavHost(
        navController = navController,
        startDestination = Rutas.LISTA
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
                },
                onIrColeccion = {
                    navController.navigate(Rutas.COLECCION)
                },
                onCerrarSesion = {
                    authRepository.cerrarSesion()

                    navController.navigate(Rutas.LISTA) {
                        popUpTo(Rutas.LISTA) {
                            inclusive = true
                        }
                    }
                },
                onIniciarSesion = {
                    irAColeccionDespuesLogin = true
                    navController.navigate(Rutas.LOGIN)
                },
                sesionActiva = sesionActiva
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
                    onAnadirColeccion =  if (sesionActiva) {
                        { cartaAnadida, cantidad ->
                            coleccionRepositorio.anadirCarta(cartaAnadida, cantidad)

                            cartasColeccion = coleccionRepositorio.obtenerCartas()
                        }
                    } else {
                        //No aparece el boton de añadir a la coleccion si no estas logueado
                        null
                    }
                )
            } else {
                Text(text = "Carta no encontrada")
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
                navController.navigate(Rutas.LISTA) {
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
                    .firstOrNull { it.id == id }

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

                            cartasColeccion = coleccionRepositorio.obtenerCartas()
                        },
                        onEliminarCarta = {
                            coleccionRepositorio.eliminarCarta(entrada.id)

                            cartasColeccion = coleccionRepositorio.obtenerCartas()

                            navController.popBackStack()
                        }
                    )
                } else {
                    Text(text = "Carta no encontrada en la colección")
                }

            } else {
                navController.navigate(Rutas.LISTA) {
                    popUpTo(Rutas.LISTA) {
                        inclusive = false
                    }
                    launchSingleTop = true
                }
            }
        }
    }
}
