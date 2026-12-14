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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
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
import org.example.project.domain.avg
import org.example.project.domain.formatoPromedio
import org.example.project.domain.formatoUnDecimal
import org.example.project.domain.grafica
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.Tiempo
import org.example.project.platform.textoApp
import org.example.project.theme.FuenteArcade
import org.example.project.theme.FuenteMonoCuvo
import org.example.project.theme.LocalTemaApp
import org.example.project.ui.arcade.ArcadeEncabezadoPellet
import org.example.project.ui.arcade.arcadeAmarillo
import org.example.project.ui.arcade.arcadeCian
import org.example.project.ui.arcade.arcadeParAcento
import org.example.project.ui.arcade.arcadeRojo
import org.example.project.ui.arcade.arcadeSombra
import org.example.project.ui.arcade.arcadeSuperficieProfunda
import org.example.project.ui.arcade.arcadeTextoSobreClaro
import org.example.project.ui.arcade.arcadeTextoSobreOscuro
import org.example.project.ui.arcade.arcadeVerde
import org.example.project.ui.arcade.fondoArcade
import org.example.project.ui.arcade.marcoPixelArcade
import org.example.project.ui.arcade.placaPixelArcade
import org.example.project.ui.components.staggeredEntrance
import org.example.project.ui.components.tactilePressScale
import org.example.project.ui.icons.AppIcons
import kotlin.math.max

/**
 * Pantalla de Estadísticas en diseño Arcade 8-bit:
 * - Consola HUD 4-en-1 con marcos escalonados pixelados (cero bordes suaves).
 * - Tablas High-Score de 2 columnas dentro del marco CRT (sin espacio muerto en el centro).
 * - Monitor CRT de progreso con nodos cuadrados pixelados.
 */
@Composable
internal fun ArcadeEstadisticasScreen(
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
    val mono = FuenteMonoCuvo

    Column(
        modifier = modifier
            .fillMaxSize()
            .fondoArcade(tema),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = textoApp(R.string.practica_estadisticas_f66af, "Estadísticas"),
                    fontFamily = FuenteArcade,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    letterSpacing = (-0.5).sp,
                    color = tema.texto,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (nombreSesion.isNotBlank()) {
                    Text(
                        text = nombreSesion,
                        fontFamily = mono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = tema.textoSecundario,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Box(
                modifier = Modifier
                    .marcoPixelArcade(
                        fondo = tema.arcadeAmarillo,
                        borde = tema.arcadeSombra,
                        sombra = tema.arcadeSombra,
                        paso = 3.5.dp,
                        dobleLinea = false,
                        offsetSombraX = 2.dp,
                        offsetSombraY = 3.dp,
                    )
                    .padding(horizontal = 11.dp, vertical = 6.dp),
            ) {
                Text(
                    text = categoriaSesion.uppercase(),
                    fontFamily = FuenteArcade,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = tema.arcadeTextoSobreClaro,
                )
            }
        }

        if (tiempos.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .marcoPixelArcade(
                            fondo = tema.arcadeSuperficieProfunda,
                            borde = tema.linea,
                            sombra = tema.arcadeSombra,
                            paso = 3.dp,
                            dobleLinea = true,
                            offsetSombraX = 2.dp,
                            offsetSombraY = 4.dp,
                        )
                        .padding(horizontal = 24.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .marcoPixelArcade(
                                fondo = tema.arcadeRojo,
                                borde = tema.arcadeSombra,
                                sombra = tema.arcadeSombra,
                                paso = 2.8.dp,
                                dobleLinea = false,
                                offsetSombraX = 2.dp,
                                offsetSombraY = 2.5.dp,
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = categoriaSesion.uppercase(),
                            fontFamily = FuenteArcade,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = tema.arcadeTextoSobreOscuro,
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = textoApp(R.string.practica_aun_no_hay_estadisticas_dbe13, "Aún no hay estadísticas"),
                        fontFamily = FuenteArcade,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = tema.texto,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = textoApp(
                            R.string.practica_registra_tu_primer_tiempo_en_el_cronometro_para_ve_d725d,
                            "Registra tu primer tiempo en el cronómetro para ver estadísticas.",
                        ),
                        fontSize = 13.5.sp,
                        color = tema.textoSecundario,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 4.dp,
                    bottom = 16.dp + dockContentPadding,
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Bloque 1: Consola HUD 4-en-1 unificada
                item(key = "overview") {
                    ArcadeHudConsoleOverview(
                        solves = tiempos.size.toString(),
                        media = mediaStr,
                        mejor = mejorStr,
                        peor = peorStr,
                        modifier = Modifier
                            .staggeredEntrance(0)
                            .fillMaxWidth(),
                    )
                }

                // Bloque 2: Promedios actuales (Tabla High-Score 2 columnas)
                item(key = "current") {
                    Column(
                        modifier = Modifier
                            .staggeredEntrance(1)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ArcadeEncabezadoPellet(
                            titulo = textoApp(R.string.practica_promedios_actuales_ca494, "Promedios actuales"),
                            colorAcento = tema.arcadeCian,
                            colorTexto = if (tema.esOscuro) tema.arcadeTextoSobreClaro else tema.arcadeTextoSobreOscuro,
                        )
                        ArcadeLeaderboardTable(
                            items = promediosActuales,
                            borderColor = tema.linea,
                            seedColor = 0,
                            esRecords = false,
                        )
                    }
                }

                // Bloque 3: Récords personales (Hall of Fame 2 columnas)
                item(key = "records") {
                    Column(
                        modifier = Modifier
                            .staggeredEntrance(2)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ArcadeEncabezadoPellet(
                            titulo = textoApp(R.string.practica_records_personales_43fb1, "Récords personales"),
                            colorAcento = tema.arcadeAmarillo,
                            colorTexto = tema.arcadeTextoSobreClaro,
                        )
                        ArcadeLeaderboardTable(
                            items = recordsMetricas,
                            borderColor = tema.arcadeAmarillo,
                            seedColor = 2,
                            esRecords = true,
                        )
                    }
                }

                // Bloque 4: Progreso (Monitor CRT)
                item(key = "chart") {
                    Column(
                        modifier = Modifier
                            .staggeredEntrance(3)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ArcadeEncabezadoPellet(
                            titulo = textoApp(R.string.practica_progreso_1fe5f, "Progreso"),
                            colorAcento = tema.arcadeRojo,
                            colorTexto = tema.arcadeTextoSobreOscuro,
                        )
                        GraficoProgresoArcade(
                            tiempos = tiempos,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ArcadeHudConsoleOverview(
    solves: String,
    media: String,
    mejor: String,
    peor: String,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    Box(
        modifier = modifier
            .marcoPixelArcade(
                fondo = tema.arcadeSuperficieProfunda,
                borde = tema.linea,
                sombra = tema.arcadeSombra,
                paso = 6.dp,
                dobleLinea = true,
                offsetSombraX = 2.dp,
                offsetSombraY = 4.dp,
            )
            .padding(8.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                ArcadeHudSlot(
                    etiqueta = textoApp(R.string.practica_solves_a3b22, "Solves"),
                    valor = solves,
                    colorAcento = tema.arcadeAmarillo,
                    colorValor = tema.texto,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .padding(vertical = 6.dp)
                        .background(tema.linea.copy(alpha = 0.42f)),
                )
                ArcadeHudSlot(
                    etiqueta = textoApp(R.string.practica_media_3b563, "Media"),
                    valor = media,
                    colorAcento = tema.arcadeCian,
                    colorValor = tema.arcadeCian,
                    modifier = Modifier.weight(1f),
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .height(1.dp)
                    .background(tema.linea.copy(alpha = 0.42f)),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                ArcadeHudSlot(
                    etiqueta = textoApp(R.string.practica_mejor_d802d, "Mejor"),
                    valor = mejor,
                    colorAcento = tema.arcadeVerde,
                    colorValor = tema.arcadeVerde,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .padding(vertical = 6.dp)
                        .background(tema.linea.copy(alpha = 0.42f)),
                )
                ArcadeHudSlot(
                    etiqueta = textoApp(R.string.practica_peor_ea991, "Peor"),
                    valor = peor,
                    colorAcento = tema.arcadeRojo,
                    colorValor = tema.arcadeRojo,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        // Pixel cuadrado central en el cruce
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(7.dp)
                .background(tema.arcadeAmarillo)
                .border(1.dp, tema.arcadeSombra),
        )
    }
}

@Composable
private fun ArcadeHudSlot(
    etiqueta: String,
    valor: String,
    colorAcento: Color,
    colorValor: Color,
    modifier: Modifier = Modifier,
) {
    val mono = FuenteMonoCuvo
    Column(
        modifier = modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .background(colorAcento),
            )
            Text(
                text = etiqueta.uppercase(),
                fontFamily = mono,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.5.sp,
                letterSpacing = 0.6.sp,
                color = colorAcento,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        AutoFitArcadeValue(
            text = valor,
            style = TextStyle(
                fontFamily = mono,
                fontWeight = FontWeight.Black,
                fontSize = 32.sp,
                letterSpacing = (-0.8).sp,
                color = colorValor,
                fontFeatureSettings = "tnum",
            ),
            minFontSize = 18.sp,
            maxFontSize = 32.sp,
        )
    }
}

@Composable
private fun ArcadeLeaderboardTable(
    items: List<MetricaItem>,
    borderColor: Color,
    seedColor: Int,
    esRecords: Boolean,
) {
    val tema = LocalTemaApp.current
    val filas = remember(items) { items.chunked(2) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .marcoPixelArcade(
                fondo = tema.arcadeSuperficieProfunda,
                borde = borderColor,
                sombra = tema.arcadeSombra,
                paso = 6.dp,
                dobleLinea = true,
                offsetSombraX = 2.dp,
                offsetSombraY = 4.dp,
            )
            .padding(horizontal = 8.dp, vertical = 8.dp),
    ) {
        filas.forEachIndexed { rowIdx, fila ->
            if (rowIdx > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp)
                        .height(1.dp)
                        .background(tema.linea.copy(alpha = 0.25f)),
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ArcadeLeaderboardCell(
                    item = fila[0],
                    indiceColor = seedColor + rowIdx * 2,
                    esRecords = esRecords,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .padding(vertical = 4.dp)
                        .background(tema.linea.copy(alpha = 0.28f)),
                )
                if (fila.size > 1) {
                    ArcadeLeaderboardCell(
                        item = fila[1],
                        indiceColor = seedColor + rowIdx * 2 + 1,
                        esRecords = esRecords,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ArcadeLeaderboardCell(
    item: MetricaItem,
    indiceColor: Int,
    esRecords: Boolean,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val mono = FuenteMonoCuvo
    val interactuable = item.onClick != null && item.disponible
    val hayValor = item.valor != "—"
    val (acento, fondoSuave) = tema.arcadeParAcento(indiceColor)
    val interactionSource = remember { MutableInteractionSource() }

    val cellModifier = modifier
        .then(
            if (interactuable) {
                Modifier
                    .tactilePressScale(0.97f, interactionSource)
                    .clickable(interactionSource = interactionSource, indication = null) {
                        item.onClick.invoke()
                    }
            } else Modifier,
        )
        .padding(horizontal = 8.dp, vertical = 14.dp)

    val textoBadge = if (acento == tema.arcadeAmarillo || (tema.esOscuro && (acento == tema.arcadeCian || acento == tema.arcadeVerde))) {
        tema.arcadeTextoSobreClaro
    } else {
        tema.arcadeTextoSobreOscuro
    }

    Row(
        modifier = cellModifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (esRecords && item.disponible) {
            Text(
                text = "★",
                fontSize = 12.sp,
                color = tema.arcadeAmarillo,
            )
        }

        // Placa pixelada con esquinas escalonadas para la métrica
        Box(
            modifier = Modifier
                .placaPixelArcade(
                    fondo = if (hayValor) fondoSuave else Color.Transparent,
                    borde = if (hayValor) acento else tema.linea.copy(alpha = 0.35f),
                    paso = 2.8.dp,
                    grosorBorde = if (hayValor) 1.4.dp else 1.dp,
                )
                .padding(horizontal = 7.dp, vertical = 4.dp),
        ) {
            BasicText(
                text = item.titulo.uppercase(),
                style = TextStyle(
                    fontFamily = mono,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    letterSpacing = 0.3.sp,
                    color = if (hayValor) acento else tema.textoTerciario,
                ),
                maxLines = 1,
                softWrap = false,
                autoSize = TextAutoSize.StepBased(
                    minFontSize = 8.sp,
                    maxFontSize = 12.sp,
                ),
            )
        }

        // Guía corta de pixeles cuadrados (· · ·)
        Canvas(
            modifier = Modifier
                .weight(1f)
                .height(6.dp),
        ) {
            if (size.width < 6.dp.toPx()) return@Canvas
            val sq = 2.dp.toPx()
            val step = 5.5.dp.toPx()
            var x = 1.dp.toPx()
            val top = (size.height - sq) / 2f
            val dotColor = if (hayValor) acento.copy(alpha = 0.45f) else tema.textoTerciario.copy(alpha = 0.32f)
            while (x + sq <= size.width - 1.dp.toPx()) {
                drawRect(dotColor, topLeft = Offset(x, top), size = Size(sq, sq))
                x += step
            }
        }

        BasicText(
            text = item.valor,
            style = TextStyle(
                fontFamily = mono,
                fontWeight = FontWeight.Black,
                fontSize = if (hayValor) 23.sp else 18.sp,
                color = if (hayValor) (item.valueColor ?: tema.texto) else tema.textoTerciario,
                fontFeatureSettings = "tnum",
            ),
            maxLines = 1,
            softWrap = false,
            autoSize = TextAutoSize.StepBased(
                minFontSize = 15.sp,
                maxFontSize = if (hayValor) 23.sp else 18.sp,
            ),
        )

        if (interactuable) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .placaPixelArcade(
                        fondo = acento,
                        borde = tema.arcadeSombra,
                        paso = 2.8.dp,
                        grosorBorde = 1.2.dp,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = AppIcons.ArrowUpRight,
                    contentDescription = textoApp(R.string.practica_ver_detalle_c09c2, "Ver detalle"),
                    tint = textoBadge,
                    modifier = Modifier.size(12.dp),
                )
            }
        }
    }
}

@Composable
private fun GraficoProgresoArcade(
    tiempos: List<Tiempo>,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val mono = FuenteMonoCuvo
    val puntos = remember(tiempos) { grafica(tiempos) }

    if (puntos.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(180.dp)
                .marcoPixelArcade(
                    fondo = tema.arcadeSuperficieProfunda,
                    borde = tema.linea,
                    sombra = tema.arcadeSombra,
                    paso = 3.dp,
                    dobleLinea = true,
                    offsetSombraX = 2.dp,
                    offsetSombraY = 4.dp,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = textoApp(R.string.practica_sin_tiempos_validos_para_mostrar_92e01, "Sin tiempos válidos para mostrar"),
                fontFamily = FuenteArcade,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = tema.textoSecundario,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
        return
    }

    val mediaVal = remember(tiempos) {
        val validos = tiempos.filter { it.penalizacion != PenalizacionTiempo.DNF }
        if (validos.isEmpty()) null else validos.sumOf { it.tiempo } / validos.size
    }
    val mejorVal = remember(puntos) { puntos.minOf { it.value } }

    val minVal = remember(puntos) { puntos.minOf { it.value } }
    val maxVal = remember(puntos) { puntos.maxOf { it.value } }
    val spanY = max(maxVal - minVal, 0.5)
    val yBottom = (minVal - spanY * 0.1).coerceAtLeast(0.0)
    val yTop = maxVal + spanY * 0.1
    val yRange = max(yTop - yBottom, 0.5)

    val minIdx = remember(puntos) { puntos.first().indice }
    val maxIdx = remember(puntos) { max(puntos.last().indice, minIdx + 1) }

    val isPreview = LocalInspectionMode.current
    val animProgress = remember(puntos) { Animatable(if (isPreview) 1f else 0f) }
    LaunchedEffect(puntos) {
        if (!isPreview) {
            animProgress.snapTo(0f)
            animProgress.animateTo(1f, animationSpec = tween(550, easing = FastOutSlowInEasing))
        }
    }

    val yLabels = listOf(
        formatoUnDecimal(yTop),
        formatoUnDecimal((yTop + yBottom) / 2.0),
        formatoUnDecimal(yBottom),
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .marcoPixelArcade(
                fondo = tema.arcadeSuperficieProfunda,
                borde = tema.linea,
                sombra = tema.arcadeSombra,
                paso = 6.dp,
                dobleLinea = true,
                offsetSombraX = 2.dp,
                offsetSombraY = 4.dp,
            )
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(175.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(end = 10.dp, top = 4.dp, bottom = 4.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End,
            ) {
                yLabels.forEach { lbl ->
                    Text(
                        text = "${lbl}s",
                        fontFamily = mono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = tema.textoSecundario,
                    )
                }
            }

            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            ) {
                val w = size.width
                val h = size.height
                val gridColor = tema.linea.copy(alpha = 0.28f)
                val dashGrid = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)

                for (i in 0..4) {
                    val y = h * (i / 4f)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dashGrid,
                    )
                }

                if (mediaVal != null) {
                    val avgY = (h - ((mediaVal - yBottom) / yRange) * h).toFloat().coerceIn(0f, h)
                    drawLine(
                        color = tema.arcadeAmarillo.copy(alpha = 0.8f),
                        start = Offset(0f, avgY),
                        end = Offset(w, avgY),
                        strokeWidth = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f),
                    )
                }

                val coords = puntos.map { pt ->
                    val x = if (puntos.size == 1) w / 2f else ((pt.indice - minIdx).toFloat() / (maxIdx - minIdx).toFloat()) * w
                    val y = (h - ((pt.value - yBottom) / yRange) * h).toFloat().coerceIn(4f, h - 4f)
                    Offset(x, y)
                }

                val path = Path().apply {
                    coords.forEachIndexed { idx, p ->
                        if (idx == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
                    }
                }

                val reveal = animProgress.value
                clipRect(right = w * reveal) {
                    drawPath(
                        path = path,
                        color = tema.arcadeCian.copy(alpha = 0.22f),
                        style = Stroke(
                            width = 7.dp.toPx(),
                            cap = StrokeCap.Square,
                            join = StrokeJoin.Miter,
                        ),
                    )
                    drawPath(
                        path = path,
                        color = tema.arcadeCian,
                        style = Stroke(
                            width = 2.6.dp.toPx(),
                            cap = StrokeCap.Square,
                            join = StrokeJoin.Miter,
                        ),
                    )
                }

                if (coords.size <= 40) {
                    coords.forEachIndexed { idx, p ->
                        if (p.x <= w * reveal + 2f) {
                            val esMejor = puntos[idx].value <= mejorVal + 1e-6
                            val markerColor = if (esMejor) tema.arcadeVerde else tema.arcadeAmarillo
                            val sq = if (esMejor) 7.5.dp.toPx() else 5.5.dp.toPx()
                            drawRect(
                                color = tema.arcadeSombra,
                                topLeft = Offset(p.x - sq / 2f - 1.dp.toPx(), p.y - sq / 2f - 1.dp.toPx()),
                                size = Size(sq + 2.dp.toPx(), sq + 2.dp.toPx()),
                            )
                            drawRect(
                                color = markerColor,
                                topLeft = Offset(p.x - sq / 2f, p.y - sq / 2f),
                                size = Size(sq, sq),
                            )
                        }
                    }
                }
            }
        }

        val ao5Actual = remember(tiempos) { formatoPromedio(avg(tiempos, 5)) }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f),
            ) {
                Box(Modifier.size(8.dp).background(tema.arcadeVerde))
                Text(
                    text = "${textoApp(R.string.practica_mejor_d802d, "Mejor")}: ${formatoUnDecimal(mejorVal)}s",
                    fontFamily = mono,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = tema.arcadeVerde,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(Modifier.size(8.dp).background(tema.arcadeAmarillo))
                Text(
                    text = "Ao5: $ao5Actual",
                    fontFamily = mono,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = tema.arcadeAmarillo,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun AutoFitArcadeValue(
    text: String,
    style: TextStyle,
    minFontSize: TextUnit,
    maxFontSize: TextUnit,
) {
    BasicText(
        text = text,
        style = style,
        maxLines = 1,
        softWrap = false,
        autoSize = TextAutoSize.StepBased(
            minFontSize = minFontSize,
            maxFontSize = maxFontSize,
        ),
    )
}
