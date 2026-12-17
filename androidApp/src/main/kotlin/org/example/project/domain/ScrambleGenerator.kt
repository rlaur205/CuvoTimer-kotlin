package org.example.project.domain

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.example.project.platform.AndroidPlatformContext

/** Genera mezclas locales. La generación suspende hasta que la mezcla esté disponible. */
object ScrambleGenerator {
    private val eventos = mapOf(
        "2x2" to "222",
        "3x3" to "333",
        "3x3 OH" to "333",
        "3x3 BLD" to "333bf",
        "4x4" to "444",
        "4x4 BLD" to "444bf",
        "5x5" to "555",
        "5x5 BLD" to "555bf",
        "6x6" to "666",
        "7x7" to "777",
        "Pyraminx" to "pyram",
        "Megaminx" to "minx",
        "Skewb" to "skewb",
        "Square 1" to "sq1",
        "FTO" to "fto",
    )

    internal fun evento(categoria: String): String =
        requireNotNull(eventos[categoria]) { "Categoría de scramble desconocida: $categoria" }

    private fun cargarTablas(nombre: String): ByteArray {
        val contexto = checkNotNull(AndroidPlatformContext.contextOrNull()) {
            "Motor de mezclas no inicializado"
        }
        return contexto.assets.open("native-scrambles/$nombre").use { it.readBytes() }
    }

    private val generador3x3 by lazy { Generador3x3(cargarTablas("tablas-3x3.bin")) }
    private val generadores5x5Megaminx by lazy {
        Generadores5x5Megaminx(cargarTablas("tablas-5x5-megaminx.bin"))
    }

    private val generadores6x6y7x7 by lazy {
        Generadores6x6y7x7(cargarTablas("tablas-6x6-7x7.bin"))
    }

    private val generadorPyraminx by lazy { GeneradorPyraminx(cargarTablas("tablas-pyraminx.bin")) }
    private val generadorSquareOne by lazy { GeneradorSquareOne(cargarTablas("tablas-square1.bin")) }

    internal fun estadoMegaminx(scramble: String): MegaminxState? =
        generadores5x5Megaminx.estadoMegaminx(scramble)

    suspend fun generar(categoria: String): String = when (categoria) {
        "2x2" -> withContext(Dispatchers.Default) { NativeScramblers.generar2x2() }
        "3x3", "3x3 OH" -> withContext(Dispatchers.Default) {
            val contexto = currentCoroutineContext()
            generador3x3.generar(comprobarCancelacion = contexto::ensureActive)
        }
        "3x3 BLD" -> withContext(Dispatchers.Default) {
            val contexto = currentCoroutineContext()
            generador3x3.generarCiegas(comprobarCancelacion = contexto::ensureActive)
        }
        "4x4", "4x4 BLD" -> withContext(Dispatchers.Default) {
            Generador4x4.generar(ciegas = categoria == "4x4 BLD", trabajo = currentCoroutineContext()[Job])
        }
        "5x5" -> withContext(Dispatchers.Default) {
            val contexto = currentCoroutineContext()
            generadores5x5Megaminx.generar5x5(comprobarCancelacion = contexto::ensureActive)
        }
        "5x5 BLD" -> withContext(Dispatchers.Default) {
            val contexto = currentCoroutineContext()
            generadores5x5Megaminx.generar5x5Ciegas(comprobarCancelacion = contexto::ensureActive)
        }
        "6x6", "7x7" -> withContext(Dispatchers.Default) {
            val contexto = currentCoroutineContext()
            val cubo = if (categoria == "6x6") Generadores6x6y7x7.Cubo.SEIS else Generadores6x6y7x7.Cubo.SIETE
            generadores6x6y7x7.generar(cubo, comprobarCancelacion = contexto::ensureActive)
        }
        "Megaminx" -> withContext(Dispatchers.Default) {
            val contexto = currentCoroutineContext()
            generadores5x5Megaminx.generarMegaminx(comprobarCancelacion = contexto::ensureActive)
        }
        "Pyraminx" -> withContext(Dispatchers.Default) {
            val contexto = currentCoroutineContext()
            generadorPyraminx.generar(comprobarCancelacion = contexto::ensureActive)
        }
        "Square 1" -> withContext(Dispatchers.Default) {
            val contexto = currentCoroutineContext()
            contexto.ensureActive()
            generadorSquareOne.generar(contexto[Job])
        }
        "Skewb" -> withContext(Dispatchers.Default) { NativeScramblers.generarSkewb() }
        "FTO" -> withContext(Dispatchers.Default) {
            GeneradorFTO.generar(currentCoroutineContext()[Job])
        }
        else -> throw IllegalArgumentException("Categoría de scramble desconocida: $categoria")
    }
}
