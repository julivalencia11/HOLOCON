package com.juliana.holocron.ui

import com.juliana.holocron.data.model.ErrorHolocron

/**
 * Traduce errores de dominio a mensajes amables en español.
 * Vive en ui/ porque el texto es decisión de presentación; data/ solo dice QUÉ falló.
 * No importa Retrofit ni java.io, y nunca muestra códigos HTTP al usuario.
 */
fun Throwable.aMensajeUsuario(): String = when (this) {
    // when exhaustivo sobre la sealed class: si se añade un tipo nuevo, no compila hasta darle mensaje.
    is ErrorHolocron -> when (this) {
        is ErrorHolocron.SinConexion -> "Sin conexión. Revisa tu internet e inténtalo de nuevo."
        is ErrorHolocron.NoEncontrado -> "No encontramos ese registro en el Holocrón."
        is ErrorHolocron.Servidor -> "Los archivos del Holocrón no responden en este momento. Inténtalo más tarde."
        is ErrorHolocron.Desconocido -> "Ocurrió un error inesperado. Inténtalo de nuevo."
    }
    else -> "Ocurrió un error inesperado. Inténtalo de nuevo."
}
