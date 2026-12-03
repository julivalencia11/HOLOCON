# Holocrón Galáctico

App Android en **Kotlin + Jetpack Compose + MVVM** que consume **SWAPI** para explorar personajes y películas de Star Wars.
Taller Práctico Final — Programación para Dispositivos Móviles, Universidad de Caldas.

## API usada

- **Base URL:** `https://swapi.dev/api/` (API principal; no fue necesario usar el espejo).
- **Cambiar al espejo:** una sola línea, `BASE_URL` en `data/remote/RetrofitClient.kt` → `https://swapi.py4e.com/api/`.

## Pantallas

| Home | Personajes | Detalle | Películas |
|---|---|---|---|
| ![Home](screenshots/home.png) | ![Lista de personajes](screenshots/personajes.png) | ![Detalle de Luke](screenshots/detalle_luke.png) | ![Películas](screenshots/peliculas.png) |

## Cómo ejecutar

1. Abrir el proyecto en Android Studio y sincronizar Gradle.
2. Ejecutar en un emulador o dispositivo con Android 8.0+ (minSdk 26) e internet.
3. Pruebas unitarias (mappers y formato): `./gradlew :app:testDebugUnitTest`.

---

## Contrato de la API

URLs exploradas en el navegador: `people/`, `people/?page=9`, `people/?search=sky`, `people/?search=xyz`, `people/1/`, `people/17/`, `films/`.

### 1. Campos de `people` que usa la app

| Campo JSON | Tipo en el JSON (valores observados) | Campo y tipo en el dominio |
|---|---|---|
| `name` | String (`"Luke Skywalker"`) | `nombre: String` |
| `height` | String (`"172"`; `"unknown"` en Arvel Crynyd, `people/29/`) | `alturaCm: Int?` |
| `mass` | String (`"77"` Luke, `"unknown"` Tarkin, `"1,358"` Jabba) | `masaKg: Double?` |
| `birth_year` | String (`"19BBY"`, `"41.9BBY"`, `"unknown"` en Sly Moore) | `anioNacimiento: String?` |
| `gender` | String (`"male"`, `"female"`, `"n/a"` en C-3PO y R2-D2, `"none"` en IG-88, `"hermaphrodite"` en Jabba) | `genero: String?` |
| `homeworld` | String con URL completa (`"https://swapi.dev/api/planets/1/"`) | `planetaNatal: String?` (nombre obtenido con `planets/{id}/`; el planeta 28 se llama `"unknown"`) |
| `films` | Arreglo de String con URLs (`["https://swapi.dev/api/films/1/", ...]`; Luke tiene 4) | `peliculas: List<String>` (títulos obtenidos con `films/{id}/`) |
| `url` | String con URL completa (`"https://swapi.dev/api/people/1/"`) | `id: Int` (extraído con `idDesdeUrl()`) |

Campos de `films` usados: `title`, `episode_id`, `director`, `release_date`, `url`. `episode_id` llega como **número** (`4`), no como texto; por eso en `PeliculaDto` es `Int`.

**En la app, `null` significa "desconocido"** y la UI lo muestra como "Desconocido" (`ui/Formato.kt`).

### 2. Paginación: `people/?page=9`

- Valor de `next`: `null`. `previous` es `"https://swapi.dev/api/people/?page=8"`.
- `count` es `82` y esa página trae solo **2** resultados (Sly Moore y Tion Medon); las páginas anteriores traen 10.
- Qué significa para mi paginación: la página 9 es la última. La app no calcula cuántas páginas hay: usa `hayMas = next != null` en `toPaginaPersonajes()`, y cuando `hayMas` es `false` el botón "Cargar más" desaparece. Pedir `page=10` daría 404, así que nunca se pide una página más allá de la que diga `next`.

Búsqueda: `people/?search=sky` → `count: 3`, `next: null`, resultados: Luke Skywalker (`people/1/`), Anakin Skywalker (`people/11/`) y Shmi Skywalker (`people/43/`).
`people/?search=xyz` → `{"count":0,"next":null,"previous":null,"results":[]}` con HTTP 200: no es un error, es una lista vacía, por eso la app muestra el estado `Empty`.
La búsqueda también se pagina: `people/?search=a` devolvió `count: 58` y `next: ".../people/?search=a&page=2"`, por eso "Cargar más" funciona igual en la lista y en la búsqueda.


### 3. Ids: `people/17/`

- Código HTTP: **404**, con cuerpo `{"detail":"Not found."}`.
- Conclusión sobre los ids: **no son consecutivos**. Recorriendo las 9 páginas hay 82 personajes con ids del 1 al 83, y el único que falta es el 17. Por eso la fila número 17 de la lista es en realidad el personaje con id 18, y usar la posición como id abriría el personaje equivocado o un 404. El id siempre se saca del campo `url`.


### 4. Orden de `films/`

- Orden en que llegan (`episode_id`): **4, 5, 6, 1, 2, 3** (`count: 6`).
- Orden en la app: por número de episodio, ascendente (1 → 6). Se ordena en `StarWarsRepository.obtenerPeliculas()` con `sortedBy { it.episodio }`, no en la UI.

---

## Arquitectura

UI (Compose + ViewModel con `StateFlow`) → Repository (`Result<T>`) → ApiService (Retrofit) + Mappers (DTO → dominio).
`data/` no importa nada de `ui/`. Detalle en `INVESTIGACION.md` (Tema 1).

### Ajustes respecto al enunciado (y por qué)

- **Versiones:** todo lo de `androidx.lifecycle` usa una sola versión (2.11.0), declarada en `gradle/libs.versions.toml`. Las versiones de Retrofit, Coroutines y Navigation son más nuevas que las del enunciado porque son las compatibles con el Android Studio y el AGP actuales.
- **Datos desconocidos:** `"unknown"`/`"n/a"` también aparecen en `birth_year`, `gender` y en el nombre del planeta 28; por eso esos campos son `String?` y el mapper usa `limpioONull()`.
- **Búsqueda paginada:** la búsqueda también trae `next`; `buscarPersonajes(texto, pagina)` devuelve `PaginaPersonajes` y "Cargar más" sirve para lista y búsqueda.
- **Errores de dominio:** el Repository traduce `IOException`/`HttpException` a `ErrorHolocron` (`data/model/ErrorHolocron.kt`), así la UI no importa Retrofit; `aMensajeUsuario()` (`ui/MensajesError.kt`) da mensajes sin términos técnicos.
- **Concurrencia en la lista:** `PersonajesViewModel` guarda el `Job` en curso y lo cancela antes de lanzar otra operación; la página solo avanza si la petición tuvo éxito; `reintentar()` repite la última operación que falló.
- **Pruebas:** el Checkpoint 3.4 está como pruebas JUnit en `app/src/test`.
- **Bonus — Opción D:** `DetalleViewModel` lee el `id` de la ruta con `SavedStateHandle` y carga en `init` (ver `ANALISIS.md`).

## Video

Recorrido de la app (2:26): Home → Personajes → buscar → Cargar más → Detalle → Volver → Películas → modo avión → Reintentar.

[video_holocron.mp4](video_holocron.mp4)
