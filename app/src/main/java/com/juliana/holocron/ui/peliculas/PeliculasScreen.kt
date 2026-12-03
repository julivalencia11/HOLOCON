package com.juliana.holocron.ui.peliculas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.juliana.holocron.data.model.Pelicula
import com.juliana.holocron.ui.components.ErrorView
import com.juliana.holocron.ui.components.HolocronTopBar
import com.juliana.holocron.ui.components.LoadingView

@Composable
fun PeliculasScreen(
    onVolver: () -> Unit,
    viewModel: PeliculasViewModel = viewModel(factory = PeliculasViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(topBar = { HolocronTopBar(titulo = "Películas", onVolver = onVolver) }) { padding ->
        val modifier = Modifier.padding(padding)
        when (val s = state) {
            PeliculasUiState.Loading -> LoadingView(modifier)
            is PeliculasUiState.Error -> ErrorView(s.mensaje, viewModel::reintentar, modifier)
            is PeliculasUiState.Success -> LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Se dibujan en el orden recibido: el Repository ya ordenó por episodio.
                items(s.peliculas, key = { it.id }) { pelicula -> TarjetaPelicula(pelicula) }
            }
        }
    }
}

@Composable
private fun TarjetaPelicula(pelicula: Pelicula) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Episodio ${pelicula.episodio} — ${pelicula.titulo}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Text("Director: ${pelicula.director}")
            Text(
                text = "Estreno: ${pelicula.fechaEstreno}",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
