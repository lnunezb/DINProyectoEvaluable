# Gestor de Contactos - Compose Multiplatform (Desktop)

Aplicación de escritorio desarrollada con **Kotlin**, **Compose Multiplatform** y **Material 3** para la gestión completa de una agenda de contactos (búsqueda en tiempo real, consulta de ficha, alta, edición, marcado de favoritos y eliminación con confirmación).

## Qué se ha hecho

Se ha implementado una aplicación de escritorio estructurada en cuatro capas funcionales:
1. **Validación (`comun.validacion`):** Sistema reutilizable basado en `ResultadoValidacion` (`Valido` / `Invalido`) y `ValidadorDatos`, encargado de verificar longitud, formato y caracteres permitidos en nombre, correo electrónico y teléfono español (con prefijo `+34` opcional), además de recoger errores múltiples mediante la función genérica `recogeErrores`.
2. **Modelo y Lógica (`modelo`):** Definición de `Contacto`, `DatosContacto` (con normalización automática de espacios, minúsculas y separadores telefónicos antes de persistir) y el contenedor de estado `GestorContactos`, inicializado con 5 contactos de ejemplo.
3. **Navegación (`navegacion`):** Sistema de navegación basado en una pila de estados inmutable (`Navegador`) sobre una `sealed interface Destino` (`Lista`, `Detalle`, `Edicion`).
4. **Interfaz de Usuario (`ui` y `main.kt`):**
    - Ventana de escritorio con `MenuBar` nativa y atajos de teclado (`Ctrl+N`, `Ctrl+W`, `Esc`, `Ctrl+L`).
    - Estructura basada en `Scaffold` con `SnackbarHost` para notificaciones no intrusivas.
    - Listado eficiente con `LazyColumn`, selección resaltada, alternancia de favoritos (`★`/`☆`) y menú contextual (`DropdownMenu`).
    - Formularios con validación reactiva y `AlertDialog` de confirmación antes de eliminar contactos.

## Cómo se ha hecho y por qué de esta forma

- **Separación estricta entre lógica e interfaz:** Ninguna clase de los paquetes `modelo` o `comun.validacion` depende de composables de UI. Todo el estado de la agenda reside en `GestorContactos` mediante `mutableStateOf` con `private set`, garantizando que cualquier mutación pase por métodos controlados que validan y normalizan los datos.
- **Propiedades calculadas frente a estados duplicados:** La lista `visibles` en `GestorContactos` y `puedeVolver` en `Navegador` se implementan como propiedades calculadas (`get()`). Esto evita inconsistencias visuales y reduce la complejidad del estado.
- **State Hoisting y composables sin estado:** Componentes como `FilaContacto`, `CampoFormulario` y `DialogoEliminar` reciben su estado por parámetros y notifican eventos mediante lambdas, facilitando su reutilización y mantenimiento.
- **Navegación por pila inmutable:** Gestionar la navegación mediante `List<Destino>` permite operaciones limpias como `sustituye(Destino.Detalle(id))` tras guardar un contacto, evitando que el usuario regrese al formulario al pulsar "Volver".
- **Validación progresiva (UX):** En los formularios se combina la comprobación de contenido no vacío con la bandera `intentoGuardar` para no mostrar errores en rojo antes de que el usuario interactúe con los campos.

## Dificultades encontradas y soluciones

- **Configuración de dependencias y módulos en Kotlin Multiplatform:** Al partir de una plantilla multiplataforma con módulos separados (`shared` y `desktopApp`), fue necesario declarar explícitamente las librerías `compose.foundation` y `compose.material3` tanto en `commonMain` como en `desktopApp/build.gradle.kts`, así como alinear la tarea de ejecución hacia `:desktopApp:run` para lanzar la ventana JVM correctamente.
- **Gestión de listas inmutables en Compose:** Para asegurar que Compose detectara cada inserción, borrado o cambio de favorito y recompusiera únicamente las filas afectadas, se trabajó con listas inmutables reasignadas (`contactos + nuevo`, `contactos.map { ... }`) y claves únicas (`key = { it.id }`) en `LazyColumn`.