package comun.validacion

sealed interface ResultadoValidacion {
    data object Valido : ResultadoValidacion
    data class Invalido(val mensaje: String) : ResultadoValidacion
}

object ValidadorDatos {
    private val REGEX_NOMBRE = Regex("^[\\p{L}](?:[\\p{L} '\\-]*[\\p{L}])?$")
    private val REGEX_EMAIL = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val REGEX_TELEFONO = Regex("^(\\+34)?[6789]\\d{8}$")

    fun validaNombre(nombre: String): ResultadoValidacion {
        val limpio = nombre.trim()
        return when {
            limpio.isEmpty() -> ResultadoValidacion.Invalido("El nombre es obligatorio")
            limpio.length < 2 -> ResultadoValidacion.Invalido("El nombre debe tener como mínimo 2 caracteres")
            limpio.length > 60 -> ResultadoValidacion.Invalido("El nombre no puede superar los 60 caracteres")
            !REGEX_NOMBRE.matches(limpio) -> ResultadoValidacion.Invalido("El nombre solo puede contener letras, espacios, guiones y apóstrofos")
            else -> ResultadoValidacion.Valido
        }
    }

    fun validaEmail(email: String): ResultadoValidacion {
        val limpio = email.trim()
        return when {
            limpio.isEmpty() -> ResultadoValidacion.Invalido("El correo electrónico es obligatorio")
            limpio.length > 254 -> ResultadoValidacion.Invalido("El correo electrónico es demasiado largo")
            !REGEX_EMAIL.matches(limpio) -> ResultadoValidacion.Invalido("El correo debe tener el formato nombre@dominio.es")
            else -> ResultadoValidacion.Valido
        }
    }

    fun validaTelefono(telefono: String): ResultadoValidacion {
        val limpio = telefono.replace(Regex("[\\s.-]"), "")
        return when {
            limpio.isEmpty() -> ResultadoValidacion.Invalido("El teléfono es obligatorio")
            !REGEX_TELEFONO.matches(limpio) -> ResultadoValidacion.Invalido("Teléfono no válido: 9 cifras que empiecen por 6, 7, 8 o 9")
            else -> ResultadoValidacion.Valido
        }
    }

    fun <K, V> recogeErrores(
        campos: Map<K, V>,
        valida: (K, V) -> ResultadoValidacion
    ): Map<K, String> {
        val errores = mutableMapOf<K, String>()
        for ((clave, valor) in campos) {
            val resultado = valida(clave, valor)
            if (resultado is ResultadoValidacion.Invalido) {
                errores[clave] = resultado.mensaje
            }
        }
        return errores
    }
}