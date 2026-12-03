package com.juliana.holocron.ui.detalle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.juliana.holocron.data.model.DetallePersonaje
import com.juliana.holocron.ui.comoAltura
import com.juliana.holocron.ui.comoMasa
import com.juliana.holocron.ui.components.ErrorView
import com.juliana.holocron.ui.components.HolocronTopBar
import com.juliana.holocron.ui.components.LoadingView
import com.juliana.holocron.ui.oDesconocido
import com.juliana.holocron.ui.theme.HolocronTheme

/**
 * Parte 7 (Opción D): sin parámetro id y sin LaunchedEffect. El ViewModel lee el id de la ruta
 * vía SavedStateHandle y carga en su init; la pantalla solo observa y reporta "Reintentar".
 */
@Composable
fun DetalleScreen(
    onVolver: () -> Unit,
    viewModel: DetalleViewModel = viewModel(factory = DetalleViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val titulo = (state as? DetalleUiState.Success)?.detalle?.nombre ?: "Detalle"

    Scaffold(topBar = { HolocronTopBar(titulo = titulo, onVolver = onVolver) }) { padding ->
        val modifier = Modifier.padding(padding)
        when (val s = state) {
            DetalleUiState.Loading -> LoadingView(modifier)
            is DetalleUiState.Success -> ContenidoDetalle(s.detalle, modifier)
            is DetalleUiState.Error -> ErrorView(s.mensaje, viewModel::reintentar, modifier)
        }
    }
}

@Composable
private fun ContenidoDetalle(detalle: DetallePersonaje, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = detalle.nombre,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // null -> "Desconocido" ocurre aquí (presentación); el mapper ya convirtió "unknown" en null.
                Dato("Altura", detalle.alturaCm.comoAltura())
                Dato("Peso", detalle.masaKg.comoMasa())
                Dato("Año de nacimiento", detalle.anioNacimiento.oDesconocido())
                Dato("Género", detalle.genero.oDesconocido())
                Dato("Planeta natal", detalle.planetaNatal.oDesconocido())
            }
        }
        Text(
            text = "Películas (${detalle.peliculas.size})",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        detalle.peliculas.forEach { titulo -> Text("• $titulo") }
    }
}

@Composable
private fun Dato(etiqueta: String, valor: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(etiqueta, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(valor, fontWeight = FontWeight.SemiBold)
    }
}

@Preview
@Composable
private fun ContenidoDetallePreview() {
    HolocronTheme {
        ContenidoDetalle(
            DetallePersonaje(
                id = 16, nombre = "Jabba Desilijic Tiure", alturaCm = 175, masaKg = 1358.0,
                anioNacimiento = "600BBY", genero = "hermaphrodite", planetaNatal = null,
                peliculas = listOf("A New Hope", "Return of the Jedi")
            )
        )
    }
}
