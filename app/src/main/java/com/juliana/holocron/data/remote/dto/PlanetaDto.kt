package com.juliana.holocron.data.remote.dto

/**
 * Reflejo de planets/{id}/. Solo los campos que usamos; Gson ignora el resto.
 * Ojo: el planeta 28 se llama literalmente "unknown" y population puede ser "unknown".
 */
data class PlanetaDto(
    val name: String,
    val climate: String,
    val population: String,
    val url: String
)
