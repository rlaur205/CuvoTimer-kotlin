package org.example.project

import org.example.project.domain.ResultadoPromedio
import org.example.project.domain.exportacion.exportarTextoPromedio
import org.example.project.domain.exportacion.extremosParaCompartir
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.Tiempo
import kotlin.test.Test
import kotlin.test.assertEquals

class ExportadorTextoPromedioTest {
    private fun tiempo(id: String, valor: Double, scramble: String = "") =
        Tiempo(id = id, tiempo = valor, scramble = scramble, fechaEpochMillis = 0)

    @Test
    fun comparteEnOrdenConExtremosYMultiplesDnf() {
        val tiempos = listOf(
            tiempo("uno", 12.0, "R U"),
            tiempo("dos", 15.0).conPenalizacion(PenalizacionTiempo.DNF),
            tiempo("tres", 10.0, "F2"),
            tiempo("cuatro", 11.0, "L").conPenalizacion(PenalizacionTiempo.DNF),
        )
        assertEquals(
            "1. 12.00 - R U\n2. (DNF)\n3. (10.00) - F2\n4. DNF - L\n\navg12 = DNF",
            exportarTextoPromedio(12, tiempos, ResultadoPromedio.Dnf),
        )
    }

    @Test
    fun empateDescartaDistintosIntentosComoEnIos() {
        val tiempos = listOf(tiempo("a", 10.0), tiempo("b", 10.0), tiempo("c", 10.0))
        val extremos = extremosParaCompartir(tiempos)
        assertEquals("a", extremos.mejor?.id)
        assertEquals("c", extremos.peor?.id)
        assertEquals(
            "1. (10.00)\n2. 10.00\n3. (10.00)\n\navg12 = 10.00",
            exportarTextoPromedio(12, tiempos, ResultadoPromedio.Valor(10.0)),
        )
    }
}
