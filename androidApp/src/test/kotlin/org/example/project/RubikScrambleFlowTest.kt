package org.example.project

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.example.project.domain.ScrambleService
import org.example.project.model.PenalizacionTiempo
import org.example.project.platform.InMemoryStorage
import org.example.project.viewmodel.EstadoScramble
import org.example.project.viewmodel.RubikViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TestTimeSource

@OptIn(ExperimentalCoroutinesApi::class)
class RubikScrambleFlowTest {
    @Test
    fun erroresBloqueanInicioYElReintentoRecupera() = runTest {
        var falla = true
        val service = ScrambleService(backgroundScope) { categoria ->
            if (falla) error("Error de generación")
            "$categoria R U"
        }
        val vm = RubikViewModel(InMemoryStorage(), service, backgroundScope, TestTimeSource())
        assertEquals(EstadoScramble.PREPARANDO, vm.uiState.value.estadoScramble)
        vm.iniciarCronometro()
        vm.iniciarInspeccion()
        assertFalse(vm.uiState.value.timerState.enCurso)
        runCurrent()
        assertEquals(EstadoScramble.ERROR, vm.uiState.value.estadoScramble)
        vm.iniciarCronometro()
        assertFalse(vm.uiState.value.timerState.enCurso)
        falla = false
        vm.nuevoScramble()
        runCurrent()
        assertEquals(EstadoScramble.LISTO, vm.uiState.value.estadoScramble)
        assertTrue(vm.uiState.value.scrambleActual.startsWith(vm.uiState.value.sesionActual.categoria))
        vm.iniciarCronometro()
        assertTrue(vm.uiState.value.timerState.estaCorriendo)
    }

    @Test
    fun cambioDeSesionDescartaLaSolicitudAnterior() = runTest {
        val espera = CompletableDeferred<Unit>()
        var cancelada = false
        val service = ScrambleService(backgroundScope) { categoria ->
            if (categoria == "3x3") {
                try {
                    espera.await()
                } finally {
                    cancelada = true
                }
            }
            "$categoria R U"
        }
        val vm = RubikViewModel(InMemoryStorage(), service, backgroundScope, TestTimeSource())
        runCurrent()
        assertEquals(EstadoScramble.PREPARANDO, vm.uiState.value.estadoScramble)
        vm.crearSesion("Otro", "FTO")
        vm.seleccionarSesion(vm.uiState.value.sesiones.last())
        runCurrent()
        assertTrue(cancelada)
        assertEquals("FTO", vm.uiState.value.sesionActual.categoria)
        assertEquals("FTO R U", vm.uiState.value.scrambleActual)
        assertEquals(EstadoScramble.LISTO, vm.uiState.value.estadoScramble)
    }

    @Test
    fun inspeccionAplicaLimitesSinDependerDeLaPantalla() = runTest {
        val clock = TestTimeSource()
        val vm = RubikViewModel(InMemoryStorage(), ScrambleService(backgroundScope) { "R U" }, backgroundScope, clock)
        runCurrent()
        vm.iniciarInspeccion()
        clock += 15.seconds
        vm.iniciarCronometro()
        assertEquals(PenalizacionTiempo.MAS_DOS, vm.uiState.value.timerState.penalizacionInspeccion)
        clock += 10.seconds
        vm.detenerYRegistrarTiempo()
        assertEquals(10.0, vm.uiState.value.sesionActual.tiempos.last().tiempo)
        assertEquals(PenalizacionTiempo.MAS_DOS, vm.uiState.value.sesionActual.tiempos.last().penalizacion)
        runCurrent()
        vm.iniciarInspeccion()
        runCurrent()
        clock += 17.seconds
        advanceTimeBy(17_000)
        runCurrent()
        assertEquals(PenalizacionTiempo.DNF, vm.uiState.value.sesionActual.tiempos.last().penalizacion)
        assertEquals(2, vm.uiState.value.sesionActual.tiempos.size)
        vm.registrarDnfPorInspeccion()
        assertEquals(2, vm.uiState.value.sesionActual.tiempos.size)
    }
    @Test
    fun unaInspeccionImpideCambiarOBorrarLaSesion() = runTest {
        val clock = TestTimeSource()
        val vm = RubikViewModel(InMemoryStorage(), ScrambleService(backgroundScope) { "R U" }, backgroundScope, clock)
        runCurrent()
        vm.iniciarInspeccion()
        runCurrent()
        val sesionAnterior = vm.uiState.value.sesionActual.id
        val otraSesion = vm.uiState.value.sesiones.first { it.id != sesionAnterior }
        vm.seleccionarSesion(otraSesion)
        vm.borrarSesion(otraSesion)
        assertEquals(sesionAnterior, vm.uiState.value.sesionActual.id)
        assertTrue(otraSesion in vm.uiState.value.sesiones)
        clock += 17.seconds
        advanceTimeBy(17_000)
        runCurrent()
        val dnf = vm.uiState.value.sesionActual.tiempos.single()
        assertTrue(dnf.esDnfDeInspeccion)
        vm.establecerPenalizacion(PenalizacionTiempo.NINGUNA, dnf.id)
        assertEquals(dnf, vm.uiState.value.sesionActual.tiempos.single())
        assertFalse(vm.uiState.value.timerState.enInspeccion)
    }

    @Test
    fun antesDeQuinceNoAplicaPenalizacionYEnDiecisieteRegistraDnf() = runTest {
        val clock = TestTimeSource()
        val vm = RubikViewModel(InMemoryStorage(), ScrambleService(backgroundScope) { "R U" }, backgroundScope, clock)
        runCurrent()
        vm.iniciarInspeccion()
        clock += 14_999.milliseconds
        vm.iniciarCronometro()
        assertEquals(PenalizacionTiempo.NINGUNA, vm.uiState.value.timerState.penalizacionInspeccion)
        vm.detenerYRegistrarTiempo(10.0)
        runCurrent()
        vm.iniciarInspeccion()
        clock += 17.seconds
        vm.iniciarCronometro()
        assertFalse(vm.uiState.value.timerState.estaCorriendo)
        assertEquals(PenalizacionTiempo.DNF, vm.uiState.value.sesionActual.tiempos.last().penalizacion)
        assertEquals(2, vm.uiState.value.sesionActual.tiempos.size)
    }

    @Test
    fun borrarUltimoRequiereElIdVigenteYUnCronometroEnReposo() = runTest {
        val clock = TestTimeSource()
        val vm = RubikViewModel(InMemoryStorage(), ScrambleService(backgroundScope) { "R U" }, backgroundScope, clock)
        repeat(2) {
            runCurrent()
            vm.iniciarCronometro()
            clock += 2.seconds
            vm.detenerYRegistrarTiempo()
        }
        val (anterior, vigente) = vm.uiState.value.sesionActual.tiempos
        vm.borrarUltimoTiempo(anterior.id)
        assertEquals(listOf(anterior, vigente), vm.uiState.value.sesionActual.tiempos)
        runCurrent()
        vm.iniciarInspeccion()
        vm.borrarUltimoTiempo(vigente.id)
        assertEquals(listOf(anterior, vigente), vm.uiState.value.sesionActual.tiempos)
    }

    @Test
    fun cambiarYVolverACategoriaMientrasPrecargaNoDejaScrambleColgado() = runTest {
        val bloqueo3x3 = kotlinx.coroutines.CompletableDeferred<Unit>()
        var intentos3x3 = 0
        val service = ScrambleService(backgroundScope) { cat ->
            if (cat == "3x3" && intentos3x3++ == 0) {
                bloqueo3x3.await()
            }
            "$cat R U"
        }
        val lector3x3 = backgroundScope.async {
            service.siguiente("3x3")
        }
        runCurrent()
        service.activar("4x4")
        runCurrent()
        assertEquals("4x4 R U", service.siguiente("4x4"))
        service.activar("3x3")
        runCurrent()
        assertEquals("3x3 R U", lector3x3.await())
    }

}
