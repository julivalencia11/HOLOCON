package com.juliana.holocron.ui.detalle

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.juliana.holocron.HolocronApp
import com.juliana.holocron.data.model.ErrorHolocron
import com.juliana.holocron.data.repository.StarWarsRepository
import com.juliana.holocron.ui.aMensajeUsuario
import com.juliana.holocron.ui.navigation.Rutas
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Parte 7 — Opción D: el id llega por SavedStateHandle (argumento "id" de la ruta detalle/{id}),
 * no por un LaunchedEffect de la pantalla. La carga se dispara UNA vez, en init.
 *
 * Por qué ya no hay petición duplicada al rotar, por diseño:
 * - init corre solo cuando se CREA el ViewModel, y el ViewModel vive en el ViewModelStore de la
 *   entrada de navegación: sobrevive a la rotación, así que init no se repite.
 * - La pantalla ya no tiene ningún efecto que se re-ejecute al recomponerse/recrearse,
 *   así que no hay nada que "filtrar": la guarda por id de la versión anterior sobra.
 */
class DetalleViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: StarWarsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<DetalleUiState>(DetalleUiState.Loading)
    val uiState: StateFlow<DetalleUiState> = _uiState.asStateFlow()

    /** Navigation copia los argumentos de la ruta al SavedStateHandle con la misma clave. */
    private val id: Int? = savedStateHandle.get<Int>(Rutas.ARG_ID)

    private var trabajo: Job? = null

    init {
        Log.d(TAG, "DetalleViewModel creado para id=$id")
        cargar()
    }

    /** Única acción pública: el usuario pide explícitamente volver a cargar. */
    fun reintentar() = cargar()

    private fun cargar() {
        val idSeguro = id
        if (idSeguro == null) {
            // Sin id en la ruta no hay nada que pedir: se informa como "no encontrado", sin crash.
            _uiState.value = DetalleUiState.Error(ErrorHolocron.NoEncontrado().aMensajeUsuario())
            return
        }
        trabajo?.cancel()
        _uiState.value = DetalleUiState.Loading
        trabajo = viewModelScope.launch {
            _uiState.value = repository.obtenerDetalle(idSeguro).fold(
                onSuccess = { DetalleUiState.Success(it) },
                onFailure = { DetalleUiState.Error(it.aMensajeUsuario()) }
            )
        }
    }

    companion object {
        private const val TAG = "Holocron"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as HolocronApp
                // createSavedStateHandle() lee de las CreationExtras de la entrada de navegación
                // (incluye sus argumentos), por eso "id" ya está dentro.
                DetalleViewModel(createSavedStateHandle(), app.container.repository)
            }
        }
    }
}
