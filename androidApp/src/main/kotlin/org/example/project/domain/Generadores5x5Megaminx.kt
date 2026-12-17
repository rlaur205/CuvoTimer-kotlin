package org.example.project.domain

import java.nio.ByteBuffer
import java.security.SecureRandom
import java.util.Random

/** Generadores 5x5v2 y Pochmann con los modelos de pegatinas originales de CuvoTimer. */
internal class Generadores5x5Megaminx(datos: ByteArray) {
    private val firmas: IntArray
    private val distancias: ByteArray
    private val giros5x5: Array<ShortArray>
    private val girosMegaminx: Array<ShortArray>
    private val girosSimplesMegaminx: Array<ShortArray>

    init {
        val lector = ByteBuffer.wrap(datos)
        fun extraer(cantidad: Int) = ByteArray(cantidad).also { lector.get(it) }
        require(datos.size == 12_828 && extraer(8).contentEquals("CUVO5MX\u0001".encodeToByteArray())) {
            "Las tablas de 5×5 y Megaminx tienen un formato incompatible."
        }
        firmas = IntArray(36) { lector.get().toInt() and 0xff }
        distancias = extraer(256)
        fun mapa(cantidad: Int) = ShortArray(cantidad) { (lector.get().toInt() and 0xff).toShort() }
        giros5x5 = Array(36) { mapa(150) }
        girosMegaminx = Array(6) { mapa(132) }
        girosSimplesMegaminx = Array(48) { mapa(132) }
    }

    fun generar5x5(azar: Random = azarSeguro, comprobarCancelacion: () -> Unit = {}): String {
        while (true) {
            comprobarCancelacion()
            val estado = EstadoPegatinasScramble(6, 25)
            var eje = -1
            var capa = -1
            var sentido = 1
            var firma = 0
            val giros = ArrayList<String>(60)
            val opciones = IntArray(36)
            val siguientes = IntArray(36)
            repeat(60) {
                var cantidad = 0
                for (giro in nombres5x5.indices) {
                    val paso = firmas[giro]
                    val siguiente: Int
                    if (giro / 12 != eje) {
                        siguiente = paso
                    } else {
                        if ((capa5x5(giro) - capa) * sentido <= 0) continue
                        siguiente = sumar(firma, paso)
                        if (distancias[siguiente].toInt() != distancias[firma] + 1) continue
                    }
                    opciones[cantidad] = giro
                    siguientes[cantidad++] = siguiente
                }
                val indice = azar.nextInt(cantidad)
                val giro = opciones[indice]
                if (giro / 12 != eje) sentido = if (azar.nextBoolean()) 1 else -1
                eje = giro / 12
                capa = capa5x5(giro)
                firma = siguientes[indice]
                giros.add(nombres5x5[giro])
                estado.aplicar(giros5x5[giro])
            }
            if (estado.esMezcla(giros5x5)) return giros.joinToString(" ")
        }
    }

    fun generar5x5Ciegas(azar: Random = azarSeguro, comprobarCancelacion: () -> Unit = {}): String {
        val orientacion = azar.nextInt(24)
        while (true) {
            val cuerpo = generar5x5(azar, comprobarCancelacion)
            comprobarCancelacion()
            val mezcla = GeneradorCiegas.formatear(5, orientacion, cuerpo)
            comprobarCancelacion()
            if (mezcla != null) return mezcla
        }
    }

    fun generarMegaminx(azar: Random = azarSeguro, comprobarCancelacion: () -> Unit = {}): String {
        while (true) {
            comprobarCancelacion()
            val estado = EstadoPegatinasScramble(12, 11)
            val filas = List(7) {
                val giros = ArrayList<String>(11)
                var giroD = 2
                repeat(5) {
                    val giroR = azar.nextInt(2)
                    giroD = 2 + azar.nextInt(2)
                    estado.aplicar(girosMegaminx[giroR])
                    estado.aplicar(girosMegaminx[giroD])
                    giros.add(nombresMegaminx[giroR])
                    giros.add(nombresMegaminx[giroD])
                }
                // En Pochmann, U sigue el sentido del último D de la fila.
                val cierre = giroD + 2
                estado.aplicar(girosMegaminx[cierre])
                giros.add(nombresMegaminx[cierre])
                giros.joinToString(" ")
            }
            if (estado.esMezcla(girosSimplesMegaminx)) return filas.joinToString("\n")
        }
    }

    fun estadoMegaminx(scramble: String): MegaminxState? {
        val estado = EstadoPegatinasScramble(12, 11)
        for (giro in scramble.trim().split(SEPARADOR_GIROS)) {
            if (giro.isEmpty()) continue
            val indice = nombresMegaminx.indexOf(giro.replace('’', '\'').replace('′', '\''))
            if (indice < 0) return null
            estado.aplicar(girosMegaminx[indice])
        }
        return MegaminxState(estado.colores())
    }

    companion object {
        private val azarSeguro = SecureRandom()
        private val nombres5x5 = "RLUDFB".flatMap { cara ->
            listOf("", "w").flatMap { ancho -> listOf("", "2", "'").map { cara + ancho + it } }
        }
        private val nombresMegaminx = listOf("R++", "R--", "D++", "D--", "U", "U'")

        fun filasMegaminx(texto: String): String {
            val giros = texto.trim().split(Regex("\\s+"))
            if (giros.size != 77) return texto
            return giros.chunked(11).joinToString("\n") { it.joinToString(" ") }
        }

        private fun capa5x5(giro: Int): Int {
            val tramo = giro % 12 / 3
            return if (tramo < 2) tramo else 5 - tramo
        }

        /** Suma módulo 4 en cuatro campos independientes de dos bits. */
        private fun sumar(a: Int, b: Int): Int = ((a and 0x55) + (b and 0x55)) xor ((a xor b) and 0xaa)
    }
}
