package org.example.project.ui.estadisticas

import org.example.project.R
import org.example.project.platform.textoApp

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.domain.formatoUnDecimal
import org.example.project.domain.grafica
import org.example.project.model.Tiempo
import org.example.project.theme.LocalModoRetro
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaVisual
import org.example.project.ui.components.BrutalCard
import org.example.project.ui.components.PreviewSampleData
import org.example.project.ui.components.TimeCuberTheme
import kotlin.math.max

@Composable
fun GraficoProgresoCanvas(
    tiempos: List<Tiempo>,
    lineColor: Color = LocalTemaApp.current.colorMejor,
    pointHaloColor: Color = LocalTemaApp.current.superficie,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    val puntos = remember(tiempos) { grafica(tiempos) }

    if (puntos.isEmpty()) {
        Box(
            modifier = modifier.fillMaxWidth().height(190.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = if (retro) textoApp(R.string.practica_sin_tiempos_validos_para_mostrar_92e01, "Sin tiempos válidos para mostrar").uppercase() else textoApp(R.string.practica_sin_tiempos_validos_para_mostrar_92e01, "Sin tiempos válidos para mostrar"),
                fontFamily = if (retro) LocalMonoFont.current else FontFamily.Default,
                fontWeight = if (retro) FontWeight.Bold else FontWeight.SemiBold,
                color = tema.textoSecundario,
                fontSize = if (retro) 12.sp else 14.sp,
            )
        }
        return
    }
    if (tema.esPlumon) {
        GraficoProgresoPlumon(puntos, modifier)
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

    val isPreview = LocalInspectionMode.current
    val reveal = remember(puntos.size) { Animatable(if (isPreview) 1f else 0f) }
    LaunchedEffect(puntos.size, isPreview) {
        if (!isPreview) {
            reveal.snapTo(0f)
            reveal.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing),
            )
        }
    }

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
                            fontFamily = if (retro) LocalMonoFont.current else FontFamily.Default,
                            fontSize = 10.sp,
                            fontWeight = if (retro) FontWeight.Bold else FontWeight.SemiBold,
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
                val progress = reveal.value.coerceIn(0f, 1f)

                val dash = if (retro) null else PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                for (step in 0..3) {
                    val y = padTop + chartH * (step / 3f)
                    drawLine(
                        color = if (retro) tema.bordeBrutal.copy(alpha = 0.14f) else tema.linea.copy(alpha = 0.45f),
                        start = Offset(padH, y),
                        end = Offset(size.width - padH, y),
                        strokeWidth = 1.2f,
                        pathEffect = dash,
                    )
                }

                val coords = puntos.map { p ->
                    val xNorm = if (puntos.size == 1) 0.5f else (p.indice - minIdx).toFloat() / xRange.toFloat()
                    val yNorm = ((p.value - yBottom) / yRange).toFloat().coerceIn(0f, 1f)
                    Offset(x = padH + xNorm * chartW, y = padTop + (1f - yNorm) * chartH)
                }

                val revealRight = padH + chartW * progress + 6f

                if (coords.size >= 2) {
                    val linePath = Path().apply {
                        moveTo(coords.first().x, coords.first().y)
                        for (i in 1 until coords.size) lineTo(coords[i].x, coords[i].y)
                    }
                    val areaPath = Path().apply {
                        addPath(linePath)
                        lineTo(coords.last().x, padTop + chartH)
                        lineTo(coords.first().x, padTop + chartH)
                        close()
                    }
                    clipRect(left = 0f, top = 0f, right = revealRight, bottom = size.height) {
                        drawPath(
                            path = areaPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(lineColor.copy(alpha = 0.22f * progress), Color.Transparent),
                                startY = padTop,
                                endY = padTop + chartH,
                            ),
                        )
                        drawPath(
                            path = linePath,
                            color = lineColor,
                            style = Stroke(width = if (retro) 3.2f else 2.6f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                        )
                    }
                }

                val baseRadius = if (coords.size > 60) 2.8f else if (retro) 5.2f else 4.2f
                coords.forEachIndexed { idx, c ->
                    val threshold = if (coords.size <= 1) 0f else idx.toFloat() / (coords.size - 1).toFloat()
                    val localScale = ((progress - threshold * 0.85f) / 0.15f).coerceIn(0f, 1f)
                    if (localScale > 0.01f) {
                        val r = baseRadius * localScale
                        drawCircle(color = pointHaloColor, radius = r + 1.6f * localScale, center = c)
                        drawCircle(color = lineColor, radius = r, center = c)
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 36.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            val axisFont = if (retro) LocalMonoFont.current else FontFamily.Default
            val axisWeight = if (retro) FontWeight.Bold else FontWeight.SemiBold
            Text("#$minIdx", fontFamily = axisFont, fontSize = 10.sp, fontWeight = axisWeight, color = tema.textoSecundario)
            if (maxIdx - minIdx >= 2) {
                Text("#${(minIdx + maxIdx) / 2}", fontFamily = axisFont, fontSize = 10.sp, fontWeight = axisWeight, color = tema.textoSecundario)
            }
            if (maxIdx != minIdx) {
                Text("#$maxIdx", fontFamily = axisFont, fontSize = 10.sp, fontWeight = axisWeight, color = tema.textoSecundario)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GraficoProgresoPreview() {
    TimeCuberTheme(TemaVisual.RetroClaro) {
        Box(modifier = Modifier.background(TemaVisual.RetroClaro.fondo).padding(16.dp)) {
            BrutalCard { GraficoProgresoCanvas(tiempos = PreviewSampleData.tiemposDemo) }
        }
    }
}
