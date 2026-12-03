package com.juliana.holocron.data.remote.dto

/**
 * Envoltorio genérico de TODAS las listas de SWAPI (people, planets, films...).
 * Refleja el JSON tal cual: next == null significa "no hay más páginas".
 */
data class PageDto<T>(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<T>
)
