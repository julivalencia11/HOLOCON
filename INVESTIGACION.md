# INVESTIGACION.md — Parte 1: Investigación dirigida

Holocrón Galáctico · Programación para Dispositivos Móviles · Universidad de Caldas

---

## Tema 1 — Arquitectura recomendada por Google

**1. Capas y responsabilidades.** Google recomienda separar la app en al menos dos capas. La **capa de UI** muestra los datos y recibe lo que hace el usuario; la forman los elementos de UI (en mi caso Composables) y los *state holders* (los ViewModels). La **capa de datos** contiene la lógica para obtener y guardar datos; se organiza en repositorios que a su vez usan fuentes de datos (aquí, Retrofit contra SWAPI). Hay una **capa de dominio** opcional para lógica de negocio compleja o reutilizada por varios ViewModels; el Holocrón no la necesita.

**2. Fuente única de verdad.** Cada tipo de dato tiene un solo dueño que puede modificarlo; los demás solo lo leen. Así no hay dos copias que se contradigan. En el Holocrón el `StarWarsRepository` es la única puerta a los datos de SWAPI, y el estado de cada pantalla tiene como único dueño a su ViewModel (`_uiState` es `private`).

**3. Mis clases en las capas.**

```
CAPA DE UI       HomeScreen, PersonajesScreen, DetalleScreen, PeliculasScreen
                 EstadosComunes (LoadingView, ErrorView, EmptyView), HolocronNavHost
                 PersonajesViewModel, DetalleViewModel, PeliculasViewModel  (+ *UiState)
                       │  suspend fun → Result<T>
CAPA DE DATOS    StarWarsRepository
                 StarWarsApiService + RetrofitClient   |   StarWarsMappers
                 DTOs (PersonajeDto, PlanetaDto, PeliculaDto, PageDto)
                 Modelos: Personaje, DetallePersonaje, Pelicula, ErrorHolocron
TRANSVERSAL      AppContainer (creado por HolocronApp)
```

Las dependencias solo van hacia abajo: ningún archivo de `data/` importa algo de `ui/`.

**Fuentes:**
- https://developer.android.com/topic/architecture
- https://developer.android.com/topic/architecture/data-layer

---

## Tema 2 — MVVM y Flujo de Datos Unidireccional

**1. Model, View y ViewModel en Compose.** El **Model** son los datos y cómo se obtienen: `StarWarsRepository`, los mappers y los modelos (`Personaje`, `Pelicula`...). La **View** son las funciones `@Composable`: no guardan datos de negocio, solo dibujan el estado que reciben y avisan de eventos (un clic en "Buscar" llama a `viewModel.buscar(texto)`). El **ViewModel** guarda el estado de la pantalla en un `StateFlow`, lanza las coroutines con `viewModelScope` y traduce cada evento en una llamada al Repository.

**2. Por qué `StateFlow` y no `MutableStateFlow`.** Exponer solo lectura garantiza el flujo unidireccional: el estado baja y los eventos suben. Si la View pudiera escribir `uiState.value`, dos lugares podrían cambiar el mismo estado y se perdería la fuente única de verdad: por ejemplo, la pantalla podría ponerse en `Success` con una lista vacía mientras el ViewModel cree que sigue cargando, o borrar la lista justo cuando llega la siguiente página. En mi código, `_uiState` es `private` y se expone `uiState = _uiState.asStateFlow()`.

**3. Por qué sobrevive a la rotación.** Al rotar, Android destruye y recrea la Activity y todos los Composables, así que lo que vive en `remember` se pierde. El ViewModel, en cambio, vive en un `ViewModelStore` asociado a la entrada de navegación, que no se destruye por un cambio de configuración. La nueva composición obtiene la **misma instancia** con `viewModel(...)` y vuelve a leer su `StateFlow`, con la lista o el detalle ya cargados.

**Fuentes:**
- https://developer.android.com/topic/architecture/ui-layer
- https://developer.android.com/topic/architecture

---

## Tema 3 — Patrón Repository, DTO y Mapper

**1. Qué resuelve el Repository.** Esconde de dónde vienen los datos. Los ViewModels solo conocen funciones como `obtenerPersonajes(pagina): Result<PaginaPersonajes>`; no saben que hay Retrofit, JSON ni URLs. Si mañana cambiamos SWAPI por otra API con distinto JSON, cambiarían los DTOs, el ApiService y los mappers, pero los ViewModels y las pantallas no se tocan, porque siguen recibiendo los mismos modelos de dominio.

**2. DTO vs. modelo de dominio.** El **DTO** copia el JSON tal cual llega, aunque esté "sucio": en `PersonajeDto`, `mass` es `String` porque SWAPI manda `"77"`, `"unknown"` o `"1,358"`. El **modelo de dominio** es lo que la app quiere usar: en `DetallePersonaje`, `masaKg` es `Double?`. Entonces `"77"` se vuelve `77.0`, `"1,358"` (Jabba) se vuelve `1358.0` quitando la coma, y `"unknown"` (Tarkin) se vuelve `null`. Esa conversión la hace `String.aDoubleONull()` en `StarWarsMappers.kt`.

**3. Dónde limpiar.** En la **capa de datos**, dentro del mapper. Si se limpiara en el Composable, cada pantalla que muestre la masa tendría que repetir la lógica, la UI quedaría acoplada al formato de SWAPI y sería difícil de probar. En el mapper es una función pura que pruebo con JUnit sin emulador (`StarWarsMappersTest`). La UI solo decide cómo **mostrar** un `null`: lo convierte en "Desconocido" en `ui/Formato.kt`.

**Fuentes:**
- https://developer.android.com/topic/architecture/data-layer

---

## Tema 4 — Modelado de estados de UI

**1. Por qué `sealed interface` y no varios `Boolean`.** Con `isLoading`, `hasError` y una lista por separado se pueden armar combinaciones sin sentido, y cada pantalla tiene que acordarse de revisarlas en el orden correcto. Con una `sealed interface` la pantalla está en **un solo** estado a la vez, cada estado lleva solo los datos que le corresponden (el mensaje va solo en `Error`) y el `when` del Composable es exhaustivo: si agrego un estado nuevo, el compilador me obliga a dibujarlo.

**2. Estados de la lista de personajes.**
- `Loading`: primera carga o nueva búsqueda.
- `Success` con `hayMas = true`: hay botón "Cargar más".
- `Success` con `cargandoMas = true`: spinner pequeño al final y la lista sigue visible.
- `Success` con `errorPaginacion != null`: falló "Cargar más", pero la lista se conserva.
- `Success` con `hayMas = false`: última página, sin botón.
- `Empty(consulta)`: la búsqueda no encontró nada (p. ej. `xyz`).
- `Error(mensaje)`: falló la primera carga o la búsqueda, con "Reintentar".

**3. Estado imposible.** Es una combinación de valores que no debería existir, como `isLoading = true` y `hasError = true` a la vez, o un error con una lista llena que no se sabe si mostrar. La `sealed interface` lo evita por construcción: `PersonajesUiState` no puede ser `Loading` y `Error` al mismo tiempo, porque es exactamente uno de sus subtipos.

**Fuentes:**
- https://developer.android.com/topic/architecture/ui-layer

---

## Tema 5 — Coroutines: concurrencia estructurada y peticiones en paralelo

**1. Concurrencia estructurada.** Toda coroutine vive dentro de un alcance (*scope*). El padre espera a sus hijas, si se cancela el padre se cancelan las hijas, y un error en una hija se propaga hacia arriba. `viewModelScope` ata las coroutines al ViewModel: al salir de la pantalla se cancelan solas. `coroutineScope { }` crea un sub-alcance dentro de `obtenerDetalle`: no termina hasta que el planeta y todas las películas responden, y si una falla cancela a las demás.

**2. `launch` vs. `async`.** `launch` es "haz esto" y no devuelve resultado; la uso en el ViewModel para cargar y actualizar el estado. `async` devuelve un `Deferred<T>` que se recoge con `await()`; la uso en el Repository para pedir planeta y películas al mismo tiempo y luego combinarlos.

**3. Estimación para Luke** (6 peticiones de ~300 ms):
- **En secuencia:** personaje → planeta → 4 películas, una tras otra: 6 × 300 = **~1 800 ms**.
- **En paralelo:** el personaje va primero, porque de él salen las URLs (300 ms). Después, planeta y 4 películas salen a la vez y tardan lo que la más lenta (~300 ms). Total: **~600 ms**.

**4. Relanzar `CancellationException`.** La cancelación es la forma normal en que una coroutine se detiene (al pulsar "Volver"). Si la atrapo como un error cualquiera, la coroutine sigue viva, hace trabajo inútil y además podría mostrar "Error" en una pantalla que ya se cerró. Por eso `safeCall` la relanza antes del `catch (e: Exception)`.

**Fuentes:**
- https://developer.android.com/kotlin/coroutines
- https://developer.android.com/kotlin/coroutines/coroutines-best-practices
- https://kotlinlang.org/docs/composing-suspending-functions.html

---

## Tema 6 — Manejo de errores en red

**1. `IOException` vs. `HttpException`.** Una `IOException` significa que la petición **no llegó** a tener respuesta: sin internet (`UnknownHostException`, porque no se puede resolver `swapi.dev`) o tiempo agotado (`SocketTimeoutException`). Una `HttpException` significa que el servidor **sí respondió**, pero con un código de error. Retrofit la lanza en funciones `suspend` cuando el código no es 2xx. Si pido `people/17/`, SWAPI responde **404**, así que ocurre una `HttpException`. Sin internet ocurre una `IOException`.

**2. Ventaja de `Result<T>`.** El error pasa a ser parte del tipo de retorno: el ViewModel está obligado a manejar el éxito y el fallo con `fold`, y no hay excepciones que escapen y cierren la app. Además, todo el `try/catch` vive en un solo lugar (`safeCall`) en vez de repetirse en cada ViewModel. En mi Repository, además, las excepciones técnicas se traducen a `ErrorHolocron`, así que la UI no necesita importar Retrofit.

**3. Mensajes para el usuario.**

| Caso | Mensaje |
|---|---|
| Sin internet | "Sin conexión. Revisa tu internet e inténtalo de nuevo." |
| Recurso no encontrado (404) | "No encontramos ese registro en el Holocrón." |
| Error del servidor (5xx) | "Los archivos del Holocrón no responden en este momento. Inténtalo más tarde." |

Están en `ui/MensajesError.kt` (`aMensajeUsuario()`).

**Fuentes:**
- https://square.github.io/retrofit/
- https://developer.android.com/topic/architecture/data-layer
- https://developer.android.com/kotlin/coroutines/coroutines-best-practices
