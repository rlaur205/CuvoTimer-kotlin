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
import androidx.compose.foundation.layout.heightIn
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
import org.example.project.theme.FuentePlano
import org.example.project.theme.LocalTemaApp
import org.example.project.ui.components.staggeredEntrance
import org.example.project.ui.components.tactilePressScale
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.plano.CotaSeccionPlano
import org.example.project.ui.plano.PlanoSelloCategoria
import org.example.project.ui.plano.fondoPlano
import org.example.project.ui.plano.marcoCrucePlano
import org.example.project.ui.plano.placaChaflanPlano
import org.example.project.ui.plano.planoAmarillo
import org.example.project.ui.plano.planoBorde
import org.example.project.ui.plano.planoBordeSuave
import org.example.project.ui.plano.planoCapaColor
import org.example.project.ui.plano.planoCapaFondo
import org.example.project.ui.plano.planoCian
import org.example.project.ui.plano.planoCoral
import org.example.project.ui.plano.planoEsmeralda
import org.example.project.ui.plano.planoSuperficieProfunda
import kotlin.math.max

/**
 * Pantalla de Estadísticas en diseño Plano (Cianotipo / Papel Milimetrado CAD):
 * - Cabecera con sello octagonal doble de categoría.
 * - Matriz 2×2 con retícula prolongada y cruz central de registro (Mejor / Media / Solves / Peor).
 * - Promedios actuales en tabla técnica de cotas de 2 columnas con barras CAD.
 * - Récords personales en placas chaflanadas 45° (borde sólido si disponible, línea proyectada si no).
 * - Gráfica de progreso en lienzo milimetrado CAD con líneas guía punteadas y nodos rombo.
 */
@Composable
internal fun PlanoEstadisticasScreen(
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
            .fondoPlano(tema),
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
                    fontFamily = FuentePlano,
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp,
                    color = tema.texto,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (nombreSesion.isNotBlank()) {
                    Text(
                        text = nombreSesion,
                        fontFamily = mono,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.5.sp,
                        color = tema.textoSecundario,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            PlanoSelloCategoria(
                texto = categoriaSesion,
                colorAcento = tema.planoCian,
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
                        .marcoCrucePlano(
                            fondo = tema.superficie,
                            borde = tema.planoBorde,
                            colorEscuadra = tema.planoCian,
                            overshoot = 6.dp,
                            largoEscuadra = 12.dp,
                        )
                        .padding(horizontal = 24.dp, vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = textoApp(R.string.practica_aun_no_hay_estadisticas_dbe13, "Aún no hay estadísticas"),
                        fontFamily = FuentePlano,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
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
                    top = 6.dp,
                    bottom = 16.dp + dockContentPadding,
                ),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                // Bloque 1: Matriz de cuadrantes CAD 2×2
                item(key = "overview") {
                    PlanoResumenCuadrantes(
                        mejor = mejorStr,
                        media = mediaStr,
                        solves = tiempos.size.toString(),
                        peor = peorStr,
                        modifier = Modifier
                            .staggeredEntrance(0)
                            .fillMaxWidth(),
                    )
                }

                // Bloque 2: Promedios actuales en tabla de cotas 2 columnas
                item(key = "current") {
                    Column(
                        modifier = Modifier
                            .staggeredEntrance(1)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CotaSeccionPlano(
                            titulo = textoApp(R.string.practica_promedios_actuales_ca494, "Promedios actuales"),
                            colorAcento = tema.planoCian,
                        )
                        PlanoTablaPromedios(
                            items = promediosActuales,
                        )
                    }
                }

                // Bloque 3: Récords personales en placas chaflanadas
                item(key = "records") {
                    Column(
                        modifier = Modifier
                            .staggeredEntrance(2)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CotaSeccionPlano(
                            titulo = textoApp(R.string.practica_records_personales_43fb1, "Récords personales"),
                            colorAcento = tema.planoAmarillo,
                        )
                        PlanoGridRecords(
                            items = recordsMetricas,
                        )
                    }
                }

                // Bloque 4: Progreso en lienzo milimetrado CAD
                item(key = "chart") {
                    Column(
                        modifier = Modifier
                            .staggeredEntrance(3)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CotaSeccionPlano(
                            titulo = textoApp(R.string.practica_progreso_1fe5f, "Progreso"),
                            colorAcento = tema.planoEsmeralda,
                        )
                        GraficoProgresoPlano(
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
private fun PlanoResumenCuadrantes(
    mejor: String,
    media: String,
    solves: String,
    peor: String,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    Column(
        modifier = modifier
            .marcoCrucePlano(
                fondo = tema.superficie,
                borde = tema.planoBorde,
                colorEscuadra = tema.planoCian,
                overshoot = 8.dp,
                largoEscuadra = 17.dp,
                grosorBorde = 1.5.dp,
            )
            .drawBehind {
                // Cruz central divisoria y doble círculo de mira en el centro exacto
                val cx = size.width / 2f
                val cy = size.height / 2f
                drawLine(tema.planoBordeSuave, Offset(cx, 0f), Offset(cx, size.height), strokeWidth = 1.3.dp.toPx())
                drawLine(tema.planoBordeSuave, Offset(0f, cy), Offset(size.width, cy), strokeWidth = 1.3.dp.toPx())
                val r = 5.5.dp.toPx()
                drawCircle(tema.superficie, radius = r, center = Offset(cx, cy))
                drawCircle(tema.planoCian, radius = r, center = Offset(cx, cy), style = Stroke(1.5.dp.toPx()))
                drawCircle(tema.planoCian, radius = 2.dp.toPx(), center = Offset(cx, cy))
            },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(102.dp),
        ) {
            CuadranteMetricaPlano(
                titulo = textoApp(R.string.practica_mejor_d802d, "Mejor"),
                valor = mejor,
                colorCapa = tema.planoEsmeralda,
                conTrama = true,
                modifier = Modifier.weight(1f),
            )
            CuadranteMetricaPlano(
                titulo = textoApp(R.string.practica_media_3b563, "Media"),
                valor = media,
                colorCapa = tema.planoCian,
                conTrama = false,
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(102.dp),
        ) {
            CuadranteMetricaPlano(
                titulo = textoApp(R.string.practica_solves_a3b22, "Solves"),
                valor = solves,
                colorCapa = tema.planoAmarillo,
                conTrama = false,
                modifier = Modifier.weight(1f),
            )
            CuadranteMetricaPlano(
                titulo = textoApp(R.string.practica_peor_ea991, "Peor"),
                valor = peor,
                colorCapa = tema.planoCoral,
                conTrama = false,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun CuadranteMetricaPlano(
    titulo: String,
    valor: String,
    colorCapa: Color,
    conTrama: Boolean,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    Column(
        modifier = modifier
            .fillMaxHeight()
            .then(
                if (conTrama) {
                    Modifier.drawBehind {
                        drawRect(color = tema.planoCapaFondo(colorCapa))
                        val paso = 9.dp.toPx()
                        val h = size.height
                        var x = -h
                        clipRect {
                            while (x < size.width + h) {
                                drawLine(
                                    color = colorCapa.copy(alpha = if (tema.esOscuro) 0.20f else 0.15f),
                                    start = Offset(x, h),
                                    end = Offset(x + h, 0f),
                                    strokeWidth = 1.dp.toPx(),
                                )
                                x += paso
                            }
                        }
                    }
                } else Modifier,
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(3.5.dp)
                    .height(14.dp)
                    .background(colorCapa),
            )
            Text(
                text = titulo.uppercase(),
                fontFamily = FuentePlano,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                letterSpacing = 0.9.sp,
                color = colorCapa,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(6.dp))
        BasicText(
            text = valor,
            modifier = Modifier.fillMaxWidth(),
            maxLines = 1,
            softWrap = false,
            autoSize = TextAutoSize.StepBased(minFontSize = 20.sp, maxFontSize = 33.sp),
            style = TextStyle(
                fontFamily = FuenteMonoCuvo,
                fontSize = 33.sp,
                fontWeight = FontWeight.Bold,
                color = if (valor == "—") tema.textoTerciario else tema.texto,
                fontFeatureSettings = "tnum",
            ),
        )
    }
}

@Composable
private fun PlanoTablaPromedios(
    items: List<MetricaItem>,
) {
    val tema = LocalTemaApp.current
    val filas = remember(items) { items.chunked(2) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .placaChaflanPlano(
                fondo = tema.superficie,
                borde = tema.planoBorde,
                chaflan = 11.dp,
                grosorBorde = 1.6.dp,
                dobleBorde = true,
            ),
    ) {
        filas.forEachIndexed { rowIdx, par ->
            if (rowIdx > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.1.dp)
                        .background(tema.planoBordeSuave),
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp)
                    .drawBehind {
                        val cx = size.width / 2f
                        drawLine(tema.planoBordeSuave, Offset(cx, 0f), Offset(cx, size.height), strokeWidth = 1.1.dp.toPx())
                    },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                par.forEachIndexed { colIdx, item ->
                    val idxGlobal = rowIdx * 2 + colIdx
                    val capaColor = tema.planoCapaColor(idxGlobal)
                    val interaction = remember { MutableInteractionSource() }
                    val tieneValor = item.valor != "—"
                    val accion = item.onClick
                    val clicable = item.disponible && accion != null
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .then(
                                if (clicable) {
                                    Modifier
                                        .tactilePressScale(0.97f, interaction)
                                        .clickable(interactionSource = interaction, indication = null) { accion() }
                                } else Modifier,
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(36.dp)
                                .background(if (tieneValor) capaColor else tema.planoBordeSuave),
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = item.titulo.uppercase(),
                                    fontFamily = FuentePlano,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    letterSpacing = 0.7.sp,
                                    color = if (tieneValor) capaColor else tema.textoSecundario,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (clicable) {
                                    Icon(
                                        imageVector = AppIcons.ArrowUpRight,
                                        contentDescription = null,
                                        tint = capaColor,
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                            }
                            BasicText(
                                text = item.valor,
                                modifier = Modifier.fillMaxWidth(),
                                maxLines = 1,
                                softWrap = false,
                                autoSize = TextAutoSize.StepBased(minFontSize = 16.sp, maxFontSize = 25.5.sp),
                                style = TextStyle(
                                    fontFamily = FuenteMonoCuvo,
                                    fontSize = 25.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (item.valor == "—") tema.textoTerciario else tema.texto,
                                    fontFeatureSettings = "tnum",
                                ),
                            )
                        }
                    }
                }
                if (par.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun PlanoGridRecords(
    items: List<MetricaItem>,
) {
    val tema = LocalTemaApp.current
    val filas = remember(items) { items.chunked(2) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        filas.forEachIndexed { rowIdx, par ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                par.forEachIndexed { colIdx, item ->
                    val idxGlobal = rowIdx * 2 + colIdx
                    val capaColor = tema.planoCapaColor(idxGlobal + 1)
                    val tieneValor = item.valor != "—"
                    val accion = item.onClick
                    val activo = item.disponible && accion != null
                    val interaction = remember { MutableInteractionSource() }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 84.dp)
                            .then(
                                if (activo) {
                                    Modifier
                                        .tactilePressScale(0.96f, interaction)
                                        .clickable(interactionSource = interaction, indication = null) { accion() }
                                } else Modifier,
                            )
                            .placaChaflanPlano(
                                fondo = if (tieneValor) tema.superficie else tema.planoSuperficieProfunda.copy(alpha = 0.65f),
                                borde = if (tieneValor) capaColor else tema.planoBordeSuave,
                                chaflan = 10.dp,
                                grosorBorde = if (tieneValor) 1.7.dp else 1.25.dp,
                                lineaPunteada = !tieneValor,
                                acentoEsquina = if (tieneValor) capaColor else null,
                            )
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = item.titulo.uppercase(),
                                fontFamily = FuentePlano,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                letterSpacing = 0.7.sp,
                                color = if (tieneValor) capaColor else tema.textoSecundario,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (activo) {
                                Icon(
                                    imageVector = AppIcons.ArrowUpRight,
                                    contentDescription = null,
                                    tint = capaColor,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                        BasicText(
                            text = item.valor,
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 1,
                            softWrap = false,
                            autoSize = TextAutoSize.StepBased(minFontSize = 17.sp, maxFontSize = 25.5.sp),
                            style = TextStyle(
                                fontFamily = FuenteMonoCuvo,
                                fontSize = 25.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (item.valor == "—") tema.textoTerciario else tema.texto,
                                fontFeatureSettings = "tnum",
                            ),
                        )
                    }
                }
                if (par.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun GraficoProgresoPlano(
    tiempos: List<Tiempo>,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val puntos = remember(tiempos) { grafica(tiempos) }
    val enPreview = LocalInspectionMode.current
    val progresoAnim = remember(puntos) { Animatable(if (enPreview) 1f else 0f) }
    LaunchedEffect(puntos) {
        if (!enPreview) {
            progresoAnim.snapTo(0f)
            progresoAnim.animateTo(1f, tween(durationMillis = 520, easing = FastOutSlowInEasing))
        }
    }

    Column(
        modifier = modifier
            .marcoCrucePlano(
                fondo = tema.planoSuperficieProfunda,
                borde = tema.planoBorde,
                colorEscuadra = tema.planoEsmeralda,
                overshoot = 8.dp,
                largoEscuadra = 15.dp,
                grosorBorde = 1.5.dp,
            )
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (puntos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = textoApp(R.string.practica_sin_tiempos_validos_para_mostrar_92e01, "Sin tiempos válidos para mostrar"),
                    fontFamily = FuenteMonoCuvo,
                    fontSize = 13.sp,
                    color = tema.textoSecundario,
                )
            }
            return
        }

        val minVal = remember(puntos) { puntos.minOf { it.value } }
        val maxVal = remember(puntos) { puntos.maxOf { it.value } }
        val mediaVal = remember(puntos) { puntos.map { it.value }.average() }
        val spanY = max(maxVal - minVal, 0.5)
        val yBottom = (minVal - spanY * 0.1).coerceAtLeast(0.0)
        val yTop = maxVal + spanY * 0.1
        val yRange = max(yTop - yBottom, 0.5)
        val minIdx = remember(puntos) { puntos.first().indice }
        val maxIdx = remember(puntos) { max(puntos.last().indice, minIdx + 1) }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End,
            ) {
                Text(
                    text = "${formatoUnDecimal(yTop)}s",
                    fontFamily = FuenteMonoCuvo,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp,
                    color = tema.textoSecundario,
                )
                Text(
                    text = "${formatoUnDecimal((yTop + yBottom) / 2.0)}s",
                    fontFamily = FuenteMonoCuvo,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp,
                    color = tema.textoTerciario,
                )
                Text(
                    text = "${formatoUnDecimal(yBottom)}s",
                    fontFamily = FuenteMonoCuvo,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp,
                    color = tema.planoEsmeralda,
                )
            }

            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(vertical = 4.dp),
            ) {
                val gridColor = tema.planoBorde.copy(alpha = 0.20f)
                for (i in 0..4) {
                    val y = size.height * (i / 4f)
                    drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 0.8.dp.toPx())
                }
                for (i in 0..5) {
                    val x = size.width * (i / 5f)
                    drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 0.8.dp.toPx())
                }

                fun yDe(v: Double): Float =
                    (size.height - ((v - yBottom) / yRange) * size.height).toFloat().coerceIn(0f, size.height)

                val dash = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()), 0f)
                val ym = yDe(mediaVal)
                drawLine(
                    color = tema.planoAmarillo.copy(alpha = 0.75f),
                    start = Offset(0f, ym),
                    end = Offset(size.width, ym),
                    strokeWidth = 1.1.dp.toPx(),
                    pathEffect = dash,
                )
                val yBest = yDe(minVal)
                drawLine(
                    color = tema.planoEsmeralda.copy(alpha = 0.65f),
                    start = Offset(0f, yBest),
                    end = Offset(size.width, yBest),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = dash,
                )

                val coords = puntos.map { pt ->
                    val x = if (puntos.size == 1) size.width / 2f else ((pt.indice - minIdx).toFloat() / (maxIdx - minIdx)) * size.width
                    Offset(x, yDe(pt.value)) to pt.value
                }

                clipRect(right = size.width * progresoAnim.value) {
                    if (coords.size >= 2) {
                        val path = Path().apply {
                            coords.forEachIndexed { idx, (pos, _) ->
                                if (idx == 0) moveTo(pos.x, pos.y) else lineTo(pos.x, pos.y)
                            }
                        }
                        drawPath(
                            path = path,
                            color = tema.planoCian,
                            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Square, join = StrokeJoin.Miter),
                        )
                    }

                    if (coords.size <= 35) {
                        coords.forEach { (pos, v) ->
                            val nodeColor = when (v) {
                                minVal -> tema.planoEsmeralda
                                maxVal -> tema.planoCoral
                                else -> tema.planoCian
                            }
                            val r = if (v == minVal || v == maxVal) 4.5.dp.toPx() else 3.5.dp.toPx()
                            val diamond = Path().apply {
                                moveTo(pos.x, pos.y - r)
                                lineTo(pos.x + r, pos.y)
                                lineTo(pos.x, pos.y + r)
                                lineTo(pos.x - r, pos.y)
                                close()
                            }
                            drawPath(diamond, color = nodeColor)
                        }
                    }
                }
            }
        }
    }
}
