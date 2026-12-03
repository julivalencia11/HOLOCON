package com.juliana.holocron.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.juliana.holocron.ui.detalle.DetalleScreen
import com.juliana.holocron.ui.home.HomeScreen
import com.juliana.holocron.ui.peliculas.PeliculasScreen
import com.juliana.holocron.ui.personajes.PersonajesScreen

/** Rutas en un solo lugar: nadie escribe "detalle/..." a mano fuera de aquí. */
object Rutas {
    const val HOME = "home"
    const val PERSONAJES = "personajes"
    const val PELICULAS = "peliculas"
    const val ARG_ID = "id"
    const val DETALLE = "detalle/{$ARG_ID}"

    /** Solo se pasa el id, nunca el objeto completo. */
    fun detalle(id: Int) = "detalle/$id"
}

@Composable
fun HolocronNavHost(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = Rutas.HOME) {

        composable(Rutas.HOME) { entrada ->
            HomeScreen(
                onPersonajes = { entrada.siActiva { navController.navigate(Rutas.PERSONAJES) } },
                onPeliculas = { entrada.siActiva { navController.navigate(Rutas.PELICULAS) } }
            )
        }

        composable(Rutas.PERSONAJES) { entrada ->
            PersonajesScreen(
                onPersonajeClick = { id -> entrada.siActiva { navController.navigate(Rutas.detalle(id)) } },
                onVolver = { entrada.siActiva { navController.popBackStack() } }
            )
        }

        composable(
            route = Rutas.DETALLE,
            arguments = listOf(navArgument(Rutas.ARG_ID) { type = NavType.IntType })
        ) { entrada ->
            // Parte 7: el id NO se extrae aquí. Navigation lo deja en el SavedStateHandle de esta
            // entrada y DetalleViewModel lo lee con la misma clave (Rutas.ARG_ID).
            DetalleScreen(onVolver = { entrada.siActiva { navController.popBackStack() } })
        }

        composable(Rutas.PELICULAS) { entrada ->
            PeliculasScreen(onVolver = { entrada.siActiva { navController.popBackStack() } })
        }
    }
}

/**
 * Ignora toques repetidos durante la animación de salida: sin esto, un doble toque en "Volver"
 * hace dos popBackStack() (salta una pantalla) y un doble toque en una fila abre dos detalles.
 */
private inline fun NavBackStackEntry.siActiva(accion: () -> Unit) {
    if (lifecycle.currentState == Lifecycle.State.RESUMED) accion()
}
