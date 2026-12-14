package org.example.project.domain

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Mantiene hasta cinco mezclas preparadas por categoría fuera del hilo de interfaz. */
class ScrambleService(
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
    private val generar: suspend (String) -> String = { ScrambleGenerator.generar(it) },
) {
    private class Cola {
        val mezclas = ArrayDeque<String>()
        val cambios = MutableStateFlow(0L)
        var error: Throwable? = null
        var generando = false
        var revision = 0L
        var trabajo: Job? = null
    }

    private val lock = Any()
    private val colas = mutableMapOf<String, Cola>()

    fun iniciar(categoria: String) {
        activar(categoria)
        precargar("2x2")
    }

    fun activar(categoria: String) {
        synchronized(lock) {
            for ((nombre, cola) in colas) {
                if (nombre != categoria && nombre != "2x2" && cola.generando) {
                    cola.revision++
                    cola.trabajo?.cancel()
                    cola.trabajo = null
                    cola.generando = false
                    cola.cambios.value++
                }
            }
        }
        precargar(categoria)
    }

    fun precargar(categoria: String) {
        synchronized(lock) {
            val cola = colas.getOrPut(categoria) { Cola() }
            if (cola.generando || cola.error != null || cola.mezclas.size >= 5) return
            cola.generando = true
            val revision = ++cola.revision
            cola.trabajo = scope.launch {
                try {
                    while (true) {
                        val mezcla = generar(categoria)
                        require(mezcla.isNotBlank()) { "El generador devolvió una mezcla vacía" }
                        synchronized(lock) {
                            if (cola.revision != revision) return@launch
                            cola.mezclas.addLast(mezcla)
                            cola.cambios.value++
                            if (cola.mezclas.size >= 5) {
                                return@launch
                            }
                        }
                    }
                } catch (cancelada: CancellationException) {
                    throw cancelada
                } catch (error: Exception) {
                    synchronized(lock) {
                        if (cola.revision != revision) return@launch
                        cola.error = error
                        cola.cambios.value++
                    }
                } finally {
                    synchronized(lock) {
                        if (cola.revision == revision) cola.generando = false
                    }
                }
            }
        }
    }

    suspend fun siguiente(categoria: String): String {
        precargar(categoria)
        while (true) {
            val cola: Cola
            val version: Long
            synchronized(lock) {
                cola = colas.getOrPut(categoria) { Cola() }
                if (cola.mezclas.isNotEmpty()) {
                    val mezcla = cola.mezclas.removeFirst()
                    precargar(categoria)
                    return mezcla
                }
                cola.error?.let { throw it }
                version = cola.cambios.value
            }
            cola.cambios.first { it != version }
        }
    }

    fun reintentar(categoria: String) {
        synchronized(lock) { colas[categoria]?.error = null }
        precargar(categoria)
    }

    fun cerrar() {
        scope.cancel()
    }
}
