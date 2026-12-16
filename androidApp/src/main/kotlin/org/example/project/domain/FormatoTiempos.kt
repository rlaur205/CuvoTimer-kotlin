package org.example.project.domain

import org.example.project.model.CriterioSesiones
import org.example.project.model.CriterioTiempos
import org.example.project.model.OrdenLista
import org.example.project.model.Sesion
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

/** Abrevia los tiempos con minutos en las celdas reducidas del cronómetro. */
internal fun tiempoCompactoCronometro(texto: String): String {
    val dosPuntos = texto.indexOf(':')
    if (dosPuntos < 0) return texto
    val decimales = texto.substring(dosPuntos + 1).dropWhile(Char::isDigit)
    val separador = decimales.firstOrNull() ?: return texto
    if (separador !in ".,٫" || decimales.getOrNull(1)?.isDigit() != true) return texto
    val sufijo = decimales.drop(1).dropWhile(Char::isDigit)
    return texto.dropLast(decimales.length) + sufijo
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

fun tiemposOrdenados(tiempos: List<Tiempo>, orden: OrdenLista<CriterioTiempos>): List<Tiempo> {
    val ordenados = when (orden.criterio) {
        CriterioTiempos.FECHA -> tiempos.sortedBy { it.fechaEpochMillis }
        CriterioTiempos.TIEMPO -> tiempos.sortedBy { it.segundosValidos ?: Double.POSITIVE_INFINITY }
    }
    return if (orden.ascendente) ordenados else ordenados.asReversed()
}

fun sesionesOrdenadas(sesiones: List<Sesion>, orden: OrdenLista<CriterioSesiones>): List<Sesion> {
    val ordenadas = when (orden.criterio) {
        // Las sesiones antiguas no tienen fecha. Entre ellas se usa el orden de registro.
        CriterioSesiones.FECHA -> sesiones.sortedBy { it.fechaCreacionEpochMillis ?: Long.MIN_VALUE }
        CriterioSesiones.CATEGORIA -> sesiones.sortedBy { it.categoria.lowercase() }
        CriterioSesiones.CANTIDAD -> sesiones.sortedBy { it.tiempos.size }
    }
    return if (orden.ascendente) ordenadas else ordenadas.asReversed()
}
