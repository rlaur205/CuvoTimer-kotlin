package org.example.project.domain

internal class EstadoPegatinasScramble(caras: Int, private val pegatinasPorCara: Int) {
    private var actual = ByteArray(caras * pegatinasPorCara) { (it / pegatinasPorCara).toByte() }
    private var siguiente = ByteArray(actual.size)

    fun aplicar(mapa: ShortArray) {
        for (i in mapa.indices) siguiente[i] = actual[mapa[i].toInt()]
        val anterior = actual
        actual = siguiente
        siguiente = anterior
    }

    fun colores(): IntArray = IntArray(actual.size) { actual[it].toInt() }

    fun esMezcla(girosSimples: Array<ShortArray>): Boolean =
        !resuelto { actual[it] } && girosSimples.none { mapa ->
            resuelto { actual[mapa[it].toInt()] }
        }

    private inline fun resuelto(color: (Int) -> Byte): Boolean {
        for (cara in actual.indices step pegatinasPorCara) {
            val primero = color(cara)
            for (i in cara + 1 ..< cara + pegatinasPorCara) {
                if (color(i) != primero) return false
            }
        }
        return true
    }
}
