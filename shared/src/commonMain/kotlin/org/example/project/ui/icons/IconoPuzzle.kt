package org.example.project.ui.icons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.tan

/**
 * Pictogramas vectoriales minimalistas en cuadrícula 100×100 para las 14 categorías de puzzles.
 */
@Composable
fun IconoPuzzle(
    categoria: String,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color = LocalTemaApp.current.texto,
    multiplicadorTrazo: Float = 1f,
) {
    Canvas(modifier = modifier.size(size)) {
        val escala = min(this.size.width, this.size.height) / 100f
        val variante = categoria.split(" ").lastOrNull()
        val dimension = (categoria.firstOrNull()?.digitToIntOrNull() ?: 1).coerceAtLeast(1)
        val tieneVariante = variante == "BLD" || variante == "OH"

        val grosorBase = if (size <= 26.dp && dimension >= 5) 1.6f else 2.2f
        val stroke = Stroke(
            width = grosorBase * multiplicadorTrazo * escala,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )

        withTransform({
            scale(escala, escala, Offset.Zero)
            if (tieneVariante) {
                translate(2f, 0f)
                scale(0.82f, 0.82f, Offset.Zero)
            }
        }) {
            val path = when (categoria) {
                "Pyraminx" -> buildPyraminxPath()
                "Megaminx" -> buildMegaminxPath()
                "Skewb" -> buildSkewbPath()
                "Square 1" -> buildSquare1Path()
                "FTO" -> buildFtoPath()
                else -> buildCuadriculaPath(dimension)
            }
            drawPath(
                path = path,
                color = tint,
                style = Stroke(
                    width = grosorBase * multiplicadorTrazo,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
        }

        if (tieneVariante) {
            withTransform({
                scale(escala, escala, Offset.Zero)
            }) {
                val badgePath = if (variante == "BLD") buildOjoTachadoPath() else buildManoPath()
                drawPath(
                    path = badgePath,
                    color = tint,
                    style = Stroke(
                        width = 3.6f * multiplicadorTrazo,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )
            }
        }
    }
}

private fun buildCuadriculaPath(dimension: Int): Path = Path().apply {
    val x0 = 12f
    val y0 = 12f
    val w = 76f
    moveTo(x0, y0)
    lineTo(x0 + w, y0)
    lineTo(x0 + w, y0 + w)
    lineTo(x0, y0 + w)
    close()
    for (linea in 1 until dimension) {
        val avance = linea * w / dimension
        moveTo(x0 + avance, y0); lineTo(x0 + avance, y0 + w)
        moveTo(x0, y0 + avance); lineTo(x0 + w, y0 + avance)
    }
}

private fun buildSkewbPath(): Path = Path().apply {
    val x0 = 12f; val y0 = 12f; val x1 = 88f; val y1 = 88f; val mx = 50f; val my = 50f
    moveTo(x0, y0); lineTo(x1, y0); lineTo(x1, y1); lineTo(x0, y1); close()
    moveTo(mx, y0); lineTo(x1, my); lineTo(mx, y1); lineTo(x0, my); close()
}

private fun buildSquare1Path(): Path = Path().apply {
    val x0 = 12f; val y0 = 12f; val x1 = 88f; val y1 = 88f; val cx = 50f; val cy = 50f
    val semibase = 38f * tan(PI / 12.0).toFloat()
    moveTo(x0, y0); lineTo(x1, y0); lineTo(x1, y1); lineTo(x0, y1); close()
    for (lado in floatArrayOf(y0, y1)) {
        moveTo(cx, cy); lineTo(cx - semibase, lado)
        moveTo(cx, cy); lineTo(cx + semibase, lado)
    }
    for (lado in floatArrayOf(x0, x1)) {
        moveTo(cx, cy); lineTo(lado, cy - semibase)
        moveTo(cx, cy); lineTo(lado, cy + semibase)
    }
}

private fun buildPyraminxPath(): Path = Path().apply {
    fun pt(x: Float, y: Float) = Offset(50f + 44f * (x - y), 8f + 80f * (x + y))
    val p0 = pt(0f, 0f); val p1 = pt(1f, 0f); val p2 = pt(0f, 1f)
    moveTo(p0.x, p0.y); lineTo(p1.x, p1.y); lineTo(p2.x, p2.y); close()
    for (linea in 1..2) {
        val a = linea / 3f
        val a0 = pt(a, 0f); val b0 = pt(0f, a); val ab = pt(a, 1f - a); val ba = pt(1f - a, a)
        moveTo(a0.x, a0.y); lineTo(b0.x, b0.y)
        moveTo(a0.x, a0.y); lineTo(ab.x, ab.y)
        moveTo(b0.x, b0.y); lineTo(ba.x, ba.y)
    }
}

private fun buildMegaminxPath(): Path = Path().apply {
    val paso = 2.0 * PI / 5.0
    val inicio = -PI / 2.0
    val contorno = List(5) { i ->
        val a = inicio + i * paso
        Offset(50f + 45f * cos(a).toFloat(), 52f + 45f * sin(a).toFloat())
    }
    val centro = List(5) { i ->
        val a = inicio + i * paso
        Offset(50f + 20f * cos(a).toFloat(), 52f + 20f * sin(a).toFloat())
    }
    moveTo(contorno[0].x, contorno[0].y)
    for (i in 1 until 5) lineTo(contorno[i].x, contorno[i].y)
    close()
    moveTo(centro[0].x, centro[0].y)
    for (i in 1 until 5) lineTo(centro[i].x, centro[i].y)
    close()
    for (i in 0 until 5) {
        val actual = contorno[i]
        val sig = contorno[(i + 1) % 5]
        val mitad = Offset((actual.x + sig.x) / 2f, (actual.y + sig.y) / 2f)
        moveTo(centro[i].x, centro[i].y); lineTo(actual.x, actual.y)
        moveTo(centro[i].x, centro[i].y); lineTo(mitad.x, mitad.y)
    }
}

private fun buildFtoPath(): Path = Path().apply {
    // Octaedro / diamante con cuadrícula interna (FTO)
    moveTo(50f, 10f); lineTo(90f, 50f); lineTo(50f, 90f); lineTo(10f, 50f); close()
    moveTo(50f, 10f); lineTo(50f, 90f)
    moveTo(10f, 50f); lineTo(90f, 50f)
    moveTo(30f, 30f); lineTo(70f, 30f)
    moveTo(30f, 70f); lineTo(70f, 70f)
    moveTo(30f, 30f); lineTo(30f, 70f)
    moveTo(70f, 30f); lineTo(70f, 70f)
}

private fun buildOjoTachadoPath(): Path = Path().apply {
    moveTo(65f, 87f)
    quadraticTo(81f, 68f, 97f, 87f)
    quadraticTo(81f, 104f, 65f, 87f)
    moveTo(70f, 74f); lineTo(92f, 98f)
}

private fun buildManoPath(): Path = Path().apply {
    moveTo(74f, 98f)
    lineTo(66f, 86f); lineTo(70f, 83f); lineTo(75f, 88f)
    lineTo(75f, 72f); lineTo(81f, 72f); lineTo(81f, 84f)
    lineTo(86f, 79f); lineTo(95f, 84f); lineTo(94f, 98f)
    close()
}

@Preview(showBackground = true)
@Composable
private fun IconoPuzzleGalleryPreview() {
    val categorias = listOf(
        "2x2", "3x3", "3x3 BLD", "3x3 OH", "4x4", "5x5", "6x6", "7x7",
        "Pyraminx", "Megaminx", "Skewb", "Square 1",
    )
    Column(
        modifier = Modifier.background(TemaApp.AZUL_NOCHE.fondo).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        categorias.chunked(4).forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                fila.forEach { cat ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconoPuzzle(categoria = cat, size = 32.dp, tint = TemaApp.AZUL_NOCHE.acento)
                        Text(cat, fontSize = 10.sp, color = TemaApp.AZUL_NOCHE.texto)
                    }
                }
            }
        }
    }
}
