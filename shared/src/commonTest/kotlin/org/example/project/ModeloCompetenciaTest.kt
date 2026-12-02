package org.example.project

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.example.project.model.*

class ModeloCompetenciaTest {
    private fun tiempo(id: String, segundos: Double, penalizacion: PenalizacionTiempo = PenalizacionTiempo.NINGUNA) =
        Tiempo(id = id, tiempo = segundos, scramble = "R", fechaEpochMillis = 0).conPenalizacion(penalizacion)

    @Test fun categoriasYMetas() {
        assertFalse(ConfiguracionCompetencia.categorias.any { "BLD" in it })
        assertEquals(FormatoCompetencia.MO3, ConfiguracionCompetencia("6x6", listOf(1000)).formato)
        assertEquals(6234L, parsearMetaCompetencia("1:02,34"))
        assertEquals(1250L, parsearMetaCompetencia("12.5"))
        assertNull(parsearMetaCompetencia("1:60"))
        assertNull(parsearMetaCompetencia("0"))
        assertNull(parsearMetaCompetencia("99999999999999999999"))
        assertEquals("1:02.34", textoMarcaCompetencia(6234))
    }

    @Test fun promedioYDescartes() {
        val intentos = listOf(tiempo("a", 10.0), tiempo("b", 10.0), tiempo("c", 11.0), tiempo("d", 12.0), tiempo("e", 10.0, PenalizacionTiempo.DNF))
        val ronda = RondaCompetencia(0, intentos)
        assertEquals(setOf("a", "e"), ronda.descartes(FormatoCompetencia.AO5))
        assertEquals(1100L, ronda.promedio(FormatoCompetencia.AO5).centesimas)
        assertEquals(PromedioCompetencia.Dnf, RondaCompetencia(0, intentos.take(3).map { it.conPenalizacion(PenalizacionTiempo.DNF) }).promedio(FormatoCompetencia.MO3))
        assertEquals(101L, FormatoCompetencia.MO3.promedio(listOf(100, 100, 102)).centesimas)
    }

    @Test fun corteEstrictoGuiaYPersistencia() {
        val configuracion = ConfiguracionCompetencia("3x3", listOf(1000))
        val cuatro = (1..4).map { tiempo("$it", 10.0) }
        val parcial = CompetenciaSimulada(configuracion, id = "id", fechaEpochMillis = 0, rondas = listOf(RondaCompetencia(0, cuatro)))
        assertEquals(MetaUltimoIntento.Inalcanzable, parcial.metaUltimoIntento)
        val completa = parcial.copy(rondas = listOf(RondaCompetencia(0, cuatro + tiempo("5", 10.0), true)))
        assertEquals(ResultadoCompetencia.FINALISTA, completa.resultado)
        assertTrue(completa.esValida)
        val recuperada = Json.decodeFromString<CompetenciaSimulada>(Json.encodeToString(completa))
        assertEquals(completa, recuperada)
        assertFalse(recuperada.copy(rondas = listOf(RondaCompetencia(1))).esValida)
    }
}
