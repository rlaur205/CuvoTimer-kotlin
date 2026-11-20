package org.example.project.domain

import org.example.project.model.Orden
import org.example.project.model.Tiempo
import kotlin.math.floor
import kotlin.math.nextUp
import kotlin.math.roundToInt

fun formatoTiempo(segundosTotales: Double): String {
    val seguro = if (segundosTotales < 0.0) 0.0 else segundosTotales
    val milisegundos = floor((seguro * 1000.0).nextUp()).toLong()
    val minutos = milisegundos / 60_000L
    val segundos = (milisegundos / 1000L) % 60L
    val decimas = milisegundos % 1000L

    val decStr = decimas.toString().padStart(3, '0')
    return if (minutos > 0L) {
        val segStr = segundos.toString().padStart(2, '0')
        "$minutos:$segStr.$decStr"
    } else {
        "$segundos.$decStr"
    }
}

fun formatoPromedio(resultado: ResultadoPromedio): String = when (resultado) {
    ResultadoPromedio.Insuficiente -> "—"
    is ResultadoPromedio.Valor -> formatoTiempo(resultado.segundos).dropLast(1)
    ResultadoPromedio.Dnf -> "DNF"
}

fun formatoUnDecimal(valor: Double): String {
    val decimas = (valor * 10.0).roundToInt()
    val entero = decimas / 10
    val frac = decimas % 10
    return "$entero.$frac"
}

fun formatoDosDecimales(valor: Double): String {
    val centesimas = (valor * 100.0).roundToInt()
    val entero = centesimas / 100
    val frac = (centesimas % 100).toString().padStart(2, '0')
    return "$entero.$frac"
}

fun ordenarLista(lista: List<Tiempo>): List<Tiempo> =
    lista.sortedBy { it.segundosValidos ?: Double.POSITIVE_INFINITY }

fun tiemposOrdenados(tiempos: List<Tiempo>, orden: Orden): List<Tiempo> = when (orden) {
    Orden.FECHA -> tiempos.reversed()
    Orden.ASCENDENTE -> ordenarLista(tiempos)
    Orden.DESCENDENTE -> ordenarLista(tiempos).reversed()
}
