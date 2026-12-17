package org.example.project

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.example.project.domain.Generador3x3
import org.example.project.domain.Generadores6x6y7x7
import org.example.project.domain.Generadores5x5Megaminx
import org.example.project.domain.GeneradorPyraminx
import org.example.project.domain.NativeScramblers
import org.example.project.domain.NxNCubeState
import org.example.project.domain.PyraminxState
import org.example.project.domain.ScrambleGenerator
import org.example.project.domain.SkewbState
import java.io.File
import java.util.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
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

    @Test
    fun tresPorTresProduceCienEstadosValidosSinGirosRedundantes() {
        val generador = Generador3x3(tablas3x3())
        val azar = Random(20261216L)
        val giros = "RLUDFB".flatMap { cara -> listOf("", "2", "'").map { cara + it } }
        fun estado(texto: String): List<Int> {
            val cubo = NxNCubeState(3)
            assertTrue(cubo.applyScramble(texto), texto)
            return cubo.faces.flatMap { it.asList() }
        }

        val faciles = (giros + "").map(::estado).toSet()
        assertEquals(19, faciles.size)
        val estados = mutableSetOf<List<Int>>()
        repeat(100) {
            val texto = generador.generar(azar)
            val tokens = texto.split(' ')
            assertTrue(tokens.all { it in giros }, texto)
            assertTrue(tokens.zipWithNext().none { (a, b) -> a[0] == b[0] }, texto)
            val ejes = tokens.map { "RLUDFB".indexOf(it[0]) / 2 }
            assertTrue(ejes.windowed(3).none { (a, b, c) -> a == b && b == c }, texto)
            val aplicado = estado(texto)
            assertFalse(aplicado in faciles, texto)
            assertTrue(estados.add(aplicado), texto)
        }
    }

    @Test
    fun tresPorTresPropagaLaCancelacionDuranteLaBusqueda() {
        val generador = Generador3x3(tablas3x3())
        var comprobaciones = 0
        assertFailsWith<CancellationException> {
            generador.generar(Random(42L)) {
                if (++comprobaciones == 2) throw CancellationException()
            }
        }
    }

    @Test
    fun cincoPorCincoYMegaminxConservanFormatoYSePuedenAplicar() {
        val tablas = File("src/main/assets/native-scrambles/tablas-5x5-megaminx.bin")
        val generador = Generadores5x5Megaminx(tablas.readBytes())
        val azar = Random(20261216L)
        val giros5x5 = Regex("[RLUDFB]w?(2|')?")
        val filaMegaminx = Regex("(R(\\+\\+|--) D(\\+\\+|--) ){5}U'?")

        val giroMegaminx = assertNotNull(generador.estadoMegaminx("R++"))
        assertEquals(9, giroMegaminx.stickers[0])
        assertEquals(10, giroMegaminx.stickers[3 * 11 + 3])
        assertNotNull(generador.estadoMegaminx("R++ D-- U′"))
        assertNull(generador.estadoMegaminx("R++ D-- U′ inválido"))

        repeat(100) {
            val mezcla5x5 = generador.generar5x5(azar)
            val giros = mezcla5x5.split(' ')
            assertEquals(60, giros.size)
            assertTrue(giros.all(giros5x5::matches), mezcla5x5)
            val estado = NxNCubeState(5)
            assertTrue(estado.applyScramble(mezcla5x5))
            assertFalse(estado.faces.all { cara -> cara.all { it == cara.first() } })

            val mezclaMegaminx = generador.generarMegaminx(azar)
            val filas = mezclaMegaminx.lines()
            assertEquals(7, filas.size)
            assertTrue(filas.all(filaMegaminx::matches), mezclaMegaminx)
            assertTrue(filas.all { it.endsWith("D++ U") || it.endsWith("D-- U'") }, mezclaMegaminx)
            assertNotNull(generador.estadoMegaminx(mezclaMegaminx))
            assertEquals(mezclaMegaminx, Generadores5x5Megaminx.filasMegaminx(filas.joinToString(" ")))
        }
    }

    @Test
    fun seisYSieteConservanLaLongitudYElOrdenDeCapasDelOriginal() {
        val tablas = File("src/main/assets/native-scrambles/tablas-6x6-7x7.bin")
        val generador = Generadores6x6y7x7(tablas.readBytes())
        val azar = Random(20261216L)
        val notacion = Regex("([RLUDFB]w?|3[RLUDFB]w)(2|')?")

        for (n in 6..7) {
            val cubo = if (n == 6) Generadores6x6y7x7.Cubo.SEIS else Generadores6x6y7x7.Cubo.SIETE
            val estados = mutableSetOf<List<Int>>()
            val carasTresCapas = mutableSetOf<Char>()
            repeat(100) {
                val mezcla = generador.generar(cubo, azar)
                val giros = mezcla.split(' ')
                assertEquals(if (n == 6) 80 else 100, giros.size)
                val bloques = mutableListOf<MutableList<Int>>()
                var ejeAnterior = -1
                for (giro in giros) {
                    assertTrue(notacion.matches(giro), giro)
                    val cara = giro.first { it.isLetter() }
                    val ancho = if (giro.startsWith('3')) 3 else if ('w' in giro) 2 else 1
                    if (ancho == 3) carasTresCapas.add(cara)
                    val posicion = "RLUDFB".indexOf(cara)
                    val eje = posicion / 2
                    if (eje != ejeAnterior) bloques.add(mutableListOf())
                    bloques.last().add(if (posicion % 2 == 0) ancho else 7 - ancho)
                    ejeAnterior = eje
                }
                assertTrue(bloques.all { capas ->
                    capas.zipWithNext().all { (a, b) -> a < b } ||
                        capas.zipWithNext().all { (a, b) -> a > b }
                }, mezcla)
                val estado = NxNCubeState(n)
                assertTrue(estado.applyScramble(mezcla))
                assertFalse(estado.faces.all { cara -> cara.all { it == cara.first() } })
                assertTrue(estados.add(estado.faces.flatMap { it.asList() }))
            }
            assertEquals((if (n == 6) "RUF" else "RLUDFB").toSet(), carasTresCapas)
        }
    }

    @Test
    fun pyraminxDescartaElEstadoResueltoYConservaLaLongitudOptimaConPuntas() {
        val tablas = File("src/main/assets/native-scrambles/tablas-pyraminx.bin")
        val generador = GeneradorPyraminx(tablas.readBytes())
        // Primero se intenta el estado resuelto, luego uno de distancia 5 de cuerpo y 2 de puntas.
        val muestras = listOf(0, 0, 0, 0, 0, 350_575, 1, 0, 0, 2).iterator()
        val azar = object : Random(42L) {
            override fun nextInt(bound: Int): Int =
                if (muestras.hasNext()) muestras.next() else super.nextInt(bound)
        }

        val mezcla = generador.generar(azar)
        val giros = mezcla.split(' ')
        assertEquals(7, giros.size)
        val cuerpo = giros.take(5)
        assertTrue(cuerpo.all { it.matches(Regex("[ULRB]'?")) }, mezcla)
        assertTrue(cuerpo.zipWithNext().none { (a, b) -> a[0] == b[0] }, mezcla)
        assertEquals(listOf("u", "b'"), giros.drop(5))
        assertTrue(PyraminxState().applyScramble(mezcla), mezcla)
    }

    private fun tablas3x3(): ByteArray = File("src/main/assets/native-scrambles/tablas-3x3.bin").readBytes()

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
