package org.example.project.salas

import kotlinx.serialization.json.Json
import org.example.project.domain.formatoPromedio
import org.junit.Test
import kotlin.test.assertEquals

class PromediosSalaTest {
    private val jugador = JugadorRondaSala("id", "Jugador", "finished")

    private fun detalle(vararg resultados: ResultadoHistorialSala, categoria: String = "3x3", completo: Boolean = true) =
        DetalleJugadorSala(jugador, resultados.toList(), completo = completo, categoria = categoria)

    @Test fun ejemploDeLaGuiaTruncaAmbosPromediosA1456() {
        val datos = detalle(
            ResultadoHistorialSala(1, 13_520), ResultadoHistorialSala(2, 12_480),
            ResultadoHistorialSala(3, null), ResultadoHistorialSala(4, 14_000),
            ResultadoHistorialSala(5, 15_520), ResultadoHistorialSala(6, 14_180),
        )
        val promedios = calcularPromediosSala(datos)
        assertEquals("14.56", formatoPromedio(promedios.mo3))
        assertEquals("14.56", formatoPromedio(promedios.ao5))
    }

    @Test fun ventanasInsuficientesYLecturaIncompleta() {
        val datos = detalle(ResultadoHistorialSala(1, 12_000), ResultadoHistorialSala(2, 13_000))
        assertEquals("—", formatoPromedio(calcularPromediosSala(datos).mo3))
        assertEquals("—", formatoPromedio(calcularPromediosSala(datos).ao5))
        val parcial = datos.copy(resultados = datos.resultados + ResultadoHistorialSala(3, 14_000), completo = false)
        assertEquals("13.00", formatoPromedio(calcularPromediosSala(parcial).mo3))
        assertEquals("—", formatoPromedio(calcularPromediosSala(parcial).ao5))
        val cinco = parcial.copy(resultados = parcial.resultados + listOf(ResultadoHistorialSala(4, 15_000), ResultadoHistorialSala(5, 16_000)))
        assertEquals("15.00", formatoPromedio(calcularPromediosSala(cinco).mo3))
        assertEquals("14.00", formatoPromedio(calcularPromediosSala(cinco).ao5))
    }

    @Test fun dnfEnMo3YUnoODosDnfEnAo5() {
        val base = listOf(ResultadoHistorialSala(1, 10_000), ResultadoHistorialSala(2, 11_000),
            ResultadoHistorialSala(3, 12_000), ResultadoHistorialSala(4, 13_000), ResultadoHistorialSala(5, null))
        val uno = calcularPromediosSala(detalle(*base.toTypedArray()))
        assertEquals("DNF", formatoPromedio(uno.mo3))
        assertEquals("12.00", formatoPromedio(uno.ao5))
        val dos = calcularPromediosSala(detalle(*(base.drop(1) + ResultadoHistorialSala(6, null)).toTypedArray()))
        assertEquals("DNF", formatoPromedio(dos.ao5))
    }

    @Test fun filtraCategoriaYAdmiteCategoriaAntiguaNulaOAusente() {
        val ausente = Json.decodeFromString<ResultadoHistorialSala>("""{"roundNumber":1,"milliseconds":10000}""")
        val nula = Json.decodeFromString<ResultadoHistorialSala>("""{"roundNumber":2,"milliseconds":12000,"category":null}""")
        val datos = detalle(ausente, nula, ResultadoHistorialSala(3, 50_000, "4x4"), ResultadoHistorialSala(4, 14_000))
        assertEquals("12.00", formatoPromedio(calcularPromediosSala(datos).mo3))
        assertEquals("—", formatoPromedio(calcularPromediosSala(datos).ao5))
        assertEquals(10_000L, datos.mejorMilliseconds)
    }
}
