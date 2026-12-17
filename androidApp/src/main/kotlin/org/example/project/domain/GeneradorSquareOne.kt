package org.example.project.domain

import java.security.SecureRandom
import java.util.function.BooleanSupplier
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive

internal class GeneradorSquareOne(datos: ByteArray) {
    init {
        check(cargarNativo(datos)) { "Las tablas de Square-1 tienen un formato incompatible." }
    }

    fun generar(trabajo: Job?): String {
        trabajo?.ensureActive()
        val mezcla = generarNativo(azar.nextLong()) { trabajo?.isCancelled == true }
        trabajo?.ensureActive()
        return checkNotNull(mezcla) { "El solucionador de Square-1 no produjo una mezcla." }
    }

    private external fun cargarNativo(datos: ByteArray): Boolean
    private external fun generarNativo(semilla: Long, cancelado: BooleanSupplier): String?

    private companion object {
        val azar = SecureRandom()

        init {
            System.loadLibrary("cuvo_square_one")
        }
    }
}
