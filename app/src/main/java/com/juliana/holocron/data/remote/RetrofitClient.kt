package com.juliana.holocron.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Única instancia de Retrofit en toda la app (object + lazy).
 */
object RetrofitClient {

    // Para usar el espejo, cambia SOLO esta línea por "https://swapi.py4e.com/api/".
    // Funciona sin tocar nada más porque los ids se extraen de la URL (idDesdeUrl)
    // y se piden con @Path relativo a esta base, nunca con la URL absoluta del JSON.
    private const val BASE_URL = "https://swapi.dev/api/"

    val api: StarWarsApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(StarWarsApiService::class.java)
    }
}
