# ANALISIS.md — Parte 6: Experimentos y pruebas de robustez

**Entorno de prueba:** emulador de Android Studio *Small Phone* (720×1280), Android 11 (API 30), imagen AOSP x86_64 con 1 GB de RAM, conectado por la red Wi-Fi del emulador. API usada: `https://swapi.dev/api/` (no hizo falta el espejo).

> **Nota sobre el entorno:** primero probé con un emulador *Medium Phone* con Android 17 (API 37) e imagen con Google Play. Mi PC quedó al ~93 % de memoria, Android mostraba "System UI isn't responding" y una misma petición de detalle tardó **3005 ms** en un intento y **12672 ms** en otro, porque Logcat mostró pausas de hasta 8 s (`Suspending all threads took: 8.221ms`). Con esos números el experimento E6 no servía, así que cambié a un emulador liviano de Android 11. Todos los resultados de abajo son de ese emulador.

---

## E1 — Sin internet desde el inicio

**Cómo lo provoqué:** activé el modo avión en el emulador, volví a lanzar la app desde Android Studio y entré a Personajes. Después desactivé el modo avión y pulsé "Reintentar".

**(a) Qué esperaba:** que la app no se cerrara, que mostrara el `ErrorView` con el mensaje de conexión y que al volver la red el botón "Reintentar" cargara la página 1.

**(b) Qué pasó:**
- Mensaje en pantalla: "Sin conexión. Revisa tu internet e inténtalo de nuevo." con el botón "Reintentar". La barra de búsqueda siguió visible.
- Logcat (`Holocron`):
  ```
  22:45:30.106  D  GET people/?page=1
  22:45:31.370  E  Fallo de red: UnknownHostException
  ```
- Tras reactivar la red y pulsar "Reintentar", la lista cargó (Luke Skywalker, C-3PO, R2-D2, Darth Vader…).

![E1 sin conexión](screenshots/e1_error_sin_conexion.png)
![E1 Logcat](screenshots/e1_logcat.png)
![E1 reintentar](screenshots/e1_reintentar_ok.png)

**(c) ¿Bug? ¿Cómo lo corregí?:** sin bug. `UnknownHostException` es una `IOException`; el Repository la convierte en `ErrorHolocron.SinConexion` y `reintentar()` repite `PrimeraPagina`, que era la última operación fallida.

---

## E2 — Se cae la red al paginar

**Cómo lo provoqué:** cargué la lista (página 1), bajé hasta el final, activé el modo avión y pulsé "Cargar más".

**(a) Qué esperaba:** que la lista ya cargada no desapareciera y que solo el pie mostrara el error con un botón para reintentar.

**(b) Qué pasó:**
- La lista se conservó: seguían visibles los 10 personajes de la página 1 (al final, Beru Whitesun lars, R5-D4, Biggs Darklighter y Obi-Wan Kenobi).
- Mensaje de `errorPaginacion` en el pie: "Sin conexión. Revisa tu internet e inténtalo de nuevo." y un botón "Reintentar".
- Logcat: se pidió la página 2 y falló.
  ```
  22:37:54.428  D  GET people/?page=2
  22:37:54.547  E  Fallo de red: UnknownHostException
  ```
- No hubo pantalla completa de error ni duplicados.

![E2 error de paginación](screenshots/e2_error_paginacion.png)

**(c) ¿Bug? ¿Cómo lo corregí?:** sin bug. `paginaActual` solo avanza en `onSuccess`, así que el siguiente intento vuelve a pedir la página 2 y no se salta ninguna. *Pendiente de documentar:* no alcancé a capturar el reintento del pie con la red de vuelta, porque al cerrar el panel de ajustes rápidos el botón "Atrás" sacó la app.

---

## E3 — Búsqueda sin resultados

**Cómo lo provoqué:** busqué `xyz`. Antes probé `sky` como control.

**(a) Qué esperaba:** con `sky`, 3 resultados. Con `xyz`, el `EmptyView` con la consulta, sin crash ni pantalla en blanco.

**(b) Qué pasó:**
- `sky` devolvió 3 filas: Luke Skywalker, Anakin Skywalker y Shmi Skywalker.
- `xyz`: "Ningún registro del Holocrón coincide con «xyz»". La barra de búsqueda siguió visible para poder buscar otra cosa.
- Logcat:
  ```
  22:36:15.990  D  GET people/?search=sky&page=1
  22:36:49.995  D  GET people/?search=xyz&page=1
  ```

![Búsqueda sky](screenshots/busqueda_sky.png)
![E3 vacío xyz](screenshots/e3_vacio_xyz.png)

**(c) ¿Bug? ¿Cómo lo corregí?:** sin bug. SWAPI responde 200 con `results: []`, no un error, y el ViewModel lo convierte en `PersonajesUiState.Empty(consulta)`.

---

## E4 — Recurso inexistente (`detalle/17`)

**Cómo lo provoqué:** agregué un botón **temporal** "[E4] Abrir detalle/17" en Home que navegaba a `Rutas.detalle(17)`.

**(a) Qué esperaba:** un mensaje amable de "no encontrado", sin crash y sin mostrar el código HTTP al usuario.

**(b) Qué pasó:**
- Pantalla: "No encontramos ese registro en el Holocrón." con el botón "Reintentar".
- Logcat:
  ```
  22:20:35.202  E  Fallo de red: HttpException
                   retrofit2.HttpException: HTTP 404
  ```

![E4 detalle 17](screenshots/e4_detalle_17.png)

**(c) ¿Bug? ¿Cómo lo corregí?:** no es un bug de la app, pero sí un hallazgo: el texto del log dice "Fallo de red" aunque aquí la red funcionó y el servidor respondió 404. El mensaje al usuario es correcto porque `HttpException` con código 404 se traduce a `ErrorHolocron.NoEncontrado`.

**Retirado:** eliminé el botón temporal y su parámetro de navegación antes del commit final (no aparece en `HomeScreen.kt` ni en `HolocronNavHost.kt`).

---

## E5 — Rotación durante la carga

**Cómo lo provoqué:** puse la red del emulador en **EDGE** (Extended Controls → Cellular → Network type) para que la carga tardara más. Abrí el detalle de **R2-D2 (id 3)** y roté el emulador mientras se veía el spinner.

**(a) Qué esperaba:** que al rotar no se perdiera lo cargado y que la petición no se repitiera, porque el ViewModel sobrevive a la rotación.

**(b) Qué pasó:**
- No se perdió el estado: después de rotar se vio el detalle completo (96 cm, 32 kg, 33BBY, Naboo, 6 películas).
- Logcat completo de esa apertura:
  ```
  22:50:34.186  D  DetalleViewModel creado para id=3
  22:50:34.187  D  GET people/3/
  22:50:36.686  D  Detalle 3 en 2497 ms
  ```
- `Detalle 3 en ... ms` aparece **una sola vez**, y `DetalleViewModel creado` también una sola vez.
- Lo repetí con Darth Vader (id 4), rotando con el detalle ya cargado: `creado para id=4`, `GET people/4/` y `Detalle 4 en 541 ms` aparecieron una vez y la rotación no generó líneas nuevas.

![E5 después de rotar](screenshots/e5_despues_de_rotar.png)
![E5 Logcat](screenshots/e5_logcat.png)

**(c) ¿Bug? ¿Cómo lo corregí?:** sin bug. La versión entregada usa `SavedStateHandle` (bonus, Opción D), así que no hay ningún `LaunchedEffect` que se vuelva a ejecutar al recrear la pantalla.

---

## E6 — Secuencial vs. paralelo

**Cómo lo medí:** agregué **temporalmente** `obtenerDetalleSecuencial(id)` en `StarWarsRepository`, que hace planeta y películas una tras otra con un `for`, y un botón en Home para cambiar de modo. Abrí el detalle de **Luke Skywalker (id 1)** 3 veces con cada versión y anoté las líneas `Detalle SECUENCIAL 1 en ... ms` y `Detalle 1 en ... ms`.

Procedimiento: abrí la app, entré a Personajes (eso calienta la conexión), limpié Logcat y abrí Luke → Volver → Luke, 3 veces. Primero corrí el modo secuencial y después el paralelo.

| Intento | Secuencial (ms) | Paralelo (ms) |
|---|---|---|
| 1 | 1420 | 601 |
| 2 | 1197 | 425 |
| 3 | 2058 | 970 |
| **Promedio** | **1558,3** | **665,3** |

![Secuencial 1](screenshots/e6_secuencial_1.png)
![Secuencial 2](screenshots/e6_secuencial_2.png)
![Secuencial 3](screenshots/e6_secuencial_3.png)
![Paralelo 1](screenshots/e6_paralelo_1.png)
![Paralelo 2](screenshots/e6_paralelo_2.png)
![Paralelo 3](screenshots/e6_paralelo_3.png)

**Comparación con mi estimación del Tema 5:**
- Mi estimación: secuencial ≈ 1800 ms y paralelo ≈ 600 ms (6 peticiones de ~300 ms; en paralelo, 300 ms del personaje + 300 ms del grupo).
- Medido: secuencial ≈ 1558 ms y paralelo ≈ 665 ms. El paralelo fue unas **2,3 veces más rápido**.
- ¿Se acercó? Sí, bastante: los dos promedios quedaron cerca de lo estimado y la diferencia va en la dirección esperada. No coincide exacto por varias razones que se ven en mis datos:
  - **La latencia de SWAPI no es fija:** el secuencial 3 (2058 ms) tardó casi el doble que el 2 (1197 ms) con el mismo código.
  - **Pausas del recolector de basura en el emulador:** en el secuencial 2, Logcat mostró `WaitForGcToComplete blocked ProfileSaver ... for 546.056ms` justo durante la petición.
  - **Conexiones nuevas:** en paralelo, OkHttp necesita abrir varias conexiones TLS a la vez (una por petición simultánea), mientras que en secuencial reutiliza la misma. Luke necesita 5 peticiones en paralelo (1 planeta + 4 películas), justo el límite de 5 por host de OkHttp, así que ninguna tuvo que esperar turno.
  - **Ronda anterior descartada:** en una primera ronda de prueba, sin limpiar Logcat, obtuve secuencial 915 / 1090 / 986 ms y paralelo 1161 / 1054 / 476 ms. Ahí la diferencia casi no se notaba, lo que muestra cuánto varían los tiempos de red en un mismo rato. No la uso en la tabla porque no quedó con capturas legibles.

**Retirado:** eliminé `obtenerDetalleSecuencial`, la variable `E6_SECUENCIAL` y el botón de Home antes del commit final.

---

## Bonus (Parte 7 — Opción D: `SavedStateHandle`)

**Qué cambié:** `DetalleScreen` ya no recibe el `id` ni tiene `LaunchedEffect`. Ahora `DetalleViewModel` recibe un `SavedStateHandle` en el constructor y lee `savedStateHandle.get<Int>("id")`. En la `Factory` se usa `createSavedStateHandle()`, que toma los argumentos de la entrada de navegación `detalle/{id}`; la clave `"id"` es la misma `Rutas.ARG_ID` que declara la ruta. La carga se lanza una sola vez en el `init`.

**Antes (versión con `LaunchedEffect`):** no la volví a ejecutar para este informe. En esa versión, cada recreación de la pantalla volvía a llamar `cargar(id)`, y había que guardar el último id en el ViewModel para ignorar la llamada repetida.

**Después (versión con `SavedStateHandle`), con red EDGE y rotando durante el spinner:**
```
22:50:34.186  D  DetalleViewModel creado para id=3
22:50:34.187  D  GET people/3/
22:50:36.686  D  Detalle 3 en 2497 ms
```
`DetalleViewModel creado para id=...` y `Detalle N en ... ms` aparecen una vez cada uno.

![Bonus Logcat](screenshots/e5_logcat.png)

**¿Por qué esta solución elimina el problema por diseño y no por una guarda?** Porque el `init` del ViewModel corre solo cuando se **crea** el ViewModel, y el ViewModel vive en el `ViewModelStore` de la entrada de navegación, que sobrevive a la rotación. Al rotar se recrean la Activity y los Composables, pero no hay ningún efecto en la pantalla que vuelva a pedir datos: la pantalla solo observa el `StateFlow`. Antes, el `LaunchedEffect` sí se volvía a ejecutar y el ViewModel tenía que "recordar" el id para no repetir la petición. Ahora no hay nada que filtrar, porque nadie vuelve a pedir la carga.
