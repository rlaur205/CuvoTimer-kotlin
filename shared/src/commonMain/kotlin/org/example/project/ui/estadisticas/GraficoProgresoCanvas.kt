package org.example.project.ui.estadisticas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.domain.formatoUnDecimal
import org.example.project.domain.grafica
import org.example.project.model.Tiempo
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import org.example.project.ui.components.BrutalCard
import org.example.project.ui.components.PreviewSampleData
import org.example.project.ui.components.TimeCuberTheme
import kotlin.math.max

/**
 * Gráfica Neo-Brutalista estilo Droplert Price History:
 * líneas horizontales limpias, trazado verde esmeralda firme, relleno suave y puntos sólidos.
 */
@Composable
fun GraficoProgresoCanvas(
    tiempos: List<Tiempo>,
    lineColor: Color = LocalTemaApp.current.colorMejor,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val puntos = remember(tiempos) { grafica(tiempos) }

    if (puntos.isEmpty()) {
        Box(
            modifier = modifier.fillMaxWidth().height(190.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "SIN TIEMPOS VÁLIDOS PARA GRAFICAR",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = tema.textoSecundario,
                fontSize = 12.sp,
            )
        }
        return
    }

    val minVal = remember(puntos) { puntos.minOf { it.value } }
    val maxVal = remember(puntos) { puntos.maxOf { it.value } }
    val spanY = max(maxVal - minVal, 0.5)
    val yBottom = (minVal - spanY * 0.1).coerceAtLeast(0.0)
    val yTop = maxVal + spanY * 0.1
    val yRange = max(yTop - yBottom, 0.5)

    val minIdx = remember(puntos) { puntos.first().indice }
    val maxIdx = remember(puntos) { puntos.last().indice }
    val xRange = max(maxIdx - minIdx, 1)

    val yLabels = remember(yBottom, yTop) {
        listOf(
            formatoUnDecimal(yTop),
            formatoUnDecimal(yBottom + yRange * 0.66),
            formatoUnDecimal(yBottom + yRange * 0.33),
            formatoUnDecimal(yBottom),
        )
    }

    Column(
        modifier = modifier.fillMaxWidth().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(185.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(
                modifier = Modifier.height(185.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End,
            ) {
                yLabels.forEach { label ->
                    Text(
                        text = "${label}s",
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = tema.textoSecundario,
                    )
                }
            }

            Canvas(modifier = Modifier.weight(1f).height(185.dp)) {
                val padTop = 8f
                val padBottom = 8f
                val padH = 8f
                val chartW = size.width - padH * 2f
                val chartH = size.height - padTop - padBottom

                for (step in 0..3) {
                    val y = padTop + chartH * (step / 3f)
                    drawLine(
                        color = tema.bordeBrutal.copy(alpha = 0.14f),
                        start = Offset(padH, y),
                        end = Offset(size.width - padH, y),
                        strokeWidth = 1.2f,
                    )
                }

                val coords = puntos.map { p ->
                    val xNorm = if (puntos.size == 1) 0.5f else (p.indice - minIdx).toFloat() / xRange.toFloat()
                    val yNorm = ((p.value - yBottom) / yRange).toFloat().coerceIn(0f, 1f)
                    Offset(
                        x = padH + xNorm * chartW,
                        y = padTop + (1f - yNorm) * chartH,
                    )
                }

                if (coords.size >= 2) {
                    val linePath = Path().apply {
                        moveTo(coords.first().x, coords.first().y)
                        for (i in 1 until coords.size) {
                            lineTo(coords[i].x, coords[i].y)
                        }
                    }

                    val areaPath = Path().apply {
                        addPath(linePath)
                        lineTo(coords.last().x, padTop + chartH)
                        lineTo(coords.first().x, padTop + chartH)
                        close()
                    }

                    drawPath(
                        path = areaPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(lineColor.copy(alpha = 0.24f), lineColor.copy(alpha = 0.03f)),
                            startY = padTop,
                            endY = padTop + chartH,
                        ),
                    )

                    drawPath(
                        path = linePath,
                        color = lineColor,
                        style = Stroke(width = 3.2f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                }

                val pointRadius = if (coords.size > 60) 3.0f else 5.2f
                coords.forEach { c ->
                    drawCircle(color = tema.superficie, radius = pointRadius + 1.8f, center = c)
                    drawCircle(color = lineColor, radius = pointRadius, center = c)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 36.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("#$minIdx", fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = tema.textoSecundario)
            if (maxIdx - minIdx >= 2) {
                val mid = (minIdx + maxIdx) / 2
                Text("#$mid", fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = tema.textoSecundario)
            }
            if (maxIdx != minIdx) {
                Text("#$maxIdx", fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = tema.textoSecundario)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GraficoProgresoBrutalPreview() {
    TimeCuberTheme(TemaApp.CLARO) {
        Box(modifier = Modifier.background(TemaApp.CLARO.fondo).padding(16.dp)) {
            BrutalCard {
                GraficoProgresoCanvas(tiempos = PreviewSampleData.tiemposDemo)
            }
        }
    }
}
