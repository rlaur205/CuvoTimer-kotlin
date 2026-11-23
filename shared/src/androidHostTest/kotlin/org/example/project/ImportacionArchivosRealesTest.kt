package org.example.project

import org.example.project.domain.importacion.ImportadorCSTimer
import org.example.project.domain.importacion.ImportadorTwistyTimer
import org.example.project.platform.InMemoryStorage
import org.example.project.viewmodel.RubikViewModel
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ImportacionArchivosRealesTest {

    @Test
    fun importarArchivoRealTwistyTimerDelEscritorio() {
        val file = File("/Users/ricardo/Desktop/Solves_pyra_Normal_2026-11-21_12-28.txt")
        if (!file.exists()) return

        val res = ImportadorTwistyTimer.interpretar(file.readText(Charsets.UTF_8), file.name)
        assertEquals(1, res.sesiones.size)
        assertEquals(0, res.sesionesOmitidas)
        assertEquals(0, res.tiemposOmitidos)

        val sesion = res.sesiones.first()
        assertEquals("Normal", sesion.nombre)
        assertEquals("Pyraminx", sesion.categoria)
        assertEquals(183, sesion.tiempos.size)
        assertEquals(2670, sesion.tiempos.first().milisegundos)

        val vm = RubikViewModel(storage = InMemoryStorage())
        assertEquals(1, vm.importarSesiones(res.sesiones))
        assertEquals(0, vm.importarSesiones(res.sesiones))
    }

    @Test
    fun importarArchivoRealCSTimerDelEscritorio() {
        val file = File("/Users/ricardo/Desktop/cstimer_20261121_084218.txt")
        if (!file.exists()) return

        val res = ImportadorCSTimer.interpretar(file.readText(Charsets.UTF_8))
        // 23 sesiones totales: 21 compatibles + 2 de Clock (clkwca) omitidas (1050 + 57 = 1107 tiempos)
        assertEquals(21, res.sesiones.size)
        assertEquals(2, res.sesionesOmitidas)
        assertEquals(1107, res.tiemposOmitidos)

        val totalTiempos = res.sesiones.sumOf { it.tiempos.size }
        assertTrue(totalTiempos > 26_000, "Se esperaban >26,000 solves importados, hubo $totalTiempos")

        val categorias = res.sesiones.map { it.categoria }.toSet()
        assertTrue("Pyraminx" in categorias)
        assertTrue("2x2" in categorias)
        assertTrue("3x3" in categorias)
        assertTrue("3x3 OH" in categorias)
        assertTrue("3x3 BLD" in categorias)
        assertTrue("Square 1" in categorias)
        assertTrue("FTO" in categorias)

        val vm = RubikViewModel(storage = InMemoryStorage())
        assertEquals(21, vm.importarSesiones(res.sesiones))
        // Re-importar no duplica ninguna sesión
        assertEquals(0, vm.importarSesiones(res.sesiones))
    }
}
