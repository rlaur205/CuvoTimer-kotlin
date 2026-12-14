package org.example.project.domain

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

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

    suspend fun generar(categoria: String): String = when (categoria) {
        "2x2" -> withContext(Dispatchers.Default) { NativeScramblers.generar2x2() }
        "Skewb" -> withContext(Dispatchers.Default) { NativeScramblers.generarSkewb() }
        else -> ScrambleWebEngine.generar(evento(categoria))
    }
}
