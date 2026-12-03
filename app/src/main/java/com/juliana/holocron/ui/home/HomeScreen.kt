package com.juliana.holocron.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.juliana.holocron.ui.theme.HolocronTheme

/** Pantalla sin red: solo emite eventos de navegación hacia arriba (no conoce el NavController). */
@Composable
fun HomeScreen(onPersonajes: () -> Unit, onPeliculas: () -> Unit) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
        ) {
            Text(
                text = "Holocrón Galáctico",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Archivos de la galaxia, cortesía de SWAPI",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Button(onClick = onPersonajes, modifier = Modifier.fillMaxWidth()) { Text("Personajes") }
            OutlinedButton(onClick = onPeliculas, modifier = Modifier.fillMaxWidth()) { Text("Películas") }
        }
    }
}

@Preview
@Composable
private fun HomeScreenPreview() {
    HolocronTheme { HomeScreen(onPersonajes = {}, onPeliculas = {}) }
}
