package com.juliana.holocron.data.model

/**
 * Modelo de dominio para la fila de la lista. Sin Gson ni Retrofit.
 * genero es nullable: SWAPI manda "n/a" o "unknown" en algunos personajes.
 */
data class Personaje(
    val id: Int,
    val nombre: String,
    val genero: String?
)

/**
 * Una página ya traducida. hayMas reemplaza al "next" de SWAPI:
 * el ViewModel no necesita saber que la API usa URLs para paginar.
 */
data class PaginaPersonajes(
    val personajes: List<Personaje>,
    val hayMas: Boolean
)
