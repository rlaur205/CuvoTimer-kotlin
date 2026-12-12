package org.example.project.domain

/** Facelets in U, F, BR, BL, D, B, R, L order, with nine stickers per face. */
class FtoState {
    val stickers: IntArray = IntArray(72) { it / 9 }

    fun applyScramble(scramble: String): Boolean {
        if (scramble.isBlank()) return true
        for (move in scramble.trim().split(Regex("\\s+"))) {
            val match = MOVE.matchEntire(move.replace('’', '\'').replace('′', '\'')) ?: return false
            val cycles = MOVES[match.groupValues[1]] ?: return false
            val turns = when (match.groupValues[2]) {
                "'", "2" -> 2
                else -> 1
            }
            repeat(turns) {
                for (cycle in cycles) {
                    val first = stickers[cycle[0]]
                    stickers[cycle[0]] = stickers[cycle[1]]
                    stickers[cycle[1]] = stickers[cycle[2]]
                    stickers[cycle[2]] = first
                }
            }
        }
        return true
    }

    companion object {
        private val MOVE = Regex("(BR|BL|U|F|D|B|R|L)('?|2)")

        // Each cycle lists destination, source, source for one clockwise face turn.
        // Facelet numbering follows the FTO solver used by the iOS app (Chen Shuang, MIT).
        private val MOVES = mapOf(
            "U" to cycles(0,4,8, 1,6,3, 2,5,7, 9,22,35, 49,63,62, 50,65,61, 51,64,57, 52,68,56, 53,67,54),
            "F" to cycles(0,31,26, 9,13,17, 10,15,12, 11,14,16, 40,54,71, 41,56,70, 42,55,66, 43,59,65, 44,58,63),
            "BR" to cycles(4,17,27, 18,22,26, 19,24,21, 20,23,25, 36,53,58, 37,48,60, 38,52,59, 40,45,62, 41,47,61),
            "BL" to cycles(8,18,13, 27,31,35, 28,33,30, 29,32,34, 36,71,49, 38,70,50, 39,69,46, 43,68,47, 44,67,45),
            "D" to cycles(13,27,26, 14,29,25, 15,28,21, 16,32,20, 17,31,18, 36,40,44, 37,42,39, 38,41,43, 45,58,71),
            "B" to cycles(4,18,35, 5,20,34, 6,19,30, 7,23,29, 8,22,27, 36,67,62, 45,49,53, 46,51,48, 47,50,52),
            "R" to cycles(0,17,22, 1,12,24, 2,16,23, 4,9,26, 5,11,25, 40,53,63, 54,58,62, 55,60,57, 56,59,61),
            "L" to cycles(0,35,13, 2,34,14, 3,33,10, 7,32,11, 8,31,9, 44,54,49, 63,67,71, 64,69,66, 65,68,70),
        )

        private fun cycles(vararg positions: Int): List<IntArray> =
            positions.toList().chunked(3).map { it.toIntArray() }
    }
}
