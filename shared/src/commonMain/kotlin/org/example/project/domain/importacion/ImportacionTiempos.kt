package org.example.project.domain.importacion

import org.example.project.model.PenalizacionTiempo

enum class FuenteImportacion(
    val titulo: String,
    val descripcion: String,
    val disponible: Boolean,
) {
    CS_TIMER(
        titulo = "csTimer",
        descripcion = "Todas las sesiones (.txt / .json)",
        disponible = true,
    ),
    CUBE_TIMER(
        titulo = "CubeTime",
        descripcion = "Próximamente",
        disponible = false,
    ),
    TWISTY_TIMER(
        titulo = "Twisty Timer",
        descripcion = "Una sesión por archivo (.txt / .csv)",
        disponible = true,
    );

    fun interpretar(contenido: String, nombreArchivo: String): ImportacionTiempos = when (this) {
        CS_TIMER -> ImportadorCSTimer.interpretar(contenido)
        TWISTY_TIMER -> ImportadorTwistyTimer.interpretar(contenido, nombreArchivo)
        CUBE_TIMER -> throw ImportacionException("La importación desde CubeTime estará disponible próximamente.")
    }
}

class ImportacionException(message: String) : Exception(message)

data class RegistroImportado(
    val milisegundos: Int,
    val fechaEpochMillis: Long,
    val scramble: String,
    val penalizacion: PenalizacionTiempo,
)

data class SesionImportada(
    val id: String,
    val nombre: String,
    val categoria: String,
    val tiempos: List<RegistroImportado>,
) {
    companion object {
        fun crear(
            fuente: FuenteImportacion,
            indice: Int,
            nombre: String,
            categoria: String,
            tiempos: List<RegistroImportado>,
        ): SesionImportada {
            val id = generarUuidDeterminista(fuente, indice, nombre, categoria, tiempos)
            return SesionImportada(
                id = id,
                nombre = nombre,
                categoria = categoria,
                tiempos = tiempos,
            )
        }
    }
}

data class ImportacionTiempos(
    val sesiones: List<SesionImportada>,
    val sesionesOmitidas: Int,
    val tiemposOmitidos: Int,
)

/**
 * Genera un UUID determinista basado en SHA-256 (misma idea que el proyecto de referencia en Swift)
 * para detectar sesiones ya importadas y evitar duplicados al re-importar el mismo respaldo.
 */
internal fun generarUuidDeterminista(
    fuente: FuenteImportacion,
    indice: Int,
    nombre: String,
    categoria: String,
    tiempos: List<RegistroImportado>,
): String {
    val sha = Sha256Digest()
    fun updateStr(s: String) {
        val b = s.encodeToByteArray()
        sha.updateInt(b.size)
        sha.update(b)
    }

    updateStr(fuente.titulo)
    sha.updateInt(indice)
    updateStr(nombre)
    updateStr(categoria)
    sha.updateInt(tiempos.size)
    for (t in tiempos) {
        sha.updateInt(t.milisegundos)
        sha.updateLong(t.fechaEpochMillis)
        updateStr(t.scramble)
        sha.updateInt(t.penalizacion.ordinal)
    }

    val bytes = sha.digest()
    bytes[6] = ((bytes[6].toInt() and 0x0F) or 0x80).toByte()
    bytes[8] = ((bytes[8].toInt() and 0x3F) or 0x80).toByte()

    val hex = "0123456789abcdef"
    val sb = StringBuilder(36)
    for (i in 0 until 16) {
        if (i == 4 || i == 6 || i == 8 || i == 10) sb.append('-')
        val v = bytes[i].toInt() and 0xFF
        sb.append(hex[v ushr 4])
        sb.append(hex[v and 0x0F])
    }
    return sb.toString()
}

/**
 * Implementación pura en Kotlin Multiplatform de SHA-256 (FIPS 180-4) sin dependencias de plataforma.
 */
private class Sha256Digest {
    private val h = intArrayOf(
        0x6a09e667, 0xbb67ae85.toInt(), 0x3c6ef372, 0xa54ff53a.toInt(),
        0x510e527f, 0x9b05688c.toInt(), 0x1f83d9ab, 0x5be0cd19,
    )
    private val buffer = ByteArray(64)
    private var bufLen = 0
    private var totalBytes = 0L
    private val w = IntArray(64)

    fun updateInt(v: Int) {
        updateByte((v ushr 24).toByte())
        updateByte((v ushr 16).toByte())
        updateByte((v ushr 8).toByte())
        updateByte(v.toByte())
    }

    fun updateLong(v: Long) {
        updateInt((v ushr 32).toInt())
        updateInt(v.toInt())
    }

    fun update(input: ByteArray, offset: Int = 0, length: Int = input.size) {
        var pos = offset
        var remaining = length
        totalBytes += remaining
        if (bufLen > 0) {
            val toCopy = minOf(64 - bufLen, remaining)
            input.copyInto(buffer, bufLen, pos, pos + toCopy)
            bufLen += toCopy
            pos += toCopy
            remaining -= toCopy
            if (bufLen == 64) {
                processBlock(buffer, 0)
                bufLen = 0
            }
        }
        while (remaining >= 64) {
            processBlock(input, pos)
            pos += 64
            remaining -= 64
        }
        if (remaining > 0) {
            input.copyInto(buffer, 0, pos, pos + remaining)
            bufLen = remaining
        }
    }

    private fun updateByte(b: Byte) {
        buffer[bufLen++] = b
        totalBytes++
        if (bufLen == 64) {
            processBlock(buffer, 0)
            bufLen = 0
        }
    }

    fun digest(): ByteArray {
        val bitLen = totalBytes * 8L
        updateByte(0x80.toByte())
        while (bufLen != 56) {
            updateByte(0)
        }
        for (shift in 56 downTo 0 step 8) {
            updateByte((bitLen ushr shift).toByte())
        }
        val out = ByteArray(32)
        for (i in 0 until 8) {
            val v = h[i]
            out[i * 4] = (v ushr 24).toByte()
            out[i * 4 + 1] = (v ushr 16).toByte()
            out[i * 4 + 2] = (v ushr 8).toByte()
            out[i * 4 + 3] = v.toByte()
        }
        return out
    }

    private fun processBlock(block: ByteArray, offset: Int) {
        for (i in 0 until 16) {
            val j = offset + i * 4
            w[i] = ((block[j].toInt() and 0xFF) shl 24) or
                ((block[j + 1].toInt() and 0xFF) shl 16) or
                ((block[j + 2].toInt() and 0xFF) shl 8) or
                (block[j + 3].toInt() and 0xFF)
        }
        for (i in 16 until 64) {
            val s0 = w[i - 15].rotateRight(7) xor w[i - 15].rotateRight(18) xor (w[i - 15] ushr 3)
            val s1 = w[i - 2].rotateRight(17) xor w[i - 2].rotateRight(19) xor (w[i - 2] ushr 10)
            w[i] = w[i - 16] + s0 + w[i - 7] + s1
        }

        var a = h[0]
        var b = h[1]
        var c = h[2]
        var d = h[3]
        var e = h[4]
        var f = h[5]
        var g = h[6]
        var hh = h[7]

        for (i in 0 until 64) {
            val s1 = e.rotateRight(6) xor e.rotateRight(11) xor e.rotateRight(25)
            val ch = (e and f) xor (e.inv() and g)
            val temp1 = hh + s1 + ch + K[i] + w[i]
            val s0 = a.rotateRight(2) xor a.rotateRight(13) xor a.rotateRight(22)
            val maj = (a and b) xor (a and c) xor (b and c)
            val temp2 = s0 + maj

            hh = g
            g = f
            f = e
            e = d + temp1
            d = c
            c = b
            b = a
            a = temp1 + temp2
        }

        h[0] += a
        h[1] += b
        h[2] += c
        h[3] += d
        h[4] += e
        h[5] += f
        h[6] += g
        h[7] += hh
    }

    companion object {
        private val K = intArrayOf(
            0x428a2f98, 0x71374491, 0xb5c0fbcf.toInt(), 0xe9b5dba5.toInt(),
            0x3956c25b, 0x59f111f1, 0x923f82a4.toInt(), 0xab1c5ed5.toInt(),
            0xd807aa98.toInt(), 0x12835b01, 0x243185be, 0x550c7dc3,
            0x72be5d74, 0x80deb1fe.toInt(), 0x9bdc06a7.toInt(), 0xc19bf174.toInt(),
            0xe49b69c1.toInt(), 0xefbe4786.toInt(), 0x0fc19dc6, 0x240ca1cc,
            0x2de92c6f, 0x4a7484aa, 0x5cb0a9dc, 0x76f988da,
            0x983e5152.toInt(), 0xa831c66d.toInt(), 0xb00327c8.toInt(), 0xbf597fc7.toInt(),
            0xc6e00bf3.toInt(), 0xd5a79147.toInt(), 0x06ca6351, 0x14292967,
            0x27b70a85, 0x2e1b2138, 0x4d2c6dfc, 0x53380d13,
            0x650a7354, 0x766a0abb, 0x81c2c92e.toInt(), 0x92722c85.toInt(),
            0xa2bfe8a1.toInt(), 0xa81a664b.toInt(), 0xc24b8b70.toInt(), 0xc76c51a3.toInt(),
            0xd192e819.toInt(), 0xd6990624.toInt(), 0xf40e3585.toInt(), 0x106aa070,
            0x19a4c116, 0x1e376c08, 0x2748774c, 0x34b0bcb5,
            0x391c0cb3, 0x4ed8aa4a, 0x5b9cca4f, 0x682e6ff3,
            0x748f82ee, 0x78a5636f, 0x84c87814.toInt(), 0x8cc70208.toInt(),
            0x90befffa.toInt(), 0xa4506ceb.toInt(), 0xbef9a3f7.toInt(), 0xc67178f2.toInt(),
        )
    }
}
