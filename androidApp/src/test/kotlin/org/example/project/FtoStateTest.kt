package org.example.project

import org.example.project.domain.FtoState
import org.example.project.model.ConfiguracionCompetencia
import org.example.project.model.PuzzleCatalog
import org.example.project.ui.icons.estadoDiagrama
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class FtoStateTest {
    @Test
    fun scrambleCoincideConElSolverFtoDeIos() {
        // Resultado del FtoCubie del solver integrado en iOS, sobre un estado resuelto.
        val expected = intArrayOf(
            1,3,2,2,3,0,1,1,1, 2,0,2,2,1,3,3,2,2,
            3,1,1,0,0,3,3,0,0, 2,2,0,0,0,1,1,3,3,
            5,5,5,5,5,5,7,4,7, 4,7,6,6,7,7,7,5,5,
            6,4,7,5,6,4,4,7,7, 4,6,6,6,4,6,4,4,6,
        )
        val state = FtoState().apply { applyScramble("U F BR BL D B R L U' BR'") }
        assertContentEquals(expected, state.stickers)
    }

    @Test
    fun girosConservanStickersYAdmitenNotacionImportada() {
        val solved = FtoState().stickers
        for (face in listOf("U", "F", "BR", "BL", "D", "B", "R", "L")) {
            assertContentEquals(solved, FtoState().apply { applyScramble("$face $face $face") }.stickers)
            assertContentEquals(solved, FtoState().apply { applyScramble("$face $face’") }.stickers)
            assertContentEquals(solved, FtoState().apply { applyScramble("$face $face′") }.stickers)
            assertContentEquals(
                FtoState().apply { applyScramble("$face'") }.stickers,
                FtoState().apply { applyScramble("${face}2") }.stickers,
            )
        }
        val generated = "U BR' L F D' R B BL U' F"
        val counts = FtoState().apply { applyScramble(generated) }.stickers.toList().groupingBy { it }.eachCount()
        assertEquals((0..7).associateWith { 9 }, counts)
    }

    @Test
    fun elDiagramaRechazaMezclasParcialesYCategoriasDesconocidas() {
        val ejemplos = mapOf(
            "2x2" to "R U F2", "3x3" to "R U F2", "3x3 OH" to "F U D", "3x3 BLD" to "Rw x U’",
            "4x4" to "Rw F2", "4x4 BLD" to "Rw y U", "5x5" to "Rw F2", "5x5 BLD" to "Rw z U",
            "6x6" to "3Rw F2", "7x7" to "3Uw R2", "Pyraminx" to "U r L’",
            "Skewb" to "R L B′", "Square 1" to "(0,-1) / (-2,-5) / (-4,2) / (0,3) / (0,-3) / (-5,1) / (-4,-4) / (0,1) / (0,-3) / (-2,-3) / (0,-2) / (-4,6) / (-4,3) /",
            "Megaminx" to "R++ D-- U′", "FTO" to "U BR' F",
        )
        for ((categoria, scramble) in ejemplos) {
            assertNotNull(estadoDiagrama(scramble, categoria), categoria)
            assertNull(estadoDiagrama("$scramble inválido", categoria), categoria)
        }
        assertNull(estadoDiagrama("R U", "desconocida"))
        assertNull(estadoDiagrama("Rinvalido U", "3x3"))
        assertNull(estadoDiagrama("4Rw", "3x3"))
    }

    @Test
    fun ftoDisponibleEnLosCatalogosDeSesionSalaYCompetencia() {
        assertTrue(PuzzleCatalog.puzzles.flatMap { it.eventos }.any { it.id == "FTO" })
        assertTrue("FTO" in ConfiguracionCompetencia.categorias)
    }
}
