package com.juliana.holocron.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Reflejo EXACTO de people/{id}/. Los números llegan como texto ("172", "unknown", "1,358"),
 * por eso son String: limpiarlos es trabajo del mapper, no del DTO.
 */
data class PersonajeDto(
    val name: String,
    val height: String,
    val mass: String,
    @SerializedName("birth_year") val birthYear: String,
    val gender: String,
    val homeworld: String,      // URL completa: "https://swapi.dev/api/planets/1/"
    val films: List<String>,    // URLs completas de películas
    val url: String             // única fuente del id (el JSON no trae "id")
)
