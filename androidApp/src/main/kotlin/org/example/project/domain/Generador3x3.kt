package org.example.project.domain

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.SecureRandom
import java.util.Random

/** Muestreo uniforme y búsqueda de dos fases del generador 3x3v2 de CuvoTimer. */
internal class Generador3x3(datos: ByteArray) {
    private val modelo = Modelo(datos)

    fun generar(azar: Random = azarSeguro, comprobarCancelacion: () -> Unit = {}): String {
        comprobarCancelacion()
        return resolver(muestrear(azar), azar, comprobarCancelacion).also { comprobarCancelacion() }
    }

    fun generarCiegas(azar: Random = azarSeguro, comprobarCancelacion: () -> Unit = {}): String {
        comprobarCancelacion()
        var estado = muestrear(azar)
        val orientacion = azar.nextInt(24)
        for (giro in GeneradorCiegas.ajuste3x3(orientacion)) {
            estado = estado.seguidoDe(modelo.movimientos[giro])
        }
        val cuerpo = resolver(estado, azar, comprobarCancelacion)
        comprobarCancelacion()
        val mezcla = GeneradorCiegas.formatear(3, orientacion, cuerpo)
        comprobarCancelacion()
        return checkNotNull(mezcla) { "No se pudo orientar la mezcla de 3×3 BLD." }
    }

    private fun muestrear(azar: Random): Estado {
        var estado: Estado
        do {
            estado = Estado.aleatorio(azar)
        } while (modelo.faciles.any { it.coincide(estado) })
        return estado
    }

    private fun resolver(estado: Estado, azar: Random, comprobarCancelacion: () -> Unit): String {
        val desdeInverso = azar.nextBoolean()
        val objetivo = if (desdeInverso) estado.inverso() else estado
        val ejes = modelo.rotaciones.shuffled(azar)
        for (eje in ejes) {
            buscar(objetivo, eje, 21, true, azar, comprobarCancelacion)?.let {
                return formatear(it, desdeInverso)
            }
        }
        // El respaldo amplía la longitud permitida para el mismo estado.
        for (limite in intArrayOf(22, 23, 24, 26, 30)) {
            buscar(objetivo, ejes[0], limite, false, azar, comprobarCancelacion)?.let {
                return formatear(it, desdeInverso)
            }
        }
        error("No se encontró una secuencia para el estado de 3×3.")
    }

    private fun buscar(
        objetivo: Estado,
        eje: Rotacion,
        limite: Int,
        acotada: Boolean,
        azar: Random,
        comprobarCancelacion: () -> Unit,
    ): List<Int>? {
        val rotado = eje.inversa.seguidoDe(objetivo).seguidoDe(eje.directa)
        return Busqueda(modelo, rotado, limite, azar, acotada, comprobarCancelacion)
            .resolver()?.map { eje.giros[it] }
    }

    private class Estado(val pc: IntArray, val oc: IntArray, val pa: IntArray, val oa: IntArray) {
        fun coincide(otro: Estado): Boolean =
            pc.contentEquals(otro.pc) && oc.contentEquals(otro.oc) &&
                pa.contentEquals(otro.pa) && oa.contentEquals(otro.oa)

        fun seguidoDe(siguiente: Estado): Estado = Estado(
            IntArray(8) { pc[siguiente.pc[it]] },
            IntArray(8) { (oc[siguiente.pc[it]] + siguiente.oc[it]) % 3 },
            IntArray(12) { pa[siguiente.pa[it]] },
            IntArray(12) { (oa[siguiente.pa[it]] + siguiente.oa[it]) % 2 },
        )

        fun inverso(): Estado {
            val invPC = IntArray(8)
            val invOC = IntArray(8)
            val invPA = IntArray(12)
            val invOA = IntArray(12)
            for (i in pc.indices) {
                invPC[pc[i]] = i
                invOC[pc[i]] = (3 - oc[i]) % 3
            }
            for (i in pa.indices) {
                invPA[pa[i]] = i
                invOA[pa[i]] = oa[i]
            }
            return Estado(invPC, invOC, invPA, invOA)
        }

        companion object {
            val resuelto = Estado(IntArray(8) { it }, IntArray(8), IntArray(12) { it }, IntArray(12))

            fun aleatorio(azar: Random): Estado {
                val esquinas = (0..<8).shuffled(azar).toIntArray()
                val aristas = (0..<12).shuffled(azar).toIntArray()
                if (paridad(esquinas) != paridad(aristas)) {
                    // Un intercambio fijo mantiene uniforme el muestreo entre permutaciones válidas.
                    val primera = aristas[0]
                    aristas[0] = aristas[1]
                    aristas[1] = primera
                }
                return Estado(esquinas, orientaciones(8, 3, azar), aristas, orientaciones(12, 2, azar))
            }

            private fun paridad(piezas: IntArray): Int {
                var resultado = 0
                for (i in piezas.indices) {
                    for (j in 0..<i) if (piezas[j] > piezas[i]) resultado = resultado xor 1
                }
                return resultado
            }

            private fun orientaciones(cantidad: Int, base: Int, azar: Random): IntArray {
                val valores = IntArray(cantidad)
                for (i in 0..<valores.lastIndex) valores[i] = azar.nextInt(base)
                valores[valores.lastIndex] = (base - valores.sum() % base) % base
                return valores
            }
        }
    }

    private class Lector(datos: ByteArray) {
        private val buffer = ByteBuffer.wrap(datos).order(ByteOrder.LITTLE_ENDIAN)

        init {
            val cabecera = "CUVO333\u0001".encodeToByteArray()
            require(datos.size == 5_824_459 && bytes(cabecera.size).contentEquals(cabecera)) {
                "Las tablas de 3×3 tienen un formato incompatible."
            }
        }

        fun bytes(cantidad: Int): ByteArray = ByteArray(cantidad).also { buffer.get(it) }

        fun palabras(cantidad: Int): ShortArray = ShortArray(cantidad).also {
            buffer.asShortBuffer().get(it)
            buffer.position(buffer.position() + cantidad * 2)
        }

        fun enteros(cantidad: Int): IntArray = IntArray(cantidad) { buffer.get().toInt() and 0xff }

        fun estado(): Estado = Estado(enteros(8), enteros(8), enteros(12), enteros(12))
    }

    private class Fase(val giros: IntArray, a: Int, b: Int, private val ancho: Int, lector: Lector) {
        val tablaA = lector.palabras(a * giros.size)
        val tablaB = lector.palabras(b * giros.size)
        val tablaC = lector.palabras(ancho * giros.size)
        private val distAC = lector.bytes(a * ancho)
        private val distBC = lector.bytes(b * ancho)

        fun distancia(a: Int, b: Int, c: Int): Int =
            maxOf(distAC[a * ancho + c].toInt() and 0xff, distBC[b * ancho + c].toInt() and 0xff)

        fun opciones(azar: Random): Array<IntArray> {
            val orden = giros.indices.shuffled(azar)
            return Array(7) { anterior ->
                // Las caras opuestas conmutan. Se explora un solo orden.
                if (anterior == 6) orden.toIntArray() else orden.filter { i ->
                    val cara = giros[i] / 3
                    cara != anterior && !(cara == (anterior xor 1) && cara < anterior)
                }.toIntArray()
            }
        }
    }

    private class Rotacion(val directa: Estado, val inversa: Estado, val giros: IntArray)

    private class Modelo(datos: ByteArray) {
        val faseUno: Fase
        val faseDos: Fase
        val cortes: ShortArray
        val movimientos: Array<Estado>
        val rotaciones: List<Rotacion>
        val faciles: List<Estado>

        init {
            val lector = Lector(datos)
            faseUno = Fase(IntArray(18) { it }, 2187, 2048, 495, lector)
            val girosDos = (0..<18).filter { it in 6..<12 || it % 3 == 1 }.toIntArray()
            faseDos = Fase(girosDos, 40_320, 40_320, 24, lector)
            cortes = lector.palabras(1 shl 12)
            movimientos = Array(18) { lector.estado() }
            faciles = movimientos.toList() + Estado.resuelto
            rotaciones = List(3) { Rotacion(lector.estado(), lector.estado(), lector.enteros(18)) }
        }
    }

    private class Busqueda(
        private val modelo: Modelo,
        private val objetivo: Estado,
        private val limite: Int,
        azar: Random,
        acotada: Boolean,
        private val comprobarCancelacion: () -> Unit,
    ) {
        private val opcionesUno = modelo.faseUno.opciones(azar)
        private val opcionesDos = modelo.faseDos.opciones(azar)
        private val maxNodosUno = if (acotada) 35_000 else Int.MAX_VALUE
        private val maxNodosDos = if (acotada) 20_000 else Int.MAX_VALUE
        private val caminoUno = IntArray(12)
        private val caminoDos = IntArray(18)
        private var profundidadDos = 0
        private var nodosUno = 0
        private var nodosDos = 0

        fun resolver(): List<Int>? {
            comprobarCancelacion()
            val a = codigo(objetivo.oc, 3)
            val b = codigo(objetivo.oa, 2)
            var mascara = 0
            for (i in objetivo.pa.indices) if (objetivo.pa[i] >= 8) mascara = mascara or (1 shl i)
            val c = modelo.cortes[mascara].toInt() and 0xffff
            val minimo = modelo.faseUno.distancia(a, b, c)
            for (profundidad in minimo..minOf(12, limite)) {
                if (buscarUno(a, b, c, profundidad, 6, 0)) {
                    return caminoUno.take(profundidad) + caminoDos.take(profundidadDos)
                }
                if (nodosUno > maxNodosUno) break
            }
            return null
        }

        private fun buscarUno(a: Int, b: Int, c: Int, restantes: Int, anterior: Int, nivel: Int): Boolean {
            val fase = modelo.faseUno
            if (fase.distancia(a, b, c) > restantes) return false
            if (restantes == 0) return iniciarDos(nivel)
            if (a == 0 && b == 0 && c == 0) return false

            if (++nodosUno > maxNodosUno) return false
            if (nodosUno % 1024 == 0) comprobarCancelacion()
            val filaA = a * fase.giros.size
            val filaB = b * fase.giros.size
            val filaC = c * fase.giros.size
            for (i in opcionesUno[anterior]) {
                val giro = fase.giros[i]
                caminoUno[nivel] = giro
                if (buscarUno(
                        fase.tablaA[filaA + i].toInt() and 0xffff,
                        fase.tablaB[filaB + i].toInt() and 0xffff,
                        fase.tablaC[filaC + i].toInt() and 0xffff,
                        restantes - 1, giro / 3, nivel + 1,
                    )
                ) return true
                if (nodosUno > maxNodosUno) return false
            }
            return false
        }

        private fun iniciarDos(profundidadUno: Int): Boolean {
            comprobarCancelacion()
            var estado = objetivo
            for (i in 0..<profundidadUno) estado = estado.seguidoDe(modelo.movimientos[caminoUno[i]])
            val a = rango(estado.pc, 0, 8)
            val b = rango(estado.pa, 0, 8)
            val c = rango(estado.pa, 8, 12)
            val minimo = modelo.faseDos.distancia(a, b, c)
            val anterior = if (profundidadUno == 0) 6 else caminoUno[profundidadUno - 1] / 3
            nodosDos = 0
            for (profundidad in minimo..minOf(18, limite - profundidadUno)) {
                if (buscarDos(a, b, c, profundidad, anterior, 0)) {
                    profundidadDos = profundidad
                    return true
                }
                if (nodosDos > maxNodosDos) return false
            }
            return false
        }

        private fun buscarDos(a: Int, b: Int, c: Int, restantes: Int, anterior: Int, nivel: Int): Boolean {
            val fase = modelo.faseDos
            if (fase.distancia(a, b, c) > restantes) return false
            if (restantes == 0) return true

            if (++nodosDos > maxNodosDos) return false
            if (nodosDos % 1024 == 0) comprobarCancelacion()
            val filaA = a * fase.giros.size
            val filaB = b * fase.giros.size
            val filaC = c * fase.giros.size
            for (i in opcionesDos[anterior]) {
                val giro = fase.giros[i]
                caminoDos[nivel] = giro
                if (buscarDos(
                        fase.tablaA[filaA + i].toInt() and 0xffff,
                        fase.tablaB[filaB + i].toInt() and 0xffff,
                        fase.tablaC[filaC + i].toInt() and 0xffff,
                        restantes - 1, giro / 3, nivel + 1,
                    )
                ) return true
                if (nodosDos > maxNodosDos) return false
            }
            return false
        }
    }

    private data class Bloque(val eje: Int, var lado0: Int = 0, var lado1: Int = 0)

    private companion object {
        val azarSeguro = SecureRandom()
        val notacion = "RLUDFB".flatMap { cara -> listOf("", "2", "'").map { cara + it } }

        fun codigo(valores: IntArray, base: Int): Int {
            var codigo = 0
            for (i in 0..<valores.lastIndex) codigo = codigo * base + valores[i]
            return codigo
        }

        /** Índice lexicográfico de la permutación, en el orden de las tablas de 3x3v2. */
        fun rango(piezas: IntArray, desde: Int, hasta: Int): Int {
            var peso = hasta - desde
            var libres = (1 shl peso) - 1
            var rango = 0
            for (i in desde..<hasta) {
                val bit = 1 shl (piezas[i] - desde)
                rango = rango * peso + Integer.bitCount(libres and (bit - 1))
                libres = libres xor bit
                peso--
            }
            return rango
        }

        fun formatear(solucion: List<Int>, desdeInverso: Boolean): String {
            val secuencia = if (desdeInverso) solucion else solucion.asReversed().map { it / 3 * 3 + 2 - it % 3 }
            val bloques = ArrayDeque<Bloque>()
            for (giro in secuencia) {
                val eje = giro / 6
                val bloque = if (bloques.lastOrNull()?.eje == eje) bloques.removeLast() else Bloque(eje)
                val cuartos = giro % 3 + 1
                if (giro % 6 < 3) bloque.lado0 = (bloque.lado0 + cuartos) % 4
                else bloque.lado1 = (bloque.lado1 + cuartos) % 4
                if (bloque.lado0 != 0 || bloque.lado1 != 0) bloques.addLast(bloque)
            }
            return buildList {
                for ((eje, lado0, lado1) in bloques) {
                    if (lado0 != 0) add(notacion[eje * 6 + lado0 - 1])
                    if (lado1 != 0) add(notacion[eje * 6 + 3 + lado1 - 1])
                }
            }.joinToString(" ")
        }
    }
}
