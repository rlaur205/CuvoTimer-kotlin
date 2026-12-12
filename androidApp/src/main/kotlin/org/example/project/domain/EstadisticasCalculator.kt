package org.example.project.domain

import org.example.project.model.PenalizacionTiempo
import org.example.project.model.Tiempo
import kotlin.math.sqrt

sealed interface ResultadoPromedio {
    data object Insuficiente : ResultadoPromedio
    data class Valor(val segundos: Double) : ResultadoPromedio
    data object Dnf : ResultadoPromedio
}

data class ResultadoPB(
    val resultado: ResultadoPromedio,
    val tiempos: List<Tiempo>,
)

data class PuntoGrafica(
    val value: Double,
    val indice: Int,
)

fun mejorTiempo(tiempos: List<Tiempo>): Tiempo? =
    tiempos
        .filter { it.segundosValidos != null }
        .minByOrNull { it.segundosValidos ?: Double.POSITIVE_INFINITY }

fun peorTiempo(tiempos: List<Tiempo>): Tiempo? =
    tiempos
        .filter { it.segundosValidos != null }
        .maxByOrNull { it.segundosValidos ?: Double.NEGATIVE_INFINITY }

data class ExtremosPromedio(
    val mejor: Tiempo?,
    val peor: Tiempo?,
)

fun extremosDePromedio(tiempos: List<Tiempo>): ExtremosPromedio =
    ExtremosPromedio(
        mejor = mejorTiempo(tiempos),
        peor = tiempos.firstOrNull { it.penalizacion == PenalizacionTiempo.DNF }
            ?: peorTiempo(tiempos),
    )

fun mediaTotal(tiempos: List<Tiempo>): ResultadoPromedio {
    val validos = tiempos.mapNotNull { it.segundosValidos }
    if (validos.isEmpty()) return ResultadoPromedio.Insuficiente
    return ResultadoPromedio.Valor(validos.sum() / validos.size.toDouble())
}

fun mo3(tiempos: List<Tiempo>): ResultadoPromedio {
    if (tiempos.size < 3) return ResultadoPromedio.Insuficiente
    return calcularMo3(tiempos, tiempos.size - 3)
}

fun avg(tiempos: List<Tiempo>, cantidad: Int): ResultadoPromedio {
    if (cantidad < 3 || tiempos.size < cantidad) return ResultadoPromedio.Insuficiente
    return calcularAvg(tiempos, tiempos.size - cantidad, cantidad)
}

fun pbMo3(tiempos: List<Tiempo>): ResultadoPB =
    mejorVentanaPB(tiempos, 3) { inicio -> calcularMo3(tiempos, inicio) }

fun pbAvg(tiempos: List<Tiempo>, cantidad: Int): ResultadoPB =
    mejorVentanaPB(tiempos, cantidad) { inicio -> calcularAvg(tiempos, inicio, cantidad) }

fun desviacion(tiempos: List<Tiempo>): String {
    val validos = tiempos.mapNotNull { it.segundosValidos }
    if (validos.size < 2) return "—"

    val count = validos.size.toDouble()
    val media = validos.sum() / count
    var sumCuadrados = 0.0
    for (v in validos) {
        val diff = v - media
        sumCuadrados += diff * diff
    }
    val valor = sqrt(sumCuadrados / (count - 1.0))
    return formatoDosDecimales(valor)
}

fun grafica(tiempos: List<Tiempo>): List<PuntoGrafica> =
    tiempos.mapIndexedNotNull { index, tiempo ->
        val seg = tiempo.segundosValidos ?: return@mapIndexedNotNull null
        PuntoGrafica(value = seg, indice = index + 1)
    }

private fun calcularMo3(tiempos: List<Tiempo>, inicio: Int): ResultadoPromedio {
    var suma = 0.0
    for (i in inicio until inicio + 3) {
        val seg = tiempos[i].segundosValidos ?: return ResultadoPromedio.Dnf
        suma += seg
    }
    return ResultadoPromedio.Valor(suma / 3.0)
}

private fun calcularAvg(tiempos: List<Tiempo>, inicio: Int, cantidad: Int): ResultadoPromedio {
    if (cantidad < 3) return ResultadoPromedio.Insuficiente

    var suma = 0.0
    var minimo = Double.POSITIVE_INFINITY
    var maximo = Double.NEGATIVE_INFINITY
    var cantidadDNF = 0

    for (i in inicio until inicio + cantidad) {
        val seg = tiempos[i].segundosValidos
        if (seg != null) {
            suma += seg
            if (seg < minimo) minimo = seg
            if (seg > maximo) maximo = seg
        } else {
            cantidadDNF++
            if (cantidadDNF >= 2) return ResultadoPromedio.Dnf
        }
    }

    val sumaRecortada = if (cantidadDNF == 1) (suma - minimo) else (suma - minimo - maximo)
    return ResultadoPromedio.Valor(sumaRecortada / (cantidad - 2).toDouble())
}

private inline fun mejorVentanaPB(
    tiempos: List<Tiempo>,
    cantidad: Int,
    evaluar: (Int) -> ResultadoPromedio,
): ResultadoPB {
    if (cantidad < 3 || tiempos.size < cantidad) {
        return ResultadoPB(ResultadoPromedio.Insuficiente, emptyList())
    }

    var mejorValor: Double? = null
    var mejorInicio: Int? = null
    var dnfInicio: Int? = null

    for (inicio in 0..(tiempos.size - cantidad)) {
        when (val res = evaluar(inicio)) {
            is ResultadoPromedio.Valor -> {
                if (mejorValor == null || res.segundos < mejorValor) {
                    mejorValor = res.segundos
                    mejorInicio = inicio
                }
            }
            ResultadoPromedio.Dnf -> {
                if (dnfInicio == null) dnfInicio = inicio
            }
            ResultadoPromedio.Insuficiente -> Unit
        }
    }

    if (mejorValor != null && mejorInicio != null) {
        return ResultadoPB(
            resultado = ResultadoPromedio.Valor(mejorValor),
            tiempos = tiempos.subList(mejorInicio, mejorInicio + cantidad),
        )
    }
    if (dnfInicio != null) {
        return ResultadoPB(
            resultado = ResultadoPromedio.Dnf,
            tiempos = tiempos.subList(dnfInicio, dnfInicio + cantidad),
        )
    }
    return ResultadoPB(ResultadoPromedio.Insuficiente, emptyList())
}
