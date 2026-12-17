package org.example.project.domain

import java.security.SecureRandom
import java.util.function.BooleanSupplier
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive

internal object Generador4x4 {
    private val azar = SecureRandom()

    init {
        System.loadLibrary("cuvo_square_one")
    }

    fun generar(ciegas: Boolean, trabajo: Job?): String {
        trabajo?.ensureActive()
        val mezcla = generarNativo(azar.nextLong(), ciegas) { trabajo?.isCancelled == true }
        trabajo?.ensureActive()
        return checkNotNull(mezcla) { "No se pudo producir una mezcla de 4×4." }
    }

    private external fun generarNativo(semilla: Long, ciegas: Boolean, cancelado: BooleanSupplier): String?
}
