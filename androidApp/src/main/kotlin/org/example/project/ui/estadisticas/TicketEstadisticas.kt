package org.example.project.ui.estadisticas

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.R
import org.example.project.domain.formatoUnDecimal
import org.example.project.domain.grafica
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.Tiempo
import org.example.project.platform.textoApp
import org.example.project.theme.FuenteMonoCuvo
import org.example.project.theme.FuenteTicket
import org.example.project.theme.LocalTemaApp
import org.example.project.ui.components.staggeredEntrance
import org.example.project.ui.components.tactilePressScale
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.ticket.TicketBarcodeDecorativo
import org.example.project.ui.ticket.TicketSelloGomaCircular
import org.example.project.ui.ticket.TicketSeparadorCorte
import org.example.project.ui.ticket.crearPathBoletoPerforadoHorizontal
import org.example.project.ui.ticket.fondoTicket
import org.example.project.ui.ticket.reciboDentadoDoble
import org.example.project.ui.ticket.tarjetaBoletoDentado
import org.example.project.ui.ticket.tarjetaBoletoDosPartes
import org.example.project.ui.ticket.tarjetaBoletoPerforado
import org.example.project.ui.ticket.ticketBorde
import org.example.project.ui.ticket.ticketCoral
import org.example.project.ui.ticket.ticketHeroIndigo
import org.example.project.ui.ticket.ticketIndigo
import org.example.project.ui.ticket.ticketOro
import org.example.project.ui.ticket.ticketParAcento
import org.example.project.ui.ticket.ticketSombra
import org.example.project.ui.ticket.ticketTalon
import org.example.project.ui.ticket.ticketTeal
import org.example.project.ui.ticket.ticketTextoContraste
import kotlin.math.max

/**
 * Pantalla de Estadísticas en diseño Ticket (Artefactos físicos distintos, sin parecido a Arcade):
 * - Cabecera con sello de goma circular inclinado (-8°) para la categoría.
 * - Pase de abordar bicolor: mitad superior Índigo Real (Best / Mean) + mitad inferior blanca con código de barras (Solves / Worst).
 * - Separadores con icono de tijeras y línea de corte.
 * - Promedios actuales en rollo continuo de recibo térmico dentado (zebra).
 * - Récords personales en talones coleccionables de dos partes con estrella.
 * - Gráfica en recibo inferior dentado con código de barras.
 */
@Composable
internal fun TicketEstadisticasScreen(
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
            .fondoTicket(tema),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = textoApp(R.string.practica_estadisticas_f66af, "Estadísticas"),
                    fontFamily = FuenteTicket,
                    fontWeight = FontWeight.Bold,
                    fontSize = 34.sp,
                    letterSpacing = 0.4.sp,
                    color = tema.texto,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (nombreSesion.isNotBlank()) {
                    Text(
                        text = nombreSesion,
                        fontFamily = mono,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = tema.textoSecundario,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            TicketSelloGomaCircular(
                texto = categoriaSesion,
                colorTinta = tema.ticketCoral,
                rotacionGrados = -8f,
            )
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
                        .reciboDentadoDoble(
                            fondo = tema.superficie,
                            borde = tema.ticketBorde,
                            sombra = tema.ticketSombra,
                            franjaSuperior = tema.ticketIndigo,
                        )
                        .padding(horizontal = 24.dp, vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = textoApp(R.string.practica_aun_no_hay_estadisticas_dbe13, "Aún no hay estadísticas"),
                        fontFamily = FuenteTicket,
                        fontWeight = FontWeight.Bold,
                        fontSize = 23.sp,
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
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                // Bloque 1: Pase de abordar bicolor (Hero Indigo arriba + Counterfoil con barcode abajo)
                item(key = "overview") {
                    TicketBoardingPassBicolor(
                        solves = tiempos.size.toString(),
                        media = mediaStr,
                        mejor = mejorStr,
                        peor = peorStr,
                        modifier = Modifier
                            .staggeredEntrance(0)
                            .fillMaxWidth(),
                    )
                }

                // Bloque 2: Promedios actuales en rollo continuo de recibo térmico
                item(key = "current") {
                    Column(
                        modifier = Modifier
                            .staggeredEntrance(1)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        TicketSeparadorCorte(
                            titulo = textoApp(R.string.practica_promedios_actuales_ca494, "Promedios actuales"),
                            colorAcento = tema.ticketIndigo,
                        )
                        TicketRolloReciboPromedios(
                            items = promediosActuales,
                            seedColor = 0,
                        )
                    }
                }

                // Bloque 3: Récords personales en talones coleccionables de 2 partes
                item(key = "records") {
                    Column(
                        modifier = Modifier
                            .staggeredEntrance(2)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        TicketSeparadorCorte(
                            titulo = textoApp(R.string.practica_records_personales_43fb1, "Récords personales"),
                            colorAcento = tema.ticketOro,
                        )
                        TicketMiniTicketsGrid(
                            items = recordsMetricas,
                            seedColor = 0,
                            esRecords = true,
                        )
                    }
                }

                // Bloque 4: Progreso en recibo dentado inferior con código de barras
                item(key = "chart") {
                    Column(
                        modifier = Modifier
                            .staggeredEntrance(3)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        TicketSeparadorCorte(
                            titulo = textoApp(R.string.practica_progreso_1fe5f, "Progreso"),
                            colorAcento = tema.ticketCoral,
                        )
                        GraficoProgresoTicket(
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
private fun TicketBoardingPassBicolor(
    solves: String,
    media: String,
    mejor: String,
    peor: String,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val heroBg = tema.ticketHeroIndigo
    val splitRatio = 0.52f

    Column(
        modifier = modifier
            .drawBehind {
                val path = crearPathBoletoPerforadoHorizontal(
                    size = size,
                    radiusPx = 16.dp.toPx(),
                    notchPx = 7.dp.toPx(),
                    notchRatioY = splitRatio,
                )
                translate(left = 1.5.dp.toPx(), top = 3.5.dp.toPx()) {
                    drawPath(path, tema.ticketSombra)
                }
                val splitY = size.height * splitRatio
                clipPath(path) {
                    drawRect(color = heroBg, topLeft = Offset.Zero, size = Size(size.width, splitY))
                    drawRect(color = tema.superficie, topLeft = Offset(0f, splitY), size = Size(size.width, size.height - splitY))
                }
                val nr = 7.dp.toPx()
                val dash = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()), 0f)
                drawLine(
                    color = Color.White.copy(alpha = 0.50f),
                    start = Offset(nr + 3.dp.toPx(), splitY),
                    end = Offset(size.width - nr - 3.dp.toPx(), splitY),
                    strokeWidth = 1.1.dp.toPx(),
                    pathEffect = dash,
                )
                drawPath(path, tema.ticketBorde, style = Stroke(width = 1.2.dp.toPx()))
            }
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        // Mitad superior Índigo Real: BEST y MEAN como cifras protagonistas
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TicketPassSlot(
                etiqueta = textoApp(R.string.practica_mejor_d802d, "Mejor"),
                valor = mejor,
                colorEtiqueta = Color(0xFF93C5FD),
                colorValor = Color(0xFF4ADE80),
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .padding(vertical = 6.dp)
                    .background(Color.White.copy(alpha = 0.22f)),
            )
            TicketPassSlot(
                etiqueta = textoApp(R.string.practica_media_3b563, "Media"),
                valor = media,
                colorEtiqueta = Color(0xFFFDE68A),
                colorValor = Color.White,
                modifier = Modifier.weight(1f),
            )
        }

        // Mitad inferior en papel claro/carbón: SOLVES, WORST y código de barras lateral
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TicketPassSlot(
                etiqueta = textoApp(R.string.practica_solves_a3b22, "Solves"),
                valor = solves,
                colorEtiqueta = tema.ticketOro,
                colorValor = tema.texto,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .padding(vertical = 6.dp)
                    .background(tema.ticketBorde.copy(alpha = 0.35f)),
            )
            TicketPassSlot(
                etiqueta = textoApp(R.string.practica_peor_ea991, "Peor"),
                valor = peor,
                colorEtiqueta = tema.ticketCoral,
                colorValor = tema.ticketCoral,
                modifier = Modifier.weight(1f),
            )
            Canvas(
                modifier = Modifier
                    .width(8.dp)
                    .fillMaxHeight()
                    .padding(vertical = 4.dp),
            ) {
                val x = size.width / 2f
                val dash = PathEffect.dashPathEffect(floatArrayOf(2.5.dp.toPx(), 2.5.dp.toPx()), 0f)
                drawLine(
                    color = tema.ticketBorde.copy(alpha = 0.45f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = dash,
                )
            }
            Box(
                modifier = Modifier
                    .width(24.dp)
                    .fillMaxHeight()
                    .padding(vertical = 6.dp, horizontal = 3.dp),
                contentAlignment = Alignment.Center,
            ) {
                TicketBarcodeDecorativo(
                    color = tema.texto.copy(alpha = 0.65f),
                    vertical = true,
                    modifier = Modifier
                        .width(14.dp)
                        .fillMaxHeight(),
                )
            }
        }
    }
}

@Composable
private fun TicketPassSlot(
    etiqueta: String,
    valor: String,
    colorEtiqueta: Color,
    colorValor: Color,
    modifier: Modifier = Modifier,
) {
    val mono = FuenteMonoCuvo
    Column(
        modifier = modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = etiqueta.uppercase(),
            fontFamily = FuenteTicket,
            fontWeight = FontWeight.Bold,
            fontSize = 13.5.sp,
            letterSpacing = 0.9.sp,
            color = colorEtiqueta,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        BasicText(
            text = valor,
            style = TextStyle(
                fontFamily = mono,
                fontWeight = FontWeight.Black,
                fontSize = 31.sp,
                letterSpacing = (-0.8).sp,
                color = colorValor,
                fontFeatureSettings = "tnum",
            ),
            maxLines = 1,
            softWrap = false,
            autoSize = TextAutoSize.StepBased(
                minFontSize = 16.sp,
                maxFontSize = 31.sp,
            ),
        )
    }
}

@Composable
private fun TicketRolloReciboPromedios(
    items: List<MetricaItem>,
    seedColor: Int,
) {
    val tema = LocalTemaApp.current
    val filas = remember(items) { items.chunked(2) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .reciboDentadoDoble(
                fondo = tema.superficie,
                borde = tema.ticketBorde,
                sombra = tema.ticketSombra,
                dientes = 22,
                altoDiente = 4.5.dp,
                franjaSuperior = tema.ticketIndigo,
                grosorBorde = 1.1.dp,
            )
            .padding(start = 6.dp, end = 6.dp, top = 12.dp, bottom = 10.dp),
    ) {
        filas.forEachIndexed { rowIdx, fila ->
            val rowBg = if (rowIdx % 2 == 1) tema.ticketTalon.copy(alpha = 0.72f) else Color.Transparent
            if (rowIdx > 0) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .padding(horizontal = 6.dp),
                ) {
                    val dash = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 3.dp.toPx()), 0f)
                    drawLine(
                        color = tema.ticketBorde.copy(alpha = 0.30f),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, 0f),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dash,
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .background(rowBg),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ReciboPromedioCelda(
                    item = fila[0],
                    indiceColor = seedColor + rowIdx * 2,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .padding(vertical = 6.dp)
                        .background(tema.ticketBorde.copy(alpha = 0.28f)),
                )
                if (fila.size > 1) {
                    ReciboPromedioCelda(
                        item = fila[1],
                        indiceColor = seedColor + rowIdx * 2 + 1,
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
private fun ReciboPromedioCelda(
    item: MetricaItem,
    indiceColor: Int,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val mono = FuenteMonoCuvo
    val interactuable = item.onClick != null && item.disponible
    val hayValor = item.valor != "—"
    val (acento, _) = tema.ticketParAcento(indiceColor)
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = modifier
            .then(
                if (interactuable) {
                    Modifier
                        .tactilePressScale(0.97f, interactionSource)
                        .clickable(interactionSource = interactionSource, indication = null) {
                            item.onClick.invoke()
                        }
                } else Modifier,
            )
            .padding(horizontal = 9.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(26.dp)
                .background(
                    if (hayValor) acento else tema.ticketBorde.copy(alpha = 0.35f),
                    RoundedCornerShape(2.dp),
                ),
        )
        Text(
            text = item.titulo.uppercase(),
            fontFamily = FuenteTicket,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            letterSpacing = 0.4.sp,
            color = if (hayValor) tema.texto else tema.textoTerciario,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
        Canvas(
            modifier = Modifier
                .weight(1f)
                .height(6.dp),
        ) {
            if (size.width < 6.dp.toPx()) return@Canvas
            val y = size.height / 2f
            val r = 1.1.dp.toPx()
            val step = 5.dp.toPx()
            var x = 1.dp.toPx()
            val dc = if (hayValor) acento.copy(alpha = 0.45f) else tema.textoTerciario.copy(alpha = 0.30f)
            while (x + r <= size.width - 1.dp.toPx()) {
                drawCircle(dc, radius = r, center = Offset(x, y))
                x += step
            }
        }
        BasicText(
            text = item.valor,
            style = TextStyle(
                fontFamily = mono,
                fontWeight = FontWeight.Black,
                fontSize = if (hayValor) 24.sp else 19.sp,
                color = if (hayValor) (item.valueColor ?: tema.texto) else tema.textoTerciario,
                fontFeatureSettings = "tnum",
            ),
            maxLines = 1,
            softWrap = false,
            autoSize = TextAutoSize.StepBased(
                minFontSize = 14.sp,
                maxFontSize = if (hayValor) 24.sp else 19.sp,
            ),
        )
        if (interactuable) {
            Box(
                modifier = Modifier
                    .size(19.dp)
                    .clip(CircleShape)
                    .background(acento.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = AppIcons.ArrowUpRight,
                    contentDescription = textoApp(R.string.practica_ver_detalle_c09c2, "Ver detalle"),
                    tint = acento,
                    modifier = Modifier.size(11.5.dp),
                )
            }
        }
    }
}

@Composable
private fun TicketMiniTicketsGrid(
    items: List<MetricaItem>,
    seedColor: Int,
    esRecords: Boolean,
) {
    val filas = remember(items) { items.chunked(2) }
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        filas.forEachIndexed { rowIdx, fila ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TarjetaBoletoMetrica(
                    item = fila[0],
                    indiceColor = seedColor + rowIdx * 2,
                    esRecords = esRecords,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                if (fila.size > 1) {
                    TarjetaBoletoMetrica(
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
private fun TarjetaBoletoMetrica(
    item: MetricaItem,
    indiceColor: Int,
    esRecords: Boolean,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val mono = FuenteMonoCuvo
    val interactuable = item.onClick != null && item.disponible
    val hayValor = item.valor != "—"
    val (acento, _) = tema.ticketParAcento(indiceColor)
    val colorTalon = if (hayValor) acento else tema.ticketTalon
    val colorTextoTalon = if (hayValor) tema.ticketTextoContraste(acento) else tema.textoTerciario
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = modifier
            .then(
                if (interactuable) {
                    Modifier
                        .tactilePressScale(0.97f, interactionSource)
                        .clickable(interactionSource = interactionSource, indication = null) {
                            item.onClick.invoke()
                        }
                } else Modifier,
            )
            .tarjetaBoletoDosPartes(
                colorTalon = colorTalon,
                colorCuerpo = tema.superficie,
                colorBorde = if (hayValor) tema.ticketBorde else tema.ticketBorde.copy(alpha = 0.55f),
                colorSombra = tema.ticketSombra,
                ratioTalon = 0.36f,
                radio = 11.dp,
                muesca = 4.5.dp,
                grosorBorde = 1.1.dp,
                offsetSombraX = 1.dp,
                offsetSombraY = 2.5.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.36f)
                .fillMaxHeight()
                .padding(horizontal = 4.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            BasicText(
                text = item.titulo.uppercase(),
                style = TextStyle(
                    fontFamily = FuenteTicket,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp,
                    letterSpacing = 0.4.sp,
                    color = colorTextoTalon,
                    textAlign = TextAlign.Center,
                ),
                maxLines = 1,
                softWrap = false,
                autoSize = TextAutoSize.StepBased(
                    minFontSize = 9.5.sp,
                    maxFontSize = 15.5.sp,
                ),
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(horizontal = 8.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(
                text = item.valor,
                style = TextStyle(
                    fontFamily = mono,
                    fontWeight = FontWeight.Black,
                    fontSize = if (hayValor) 25.5.sp else 20.sp,
                    color = if (hayValor) (item.valueColor ?: tema.texto) else tema.textoTerciario,
                    textAlign = TextAlign.Center,
                    fontFeatureSettings = "tnum",
                ),
                maxLines = 1,
                softWrap = false,
                autoSize = TextAutoSize.StepBased(
                    minFontSize = 14.5.sp,
                    maxFontSize = if (hayValor) 25.5.sp else 20.sp,
                ),
            )

            if (interactuable) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(19.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(acento.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = AppIcons.ArrowUpRight,
                        contentDescription = textoApp(R.string.practica_ver_detalle_c09c2, "Ver detalle"),
                        tint = acento,
                        modifier = Modifier.size(11.5.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun GraficoProgresoTicket(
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
                .tarjetaBoletoDentado(
                    fondo = tema.superficie,
                    borde = tema.ticketBorde,
                    sombra = tema.ticketSombra,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = textoApp(R.string.practica_sin_tiempos_validos_para_mostrar_92e01, "Sin tiempos válidos para mostrar"),
                fontFamily = FuenteTicket,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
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
            .tarjetaBoletoDentado(
                fondo = tema.superficie,
                borde = tema.ticketBorde,
                sombra = tema.ticketSombra,
                radio = 14.dp,
                dientes = 20,
                altoDiente = 5.dp,
                muescaLateral = 6.5.dp,
                ratioCorteY = 0.81f,
            )
            .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp),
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
                val gridColor = tema.ticketBorde.copy(alpha = 0.25f)
                val dashGrid = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()), 0f)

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
                        color = tema.ticketOro.copy(alpha = 0.85f),
                        start = Offset(0f, avgY),
                        end = Offset(w, avgY),
                        strokeWidth = 1.4.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f),
                    )
                }

                val coords = puntos.map { pt ->
                    val x = if (puntos.size == 1) w / 2f else ((pt.indice - minIdx).toFloat() / (maxIdx - minIdx)) * w
                    val y = (h - ((pt.value - yBottom) / yRange) * h).toFloat().coerceIn(0f, h)
                    Offset(x, y) to pt.value
                }

                val path = Path().apply {
                    coords.forEachIndexed { i, (pos, _) ->
                        if (i == 0) moveTo(pos.x, pos.y) else lineTo(pos.x, pos.y)
                    }
                }

                clipRect(right = w * animProgress.value) {
                    drawPath(
                        path = path,
                        color = tema.ticketIndigo,
                        style = Stroke(
                            width = 2.5.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        ),
                    )
                }

                val showDots = coords.size <= 35 && animProgress.value > 0.7f
                if (showDots) {
                    coords.forEachIndexed { idx, (pos, v) ->
                        val isBest = v == mejorVal
                        val isLast = idx == coords.lastIndex
                        val dotColor = when {
                            isBest -> tema.ticketTeal
                            isLast -> tema.ticketCoral
                            else -> tema.ticketIndigo
                        }
                        val radius = if (isBest || isLast) 4.2.dp.toPx() else 2.8.dp.toPx()
                        drawCircle(tema.superficie, radius = radius + 1.5.dp.toPx(), center = pos)
                        drawCircle(dotColor, radius = radius, center = pos)
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            TicketBarcodeDecorativo(
                color = tema.texto.copy(alpha = 0.65f),
                modifier = Modifier
                    .fillMaxWidth(0.72f)
                    .height(18.dp),
            )
        }
    }
}
