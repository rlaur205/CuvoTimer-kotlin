package org.example.project.ui.estadisticas

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.domain.ResultadoPB
import org.example.project.domain.avg
import org.example.project.domain.desviacion
import org.example.project.domain.extremosDePromedio
import org.example.project.domain.formatoPromedio
import org.example.project.domain.mediaTotal
import org.example.project.domain.mejorTiempo
import org.example.project.domain.mo3
import org.example.project.domain.pbAvg
import org.example.project.domain.pbMo3
import org.example.project.domain.peorTiempo
import org.example.project.model.Tiempo
import org.example.project.theme.BloqueTema
import org.example.project.theme.LocalModoRetro
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import org.example.project.theme.TemaVisual
import org.example.project.ui.components.AdaptiveEmptyState
import org.example.project.ui.components.BloqueEstadisticoCard
import org.example.project.ui.components.BrutalCard
import org.example.project.ui.components.BrutalPillTag
import org.example.project.ui.components.EncabezadoBloqueEstadistico
import org.example.project.ui.components.PreviewSampleData
import org.example.project.ui.components.TimeCuberTheme
import org.example.project.ui.components.rememberBrutalPressOffset
import org.example.project.ui.components.staggeredEntrance
import org.example.project.ui.components.tactilePressScale
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.tiempos.TiempoDetalleSheet
import org.example.project.ui.tiempos.TiempoRowNormalCard
import org.example.project.ui.tiempos.TiempoRowRetroCard

private data class DetallePromedioState(
    val titulo: String,
    val tiempos: List<Tiempo>,
    val mostrarExtremos: Boolean,
)

private data class MetricaItem(
    val titulo: String,
    val valor: String,
    val valueColor: Color? = null,
    val disponible: Boolean = false,
    val esContador: Boolean = false,
    val onClick: (() -> Unit)? = null,
)

private val VentanasAo = listOf(5, 12, 25, 50, 100, 200, 500, 1000)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EstadisticasScreen(
    tiempos: List<Tiempo>,
    nombreSesion: String,
    modifier: Modifier = Modifier,
    categoriaSesion: String = "3x3",
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    var detalleHoja by remember { mutableStateOf<DetallePromedioState?>(null) }
    var tiempoDetalleSoloLectura by remember { mutableStateOf<Tiempo?>(null) }

    val mejorStr = remember(tiempos) { mejorTiempo(tiempos)?.texto(largo = true) ?: "—" }
    val peorStr = remember(tiempos) { peorTiempo(tiempos)?.texto(largo = true) ?: "—" }
    val mediaStr = remember(tiempos) { formatoPromedio(mediaTotal(tiempos)) }
    val desviacionStr = remember(tiempos) { desviacion(tiempos) }

    val promediosActuales = remember(tiempos) {
        buildList {
            add(MetricaItem("Último", tiempos.lastOrNull()?.texto(largo = false) ?: "—"))
            add(
                MetricaItem(
                    titulo = "Mo3",
                    valor = formatoPromedio(mo3(tiempos)),
                    disponible = tiempos.size >= 3,
                    onClick = {
                        detalleHoja = DetallePromedioState(
                            titulo = "Mo3",
                            tiempos = tiempos.takeLast(3),
                            mostrarExtremos = false,
                        )
                    },
                ),
            )
            VentanasAo.forEach { n ->
                add(
                    MetricaItem(
                        titulo = "Ao$n",
                        valor = formatoPromedio(avg(tiempos, n)),
                        disponible = tiempos.size >= n,
                        onClick = {
                            detalleHoja = DetallePromedioState(
                                titulo = "Ao$n",
                                tiempos = tiempos.takeLast(n),
                                mostrarExtremos = true,
                            )
                        },
                    ),
                )
            }
        }
    }

    val pbsCalculados: List<Pair<String, ResultadoPB>> = remember(tiempos) {
        buildList {
            add("Mo3" to pbMo3(tiempos))
            VentanasAo.forEach { n -> add("Ao$n" to pbAvg(tiempos, n)) }
        }
    }

    val recordsMetricas = remember(pbsCalculados, desviacionStr) {
        buildList {
            pbsCalculados.forEach { (titulo, pb) ->
                val esAo = titulo.startsWith("Ao")
                add(
                    MetricaItem(
                        titulo = titulo,
                        valor = formatoPromedio(pb.resultado),
                        disponible = pb.tiempos.isNotEmpty(),
                        onClick = {
                            detalleHoja = DetallePromedioState(
                                titulo = titulo,
                                tiempos = pb.tiempos,
                                mostrarExtremos = esAo,
                            )
                        },
                    ),
                )
            }
            add(MetricaItem("Desviación", desviacionStr))
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(tema.fondo),
    ) {
        if (retro) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Estadísticas",
                    color = tema.texto,
                    fontSize = 33.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.8).sp,
                    maxLines = 1,
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(tema.retroLila)
                        .border(1.6.dp, tema.bordeBrutal, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = categoriaSesion,
                        fontFamily = LocalMonoFont.current,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = tema.retroTintaOscura,
                        maxLines = 1,
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier.fillMaxWidth().statusBarsPadding().height(52.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Estadísticas",
                    color = tema.texto,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
        }

        if (tiempos.isEmpty()) {
            AdaptiveEmptyState(
                icon = AppIcons.LineChart,
                titulo = "Aún no hay estadísticas",
                descripcion = "Registra tu primer tiempo en el cronómetro para ver tu progreso.",
                modifier = Modifier.weight(1f),
            )
        } else if (retro) {
            EstadisticasBodyRetro(
                tiempos = tiempos,
                mejorStr = mejorStr,
                peorStr = peorStr,
                mediaStr = mediaStr,
                promediosActuales = promediosActuales,
                recordsMetricas = recordsMetricas,
                modifier = Modifier.weight(1f),
            )
        } else {
            EstadisticasBodyNormal(
                tiempos = tiempos,
                mejorStr = mejorStr,
                peorStr = peorStr,
                mediaStr = mediaStr,
                promediosActuales = promediosActuales,
                recordsMetricas = recordsMetricas,
                modifier = Modifier.weight(1f),
            )
        }
    }

    val hoja = detalleHoja
    if (hoja != null) {
        ModalBottomSheet(
            onDismissRequest = { detalleHoja = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false),
            containerColor = if (retro) tema.fondo else tema.superficie,
            contentColor = tema.texto,
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
            dragHandle = {
                BottomSheetDefaults.DragHandle(
                    color = if (retro) tema.bordeBrutal.copy(alpha = 0.45f) else tema.textoSecundario.copy(alpha = 0.35f),
                )
            },
        ) {
            DetalleTiemposPromedioContent(
                titulo = hoja.titulo,
                tiempos = hoja.tiempos,
                mostrarExtremos = hoja.mostrarExtremos,
                onSelectTiempo = { tiempo -> tiempoDetalleSoloLectura = tiempo },
                onDismiss = { detalleHoja = null },
            )
        }
    }

    val tiempoSoloLectura = tiempoDetalleSoloLectura
    if (tiempoSoloLectura != null) {
        TiempoDetalleSheet(
            tiempo = tiempoSoloLectura,
            categoria = tiempoSoloLectura.categoria ?: categoriaSesion,
            onDismiss = { tiempoDetalleSoloLectura = null },
            soloLectura = true,
        )
    }
}

@Composable
private fun EstadisticasBodyRetro(
    tiempos: List<Tiempo>,
    mejorStr: String,
    peorStr: String,
    mediaStr: String,
    promediosActuales: List<MetricaItem>,
    recordsMetricas: List<MetricaItem>,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val resumenTiles = remember(tiempos.size, mediaStr, mejorStr, peorStr) {
        listOf(
            MetricaItem("Solves", "${tiempos.size}", esContador = true),
            MetricaItem("Media", mediaStr),
            MetricaItem("Mejor tiempo", mejorStr),
            MetricaItem("Peor tiempo", peorStr),
        )
    }
    val coloresResumen = remember(tema) {
        listOf(tema.retroLima, tema.retroAmarillo, tema.retroMenta, tema.retroCoral)
    }
    val coloresArcoiris = remember(tema) { tema.retroPaletaPromedios }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item(key = "resumen") {
            Column(
                modifier = Modifier.staggeredEntrance(0),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                BrutalPillTag(
                    texto = "RESUMEN",
                    containerColor = tema.retroLima,
                    textColor = tema.retroTintaOscura,
                )
                BrutalCard(radius = 24.dp, containerColor = tema.superficie) {
                    GridPastelBrutalDosColumnas(
                        items = resumenTiles,
                        colores = coloresResumen,
                    )
                }
            }
        }
        item(key = "promedios") {
            Column(
                modifier = Modifier.staggeredEntrance(1),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                BrutalPillTag(
                    texto = "PROMEDIOS ACTUALES",
                    containerColor = tema.retroAmarillo,
                    textColor = tema.retroTintaOscura,
                )
                BrutalCard(radius = 24.dp, containerColor = tema.superficie) {
                    GridPastelBrutalDosColumnas(
                        items = promediosActuales,
                        colores = coloresArcoiris,
                    )
                }
            }
        }
        item(key = "records") {
            Column(
                modifier = Modifier.staggeredEntrance(2),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                BrutalPillTag(
                    texto = "RÉCORDS PERSONALES",
                    containerColor = tema.retroMenta,
                    textColor = tema.retroTintaOscura,
                )
                BrutalCard(radius = 24.dp, containerColor = tema.superficie) {
                    GridPastelBrutalDosColumnas(
                        items = recordsMetricas,
                        colores = coloresArcoiris,
                    )
                }
            }
        }
        item(key = "progreso") {
            Column(
                modifier = Modifier.staggeredEntrance(3),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                BrutalPillTag(
                    texto = "PROGRESO",
                    containerColor = tema.retroCielo,
                    textColor = tema.retroTintaOscura,
                )
                BrutalCard(radius = 24.dp, containerColor = tema.superficie) {
                    GraficoProgresoCanvas(
                        tiempos = tiempos,
                        lineColor = if (tema.esOscuro) tema.retroLima else tema.retroTintaOscura,
                    )
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun GridPastelBrutalDosColumnas(
    items: List<MetricaItem>,
    colores: List<Color>,
) {
    val tema = LocalTemaApp.current
    Column(
        modifier = Modifier.fillMaxWidth().padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items.chunked(2).forEachIndexed { rowIdx, pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                pair.forEachIndexed { colIdx, item ->
                    val globalIdx = rowIdx * 2 + colIdx
                    val tileBg = colores[globalIdx % colores.size]
                    val clickAction = item.onClick
                    val clickable = item.disponible && clickAction != null
                    val interactionSource = remember { MutableInteractionSource() }
                    val (px, py) = rememberBrutalPressOffset(interactionSource, 1.5.dp, 2.5.dp, enabled = clickable)
                    val tileShape = RoundedCornerShape(14.dp)

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 1.5.dp, bottom = 2.5.dp)
                            .drawBehind {
                                val r = 14.dp.toPx()
                                drawRoundRect(
                                    color = tema.sombraBrutal,
                                    topLeft = Offset(1.5.dp.toPx(), 2.5.dp.toPx()),
                                    size = size,
                                    cornerRadius = CornerRadius(r, r),
                                )
                            },
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .offset(x = px, y = py)
                                .clip(tileShape)
                                .background(tileBg)
                                .border(1.6.dp, tema.bordeBrutal, tileShape)
                                .then(
                                    if (clickable) {
                                        Modifier.clickable(
                                            interactionSource = interactionSource,
                                            indication = null,
                                            onClick = clickAction,
                                        )
                                    } else Modifier,
                                )
                                .padding(horizontal = 11.dp, vertical = 11.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = item.titulo,
                                    color = tema.retroTintaOscura,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                if (clickable) {
                                    Icon(
                                        imageVector = AppIcons.ArrowUpRight,
                                        contentDescription = "Ver tiempos",
                                        tint = tema.retroTintaOscura,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                            if (item.esContador) {
                                Text(
                                    text = item.valor,
                                    style = TextStyle(
                                        fontFamily = LocalMonoFont.current,
                                        fontSize = 21.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = tema.retroTintaOscura,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            } else {
                                AutoFitRetroMetricValue(
                                    text = item.valor,
                                    maxFontSize = 28.sp,
                                    color = tema.retroTintaOscura,
                                )
                            }
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun AutoFitRetroMetricValue(
    text: String,
    maxFontSize: TextUnit,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val mono = LocalMonoFont.current
    val textMeasurer = rememberTextMeasurer()

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val availableWidthPx = constraints.maxWidth
        val fittedFontSize = remember(text, maxFontSize, availableWidthPx, mono) {
            if (availableWidthPx <= 0) {
                maxFontSize
            } else {
                val baseStyle = TextStyle(
                    fontFamily = mono,
                    fontSize = maxFontSize,
                    fontWeight = FontWeight.Black,
                    fontFeatureSettings = "tnum",
                )
                val measured = textMeasurer.measure(
                    text = text,
                    style = baseStyle,
                    maxLines = 1,
                    softWrap = false,
                )
                if (measured.size.width <= availableWidthPx) {
                    maxFontSize
                } else {
                    val ratio = availableWidthPx.toFloat() / measured.size.width.toFloat()
                    (maxFontSize.value * ratio * 0.97f).coerceIn(13f, maxFontSize.value).sp
                }
            }
        }

        Text(
            text = text,
            style = TextStyle(
                fontFamily = mono,
                fontSize = fittedFontSize,
                fontWeight = FontWeight.Black,
                fontFeatureSettings = "tnum",
            ),
            color = color,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
        )
    }
}

@Composable
private fun EstadisticasBodyNormal(
    tiempos: List<Tiempo>,
    mejorStr: String,
    peorStr: String,
    mediaStr: String,
    promediosActuales: List<MetricaItem>,
    recordsMetricas: List<MetricaItem>,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val estiloResumen = tema.estilo(BloqueTema.RESUMEN)
    val estiloPromedios = tema.estilo(BloqueTema.PROMEDIOS)
    val estiloRecords = tema.estilo(BloqueTema.RECORDS)
    val estiloProgreso = tema.estilo(BloqueTema.PROGRESO)

    val resumenItems = remember(tiempos, mejorStr, peorStr, mediaStr, tema) {
        listOf(
            MetricaItem("Solves", "${tiempos.size}", esContador = true),
            MetricaItem("Media", mediaStr),
            MetricaItem("Mejor tiempo", mejorStr, valueColor = tema.colorMejor),
            MetricaItem("Peor tiempo", peorStr, valueColor = tema.colorPeligro),
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item(key = "resumen") {
            Column(modifier = Modifier.staggeredEntrance(0), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EncabezadoBloqueEstadistico("Resumen", AppIcons.Grid, estiloResumen)
                BloqueEstadisticoCard(estilo = estiloResumen) { GridNormalDosColumnas(resumenItems) }
            }
        }
        item(key = "promedios") {
            Column(modifier = Modifier.staggeredEntrance(1), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EncabezadoBloqueEstadistico("Promedios actuales", AppIcons.TrendUp, estiloPromedios)
                BloqueEstadisticoCard(estilo = estiloPromedios) { GridNormalDosColumnas(promediosActuales) }
            }
        }
        item(key = "records") {
            Column(modifier = Modifier.staggeredEntrance(2), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EncabezadoBloqueEstadistico("Récords personales", AppIcons.Trophy, estiloRecords)
                BloqueEstadisticoCard(estilo = estiloRecords) { GridNormalDosColumnas(recordsMetricas) }
            }
        }
        item(key = "progreso") {
            Column(modifier = Modifier.staggeredEntrance(3), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EncabezadoBloqueEstadistico("Progreso", AppIcons.LineChart, estiloProgreso)
                BloqueEstadisticoCard(estilo = estiloProgreso) {
                    GraficoProgresoCanvas(
                        tiempos = tiempos,
                        lineColor = estiloProgreso.acento,
                        pointHaloColor = estiloProgreso.superficie,
                    )
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun GridNormalDosColumnas(items: List<MetricaItem>) {
    val tema = LocalTemaApp.current
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        items.chunked(2).forEach { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                pair.forEach { item ->
                    val interactionSource = remember { MutableInteractionSource() }
                    val sinValor = item.valor == "—"
                    val clickMod = if (item.disponible && item.onClick != null) {
                        Modifier
                            .tactilePressScale(0.95f, interactionSource)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = item.onClick,
                            )
                    } else Modifier
                    Row(
                        modifier = Modifier.weight(1f).then(clickMod).padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                item.titulo,
                                color = if (sinValor) tema.textoSecundario.copy(alpha = 0.55f) else tema.textoSecundario,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                            )
                            Text(
                                text = item.valor,
                                style = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum", letterSpacing = (-0.5).sp),
                                color = if (sinValor) tema.textoSecundario.copy(alpha = 0.55f) else item.valueColor ?: tema.texto,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (item.disponible) {
                            Icon(AppIcons.ChevronRight, "Ver detalle", tint = tema.textoTerciario, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun DetalleTiemposPromedioContent(
    titulo: String,
    tiempos: List<Tiempo>,
    mostrarExtremos: Boolean,
    onSelectTiempo: (Tiempo) -> Unit,
    onDismiss: () -> Unit,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    val ordenadosRecientes = remember(tiempos) { tiempos.asReversed() }
    val extremos = remember(tiempos, mostrarExtremos) {
        if (mostrarExtremos) extremosDePromedio(tiempos) else null
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (retro) {
                Text(
                    text = titulo,
                    color = tema.texto,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.5).sp,
                    maxLines = 1,
                )
            } else {
                Text(
                    text = titulo,
                    color = tema.texto,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.4).sp,
                    maxLines = 1,
                )
            }

            if (extremos != null) {
                extremos.mejor?.let { mejor ->
                    ExtremoPromedioBadge(
                        texto = mejor.texto(largo = false),
                        esMejor = true,
                    )
                }
                extremos.peor?.let { peor ->
                    ExtremoPromedioBadge(
                        texto = peor.texto(largo = false),
                        esMejor = false,
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            TextButton(onClick = onDismiss) {
                Text(
                    text = if (retro) "LISTO" else "Listo",
                    color = if (retro) tema.texto else tema.acento,
                    fontFamily = if (retro) LocalMonoFont.current else androidx.compose.ui.text.font.FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            itemsIndexed(ordenadosRecientes, key = { idx, t -> "${t.id}_$idx" }) { _, tiempo ->
                if (retro) {
                    TiempoRowRetroCard(
                        tiempo = tiempo,
                        onOpenDetalle = { onSelectTiempo(tiempo) },
                    )
                } else {
                    TiempoRowNormalCard(
                        tiempo = tiempo,
                        onOpenDetalle = { onSelectTiempo(tiempo) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ExtremoPromedioBadge(
    texto: String,
    esMejor: Boolean,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current

    if (retro) {
        val bg = if (esMejor) tema.retroMenta else tema.retroCoral
        val shape = RoundedCornerShape(9.dp)
        Box(
            modifier = Modifier
                .clip(shape)
                .background(bg)
                .border(1.5.dp, tema.bordeBrutal, shape)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = texto,
                style = TextStyle(
                    fontFamily = LocalMonoFont.current,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    fontFeatureSettings = "tnum",
                ),
                color = tema.retroTintaOscura,
                maxLines = 1,
                softWrap = false,
            )
        }
    } else {
        val accent = if (esMejor) tema.colorMejor else tema.colorPeligro
        val shape = RoundedCornerShape(9.dp)
        Box(
            modifier = Modifier
                .clip(shape)
                .background(accent.copy(alpha = 0.16f))
                .border(1.dp, accent.copy(alpha = 0.42f), shape)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = texto,
                style = TextStyle(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
                color = accent,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 820)
@Composable
private fun EstadisticasRetroPreview() {
    TimeCuberTheme(TemaVisual.RetroClaro) {
        EstadisticasScreen(PreviewSampleData.tiemposDemo, "Standard")
    }
}

@Preview(showBackground = true, heightDp = 820)
@Composable
private fun EstadisticasNormalPreview() {
    TimeCuberTheme(TemaApp.AZUL_NOCHE) {
        EstadisticasScreen(PreviewSampleData.tiemposDemo, "Standard")
    }
}
