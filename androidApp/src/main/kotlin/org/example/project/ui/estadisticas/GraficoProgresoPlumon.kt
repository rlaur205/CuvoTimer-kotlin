package org.example.project.ui.estadisticas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.R
import org.example.project.domain.PuntoGrafica
import org.example.project.domain.formatoUnDecimal
import org.example.project.platform.textoApp
import org.example.project.theme.LocalTemaApp
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow

/** La línea pasa por cada resultado y los DNF conservan su posición en el eje horizontal. */
@Composable
internal fun GraficoProgresoPlumon(puntos: List<PuntoGrafica>, modifier: Modifier) {
    val tema = LocalTemaApp.current
    val descripcion = textoApp(R.string.practica_grafica_progreso, "Gráfica de progreso")
    val resolucion = textoApp(R.string.practica_eje_resolucion, "Resolución")
    val segundos = textoApp(R.string.practica_eje_segundos, "Segundos")
    val mejor = remember(puntos) { puntos.minBy { it.value } }
    val ejeY = remember(puntos) {
        graduarEje(mejor.value, puntos.maxOf { it.value }, pasoMinimo = 0.1)
    }
    val izquierda = (puntos.first().indice - 1).coerceAtLeast(0)
    val derecha = puntos.last().indice + 1
    val ejeX = remember(izquierda, derecha) {
        graduarEje(izquierda.toDouble(), derecha.toDouble(), pasoMinimo = 1.0)
            .filter { it in izquierda.toDouble()..derecha.toDouble() }
    }
    val gris = tema.textoSecundario
    val alto = 158.dp

    Column(
        modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp)
            .semantics(mergeDescendants = true) { contentDescription = descripcion },
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(segundos, Modifier.align(Alignment.End), color = gris, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Row(Modifier.fillMaxWidth().height(alto), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Column(Modifier.weight(1f)) {
                Canvas(Modifier.fillMaxWidth().weight(1f)) {
                    val margen = 7.dp.toPx()
                    val ancho = (size.width - margen * 2).coerceAtLeast(0f)
                    val altura = (size.height - margen * 2).coerceAtLeast(0f)
                    val cuadricula = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()))
                    val colorGuia = tema.linea.copy(alpha = .30f)

                    val escalaX = ancho / (derecha - izquierda)
                    ejeX.forEach { valor ->
                        val x = margen + ((valor - izquierda) * escalaX).toFloat()
                        drawLine(colorGuia, Offset(x, margen), Offset(x, margen + altura), 1.dp.toPx(), pathEffect = cuadricula)
                    }
                    ejeY.indices.forEach { i ->
                        val y = margen + altura * i / ejeY.lastIndex
                        drawLine(colorGuia, Offset(margen, y), Offset(margen + ancho, y), 1.dp.toPx(), pathEffect = cuadricula)
                    }

                    val escalaY = altura / (ejeY.last() - ejeY.first())
                    val posiciones = puntos.map { punto ->
                        Offset(
                            x = margen + (punto.indice - izquierda) * escalaX,
                            y = margen + ((ejeY.last() - punto.value) * escalaY).toFloat(),
                        )
                    }
                    val trazo = Path().apply {
                        moveTo(posiciones.first().x, posiciones.first().y)
                        for (i in 1..posiciones.lastIndex) {
                            val inicio = posiciones[i - 1]
                            val fin = posiciones[i]
                            val cambio = fin - inicio
                            val distancia = cambio.getDistance()
                            if (distancia <= 0f) continue
                            val curva = minOf(1.8.dp.toPx(), distancia * .13f) * if (i % 2 == 0) 1 else -1
                            val control = (inicio + fin) / 2f + Offset(-cambio.y, cambio.x) * (curva / distancia)
                            quadraticTo(control.x, control.y, fin.x, fin.y)
                        }
                    }
                    drawPath(trazo, tema.texto, style = Stroke(3.1.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))

                    val radio = if (puntos.size > 40) 2.75.dp.toPx() else 4.dp.toPx()
                    posiciones.forEachIndexed { i, centro ->
                        val esMejor = puntos[i].indice == mejor.indice
                        drawCircle(if (esMejor) tema.colorMejor else tema.acento, radio, centro)
                        if (esMejor) {
                            val r = radio + 3.5.dp.toPx()
                            val anillo = Path().apply {
                                moveTo(centro.x + r, centro.y - r * .15f)
                                cubicTo(centro.x + r * .85f, centro.y - r * 1.3f, centro.x - r * .96f, centro.y - r * 1.08f, centro.x - r, centro.y - r * .07f)
                                cubicTo(centro.x - r * 1.12f, centro.y + r * 1.2f, centro.x + r * 1.04f, centro.y + r * 1.06f, centro.x + r, centro.y - r * .15f)
                            }
                            drawPath(anillo, tema.colorMejor, style = Stroke(1.65.dp.toPx(), cap = StrokeCap.Round))
                        }
                    }
                }
            }
            Column(
                Modifier.height(alto),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                ejeY.asReversed().forEach { valor ->
                    Text(formatoUnDecimal(valor).removeSuffix(".0"), color = gris, fontSize = 11.sp, maxLines = 1)
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(start = 7.dp, end = 25.dp)) {
            var anterior = izquierda.toDouble()
            ejeX.forEach { valor ->
                val separacion = (valor - anterior).toFloat()
                if (separacion > 0f) Spacer(Modifier.weight(separacion))
                Text(valor.toInt().toString(), color = gris, fontSize = 11.sp, maxLines = 1)
                anterior = valor
            }
            val restante = (derecha - anterior).toFloat()
            if (restante > 0f) Spacer(Modifier.weight(restante))
        }
        Text(resolucion, color = gris, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

private fun graduarEje(minimo: Double, maximo: Double, pasoMinimo: Double): List<Double> {
    val amplitud = (maximo - minimo).coerceAtLeast(pasoMinimo)
    val potencia = 10.0.pow(floor(log10(amplitud / 4)))
    val factor = listOf(1, 2, 5).firstOrNull { it * potencia >= amplitud / 4 } ?: 10
    val paso = (factor * potencia).coerceAtLeast(pasoMinimo)
    val primero = floor(minimo / paso) * paso
    val intervalos = ceil((maximo - primero) / paso).toInt().coerceAtLeast(1)
    return List(intervalos + 1) { primero + paso * it }
}
