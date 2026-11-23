package org.example.project.domain

import kotlin.random.Random

/**
 * Generador offline de scrambles en notación oficial WCA para las 14 categorías de TimeCuber.
 */
object ScrambleGenerator {

    private val modifiers = arrayOf("", "'", "2")
    private val axes = arrayOf(
        arrayOf("U", "D"),
        arrayOf("R", "L"),
        arrayOf("F", "B"),
    )

    fun generar(categoria: String, random: Random = Random.Default): String = when (categoria) {
        "2x2" -> generar2x2(random)
        "3x3", "3x3 OH" -> generarNxN(size = 3, length = 20, bld = false, random = random)
        "3x3 BLD" -> generarNxN(size = 3, length = 20, bld = true, random = random)
        "4x4" -> generarNxN(size = 4, length = 44, bld = false, random = random)
        "4x4 BLD" -> generarNxN(size = 4, length = 44, bld = true, random = random)
        "5x5" -> generarNxN(size = 5, length = 60, bld = false, random = random)
        "5x5 BLD" -> generarNxN(size = 5, length = 60, bld = true, random = random)
        "6x6" -> generarNxN(size = 6, length = 80, bld = false, random = random)
        "7x7" -> generarNxN(size = 7, length = 100, bld = false, random = random)
        "Pyraminx" -> generarPyraminx(random)
        "Megaminx" -> generarMegaminx(random)
        "Skewb" -> generarSkewb(random)
        "Square 1" -> generarSquare1(random)
        "FTO" -> generarFto(random)
        else -> generarNxN(size = 3, length = 20, bld = false, random = random)
    }

    private fun generar2x2(random: Random): String {
        val faces = arrayOf("U", "R", "F")
        val length = random.nextInt(9, 12)
        val moves = ArrayList<String>(length)
        var lastFace = -1
        repeat(length) {
            var face: Int
            do {
                face = random.nextInt(faces.size)
            } while (face == lastFace)
            lastFace = face
            moves.add(faces[face] + modifiers[random.nextInt(modifiers.size)])
        }
        return moves.joinToString(" ")
    }

    private fun generarNxN(size: Int, length: Int, bld: Boolean, random: Random): String {
        // Build allowed moves grouped by axis (0=U/D, 1=R/L, 2=F/B)
        data class MoveSpec(val axis: Int, val label: String)

        val pool = mutableListOf<MoveSpec>()
        for (axis in 0..2) {
            val f0 = axes[axis][0]
            val f1 = axes[axis][1]
            pool.add(MoveSpec(axis, f0))
            pool.add(MoveSpec(axis, f1))
            if (size >= 4) {
                pool.add(MoveSpec(axis, "${f0}w"))
            }
            if (size >= 5) {
                pool.add(MoveSpec(axis, "${f1}w"))
            }
            if (size >= 6) {
                pool.add(MoveSpec(axis, "3${f0}w"))
            }
            if (size >= 7) {
                pool.add(MoveSpec(axis, "3${f1}w"))
            }
        }

        val result = ArrayList<String>(length + 2)
        var lastAxis = -1
        val usedOnCurrentAxis = mutableSetOf<String>()

        repeat(length) {
            var candidate: MoveSpec
            while (true) {
                candidate = pool[random.nextInt(pool.size)]
                if (candidate.axis != lastAxis) {
                    lastAxis = candidate.axis
                    usedOnCurrentAxis.clear()
                    usedOnCurrentAxis.add(candidate.label)
                    break
                } else if (candidate.label !in usedOnCurrentAxis) {
                    usedOnCurrentAxis.add(candidate.label)
                    break
                }
            }
            result.add(candidate.label + modifiers[random.nextInt(modifiers.size)])
        }

        if (bld) {
            val widePrefix = if (size >= 6) "3" else ""
            val orient1 = arrayOf("", "${widePrefix}Rw", "${widePrefix}Rw'", "${widePrefix}Rw2", "${widePrefix}Fw", "${widePrefix}Fw'")
            val orient2 = arrayOf("", "${widePrefix}Uw", "${widePrefix}Uw'", "${widePrefix}Uw2")
            val m1 = orient1[random.nextInt(orient1.size)]
            val m2 = orient2[random.nextInt(orient2.size)]
            if (m1.isNotEmpty()) result.add(m1)
            if (m2.isNotEmpty()) result.add(m2)
        }

        return result.joinToString(" ")
    }

    private fun generarPyraminx(random: Random): String {
        val faces = arrayOf("U", "L", "R", "B")
        val tips = arrayOf("u", "l", "r", "b")
        val length = random.nextInt(9, 12)
        val moves = ArrayList<String>(length + 4)
        var last = -1
        repeat(length) {
            var idx: Int
            do {
                idx = random.nextInt(faces.size)
            } while (idx == last)
            last = idx
            val dir = if (random.nextBoolean()) "" else "'"
            moves.add(faces[idx] + dir)
        }
        for (tip in tips) {
            when (random.nextInt(3)) {
                1 -> moves.add(tip)
                2 -> moves.add("$tip'")
            }
        }
        return moves.joinToString(" ")
    }

    private fun generarMegaminx(random: Random): String {
        val parts = ArrayList<String>(77)
        repeat(7) {
            repeat(5) {
                parts.add(if (random.nextBoolean()) "R++" else "R--")
                parts.add(if (random.nextBoolean()) "D++" else "D--")
            }
            parts.add(if (random.nextBoolean()) "U" else "U'")
        }
        return parts.joinToString(" ")
    }

    private fun generarSkewb(random: Random): String {
        val faces = arrayOf("U", "L", "R", "B")
        val length = random.nextInt(9, 12)
        val moves = ArrayList<String>(length)
        var last = -1
        repeat(length) {
            var idx: Int
            do {
                idx = random.nextInt(faces.size)
            } while (idx == last)
            last = idx
            val dir = if (random.nextBoolean()) "" else "'"
            moves.add(faces[idx] + dir)
        }
        return moves.joinToString(" ")
    }

    private fun generarSquare1(random: Random): String {
        val state = Square1State()
        val turns = ArrayList<String>(13)
        val targetSlashes = random.nextInt(11, 14)

        repeat(targetSlashes) {
            val validTop = (0 until 12).filter { state.canSliceTop(it) }
            val validBot = (0 until 12).filter { state.canSliceBottom(it) }
            var u: Int
            var d: Int
            var attempts = 0
            do {
                u = toSignedSquare1(validTop[random.nextInt(validTop.size)])
                d = toSignedSquare1(validBot[random.nextInt(validBot.size)])
                attempts++
            } while (u == 0 && d == 0 && attempts < 10)

            state.applyTurn(u, d)
            state.applySlash()
            turns.add("($u,$d)")
        }

        // Optional final alignment turn
        val finalU = toSignedSquare1(random.nextInt(12))
        val finalD = toSignedSquare1(random.nextInt(12))
        val seq = turns.joinToString(" / ")
        return if (finalU != 0 || finalD != 0) "$seq / ($finalU,$finalD)" else "$seq /"
    }

    private fun toSignedSquare1(step: Int): Int {
        val m = ((step % 12) + 12) % 12
        return if (m > 6) m - 12 else m
    }

    private fun generarFto(random: Random): String {
        val faces = arrayOf("U", "D", "F", "B", "R", "L", "BR", "BL")
        val length = 25
        val moves = ArrayList<String>(length)
        var last = -1
        repeat(length) {
            var idx: Int
            do {
                idx = random.nextInt(faces.size)
            } while (idx == last)
            last = idx
            val dir = if (random.nextBoolean()) "" else "'"
            moves.add(faces[idx] + dir)
        }
        return moves.joinToString(" ")
    }
}
