package com.juliana.holocron.di

import com.juliana.holocron.data.remote.RetrofitClient
import com.juliana.holocron.data.repository.StarWarsRepository

/**
 * Inyección de dependencias manual: arma la cadena RetrofitClient -> ApiService -> Repository
 * una sola vez. Los ViewModels reciben el repository por constructor (vía su Factory).
 */
class AppContainer {
    val repository: StarWarsRepository by lazy { StarWarsRepository(RetrofitClient.api) }
}
