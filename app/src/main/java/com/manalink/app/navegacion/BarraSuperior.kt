
package com.manalink.app.navegacion

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraSuperior(
    titulo: String,
    esNivelSuperior: Boolean,
    sesionActiva: Boolean,
    onAbrirMenu: () -> Unit,
    onVolver: () -> Unit,
    onIrInicio: () -> Unit,
    onIniciarSesion: () -> Unit,
    onAcercaDe: () -> Unit,
    onAyuda: () -> Unit
) {
    var menuAbierto by remember {
        mutableStateOf(false)
    }

    var menuCuentaAbierto by remember {
        mutableStateOf(false)
    }

    TopAppBar(
        title = {
            Text(text = titulo)
        },
        navigationIcon = {
            IconButton(
                onClick = {
                    if (esNivelSuperior) {
                        onAbrirMenu()
                    } else {
                        onVolver()
                    }
                }
            ) {
                Icon(
                    imageVector = if (esNivelSuperior) {
                        Icons.Default.Menu
                    } else {
                        Icons.AutoMirrored.Filled.ArrowBack
                    },
                    contentDescription = if (esNivelSuperior) {
                        "Abrir menú"
                    } else {
                        "Volver"
                    }
                )
            }
        },
        actions = {
            if (!sesionActiva) {
                Box {
                    IconButton(
                        onClick = {
                            menuCuentaAbierto = true
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "Cuenta"
                        )
                    }

                    DropdownMenu(
                        expanded = menuCuentaAbierto,
                        onDismissRequest = {
                            menuCuentaAbierto = false
                        }
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text("Iniciar sesión")
                            },
                            onClick = {
                                menuCuentaAbierto = false
                                onIniciarSesion()
                            }
                        )
                    }
                }
            }

            IconButton(
                onClick = onIrInicio
            ) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Ir al inicio"
                )
            }

            Box {
                IconButton(
                    onClick = {
                        menuAbierto = true
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Más opciones"
                    )
                }

                DropdownMenu(
                    expanded = menuAbierto,
                    onDismissRequest = {
                        menuAbierto = false
                    }
                ) {
                    DropdownMenuItem(
                        text = {
                            Text("Acerca de Mana Link")
                        },
                        onClick = {
                            menuAbierto = false
                            onAcercaDe()
                        }
                    )

                    DropdownMenuItem(
                        text = {
                            Text("Ayuda")
                        },
                        onClick = {
                            menuAbierto = false
                            onAyuda()
                        }
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
            actionIconContentColor = MaterialTheme.colorScheme.onSurface
        )
    )
}
