package com.juliana.holocron

import android.app.Application
import com.juliana.holocron.di.AppContainer

/**
 * Vive mientras viva el proceso: el AppContainer (y su Repository) se crea una sola vez
 * y sobrevive a rotaciones y cambios de pantalla. Registrada en el manifest con android:name.
 */
class HolocronApp : Application() {
    val container = AppContainer()
}
