package org.example.project.domain

import java.security.SecureRandom
import java.util.function.BooleanSupplier
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive

internal object GeneradorFTO {
    private val azar = SecureRandom()

    init {
        System.loadLibrary("cuvo_square_one")
    }

    fun generar(trabajo: Job?): String {
        trabajo?.ensureActive()
        val entropia = LongArray(4) { azar.nextLong() }
        val mezcla = generarNativo(entropia) { trabajo?.isCancelled == true }
        trabajo?.ensureActive()
        return checkNotNull(mezcla) { "No se pudo producir una mezcla de FTO." }
    }

    private external fun generarNativo(semillas: LongArray, cancelado: BooleanSupplier): String?
}
