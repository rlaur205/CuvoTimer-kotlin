package org.example.project

import androidx.compose.ui.graphics.Color
import org.example.project.model.AjustesConfig
import org.example.project.model.TemaRetro
import org.example.project.platform.InMemoryStorage
import org.example.project.theme.BloqueTema
import org.example.project.theme.TemaApp
import org.example.project.theme.TemaVisual
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PaletasTemaTest {
    @Test
    fun nuevasPaletasSeRestauranYConservanLaSeleccionAlRestablecer() {
        val storage = InMemoryStorage()
        val vm = rubikDePrueba(storage)
        val nuevas = listOf(
            TemaApp.LIMON, TemaApp.MELOCOTON, TemaApp.SALVIA, TemaApp.JACINTO,
            TemaApp.COBALTO, TemaApp.PIZARRA, TemaApp.OLIVA, TemaApp.TERRACOTA,
        )
        assertEquals(27, TemaApp.entries.size)
        nuevas.forEach { tema ->
            vm.setTemaDelSistema(false)
            vm.setTemaElegido(tema)
            val restaurado = rubikDePrueba(storage)
            assertFalse(restaurado.uiState.value.ajustes.temaDelSistema)
            assertEquals(tema, restaurado.uiState.value.ajustes.temaElegido)
            restaurado.restablecerAjustes()
            assertEquals(tema.id, storage.getString(AjustesConfig.KEY_TEMA_APP))
            assertEquals(tema, rubikDePrueba(storage).uiState.value.ajustes.temaElegido)
        }
        assertEquals(TemaApp.CARBON, TemaApp.fromId("grafito"))
        assertTrue(nuevas.take(4).none { it.esOscuro })
        assertTrue(nuevas.drop(4).all { it.esOscuro })
    }

    @Test
    fun horizonteConservaVarianteYPermiteVolverAClasico() {
        val storage = InMemoryStorage()
        val vm = rubikDePrueba(storage)
        vm.setModoHorizonte()
        vm.setTemaHorizonte(TemaRetro.OSCURO)
        val restaurado = rubikDePrueba(storage)
        assertTrue(restaurado.uiState.value.ajustes.modoHorizonte)
        assertFalse(restaurado.uiState.value.ajustes.modoRetro)
        assertEquals(TemaRetro.OSCURO, restaurado.uiState.value.ajustes.temaHorizonte)
        restaurado.restablecerAjustes()
        assertTrue(restaurado.uiState.value.ajustes.modoHorizonte)
        restaurado.setModoRetro(false)
        val clasico = rubikDePrueba(storage)
        assertFalse(clasico.uiState.value.ajustes.modoHorizonte)
        assertFalse(clasico.uiState.value.ajustes.modoRetro)
    }

    @Test
    fun paletasNuevasProyectanLosColoresYBloquesDeIos() {
        assertEquals(Color(0xFFF8EFC1), TemaApp.LIMON.fondo)
        assertEquals(Color(0xFF755500), TemaApp.LIMON.acento)
        assertEquals(Color(0xFF9DE2D2), TemaApp.TERRACOTA.acento)
        val visual = TemaVisual.fromNormal(TemaApp.COBALTO)
        assertEquals(Color(0xFF14275C), visual.fondo)
        assertEquals(Color(0xFF8FD4FF), visual.estilo(BloqueTema.PROMEDIOS).acento)
        assertEquals(Color.Black, visual.textoSobreAcento)
        assertEquals(Color.White, TemaVisual.fromNormal(TemaApp.LIMON).textoSobreAcento)
    }
}
