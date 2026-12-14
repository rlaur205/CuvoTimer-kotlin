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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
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
import androidx.compose.ui.text.font.FontStyle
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
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.Tiempo
import org.example.project.platform.textoApp
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.LocalTemaApp
import org.example.project.ui.components.staggeredEntrance
import org.example.project.ui.components.tactilePressScale
import org.example.project.ui.diario.BarraPrensaRegistroDiario
import org.example.project.ui.diario.DiarioBandaHalftone
import org.example.project.ui.diario.DiarioEncabezadoSeccion
import org.example.project.ui.diario.diarioBermellon
import org.example.project.ui.diario.diarioBermellonFondo
import org.example.project.ui.diario.diarioCobalto
import org.example.project.ui.diario.diarioCobaltoFondo
import org.example.project.ui.diario.diarioEsmeralda
import org.example.project.ui.diario.diarioEsmeraldaFondo
import org.example.project.ui.diario.diarioOcre
import org.example.project.ui.diario.diarioOcreFondo
import org.example.project.ui.diario.diarioParAcento
import org.example.project.ui.diario.diarioReglaSuave
import org.example.project.ui.diario.diarioTextoSobreOcre
import org.example.project.ui.diario.diarioTextoSobreTinta
import org.example.project.ui.diario.fondoPapelDiario
import org.example.project.ui.diario.ranuraPunteadaDiario
import org.example.project.ui.diario.recortePrensaDiario
import org.example.project.ui.diario.rememberHalftoneDotBrush
import org.example.project.ui.icons.AppIcons
import kotlin.math.max

@Composable
internal fun DiarioEstadisticasScreen(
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .fondoPapelDiario(tema),
    ) {
        // Cabecera de suplemento de periódico: titular + bandera risográfica + registro CMYK
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = textoApp(R.string.practica_estadisticas_f66af, "Estadísticas"),
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Black,
                        fontSize = 36.sp,
                        letterSpacing = (-0.8).sp,
                        color = tema.texto,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (nombreSesion.isNotBlank()) {
                        Text(
                            text = nombreSesion,
                            fontFamily = FontFamily.Serif,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = tema.textoSecundario,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                val flagShape = RoundedCornerShape(6.dp)
                val flagHalftone = rememberHalftoneDotBrush(tema.diarioCobalto.copy(alpha = 0.55f), tilePx = 7, radiusRatio = 0.30f)
                Box(
                    modifier = Modifier
                        .padding(end = 2.5.dp, bottom = 2.5.dp)
                        .drawBehind {
                            val off = 2.5.dp.toPx()
                            val r = 6.dp.toPx()
                            drawRoundRect(
                                brush = flagHalftone,
                                topLeft = Offset(off, off),
                                size = size,
                                cornerRadius = CornerRadius(r, r),
                            )
                        }
                        .clip(flagShape)
                        .background(tema.diarioBermellon)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = categoriaSesion.uppercase(),
                        fontFamily = mono,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.5.sp,
                        letterSpacing = 0.9.sp,
                        color = tema.diarioTextoSobreTinta,
                        maxLines = 1,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            BarraPrensaRegistroDiario()
        }

        if (tiempos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 16.dp)
                    .padding(bottom = dockContentPadding),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .recortePrensaDiario(tema, radio = 8.dp)
                        .padding(horizontal = 24.dp, vertical = 30.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(tema.diarioCobalto)
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = categoriaSesion.uppercase(),
                            fontFamily = mono,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            letterSpacing = 0.9.sp,
                            color = tema.diarioTextoSobreTinta,
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = textoApp(R.string.practica_aun_no_hay_estadisticas_dbe13, "Aún no hay estadísticas"),
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        color = tema.texto,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = textoApp(
                            R.string.practica_registra_tu_primer_tiempo_en_el_cronometro_para_ve_d725d,
                            "Registra tu primer tiempo en el cronómetro para ver estadísticas.",
                        ),
                        fontSize = 13.sp,
                        color = tema.textoSecundario,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            val filasActuales = remember(promediosActuales) { promediosActuales.chunked(2) }
            val filasRecords = remember(recordsMetricas) { recordsMetricas.chunked(2) }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp,
                    bottom = 16.dp + dockContentPadding,
                ),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                // Bloque 1: Resumen 2x2 estilo editorial Guardian con banda Ben-Day + número enorme centrado
                item(key = "overview") {
                    Column(
                        modifier = Modifier
                            .staggeredEntrance(0)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            DiarioTarjetaResumenBand(
                                etiqueta = textoApp(R.string.practica_solves_a3b22, "Solves"),
                                valor = tiempos.size.toString(),
                                fondo = tema.diarioOcreFondo,
                                colorBanda = tema.diarioOcre,
                                textoBanda = tema.diarioTextoSobreOcre,
                                colorValor = tema.texto,
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                            )
                            DiarioTarjetaResumenBand(
                                etiqueta = textoApp(R.string.practica_media_3b563, "Media"),
                                valor = mediaStr,
                                fondo = tema.diarioCobaltoFondo,
                                colorBanda = tema.diarioCobalto,
                                textoBanda = tema.diarioTextoSobreTinta,
                                colorValor = tema.texto,
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            DiarioTarjetaResumenBand(
                                etiqueta = textoApp(R.string.practica_mejor_d802d, "Mejor"),
                                valor = mejorStr,
                                fondo = tema.diarioEsmeraldaFondo,
                                colorBanda = tema.diarioEsmeralda,
                                textoBanda = tema.diarioTextoSobreTinta,
                                colorValor = tema.diarioEsmeralda,
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                            )
                            DiarioTarjetaResumenBand(
                                etiqueta = textoApp(R.string.practica_peor_ea991, "Peor"),
                                valor = peorStr,
                                fondo = tema.diarioBermellonFondo,
                                colorBanda = tema.diarioBermellon,
                                textoBanda = tema.diarioTextoSobreTinta,
                                colorValor = tema.diarioBermellon,
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                            )
                        }
                    }
                }

                // Bloque 2: Promedios actuales
                item(key = "current") {
                    Column(
                        modifier = Modifier
                            .staggeredEntrance(1)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        DiarioEncabezadoSeccion(
                            titulo = textoApp(R.string.practica_promedios_actuales_ca494, "Promedios actuales"),
                            colorAcento = tema.diarioCobalto,
                            colorTextoTab = tema.diarioTextoSobreTinta,
                        )
                        DiarioGridTarjetas(
                            filas = filasActuales,
                            seedColor = 0,
                            esRecords = false,
                        )
                    }
                }

                // Bloque 3: Récords personales
                item(key = "records") {
                    Column(
                        modifier = Modifier
                            .staggeredEntrance(2)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        DiarioEncabezadoSeccion(
                            titulo = textoApp(R.string.practica_records_personales_43fb1, "Récords personales"),
                            colorAcento = tema.diarioOcre,
                            colorTextoTab = tema.diarioTextoSobreOcre,
                        )
                        DiarioGridTarjetas(
                            filas = filasRecords,
                            seedColor = 2,
                            esRecords = true,
                        )
                    }
                }

                // Bloque 4: Progreso
                item(key = "chart") {
                    Column(
                        modifier = Modifier
                            .staggeredEntrance(3)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        DiarioEncabezadoSeccion(
                            titulo = textoApp(R.string.practica_progreso_1fe5f, "Progreso"),
                            colorAcento = tema.diarioBermellon,
                            colorTextoTab = tema.diarioTextoSobreTinta,
                        )
                        GraficoProgresoDiario(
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
private fun DiarioTarjetaResumenBand(
    etiqueta: String,
    valor: String,
    fondo: Color,
    colorBanda: Color,
    textoBanda: Color,
    colorValor: Color,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    Column(
        modifier = modifier.recortePrensaDiario(
            tema = tema,
            radio = 6.dp,
            fondo = fondo,
            colorBorde = colorBanda.copy(alpha = 0.78f),
            colorTrama = colorBanda.copy(alpha = if (tema.esOscuro) 0.45f else 0.36f),
            dobleFilete = false,
            sombraOffset = 3.5.dp,
        ),
    ) {
        DiarioBandaHalftone(
            etiqueta = etiqueta,
            colorBanda = colorBanda,
            textoBanda = textoBanda,
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            AutoFitDiarioValue(
                text = valor,
                style = TextStyle(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Black,
                    fontSize = 38.sp,
                    letterSpacing = (-0.7).sp,
                    color = colorValor,
                    textAlign = TextAlign.Center,
                    fontFeatureSettings = "tnum",
                ),
                minFontSize = 20.sp,
                maxFontSize = 38.sp,
            )
        }
    }
}

@Composable
private fun DiarioGridTarjetas(
    filas: List<List<MetricaItem>>,
    seedColor: Int,
    esRecords: Boolean,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        filas.forEachIndexed { rowIdx, fila ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                fila.forEachIndexed { colIdx, item ->
                    val globalIdx = rowIdx * 2 + colIdx + seedColor
                    DiarioTarjetaMetrica(
                        item = item,
                        colorIdx = globalIdx,
                        esRecords = esRecords,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
                if (fila.size == 1) {
                    Spacer(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
            }
        }
    }
}

@Composable
private fun DiarioTarjetaMetrica(
    item: MetricaItem,
    colorIdx: Int,
    esRecords: Boolean,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val mono = LocalMonoFont.current
    val (acento, fondoSuave) = tema.diarioParAcento(colorIdx)

    val clickSource = remember { MutableInteractionSource() }
    val clickAction = item.onClick
    val tieneValor = item.valor != "—"
    val interactuable = item.disponible && clickAction != null
    val baseModifier = if (interactuable) {
        modifier
            .tactilePressScale(0.98f, clickSource)
            .clickable(
                interactionSource = clickSource,
                indication = null,
                onClick = clickAction,
            )
    } else {
        modifier
    }

    if (!tieneValor) {
        Column(
            modifier = baseModifier
                .ranuraPunteadaDiario(tema, radio = 6.dp)
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = item.titulo.uppercase(),
                fontFamily = mono,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 0.8.sp,
                color = tema.textoTerciario,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "—",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Medium,
                fontSize = 24.sp,
                color = tema.textoTerciario,
                textAlign = TextAlign.Center,
            )
        }
        return
    }

    val textoBadge = if (acento == tema.diarioOcre) {
        tema.diarioTextoSobreOcre
    } else {
        tema.diarioTextoSobreTinta
    }
    val colorValor = item.valueColor ?: tema.texto

    Column(
        modifier = baseModifier.recortePrensaDiario(
            tema = tema,
            radio = 6.dp,
            fondo = fondoSuave,
            colorBorde = acento.copy(alpha = 0.72f),
            colorTrama = acento.copy(alpha = if (tema.esOscuro) 0.44f else 0.34f),
            dobleFilete = false,
            sombraOffset = 3.dp,
        ),
    ) {
        Box(Modifier.fillMaxWidth().height(5.5.dp).background(acento))
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = item.titulo.uppercase(),
                        fontFamily = mono,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp,
                        letterSpacing = 0.8.sp,
                        color = acento,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                    if (esRecords && !item.esContador) {
                        Text(
                            text = " ★",
                            fontSize = 11.sp,
                            color = acento,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                AutoFitDiarioValue(
                    text = item.valor,
                    style = TextStyle(
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Black,
                        fontSize = 30.sp,
                        letterSpacing = (-0.4).sp,
                        color = colorValor,
                        textAlign = TextAlign.Center,
                        fontFeatureSettings = "tnum",
                    ),
                    minFontSize = 16.sp,
                    maxFontSize = 30.sp,
                )
            }

            if (interactuable) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(7.dp)
                        .size(20.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(acento),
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
}

@Composable
private fun GraficoProgresoDiario(
    tiempos: List<Tiempo>,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val mono = LocalMonoFont.current
    val puntos = remember(tiempos) { grafica(tiempos) }

    if (puntos.isEmpty()) {
        Column(
            modifier = modifier.recortePrensaDiario(tema, radio = 8.dp),
        ) {
            Box(Modifier.fillMaxWidth().height(5.5.dp).background(tema.diarioBermellon))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = textoApp(R.string.practica_sin_tiempos_validos_para_mostrar_92e01, "Sin tiempos válidos para mostrar"),
                    fontFamily = FontFamily.Serif,
                    fontSize = 13.sp,
                    color = tema.textoSecundario,
                )
            }
        }
        return
    }

    val minVal = remember(puntos) { puntos.minOf { it.value } }
    val maxVal = remember(puntos) { puntos.maxOf { it.value } }
    val mediaGeneral = remember(puntos) { puntos.map { it.value }.average() }

    val ao5Puntos = remember(tiempos) {
        if (tiempos.size < 5) {
            emptyList()
        } else {
            val cronologicos = tiempos.reversed()
            val resultado = ArrayList<Pair<Int, Double>>()
            var idxValido = 0
            for (i in cronologicos.indices) {
                val t = cronologicos[i]
                if (t.penalizacion == PenalizacionTiempo.DNF) continue
                if (i >= 4) {
                    val ventana = cronologicos.subList(i - 4, i + 1)
                    val r = avg(ventana, 5)
                    if (r is ResultadoPromedio.Valor) {
                        resultado.add(idxValido to r.segundos)
                    }
                }
                idxValido++
            }
            resultado
        }
    }

    val isPreview = LocalInspectionMode.current
    val progresoAnim = remember { Animatable(if (isPreview) 1f else 0f) }
    LaunchedEffect(puntos.size, puntos.lastOrNull()?.value) {
        if (!isPreview) {
            progresoAnim.snapTo(0f)
            progresoAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
            )
        }
    }

    val colorTiempo = tema.diarioBermellon
    val colorMedia = tema.diarioCobalto
    val colorAo5 = tema.diarioEsmeralda
    val colorPb = tema.diarioOcre
    val colorGrid = tema.diarioReglaSuave
    val colorPapel = tema.superficie

    val yMin = (minVal - 0.5).coerceAtLeast(0.0)
    val yMax = max(maxVal + 0.5, yMin + 1.0)
    val yMid = (yMin + yMax) / 2.0
    val halftoneBar = rememberHalftoneDotBrush(tema.diarioTextoSobreTinta.copy(alpha = 0.16f), tilePx = 7, radiusRatio = 0.25f)

    Column(
        modifier = modifier.recortePrensaDiario(tema, radio = 8.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .background(tema.diarioBermellon)
                .drawBehind { drawRect(brush = halftoneBar, size = size) },
        )

        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DiarioChipLeyenda(color = colorTiempo, fondo = tema.diarioBermellonFondo, texto = "SOLVE", mono = mono)
                DiarioChipLeyenda(color = colorMedia, fondo = tema.diarioCobaltoFondo, texto = "AVG", mono = mono)
                if (ao5Puntos.isNotEmpty()) {
                    DiarioChipLeyenda(color = colorAo5, fondo = tema.diarioEsmeraldaFondo, texto = "AO5", mono = mono)
                }
                DiarioChipLeyenda(color = colorPb, fondo = tema.diarioOcreFondo, texto = "PB", mono = mono)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(40.dp)
                        .padding(end = 6.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End,
                ) {
                    Text(
                        text = formatoUnDecimal(yMax),
                        fontFamily = mono,
                        fontSize = 10.sp,
                        color = tema.textoSecundario,
                        maxLines = 1,
                    )
                    Text(
                        text = formatoUnDecimal(yMid),
                        fontFamily = mono,
                        fontSize = 10.sp,
                        color = tema.textoSecundario,
                        maxLines = 1,
                    )
                    Text(
                        text = formatoUnDecimal(yMin),
                        fontFamily = mono,
                        fontSize = 10.sp,
                        color = tema.textoSecundario,
                        maxLines = 1,
                    )
                }

                Canvas(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(end = 4.dp),
                ) {
                    val w = size.width
                    val h = size.height
                    val span = (yMax - yMin).coerceAtLeast(0.001)
                    fun yFor(v: Double): Float = (h - ((v - yMin) / span) * h).toFloat().coerceIn(4f, h - 4f)
                    fun xFor(idx: Int): Float =
                        if (puntos.size <= 1) w / 2f else (idx.toFloat() / (puntos.size - 1)) * w

                    val dashGrid = PathEffect.dashPathEffect(floatArrayOf(5f, 7f), 0f)
                    listOf(4f, h / 2f, h - 4f).forEach { gy ->
                        drawLine(
                            color = colorGrid,
                            start = Offset(0f, gy),
                            end = Offset(w, gy),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = dashGrid,
                        )
                    }

                    val mediaY = yFor(mediaGeneral)
                    drawLine(
                        color = colorMedia.copy(alpha = 0.85f),
                        start = Offset(0f, mediaY),
                        end = Offset(w, mediaY),
                        strokeWidth = 1.6.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f),
                    )

                    val clipRight = w * progresoAnim.value
                    clipRect(right = clipRight) {
                        if (puntos.size >= 2) {
                            val coords = puntos.mapIndexed { idx, p -> Offset(xFor(idx), yFor(p.value)) }
                            val curvePath = Path().apply {
                                moveTo(coords[0].x, coords[0].y)
                                for (i in 0 until coords.lastIndex) {
                                    val p0 = coords[i]
                                    val p1 = coords[i + 1]
                                    val cx = (p0.x + p1.x) / 2f
                                    cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                                }
                            }
                            drawPath(
                                path = curvePath,
                                color = colorTiempo,
                                style = Stroke(
                                    width = 2.6.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round,
                                ),
                            )

                            if (puntos.size <= 25) {
                                coords.forEach { pt ->
                                    drawCircle(
                                        color = colorPapel,
                                        radius = 4.2.dp.toPx(),
                                        center = pt,
                                    )
                                    drawCircle(
                                        color = colorTiempo,
                                        radius = 2.5.dp.toPx(),
                                        center = pt,
                                    )
                                }
                            }
                        }

                        if (ao5Puntos.size >= 2) {
                            val ao5Coords = ao5Puntos.map { (ptIdx, value) -> Offset(xFor(ptIdx), yFor(value)) }
                            val ao5Path = Path().apply {
                                moveTo(ao5Coords[0].x, ao5Coords[0].y)
                                for (i in 0 until ao5Coords.lastIndex) {
                                    val p0 = ao5Coords[i]
                                    val p1 = ao5Coords[i + 1]
                                    val cx = (p0.x + p1.x) / 2f
                                    cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                                }
                            }
                            drawPath(
                                path = ao5Path,
                                color = colorAo5,
                                style = Stroke(
                                    width = 1.9.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 5f), 0f),
                                ),
                            )
                        }
                    }

                    val pbIdx = puntos.indexOfFirst { it.value == minVal }
                    if (pbIdx >= 0 && progresoAnim.value >= (if (puntos.size <= 1) 0f else pbIdx.toFloat() / (puntos.size - 1))) {
                        val px = xFor(pbIdx)
                        val py = yFor(puntos[pbIdx].value)
                        drawCircle(
                            color = colorPb,
                            radius = 7.dp.toPx(),
                            center = Offset(px, py),
                        )
                        drawCircle(
                            color = colorPapel,
                            radius = 4.dp.toPx(),
                            center = Offset(px, py),
                        )
                        drawCircle(
                            color = colorTiempo,
                            radius = 2.2.dp.toPx(),
                            center = Offset(px, py),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DiarioChipLeyenda(
    color: Color,
    fondo: Color,
    texto: String,
    mono: FontFamily,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(fondo)
            .border(0.9.dp, color.copy(alpha = 0.40f), RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = texto,
            fontFamily = mono,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 10.sp,
            letterSpacing = 0.6.sp,
            color = color,
            maxLines = 1,
        )
    }
}

@Composable
private fun AutoFitDiarioValue(
    text: String,
    style: TextStyle,
    minFontSize: TextUnit,
    maxFontSize: TextUnit,
    modifier: Modifier = Modifier,
) {
    BasicText(
        text = text,
        modifier = modifier.fillMaxWidth(),
        style = style,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        autoSize = TextAutoSize.StepBased(
            minFontSize = minFontSize,
            maxFontSize = maxFontSize,
            stepSize = 0.5.sp,
        ),
    )
}
