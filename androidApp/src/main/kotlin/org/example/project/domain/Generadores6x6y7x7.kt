package org.example.project.domain

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.SecureRandom
import java.util.Random

/** Giros aleatorios y orden por eje de los prototipos originales de CuvoTimer. */
internal class Generadores6x6y7x7(datos: ByteArray) {
    enum class Cubo(val longitud: Int) {
        SEIS(80),
        SIETE(100),
    }

    private class Modelo(
        val disponibles: IntArray,
        val firmas: IntArray,
        val distancias: ByteArray,
        val mapas: Array<ShortArray>,
        val pegatinasPorCara: Int,
    )

    private val seis: Modelo
    private val siete: Modelo

    init {
        val lector = ByteBuffer.wrap(datos).order(ByteOrder.LITTLE_ENDIAN)
        val errorFormato = "Las tablas de 6×6 y 7×7 tienen un formato incompatible."
        fun bytes(cantidad: Int) = ByteArray(cantidad).also { lector.get(it) }
        require(datos.size == 60_525 && bytes(8).contentEquals("CUVO67X\u0001".encodeToByteArray())) {
            errorFormato
        }
        fun modelo(n: Int, cantidadDisponibles: Int): Modelo {
            require(lector.get().toInt() == cantidadDisponibles) { errorFormato }
            val disponibles = IntArray(cantidadDisponibles) { lector.get().toInt() }
            val firmas = IntArray(nombres.size) { lector.short.toInt() }
            val distancias = bytes(1 shl (2 * (n - 1)))
            val area = n * n
            val mapas = Array(nombres.size) { ShortArray(6 * area) { lector.short } }
            return Modelo(disponibles, firmas, distancias, mapas, area)
        }
        seis = modelo(6, 45)
        siete = modelo(7, 54)
    }

    fun generar(cubo: Cubo, azar: Random = azarSeguro, comprobarCancelacion: () -> Unit = {}): String {
        val modelo = if (cubo == Cubo.SEIS) seis else siete
        val candidatos = IntArray(modelo.disponibles.size)
        val firmasSiguientes = IntArray(modelo.disponibles.size)
        while (true) {
            comprobarCancelacion()
            val estado = EstadoPegatinasScramble(6, modelo.pegatinasPorCara)
            val secuencia = IntArray(cubo.longitud)
            var eje = -1
            var firma = 0
            for (i in secuencia.indices) {
                var cantidad = 0
                for (giro in modelo.disponibles) {
                    val paso = modelo.firmas[giro]
                    val siguiente: Int
                    if (giro / 18 != eje) siguiente = paso
                    else {
                        siguiente = sumar(firma, paso)
                        if (modelo.distancias[siguiente].toInt() != modelo.distancias[firma] + 1) continue
                    }
                    candidatos[cantidad] = giro
                    firmasSiguientes[cantidad++] = siguiente
                }
                val indice = azar.nextInt(cantidad)
                val giro = candidatos[indice]
                secuencia[i] = giro
                eje = giro / 18
                firma = firmasSiguientes[indice]
                estado.aplicar(modelo.mapas[giro])
            }
            if (estado.esMezcla(modelo.mapas)) return ordenar(secuencia, azar)
        }
    }

    private companion object {
        val azarSeguro = SecureRandom()
        val nombres = "RLUDFB".flatMap { cara ->
            listOf(cara.toString(), "${cara}w", "3${cara}w").flatMap { giro ->
                listOf("", "2", "'").map { giro + it }
            }
        }

        /** Suma módulo 4 en campos independientes de dos bits. */
        fun sumar(a: Int, b: Int): Int = ((a and 0x555) + (b and 0x555)) xor ((a xor b) and 0xaaa)

        fun capa(giro: Int): Int {
            val tramo = giro % 18 / 3
            return if (tramo < 3) tramo else 8 - tramo
        }

        fun ordenar(secuencia: IntArray, azar: Random): String {
            val giros = ArrayList<String>(secuencia.size)
            var inicio = 0
            while (inicio < secuencia.size) {
                val eje = secuencia[inicio] / 18
                var fin = inicio + 1
                while (fin < secuencia.size && secuencia[fin] / 18 == eje) fin++
                // Dentro del eje los giros conmutan; se elige el sentido al presentar el bloque.
                val descendente = azar.nextBoolean()
                val bloque = secuencia.slice(inicio..<fin).sortedBy { if (descendente) -capa(it) else capa(it) }
                for (giro in bloque) giros.add(nombres[giro])
                inicio = fin
            }
            return giros.joinToString(" ")
        }
    }
}
