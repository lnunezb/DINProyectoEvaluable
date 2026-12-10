package navegacion

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

sealed interface Destino {
    data object Lista : Destino
    data class Detalle(val idContacto: Long) : Destino
    data class Edicion(val idContacto: Long?) : Destino
}

class Navegador {
    private var pila by mutableStateOf<List<Destino>>(listOf(Destino.Lista))

    val actual: Destino
        get() = pila.last()

    val puedeVolver: Boolean
        get() = pila.size > 1

    fun navega(destino: Destino) {
        if (actual != destino) {
            pila = pila + destino
        }
    }

    fun vuelve(): Boolean {
        if (!puedeVolver) return false
        pila = pila.dropLast(1)
        return true
    }

    fun sustituye(destino: Destino) {
        pila = if (pila.size == 1) {
            pila + destino
        } else {
            pila.dropLast(1) + destino
        }
    }

    fun vuelveAlInicio() {
        pila = listOf(Destino.Lista)
    }
}