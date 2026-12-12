package org.example.project.domain.exportacion

import org.example.project.domain.ExtremosPromedio
import org.example.project.domain.ResultadoPromedio
import org.example.project.domain.formatoPromedio
import org.example.project.domain.mejorTiempo
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.Tiempo

/** Extremos distintos cuando hay empates, siguiendo el formato de compartir de iOS. */
internal fun extremosParaCompartir(tiempos: List<Tiempo>): ExtremosPromedio {
    val mejor = mejorTiempo(tiempos)
    val peor = tiempos.firstOrNull { it.penalizacion == PenalizacionTiempo.DNF }
        ?: tiempos.asReversed()
            .filter { it.segundosValidos != null && it.id != mejor?.id }
            .maxByOrNull { it.segundosValidos ?: Double.NEGATIVE_INFINITY }
        ?: tiempos.lastOrNull { it.id != mejor?.id }
    return ExtremosPromedio(mejor, peor)
}

internal fun exportarTextoPromedio(cantidad: Int, tiempos: List<Tiempo>, resultado: ResultadoPromedio): String {
    val extremos = extremosParaCompartir(tiempos)
    val lineas = tiempos.mapIndexed { indice, tiempo ->
        val valor = tiempo.texto(largo = false)
        val destacado = if (tiempo.id == extremos.mejor?.id || tiempo.id == extremos.peor?.id) "($valor)" else valor
        val scramble = if (tiempo.scramble.isEmpty()) "" else " - ${tiempo.scramble}"
        "${indice + 1}. $destacado$scramble"
    }
    return (lineas + "" + "avg$cantidad = ${formatoPromedio(resultado)}").joinToString("\n")
}
