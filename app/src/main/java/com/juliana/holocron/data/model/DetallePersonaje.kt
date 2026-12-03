package com.juliana.holocron.data.model

/**
 * Detalle limpio y tipado. null significa "dato desconocido": la UI lo convierte en "Desconocido".
 * AnioNacimiento, genero y planetaNatal son String? porque SWAPI manda
 * "unknown"/"n/a" en esos campos (y el planeta 28 se llama literalmente "unknown").
 */
data class DetallePersonaje(
    val id: Int,
    val nombre: String,
    val alturaCm: Int?,
    val masaKg: Double?,
    val anioNacimiento: String?,
    val genero: String?,
    val planetaNatal: String?,
    val peliculas: List<String>   // títulos, nunca URLs
)
