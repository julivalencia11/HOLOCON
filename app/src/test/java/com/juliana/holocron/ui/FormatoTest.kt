package com.juliana.holocron.ui

import org.junit.Assert.assertEquals
import org.junit.Test

/** La mitad "UI" de unknown -> Desconocido, y el formato de peso del Checkpoint 5.4. */
class FormatoTest {

    @Test
    fun nullSeMuestraComoDesconocido() {
        assertEquals("Desconocido", (null as String?).oDesconocido())
        assertEquals("Desconocido", (null as Int?).comoAltura())
        assertEquals("Desconocido", (null as Double?).comoMasa())
    }

    @Test
    fun alturaEnCm() = assertEquals("172 cm", 172.comoAltura())

    @Test
    fun masaJabbaConSeparadorDeMiles() = assertEquals("1.358 kg", 1358.0.comoMasa())

    @Test
    fun masaEnteraSinDecimales() = assertEquals("77 kg", 77.0.comoMasa())

    @Test
    fun masaDecimalConComa() = assertEquals("78,2 kg", 78.2.comoMasa())
}
