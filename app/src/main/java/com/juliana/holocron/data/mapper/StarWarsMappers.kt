package com.juliana.holocron.data.mapper

import com.juliana.holocron.data.model.DetallePersonaje
import com.juliana.holocron.data.model.PaginaPersonajes
import com.juliana.holocron.data.model.Pelicula
import com.juliana.holocron.data.model.Personaje
import com.juliana.holocron.data.remote.dto.PageDto
import com.juliana.holocron.data.remote.dto.PeliculaDto
import com.juliana.holocron.data.remote.dto.PersonajeDto
import kotlin.math.roundToInt

// ---------- Utilidades de limpieza (funciones puras: se prueban con JUnit sin emulador) ----------

/** "https://swapi.dev/api/people/1/" -> 1. El JSON no trae id: la URL es la única fuente. */
fun String.idDesdeUrl(): Int = trimEnd('/').substringAfterLast('/').toInt()

/** "1,358" -> 1358.0, "78.2" -> 78.2, "unknown" -> null. Descarta NaN/Infinito. */
fun String.aDoubleONull(): Double? =
    replace(",", "").trim().toDoubleOrNull()?.takeIf { it.isFinite() }

/** "172" -> 172, "unknown" -> null. Pasa por Double por si llegara un decimal. */
fun String.aIntONull(): Int? = aDoubleONull()?.roundToInt()

/**
 * "unknown", "n/a" o vacío -> null. Lo demás se devuelve recortado.
 * Aplica a textos (año de nacimiento, género, nombre del planeta).
 */
fun String.limpioONull(): String? {
    val limpio = trim()
    val esDesconocido = limpio.isEmpty() ||
        limpio.equals("unknown", ignoreCase = true) ||
        limpio.equals("n/a", ignoreCase = true)
    return if (esDesconocido) null else limpio
}

// ---------- Mappers DTO -> dominio ----------

fun PersonajeDto.toPersonaje(): Personaje = Personaje(
    id = url.idDesdeUrl(),          // SIEMPRE desde la URL, nunca la posición en la lista
    nombre = name,
    genero = gender.limpioONull()
)

fun PageDto<PersonajeDto>.toPaginaPersonajes(): PaginaPersonajes = PaginaPersonajes(
    personajes = results.map { it.toPersonaje() },
    hayMas = next != null
)

/**
 * planeta y peliculas llegan "crudos" desde otras peticiones; aquí también se limpian
 * (el planeta 28 se llama "unknown").
 */
fun PersonajeDto.toDetalle(planeta: String, peliculas: List<String>): DetallePersonaje =
    DetallePersonaje(
        id = url.idDesdeUrl(),
        nombre = name,
        alturaCm = height.aIntONull(),
        masaKg = mass.aDoubleONull(),
        anioNacimiento = birthYear.limpioONull(),
        genero = gender.limpioONull(),
        planetaNatal = planeta.limpioONull(),
        peliculas = peliculas
    )

fun PeliculaDto.toPelicula(): Pelicula = Pelicula(
    id = url.idDesdeUrl(),
    episodio = episodeId,
    titulo = title,
    director = director,
    fechaEstreno = releaseDate
)
