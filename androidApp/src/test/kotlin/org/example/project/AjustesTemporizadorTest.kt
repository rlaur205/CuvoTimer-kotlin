package org.example.project

import org.example.project.model.AjustesConfig
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.PrecisionAjuste
import org.example.project.model.Tiempo
import org.example.project.platform.InMemoryStorage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AjustesTemporizadorTest {
    @Test
    fun conservaPrecisionCentesimasYVibracionAlReabrirYRestablecer() {
        val storage = InMemoryStorage().apply {
            putString(AjustesConfig.KEY_PRECISION, "milesimas")
        }
        val vm = rubikDePrueba(storage)
        assertEquals(PrecisionAjuste.CENTESIMAS, vm.uiState.value.ajustes.precision)
        vm.setVibracion(false)

        val restaurado = rubikDePrueba(storage)
        assertEquals(PrecisionAjuste.CENTESIMAS, restaurado.uiState.value.ajustes.precision)
        assertFalse(restaurado.uiState.value.ajustes.vibracion)

        restaurado.restablecerAjustes()
        val porDefecto = rubikDePrueba(storage).uiState.value.ajustes
        assertEquals(PrecisionAjuste.CENTESIMAS, porDefecto.precision)
        assertTrue(porDefecto.vibracion)
    }

    @Test
    fun muestraMilesimasConPenalizacionSinCambiarLaLecturaPorDefecto() {
        val tiempo = Tiempo(tiempo = 59.123, scramble = "", fechaEpochMillis = 0)
        val masDos = tiempo.conPenalizacion(PenalizacionTiempo.MAS_DOS)
        assertEquals("1:01.12+", masDos.texto(largo = false))
        assertEquals("1:01.123+", masDos.texto(largo = false, precision = PrecisionAjuste.MILESIMAS))
        assertEquals("DNF", tiempo.conPenalizacion(PenalizacionTiempo.DNF).texto(false, PrecisionAjuste.MILESIMAS))
    }
    @Test
    fun instalaEnClasicoSinInspeccionYConservaPreferenciasGuardadas() {
        val storage = InMemoryStorage()
        val vm = rubikDePrueba(storage)
        assertFalse(vm.uiState.value.ajustes.modoRetro)
        assertFalse(vm.uiState.value.ajustes.inspeccion15s)
        vm.setModoRetro(true)
        vm.setInspeccion15s(true)
        val restaurado = rubikDePrueba(storage).uiState.value.ajustes
        assertTrue(restaurado.modoRetro)
        assertTrue(restaurado.inspeccion15s)
    }

    @Test
    fun nombresCuentanCaracteresCompletos() {
        val vm = rubikDePrueba(InMemoryStorage())
        val diez = "👨‍👩‍👧‍👦".repeat(9) + "a\u0301"
        assertTrue(vm.crearSesion(diez, "3x3"))
        assertFalse(vm.crearSesion(diez + "x", "3x3"))
        assertEquals(diez, vm.uiState.value.sesiones.last().nombre)
    }
}
