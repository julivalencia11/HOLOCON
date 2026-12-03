package com.juliana.holocron.ui.personajes

import com.juliana.holocron.data.model.Personaje

/**
 * Todo lo que la pantalla de personajes puede mostrar. Un solo estado a la vez:
 * es imposible estar en "Loading" y "Error" simultáneamente.
 */
sealed interface PersonajesUiState {
    data object Loading : PersonajesUiState

    data class Success(
        val personajes: List<Personaje>,
        val hayMas: Boolean,
        val cargandoMas: Boolean = false,      // spinner pequeño al final de la lista
        val errorPaginacion: String? = null    // falló "Cargar más" pero la lista se conserva
    ) : PersonajesUiState

    data class Empty(val consulta: String) : PersonajesUiState

    data class Error(val mensaje: String) : PersonajesUiState
}
