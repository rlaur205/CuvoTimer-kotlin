package org.example.project.ui.estadisticas

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.R
import org.example.project.domain.ResultadoPromedio
import org.example.project.domain.avg
import org.example.project.domain.formatoUnDecimal
import org.example.project.domain.grafica
import org.example.project.model.Tiempo
import org.example.project.platform.textoApp
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.LocalTemaApp
import org.example.project.ui.components.staggeredEntrance
import org.example.project.ui.components.tactilePressScale
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.terminal.terminalDivisorSuave
import org.example.project.ui.terminal.terminalElevado
import org.example.project.ui.terminal.terminalOro
import org.example.project.ui.terminal.terminalPurpura
import kotlin.math.max

@Composable
internal fun TerminalEstadisticasScreen(
    tiempos: List<Tiempo>,
    nombreSesion: String,
    categoriaSesion: String,
    mejorStr: String,
    peorStr: String,
    mediaStr: String,
    promediosActuales: List<MetricaItem>,
    recordsMetricas: List<MetricaItem>,
    modifier: Modifier = Modifier,
    dockContentPadding: Dp = 0.dp,
) {
    val tema = LocalTemaApp.current
    val mono = LocalMonoFont.current

    Column(modifier = modifier.fillMaxSize()) {
        // Barra superior estilo pestaña de editor
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(tema.superficie)
                .statusBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .background(tema.superficie),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .background(tema.fondo)
                        .drawBehind {
                            drawRect(color = tema.acento, size = Size(size.width, 2.dp.toPx()))
                        }
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        text = textoApp(R.string.practica_estadisticas_f66af, "Estadísticas"),
                        fontFamily = mono,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = tema.texto,
                        maxLines = 1,
                    )
                }
                Box(Modifier.width(1.dp).fillMaxHeight().background(tema.linea))
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = categoriaSesion,
                        fontFamily = mono,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = tema.terminalOro,
                        maxLines = 1,
                    )
                    if (!nombreSesion.equals(categoriaSesion, ignoreCase = true)) {
                        Text(
                            text = " / $nombreSesion",
                            fontFamily = mono,
                            fontSize = 11.5.sp,
                            color = tema.textoSecundario,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(tema.linea))
        }

        if (tiempos.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(bottom = dockContentPadding),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .background(tema.superficie)
                        .border(1.dp, tema.linea)
                        .padding(horizontal = 24.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = textoApp(R.string.practica_aun_no_hay_estadisticas_dbe13, "Aún no hay estadísticas"),
                        fontFamily = mono,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = tema.texto,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = textoApp(
                            R.string.practica_registra_tu_primer_tiempo_en_el_cronometro_para_ve_d725d,
                            "Registra tu primer tiempo en el cronómetro para ver tu progreso.",
                        ),
                        fontFamily = mono,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = tema.textoSecundario,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            return
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 14.dp + dockContentPadding),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Bloque 1: Resumen en cuadrícula dividida (0 dp)
            item(key = "terminal_resumen") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredEntrance(0)
                        .background(tema.superficie)
                        .border(1.dp, tema.linea),
                ) {
                    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                        TerminalHeroCell(
                            etiqueta = textoApp(R.string.practica_mejor_d802d, "Mejor"),
                            valor = mejorStr,
                            acento = tema.colorMejor,
                            valorColor = tema.colorMejor,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                        Box(Modifier.width(1.dp).fillMaxHeight().background(tema.linea))
                        TerminalHeroCell(
                            etiqueta = textoApp(R.string.practica_media_3b563, "Media"),
                            valor = mediaStr,
                            acento = tema.acento,
                            valorColor = tema.texto,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                    }
                    Box(Modifier.fillMaxWidth().height(1.dp).background(tema.terminalDivisorSuave))
                    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                        TerminalMiniCell(
                            etiqueta = textoApp(R.string.practica_solves_a3b22, "Solves"),
                            valor = "${tiempos.size}",
                            valorColor = tema.texto,
                            modifier = Modifier.weight(1f),
                        )
                        Box(Modifier.width(1.dp).fillMaxHeight().background(tema.terminalDivisorSuave))
                        TerminalMiniCell(
                            etiqueta = textoApp(R.string.practica_peor_ea991, "Peor"),
                            valor = peorStr,
                            valorColor = tema.colorPeligro,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Bloque 2: Promedios actuales
            item(key = "terminal_promedios") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredEntrance(1)
                        .background(tema.superficie)
                        .border(1.dp, tema.linea),
                ) {
                    TerminalPaneHeader(
                        titulo = textoApp(R.string.practica_promedios_actuales_ca494, "Promedios actuales"),
                        acento = tema.acento,
                    )
                    TerminalMatrixGrid(
                        items = promediosActuales,
                        acentoClave = tema.acento,
                        esRecords = false,
                    )
                }
            }

            // Bloque 3: Récords personales
            item(key = "terminal_records") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredEntrance(2)
                        .background(tema.superficie)
                        .border(1.dp, tema.linea),
                ) {
                    TerminalPaneHeader(
                        titulo = textoApp(R.string.practica_records_personales_43fb1, "Récords personales"),
                        acento = tema.terminalOro,
                    )
                    TerminalMatrixGrid(
                        items = recordsMetricas,
                        acentoClave = tema.terminalOro,
                        esRecords = true,
                    )
                }
            }

            // Bloque 4: Gráfica plana al final (sin degradados)
            item(key = "terminal_progreso") {
                Box(modifier = Modifier.fillMaxWidth().staggeredEntrance(3)) {
                    GraficoProgresoTerminal(tiempos = tiempos)
                }
            }
        }
    }
}

@Composable
private fun TerminalPaneHeader(
    titulo: String,
    acento: Color,
) {
    val tema = LocalTemaApp.current
    val mono = LocalMonoFont.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(tema.terminalElevado)
            .drawBehind {
                drawRect(color = acento, size = Size(2.5.dp.toPx(), size.height))
            }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = titulo.uppercase(),
            fontFamily = mono,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.9.sp,
            color = tema.textoSecundario,
            maxLines = 1,
        )
    }
    Box(Modifier.fillMaxWidth().height(1.dp).background(tema.linea))
}

@Composable
private fun TerminalHeroCell(
    etiqueta: String,
    valor: String,
    acento: Color,
    valorColor: Color,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val mono = LocalMonoFont.current
    Column(
        modifier = modifier
            .drawBehind {
                drawRect(color = acento, size = Size(3.dp.toPx(), size.height))
            }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = etiqueta.uppercase(),
            fontFamily = mono,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.8.sp,
            color = tema.textoSecundario,
            maxLines = 1,
        )
        AutoFitTerminalValue(
            text = valor,
            maxFontSize = 28.sp,
            color = valorColor,
        )
    }
}

@Composable
private fun TerminalMiniCell(
    etiqueta: String,
    valor: String,
    valorColor: Color,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val mono = LocalMonoFont.current
    Column(
        modifier = modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = etiqueta.uppercase(),
            fontFamily = mono,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.7.sp,
            color = tema.textoSecundario,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        AutoFitTerminalValue(
            text = valor,
            maxFontSize = 16.sp,
            color = valorColor,
        )
    }
}

@Composable
private fun TerminalMatrixGrid(
    items: List<MetricaItem>,
    acentoClave: Color,
    esRecords: Boolean,
) {
    val tema = LocalTemaApp.current
    val mono = LocalMonoFont.current
    val columnas = if (LocalConfiguration.current.fontScale >= 1.45f) 1 else 2

    Column(modifier = Modifier.fillMaxWidth().background(tema.superficie)) {
        items.chunked(columnas).forEachIndexed { rowIdx, fila ->
            if (rowIdx > 0) {
                Box(Modifier.fillMaxWidth().height(1.dp).background(tema.terminalDivisorSuave))
            }
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                fila.forEachIndexed { colIdx, item ->
                    if (colIdx > 0) {
                        Box(Modifier.width(1.dp).fillMaxHeight().background(tema.terminalDivisorSuave))
                    }
                    val interactionSource = remember { MutableInteractionSource() }
                    val clickAction = item.onClick
                    val clickable = item.disponible && clickAction != null
                    val sinValor = item.valor == "—"
                    val valorColor = when {
                        sinValor -> tema.textoTerciario
                        item.valor == "DNF" -> tema.colorPeligro
                        esRecords && item.disponible -> tema.colorMejor
                        else -> item.valueColor ?: tema.texto
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .then(
                                if (clickable) {
                                    Modifier
                                        .tactilePressScale(0.97f, interactionSource)
                                        .clickable(interactionSource = interactionSource, indication = null) {
                                            clickAction()
                                        }
                                } else Modifier,
                            )
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = item.titulo.uppercase(),
                                fontFamily = mono,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.7.sp,
                                color = if (clickable) acentoClave else if (sinValor) tema.textoTerciario else tema.textoSecundario,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            if (clickable) {
                                Icon(
                                    imageVector = AppIcons.ArrowUpRight,
                                    contentDescription = textoApp(R.string.practica_ver_detalle_c09c2, "Ver detalle"),
                                    tint = acentoClave,
                                    modifier = Modifier.size(13.dp),
                                )
                            }
                        }
                        AutoFitTerminalValue(
                            text = item.valor,
                            maxFontSize = 22.sp,
                            color = valorColor,
                        )
                    }
                }
                if (columnas == 2 && fila.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun GraficoProgresoTerminal(
    tiempos: List<Tiempo>,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val mono = LocalMonoFont.current
    val puntos = remember(tiempos) { grafica(tiempos) }

    if (puntos.isEmpty()) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .background(tema.superficie)
                .border(1.dp, tema.linea),
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().height(160.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = textoApp(R.string.practica_sin_tiempos_validos_para_mostrar_92e01, "Sin tiempos válidos para mostrar"),
                    fontFamily = mono,
                    fontSize = 12.sp,
                    color = tema.textoSecundario,
                )
            }
        }
        return
    }

    val minVal = remember(puntos) { puntos.minOf { it.value } }
    val maxVal = remember(puntos) { puntos.maxOf { it.value } }
    val avgVal = remember(puntos) { puntos.map { it.value }.average() }
    val bestPointIndex = remember(puntos) {
        puntos.indices.minByOrNull { puntos[it].value } ?: 0
    }
    val ao5Puntos: List<Pair<Int, Double>> = remember(tiempos, puntos) {
        if (puntos.size < 5) emptyList()
        else {
            val validIndices = puntos.map { it.indice }
            validIndices.mapNotNull { idx ->
                val slice = tiempos.take(idx)
                val res = avg(slice, 5)
                (res as? ResultadoPromedio.Valor)?.let { idx to it.segundos }
            }
        }
    }

    val allVals = remember(puntos, ao5Puntos) {
        puntos.map { it.value } + ao5Puntos.map { it.second }
    }
    val yMinRaw = allVals.minOrNull() ?: minVal
    val yMaxRaw = allVals.maxOrNull() ?: maxVal
    val spanY = max(yMaxRaw - yMinRaw, 0.5)
    val yBottom = (yMinRaw - spanY * 0.12).coerceAtLeast(0.0)
    val yTop = yMaxRaw + spanY * 0.12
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
                animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
            )
        }
    }

    val yLabels = remember(yBottom, yTop) {
        listOf(
            formatoUnDecimal(yTop),
            formatoUnDecimal(yBottom + yRange * 0.5),
            formatoUnDecimal(yBottom),
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(tema.superficie)
            .border(1.dp, tema.linea),
    ) {
        TerminalPaneHeader(
            titulo = textoApp(R.string.practica_progreso_1fe5f, "Progreso"),
            acento = tema.colorMejor,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${formatoUnDecimal(minVal)}s – ${formatoUnDecimal(maxVal)}s",
                    fontFamily = mono,
                    fontSize = 10.sp,
                    color = tema.textoSecundario,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("─", fontFamily = mono, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = tema.acento)
                    Text("AVG", fontFamily = mono, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = tema.terminalOro)
                    if (ao5Puntos.size >= 2) {
                        Text("Ao5", fontFamily = mono, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = tema.terminalPurpura)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().height(172.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(
                    modifier = Modifier.height(172.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End,
                ) {
                    yLabels.forEach { label ->
                        Text(
                            text = "${label}s",
                            style = TextStyle(
                                fontFamily = mono,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = tema.textoTerciario,
                        )
                    }
                }

                Canvas(modifier = Modifier.weight(1f).height(172.dp)) {
                    val padTop = 8f
                    val padBottom = 8f
                    val padH = 6f
                    val chartW = size.width - padH * 2f
                    val chartH = size.height - padTop - padBottom
                    val progress = reveal.value.coerceIn(0f, 1f)

                    for (step in 0..4) {
                        val y = padTop + chartH * (step / 4f)
                        drawLine(
                            color = tema.terminalDivisorSuave,
                            start = Offset(padH, y),
                            end = Offset(size.width - padH, y),
                            strokeWidth = 1f,
                        )
                    }
                    for (step in 0..4) {
                        val x = padH + chartW * (step / 4f)
                        drawLine(
                            color = tema.terminalDivisorSuave.copy(alpha = 0.65f),
                            start = Offset(x, padTop),
                            end = Offset(x, padTop + chartH),
                            strokeWidth = 1f,
                        )
                    }

                    // Línea de referencia plana de la media
                    val avgNorm = ((avgVal - yBottom) / yRange).toFloat().coerceIn(0f, 1f)
                    val avgY = padTop + (1f - avgNorm) * chartH
                    drawLine(
                        color = tema.terminalOro.copy(alpha = 0.80f),
                        start = Offset(padH, avgY),
                        end = Offset(size.width - padH, avgY),
                        strokeWidth = 1.5f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f),
                    )

                    val coords = puntos.map { p ->
                        val xNorm = if (puntos.size == 1) 0.5f else (p.indice - minIdx).toFloat() / xRange.toFloat()
                        val yNorm = ((p.value - yBottom) / yRange).toFloat().coerceIn(0f, 1f)
                        Offset(x = padH + xNorm * chartW, y = padTop + (1f - yNorm) * chartH)
                    }

                    val revealRight = padH + chartW * progress + 6f

                    clipRect(left = 0f, top = 0f, right = revealRight, bottom = size.height) {
                        if (ao5Puntos.size >= 2) {
                            val ao5Path = Path().apply {
                                ao5Puntos.forEachIndexed { idx, (i, v) ->
                                    val xNorm = (i - minIdx).toFloat() / xRange.toFloat()
                                    val yNorm = ((v - yBottom) / yRange).toFloat().coerceIn(0f, 1f)
                                    val pt = Offset(padH + xNorm * chartW, padTop + (1f - yNorm) * chartH)
                                    if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                                }
                            }
                            drawPath(
                                path = ao5Path,
                                color = tema.terminalPurpura.copy(alpha = 0.90f),
                                style = Stroke(
                                    width = 1.8f,
                                    cap = StrokeCap.Butt,
                                    join = StrokeJoin.Miter,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 5f), 0f),
                                ),
                            )
                        }

                        if (coords.size >= 2) {
                            val linePath = Path().apply {
                                moveTo(coords.first().x, coords.first().y)
                                for (i in 1 until coords.size) lineTo(coords[i].x, coords[i].y)
                            }
                            drawPath(
                                path = linePath,
                                color = tema.acento,
                                style = Stroke(width = 2.2f, cap = StrokeCap.Butt, join = StrokeJoin.Miter),
                            )
                        }
                    }

                    if (coords.size <= 50) {
                        coords.forEachIndexed { idx, c ->
                            val threshold = if (coords.size <= 1) 0f else idx.toFloat() / (coords.size - 1).toFloat()
                            val localScale = ((progress - threshold * 0.85f) / 0.15f).coerceIn(0f, 1f)
                            if (localScale > 0.01f) {
                                val half = 2.5f * localScale
                                drawRect(
                                    color = tema.superficie,
                                    topLeft = Offset(c.x - half - 1f, c.y - half - 1f),
                                    size = Size((half + 1f) * 2f, (half + 1f) * 2f),
                                )
                                drawRect(
                                    color = tema.acento,
                                    topLeft = Offset(c.x - half, c.y - half),
                                    size = Size(half * 2f, half * 2f),
                                )
                            }
                        }
                    }

                    val bestCoord = coords.getOrNull(bestPointIndex)
                    if (bestCoord != null && progress > 0.2f) {
                        val s = 5.5f
                        drawRect(
                            color = tema.colorMejor,
                            topLeft = Offset(bestCoord.x - s, bestCoord.y - s),
                            size = Size(s * 2f, s * 2f),
                            style = Stroke(width = 1.6f),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 34.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("#$minIdx", fontFamily = mono, fontSize = 9.5.sp, color = tema.textoTerciario)
                if (maxIdx - minIdx >= 2) {
                    Text("#${(minIdx + maxIdx) / 2}", fontFamily = mono, fontSize = 9.5.sp, color = tema.textoTerciario)
                }
                if (maxIdx != minIdx) {
                    Text("#$maxIdx", fontFamily = mono, fontSize = 9.5.sp, color = tema.textoTerciario)
                }
            }
        }
    }
}

@Composable
private fun AutoFitTerminalValue(
    text: String,
    maxFontSize: TextUnit,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val mono = LocalMonoFont.current
    BasicText(
        text = text,
        modifier = modifier.fillMaxWidth(),
        style = TextStyle(
            fontFamily = mono,
            fontSize = maxFontSize,
            fontWeight = FontWeight.Bold,
            fontFeatureSettings = "tnum, zero",
            color = color,
        ),
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Clip,
        autoSize = TextAutoSize.StepBased(
            minFontSize = 11.sp,
            maxFontSize = maxFontSize,
            stepSize = 0.5.sp,
        ),
    )
}
