package org.example.project

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.encodeToJsonElement
import org.example.project.model.CompetenciaSimulada
import org.example.project.model.ConfiguracionCompetencia
import org.example.project.model.RondaCompetencia
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.Tiempo
import org.example.project.platform.InMemoryStorage
import org.example.project.platform.KeyValueStorage
import org.example.project.viewmodel.CompetenciaViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TestTimeSource

class CompetenciaPersistenciaTest {
    @Test
    fun descartarEliminaLaConfiguracionActivaYConservaElHistorial() {
        val activa = competencia("activa")
        val terminada = competencia("cerrada", confirmada = true)
        val storage = cargar(activa, terminada)
        val vm = CompetenciaViewModel(storage)

        assertTrue(vm.descartarActiva())
        val restituida = CompetenciaViewModel(storage).uiState.value
        assertNull(restituida.activa)
        assertEquals(listOf(terminada), restituida.historial)
    }

    @Test
    fun borrarUnRegistroNoTocaLaCompetenciaEnCurso() {
        val activa = competencia("activa")
        val terminada = competencia("cerrada", confirmada = true)
        val vm = CompetenciaViewModel(cargar(activa, terminada))

        vm.borrarHistorial(terminada.id)
        assertEquals(activa, vm.uiState.value.activa)
        assertTrue(vm.uiState.value.historial.isEmpty())
    }

    @Test
    fun siFallaElGuardadoSeConservanLosDatos() {
        val activa = competencia("activa")
        val terminada = competencia("cerrada", confirmada = true)
        val registro = cargar(activa, terminada)
        val storage = object : KeyValueStorage by registro {
            override fun writeLargeText(key: String, value: String) {
                error("Escritura no disponible")
            }
        }
        val vm = CompetenciaViewModel(storage)

        assertFalse(vm.descartarActiva())
        vm.borrarHistorial(terminada.id)
        assertEquals(activa, vm.uiState.value.activa)
        assertEquals(listOf(terminada), vm.uiState.value.historial)
        assertNotNull(vm.uiState.value.aviso)
    }

    @Test
    fun siArchivoEstaCorruptoSeRespaldaYPermiteGuardarNuevasCompetencias() {
        var respaldado = false
        val base = InMemoryStorage().apply {
            putString("competencias_simuladas_v1", "{invalido")
        }
        val storage = object : KeyValueStorage by base {
            override fun backupCorruptLargeText(key: String) {
                respaldado = true
            }
        }
        val vm = CompetenciaViewModel(storage)
        assertTrue(respaldado)
        assertNotNull(vm.uiState.value.aviso)

        assertTrue(vm.iniciar(ConfiguracionCompetencia(categoria = "3x3", metas = listOf(1200L))))
        assertNotNull(vm.uiState.value.activa)
        assertNull(vm.uiState.value.aviso)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun inspeccionYResolucionUsanElRelojDelModeloSinUnaPantalla() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        val reloj = TestTimeSource()
        val inicial = competencia("activa").copy(
            rondas = listOf(RondaCompetencia(indice = 0)),
            scramblePendiente = "R U",
        )
        val vm = CompetenciaViewModel(cargar(inicial, competencia("historial", confirmada = true)), { "R U" }, reloj, dispatcher)
        try {
            vm.iniciarInspeccion()
            reloj += 14_999.milliseconds
            vm.iniciarCronometro()
            reloj += 2.seconds
            vm.detenerYRegistrarTiempo()
            assertEquals(PenalizacionTiempo.NINGUNA, vm.uiState.value.resultadoCronometro?.penalizacion)
            assertEquals(2.0, vm.uiState.value.resultadoCronometro?.tiempo)

            runCurrent()
            assertTrue(vm.uiState.value.scrambleListo)
            vm.iniciarInspeccion()
            reloj += 15.seconds
            vm.iniciarCronometro()
            reloj += 2.seconds
            vm.detenerYRegistrarTiempo()
            assertEquals(PenalizacionTiempo.MAS_DOS, vm.uiState.value.resultadoCronometro?.penalizacion)

            runCurrent()
            assertTrue(vm.uiState.value.scrambleListo)
            vm.iniciarInspeccion()
            runCurrent()
            reloj += 17.seconds
            advanceTimeBy(17_000)
            runCurrent()
            assertFalse(vm.uiState.value.timerState.enCurso)
            assertTrue(vm.uiState.value.resultadoCronometro?.esDnfDeInspeccion == true)
            assertEquals(3, vm.uiState.value.activa?.rondaActual?.intentos?.size)
        } finally {
            vm.cancelarIntentoEnCurso()
            Dispatchers.resetMain()
        }
    }

    private fun cargar(activa: CompetenciaSimulada, terminada: CompetenciaSimulada): InMemoryStorage =
        InMemoryStorage().apply {
            val documento = buildJsonObject {
                put("activa", Json.encodeToJsonElement(activa))
                put("historial", Json.encodeToJsonElement(listOf(terminada)))
            }
            putString("competencias_simuladas_v1", documento.toString())
        }

    private fun competencia(id: String, confirmada: Boolean = false): CompetenciaSimulada =
        CompetenciaSimulada(
            configuracion = ConfiguracionCompetencia(categoria = "6x6", metas = listOf(9000L)),
            id = id,
            fechaEpochMillis = 1L,
            rondas = listOf(
                RondaCompetencia(
                    indice = 0,
                    intentos = List(3) { indice ->
                        Tiempo(
                            id = "$id-$indice",
                            tiempo = 41.0 + indice,
                            scramble = "R U R' U'",
                            fechaEpochMillis = 1L,
                            categoria = "6x6",
                        )
                    },
                    confirmada = confirmada,
                )
            ),
        )
}
