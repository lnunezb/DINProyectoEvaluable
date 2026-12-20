package modelo

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import comun.validacion.ValidadorDatos

data class Contacto(
    val id: Long,
    val nombre: String,
    val email: String,
    val telefono: String,
    val preferido: Boolean = false
) {
    fun coincideCon(filtro: String): Boolean {
        if (filtro.isBlank()) return true
        val texto = filtro.trim()
        return nombre.contains(texto, ignoreCase = true) ||
                email.contains(texto, ignoreCase = true) ||
                telefono.contains(texto, ignoreCase = true)
    }
}

data class DatosContacto(
    val nombre: String = "",
    val email: String = "",
    val telefono: String = ""
) {
    fun normalizado(): DatosContacto = DatosContacto(
        nombre = nombre.trim(),
        email = email.trim().lowercase(),
        telefono = telefono.replace(Regex("[\\s.-]"), "")
    )
}

enum class CampoContacto { NOMBRE, EMAIL, TELEFONO }

object ValidadorContacto {
    fun errores(datos: DatosContacto): Map<CampoContacto, String> {
        val campos = mapOf(
            CampoContacto.NOMBRE to datos.nombre,
            CampoContacto.EMAIL to datos.email,
            CampoContacto.TELEFONO to datos.telefono
        )
        return ValidadorDatos.recogeErrores(campos) { campo, valor ->
            when (campo) {
                CampoContacto.NOMBRE -> ValidadorDatos.validaNombre(valor)
                CampoContacto.EMAIL -> ValidadorDatos.validaEmail(valor)
                CampoContacto.TELEFONO -> ValidadorDatos.validaTelefono(valor)
            }
        }
    }
}

class GestorContactos(iniciales: List<Contacto> = contactosDeEjemplo()) {
    var contactos by mutableStateOf(iniciales)
        private set

    var filtro by mutableStateOf("")
        private set

    var soloPreferidos by mutableStateOf(false)
        private set

    var seleccionadoId by mutableStateOf<Long?>(null)
        private set

    val visibles: List<Contacto>
        get() = contactos
            .filter { it.coincideCon(filtro) && (!soloPreferidos || it.preferido) }
            .sortedWith(compareByDescending<Contacto> { it.preferido }.thenBy { it.nombre.lowercase() })

    fun busca(id: Long): Contacto? = contactos.find { it.id == id }

    fun agrega(datos: DatosContacto): Contacto? {
        if (ValidadorContacto.errores(datos).isNotEmpty()) return null
        val limpio = datos.normalizado()
        val nuevoId = (contactos.maxOfOrNull { it.id } ?: 0L) + 1L
        val nuevo = Contacto(nuevoId, limpio.nombre, limpio.email, limpio.telefono, false)
        contactos = contactos + nuevo
        return nuevo
    }

    fun modifica(id: Long, datos: DatosContacto): Boolean {
        if (ValidadorContacto.errores(datos).isNotEmpty()) return false
        busca(id) ?: return false
        val limpio = datos.normalizado()
        contactos = contactos.map {
            if (it.id == id) it.copy(
                nombre = limpio.nombre,
                email = limpio.email,
                telefono = limpio.telefono
            ) else it
        }
        return true
    }

    fun elimina(id: Long): Boolean {
        val existia = contactos.any { it.id == id }
        if (existia) {
            contactos = contactos.filterNot { it.id == id }
            if (seleccionadoId == id) seleccionadoId = null
        }
        return existia
    }

    fun cambiaPreferido(id: Long) {
        contactos = contactos.map {
            if (it.id == id) it.copy(preferido = !it.preferido) else it
        }
    }

    fun selecciona(id: Long?) {
        seleccionadoId = if (id != null && contactos.any { it.id == id }) id else null
    }

    fun cambiaFiltro(texto: String) {
        filtro = texto.take(60)
    }

    fun cambiaSoloPreferidos(activo: Boolean) {
        soloPreferidos = activo
    }
}

fun contactosDeEjemplo() = listOf(
    Contacto(1, "Aina Ferrer Mascaró", "aina.ferrer@example.com", "600000001", true),
    Contacto(2, "Biel Pons Riera", "biel.pons@example.com", "600000002", false),
    Contacto(3, "Margalida Vich Oliver", "margalida.vich@example.com", "971000003", false),
    Contacto(4, "Toni Bennàssar Coll", "toni.bennassar@example.com", "600000004", false),
    Contacto(5, "Xisca Garau Serra", "xisca.garau@example.com", "600000005", true)
)