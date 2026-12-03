package com.juliana.holocron.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Tema siempre oscuro y sin color dinámico: la identidad visual no depende del fondo de pantalla.
private val HolocronColorScheme = darkColorScheme(
    primary = AmarilloHolocron,
    onPrimary = Color.Black,
    primaryContainer = AmarilloOscuro,
    onPrimaryContainer = Color.Black,
    secondary = AmarilloOscuro,
    onSecondary = Color.Black,
    background = FondoEspacio,
    onBackground = TextoClaro,
    surface = FondoEspacio,
    onSurface = TextoClaro,
    surfaceVariant = SuperficieVariante,
    onSurfaceVariant = TextoSecundario,
    surfaceContainer = SuperficieNave,
    surfaceContainerHigh = SuperficieVariante,
    error = RojoSith,
    onError = Color.Black
)

@Composable
fun HolocronTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HolocronColorScheme,
        typography = Typography,
        content = content
    )
}
