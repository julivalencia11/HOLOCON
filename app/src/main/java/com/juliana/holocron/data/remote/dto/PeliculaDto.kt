package com.juliana.holocron.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Reflejo de films/{id}/. episode_id SÍ llega como número en el JSON, por eso es Int.
 */
data class PeliculaDto(
    val title: String,
    @SerializedName("episode_id") val episodeId: Int,
    val director: String,
    @SerializedName("release_date") val releaseDate: String,
    val url: String
)
