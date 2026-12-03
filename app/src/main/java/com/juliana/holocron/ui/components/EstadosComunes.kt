package com.juliana.holocron.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.juliana.holocron.ui.theme.HolocronTheme

/*
 * Componentes de estado reutilizados por TODAS las pantallas que consumen red.
 * Solo dibujan lo que reciben: no conocen ViewModels ni Repository.
 */

@Composable
fun LoadingView(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun ErrorView(mensaje: String, onReintentar: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {
        Text(
            text = mensaje,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center
        )
        Button(onClick = onReintentar) { Text("Reintentar") }
    }
}

@Composable
fun EmptyView(mensaje: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = mensaje,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
    }
}

// ---------- Previews (Checkpoint 5.1) ----------

@Preview(showBackground = true, backgroundColor = 0xFF0B0B10)
@Composable
private fun LoadingViewPreview() {
    HolocronTheme { Surface { LoadingView() } }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0B10)
@Composable
private fun ErrorViewPreview() {
    HolocronTheme {
        Surface { ErrorView(mensaje = "Sin conexión. Revisa tu internet e inténtalo de nuevo.", onReintentar = {}) }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0B10)
@Composable
private fun EmptyViewPreview() {
    HolocronTheme {
        Surface { EmptyView(mensaje = "Ningún registro del Holocrón coincide con «xyz»") }
    }
}
