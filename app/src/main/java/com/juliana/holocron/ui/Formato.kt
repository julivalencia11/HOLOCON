package com.juliana.holocron.ui

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols

/**
 * Segunda mitad de "unknown" -> "Desconocido": el mapper (data/) ya convirtió "unknown" en null;
 * aquí la UI decide CÓMO se muestra ese null. Es presentación, no limpieza de datos.
 */
const val DESCONOCIDO = "Desconocido"

fun String?.oDesconocido(): String = this ?: DESCONOCIDO

fun Int?.comoAltura(): String = this?.let { "$it cm" } ?: DESCONOCIDO

/** 1358.0 -> "1.358 kg", 78.2 -> "78,2 kg", 77.0 -> "77 kg", null -> "Desconocido". */
fun Double?.comoMasa(): String = this?.let { "${formatearNumero(it)} kg" } ?: DESCONOCIDO

// Separadores fijos (no dependen del idioma del teléfono): resultado predecible en pruebas.
private fun formatearNumero(valor: Double): String {
    val simbolos = DecimalFormatSymbols().apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }
    return DecimalFormat("#,##0.#", simbolos).format(valor)
}
