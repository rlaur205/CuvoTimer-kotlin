package org.example.project

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.encodeToJsonElement
import org.example.project.model.CompetenciaSimulada
import org.example.project.model.ConfiguracionCompetencia
import org.example.project.model.RondaCompetencia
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
