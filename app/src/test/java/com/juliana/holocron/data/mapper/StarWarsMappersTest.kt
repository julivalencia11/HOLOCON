package com.juliana.holocron.data.mapper

import com.juliana.holocron.data.remote.dto.PageDto
import com.juliana.holocron.data.remote.dto.PeliculaDto
import com.juliana.holocron.data.remote.dto.PersonajeDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * El Checkpoint 3.4 como pruebas JUnit (corren en la JVM, sin emulador).
 * Ejecutar: ./gradlew :app:testDebugUnitTest
 */
class StarWarsMappersTest {

    // ---- Tabla del Checkpoint 3.4 ----

    @Test
    fun idDesdeUrl_personaje1() = assertEquals(1, "https://swapi.dev/api/people/1/".idDesdeUrl())

    @Test
    fun idDesdeUrl_planeta10() = assertEquals(10, "https://swapi.dev/api/planets/10/".idDesdeUrl())

    @Test
    fun aDoubleONull_conComaDeMiles() = assertEquals(1358.0, "1,358".aDoubleONull())

    @Test
    fun aDoubleONull_unknownEsNull() = assertNull("unknown".aDoubleONull())

    // ---- Casos extra ----

    @Test
    fun aDoubleONull_decimal() = assertEquals(78.2, "78.2".aDoubleONull())

    @Test
    fun aDoubleONull_naEsNull() = assertNull("n/a".aDoubleONull())

    @Test
    fun aIntONull_alturaUnknownEsNull() = assertNull("unknown".aIntONull())

    @Test
    fun idDesdeUrl_espejoYSinBarraFinal() {
        assertEquals(4, "https://swapi.py4e.com/api/films/4/".idDesdeUrl())
        assertEquals(4, "https://swapi.dev/api/films/4".idDesdeUrl())
    }

    @Test
    fun limpioONull_valoresDesconocidos() {
        assertNull("unknown".limpioONull())
        assertNull("n/a".limpioONull())
        assertNull("  ".limpioONull())
        assertEquals("19BBY", "19BBY".limpioONull())
    }

    @Test
    fun toDetalle_planetaYAnioUnknownQuedanNull() {
        val dto = personajeDto(
            url = "https://swapi.dev/api/people/12/",
            mass = "unknown",
            birthYear = "unknown",
            gender = "n/a"
        )
        val detalle = dto.toDetalle(planeta = "unknown", peliculas = listOf("A New Hope"))

        assertEquals(12, detalle.id)
        assertNull(detalle.masaKg)
        assertNull(detalle.anioNacimiento)
        assertNull(detalle.genero)
        assertNull(detalle.planetaNatal)   // planeta 28 se llama literalmente "unknown"
        assertEquals(listOf("A New Hope"), detalle.peliculas)
    }

    @Test
    fun toDetalle_datosLimpios() {
        val detalle = personajeDto().toDetalle(planeta = "Tatooine", peliculas = emptyList())
        assertEquals(172, detalle.alturaCm)
        assertEquals(77.0, detalle.masaKg)
        assertEquals("19BBY", detalle.anioNacimiento)
        assertEquals("male", detalle.genero)
        assertEquals("Tatooine", detalle.planetaNatal)
    }

    @Test
    fun toPaginaPersonajes_idDesdeUrlNoDesdePosicion() {
        // people/17 no existe: el personaje en la posición 16 de la página 2 es el id 18.
        val pagina = PageDto(
            count = 82,
            next = "https://swapi.dev/api/people/?page=3",
            previous = null,
            results = listOf(
                personajeDto(url = "https://swapi.dev/api/people/16/"),
                personajeDto(url = "https://swapi.dev/api/people/18/")
            )
        ).toPaginaPersonajes()

        assertEquals(listOf(16, 18), pagina.personajes.map { it.id })
        assertTrue(pagina.hayMas)
    }

    @Test
    fun toPaginaPersonajes_ultimaPaginaNoHayMas() {
        val pagina = PageDto<PersonajeDto>(count = 0, next = null, previous = null, results = emptyList())
            .toPaginaPersonajes()
        assertFalse(pagina.hayMas)
        assertTrue(pagina.personajes.isEmpty())
    }

    @Test
    fun toPelicula_mapeaEpisodioEId() {
        val pelicula = PeliculaDto(
            title = "A New Hope",
            episodeId = 4,
            director = "George Lucas",
            releaseDate = "1977-05-25",
            url = "https://swapi.dev/api/films/1/"
        ).toPelicula()
        assertEquals(1, pelicula.id)        // id de la URL...
        assertEquals(4, pelicula.episodio)  // ...distinto del número de episodio
    }

    private fun personajeDto(
        url: String = "https://swapi.dev/api/people/1/",
        mass: String = "77",
        birthYear: String = "19BBY",
        gender: String = "male"
    ) = PersonajeDto(
        name = "Luke Skywalker",
        height = "172",
        mass = mass,
        birthYear = birthYear,
        gender = gender,
        homeworld = "https://swapi.dev/api/planets/1/",
        films = emptyList(),
        url = url
    )
}
