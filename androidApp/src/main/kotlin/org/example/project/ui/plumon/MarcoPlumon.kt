package org.example.project.ui.plumon

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/** Contorno de tinta con curvas y presión variables, estable entre fotogramas. */
fun Modifier.marcoPlumon(color: Color, grosor: Dp = 2.dp, radio: Dp = 16.dp): Modifier = drawWithCache {
    val stroke = grosor.toPx().coerceAtMost(size.minDimension / 5)
    val inset = stroke * .9f
    val right = size.width - inset
    val bottom = size.height - inset
    val r = minOf(radio.toPx(), (right - inset) * .46f, (bottom - inset) * .46f)
    val horizontal = right - inset - r * 2
    val vertical = bottom - inset - r * 2
    val ondaX = minOf(stroke * 1.65f, r / 3f, horizontal / 3f)
    val ondaY = minOf(stroke * 1.2f, r / 3f, vertical / 3f)
    val startX = inset + r
    val endX = right - r
    val startY = inset + r
    val endY = bottom - r
    val centro = Path().apply {
        moveTo(startX, inset + ondaX * .4f)
        cubicTo(startX + horizontal * .28f, inset + ondaX, endX - horizontal * .34f, inset - ondaX, endX, inset)
        quadraticTo(right, inset, right, startY)
        cubicTo(right - ondaY, startY + vertical * .36f, right + ondaY, endY - vertical * .36f, right, endY)
        quadraticTo(right, bottom, endX, bottom)
        cubicTo(endX - horizontal * .34f, bottom - ondaX, startX + horizontal * .38f, bottom + ondaX, startX, bottom - ondaX * .2f)
        quadraticTo(inset, bottom - ondaX * .2f, inset, endY)
        cubicTo(inset + ondaY, endY - vertical * .36f, inset - ondaY, startY + vertical * .36f, inset, startY)
        quadraticTo(inset, inset + ondaX * .4f, startX, inset + ondaX * .4f)
        close()
    }
    val tinta = contornoTinta(centro, stroke)
    onDrawBehind { drawPath(tinta, color) }
}

fun Modifier.circuloPlumon(
    color: Color,
    grosor: Dp = 2.dp,
    progreso: () -> Float = { 1f },
): Modifier = drawWithCache {
    val stroke = grosor.toPx()
    val centro = Path().apply {
        val w = size.width
        val h = size.height
        moveTo(w * .52f, stroke)
        cubicTo(w * .8f, stroke * .1f, w - stroke * .4f, h * .21f, w - stroke, h * .49f)
        cubicTo(w - stroke * .8f, h * .77f, w * .77f, h - stroke, w * .47f, h - stroke)
        cubicTo(w * .18f, h - stroke * .6f, stroke * .6f, h * .76f, stroke, h * .51f)
        cubicTo(stroke, h * .23f, w * .24f, stroke * 1.7f, w * .52f, stroke)
        close()
    }
    val tinta = contornoTinta(centro, stroke)
    val medida = PathMeasure().apply { setPath(centro, forceClosed = true) }
    val tramo = Path()
    onDrawBehind {
        val avance = progreso()
        if (avance >= 1f) {
            drawPath(tinta, color)
        } else if (avance > 0f) {
            tramo.reset()
            medida.getSegment(0f, medida.length * avance, tramo, startWithMoveTo = true)
            drawPath(tramo, color, style = Stroke(stroke, cap = StrokeCap.Round))
        }
    }
}

fun Modifier.trazoPlumon(color: Color, grosor: Dp = 2.dp, vertical: Boolean = false): Modifier = drawWithCache {
    val stroke = grosor.toPx().coerceAtMost(size.minDimension)
    val w = size.width
    val h = size.height
    val trazo = Path().apply {
        if (vertical) {
            moveTo(w * .56f, stroke / 2)
            cubicTo(w * .25f, h * .28f, w * .34f, h * .65f, w * .61f, h - stroke / 2)
        } else {
            moveTo(stroke / 2, h * .50f)
            cubicTo(w * .28f, h * .18f, w * .68f, h * .76f, w - stroke / 2, h * .38f)
        }
    }
    onDrawBehind { drawPath(trazo, color, style = Stroke(stroke, cap = StrokeCap.Round)) }
}

/** Separador corto de libreta, con una curva estable para cada fila. */
internal fun Modifier.divisorPlumon(color: Color, semilla: Int): Modifier = drawWithCache {
    val azar = Random(semilla)
    val inicio = size.width * (.08f + azar.nextFloat() * .06f)
    val final = size.width * (.81f + azar.nextFloat() * .08f)
    val centro = size.height / 2f
    val curva = (3.1f + azar.nextFloat()) * if (azar.nextBoolean()) 1f else -1f
    val trazo = Path().apply {
        moveTo(inicio, centro + curva.dp.toPx() * .45f)
        cubicTo(
            inicio + (final - inicio) * .24f, centro - curva.dp.toPx(),
            inicio + (final - inicio) * .67f, centro + curva.dp.toPx() * .82f,
            final, centro - curva.dp.toPx() * .22f,
        )
    }
    onDrawBehind { drawPath(trazo, color, style = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round)) }
}

private fun contornoTinta(centro: Path, grosor: Float): Path {
    val medida = PathMeasure().apply { setPath(centro, forceClosed = true) }
    val contorno = Path().apply { fillType = PathFillType.EvenOdd }
    if (medida.length <= 0f || grosor <= 0f) return contorno

    val muestras = (medida.length / grosor).toInt().coerceIn(48, 192)
    for (lado in listOf(-1, 1)) {
        for (i in 0 until muestras) {
            val t = i.toFloat() / muestras
            val distancia = medida.length * t
            val punto = medida.getPosition(distancia)
            val tangente = medida.getTangent(distancia)
            val presion = 1 + .16 * sin(t * PI * 6 + .6) + .09 * sin(t * PI * 10)
            val ancho = grosor * .5f * presion.toFloat() * lado
            val x = punto.x - tangente.y * ancho
            val y = punto.y + tangente.x * ancho
            if (i == 0) contorno.moveTo(x, y) else contorno.lineTo(x, y)
        }
        contorno.close()
    }
    return contorno
}
