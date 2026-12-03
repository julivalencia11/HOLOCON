# SUSTENTACION.md — Respuestas a las preguntas de la sección 12

Las rutas son relativas a `app/src/main/java/com/juliana/holocron/`.

---

## 1. Camino completo de un toque en "Cargar más"

1. **`PersonajesScreen.kt` → `PieDeLista` (línea 162):** el botón "Cargar más" llama a `onCargarMas`, que en la línea 76 es `viewModel::cargarMas`. La pantalla solo reporta el evento.
2. **`PersonajesViewModel.cargarMas()` (línea 62):** revisa que el estado sea `Success`, que `hayMas` sea `true` y que no haya otra carga en curso (`cargandoMas`). Emite el mismo estado con `cargandoMas = true` (aparece el spinner pequeño) y lanza una coroutine con `viewModelScope.launch` (línea 73).
3. **`pedirPagina(consulta, siguiente)` (línea 145):** si no hay búsqueda activa, llama a `repository.obtenerPersonajes(pagina)`.
4. **`StarWarsRepository.obtenerPersonajes()` (`data/repository`, línea 47):** dentro de `safeCall` llama a `api.getPersonajes(pagina)`.
5. **`StarWarsApiService.getPersonajes()` (`data/remote`, línea 18):** Retrofit hace la petición `GET https://swapi.dev/api/people/?page=N` usando la instancia de `RetrofitClient`.
6. **De regreso:** Gson convierte el JSON en `PageDto<PersonajeDto>`. El mapper `toPaginaPersonajes()` (`data/mapper/StarWarsMappers.kt`, línea 44) lo convierte en `PaginaPersonajes`, saca el id de cada `url` y calcula `hayMas = next != null`. `safeCall` lo envuelve en `Result.success`.
7. **ViewModel (línea 85):** en `onSuccess` avanza `paginaActual`, concatena los personajes nuevos a la lista actual (sin repetir ids) y emite un nuevo `Success`. Si falla (línea 94), conserva la lista y llena `errorPaginacion`.
8. **Pantalla:** `collectAsStateWithLifecycle()` (`PersonajesScreen.kt`, línea 54) recibe el nuevo estado y el `LazyColumn` se redibuja con los 10 personajes extra.

**Clases por las que pasa:** `PersonajesScreen` → `PersonajesViewModel` → `StarWarsRepository` → `StarWarsApiService` (Retrofit) → SWAPI → `PageDto`/`PersonajeDto` → `StarWarsMappers` → `PaginaPersonajes` → `PersonajesUiState.Success` → `PersonajesScreen`.

---

## 2. ¿Dónde se convierte `"unknown"` en "Desconocido"? ¿Por qué en dos lugares?

- **Mapper → `null`:** en `data/mapper/StarWarsMappers.kt`, `aDoubleONull()` (línea 18), `aIntONull()` (línea 22) y `limpioONull()` (línea 28) convierten `"unknown"`, `"n/a"` o texto vacío en `null`. Se usan en `toDetalle()` (líneas 57–61) y en `toPersonaje()` (línea 41).
- **UI → texto:** en `ui/Formato.kt`, `oDesconocido()`, `comoAltura()` y `comoMasa()` (líneas 12–17) convierten ese `null` en la palabra "Desconocido". Se usan en `DetalleScreen.kt` (líneas 72–76) y en la fila de la lista (`PersonajesScreen.kt`, línea 140).

**Por qué en dos lugares:** son dos responsabilidades distintas.
- La capa de datos decide **qué es el dato**: "no se sabe", es decir, `null`. Así el modelo es tipado (`Double?` en vez de un `String` sucio) y sirve para cualquier pantalla o idioma.
- La capa de UI decide **cómo se muestra**: "Desconocido" en español, "Unknown" si mañana se traduce la app, o un guion.

Si el mapper devolviera directamente "Desconocido", la capa de datos dependería de un texto de pantalla y `masaKg` no podría ser un número. Además, cada capa se prueba por separado: `StarWarsMappersTest` prueba el mapper y `FormatoTest` prueba el formato.

---

## 3. Si te piden cambiar SWAPI por el espejo, ¿cuántas líneas cambias y en qué archivo?

**Una sola línea:** `BASE_URL` en `data/remote/RetrofitClient.kt` (línea 14).

```kotlin
private const val BASE_URL = "https://swapi.py4e.com/api/"
```

Funciona sin tocar nada más porque los ids se extraen de las URLs con `idDesdeUrl()` (solo toma el número final) y las peticiones de planeta y películas se hacen con `@Path` relativo a la `BASE_URL`, nunca con la URL completa que trae el JSON. Habría que mencionarlo en el `README.md`, y la lista de películas mostraría 7 en vez de 6, porque el espejo incluye una película más.

---

## 4. ¿Qué pasa con las peticiones en paralelo del detalle si el usuario pulsa "Volver" mientras cargan?

Se **cancelan todas automáticamente** gracias a la concurrencia estructurada:

1. Al pulsar "Volver", la entrada `detalle/{id}` sale de la pila de navegación y su `DetalleViewModel` se destruye (`onCleared`).
2. Al destruirse, se cancela su `viewModelScope`, y con él la coroutine lanzada en `cargar()` (`DetalleViewModel.kt`, línea 62).
3. Esa coroutine está esperando dentro de `coroutineScope { }` en `StarWarsRepository.obtenerDetalle()` (línea 67). Como las `async` del planeta y de las películas son **hijas** de ese scope, la cancelación baja hasta ellas y Retrofit cancela las llamadas HTTP en curso.
4. La cancelación llega como `CancellationException`. En `safeCall` (línea 30) se **relanza** en vez de convertirse en `Result.failure`, así que no se muestra ningún error y no se escribe ningún estado en una pantalla que ya no existe.

---

## 5. ¿Qué pasaría si una de las 4 películas responde con error? ¿Detalle parcial o error? ¿Por qué?

Se muestra **un error de pantalla completa** (`DetalleUiState.Error` con "Reintentar"), no un detalle parcial.

**Por qué:** en `obtenerDetalle()` (líneas 67–72) todas las `async` son hijas del mismo `coroutineScope`. Cuando una falla (por ejemplo con un 404 o sin red):
- `coroutineScope` **cancela a las hermanas** que siguen en curso, porque no tiene sentido seguir esperando.
- La excepción **sube** desde `awaitAll()` y sale del `coroutineScope`.
- `safeCall` la atrapa, la traduce a `ErrorHolocron` y devuelve `Result.failure`. El ViewModel emite `Error(mensaje)`.

Ese es el comportamiento de la concurrencia estructurada con `coroutineScope`: o terminan bien todas las hijas, o falla el grupo completo. Si se quisiera un detalle parcial (por ejemplo, mostrar las películas que sí cargaron), habría que usar `supervisorScope` y atrapar el error de cada `async` por separado.

---

## 6. ¿Por qué el `DetalleViewModel` no vuelve a pedir los datos al rotar el teléfono?

Porque la carga se dispara **una sola vez, en el `init` del ViewModel** (`DetalleViewModel.kt`, línea 45), y el ViewModel **sobrevive a la rotación**:

- Al rotar, Android destruye y recrea la Activity y todos los Composables, pero el `DetalleViewModel` vive en el `ViewModelStore` de la entrada de navegación `detalle/{id}`, que no se destruye por un cambio de configuración.
- `viewModel(factory = DetalleViewModel.Factory)` en `DetalleScreen` devuelve **la misma instancia**, así que su `init` no se vuelve a ejecutar.
- El `id` no llega desde la pantalla, sino desde la ruta por `SavedStateHandle` (línea 41, clave `Rutas.ARG_ID`). La `Factory` lo obtiene con `createSavedStateHandle()` (línea 78). Por eso la pantalla no tiene ningún `LaunchedEffect` que se repita al recomponerse.

Lo comprobé en el experimento E5 de `ANALISIS.md`: al rotar, Logcat muestra `DetalleViewModel creado para id=3` y `Detalle 3 en 2497 ms` **una sola vez**.

---

## 7. ¿Qué tema de la investigación cambió la forma en que escribí el código? ¿Dónde?

**El Tema 4 (modelado de estados de UI)**, junto con el Tema 6 (manejo de errores).

- Al pensar en "todos los estados posibles" de la lista, vi que no bastaba con `Loading` / `Success` / `Error`. Una falla al pedir la página 2 no debía borrar la lista ya cargada. Por eso `PersonajesUiState.Success` (`ui/personajes/PersonajesUiState.kt`) tiene `cargandoMas` y `errorPaginacion`, y el pie de la lista (`PersonajesScreen.kt`, `PieDeLista`, línea 146) dibuja cada caso: error con "Reintentar", spinner pequeño o botón "Cargar más". El experimento E2 lo comprobó: la lista se conservó al caerse la red.
- Del Tema 6 salió que el Repository devuelva `Result` y traduzca las excepciones a `ErrorHolocron` (`data/model/ErrorHolocron.kt`). Así, `aMensajeUsuario()` (`ui/MensajesError.kt`, línea 10) da mensajes sin términos técnicos y la UI nunca importa Retrofit.
- Del Tema 5 salió el `safeCall` que relanza `CancellationException` (`StarWarsRepository.kt`, línea 30) y el uso de `coroutineScope` + `async`/`awaitAll` en el detalle. El experimento E6 confirmó que el paralelo fue unas 2,3 veces más rápido.
