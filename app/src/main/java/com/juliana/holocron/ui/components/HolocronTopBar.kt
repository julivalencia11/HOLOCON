package com.juliana.holocron.ui.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.style.TextOverflow

/**
 * Barra superior común. Si onVolver != null muestra el botón "Volver" (todas menos Home).
 * Usa texto en vez de icono para no añadir la dependencia material-icons.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HolocronTopBar(titulo: String, onVolver: (() -> Unit)? = null) {
    TopAppBar(
        title = { Text(titulo, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        navigationIcon = {
            if (onVolver != null) {
                TextButton(onClick = onVolver) { Text("← Volver") }
            }
        }
    )
}
