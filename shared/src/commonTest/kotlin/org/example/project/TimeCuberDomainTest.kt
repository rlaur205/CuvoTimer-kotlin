package org.example.project

import org.example.project.domain.NxNCubeState
import org.example.project.domain.PyraminxState
import org.example.project.domain.ResultadoPromedio
import org.example.project.domain.ScrambleGenerator
import org.example.project.domain.SkewbState
import org.example.project.domain.Square1State
import org.example.project.domain.avg
import org.example.project.domain.desviacion
import org.example.project.domain.formatoPromedio
import org.example.project.domain.formatoTiempo
import org.example.project.domain.mediaTotal
import org.example.project.domain.mejorTiempo
import org.example.project.domain.mo3
import org.example.project.domain.pbAvg
import org.example.project.domain.peorTiempo
import org.example.project.model.Orden
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.PuzzleCatalog
import org.example.project.model.Tiempo
import org.example.project.platform.InMemoryStorage
import org.example.project.viewmodel.RubikViewModel
import kotlin.math.abs
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class TimeCuberDomainTest {

    private fun t(seg: Double, pen: PenalizacionTiempo = PenalizacionTiempo.NINGUNA) = Tiempo(
        tiempo = seg,
        scramble = "R U R' U'",
        fechaEpochMillis = 1_760_000_000_000L,
        categoria = "3x3",
    ).conPenalizacion(pen)

    @Test
    fun formatoTiempoYPenalizaciones() {
        assertEquals("14.230", formatoTiempo(14.23))
        assertEquals("1:05.040", formatoTiempo(65.04))
        assertEquals("14.23", t(14.23).texto(largo = false))
        assertEquals("16.23+", t(14.23, PenalizacionTiempo.MAS_DOS).texto(largo = false))
        assertEquals("16.23(+2)", t(14.23, PenalizacionTiempo.MAS_DOS).texto(largo = true))
        assertEquals("DNF", t(14.23, PenalizacionTiempo.DNF).texto(largo = false))
        assertEquals("14.23(DNF)", t(14.23, PenalizacionTiempo.DNF).texto(largo = true))
    }

    @Test
    fun estadisticasConPenalizacionesYCasosLimite() {
        // Ejemplo exacto del informe de TimeCuber: 12.00, 13.00, 14.00, DNF, 16.00(+2 => 18.00)
        val tiempos = listOf(
            t(12.0),
            t(13.0),
            t(14.0),
            t(15.0, PenalizacionTiempo.DNF),
            t(16.0, PenalizacionTiempo.MAS_DOS),
        )
        assertEquals("15.00", formatoPromedio(avg(tiempos, 5)))
        assertEquals(ResultadoPromedio.Dnf, mo3(tiempos))
        assertEquals("12.00", mejorTiempo(tiempos)?.texto(largo = true))
        assertEquals("18.00(+2)", peorTiempo(tiempos)?.texto(largo = true))
        assertEquals("14.25", formatoPromedio(mediaTotal(tiempos)))
        assertNotEquals("—", desviacion(tiempos))

        // Dos DNFs en Ao5 => DNF
        val dosDnf = listOf(t(10.0), t(11.0, PenalizacionTiempo.DNF), t(12.0), t(13.0, PenalizacionTiempo.DNF), t(14.0))
        assertEquals(ResultadoPromedio.Dnf, avg(dosDnf, 5))

        // PB Ao5 encuentra la mejor ventana
        val serie = listOf(t(20.0), t(19.0), t(18.0), t(12.0), t(12.5), t(13.0), t(12.2), t(12.8))
        val pb5 = pbAvg(serie, 5)
        val valorPb5 = pb5.resultado as ResultadoPromedio.Valor
        assertTrue(abs(valorPb5.segundos - 12.5) < 0.001)
    }

    @Test
    fun simuladoresIdentidadDeCiclos() {
        // Cubo 3x3: aplicar cualquier giro 4 veces vuelve a resuelto
        val c3 = NxNCubeState(3)
        c3.applyScramble("R R R R U U U U F F F F L L L L D D D D B B B B")
        for (f in 0 until 6) {
            assertTrue(c3.faces[f].all { it == f }, "Face $f debe estar resuelta")
        }

        // Sexy move × 6 = identidad en 3x3
        val sexy = NxNCubeState(3)
        repeat(6) { sexy.applyScramble("R U R' U'") }
        for (f in 0 until 6) {
            assertTrue(sexy.faces[f].all { it == f })
        }

        // Cubo 5x5 con giros anchos: Rw × 4 = identidad
        val c5 = NxNCubeState(5)
        c5.applyScramble("Rw Rw Rw Rw Uw Uw Uw Uw Fw Fw Fw Fw")
        for (f in 0 until 6) {
            assertTrue(c5.faces[f].all { it == f })
        }

        // Pyraminx: 3 veces cualquier movimiento = identidad
        val pyra = PyraminxState()
        pyra.applyScramble("U U U L L L R R R B B B u u u l l l r r r b b b")
        assertTrue(pyra.faces[0].all { it == pyra.faces[0][0] })

        // Skewb: 3 veces = identidad
        val skewb = SkewbState()
        skewb.applyScramble("U U U R R R L L L B B B")
        for (f in 0 until 6) {
            assertTrue(skewb.faces[f].all { it == f })
        }

        // Square-1: / / = identidad
        val sq1 = Square1State()
        val origTop = sq1.top.copyOf()
        val origBot = sq1.bottom.copyOf()
        sq1.applyScramble("/ /")
        assertTrue(sq1.top.contentEquals(origTop))
        assertTrue(sq1.bottom.contentEquals(origBot))
    }

    @Test
    fun generadorDeTodasLasCategorias() {
        val rng = Random(42)
        val todas = PuzzleCatalog.puzzles.flatMap { it.eventos.map { e -> e.id } }
        assertEquals(14, todas.size)
        for (cat in todas) {
            val s = ScrambleGenerator.generar(cat, rng)
            assertTrue(s.isNotBlank(), "Scramble vacío para $cat")
        }
    }

    @Test
    fun viewModelPersistenciaOrdenYBorradoSesion() {
        val storage = InMemoryStorage()
        val vm = RubikViewModel(storage = storage)

        assertTrue(vm.crearSesion("Practica", "3x3"))
        val practica = vm.uiState.value.sesiones.last()
        vm.seleccionarSesion(practica)

        vm.detenerYRegistrarTiempo(14.50)
        vm.detenerYRegistrarTiempo(11.20)
        vm.detenerYRegistrarTiempo(13.00)
        assertEquals(3, vm.uiState.value.sesionActual.tiempos.size)

        // Orden ascendente se mantiene correctamente
        vm.cambiarOrden(Orden.ASCENDENTE)
        assertEquals("11.20", vm.uiState.value.tiemposRecorrer.first().texto(largo = false))

        // Penalización +2
        val mejorId = vm.uiState.value.tiemposRecorrer.first().id
        vm.establecerPenalizacion(PenalizacionTiempo.MAS_DOS, mejorId)
        assertEquals("13.20+", vm.uiState.value.sesionActual.tiempos.first { it.id == mejorId }.texto(largo = false))

        // Borrar sesión persiste en storage (arreglando el bug de iOS)
        val totalAntes = vm.uiState.value.sesiones.size
        vm.borrarSesion(practica)
        assertEquals(totalAntes - 1, vm.uiState.value.sesiones.size)

        // Recargar nuevo VM desde el mismo storage confirma persistencia
        val vm2 = RubikViewModel(storage = storage)
        assertEquals(totalAntes - 1, vm2.uiState.value.sesiones.size)
    }
}
