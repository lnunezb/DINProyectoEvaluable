package org.example.dinproyectoevaluable

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyShortcut
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.MenuBar
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import kotlinx.coroutines.launch
import modelo.Contacto
import modelo.GestorContactos
import navegacion.Destino
import navegacion.Navegador
import ui.*

fun main() = application {
    val gestor = remember { GestorContactos() }
    val navegador = remember { Navegador() }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var contactoAEliminar by remember { mutableStateOf<Contacto?>(null) }

    // Estado para controlar el modo oscuro
    var temaOscuro by remember { mutableStateOf(false) }

    Window(
        onCloseRequest = ::exitApplication,
        title = "Gestor de contactos"
    ) {
        MenuBar {
            Menu("Archivo", mnemonic = 'A') {
                Item(
                    text = "Nuevo contacto",
                    shortcut = KeyShortcut(Key.N, ctrl = true),
                    onClick = { navegador.navega(Destino.Edicion(null)) }
                )
                Separator()
                Item(
                    text = "Cerrar ventana",
                    shortcut = KeyShortcut(Key.W, ctrl = true),
                    onClick = ::exitApplication
                )
            }
            Menu("Navegación", mnemonic = 'N') {
                Item(
                    text = "Volver",
                    enabled = navegador.puedeVolver,
                    shortcut = KeyShortcut(Key.Escape),
                    onClick = { navegador.vuelve() }
                )
                Item(
                    text = "Lista de contactos",
                    shortcut = KeyShortcut(Key.L, ctrl = true),
                    onClick = { navegador.vuelveAlInicio() }
                )
            }
        }

        // Aplicamos el esquema de color según el estado
        val colorScheme = if (temaOscuro) darkColorScheme() else lightColorScheme()

        MaterialTheme(colorScheme = colorScheme) {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (temaOscuro) "Modo oscuro" else "Modo claro",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = temaOscuro,
                            onCheckedChange = { temaOscuro = it }
                        )
                    }
                }
            ) { padding ->
                Box(modifier = Modifier.padding(padding)) {
                    when (val destino = navegador.actual) {
                        is Destino.Lista -> PantallaLista(
                            gestor = gestor,
                            navegador = navegador,
                            onPedirEliminar = { contactoAEliminar = it }
                        )
                        is Destino.Detalle -> PantallaDetalle(
                            idContacto = destino.idContacto,
                            gestor = gestor,
                            navegador = navegador,
                            onPedirEliminar = { contactoAEliminar = it }
                        )
                        is Destino.Edicion -> PantallaEdicion(
                            idContacto = destino.idContacto,
                            gestor = gestor,
                            navegador = navegador,
                            onGuardado = { mensaje ->
                                scope.launch { snackbarHostState.showSnackbar(mensaje) }
                            }
                        )
                    }

                    contactoAEliminar?.let { contacto ->
                        DialogoEliminar(
                            contacto = contacto,
                            onConfirmar = {
                                gestor.elimina(contacto.id)
                                contactoAEliminar = null
                                navegador.vuelveAlInicio()
                                scope.launch {
                                    snackbarHostState.showSnackbar("Se ha eliminado a ${contacto.nombre}")
                                }
                            },
                            onCancelar = { contactoAEliminar = null }
                        )
                    }
                }
            }
        }
    }
}