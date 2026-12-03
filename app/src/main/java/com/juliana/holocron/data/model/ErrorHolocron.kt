package com.juliana.holocron.data.model

/**
 * Errores de dominio. El Repository traduce IOException/HttpException a estos
 * tipos para que la capa de UI NUNCA tenga que importar Retrofit ni java.io.
 * Se conserva la causa original para depurar en Logcat.
 */
sealed class ErrorHolocron(mensaje: String, causa: Throwable?) : Exception(mensaje, causa) {

    /** Sin internet, DNS caído, timeout (IOException). */
    class SinConexion(causa: Throwable? = null) : ErrorHolocron("Sin conexión", causa)

    /** HTTP 404: id inexistente (p. ej. people/17/) o página fuera de rango. */
    class NoEncontrado(causa: Throwable? = null) : ErrorHolocron("Recurso no encontrado", causa)

    /** Cualquier otro código HTTP (5xx, 429...). El código es para logs, no para el usuario. */
    class Servidor(val codigo: Int, causa: Throwable? = null) : ErrorHolocron("HTTP $codigo", causa)

    /** JSON inesperado, URL malformada, etc. */
    class Desconocido(causa: Throwable? = null) : ErrorHolocron("Error desconocido", causa)
}
