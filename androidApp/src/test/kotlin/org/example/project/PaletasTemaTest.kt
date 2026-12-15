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

    @Test
    fun terminalConservaVarianteYPermiteVolverAClasico() {
        val storage = InMemoryStorage()
        val vm = rubikDePrueba(storage)
        vm.setModoTerminal()
        vm.setTemaTerminal(TemaRetro.OSCURO)
        val restaurado = rubikDePrueba(storage)
        assertTrue(restaurado.uiState.value.ajustes.modoTerminal)
        assertFalse(restaurado.uiState.value.ajustes.modoRetro)
        assertFalse(restaurado.uiState.value.ajustes.modoHorizonte)
        assertFalse(restaurado.uiState.value.ajustes.modoPlumon)
        assertEquals(TemaRetro.OSCURO, restaurado.uiState.value.ajustes.temaTerminal)

        restaurado.restablecerAjustes()
        assertTrue(restaurado.uiState.value.ajustes.modoTerminal)
        assertEquals(TemaRetro.OSCURO, restaurado.uiState.value.ajustes.temaTerminal)

        restaurado.setModoRetro(false)
        val clasico = rubikDePrueba(storage)
        assertFalse(clasico.uiState.value.ajustes.modoTerminal)
        assertFalse(clasico.uiState.value.ajustes.modoRetro)

        assertTrue(TemaVisual.TerminalOscuro.esTerminal)
        assertTrue(TemaVisual.TerminalOscuro.esOscuro)
        assertEquals(Color.Black, TemaVisual.TerminalOscuro.textoSobreAcento)
        assertTrue(TemaVisual.TerminalClaro.esTerminal)
        assertFalse(TemaVisual.TerminalClaro.esOscuro)
        assertEquals(Color.Black, TemaVisual.TerminalClaro.textoSobreAcento)
    }

    @Test
    fun diarioConservaVarianteYPermiteVolverAClasico() {
        val storage = InMemoryStorage()
        val vm = rubikDePrueba(storage)
        vm.setModoDiario()
        vm.setTemaDiario(TemaRetro.OSCURO)
        val restaurado = rubikDePrueba(storage)
        assertTrue(restaurado.uiState.value.ajustes.modoDiario)
        assertFalse(restaurado.uiState.value.ajustes.modoTerminal)
        assertFalse(restaurado.uiState.value.ajustes.modoRetro)
        assertFalse(restaurado.uiState.value.ajustes.modoHorizonte)
        assertFalse(restaurado.uiState.value.ajustes.modoPlumon)
        assertEquals(TemaRetro.OSCURO, restaurado.uiState.value.ajustes.temaDiario)

        restaurado.restablecerAjustes()
        assertTrue(restaurado.uiState.value.ajustes.modoDiario)
        assertEquals(TemaRetro.OSCURO, restaurado.uiState.value.ajustes.temaDiario)

        restaurado.setModoRetro(false)
        val clasico = rubikDePrueba(storage)
        assertFalse(clasico.uiState.value.ajustes.modoDiario)
        assertFalse(clasico.uiState.value.ajustes.modoRetro)

        assertTrue(TemaVisual.DiarioOscuro.esDiario)
        assertTrue(TemaVisual.DiarioOscuro.esOscuro)
        assertEquals(Color.Black, TemaVisual.DiarioOscuro.textoSobreAcento)
        assertTrue(TemaVisual.DiarioClaro.esDiario)
        assertFalse(TemaVisual.DiarioClaro.esOscuro)
        assertEquals(Color.White, TemaVisual.DiarioClaro.textoSobreAcento)
    }

    @Test
    fun arcadeConservaVarianteYPermiteVolverAClasico() {
        val storage = InMemoryStorage()
        val vm = rubikDePrueba(storage)
        vm.setModoArcade()
        vm.setTemaArcade(TemaRetro.OSCURO)
        val restaurado = rubikDePrueba(storage)
        assertTrue(restaurado.uiState.value.ajustes.modoArcade)
        assertFalse(restaurado.uiState.value.ajustes.modoDiario)
        assertFalse(restaurado.uiState.value.ajustes.modoTerminal)
        assertFalse(restaurado.uiState.value.ajustes.modoRetro)
        assertFalse(restaurado.uiState.value.ajustes.modoHorizonte)
        assertFalse(restaurado.uiState.value.ajustes.modoPlumon)
        assertEquals(TemaRetro.OSCURO, restaurado.uiState.value.ajustes.temaArcade)

        restaurado.restablecerAjustes()
        assertTrue(restaurado.uiState.value.ajustes.modoArcade)
        assertEquals(TemaRetro.OSCURO, restaurado.uiState.value.ajustes.temaArcade)

        restaurado.setModoRetro(false)
        val clasico = rubikDePrueba(storage)
        assertFalse(clasico.uiState.value.ajustes.modoArcade)
        assertFalse(clasico.uiState.value.ajustes.modoRetro)

        assertTrue(TemaVisual.ArcadeOscuro.esArcade)
        assertTrue(TemaVisual.ArcadeOscuro.esOscuro)
        assertTrue(TemaVisual.ArcadeClaro.esArcade)
        assertFalse(TemaVisual.ArcadeClaro.esOscuro)
    }

    @Test
    fun ticketConservaVarianteYPermiteVolverAClasico() {
        val storage = InMemoryStorage()
        val vm = rubikDePrueba(storage)
        vm.setModoTicket()
        vm.setTemaTicket(TemaRetro.OSCURO)
        val restaurado = rubikDePrueba(storage)
        assertTrue(restaurado.uiState.value.ajustes.modoTicket)
        assertFalse(restaurado.uiState.value.ajustes.modoArcade)
        assertFalse(restaurado.uiState.value.ajustes.modoDiario)
        assertFalse(restaurado.uiState.value.ajustes.modoTerminal)
        assertFalse(restaurado.uiState.value.ajustes.modoRetro)
        assertFalse(restaurado.uiState.value.ajustes.modoHorizonte)
        assertFalse(restaurado.uiState.value.ajustes.modoPlumon)
        assertEquals(TemaRetro.OSCURO, restaurado.uiState.value.ajustes.temaTicket)

        restaurado.restablecerAjustes()
        assertTrue(restaurado.uiState.value.ajustes.modoTicket)
        assertEquals(TemaRetro.OSCURO, restaurado.uiState.value.ajustes.temaTicket)

        restaurado.setModoRetro(false)
        val clasico = rubikDePrueba(storage)
        assertFalse(clasico.uiState.value.ajustes.modoTicket)
        assertFalse(clasico.uiState.value.ajustes.modoRetro)

        assertTrue(TemaVisual.TicketOscuro.esTicket)
        assertTrue(TemaVisual.TicketOscuro.esOscuro)
        assertTrue(TemaVisual.TicketClaro.esTicket)
        assertFalse(TemaVisual.TicketClaro.esOscuro)
    }

    @Test
    fun planoConservaVarianteYPermiteVolverAClasico() {
        val storage = InMemoryStorage()
        val vm = rubikDePrueba(storage)
        vm.setModoPlano()
        vm.setTemaPlano(TemaRetro.OSCURO)
        val restaurado = rubikDePrueba(storage)
        assertTrue(restaurado.uiState.value.ajustes.modoPlano)
        assertFalse(restaurado.uiState.value.ajustes.modoTicket)
        assertFalse(restaurado.uiState.value.ajustes.modoArcade)
        assertFalse(restaurado.uiState.value.ajustes.modoDiario)
        assertFalse(restaurado.uiState.value.ajustes.modoTerminal)
        assertFalse(restaurado.uiState.value.ajustes.modoRetro)
        assertFalse(restaurado.uiState.value.ajustes.modoHorizonte)
        assertFalse(restaurado.uiState.value.ajustes.modoPlumon)
        assertEquals(TemaRetro.OSCURO, restaurado.uiState.value.ajustes.temaPlano)

        restaurado.restablecerAjustes()
        assertTrue(restaurado.uiState.value.ajustes.modoPlano)
        assertEquals(TemaRetro.OSCURO, restaurado.uiState.value.ajustes.temaPlano)

        restaurado.setModoRetro(false)
        val clasico = rubikDePrueba(storage)
        assertFalse(clasico.uiState.value.ajustes.modoPlano)
        assertFalse(clasico.uiState.value.ajustes.modoRetro)

        assertTrue(TemaVisual.PlanoOscuro.esPlano)
        assertTrue(TemaVisual.PlanoOscuro.esOscuro)
        assertTrue(TemaVisual.PlanoClaro.esPlano)
        assertFalse(TemaVisual.PlanoClaro.esOscuro)
    }
}
