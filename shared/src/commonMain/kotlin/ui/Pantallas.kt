package ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import modelo.*
import navegacion.Destino
import navegacion.Navegador
import kotlin.math.abs

@Composable
fun PantallaLista(
    gestor: GestorContactos,
    navegador: Navegador,
    onPedirEliminar: (Contacto) -> Unit
) {
    var soloPreferidos by remember { mutableStateOf(false) }

    val visibles = if (soloPreferidos) {
        gestor.visibles.filter { it.preferido }
    } else {
        gestor.visibles
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = gestor.filtro,
                onValueChange = { gestor.cambiaFiltro(it) },
                label = { Text("Buscar por nombre, correo o teléfono") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(onClick = { navegador.navega(Destino.Edicion(null)) }) {
                Text("Nuevo contacto")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${visibles.size} de ${gestor.contactos.size} contactos",
                style = MaterialTheme.typography.labelLarge
            )
            FilterChip(
                selected = soloPreferidos,
                onClick = { soloPreferidos = !soloPreferidos },
                label = { Text("Solo preferidos") },
                leadingIcon = if (soloPreferidos) {
                    { Text("★") }
                } else null
            )
        }

        if (visibles.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No hay ningún contacto que coincida con la búsqueda.")
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(visibles, key = { it.id }) { contacto ->
                    val seleccionado = contacto.id == gestor.seleccionadoId
                    FilaContacto(
                        contacto = contacto,
                        seleccionado = seleccionado,
                        onSelect = { gestor.selecciona(contacto.id) },
                        onTogglePreferido = { gestor.cambiaPreferido(contacto.id) },
                        onAbrir = {
                            gestor.selecciona(contacto.id)
                            navegador.navega(Destino.Detalle(contacto.id))
                        },
                        onEditar = {
                            gestor.selecciona(contacto.id)
                            navegador.navega(Destino.Edicion(contacto.id))
                        },
                        onEliminar = { onPedirEliminar(contacto) }
                    )
                }
            }
        }
    }
}

@Composable
fun FilaContacto(
    contacto: Contacto,
    seleccionado: Boolean,
    onSelect: () -> Unit,
    onTogglePreferido: () -> Unit,
    onAbrir: () -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    var menuAbierto by remember { mutableStateOf(false) }
    val fondo = if (seleccionado) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface
    val borde = if (seleccionado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(fondo)
            .border(1.dp, borde, RoundedCornerShape(8.dp))
            .clickable { onSelect() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AvatarContacto(nombre = contacto.nombre, tamano = 42.dp)
        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(contacto.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("${contacto.email} · ${contacto.telefono}", style = MaterialTheme.typography.bodyMedium)
        }

        TextButton(onClick = onTogglePreferido) {
            Text(if (contacto.preferido) "★" else "☆", style = MaterialTheme.typography.titleLarge)
        }

        Box {
            TextButton(onClick = { menuAbierto = true }) {
                Text("⋮", style = MaterialTheme.typography.titleLarge)
            }
            DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                DropdownMenuItem(
                    text = { Text("Abrir") },
                    onClick = { menuAbierto = false; onAbrir() }
                )
                DropdownMenuItem(
                    text = { Text("Editar") },
                    onClick = { menuAbierto = false; onEditar() }
                )
                HorizontalDivider()
                DropdownMenuItem(
                    text = { Text("Eliminar", color = MaterialTheme.colorScheme.error) },
                    onClick = { menuAbierto = false; onEliminar() }
                )
            }
        }
    }
}

@Composable
fun PantallaDetalle(
    idContacto: Long,
    gestor: GestorContactos,
    navegador: Navegador,
    onPedirEliminar: (Contacto) -> Unit
) {
    val contacto = gestor.busca(idContacto)

    Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (contacto == null) {
            Text("Este contacto ya no existe.", style = MaterialTheme.typography.titleMedium)
            Button(onClick = { navegador.vuelve() }) {
                Text("Volver")
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AvatarContacto(nombre = contacto.nombre, tamano = 64.dp)
                Text(contacto.nombre, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            }

            CampoDetalle("Correo electrónico", contacto.email)
            CampoDetalle("Teléfono", contacto.telefono)
            CampoDetalle("Preferido", if (contacto.preferido) "Sí" else "No")

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { navegador.vuelve() }) {
                    Text("Volver")
                }
                Button(onClick = { navegador.navega(Destino.Edicion(contacto.id)) }) {
                    Text("Editar")
                }
                Button(
                    onClick = { onPedirEliminar(contacto) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Eliminar")
                }
            }
        }
    }
}

@Composable
fun AvatarContacto(
    nombre: String,
    tamano: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val iniciales = nombre
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .take(2)
        .map { it.first().uppercaseChar() }
        .joinToString("")
        .ifEmpty { "?" }

    val paleta = listOf(
        Color(0xFF5C6BC0), // Índigo
        Color(0xFF26A69A), // Verde azulado
        Color(0xFFEF5350), // Rojo suave
        Color(0xFFAB47BC), // Púrpura
        Color(0xFFFFA726), // Naranja
        Color(0xFF42A5F5)  // Azul
    )
    val colorFondo = paleta[abs(nombre.hashCode()) % paleta.size]

    Box(
        modifier = modifier
            .size(tamano)
            .clip(CircleShape)
            .background(colorFondo),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = iniciales,
            color = Color.White,
            style = if (tamano >= 56.dp) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun CampoDetalle(etiqueta: String, valor: String) {
    Column {
        Text(etiqueta, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Text(valor, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
fun PantallaEdicion(
    idContacto: Long?,
    gestor: GestorContactos,
    navegador: Navegador,
    onGuardado: (String) -> Unit
) {
    val existente = idContacto?.let { gestor.busca(it) }
    val esEdicion = existente != null

    var datos by remember(idContacto) {
        mutableStateOf(
            if (existente != null) DatosContacto(existente.nombre, existente.email, existente.telefono)
            else DatosContacto()
        )
    }
    var intentoGuardar by remember { mutableStateOf(false) }

    val errores = ValidadorContacto.errores(datos)

    Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = if (esEdicion) "Editar contacto" else "Nuevo contacto",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        CampoFormulario(
            etiqueta = "Nombre",
            valor = datos.nombre,
            onValorChange = { if (it.length <= 80) datos = datos.copy(nombre = it) },
            error = if (datos.nombre.isNotEmpty() || intentoGuardar) errores[CampoContacto.NOMBRE] else null
        )

        CampoFormulario(
            etiqueta = "Correo electrónico",
            valor = datos.email,
            onValorChange = { if (it.length <= 80) datos = datos.copy(email = it) },
            error = if (datos.email.isNotEmpty() || intentoGuardar) errores[CampoContacto.EMAIL] else null
        )

        CampoFormulario(
            etiqueta = "Teléfono",
            valor = datos.telefono,
            onValorChange = { if (it.length <= 80) datos = datos.copy(telefono = it) },
            error = if (datos.telefono.isNotEmpty() || intentoGuardar) errores[CampoContacto.TELEFONO] else null
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { navegador.vuelve() }) {
                Text("Cancelar")
            }
            Button(onClick = {
                intentoGuardar = true
                if (errores.isEmpty()) {
                    if (esEdicion && existente != null) {
                        gestor.modifica(existente.id, datos)
                        gestor.selecciona(existente.id)
                        navegador.sustituye(Destino.Detalle(existente.id))
                        onGuardado("Cambios guardados")
                    } else {
                        val nuevo = gestor.agrega(datos)
                        if (nuevo != null) {
                            gestor.selecciona(nuevo.id)
                            navegador.sustituye(Destino.Detalle(nuevo.id))
                            onGuardado("Contacto añadido")
                        }
                    }
                }
            }) {
                Text("Guardar")
            }
        }
    }
}

@Composable
private fun CampoFormulario(
    etiqueta: String,
    valor: String,
    onValorChange: (String) -> Unit,
    error: String?
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValorChange,
        label = { Text(etiqueta) },
        isError = error != null,
        supportingText = { if (error != null) Text(error) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun DialogoEliminar(
    contacto: Contacto,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("¿Eliminar el contacto?") },
        text = { Text("Se eliminará ${contacto.nombre}. Esta acción no se puede deshacer.") },
        confirmButton = {
            TextButton(onClick = onConfirmar) {
                Text("Eliminar", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) {
                Text("Cancelar")
            }
        }
    )
}