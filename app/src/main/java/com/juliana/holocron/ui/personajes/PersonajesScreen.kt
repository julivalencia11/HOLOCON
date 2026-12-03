package com.juliana.holocron.ui.personajes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.juliana.holocron.data.model.Personaje
import com.juliana.holocron.ui.components.EmptyView
import com.juliana.holocron.ui.components.ErrorView
import com.juliana.holocron.ui.components.HolocronTopBar
import com.juliana.holocron.ui.components.LoadingView
import com.juliana.holocron.ui.oDesconocido

/**
 * Observa el estado y envía eventos. No llama al Repository, no hace try/catch,
 * no ordena ni filtra: solo dibuja lo que el ViewModel decidió.
 */
@Composable
fun PersonajesScreen(
    onPersonajeClick: (Int) -> Unit,
    onVolver: () -> Unit,
    viewModel: PersonajesViewModel = viewModel(factory = PersonajesViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // Estado de un elemento de UI (lo que se está escribiendo): puede vivir aquí.
    var texto by rememberSaveable { mutableStateOf("") }

    Scaffold(topBar = { HolocronTopBar(titulo = "Personajes", onVolver = onVolver) }) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // La barra está FUERA del when, visible también en Empty y Error.
            BarraBusqueda(
                texto = texto,
                onTextoChange = { texto = it },
                onBuscar = { viewModel.buscar(texto) }
            )

            when (val s = state) {
                PersonajesUiState.Loading -> LoadingView()
                is PersonajesUiState.Success -> ListaPersonajes(
                    estado = s,
                    onPersonajeClick = onPersonajeClick,
                    onCargarMas = viewModel::cargarMas
                )
                is PersonajesUiState.Empty -> EmptyView(
                    mensaje = "Ningún registro del Holocrón coincide con «${s.consulta}»"
                )
                is PersonajesUiState.Error -> ErrorView(
                    mensaje = s.mensaje,
                    onReintentar = viewModel::reintentar
                )
            }
        }
    }
}

@Composable
private fun BarraBusqueda(texto: String, onTextoChange: (String) -> Unit, onBuscar: () -> Unit) {
    val focusManager = LocalFocusManager.current
    val buscarYOcultarTeclado = {
        focusManager.clearFocus()
        onBuscar()
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = texto,
            onValueChange = onTextoChange,
            modifier = Modifier.weight(1f),
            singleLine = true,
            placeholder = { Text("Buscar por nombre") },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { buscarYOcultarTeclado() })
        )
        Button(onClick = buscarYOcultarTeclado) { Text("Buscar") }
    }
}

@Composable
private fun ListaPersonajes(
    estado: PersonajesUiState.Success,
    onPersonajeClick: (Int) -> Unit,
    onCargarMas: () -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        // key = id real (de la URL): estable aunque la lista crezca; nunca la posición.
        items(estado.personajes, key = { it.id }) { personaje ->
            FilaPersonaje(personaje = personaje, onClick = { onPersonajeClick(personaje.id) })
            HorizontalDivider()
        }
        item(key = "pie") {
            PieDeLista(estado = estado, onCargarMas = onCargarMas)
        }
    }
}

@Composable
private fun FilaPersonaje(personaje: Personaje, onClick: () -> Unit) {
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        headlineContent = { Text(personaje.nombre) },
        supportingContent = { Text("Género: ${personaje.genero.oDesconocido()}") }
    )
}

/** Pie: error de paginación > cargando > botón "Cargar más". Sin más páginas, desaparece. */
@Composable
private fun PieDeLista(estado: PersonajesUiState.Success, onCargarMas: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        when {
            estado.errorPaginacion != null -> Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(estado.errorPaginacion, color = MaterialTheme.colorScheme.error)
                OutlinedButton(onClick = onCargarMas) { Text("Reintentar") }
            }
            estado.cargandoMas -> CircularProgressIndicator(modifier = Modifier.size(32.dp))
            estado.hayMas -> Button(onClick = onCargarMas) { Text("Cargar más") }
        }
    }
}
