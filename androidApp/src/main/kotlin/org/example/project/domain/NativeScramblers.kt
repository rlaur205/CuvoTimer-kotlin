package org.example.project.domain

import java.security.SecureRandom
import java.util.BitSet
import java.util.Random

/** Generadores nativos random-state para 2×2 (<U, R, F>) y Skewb (<U, R, L, B>). */
internal object NativeScramblers {
    private data class Vec3(val x: Int, val y: Int, val z: Int) {
        operator fun get(eje: Int): Int = when (eje) {
            0 -> x
            1 -> y
            else -> z
        }

        fun dot(other: Vec3): Int = x * other.x + y * other.y + z * other.z
    }

    private data class MapaEsquinas(val origenes: IntArray, val torsiones: IntArray)

    private data class EstadoEsquinas(val piezas: List<Int>, val torsiones: List<Int>)

    internal class Modelo(
        val giros: Array<String>,
        val tablaA: Array<IntArray>,
        val tablaB: Array<IntArray>,
        val distA: IntArray,
        val distB: IntArray,
        val faciles: BitSet,
        val cantidadFaciles: Int,
    )

    private val secureRandom = SecureRandom()

    private val ESQUINAS: List<Vec3> = buildList(8) {
        for (x in intArrayOf(-1, 1)) {
            for (y in intArrayOf(-1, 1)) {
                for (z in intArrayOf(-1, 1)) {
                    add(Vec3(x, y, z))
                }
            }
        }
    }

    private val EJES_SKEWB: List<Pair<String, Vec3>> = listOf(
        "U" to Vec3(1, 1, -1),
        "R" to Vec3(1, -1, 1),
        "L" to Vec3(-1, -1, -1),
        "B" to Vec3(1, -1, -1),
    )

    private val NOMBRES_SKEWB: Map<Vec3, String> = EJES_SKEWB.associate { (cara, eje) -> eje to cara }
    private val MAPA_EJES_SKEWB: Map<String, Vec3> = EJES_SKEWB.toMap()
    private val RANGO_LONGITUDES = 9..11

    internal val modelo2x2: Modelo by lazy(LazyThreadSafetyMode.SYNCHRONIZED) { construirModelo2x2() }
    internal val modeloSkewb: Modelo by lazy(LazyThreadSafetyMode.SYNCHRONIZED) { construirModeloSkewb() }

    fun generar2x2(random: Random = secureRandom): String =
        buscarMezcla(modelo2x2, random).joinToString(" ")

    fun generarSkewb(random: Random = secureRandom): String =
        textoSkewb(buscarMezcla(modeloSkewb, random)).joinToString(" ")

    private fun mod3(x: Int): Int = ((x % 3) + 3) % 3

    private fun normalesEsquina(punto: Vec3): List<Vec3> {
        val vertical = Vec3(0, punto.y, 0)
        val lateral = Vec3(punto.x, 0, 0)
        val frontal = Vec3(0, 0, punto.z)
        return if (punto.x * punto.y * punto.z == 1) {
            listOf(vertical, lateral, frontal)
        } else {
            listOf(vertical, frontal, lateral)
        }
    }

    private fun mapaEsquinas(
        esquinas: List<Vec3>,
        rotar: (Vec3) -> Vec3,
        seMueve: (Vec3) -> Boolean,
    ): MapaEsquinas {
        val indices = HashMap<Vec3, Int>(esquinas.size * 2)
        esquinas.forEachIndexed { i, p -> indices[p] = i }
        val origenes = IntArray(esquinas.size) { it }
        val torsiones = IntArray(esquinas.size)
        for ((origen, punto) in esquinas.withIndex()) {
            if (seMueve(punto)) {
                val nuevoPunto = rotar(punto)
                val destino = indices.getValue(nuevoPunto)
                val nuevaNormal = rotar(normalesEsquina(punto)[0])
                origenes[destino] = origen
                torsiones[destino] = normalesEsquina(nuevoPunto).indexOf(nuevaNormal)
            }
        }
        return MapaEsquinas(origenes, torsiones)
    }

    private fun permutar(estado: List<Int>, origenes: IntArray): List<Int> =
        List(origenes.size) { idx -> estado[origenes[idx]] }

    private fun torcer(estado: List<Int>, origenes: IntArray, torsiones: IntArray): List<Int> =
        List(origenes.size) { idx -> (estado[origenes[idx]] + torsiones[idx]) % 3 }

    private fun distanciasACero(tabla: Array<IntArray>): IntArray {
        val n = tabla.size
        val distancias = IntArray(n) { -1 }
        val cola = IntArray(n)
        var head = 0
        var tail = 0
        distancias[0] = 0
        cola[tail++] = 0
        while (head < tail) {
            val actual = cola[head++]
            val siguienteDist = distancias[actual] + 1
            for (destino in tabla[actual]) {
                if (distancias[destino] == -1) {
                    distancias[destino] = siguienteDist
                    cola[tail++] = destino
                }
            }
        }
        return distancias
    }

    private fun construirModelo(
        giros: Array<String>,
        tablaA: Array<IntArray>,
        tablaB: Array<IntArray>,
        minimo: Int,
    ): Modelo {
        val ancho = tablaB.size
        val total = tablaA.size * ancho
        val faciles = BitSet(total)
        faciles.set(0)
        var cantidadFaciles = 1
        var frontera = intArrayOf(0)

        repeat(minimo - 1) {
            val siguiente = ArrayList<Int>(frontera.size * giros.size)
            for (indice in frontera) {
                val a = indice / ancho
                val b = indice % ancho
                val filaA = tablaA[a]
                val filaB = tablaB[b]
                for (g in giros.indices) {
                    val destino = filaA[g] * ancho + filaB[g]
                    if (!faciles.get(destino)) {
                        faciles.set(destino)
                        cantidadFaciles++
                        siguiente.add(destino)
                    }
                }
            }
            frontera = siguiente.toIntArray()
        }

        return Modelo(
            giros = giros,
            tablaA = tablaA,
            tablaB = tablaB,
            distA = distanciasACero(tablaA),
            distB = distanciasACero(tablaB),
            faciles = faciles,
            cantidadFaciles = cantidadFaciles,
        )
    }

    private fun rotarCara(vector: Vec3, eje: Int, cuartos: Int): Vec3 {
        val coords = intArrayOf(vector.x, vector.y, vector.z)
        val b = (eje + 1) % 3
        val c = (eje + 2) % 3
        repeat(cuartos) {
            val tmp = coords[b]
            coords[b] = coords[c]
            coords[c] = -tmp
        }
        return Vec3(coords[0], coords[1], coords[2])
    }

    private fun permutaciones(n: Int): List<List<Int>> {
        val resultado = ArrayList<List<Int>>(5040)
        val actual = IntArray(n) { it }
        fun generar(k: Int) {
            if (k == n) {
                resultado.add(actual.toList())
                return
            }
            for (i in k until n) {
                val tmp = actual[k]
                actual[k] = actual[i]
                actual[i] = tmp
                generar(k + 1)
                actual[i] = actual[k]
                actual[k] = tmp
            }
        }
        generar(0)
        return resultado
    }

    private fun construirModelo2x2(): Modelo {
        // DLB fija la orientación global. R, U y F alcanzan los demás estados.
        val esquinas = ESQUINAS.drop(1)
        val giros = ArrayList<String>(9)
        val mapas = ArrayList<MapaEsquinas>(9)
        val sufijos = arrayOf("", "2", "'")
        for ((eje, cara) in "RUF".withIndex()) {
            for (idx in sufijos.indices) {
                val cuartos = idx + 1
                giros.add("$cara${sufijos[idx]}")
                mapas.add(
                    mapaEsquinas(
                        esquinas = esquinas,
                        rotar = { p -> rotarCara(p, eje, cuartos) },
                        seMueve = { p -> p[eje] > 0 },
                    ),
                )
            }
        }

        val perms = permutaciones(7)
        val idsPerm = HashMap<List<Int>, Int>(perms.size * 2)
        perms.forEachIndexed { i, p -> idsPerm[p] = i }

        val oris = ArrayList<List<Int>>(729)
        fun generarOri(pos: Int, acc: IntArray, suma: Int) {
            if (pos == 6) {
                acc[6] = mod3(-suma)
                oris.add(acc.toList())
                return
            }
            for (v in 0..2) {
                acc[pos] = v
                generarOri(pos + 1, acc, suma + v)
            }
        }
        generarOri(0, IntArray(7), 0)
        val idsOri = HashMap<List<Int>, Int>(oris.size * 2)
        oris.forEachIndexed { i, o -> idsOri[o] = i }

        val tablaPerm = Array(perms.size) { pIdx ->
            val p = perms[pIdx]
            IntArray(mapas.size) { mIdx ->
                idsPerm.getValue(permutar(p, mapas[mIdx].origenes))
            }
        }
        val tablaOri = Array(oris.size) { oIdx ->
            val o = oris[oIdx]
            IntArray(mapas.size) { mIdx ->
                val mapa = mapas[mIdx]
                idsOri.getValue(torcer(o, mapa.origenes, mapa.torsiones))
            }
        }

        return construirModelo(giros.toTypedArray(), tablaPerm, tablaOri, minimo = 4)
    }

    private fun opuesto(vector: Vec3): Vec3 = Vec3(-vector.x, -vector.y, -vector.z)

    private fun rotarDiagonal(vector: Vec3, eje: Vec3, tercios: Int): Vec3 {
        val a = eje.x
        val b = eje.y
        val c = eje.z
        var x = a * vector.x
        var y = b * vector.y
        var z = c * vector.z
        repeat(mod3(tercios * a * b * c)) {
            val nx = y
            val ny = z
            val nz = x
            x = nx
            y = ny
            z = nz
        }
        return Vec3(a * x, b * y, c * z)
    }

    private fun mapaCentros(
        centros: List<Vec3>,
        rotar: (Vec3) -> Vec3,
        seMueve: (Vec3) -> Boolean,
    ): IntArray {
        val indices = HashMap<Vec3, Int>(centros.size * 2)
        centros.forEachIndexed { i, c -> indices[c] = i }
        val origenes = IntArray(centros.size) { it }
        for ((origen, punto) in centros.withIndex()) {
            if (seMueve(punto)) {
                origenes[indices.getValue(rotar(punto))] = origen
            }
        }
        return origenes
    }

    private fun <T> tablaAlcanzable(resuelto: T, sucesores: (T) -> List<T>): Array<IntArray> {
        val estados = ArrayList<T>()
        val indices = HashMap<T, Int>()
        val tabla = ArrayList<IntArray>()
        estados.add(resuelto)
        indices[resuelto] = 0
        var cursor = 0
        while (cursor < estados.size) {
            val estado = estados[cursor++]
            val destinos = sucesores(estado)
            val fila = IntArray(destinos.size) { idx ->
                val destino = destinos[idx]
                indices.getOrPut(destino) {
                    val nuevoIndice = estados.size
                    estados.add(destino)
                    nuevoIndice
                }
            }
            tabla.add(fila)
        }
        return tabla.toTypedArray()
    }

    private fun construirModeloSkewb(): Modelo {
        val centros = listOf(
            Vec3(1, 0, 0), Vec3(-1, 0, 0),
            Vec3(0, 1, 0), Vec3(0, -1, 0),
            Vec3(0, 0, 1), Vec3(0, 0, -1),
        )
        val giros = ArrayList<String>(8)
        val mapasCentros = ArrayList<IntArray>(8)
        val mapasEsquinas = ArrayList<MapaEsquinas>(8)
        val sufijos = arrayOf("", "'")
        for ((cara, ejeWca) in EJES_SKEWB) {
            val eje = if (cara == "B") opuesto(ejeWca) else ejeWca
            for (idx in sufijos.indices) {
                val tercios = idx + 1
                giros.add("$cara${sufijos[idx]}")
                val rotar: (Vec3) -> Vec3 = { p -> rotarDiagonal(p, eje, tercios) }
                val seMueve: (Vec3) -> Boolean = { p -> p.dot(eje) > 0 }
                mapasCentros.add(mapaCentros(centros, rotar, seMueve))
                mapasEsquinas.add(mapaEsquinas(ESQUINAS, rotar, seMueve))
            }
        }

        val tablaCentros = tablaAlcanzable(List(6) { it }) { estado ->
            mapasCentros.map { origenes -> permutar(estado, origenes) }
        }
        val tablaEsquinas = tablaAlcanzable(EstadoEsquinas(List(8) { it }, List(8) { 0 })) { estado ->
            mapasEsquinas.map { mapa ->
                EstadoEsquinas(
                    piezas = permutar(estado.piezas, mapa.origenes),
                    torsiones = torcer(estado.torsiones, mapa.origenes, mapa.torsiones),
                )
            }
        }
        return construirModelo(giros.toTypedArray(), tablaCentros, tablaEsquinas, minimo = 7)
    }

    private fun invertir(giro: String): String = when {
        giro.endsWith("'") -> giro.substring(0, 1)
        giro.endsWith("2") -> giro
        else -> "$giro'"
    }

    private fun buscarMezcla(modelo: Modelo, random: Random): List<String> {
        val giros = modelo.giros
        val tablaA = modelo.tablaA
        val tablaB = modelo.tablaB
        val distA = modelo.distA
        val distB = modelo.distB
        val faciles = modelo.faciles
        val ancho = tablaB.size
        val total = tablaA.size * ancho

        var indice: Int
        do {
            indice = random.nextInt(total)
        } while (faciles.get(indice))

        val estadoA = indice / ancho
        val estadoB = indice % ancho

        val orden = IntArray(giros.size) { it }
        for (i in orden.lastIndex downTo 1) {
            val j = random.nextInt(i + 1)
            val tmp = orden[i]
            orden[i] = orden[j]
            orden[j] = tmp
        }
        val ejes = CharArray(giros.size) { giros[it][0] }
        val camino = IntArray(RANGO_LONGITUDES.last)

        fun resolver(a: Int, b: Int, restantes: Int, ultimoEje: Char, profundidad: Int): Boolean {
            if (distA[a] > restantes || distB[b] > restantes) return false
            if (restantes == 0) return a == 0 && b == 0
            for (i in orden) {
                val eje = ejes[i]
                if (eje == ultimoEje) continue
                camino[profundidad] = i
                if (resolver(tablaA[a][i], tablaB[b][i], restantes - 1, eje, profundidad + 1)) {
                    return true
                }
            }
            return false
        }

        for (longitud in RANGO_LONGITUDES) {
            if (resolver(estadoA, estadoB, longitud, '\u0000', 0)) {
                return List(longitud) { idx -> invertir(giros[camino[longitud - 1 - idx]]) }
            }
        }
        error("No se encontró una secuencia de entre 9 y 11 giros.")
    }

    private fun textoSkewb(giros: List<String>): List<String> {
        var fase = 0
        val ejeB = MAPA_EJES_SKEWB.getValue("B")
        return giros.map { giro ->
            val cara = giro.substring(0, 1)
            val sufijo = giro.substring(1)
            if (cara == "B") {
                fase = mod3(fase + if (sufijo.isNotEmpty()) 2 else 1)
                giro
            } else {
                val renombrada = NOMBRES_SKEWB.getValue(rotarDiagonal(MAPA_EJES_SKEWB.getValue(cara), ejeB, fase))
                "$renombrada$sufijo"
            }
        }
    }

    internal fun coordenadasSkewb(giros: List<String>): List<String> {
        var fase = 0
        val ejeB = MAPA_EJES_SKEWB.getValue("B")
        return giros.map { giro ->
            val cara = giro.substring(0, 1)
            val sufijo = giro.substring(1)
            if (cara == "B") {
                fase = mod3(fase + if (sufijo.isNotEmpty()) 2 else 1)
                giro
            } else {
                val renombrada = NOMBRES_SKEWB.getValue(rotarDiagonal(MAPA_EJES_SKEWB.getValue(cara), ejeB, -fase))
                "$renombrada$sufijo"
            }
        }
    }
}
