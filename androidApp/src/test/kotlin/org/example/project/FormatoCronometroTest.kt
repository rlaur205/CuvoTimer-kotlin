package org.example.project

import kotlin.test.Test
import kotlin.test.assertEquals
import org.example.project.domain.tiempoCompactoCronometro
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.Tiempo

class FormatoCronometroTest {
    @Test
    fun quitaDecimalesDesdeElPrimerMinutoEnLosResumenes() {
        val casos = mapOf(
            "0.19" to "0.19",
            "59.99" to "59.99",
            "1:00.00" to "1:00",
            "1:15.00" to "1:15",
            "1:38,28 (+2)" to "1:38 (+2)",
            "1:38٫28" to "1:38",
            "59,99" to "59,99",
            "3:32.74" to "3:32",
            "15:25.789" to "15:25",
            "1:02.05+" to "1:02+",
            "DNF" to "DNF",
            "—" to "—",
            "1:02" to "1:02",
        )
        casos.forEach { (completo, abreviado) ->
            assertEquals(abreviado, tiempoCompactoCronometro(completo), completo)
        }
    }

    @Test
    fun conservaElMasDosCuandoLaPenalizacionSuperaElMinuto() {
        val tiempo = Tiempo(tiempo = 59.50, scramble = "", fechaEpochMillis = 0)
            .conPenalizacion(PenalizacionTiempo.MAS_DOS)
        assertEquals("1:01.50+", tiempo.texto(largo = false))
        assertEquals("1:01+", tiempoCompactoCronometro(tiempo.texto(largo = false)))
    }
}
