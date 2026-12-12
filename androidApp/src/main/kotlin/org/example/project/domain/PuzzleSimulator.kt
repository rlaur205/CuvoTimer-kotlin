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
private val CUBE_MOVE = Regex("([1-9][0-9]*)?([URFDLBurfdlbxyzXYZ])(w?)(2'?|'?)")

class NxNCubeState(val n: Int) {
    // 0: U, 1: R, 2: F, 3: D, 4: L, 5: B
    val faces: Array<IntArray> = Array(6) { face -> IntArray(n * n) { face } }

    fun sticker(face: Int, row: Int, col: Int): Int = faces[face][row * n + col]

    private fun set(face: Int, row: Int, col: Int, color: Int) {
        faces[face][row * n + col] = color
    }

    fun applyScramble(scramble: String): Boolean {
        val tokens = scramble.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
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
                set(2, k, c, sticker(1, k, c))
                set(1, k, c, sticker(5, k, c))
                set(5, k, c, sticker(4, k, c))
                set(4, k, c, tmp)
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
                set(2, r, c, sticker(4, r, c))
                set(4, r, c, sticker(5, r, c))
                set(5, r, c, sticker(1, r, c))
                set(1, r, c, tmp)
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
                set(2, i, c, sticker(3, i, c))
                set(3, i, c, sticker(5, n - 1 - i, k))
                set(5, n - 1 - i, k, sticker(0, i, c))
                set(0, i, c, tmp)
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
                set(2, i, k, sticker(0, i, k))
                set(0, i, k, sticker(5, n - 1 - i, bCol))
                set(5, n - 1 - i, bCol, sticker(3, i, k))
                set(3, i, k, tmp)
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
                set(0, uRow, i, sticker(4, n - 1 - i, lCol))
                set(4, n - 1 - i, lCol, sticker(3, k, n - 1 - i))
                set(3, k, n - 1 - i, sticker(1, i, k))
                set(1, i, k, tmp)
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
                set(0, k, i, sticker(1, i, rCol))
                set(1, i, rCol, sticker(3, dRow, n - 1 - i))
                set(3, dRow, n - 1 - i, sticker(4, n - 1 - i, k))
                set(4, n - 1 - i, k, tmp)
            }
        }
    }
}

/**
 * Simulador de Pyraminx (4 caras de 9 triángulos cada una: 0=F Verde, 1=L Rojo, 2=R Azul, 3=D Amarillo).
 * Índices por cara (triángulo apuntando hacia arriba):
 *       0
 *     1 2 3
 *   4 5 6 7 8
 */
class PyraminxState {
    // 0: F(Green=2), 1: L(Red=1), 2: R(Blue=5), 3: D(Yellow=3)
    val faces: Array<IntArray> = arrayOf(
        IntArray(9) { CubeColorIndex.GREEN },
        IntArray(9) { CubeColorIndex.RED },
        IntArray(9) { CubeColorIndex.BLUE },
        IntArray(9) { CubeColorIndex.YELLOW },
    )

    fun applyScramble(scramble: String): Boolean {
        val tokens = scramble.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        for (raw in tokens) {
            val ccw = raw.endsWith("'") || raw.endsWith("′") || raw.endsWith("’")
            val move = if (ccw) raw.dropLast(1) else raw
            if (move.length != 1 || move.single() !in "uUlLrRbB") return false
            val reps = if (ccw) 2 else 1
            repeat(reps) {
                when (move) {
                    "u" -> turnTipU()
                    "U" -> { turnTipU(); turnBodyU() }
                    "l" -> turnTipL()
                    "L" -> { turnTipL(); turnBodyL() }
                    "r" -> turnTipR()
                    "R" -> { turnTipR(); turnBodyR() }
                    "b" -> turnTipB()
                    "B" -> { turnTipB(); turnBodyB() }
                }
            }
        }
        return true
    }

    private fun cycle3(f1: Int, i1: Int, f2: Int, i2: Int, f3: Int, i3: Int) {
        val tmp = faces[f1][i1]
        faces[f1][i1] = faces[f3][i3]
        faces[f3][i3] = faces[f2][i2]
        faces[f2][i2] = tmp
    }

    // U vertex touches top (0) of F, L, R. CW from above: F -> L -> R -> F
    private fun turnTipU() = cycle3(0, 0, 1, 0, 2, 0)
    private fun turnBodyU() {
        cycle3(0, 1, 1, 1, 2, 1)
        cycle3(0, 2, 1, 2, 2, 2)
        cycle3(0, 3, 1, 3, 2, 3)
    }

    // L vertex touches F(4), D(4), L(8). CW looking at L: F -> D -> L -> F
    private fun turnTipL() = cycle3(0, 4, 3, 4, 1, 8)
    private fun turnBodyL() {
        cycle3(0, 1, 3, 6, 1, 7)
        cycle3(0, 5, 3, 5, 1, 6)
        cycle3(0, 6, 3, 1, 1, 3)
    }

    // R vertex touches F(8), R(4), D(8). CW looking at R: F -> R -> D -> F
    private fun turnTipR() = cycle3(0, 8, 2, 4, 3, 8)
    private fun turnBodyR() {
        cycle3(0, 3, 2, 6, 3, 7)
        cycle3(0, 7, 2, 5, 3, 6)
        cycle3(0, 6, 2, 1, 3, 3)
    }

    // B vertex touches L(4), D(0), R(8). CW looking at B: L -> D -> R -> L
    private fun turnTipB() = cycle3(1, 4, 3, 0, 2, 8)
    private fun turnBodyB() {
        cycle3(1, 1, 3, 3, 2, 7)
        cycle3(1, 5, 3, 2, 2, 6)
        cycle3(1, 6, 3, 1, 2, 3)
    }
}

/**
 * Simulador de Skewb (6 caras × 5 stickers: 0=Centro, 1=TL, 2=TR, 3=BR, 4=BL).
 * Caras: 0=U(Blanco), 1=R(Rojo), 2=F(Verde), 3=D(Amarillo), 4=L(Naranja), 5=B(Azul).
 */
class SkewbState {
    val faces: Array<IntArray> = Array(6) { face -> IntArray(5) { face } }

    fun applyScramble(scramble: String): Boolean {
        val tokens = scramble.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        for (raw in tokens) {
            val ccw = raw.endsWith("'") || raw.endsWith("′") || raw.endsWith("’")
            val move = if (ccw) raw.dropLast(1) else raw
            if (move.length != 1 || move.single() !in "URLB") return false
            val reps = if (ccw) 2 else 1
            repeat(reps) {
                when (move) {
                    "U" -> turnU()
                    "R" -> turnR()
                    "L" -> turnL()
                    "B" -> turnB()
                }
            }
        }
        return true
    }

    private fun cycle3(f1: Int, i1: Int, f2: Int, i2: Int, f3: Int, i3: Int) {
        val tmp = faces[f1][i1]
        faces[f1][i1] = faces[f3][i3]
        faces[f3][i3] = faces[f2][i2]
        faces[f2][i2] = tmp
    }

    // WCA FCN Skewb moves (corners: U=ULB, R=DFR? Standard WCA: U=UBL, R=DRB, L=DFL, B=DBL)
    private fun turnU() {
        cycle3(0, 0, 5, 0, 4, 0)
        cycle3(0, 1, 5, 2, 4, 1)
        cycle3(0, 2, 5, 3, 4, 4)
        cycle3(0, 4, 5, 1, 4, 2)
        cycle3(2, 1, 1, 2, 3, 4)
    }

    private fun turnR() {
        cycle3(1, 0, 3, 0, 5, 0)
        cycle3(1, 3, 3, 3, 5, 4)
        cycle3(1, 2, 3, 4, 5, 1)
        cycle3(1, 4, 3, 2, 5, 3)
        cycle3(0, 2, 2, 3, 4, 4)
    }

    private fun turnL() {
        cycle3(4, 0, 2, 0, 3, 0)
        cycle3(4, 3, 2, 4, 3, 1)
        cycle3(4, 2, 2, 3, 3, 4)
        cycle3(4, 4, 2, 1, 3, 2)
        cycle3(0, 4, 1, 4, 5, 3)
    }

    private fun turnB() {
        cycle3(5, 0, 3, 0, 4, 0)
        cycle3(5, 3, 3, 4, 4, 4)
        cycle3(5, 2, 3, 3, 4, 1)
        cycle3(5, 4, 3, 1, 4, 3)
        cycle3(0, 1, 1, 3, 2, 4)
    }
}

/**
 * Simulador exacto de Square-1 (12 sectores de 30° en capa superior e inferior).
 */
class Square1State {
    // IDs 0..3 = top corners (2 slots each), 4..7 = top edges (1 slot each)
    // IDs 8..11 = bottom corners (2 slots each), 12..15 = bottom edges (1 slot each)
    // Indices 0..5 = right half (slashed), 6..11 = left half
    val top = intArrayOf(0, 0, 4, 1, 1, 5, 2, 2, 6, 3, 3, 7)
    val bottom = intArrayOf(8, 8, 12, 9, 9, 13, 10, 10, 14, 11, 11, 15)

    fun isTopPiece(pieceId: Int): Boolean = pieceId < 8

    fun canSliceTop(shiftCW: Int): Boolean {
        val shifted = rotated(top, shiftCW)
        return shifted[0] != shifted[11] && shifted[5] != shifted[6]
    }

    fun canSliceBottom(shiftCW: Int): Boolean {
        val shifted = rotated(bottom, shiftCW)
        return shifted[0] != shifted[11] && shifted[5] != shifted[6]
    }

    fun applyTurn(u: Int, d: Int) {
        val nt = rotated(top, u)
        // La capa inferior se lee desde el lado opuesto.
        val nb = rotated(bottom, -(d % 12))
        nt.copyInto(top)
        nb.copyInto(bottom)
    }

    fun applySlash() {
        for (i in 0 until 6) {
            val tmp = top[i]
            top[i] = bottom[5 - i]
            bottom[5 - i] = tmp
        }
    }

    fun applyScramble(scramble: String): Boolean {
        val regex = Regex("""\(\s*(-?\d+)\s*,\s*(-?\d+)\s*\)|/""")
        var fin = 0
        for (match in regex.findAll(scramble)) {
            if (scramble.substring(fin, match.range.first).isNotBlank()) return false
            if (match.value == "/") {
                if (!canSliceTop(0) || !canSliceBottom(0)) return false
                applySlash()
            } else {
                val u = match.groupValues[1].toIntOrNull() ?: return false
                val d = match.groupValues[2].toIntOrNull() ?: return false
                applyTurn(u, d)
            }
            fin = match.range.last + 1
        }
        return scramble.substring(fin).isBlank()
    }

    private fun rotated(arr: IntArray, shift: Int): IntArray {
        val s = ((shift % 12) + 12) % 12
        return IntArray(12) { i -> arr[(i - s + 12) % 12] }
    }
}

/**
 * Simulador determinista de Megaminx (12 caras pentagonales × 11 stickers: 0=centro, 1..5=esquinas, 6..10=aristas).
 */
class MegaminxState {
    // 12 faces, each initialized with its own color index 0..11
    val faces: Array<IntArray> = Array(12) { face -> IntArray(11) { face } }

    fun applyScramble(scramble: String): Boolean {
        val tokens = scramble.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        for (token in tokens) {
            when (token) {
                "U" -> turnU(cw = true)
                "U'", "U′", "U’" -> turnU(cw = false)
                "R++" -> turnR(cw = true)
                "R--" -> turnR(cw = false)
                "D++" -> turnD(cw = true)
                "D--" -> turnD(cw = false)
                else -> return false
            }
        }
        return true
    }

    private fun rotateFace(f: Int, stepsCW: Int) {
        val s = ((stepsCW % 5) + 5) % 5
        val corners = IntArray(5) { faces[f][1 + it] }
        val edges = IntArray(5) { faces[f][6 + it] }
        for (i in 0 until 5) {
            faces[f][1 + (i + s) % 5] = corners[i]
            faces[f][6 + (i + s) % 5] = edges[i]
        }
    }

    private fun turnU(cw: Boolean) {
        val dir = if (cw) 1 else 4
        rotateFace(0, dir)
        val ring = intArrayOf(1, 2, 3, 4, 5)
        repeat(dir) {
            val savedC1 = faces[ring[4]][1]
            val savedE = faces[ring[4]][6]
            val savedC2 = faces[ring[4]][2]
            for (k in 4 downTo 1) {
                faces[ring[k]][1] = faces[ring[k - 1]][1]
                faces[ring[k]][6] = faces[ring[k - 1]][6]
                faces[ring[k]][2] = faces[ring[k - 1]][2]
            }
            faces[ring[0]][1] = savedC1
            faces[ring[0]][6] = savedE
            faces[ring[0]][2] = savedC2
        }
    }

    private fun turnR(cw: Boolean) {
        val dir = if (cw) 2 else 3
        val rightFaces = intArrayOf(0, 2, 7, 11, 8, 3)
        repeat(dir) {
            val saved = faces[rightFaces.last()].copyOf()
            for (k in rightFaces.lastIndex downTo 1) {
                val src = faces[rightFaces[k - 1]]
                val dst = faces[rightFaces[k]]
                for (i in listOf(2, 3, 7, 8)) {
                    dst[i] = src[i]
                }
            }
            for (i in listOf(2, 3, 7, 8)) {
                faces[rightFaces[0]][i] = saved[i]
            }
            rotateFace(2, 1)
            rotateFace(7, 1)
        }
    }

    private fun turnD(cw: Boolean) {
        val dir = if (cw) 2 else 3
        val bottomRing = intArrayOf(6, 7, 8, 9, 10)
        repeat(dir) {
            rotateFace(11, 1)
            val saved = faces[bottomRing[4]].copyOf()
            for (k in 4 downTo 1) {
                faces[bottomRing[k]] = faces[bottomRing[k - 1]].copyOf()
            }
            faces[bottomRing[0]] = saved
            // Also cycle lower stickers of upper ring faces 1..5
            val saved3 = faces[5][3]
            val saved4 = faces[5][4]
            val saved8 = faces[5][8]
            val saved9 = faces[5][9]
            for (k in 5 downTo 2) {
                faces[k][3] = faces[k - 1][3]
                faces[k][4] = faces[k - 1][4]
                faces[k][8] = faces[k - 1][8]
                faces[k][9] = faces[k - 1][9]
            }
            faces[1][3] = saved3
            faces[1][4] = saved4
            faces[1][8] = saved8
            faces[1][9] = saved9
        }
    }
}
