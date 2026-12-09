package org.example.project.domain

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Cola de scrambles en memoria por categoría (hasta 5 listos por categoría),
 * con precarga en segundo plano y consumo instantáneo no bloqueante.
 */
class ScrambleService(
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
) {
    private val objetivo = 5
    private val colas = mutableMapOf<String, ArrayDeque<String>>()

    fun iniciar(categoria: String) {
        precargar("2x2")
        precargar(categoria)
    }

    fun precargar(categoria: String) {
        scope.launch {
            val faltantes = objetivo - (colas[categoria]?.size ?: 0)
            if (faltantes <= 0) return@launch
            val nuevos = List(faltantes) { ScrambleGenerator.generar(categoria) }
            val cola = colas.getOrPut(categoria) { ArrayDeque() }
            for (s in nuevos) {
                if (cola.size < objetivo) cola.addLast(s)
            }
        }
    }

    fun siguiente(categoria: String): String {
        val cola = colas.getOrPut(categoria) { ArrayDeque() }
        val resultado = if (cola.isNotEmpty()) {
            cola.removeFirst()
        } else {
            ScrambleGenerator.generar(categoria)
        }
        precargar(categoria)
        return resultado
    }
}
