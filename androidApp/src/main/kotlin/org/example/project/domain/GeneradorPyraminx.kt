package org.example.project.domain

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.SecureRandom
import java.util.Random

/** Pyraminx v1 de CuvoTimer. Muestrea un estado legal y devuelve una secuencia óptima. */
internal class GeneradorPyraminx(datos: ByteArray) {
    private val aristas: ShortArray
    private val vertices: ByteArray
    private val distancias: ByteArray

    init {
        val lector = ByteBuffer.wrap(datos).order(ByteOrder.LITTLE_ENDIAN)
        val cabecera = "CUVOPYR\u0001".encodeToByteArray()
        val cantidadAristas = 11_520 * giros.size
        val cantidadVertices = N_VERTICES * giros.size
        val tamanoEsperado = cabecera.size + cantidadAristas * 2 + cantidadVertices + N_ESTADOS / 2
        require(datos.size == tamanoEsperado &&
            ByteArray(cabecera.size).also { lector.get(it) }.contentEquals(cabecera)) {
            "Las tablas de Pyraminx tienen un formato incompatible."
        }

        aristas = ShortArray(cantidadAristas)
        lector.asShortBuffer().get(aristas)
        lector.position(lector.position() + cantidadAristas * 2)
        vertices = ByteArray(cantidadVertices).also { lector.get(it) }
        distancias = ByteArray(N_ESTADOS / 2).also { lector.get(it) }
    }

    private fun distancia(estado: Int): Int =
        (distancias[estado / 2].toInt() ushr (estado % 2 * 4)) and 0x0f

    fun generar(azar: Random = azarSeguro, comprobarCancelacion: () -> Unit = {}): String {
        comprobarCancelacion()
        val puntas = IntArray(nombres.size)
        var estado: Int
        do {
            estado = azar.nextInt(N_ESTADOS)
            for (i in puntas.indices) puntas[i] = azar.nextInt(3)
            // Cada punta desalineada requiere un giro independiente del cuerpo.
        } while (distancia(estado) + puntas.count { it != 0 } < DISTANCIA_MINIMA)

        val cuerpo = ArrayList<String>()
        val movimientos = IntArray(giros.size)
        val destinos = IntArray(giros.size)
        while (estado != 0) {
            val distanciaAnterior = distancia(estado) - 1
            val filaAristas = estado / N_VERTICES * giros.size
            val filaVertices = estado % N_VERTICES * giros.size
            var total = 0
            for (giro in giros.indices) {
                val vecino = aristas[filaAristas + giro].toInt() * N_VERTICES +
                    vertices[filaVertices + giro].toInt()
                if (distancia(vecino) == distanciaAnterior) {
                    movimientos[total] = giro
                    destinos[total++] = vecino
                }
            }
            check(total > 0) { "Las tablas de Pyraminx no contienen un giro óptimo." }
            val elegido = azar.nextInt(total)
            cuerpo.add(giros[movimientos[elegido] xor 1])
            estado = destinos[elegido]
        }
        // Invertir el recorrido desde el estado objetivo reconstruye la mezcla desde resuelto.
        cuerpo.reverse()
        for (i in puntas.indices) {
            if (puntas[i] != 0) cuerpo.add(nombres[i].lowercase() + if (puntas[i] == 2) "'" else "")
        }
        return cuerpo.joinToString(" ")
    }

    private companion object {
        const val N_ESTADOS = 933_120
        const val N_VERTICES = 81
        const val DISTANCIA_MINIMA = 6
        val azarSeguro = SecureRandom()
        val nombres = listOf("U", "L", "R", "B")
        val giros = nombres.flatMap { listOf(it, "$it'") }
    }
}
