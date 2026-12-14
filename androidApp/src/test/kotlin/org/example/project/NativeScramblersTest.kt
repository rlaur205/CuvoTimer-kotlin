package org.example.project

import kotlinx.coroutines.test.runTest
import org.example.project.domain.NativeScramblers
import org.example.project.domain.NxNCubeState
import org.example.project.domain.ScrambleGenerator
import org.example.project.domain.SkewbState
import java.util.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NativeScramblersTest {

    @Test
    fun modelos2x2YSkewbTienenEstadosYFacilesExactos() {
        val m2 = NativeScramblers.modelo2x2
        assertEquals(5040, m2.tablaA.size)
        assertEquals(729, m2.tablaB.size)
        assertEquals(3_674_160, m2.tablaA.size * m2.tablaB.size)
        assertEquals(385, m2.cantidadFaciles)

        val ms = NativeScramblers.modeloSkewb
        assertEquals(360, ms.tablaA.size)
        assertEquals(8748, ms.tablaB.size)
        assertEquals(3_149_280, ms.tablaA.size * ms.tablaB.size)
        assertEquals(71_625, ms.cantidadFaciles)
    }

    @Test
    fun pruebaRapidaEquivalentePara2x2YSkewb() {
        val azar = Random(20261214L)
        verificarCienMezclas(
            nombre = "2x2",
            modelo = NativeScramblers.modelo2x2,
            caras = "URF",
            generar = { NativeScramblers.generar2x2(azar) },
            mapearInterno = { it },
            simular = { NxNCubeState(2).applyScramble(it) },
        )
        verificarCienMezclas(
            nombre = "Skewb",
            modelo = NativeScramblers.modeloSkewb,
            caras = "URLB",
            generar = { NativeScramblers.generarSkewb(azar) },
            mapearInterno = { NativeScramblers.coordenadasSkewb(it) },
            simular = { SkewbState().applyScramble(it) },
        )
    }

    @Test
    fun scrambleGeneratorGenera2x2YSkewbNativosSinWebView() = runTest {
        val s2 = ScrambleGenerator.generar("2x2")
        val ss = ScrambleGenerator.generar("Skewb")
        assertTrue(s2.split(" ").size in 9..11)
        assertTrue(ss.split(" ").size in 9..11)
        assertTrue(NxNCubeState(2).applyScramble(s2))
        assertTrue(SkewbState().applyScramble(ss))
    }

    private fun verificarCienMezclas(
        nombre: String,
        modelo: NativeScramblers.Modelo,
        caras: String,
        generar: () -> String,
        mapearInterno: (List<String>) -> List<String>,
        simular: (String) -> Boolean,
    ) {
        val indices = modelo.giros.withIndex().associate { (i, g) -> g to i }
        val primero = HashMap<Char, Int>()
        val ultimo = HashMap<Char, Int>()
        val ancho = modelo.tablaB.size

        repeat(100) {
            val texto = generar()
            assertTrue(simular(texto), "$nombre: simulador rechazó $texto")
            val giros = texto.split(' ')
            assertTrue(giros.size in 9..11, "$nombre: longitud inválida en $texto")
            assertTrue(giros.all { it in indices }, "$nombre: notación inválida en $texto")
            assertTrue(
                giros.zipWithNext().none { (a, b) -> a[0] == b[0] },
                "$nombre: eje repetido en $texto",
            )

            var a = 0
            var b = 0
            for (g in mapearInterno(giros)) {
                val i = indices.getValue(g)
                a = modelo.tablaA[a][i]
                b = modelo.tablaB[b][i]
            }
            assertFalse(modelo.faciles.get(a * ancho + b), "$nombre: por debajo de mínimo WCA en $texto")

            val c0 = giros.first()[0]
            val cN = giros.last()[0]
            primero[c0] = (primero[c0] ?: 0) + 1
            ultimo[cN] = (ultimo[cN] ?: 0) + 1
        }

        val esperado = 100.0 / caras.length
        for ((extremo, conteo) in listOf("inicio" to primero, "final" to ultimo)) {
            val chi = caras.sumOf { cara ->
                val obs = (conteo[cara] ?: 0).toDouble()
                (obs - esperado) * (obs - esperado) / esperado
            }
            assertTrue(caras.all { (conteo[it] ?: 0) > 0 }, "$nombre: cara faltante en $extremo: $conteo")
            assertTrue(chi <= 16.0, "$nombre: distribución sesgada en $extremo ($chi): $conteo")
        }
    }
}
