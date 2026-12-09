package org.example.project

import org.example.project.domain.importacion.ImportadorCSTimer
import org.example.project.domain.importacion.ImportadorTwistyTimer
import org.example.project.platform.InMemoryStorage
import org.example.project.viewmodel.RubikViewModel
import kotlin.test.Test
import kotlin.test.assertEquals

class ImportacionArchivosSinteticosTest {
    @Test
    fun importarTwistyTimerConMultiplesTiemposYDeduplicacion() {
        val contenido = List(183) {
            "\"2.67\";\"R U\";\"2026-06-14T13:57:29Z\""
        }.joinToString("\n")
        val resultado = ImportadorTwistyTimer.interpretar(contenido, "Solves_pyra_Normal_2026-11-21_12-28.txt")

        assertEquals(1, resultado.sesiones.size)
        assertEquals(0, resultado.sesionesOmitidas)
        assertEquals(0, resultado.tiemposOmitidos)
        assertEquals("Normal", resultado.sesiones.first().nombre)
        assertEquals("Pyraminx", resultado.sesiones.first().categoria)
        assertEquals(183, resultado.sesiones.first().tiempos.size)
        assertEquals(2670, resultado.sesiones.first().tiempos.first().milisegundos)

        val vm = RubikViewModel(storage = InMemoryStorage())
        assertEquals(1, vm.importarSesiones(resultado.sesiones))
        assertEquals(0, vm.importarSesiones(resultado.sesiones))
    }

    @Test
    fun importarCSTimerConMuchasSesionesYOmisiones() {
        val metadatos = (1..23).joinToString(",") { indice ->
            val tipo = if (indice <= 21) "333" else "clkwca"
            "\\\"$indice\\\":{\\\"name\\\":\\\"Sesion $indice\\\",\\\"opt\\\":{\\\"scrType\\\":\\\"$tipo\\\"}}"
        }
        val sesiones = (1..23).joinToString(",") { indice ->
            val tiempos = List(if (indice <= 21) 1250 else 10) { "[[0,10000],\"R U\",\"\",1712011019]" }
            "\"session$indice\":[${tiempos.joinToString(",")}]"
        }
        val contenido = "{\"properties\":{\"sessionData\":\"{$metadatos}\"},$sesiones}"
        val resultado = ImportadorCSTimer.interpretar(contenido)

        assertEquals(21, resultado.sesiones.size)
        assertEquals(2, resultado.sesionesOmitidas)
        assertEquals(20, resultado.tiemposOmitidos)
        assertEquals(26_250, resultado.sesiones.sumOf { it.tiempos.size })

        val vm = RubikViewModel(storage = InMemoryStorage())
        assertEquals(21, vm.importarSesiones(resultado.sesiones))
        assertEquals(0, vm.importarSesiones(resultado.sesiones))
    }
}
