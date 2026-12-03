package com.juliana.holocron.ui.personajes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.juliana.holocron.HolocronApp
import com.juliana.holocron.data.model.PaginaPersonajes
import com.juliana.holocron.data.repository.StarWarsRepository
import com.juliana.holocron.ui.aMensajeUsuario
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Lista paginada + búsqueda paginada. API pública (lo único que la View puede llamar):
 * uiState, cargarMas(), buscar(texto), reintentar().
 */
class PersonajesViewModel(private val repository: StarWarsRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<PersonajesUiState>(PersonajesUiState.Loading)
    val uiState: StateFlow<PersonajesUiState> = _uiState.asStateFlow()

    /** Última página cargada CON ÉXITO (solo avanza en onSuccess). */
    private var paginaActual = 1

    /** "" = lista normal; otro valor = búsqueda activa. cargarMas() pagina sobre esto. */
    private var ultimaConsulta = ""

    /** La operación en curso; se cancela antes de lanzar otra. */
    private var trabajoActual: Job? = null

    /** Qué repetir cuando el usuario pulse "Reintentar". */
    private var ultimaOperacionFallida: Operacion? = null

    private sealed interface Operacion {
        data object PrimeraPagina : Operacion
        data class Busqueda(val texto: String) : Operacion
        data object Paginacion : Operacion
    }

    init {
        cargarPrimeraPagina()
    }

    private fun cargarPrimeraPagina() = iniciarConsulta(consulta = "")

    /** Texto en blanco = volver a la lista normal desde la página 1. */
    fun buscar(texto: String) {
        val limpio = texto.trim()
        if (limpio.isEmpty()) cargarPrimeraPagina() else iniciarConsulta(limpio)
    }

    /**
     * Pide la siguiente página de la lista o de la búsqueda (según ultimaConsulta).
     * Se ignora si no hay Success, no hay más páginas o ya hay una carga en curso;
     * así nunca se pide dos veces la misma página (claves repetidas en LazyColumn = crash).
     */
    fun cargarMas() {
        val actual = _uiState.value as? PersonajesUiState.Success ?: return
        if (!actual.hayMas || actual.cargandoMas) return

        val consulta = ultimaConsulta
        val siguiente = paginaActual + 1
        val enCarga = actual.copy(cargandoMas = true, errorPaginacion = null)
        _uiState.value = enCarga
        ultimaOperacionFallida = null

        trabajoActual?.cancel()
        trabajoActual = viewModelScope.launch {
            val resultado = pedirPagina(consulta, siguiente)

            // Si mientras tanto empezó otra búsqueda o cambió el estado, descartamos.
            if (consulta != ultimaConsulta || _uiState.value != enCarga) return@launch

            resultado.fold(
                onSuccess = { pagina ->
                    paginaActual = siguiente   // Solo aquí avanza la página
                    // Defensa extra: nunca meter dos veces el mismo id (key de LazyColumn).
                    val idsActuales = enCarga.personajes.mapTo(HashSet()) { it.id }
                    val nuevos = pagina.personajes.filterNot { it.id in idsActuales }
                    _uiState.value = enCarga.copy(
                        personajes = enCarga.personajes + nuevos,
                        hayMas = pagina.hayMas,
                        cargandoMas = false
                    )
                },
                onFailure = { error ->
                    // E2: la lista se conserva; solo se marca el error de paginación.
                    ultimaOperacionFallida = Operacion.Paginacion
                    _uiState.value = enCarga.copy(
                        cargandoMas = false,
                        errorPaginacion = error.aMensajeUsuario()
                    )
                }
            )
        }
    }

    /** Repite exactamente lo último que falló (primera página, búsqueda o paginación). */
    fun reintentar() {
        when (val operacion = ultimaOperacionFallida) {
            Operacion.PrimeraPagina -> cargarPrimeraPagina()
            is Operacion.Busqueda -> iniciarConsulta(operacion.texto)
            Operacion.Paginacion -> cargarMas()
            null -> Unit   // nada falló: no hay qué reintentar
        }
    }

    /** Arranca una consulta nueva desde la página 1, cancelando lo que hubiera en curso. */
    private fun iniciarConsulta(consulta: String) {
        trabajoActual?.cancel()        // Buscar cancela cargarMas y búsquedas anteriores
        ultimaConsulta = consulta
        ultimaOperacionFallida = null
        _uiState.value = PersonajesUiState.Loading

        trabajoActual = viewModelScope.launch {
            val resultado = pedirPagina(consulta, pagina = 1)

            // Una consulta más nueva ya tomó el control; no pisar su estado.
            if (consulta != ultimaConsulta) return@launch

            _uiState.value = resultado.fold(
                onSuccess = { pagina ->
                    paginaActual = 1
                    if (pagina.personajes.isEmpty()) {
                        PersonajesUiState.Empty(consulta)
                    } else {
                        PersonajesUiState.Success(pagina.personajes, pagina.hayMas)
                    }
                },
                onFailure = { error ->
                    ultimaOperacionFallida =
                        if (consulta.isEmpty()) Operacion.PrimeraPagina else Operacion.Busqueda(consulta)
                    PersonajesUiState.Error(error.aMensajeUsuario())
                }
            )
        }
    }

    /** Un solo punto que decide si es lista o búsqueda: cargarMas() sirve para ambas. */
    private suspend fun pedirPagina(consulta: String, pagina: Int): Result<PaginaPersonajes> =
        if (consulta.isEmpty()) {
            repository.obtenerPersonajes(pagina)
        } else {
            repository.buscarPersonajes(consulta, pagina)
        }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as HolocronApp
                PersonajesViewModel(app.container.repository)
            }
        }
    }
}
