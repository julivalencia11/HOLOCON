package com.juliana.holocron.data.remote

import com.juliana.holocron.data.remote.dto.PageDto
import com.juliana.holocron.data.remote.dto.PeliculaDto
import com.juliana.holocron.data.remote.dto.PersonajeDto
import com.juliana.holocron.data.remote.dto.PlanetaDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Contrato HTTP con SWAPI. Solo declara endpoints: no maneja errores ni transforma datos.
 * Todas las rutas terminan en "/" porque SWAPI así las publica.
 */
interface StarWarsApiService {

    @GET("people/")
    suspend fun getPersonajes(@Query("page") page: Int): PageDto<PersonajeDto>

    // La búsqueda también está paginada (p. ej. "a" trae next != null),
    // así que aceptamos la página igual que la lista normal.
    @GET("people/")
    suspend fun buscarPersonajes(
        @Query("search") texto: String,
        @Query("page") page: Int
    ): PageDto<PersonajeDto>

    @GET("people/{id}/")
    suspend fun getPersonaje(@Path("id") id: Int): PersonajeDto

    @GET("planets/{id}/")
    suspend fun getPlaneta(@Path("id") id: Int): PlanetaDto

    @GET("films/")
    suspend fun getPeliculas(): PageDto<PeliculaDto>

    @GET("films/{id}/")
    suspend fun getPelicula(@Path("id") id: Int): PeliculaDto
}
