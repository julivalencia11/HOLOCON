package com.juliana.holocron.data.repository

import android.util.Log
import com.juliana.holocron.data.mapper.idDesdeUrl
import com.juliana.holocron.data.mapper.toDetalle
import com.juliana.holocron.data.mapper.toPaginaPersonajes
import com.juliana.holocron.data.mapper.toPelicula
import com.juliana.holocron.data.model.DetallePersonaje
import com.juliana.holocron.data.model.ErrorHolocron
import com.juliana.holocron.data.model.PaginaPersonajes
import com.juliana.holocron.data.model.Pelicula
import com.juliana.holocron.data.remote.StarWarsApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import retrofit2.HttpException
import java.io.IOException

/**
 * Única puerta de entrada a los datos. Habla con el ApiService, aplica mappers,
 * captura excepciones y SIEMPRE devuelve Result<T>: nunca lanza hacia el ViewModel
 * (salvo CancellationException, que debe propagarse).
 */
class StarWarsRepository(private val api: StarWarsApiService) {

    private suspend fun <T> safeCall(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            // La cancelación NO es un error; relanzarla deja que la coroutine termine.
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Fallo de red: ${e::class.simpleName}", e)
            Result.failure(e.aErrorHolocron())
        }

    /** Traduce excepciones técnicas a ErrorHolocron (la UI no ve Retrofit). */
    private fun Exception.aErrorHolocron(): ErrorHolocron = when (this) {
        is ErrorHolocron -> this
        is IOException -> ErrorHolocron.SinConexion(this)
        is HttpException ->
            if (code() == 404) ErrorHolocron.NoEncontrado(this) else ErrorHolocron.Servidor(code(), this)
        else -> ErrorHolocron.Desconocido(this)
    }

    suspend fun obtenerPersonajes(pagina: Int): Result<PaginaPersonajes> = safeCall {
        Log.d(TAG, "GET people/?page=$pagina")
        api.getPersonajes(pagina).toPaginaPersonajes()
    }

    /** Búsqueda paginada; devuelve PaginaPersonajes igual que la lista. */
    suspend fun buscarPersonajes(texto: String, pagina: Int): Result<PaginaPersonajes> = safeCall {
        Log.d(TAG, "GET people/?search=$texto&page=$pagina")
        api.buscarPersonajes(texto, pagina).toPaginaPersonajes()
    }

    /**
     * 1 petición del personaje y luego planeta + N películas EN PARALELO.
     * coroutineScope: si una hija falla, cancela a las demás y el error sube a safeCall
     * (concurrencia estructurada: no hay detalle parcial).
     */
    suspend fun obtenerDetalle(id: Int): Result<DetallePersonaje> = safeCall {
        val inicio = System.currentTimeMillis()
        Log.d(TAG, "GET people/$id/")
        val dto = api.getPersonaje(id)
        coroutineScope {
            val planeta = async { api.getPlaneta(dto.homeworld.idDesdeUrl()) }
            val peliculas = dto.films.map { url -> async { api.getPelicula(url.idDesdeUrl()) } }
            val detalle = dto.toDetalle(
                planeta = planeta.await().name,
                peliculas = peliculas.awaitAll().map { it.title }
            )
            Log.d(TAG, "Detalle $id en ${System.currentTimeMillis() - inicio} ms")
            detalle
        }
    }

    /** SWAPI entrega 4,5,6,1,2,3: el orden se garantiza AQUÍ, no en el ViewModel ni el Composable. */
    suspend fun obtenerPeliculas(): Result<List<Pelicula>> = safeCall {
        Log.d(TAG, "GET films/")
        api.getPeliculas().results
            .map { it.toPelicula() }
            .sortedBy { it.episodio }
    }

    private companion object {
        const val TAG = "Holocron"
    }
}
