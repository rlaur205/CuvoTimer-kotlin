package org.example.project.salas

import org.example.project.domain.ResultadoPromedio
import org.example.project.domain.avg
import org.example.project.domain.mo3
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.Tiempo

internal data class PromediosSala(val mo3: ResultadoPromedio, val ao5: ResultadoPromedio)

internal fun calcularPromediosSala(detalle: DetalleJugadorSala): PromediosSala {
    val tiempos = detalle.resultados
        .asSequence()
        .filter { (it.categoria ?: "3x3") == detalle.categoria }
        .sortedByDescending { it.numeroRonda }
        .take(5)
        .toList()
        .asReversed()
        .map { resultado ->
            Tiempo(
                id = resultado.numeroRonda.toString(),
                tiempo = (resultado.milisegundos ?: 0L) / 1000.0,
                scramble = "",
                fechaEpochMillis = 0,
                categoria = resultado.categoria,
            ).conPenalizacion(if (resultado.milisegundos == null) PenalizacionTiempo.DNF else PenalizacionTiempo.NINGUNA)
        }
    return PromediosSala(mo3(tiempos), avg(tiempos, 5))
}
