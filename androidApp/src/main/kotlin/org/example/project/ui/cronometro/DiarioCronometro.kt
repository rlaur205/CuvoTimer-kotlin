package org.example.project.ui.cronometro

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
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
import org.example.project.domain.mediaTotal
import org.example.project.domain.mejorTiempo
import org.example.project.domain.mo3
import org.example.project.domain.peorTiempo
import org.example.project.model.AjustesConfig
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.PuzzleCatalog
import org.example.project.platform.textoApp
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.colorMasDos
import org.example.project.ui.components.MotionSpecs
import org.example.project.ui.diario.BarraPrensaRegistroDiario
import org.example.project.ui.diario.DiarioSelloPrensa
import org.example.project.ui.diario.bordeRasgadoInferior
import org.example.project.ui.diario.colorearScrambleDiario
import org.example.project.ui.diario.diarioBermellon
import org.example.project.ui.diario.diarioBermellonFondo
import org.example.project.ui.diario.diarioCiruela
import org.example.project.ui.diario.diarioCiruelaFondo
import org.example.project.ui.diario.diarioCobalto
import org.example.project.ui.diario.diarioCobaltoFondo
import org.example.project.ui.diario.diarioEsmeralda
import org.example.project.ui.diario.diarioEsmeraldaFondo
import org.example.project.ui.diario.diarioOcre
import org.example.project.ui.diario.diarioOcreFondo
import org.example.project.ui.diario.diarioPetroleo
import org.example.project.ui.diario.diarioPetroleoFondo
import org.example.project.ui.diario.diarioReglaSuave
import org.example.project.ui.diario.diarioTerracota
import org.example.project.ui.diario.diarioTerracotaFondo
import org.example.project.ui.diario.diarioTextoSobreOcre
import org.example.project.ui.diario.diarioTextoSobreTinta
import org.example.project.ui.diario.fondoPapelDiario
import org.example.project.ui.diario.marcasCortePrensa
import org.example.project.ui.diario.recortePrensaDiario
import org.example.project.ui.diario.rememberHalftoneDotBrush
import org.example.project.ui.icons.AppIcons
import org.example.project.viewmodel.EstadoScramble
import org.example.project.viewmodel.RubikUiState

@Composable
internal fun DiarioCronometro(
    state: RubikUiState,
    onIniciarInspeccion: () -> Unit,
    onIniciar: () -> Unit,
    onDetener: () -> Unit,
    onBorrarUltimo: (String) -> Unit,
    onNuevoScramble: () -> Unit,
    onCompetencia: () -> Unit,
    modifier: Modifier = Modifier,
    dockBottomPadding: Dp = 0.dp,
) {
    val tema = LocalTemaApp.current
    val ajustes = state.ajustes
    val sesion = state.sesionActual
    val enCurso = state.timerState.enCurso
    val listo = state.estadoScramble == EstadoScramble.LISTO && state.scrambleActual.isNotEmpty()
    var borrarId by remember { mutableStateOf<String?>(null) }
    var expandido by remember { mutableStateOf(false) }

    val tamanoScrambleSp = ajustes.tamanoScramble.tamanoFuenteAjustado(sesion.categoria)
    val esMezclaLarga = PuzzleCatalog.esMezclaLarga(sesion.categoria)
    val mejorId = remember(sesion.tiempos) { mejorTiempo(sesion.tiempos)?.id }

    var rootTopLeft by remember { mutableStateOf(Offset.Zero) }
    var diarioSlotRect by remember { mutableStateOf<Rect?>(null) }
    val chromeAlpha by animateFloatAsState(
        targetValue = if (enCurso) 0f else 1f,
        animationSpec = tween(180),
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .fondoPapelDiario(tema)
            .onGloballyPositioned { coords ->
                rootTopLeft = coords.positionInRoot()
            },
    ) {
        val resumenDesplazable = cronometroEnDosColumnas() || maxHeight < 560.dp
        val altoResumen = maxHeight * if (resumenDesplazable) .30f else .42f

        TimerArea(
            timerState = state.timerState,
            inspeccion15s = ajustes.inspeccion15s,
            avisosInspeccion = ajustes.avisosInspeccion,
            ocultarTiempoCorriendo = ajustes.ocultarTiempoCorriendo,
            mantenerParaIniciar = ajustes.mantenerParaIniciar,
            tiempoEspera = AjustesConfig.esperaValida(ajustes.tiempoEspera),
            colorListo = ajustes.colorListo.color(tema.esOscuro),
            tamanoTimer = AjustesConfig.tamanoTimerValido(ajustes.tamanoTimer),
            fuenteTimer = ajustes.fuenteTimer,
            resultadoEnReposo = state.resultadoCronometro,
            onIniciarInspeccion = onIniciarInspeccion,
            onIniciar = onIniciar,
            onDetener = onDetener,
            marcaInspeccionExterna = state.marcaInspeccion,
            marcaResolucionExterna = state.marcaResolucion,
            gestosHabilitados = listo || state.timerState.estaCorriendo,
            terminalFrameRect = diarioSlotRect,
            terminalFrameAlpha = chromeAlpha,
            mostrarRecordPersonal = state.resultadoCronometro?.id?.let { it == mejorId } == true,
            modifier = Modifier.fillMaxSize(),
        )

        val topBlocker = remember { MutableInteractionSource() }
        val bottomBlocker = remember { MutableInteractionSource() }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (dockBottomPadding > 0.dp) Modifier.navigationBarsPadding().padding(bottom = dockBottomPadding) else Modifier)
                .graphicsLayer { alpha = chromeAlpha },
        ) {
            // Cabecera de portada de periódico: doble regla + bandera risográfica + titular + registro CMYK
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 14.dp)
                    .then(
                        if (!enCurso) Modifier.clickable(interactionSource = topBlocker, indication = null, onClick = {})
                        else Modifier,
                    ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        val stampShape = RoundedCornerShape(6.dp)
                        val stampHalftone = rememberHalftoneDotBrush(tema.diarioCobalto.copy(alpha = 0.55f), tilePx = 7, radiusRatio = 0.30f)
                        Box(
                            modifier = Modifier
                                .padding(end = 2.5.dp, bottom = 2.5.dp)
                                .drawBehind {
                                    val off = 2.5.dp.toPx()
                                    val r = 6.dp.toPx()
                                    drawRoundRect(
                                        brush = stampHalftone,
                                        topLeft = Offset(off, off),
                                        size = size,
                                        cornerRadius = CornerRadius(r, r),
                                    )
                                }
                                .clip(stampShape)
                                .background(tema.diarioBermellon)
                                .padding(horizontal = 11.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = sesion.categoria,
                                fontFamily = FontFamily.Serif,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = tema.diarioTextoSobreTinta,
                                maxLines = 1,
                            )
                        }
                        if (!sesion.nombre.equals(sesion.categoria, ignoreCase = true)) {
                            Text(
                                text = sesion.nombre,
                                fontFamily = FontFamily.Serif,
                                fontSize = 23.sp,
                                fontWeight = FontWeight.Black,
                                color = tema.texto,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        DiarioSelloPrensa(
                            icon = AppIcons.Trophy,
                            contentDescription = textoApp(R.string.practica_competir_42506, "Competir"),
                            tint = tema.diarioOcre,
                            fillColor = tema.diarioOcreFondo,
                            onClick = onCompetencia,
                            enabled = !enCurso,
                        )
                        if (sesion.tiempos.isNotEmpty()) {
                            DiarioSelloPrensa(
                                icon = AppIcons.Trash,
                                contentDescription = textoApp(R.string.practica_eliminar_ultimo_tiempo_fcddd, "Eliminar último tiempo"),
                                tint = tema.diarioBermellon,
                                fillColor = tema.diarioBermellonFondo,
                                onClick = { if (!enCurso) borrarId = sesion.tiempos.lastOrNull()?.id },
                                enabled = !enCurso,
                            )
                        }
                        DiagramaAnclado(state, !enCurso && listo) { abrir ->
                            DiarioSelloPrensa(
                                icon = AppIcons.CubeDiagram,
                                contentDescription = textoApp(R.string.practica_ver_diagrama_f8752, "Ver diagrama"),
                                tint = tema.diarioCobalto,
                                fillColor = tema.diarioCobaltoFondo,
                                onClick = abrir,
                                enabled = !enCurso && listo,
                            )
                        }
                    }
                }

                BarraPrensaRegistroDiario()

                // Sub-área superior: recorte rasgado de scramble o cinta de últimos 5 si mostrarScramble == false
                if (ajustes.mostrarScramble || !listo) {
                    val bordeScramble = tema.linea.copy(alpha = if (tema.esOscuro) 0.72f else 0.58f)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                            .bordeRasgadoInferior(fondo = tema.superficie, borde = bordeScramble)
                            .animateContentSize(MotionSpecs.smoothSpring()),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.2.dp)
                                .background(bordeScramble),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .marcasCortePrensa(tema.diarioReglaSuave)
                                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (!listo) {
                                if (state.estadoScramble == EstadoScramble.ERROR) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            textoApp(R.string.practica_no_se_pudo_generar_la_mezcla_92453, "No se pudo generar la mezcla."),
                                            fontFamily = FontFamily.Serif,
                                            color = tema.diarioBermellon,
                                            fontSize = 13.sp,
                                        )
                                        TextButton(onClick = onNuevoScramble) {
                                            Text(
                                                textoApp(R.string.practica_reintentar_17965, "Reintentar"),
                                                fontFamily = FontFamily.Serif,
                                                fontWeight = FontWeight.Bold,
                                                color = tema.diarioCobalto,
                                            )
                                        }
                                    }
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        CircularProgressIndicator(
                                            strokeWidth = 2.dp,
                                            color = tema.diarioCobalto,
                                            modifier = Modifier.size(15.dp),
                                        )
                                        Text(
                                            textoApp(R.string.practica_preparando_mezcla_e8da3, "Preparando mezcla…"),
                                            fontFamily = FontFamily.Serif,
                                            color = tema.textoSecundario,
                                            fontSize = 13.sp,
                                        )
                                    }
                                }
                            } else {
                                AnimatedContent(
                                    targetState = state.scrambleActual,
                                    transitionSpec = {
                                        fadeIn(tween(150)).togetherWith(fadeOut(tween(110)))
                                    },
                                    label = "scrambleDiarioTransition",
                                ) { scrambleText ->
                                    val scrollMod = if (expandido && esMezclaLarga) {
                                        Modifier.heightIn(max = 120.dp).verticalScroll(rememberScrollState())
                                    } else {
                                        Modifier
                                    }
                                    SelectionContainer(modifier = scrollMod) {
                                        Text(
                                            text = colorearScrambleDiario(scrambleText, tema),
                                            fontFamily = LocalMonoFont.current,
                                            fontSize = tamanoScrambleSp.sp,
                                            fontWeight = FontWeight.Bold,
                                            lineHeight = (tamanoScrambleSp * 1.38f).sp,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else if (sesion.tiempos.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    RecientesDiarioCinta(state = state)
                }
            }

            // Escenario central limpio y medido (sin marca de agua ni triángulos en esquinas)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .onGloballyPositioned { coords ->
                        val pos = coords.positionInRoot() - rootTopLeft
                        diarioSlotRect = Rect(
                            left = pos.x,
                            top = pos.y,
                            right = pos.x + coords.size.width,
                            bottom = pos.y + coords.size.height,
                        )
                    },
            ) {
                if (!enCurso) {
                    DiarioOrnamentoPrensa(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 12.dp),
                    )
                    DiarioOrnamentoPrensa(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp),
                    )
                }
            }

            // Bloque inferior editorial: cinta de últimos 5 (si scramble visible) + folio impreso de 4 tarjetas
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .then(
                        if (resumenDesplazable && !enCurso) {
                            Modifier.heightIn(max = altoResumen).verticalScroll(rememberScrollState())
                        } else {
                            Modifier
                        },
                    )
                    .then(
                        if (!enCurso) Modifier.clickable(interactionSource = bottomBlocker, indication = null, onClick = {})
                        else Modifier,
                    ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (ajustes.mostrarScramble && sesion.tiempos.isNotEmpty()) {
                    RecientesDiarioCinta(state = state)
                }
                FolioMetricasDiario(
                    state = state,
                    expandido = expandido,
                    onToggle = { if (!enCurso) expandido = !expandido },
                )
            }
            if (dockBottomPadding > 0.dp) {
                Spacer(Modifier.height(6.dp))
            }
        }
    }

    val idPorBorrar = borrarId
    if (idPorBorrar != null) {
        val objetivo = sesion.tiempos.firstOrNull { it.id == idPorBorrar }
        AlertDialog(
            onDismissRequest = { borrarId = null },
            shape = RoundedCornerShape(12.dp),
            containerColor = tema.superficie,
            titleContentColor = tema.texto,
            textContentColor = tema.textoSecundario,
            title = {
                Text(
                    textoApp(R.string.practica_eliminar_tiempo_b9cf2, "Eliminar tiempo"),
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                if (objetivo != null) {
                    Text(objetivo.texto(largo = true), fontFamily = LocalMonoFont.current)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onBorrarUltimo(idPorBorrar)
                        borrarId = null
                    },
                ) {
                    Text(
                        textoApp(R.string.practica_eliminar_5b5c9, "Eliminar"),
                        color = tema.diarioBermellon,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { borrarId = null }) {
                    Text(
                        textoApp(R.string.practica_cancelar_84760, "Cancelar"),
                        color = tema.textoSecundario,
                    )
                }
            },
        )
    }
}

@Composable
private fun DiarioOrnamentoPrensa(modifier: Modifier = Modifier) {
    val tema = LocalTemaApp.current
    val regla = tema.diarioReglaSuave
    Row(
        modifier = modifier.padding(horizontal = 42.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Box(Modifier.fillMaxWidth().height(1.dp).background(regla))
            Box(Modifier.fillMaxWidth().height(0.6.dp).background(regla.copy(alpha = 0.65f)))
        }
        Text(
            text = "◆",
            fontSize = 9.sp,
            color = tema.diarioOcre.copy(alpha = 0.85f),
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Box(Modifier.fillMaxWidth().height(1.dp).background(regla))
            Box(Modifier.fillMaxWidth().height(0.6.dp).background(regla.copy(alpha = 0.65f)))
        }
    }
}

@Composable
private fun RecientesDiarioCinta(state: RubikUiState) {
    val tema = LocalTemaApp.current
    val tiempos = state.sesionActual.tiempos
    val ultimos = remember(tiempos) { tiempos.takeLast(5) }
    val (mejores, peores) = remember(ultimos) { identificarMejorYPeorRecientes(ultimos) }
    val shape = RoundedCornerShape(5.dp)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        ultimos.forEach { t ->
            val esMejor = t.id in mejores
            val esPeor = t.id in peores
            val fondo = when {
                esMejor -> tema.diarioEsmeraldaFondo
                esPeor -> tema.diarioBermellonFondo
                else -> tema.superficie
            }
            val franja = when {
                esMejor -> tema.diarioEsmeralda
                esPeor -> tema.diarioBermellon
                else -> tema.diarioReglaSuave
            }
            val borde = when {
                esMejor -> tema.diarioEsmeralda.copy(alpha = 0.72f)
                esPeor -> tema.diarioBermellon.copy(alpha = 0.72f)
                else -> tema.linea.copy(alpha = if (tema.esOscuro) 0.58f else 0.34f)
            }
            val colorTexto = when {
                t.penalizacion == PenalizacionTiempo.DNF || esPeor -> tema.diarioBermellon
                esMejor -> tema.diarioEsmeralda
                t.penalizacion == PenalizacionTiempo.MAS_DOS -> tema.colorMasDos
                else -> tema.texto
            }
            val shadowColor = when {
                esMejor -> tema.diarioEsmeralda.copy(alpha = 0.36f)
                esPeor -> tema.diarioBermellon.copy(alpha = 0.36f)
                else -> Color.Transparent
            }
            val shadowBrush = rememberHalftoneDotBrush(shadowColor, tilePx = 7, radiusRatio = 0.28f)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .then(
                        if (esMejor || esPeor) {
                            Modifier
                                .padding(end = 2.dp, bottom = 2.dp)
                                .drawBehind {
                                    val off = 2.dp.toPx()
                                    val r = 5.dp.toPx()
                                    drawRoundRect(
                                        brush = shadowBrush,
                                        topLeft = Offset(off, off),
                                        size = size,
                                        cornerRadius = CornerRadius(r, r),
                                    )
                                }
                        } else {
                            Modifier
                        },
                    )
                    .clip(shape)
                    .background(fondo)
                    .border(1.2.dp, borde, shape),
            ) {
                Box(Modifier.fillMaxWidth().height(3.5.dp).background(franja))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    BasicText(
                        text = t.texto(largo = false),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            color = colorTexto,
                            textAlign = TextAlign.Center,
                            fontFeatureSettings = "tnum",
                        ),
                        autoSize = TextAutoSize.StepBased(
                            minFontSize = 11.sp,
                            maxFontSize = 16.sp,
                            stepSize = 0.5.sp,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun FolioMetricasDiario(
    state: RubikUiState,
    expandido: Boolean,
    onToggle: () -> Unit,
) {
    val tema = LocalTemaApp.current
    val mono = LocalMonoFont.current
    val tiempos = state.sesionActual.tiempos
    val mejor = remember(tiempos) { mejorTiempo(tiempos) }
    val peor = remember(tiempos) { peorTiempo(tiempos) }
    val media = remember(tiempos) { mediaTotal(tiempos) }
    val mo3Res = remember(tiempos) { mo3(tiempos) }
    val ao5Res = remember(tiempos) { avg(tiempos, 5) }
    val ao12Res = remember(tiempos) { avg(tiempos, 12) }
    val ao50Res = remember(tiempos) { avg(tiempos, 50) }
    val toggleInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .recortePrensaDiario(tema, radio = 8.dp, dobleFilete = true, sombraOffset = 4.dp)
            .clickable(interactionSource = toggleInteraction, indication = null, onClick = onToggle)
            .padding(10.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                DiarioCeldaResumen(
                    etiqueta = textoApp(R.string.practica_solves_a3b22, "Solves"),
                    valor = "${tiempos.size}",
                    fondo = tema.diarioOcreFondo,
                    colorBanda = tema.diarioOcre,
                    textoBanda = tema.diarioTextoSobreOcre,
                    colorValor = tema.texto,
                    maxFontSize = 20.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                DiarioCeldaResumen(
                    etiqueta = textoApp(R.string.practica_media_3b563, "Media"),
                    valor = formatoPromedio(media),
                    fondo = tema.diarioCobaltoFondo,
                    colorBanda = tema.diarioCobalto,
                    textoBanda = tema.diarioTextoSobreTinta,
                    colorValor = tema.diarioCobalto,
                    maxFontSize = 20.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                DiarioCeldaResumen(
                    etiqueta = textoApp(R.string.practica_mejor_d802d, "Mejor"),
                    valor = mejor?.texto(largo = false) ?: "—",
                    fondo = tema.diarioEsmeraldaFondo,
                    colorBanda = tema.diarioEsmeralda,
                    textoBanda = tema.diarioTextoSobreTinta,
                    colorValor = tema.diarioEsmeralda,
                    maxFontSize = 20.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                DiarioCeldaResumen(
                    etiqueta = textoApp(R.string.practica_peor_ea991, "Peor"),
                    valor = peor?.texto(largo = false) ?: "—",
                    fondo = tema.diarioBermellonFondo,
                    colorBanda = tema.diarioBermellon,
                    textoBanda = tema.diarioTextoSobreTinta,
                    colorValor = tema.diarioBermellon,
                    maxFontSize = 20.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }

            AnimatedVisibility(
                visible = expandido,
                enter = fadeIn(tween(150)) + expandVertically(MotionSpecs.snappySpring()),
                exit = fadeOut(tween(110)) + shrinkVertically(MotionSpecs.snappySpring()),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    DiarioCeldaResumen(
                        etiqueta = "Mo3",
                        valor = formatoPromedio(mo3Res),
                        fondo = tema.diarioCiruelaFondo,
                        colorBanda = tema.diarioCiruela,
                        textoBanda = tema.diarioTextoSobreTinta,
                        colorValor = tema.texto,
                        maxFontSize = 18.sp,
                        soloSiDisponible = true,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                    DiarioCeldaResumen(
                        etiqueta = "Ao5",
                        valor = formatoPromedio(ao5Res),
                        fondo = tema.diarioCobaltoFondo,
                        colorBanda = tema.diarioCobalto,
                        textoBanda = tema.diarioTextoSobreTinta,
                        colorValor = tema.texto,
                        maxFontSize = 18.sp,
                        soloSiDisponible = true,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                    DiarioCeldaResumen(
                        etiqueta = "Ao12",
                        valor = formatoPromedio(ao12Res),
                        fondo = tema.diarioPetroleoFondo,
                        colorBanda = tema.diarioPetroleo,
                        textoBanda = tema.diarioTextoSobreTinta,
                        colorValor = tema.texto,
                        maxFontSize = 18.sp,
                        soloSiDisponible = true,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                    DiarioCeldaResumen(
                        etiqueta = "Ao50",
                        valor = formatoPromedio(ao50Res),
                        fondo = tema.diarioTerracotaFondo,
                        colorBanda = tema.diarioTerracota,
                        textoBanda = tema.diarioTextoSobreTinta,
                        colorValor = tema.texto,
                        maxFontSize = 18.sp,
                        soloSiDisponible = true,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
            }
        }
    }
}

@Composable
private fun DiarioCeldaResumen(
    etiqueta: String,
    valor: String,
    fondo: Color,
    colorBanda: Color,
    textoBanda: Color,
    colorValor: Color,
    maxFontSize: TextUnit,
    modifier: Modifier = Modifier,
    soloSiDisponible: Boolean = false,
) {
    val tema = LocalTemaApp.current
    val mono = LocalMonoFont.current
    val disponible = !soloSiDisponible || valor != "—"
    val shape = RoundedCornerShape(5.dp)
    val fondoFinal = if (disponible) fondo else tema.fondo
    val bandaFinal = if (disponible) colorBanda else tema.diarioReglaSuave
    val textoBandaFinal = if (disponible) textoBanda else tema.textoTerciario
    val bordeFinal = if (disponible) colorBanda.copy(alpha = 0.55f) else tema.diarioReglaSuave
    val valorFinal = if (disponible) colorValor else tema.textoTerciario

    Column(
        modifier = modifier
            .clip(shape)
            .background(fondoFinal)
            .border(1.1.dp, bordeFinal, shape),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(bandaFinal)
                .padding(horizontal = 3.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = etiqueta.uppercase(),
                style = TextStyle(
                    fontFamily = mono,
                    fontSize = 8.8.sp,
                    lineHeight = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp,
                    color = textoBandaFinal,
                    textAlign = TextAlign.Center,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(
                text = valor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = FontFamily.Serif,
                    fontSize = maxFontSize,
                    fontWeight = FontWeight.Black,
                    color = valorFinal,
                    textAlign = TextAlign.Center,
                    fontFeatureSettings = "tnum",
                ),
                autoSize = TextAutoSize.StepBased(
                    minFontSize = 12.sp,
                    maxFontSize = maxFontSize,
                    stepSize = 0.5.sp,
                ),
            )
        }
    }
}
