package org.example.project.ui.estadisticas

import org.example.project.R
import org.example.project.platform.textoApp

import android.widget.Toast

import org.example.project.ui.plumon.marcoPlumon
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width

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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.example.project.domain.ResultadoPB
import org.example.project.domain.ResultadoPromedio
import org.example.project.domain.avg
import org.example.project.domain.desviacion
import org.example.project.domain.extremosDePromedio
import org.example.project.domain.exportacion.exportarTextoPromedio
import org.example.project.domain.formatoPromedio
import org.example.project.domain.mediaTotal
import org.example.project.domain.mejorTiempo
import org.example.project.domain.mo3
import org.example.project.domain.pbAvg
import org.example.project.domain.pbMo3
import org.example.project.domain.peorTiempo
import org.example.project.model.FuenteTimerAjuste
import org.example.project.model.Tiempo
import org.example.project.theme.BloqueTema
import org.example.project.theme.EstiloBloqueTema
import org.example.project.theme.LocalModoRetro
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.familiaTitulos
import org.example.project.theme.pesoTituloPantalla
import org.example.project.theme.tamanoTituloPantalla
import org.example.project.ui.plumon.circuloPlumon
import org.example.project.ui.plumon.trazoPlumon
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import org.example.project.theme.TemaVisual
import org.example.project.ui.compartir.compartirImagenPromedio
import org.example.project.ui.compartir.compartirTextoPromedio
import org.example.project.ui.components.EncabezadoClasico
import org.example.project.ui.components.AdaptiveEmptyState
import org.example.project.ui.components.BloqueEstadisticoCard
import org.example.project.ui.components.BrutalCard
import org.example.project.ui.components.BrutalPillTag
import org.example.project.ui.components.EncabezadoBloqueEstadistico
import org.example.project.ui.components.EtiquetaHorizonte
import org.example.project.ui.components.PreviewSampleData
import org.example.project.ui.components.TimeCuberTheme
import org.example.project.ui.components.rememberBrutalPressOffset
import org.example.project.ui.components.staggeredEntrance
import org.example.project.ui.components.tactilePressScale
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.tiempos.TiempoDetalleSheet
import org.example.project.ui.tiempos.TiempoRowNormalCard
import org.example.project.ui.tiempos.TiempoRowRetroCard
import org.example.project.ui.tiempos.TiempoRowTicketCard
import org.example.project.ui.tiempos.TiempoRowPlanoCard
import org.example.project.theme.FuentePlano
import org.example.project.ui.ticket.TicketEtiquetaBoleto
import org.example.project.ui.ticket.ticketCoral
import org.example.project.ui.ticket.ticketTeal
import org.example.project.ui.ticket.ticketTextoContraste
import org.example.project.theme.FuenteTicket

private data class DetallePromedioState(
    val titulo: String,
    val tiempos: List<Tiempo>,
    val resultado: ResultadoPromedio,
    val cantidadAo: Int?,
    val mostrarExtremos: Boolean,
    val esRecord: Boolean = false,
)

internal data class MetricaItem(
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
    fuenteTimer: FuenteTimerAjuste = FuenteTimerAjuste.PREDETERMINADO,
    dockContentPadding: Dp = 0.dp,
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
            add(MetricaItem(textoApp(R.string.practica_ultimo_476ee, "Último"), tiempos.lastOrNull()?.texto(largo = false) ?: "—"))
            add(
                MetricaItem(
                    titulo = "Mo3",
                    valor = formatoPromedio(mo3(tiempos)),
                    disponible = tiempos.size >= 3,
                    onClick = {
                        detalleHoja = DetallePromedioState(
                            titulo = "Mo3",
                            tiempos = tiempos.takeLast(3),
                            resultado = mo3(tiempos),
                            cantidadAo = null,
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
                                resultado = avg(tiempos, n),
                                cantidadAo = n,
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
                                resultado = pb.resultado,
                                cantidadAo = if (esAo) pb.tiempos.size else null,
                                mostrarExtremos = esAo,
                                esRecord = true,
                            )
                        },
                    ),
                )
            }
            add(MetricaItem(textoApp(R.string.practica_desviacion_b04ff, "Desviación"), desviacionStr))
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize(),
    ) {
        if (tema.esTerminal) {
            TerminalEstadisticasScreen(
                tiempos = tiempos,
                nombreSesion = nombreSesion,
                categoriaSesion = categoriaSesion,
                mejorStr = mejorStr,
                peorStr = peorStr,
                mediaStr = mediaStr,
                promediosActuales = promediosActuales,
                recordsMetricas = recordsMetricas,
                modifier = Modifier.weight(1f),
                dockContentPadding = dockContentPadding,
            )
        } else if (tema.esDiario) {
            DiarioEstadisticasScreen(
                tiempos = tiempos,
                nombreSesion = nombreSesion,
                categoriaSesion = categoriaSesion,
                mejorStr = mejorStr,
                peorStr = peorStr,
                mediaStr = mediaStr,
                promediosActuales = promediosActuales,
                recordsMetricas = recordsMetricas,
                modifier = Modifier.weight(1f),
                dockContentPadding = dockContentPadding,
            )
        } else if (tema.esArcade) {
            ArcadeEstadisticasScreen(
                tiempos = tiempos,
                nombreSesion = nombreSesion,
                categoriaSesion = categoriaSesion,
                mejorStr = mejorStr,
                peorStr = peorStr,
                mediaStr = mediaStr,
                promediosActuales = promediosActuales,
                recordsMetricas = recordsMetricas,
                modifier = Modifier.weight(1f),
                dockContentPadding = dockContentPadding,
            )
        } else if (tema.esTicket) {
            TicketEstadisticasScreen(
                tiempos = tiempos,
                nombreSesion = nombreSesion,
                categoriaSesion = categoriaSesion,
                mejorStr = mejorStr,
                peorStr = peorStr,
                mediaStr = mediaStr,
                promediosActuales = promediosActuales,
                recordsMetricas = recordsMetricas,
                modifier = Modifier.weight(1f),
                dockContentPadding = dockContentPadding,
            )
        } else if (tema.esPlano) {
            PlanoEstadisticasScreen(
                tiempos = tiempos,
                nombreSesion = nombreSesion,
                categoriaSesion = categoriaSesion,
                mejorStr = mejorStr,
                peorStr = peorStr,
                mediaStr = mediaStr,
                promediosActuales = promediosActuales,
                recordsMetricas = recordsMetricas,
                modifier = Modifier.weight(1f),
                dockContentPadding = dockContentPadding,
            )
        } else {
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
                    text = textoApp(R.string.practica_estadisticas_f66af, "Estadísticas"),
                    color = tema.texto,
                    fontSize = tema.tamanoTituloPantalla,
                    fontWeight = tema.pesoTituloPantalla,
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
        } else if (tema.esPlumon) {
            Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.padding(end = 5.dp).size(5.dp, 25.dp).trazoPlumon(tema.acento, 2.7.dp, vertical = true))
                Text(textoApp(R.string.practica_estadisticas_f66af, "Estadísticas"), modifier = Modifier.weight(1f), color = tema.texto,
                    fontFamily = tema.familiaTitulos, fontSize = tema.tamanoTituloPantalla, fontWeight = tema.pesoTituloPantalla, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(categoriaSesion, color = tema.texto, fontFamily = tema.familiaTitulos, fontSize = 15.sp, fontWeight = tema.pesoTituloPantalla)
                    Box(Modifier.size(24.dp, 4.dp).trazoPlumon(tema.acento))
                }
            }
        } else if (tema.esHorizonte) {
            Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text(textoApp(R.string.practica_estadisticas_f66af, "Estadísticas"),
                    modifier = Modifier.weight(1f), color = tema.texto, fontSize = tema.tamanoTituloPantalla,
                    fontWeight = tema.pesoTituloPantalla, fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(categoriaSesion, color = tema.estilo(BloqueTema.RECORDS).acento, fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.background(tema.superficie, RoundedCornerShape(8.dp))
                        .border(1.dp, tema.estilo(BloqueTema.RECORDS).acento.copy(alpha = .5f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp))
            }
        } else {
            EncabezadoClasico(textoApp(R.string.practica_estadisticas_f66af, "Estadísticas"))
        }

        if (tiempos.isEmpty()) {
            AdaptiveEmptyState(
                icon = AppIcons.LineChart,
                titulo = textoApp(R.string.practica_aun_no_hay_estadisticas_dbe13, "Aún no hay estadísticas"),
                descripcion = textoApp(R.string.practica_registra_tu_primer_tiempo_en_el_cronometro_para_ve_d725d, "Registra tu primer tiempo en el cronómetro para ver tu progreso."),
                modifier = Modifier.weight(1f).padding(bottom = dockContentPadding),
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
                dockContentPadding = dockContentPadding,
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
                dockContentPadding = dockContentPadding,
            )
        }
        }
    }

    val hoja = detalleHoja
    if (hoja != null) {
        ModalBottomSheet(
            onDismissRequest = { detalleHoja = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false),
            containerColor = if (retro || tema.esArcade || tema.esTicket || tema.esPlano) tema.fondo else tema.superficie,
            contentColor = tema.texto,
            shape = RoundedCornerShape(
                topStart = when {
                    tema.esTerminal || tema.esArcade -> 0.dp
                    tema.esPlano -> 8.dp
                    tema.esDiario -> 12.dp
                    tema.esTicket -> 16.dp
                    else -> 26.dp
                },
                topEnd = when {
                    tema.esTerminal || tema.esArcade -> 0.dp
                    tema.esPlano -> 8.dp
                    tema.esDiario -> 12.dp
                    tema.esTicket -> 16.dp
                    else -> 26.dp
                },
            ),
            dragHandle = {
                if (tema.esArcade) {
                    Box(
                        Modifier.fillMaxWidth().background(tema.superficie).padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(Modifier.size(40.dp, 4.dp).background(tema.acento))
                    }
                } else {
                    BottomSheetDefaults.DragHandle(
                        color = if (retro) tema.bordeBrutal.copy(alpha = 0.45f) else tema.textoSecundario.copy(alpha = 0.35f),
                    )
                }
            },
        ) {
            DetalleTiemposPromedioContent(
                titulo = hoja.titulo,
                tiempos = hoja.tiempos,
                resultado = hoja.resultado,
                cantidadAo = hoja.cantidadAo,
                mostrarExtremos = hoja.mostrarExtremos,
                esRecord = hoja.esRecord,
                fuenteTimer = fuenteTimer,
                categoria = categoriaSesion,
                onSelectTiempo = { tiempo -> tiempoDetalleSoloLectura = tiempo },
                onDismiss = { detalleHoja = null },
            )
        }
    }

    val tiempoSoloLectura = tiempoDetalleSoloLectura
    if (tiempoSoloLectura != null) {
        TiempoDetalleSheet(
            tiempo = tiempoSoloLectura,
            fuenteTimer = fuenteTimer,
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
    dockContentPadding: Dp,
) {
    val tema = LocalTemaApp.current
    val resumenTiles = remember(tiempos.size, mediaStr, mejorStr, peorStr) {
        listOf(
            MetricaItem(textoApp(R.string.practica_solves_a3b22, "Solves"), "${tiempos.size}", esContador = true, valueColor = if (tema.esHorizonte) tema.estilo(BloqueTema.RECORDS).acento else null),
            MetricaItem(textoApp(R.string.practica_media_3b563, "Media"), mediaStr, valueColor = if (tema.esHorizonte) tema.acento else null),
            MetricaItem(textoApp(R.string.practica_mejor_tiempo_fc67c, "Mejor tiempo"), mejorStr),
            MetricaItem(textoApp(R.string.practica_peor_tiempo_42d3a, "Peor tiempo"), peorStr),
        )
    }
    val coloresResumen = remember(tema) {
        listOf(tema.retroLima, tema.retroAmarillo, tema.retroMenta, tema.retroCoral)
    }
    val coloresArcoiris = remember(tema) { tema.retroPaletaPromedios }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp + dockContentPadding),
        verticalArrangement = Arrangement.spacedBy(if (tema.esHorizonte) 16.dp else 20.dp),
    ) {
        item(key = "resumen") {
            Column(
                modifier = Modifier.staggeredEntrance(0),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                BrutalPillTag(
                    texto = textoApp(R.string.practica_resumen_31640, "RESUMEN"),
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
                    texto = textoApp(R.string.practica_promedios_actuales_ca494, "PROMEDIOS ACTUALES"),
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
                    texto = textoApp(R.string.practica_records_personales_43fb1, "RÉCORDS PERSONALES"),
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
                    texto = textoApp(R.string.practica_progreso_1fe5f, "PROGRESO"),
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
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        items.chunked(2).forEachIndexed { rowIdx, pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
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
                                .padding(horizontal = 11.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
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
                                        contentDescription = textoApp(R.string.practica_ver_tiempos_8fa21, "Ver tiempos"),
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
    dockContentPadding: Dp,
) {
    val tema = LocalTemaApp.current
    val estiloResumen = tema.estilo(BloqueTema.RESUMEN)
    val estiloPromedios = tema.estilo(BloqueTema.PROMEDIOS)
    val estiloRecords = tema.estilo(BloqueTema.RECORDS)
    val estiloProgreso = tema.estilo(BloqueTema.PROGRESO)

    val resumenItems = remember(tiempos, mejorStr, peorStr, mediaStr, tema) {
        listOf(
            MetricaItem(textoApp(R.string.practica_solves_a3b22, "Solves"), "${tiempos.size}", esContador = true, valueColor = if (tema.esHorizonte) tema.estilo(BloqueTema.RECORDS).acento else null),
            MetricaItem(textoApp(R.string.practica_media_3b563, "Media"), mediaStr, valueColor = if (tema.esHorizonte) tema.acento else null),
            MetricaItem(textoApp(R.string.practica_mejor_tiempo_fc67c, "Mejor tiempo"), mejorStr, valueColor = tema.colorMejor),
            MetricaItem(textoApp(R.string.practica_peor_tiempo_42d3a, "Peor tiempo"), peorStr, valueColor = tema.colorPeligro),
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp + dockContentPadding),
        verticalArrangement = Arrangement.spacedBy(if (tema.esHorizonte) 16.dp else 20.dp),
    ) {
        item(key = "resumen") {
            Column(modifier = Modifier.staggeredEntrance(0), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EncabezadoHorizonteEstadistico(textoApp(R.string.practica_resumen_8332f, "Resumen"), AppIcons.Grid, estiloResumen)
                TarjetaHorizonteEstadistica(estilo = estiloResumen) { GridNormalDosColumnas(if (tema.esHorizonte || tema.esPlumon) listOf(resumenItems[1], resumenItems[2], resumenItems[0], resumenItems[3]) else resumenItems) }
            }
        }
        item(key = "promedios") {
            Column(modifier = Modifier.staggeredEntrance(1), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EncabezadoHorizonteEstadistico(textoApp(R.string.practica_promedios_actuales_6f245, "Promedios actuales"), AppIcons.TrendUp, estiloPromedios)
                TarjetaHorizonteEstadistica(estilo = estiloPromedios) { GridNormalDosColumnas(promediosActuales, tema.tonoEstadisticaHorizonte(estiloPromedios)) }
            }
        }
        item(key = "records") {
            Column(modifier = Modifier.staggeredEntrance(2), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EncabezadoHorizonteEstadistico(textoApp(R.string.practica_records_personales_647a5, "Récords personales"), AppIcons.Trophy, estiloRecords)
                TarjetaHorizonteEstadistica(estilo = estiloRecords) { GridNormalDosColumnas(recordsMetricas, tema.tonoEstadisticaHorizonte(estiloRecords)) }
            }
        }
        item(key = "progreso") {
            Column(modifier = Modifier.staggeredEntrance(3), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EncabezadoHorizonteEstadistico(textoApp(R.string.practica_progreso_d3b57, "Progreso"), AppIcons.LineChart, estiloProgreso)
                TarjetaHorizonteEstadistica(estilo = estiloProgreso) {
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
private fun TarjetaHorizonteEstadistica(
    estilo: org.example.project.theme.EstiloBloqueTema,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    val tema = LocalTemaApp.current
    if (tema.esPlumon) {
        Column(Modifier.fillMaxWidth().marcoPlumon(tema.texto, 3.1.dp, 16.dp).padding(vertical = 3.dp), content = content)
        return
    }
    if (!tema.esHorizonte) {
        BloqueEstadisticoCard(estilo = estilo, radius = 26.dp, content = content)
        return
    }
    val shape = RoundedCornerShape(10.dp)
    val tono = tema.tonoEstadisticaHorizonte(estilo)
    Column(
        Modifier.fillMaxWidth().clip(shape).background(tema.superficie)
            .border(1.dp, tema.linea, shape)
            .drawWithContent {
                drawContent()
                drawRect(tono.copy(alpha = .65f), size = Size(size.width, 2.dp.toPx()))
            },
        content = content,
    )
}

@Composable
private fun EncabezadoHorizonteEstadistico(
    titulo: String,
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    estilo: org.example.project.theme.EstiloBloqueTema,
) {
    val tema = LocalTemaApp.current
    if (tema.esPlumon) {
        Text(titulo, color = tema.texto, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        return
    }
    if (!tema.esHorizonte) {
        EncabezadoBloqueEstadistico(titulo, icono, estilo)
        return
    }
    EtiquetaHorizonte(titulo, tema.tonoEstadisticaHorizonte(estilo))
}

private fun TemaVisual.tonoEstadisticaHorizonte(bloque: EstiloBloqueTema): Color = when (bloque) {
    estilo(BloqueTema.PROMEDIOS) -> estilo(BloqueTema.RECORDS).acento
    estilo(BloqueTema.RECORDS) -> if (esOscuro) Color(0xFFFFC75F) else Color(0xFF9B5918)
    else -> bloque.acento
}

@Composable
private fun GridNormalDosColumnas(items: List<MetricaItem>, acentoDetalle: Color? = null) {
    val tema = LocalTemaApp.current
    val columnas = if (LocalConfiguration.current.fontScale >= 1.45f) 1 else 2
    if (tema.esHorizonte || tema.esPlumon) {
        Column(modifier = Modifier.fillMaxWidth()) {
            items.chunked(columnas).forEachIndexed { rowIndex, pair ->
                if (rowIndex > 0) {
                    val divisor = if (tema.esPlumon) {
                        Modifier.fillMaxWidth().padding(horizontal = 14.dp).height(5.dp).trazoPlumon(tema.linea, 1.55.dp)
                    } else Modifier.fillMaxWidth().height(1.dp).background(tema.linea.copy(alpha = .4f))
                    Box(divisor)
                }
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                    pair.forEachIndexed { index, item ->
                        if (index > 0 && (!tema.esPlumon || pair.any { it.onClick != null })) {
                            val divisor = if (tema.esPlumon) {
                                Modifier.width(4.dp).fillMaxHeight().padding(vertical = 8.dp).trazoPlumon(tema.linea, 1.1.dp, vertical = true)
                            } else Modifier.width(1.dp).fillMaxHeight().background(tema.linea.copy(alpha = .4f))
                            Box(divisor)
                        }
                        Column(
                            Modifier.weight(1f).then(if (item.disponible && item.onClick != null) Modifier.clickable { item.onClick.invoke() } else Modifier)
                                .padding(horizontal = 15.dp, vertical = if (tema.esHorizonte) 10.dp else 11.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(item.titulo, Modifier.weight(1f), color = tema.textoSecundario, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                if (item.disponible && item.onClick != null) {
                                    Icon(AppIcons.ChevronRight, null,
                                        tint = if (tema.esPlumon) tema.acento else acentoDetalle ?: tema.acento,
                                        modifier = Modifier.size(16.dp))
                                }
                            }
                            val mejor = tema.esPlumon && item.titulo == textoApp(R.string.practica_mejor_tiempo_fc67c, "Mejor tiempo") && item.valor != "—"
                            val peor = tema.esPlumon && item.titulo == textoApp(R.string.practica_peor_tiempo_42d3a, "Peor tiempo") && item.valor != "—"
                            val media = tema.esPlumon && item.titulo == textoApp(R.string.practica_media_3b563, "Media") && item.valor != "—"
                            Text(item.valor,
                                modifier = Modifier.then(if (mejor) Modifier.circuloPlumon(tema.colorMejor, 2.3.dp) else Modifier).drawBehind {
                                    if (peor || media) drawLine(
                                        if (peor) tema.colorPeligro else if (tema.esOscuro) Color(0xFF60A5FA) else Color(0xFF1761D9),
                                        Offset(0f, size.height - 1.dp.toPx()),
                                        Offset(size.width.coerceAtMost(70.dp.toPx()), size.height - 1.dp.toPx()),
                                        strokeWidth = 2.dp.toPx(),
                                    )
                                }.then(if (mejor) Modifier.padding(horizontal = 8.dp, vertical = 3.dp) else Modifier),
                                color = when {
                                    item.valor == "—" -> tema.textoSecundario.copy(alpha = .55f)
                                    item.valor == "DNF" -> tema.colorPeligro
                                    else -> item.valueColor ?: tema.texto
                                }, fontFamily = tema.familiaTitulos,
                                fontSize = if (tema.esPlumon) 30.sp else 28.sp, fontWeight = if (tema.esPlumon) FontWeight.ExtraBold else FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    if (columnas == 2 && pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        return
    }
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        items.chunked(columnas).forEach { pair ->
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
                                style = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum", letterSpacing = (-0.5).sp),
                                color = if (sinValor) tema.textoSecundario.copy(alpha = 0.55f) else item.valueColor ?: tema.texto,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (item.disponible) {
                            Icon(AppIcons.ChevronRight, textoApp(R.string.practica_ver_detalle_c09c2, "Ver detalle"), tint = tema.textoTerciario, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                if (columnas == 2 && pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun DetalleTiemposPromedioContent(
    titulo: String,
    tiempos: List<Tiempo>,
    resultado: ResultadoPromedio,
    cantidadAo: Int?,
    mostrarExtremos: Boolean,
    esRecord: Boolean,
    categoria: String,
    fuenteTimer: FuenteTimerAjuste,
    onSelectTiempo: (Tiempo) -> Unit,
    onDismiss: () -> Unit,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    val ordenadosRecientes = remember(tiempos) { tiempos.asReversed() }
    val extremos = remember(tiempos, mostrarExtremos) {
        if (mostrarExtremos) extremosDePromedio(tiempos) else null
    }
    val contexto = LocalContext.current
    val scope = rememberCoroutineScope()
    var compartiendo by remember(titulo, tiempos) { mutableStateOf(false) }
    val compartirImagen = cantidadAo == null || cantidadAo == 5
    val cantidadTexto = cantidadAo?.takeIf { it in listOf(12, 25, 50, 100) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (compartirImagen || cantidadTexto != null) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(
                    enabled = !compartiendo,
                    onClick = {
                        if (!compartiendo) {
                            compartiendo = true
                            scope.launch {
                                try {
                                    if (compartirImagen) {
                                        compartirImagenPromedio(
                                            contexto, titulo, formatoPromedio(resultado), categoria,
                                            tiempos, esRecord, mostrarExtremos, tema, fuenteTimer,
                                        )
                                    } else if (cantidadTexto != null) {
                                        compartirTextoPromedio(contexto, exportarTextoPromedio(cantidadTexto, tiempos, resultado))
                                    }
                                } catch (cancelada: CancellationException) {
                                    throw cancelada
                                } catch (_: Exception) {
                                    Toast.makeText(contexto, textoApp(R.string.practica_no_se_pudo_compartir_el_promedio_intentalo_de_nuev_3a428, "No se pudo compartir el promedio. Inténtalo de nuevo."), Toast.LENGTH_LONG).show()
                                } finally {
                                    compartiendo = false
                                }
                            }
                        }
                    },
                ) {
                    Text(textoApp(R.string.practica_compartir_promedio_7b332, "Compartir promedio"), color = if (retro) tema.texto else tema.acento, fontWeight = FontWeight.Bold)
                }
            }
        }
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
            } else if (tema.esTerminal) {
                Text(
                    text = titulo.uppercase(),
                    color = tema.acento,
                    fontFamily = LocalMonoFont.current,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
            } else if (tema.esTicket) {
                Text(
                    text = titulo.uppercase(),
                    color = tema.texto,
                    fontFamily = FuenteTicket,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    maxLines = 1,
                )
            } else if (tema.esPlano) {
                Text(
                    text = titulo.uppercase(),
                    color = tema.texto,
                    fontFamily = FuentePlano,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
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
                    text = if (retro) textoApp(R.string.practica_listo_8ddd8, "Listo").uppercase() else textoApp(R.string.practica_listo_8ddd8, "Listo"),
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
                } else if (tema.esTicket) {
                    TiempoRowTicketCard(
                        tiempo = tiempo,
                        onOpenDetalle = { onSelectTiempo(tiempo) },
                    )
                } else if (tema.esPlano) {
                    TiempoRowPlanoCard(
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
    } else if (tema.esTicket) {
        val bg = if (esMejor) tema.ticketTeal else tema.ticketCoral
        TicketEtiquetaBoleto(
            texto = texto,
            colorFondo = bg,
            colorTexto = tema.ticketTextoContraste(bg),
        )
    } else {
        val accent = if (esMejor) tema.colorMejor else tema.colorPeligro
        val shape = RoundedCornerShape(if (tema.esTerminal) 0.dp else 9.dp)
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
                    fontFamily = if (tema.esTerminal) LocalMonoFont.current else androidx.compose.ui.text.font.FontFamily.Default,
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
