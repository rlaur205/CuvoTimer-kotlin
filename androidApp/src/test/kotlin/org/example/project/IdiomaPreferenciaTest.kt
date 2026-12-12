package org.example.project

import org.example.project.model.AjustesConfig
import org.example.project.model.IdiomaAjuste
import org.example.project.platform.InMemoryStorage
import kotlin.test.Test
import kotlin.test.assertEquals

class IdiomaPreferenciaTest {
    @Test
    fun restauraPreferenciasAnterioresYConservaIdiomaAlRestablecer() {
        val storage = InMemoryStorage()
        storage.putString(AjustesConfig.KEY_IDIOMA, "english")
        val vm = rubikDePrueba(storage)
        assertEquals(IdiomaAjuste.ENGLISH, vm.uiState.value.ajustes.idioma)
        vm.setIdioma(IdiomaAjuste.CHINO_TRADICIONAL)
        assertEquals(IdiomaAjuste.CHINO_TRADICIONAL, rubikDePrueba(storage).uiState.value.ajustes.idioma)
        vm.restablecerAjustes()
        assertEquals(IdiomaAjuste.CHINO_TRADICIONAL, rubikDePrueba(storage).uiState.value.ajustes.idioma)
        vm.setIdioma(IdiomaAjuste.SISTEMA)
        assertEquals(IdiomaAjuste.SISTEMA, rubikDePrueba(storage).uiState.value.ajustes.idioma)
    }

    @Test
    fun aceptaValoresAnterioresYTodosLosIdiomasDisponibles() {
        assertEquals(IdiomaAjuste.ESPANOL, IdiomaAjuste.fromId("espanol"))
        assertEquals(IdiomaAjuste.ENGLISH, IdiomaAjuste.fromId("english"))
        assertEquals(IdiomaAjuste.SISTEMA, IdiomaAjuste.fromId("desconocido"))
        IdiomaAjuste.entries.forEach { assertEquals(it, IdiomaAjuste.fromId(it.id)) }
    }
}
