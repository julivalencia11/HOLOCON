package com.juliana.holocron

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.juliana.holocron.ui.navigation.HolocronNavHost
import com.juliana.holocron.ui.theme.HolocronTheme

/** Solo monta el tema y la navegación. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // El tema es siempre oscuro: forzamos iconos claros en las barras del sistema.
        // Sin esto, con el teléfono en modo claro la hora y la batería salen oscuras sobre fondo oscuro.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            HolocronTheme {
                HolocronNavHost()
            }
        }
    }
}
