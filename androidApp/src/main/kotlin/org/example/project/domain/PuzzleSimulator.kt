package org.example.project.domain

/**
 * Simuladores matemáticos de estado para dibujar el diagrama 2D exacto tras aplicar un scramble.
 * Colores codificados con enteros estándar WCA:
 * 0 = Blanco (U), 1 = Rojo (R), 2 = Verde (F), 3 = Amarillo (D), 4 = Naranja (L), 5 = Azul (B)
 */
object CubeColorIndex {
    const val WHITE = 0
    const val RED = 1
    const val GREEN = 2
    const val YELLOW = 3
    const val ORANGE = 4
    const val BLUE = 5
}

/**
 * Simulador general de cubos NxN (2x2 a 7x7), incluyendo giros anchos (Rw, 3Uw, etc.) y rotaciones.
 */
internal val SEPARADOR_GIROS = Regex("\\s+")
private val CUBE_MOVE = Regex("([1-9][0-9]*)?([URFDLBurfdlbxyzXYZ])(w?)(2'?|'?)")

class NxNCubeState(val n: Int) {
    // 0: U, 1: R, 2: F, 3: D, 4: L, 5: B
    val faces: Array<IntArray> = Array(6) { face -> IntArray(n * n) { face } }

    fun sticker(face: Int, row: Int, col: Int): Int = faces[face][row * n + col]

    private fun poner(face: Int, row: Int, col: Int, color: Int) {
        faces[face][row * n + col] = color
    }

    fun applyScramble(scramble: String): Boolean {
        val tokens = scramble.trim().split(SEPARADOR_GIROS).filter { it.isNotEmpty() }
        return tokens.all { applyToken(it) }
    }

    private fun applyToken(raw: String): Boolean {
        val match = CUBE_MOVE.matchEntire(raw.replace('’', '\'').replace('′', '\'')) ?: return false
        val explicitDepth = match.groupValues[1].takeIf { it.isNotEmpty() }?.toIntOrNull()
        if (match.groupValues[1].isNotEmpty() && (explicitDepth == null || explicitDepth !in 2..n)) return false
        if (explicitDepth != null && (match.groupValues[3] != "w" || match.groupValues[2].single() !in "URFDLB")) return false
        if (match.groupValues[3] == "w" && match.groupValues[2].single() !in "URFDLB") return false
        val sufijo = match.groupValues[4]
        val turns = when {
            sufijo.startsWith("2") -> 2
            sufijo == "'" -> 3
            else -> 1
        }
        val faceChar = match.groupValues[2].single()
        val depth = explicitDepth ?: if (match.groupValues[3] == "w" || faceChar in "urfdlb") 2 else 1
        val upper = faceChar.uppercaseChar()
        repeat(turns) {
            when (upper) {
                'U' -> turnU(depth)
                'D' -> turnD(depth)
                'R' -> turnR(depth)
                'L' -> turnL(depth)
                'F' -> turnF(depth)
                'B' -> turnB(depth)
                'X' -> turnR(n)
                'Y' -> turnU(n)
                'Z' -> turnF(n)
            }
        }
        return true
    }

    private fun rotateFaceCW(face: Int) {
        val src = faces[face].copyOf()
        for (r in 0 until n) {
            for (c in 0 until n) {
                faces[face][c * n + (n - 1 - r)] = src[r * n + c]
            }
        }
    }

    private fun rotateFaceCCW(face: Int) {
        repeat(3) { rotateFaceCW(face) }
    }

    private fun turnU(depth: Int) {
        rotateFaceCW(0)
        if (depth == n) rotateFaceCCW(3)
        for (k in 0 until depth) {
            for (c in 0 until n) {
                val tmp = sticker(2, k, c)
                poner(2, k, c, sticker(1, k, c))
                poner(1, k, c, sticker(5, k, c))
                poner(5, k, c, sticker(4, k, c))
                poner(4, k, c, tmp)
            }
        }
    }

    private fun turnD(depth: Int) {
        rotateFaceCW(3)
        if (depth == n) rotateFaceCCW(0)
        for (k in 0 until depth) {
            val r = n - 1 - k
            for (c in 0 until n) {
                val tmp = sticker(2, r, c)
                poner(2, r, c, sticker(4, r, c))
                poner(4, r, c, sticker(5, r, c))
                poner(5, r, c, sticker(1, r, c))
                poner(1, r, c, tmp)
            }
        }
    }

    private fun turnR(depth: Int) {
        rotateFaceCW(1)
        if (depth == n) rotateFaceCCW(4)
        for (k in 0 until depth) {
            val c = n - 1 - k
            for (i in 0 until n) {
                val tmp = sticker(2, i, c)
                poner(2, i, c, sticker(3, i, c))
                poner(3, i, c, sticker(5, n - 1 - i, k))
                poner(5, n - 1 - i, k, sticker(0, i, c))
                poner(0, i, c, tmp)
            }
        }
    }

    private fun turnL(depth: Int) {
        rotateFaceCW(4)
        if (depth == n) rotateFaceCCW(1)
        for (k in 0 until depth) {
            val bCol = n - 1 - k
            for (i in 0 until n) {
                val tmp = sticker(2, i, k)
                poner(2, i, k, sticker(0, i, k))
                poner(0, i, k, sticker(5, n - 1 - i, bCol))
                poner(5, n - 1 - i, bCol, sticker(3, i, k))
                poner(3, i, k, tmp)
            }
        }
    }

    private fun turnF(depth: Int) {
        rotateFaceCW(2)
        if (depth == n) rotateFaceCCW(5)
        for (k in 0 until depth) {
            val uRow = n - 1 - k
            val lCol = n - 1 - k
            for (i in 0 until n) {
                val tmp = sticker(0, uRow, i)
                poner(0, uRow, i, sticker(4, n - 1 - i, lCol))
                poner(4, n - 1 - i, lCol, sticker(3, k, n - 1 - i))
                poner(3, k, n - 1 - i, sticker(1, i, k))
                poner(1, i, k, tmp)
            }
        }
    }

    private fun turnB(depth: Int) {
        rotateFaceCW(5)
        if (depth == n) rotateFaceCCW(2)
        for (k in 0 until depth) {
            val dRow = n - 1 - k
            val rCol = n - 1 - k
            for (i in 0 until n) {
                val tmp = sticker(0, k, i)
                poner(0, k, i, sticker(1, i, rCol))
                poner(1, i, rCol, sticker(3, dRow, n - 1 - i))
                poner(3, dRow, n - 1 - i, sticker(4, n - 1 - i, k))
                poner(4, n - 1 - i, k, tmp)
            }
        }
    }
}

/** Pyraminx desplegado en cuatro caras de nueve triángulos. */
class PyraminxState {
    val faces = intArrayOf(CubeColorIndex.GREEN, CubeColorIndex.RED, CubeColorIndex.BLUE, CubeColorIndex.YELLOW)
        .map { color -> IntArray(9) { color } }.toTypedArray()

    fun applyScramble(scramble: String): Boolean =
        aplicarGirosTernarios(scramble, faces, 9) { giro ->
            val ciclos = giros[giro.uppercaseChar()] ?: return@aplicarGirosTernarios null
            // El primer ciclo de cada vértice gira únicamente la punta.
            ciclos to if (giro.isLowerCase()) 3 else ciclos.size
        }

    private companion object {
        val giros = mapOf(
            'U' to intArrayOf(0, 22, 17, 1, 19, 15, 2, 23, 16, 3, 24, 12),
            'L' to intArrayOf(4, 9, 35, 1, 10, 33, 5, 11, 34, 6, 12, 30),
            'R' to intArrayOf(8, 31, 18, 3, 33, 21, 6, 28, 19, 7, 32, 20),
            'B' to intArrayOf(13, 26, 27, 10, 24, 28, 14, 25, 29, 15, 21, 30),
        )
    }
}

/** Skewb en orden U, R, F, D, L, B. Cada cara tiene un rombo y cuatro esquinas en sentido horario. */
class SkewbState {
    val faces = Array(6) { face -> IntArray(5) { face } }

    fun applyScramble(scramble: String): Boolean =
        aplicarGirosTernarios(scramble, faces, 5) { giro -> giros[giro]?.let { it to it.size } }

    private companion object {
        // Cada ciclo corresponde a girar 120° alrededor de un vértice.
        val giros = mapOf(
            'U' to intArrayOf(0, 25, 20, 1, 27, 21, 2, 28, 22, 4, 26, 24, 7, 19, 11),
            'R' to intArrayOf(2, 13, 24, 5, 15, 25, 7, 17, 28, 8, 18, 29, 9, 19, 26),
            'L' to intArrayOf(4, 28, 9, 10, 20, 15, 11, 24, 17, 13, 22, 19, 14, 23, 16),
            'B' to intArrayOf(1, 8, 14, 15, 20, 25, 16, 21, 29, 18, 23, 27, 19, 24, 28),
        )
    }
}

private inline fun aplicarGirosTernarios(
    scramble: String,
    caras: Array<IntArray>,
    pegatinasPorCara: Int,
    ciclosPara: (Char) -> Pair<IntArray, Int>?,
): Boolean {
    for (token in scramble.trim().split(SEPARADOR_GIROS)) {
        if (token.isEmpty()) continue
        val inverso = token.last() in "'’′"
        val giro = (if (inverso) token.dropLast(1) else token).singleOrNull() ?: return false
        val (ciclos, limite) = ciclosPara(giro) ?: return false
        for (i in 0 until limite step 3) {
            val a = ciclos[i]
            val b = ciclos[i + if (inverso) 2 else 1]
            val c = ciclos[i + if (inverso) 1 else 2]
            val caraA = caras[a / pegatinasPorCara]
            val caraB = caras[b / pegatinasPorCara]
            val caraC = caras[c / pegatinasPorCara]
            val ia = a % pegatinasPorCara
            val ib = b % pegatinasPorCara
            val ic = c % pegatinasPorCara
            val anterior = caraA[ia]
            caraA[ia] = caraB[ib]
            caraB[ib] = caraC[ic]
            caraC[ic] = anterior
        }
    }
    return true
}

/** Se conservan los dos sectores de cada esquina de Square-1 para distinguir sus laterales. */
class Square1State {
    val top = IntArray(12) { it }
    val bottom = IntArray(12) { 12 + it }
    var ecuadorInvertido = false
        private set

    fun applyScramble(scramble: String): Boolean {
        var fin = 0
        for (match in giros.findAll(scramble)) {
            if (scramble.substring(fin, match.range.first).isNotBlank()) return false
            if (match.value == "/") {
                if (!cortable(top) || !cortable(bottom)) return false
                for (i in 0 until 6) {
                    val anterior = top[i + 6]
                    top[i + 6] = bottom[i]
                    bottom[i] = anterior
                }
                ecuadorInvertido = !ecuadorInvertido
            } else {
                val u = match.groupValues[1].toIntOrNull() ?: return false
                val d = match.groupValues[2].toIntOrNull() ?: return false
                girar(top, u)
                girar(bottom, d)
            }
            fin = match.range.last + 1
        }
        return scramble.substring(fin).isBlank()
    }

    private fun cortable(capa: IntArray) =
        !mismaPieza(capa[11], capa[0]) && !mismaPieza(capa[5], capa[6])

    private fun girar(capa: IntArray, pasos: Int) {
        val origen = capa.copyOf()
        for (i in capa.indices) capa[i] = origen[(i - pasos % 12 + 12) % 12]
    }

    fun coloresEcuador(): List<IntArray> =
        listOf(ecuadorFijo, if (ecuadorInvertido) ecuadorGirado else ecuadorNormal)

    companion object {
        private val giros = Regex("""\(\s*([+-]?\d+)\s*,\s*([+-]?\d+)\s*\)|/""")
        private val laterales = intArrayOf(
            1, 5, 5, 5, 4, 4, 4, 2, 2, 2, 1, 1,
            1, 1, 2, 2, 2, 4, 4, 4, 5, 5, 5, 1,
        )
        private val ecuadorFijo = intArrayOf(4, 4, 5, 5, 5, 1)
        private val ecuadorNormal = intArrayOf(1, 1, 2, 2, 2, 4)
        private val ecuadorGirado = intArrayOf(4, 2, 2, 2, 1, 1)

        fun mismaPieza(a: Int, b: Int): Boolean =
            a + 1 == b && (if (a < 12) a % 3 == 0 else a % 3 == 1)

        fun lateral(sector: Int): Int = laterales[sector]
        fun tapa(sector: Int): Int = if (sector < 12) CubeColorIndex.YELLOW else CubeColorIndex.WHITE
    }
}

/** Pegatinas del modelo Pochmann que usa el generador. */
internal class MegaminxState(val stickers: IntArray)
