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
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.R
import org.example.project.domain.avg
import org.example.project.domain.formatoPromedio
import org.example.project.domain.mediaTotal
import org.example.project.domain.mejorTiempo
import org.example.project.domain.mo3
import org.example.project.domain.peorTiempo
import org.example.project.domain.tiempoCompactoCronometro
import org.example.project.model.AjustesConfig
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.PuzzleCatalog
import org.example.project.platform.textoApp
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.colorMasDos
import org.example.project.ui.components.MotionSpecs
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.terminal.TerminalToolbarButton
import org.example.project.ui.terminal.colorearScrambleOneDark
import org.example.project.ui.terminal.terminalCian
import org.example.project.ui.terminal.terminalDivisorSuave
import org.example.project.ui.terminal.terminalOro
import org.example.project.ui.terminal.terminalPurpura
import org.example.project.ui.terminal.terminalTextoCodigo
import org.example.project.viewmodel.EstadoScramble
import org.example.project.viewmodel.RubikUiState

@Composable
internal fun TerminalCronometro(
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
    val mono = LocalMonoFont.current
    val ajustes = state.ajustes
    val sesion = state.sesionActual
    val enCurso = state.timerState.enCurso
    val listo = state.estadoScramble == EstadoScramble.LISTO && state.scrambleActual.isNotBlank()
    val mejorId = remember(sesion.tiempos) { mejorTiempo(sesion.tiempos)?.id }

    var borrarId by remember { mutableStateOf<String?>(null) }
    var expandido by remember { mutableStateOf(false) }

    var rootTopLeft by remember { mutableStateOf(Offset.Zero) }
    var terminalSlotRect by remember { mutableStateOf<Rect?>(null) }
    val chromeAlpha by animateFloatAsState(
        targetValue = if (enCurso) 0f else 1f,
        animationSpec = tween(160),
    )

    val tamanoScrambleSp = ajustes.tamanoScramble.tamanoFuenteAjustado(sesion.categoria)
    val esMezclaLarga = PuzzleCatalog.esMezclaLarga(sesion.categoria)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coords -> rootTopLeft = coords.positionInRoot() },
    ) {
        val resumenDesplazable = cronometroEnDosColumnas() || maxHeight < 560.dp
        val altoResumen = maxHeight * if (resumenDesplazable) .30f else .38f

        TimerArea(
            timerState = state.timerState,
            inspeccion15s = ajustes.inspeccion15s,
            avisosInspeccion = ajustes.avisosInspeccion,
            precision = ajustes.precision,
            vibracion = ajustes.vibracion,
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
            terminalFrameRect = terminalSlotRect,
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
            // Barra superior tipo pestaña de editor + panel de scramble flotante
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (!enCurso) Modifier.clickable(interactionSource = topBlocker, indication = null, onClick = {})
                        else Modifier,
                    ),
            ) {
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
                    // Pestaña activa
                    Row(
                        modifier = Modifier
                            .widthIn(max = 220.dp)
                            .fillMaxHeight()
                            .background(tema.fondo)
                            .drawBehind {
                                drawRect(color = tema.acento, size = Size(size.width, 2.dp.toPx()))
                            }
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = sesion.categoria,
                            fontFamily = mono,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = tema.terminalOro,
                            maxLines = 1,
                        )
                        if (!sesion.nombre.equals(sesion.categoria, ignoreCase = true)) {
                            Text(
                                text = "/ ${sesion.nombre}",
                                fontFamily = mono,
                                fontSize = 12.sp,
                                color = tema.textoSecundario,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Box(Modifier.width(1.dp).fillMaxHeight().background(tema.linea))
                    Spacer(Modifier.weight(1f))
                    Box(Modifier.width(1.dp).fillMaxHeight().background(tema.linea))
                    TerminalToolbarButton(
                        icon = AppIcons.Trophy,
                        contentDescription = textoApp(R.string.practica_competir_42506, "Competir"),
                        onClick = onCompetencia,
                        enabled = !enCurso,
                        tint = tema.terminalOro,
                    )
                    if (sesion.tiempos.isNotEmpty()) {
                        Box(Modifier.width(1.dp).fillMaxHeight().background(tema.linea))
                        TerminalToolbarButton(
                            icon = AppIcons.Trash,
                            contentDescription = textoApp(R.string.practica_eliminar_ultimo_tiempo_fcddd, "Eliminar último tiempo"),
                            onClick = { if (!enCurso) borrarId = sesion.tiempos.lastOrNull()?.id },
                            enabled = !enCurso,
                            tint = tema.colorPeligro,
                        )
                    }
                    Box(Modifier.width(1.dp).fillMaxHeight().background(tema.linea))
                    DiagramaAnclado(state, !enCurso && listo) { abrir ->
                        TerminalToolbarButton(
                            icon = AppIcons.CubeDiagram,
                            contentDescription = textoApp(R.string.practica_ver_diagrama_f8752, "Ver diagrama"),
                            onClick = abrir,
                            enabled = !enCurso && listo,
                            tint = tema.terminalCian,
                        )
                    }
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(tema.linea))
                }

                if (ajustes.mostrarScramble || !listo) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 10.dp)
                            .background(tema.superficie)
                            .border(1.dp, tema.linea)
                            .animateContentSize(MotionSpecs.smoothSpring())
                            .padding(horizontal = 14.dp, vertical = 12.dp),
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
                                        fontFamily = mono,
                                        color = tema.colorPeligro,
                                        fontSize = 12.5.sp,
                                    )
                                    TextButton(onClick = onNuevoScramble) {
                                        Text(
                                            textoApp(R.string.practica_reintentar_17965, "Reintentar"),
                                            fontFamily = mono,
                                            fontWeight = FontWeight.Bold,
                                            color = tema.acento,
                                        )
                                    }
                                }
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    CircularProgressIndicator(strokeWidth = 2.dp, color = tema.acento, modifier = Modifier.width(15.dp).height(15.dp))
                                    Text(
                                        textoApp(R.string.practica_preparando_mezcla_e8da3, "Preparando mezcla…"),
                                        fontFamily = mono,
                                        color = tema.textoSecundario,
                                        fontSize = 12.5.sp,
                                    )
                                }
                            }
                        } else {
                            AnimatedContent(
                                targetState = state.scrambleActual,
                                transitionSpec = {
                                    fadeIn(tween(150)).togetherWith(fadeOut(tween(110)))
                                },
                                label = "scrambleOneDarkTransition",
                            ) { scrambleText ->
                                val scrollMod = if (expandido && esMezclaLarga) {
                                    Modifier.heightIn(max = 120.dp).verticalScroll(rememberScrollState())
                                } else {
                                    Modifier
                                }
                                val styledScramble = remember(scrambleText, tema) {
                                    colorearScrambleOneDark(scrambleText, tema)
                                }
                                Box(modifier = scrollMod) {
                                    SelectionContainer {
                                        Text(
                                            text = styledScramble,
                                            style = ajustes.fuenteScramble.textStyle(
                                                sizeSp = tamanoScrambleSp,
                                                weightOverride = if (ajustes.fuenteScramble.id == "predeterminado") FontWeight.SemiBold else null,
                                                monoFontOverride = mono,
                                            ),
                                            textAlign = TextAlign.Center,
                                            lineHeight = (tamanoScrambleSp * 1.34f).sp,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else if (sesion.tiempos.isNotEmpty()) {
                    Box(Modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp).border(1.dp, tema.linea)) {
                        RecientesTerminal(state = state)
                    }
                }
            }

            // Hueco central medido a ancho completo para el visor del cronómetro (0 px de salto)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .onGloballyPositioned { coords ->
                        val pos = coords.positionInRoot() - rootTopLeft
                        terminalSlotRect = Rect(
                            left = pos.x,
                            top = pos.y,
                            right = pos.x + coords.size.width,
                            bottom = pos.y + coords.size.height,
                        )
                    },
            )

            // Paneles inferiores flotantes (0 dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .background(tema.superficie)
                    .border(1.dp, tema.linea)
                    .then(if (resumenDesplazable && !enCurso) Modifier.heightIn(max = altoResumen).verticalScroll(rememberScrollState()) else Modifier)
                    .then(
                        if (!enCurso) Modifier.clickable(interactionSource = bottomBlocker, indication = null, onClick = {})
                        else Modifier,
                    ),
            ) {
                if (ajustes.mostrarScramble && sesion.tiempos.isNotEmpty()) {
                    RecientesTerminal(state = state)
                    Box(Modifier.fillMaxWidth().height(1.dp).background(tema.linea))
                }
                ConsolaMetricasTerminal(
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
        AlertDialog(
            onDismissRequest = { borrarId = null },
            title = { Text(textoApp(R.string.practica_eliminar_ultimo_tiempo_fcddd, "Eliminar último tiempo")) },
            confirmButton = {
                TextButton(onClick = { borrarId = null; onBorrarUltimo(idPorBorrar) }) {
                    Text(textoApp(R.string.practica_eliminar_5b5c9, "Eliminar"), color = tema.colorPeligro)
                }
            },
            dismissButton = {
                TextButton(onClick = { borrarId = null }) {
                    Text(textoApp(R.string.practica_cancelar_84760, "Cancelar"))
                }
            },
        )
    }
}

@Composable
private fun RecientesTerminal(
    state: RubikUiState,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val mono = LocalMonoFont.current
    val tiempos = remember(state.sesionActual.tiempos) { state.sesionActual.tiempos.takeLast(5) }
    if (tiempos.isEmpty()) return
    val (mejores, peores) = remember(tiempos) { identificarMejorYPeorRecientes(tiempos) }
    val desplazable = recientesDesplazables()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(tema.superficie)
            .then(if (desplazable) Modifier.horizontalScroll(rememberScrollState()) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tiempos.asReversed().forEachIndexed { index, tiempo ->
            if (index > 0) {
                Box(Modifier.width(1.dp).fillMaxHeight().background(tema.terminalDivisorSuave))
            }
            val esMejor = tiempo.id in mejores
            val esPeor = tiempo.id in peores
            val color = when {
                tiempo.penalizacion == PenalizacionTiempo.DNF -> tema.colorPeligro
                esPeor -> tema.colorPeligro
                esMejor -> tema.colorMejor
                tiempo.penalizacion == PenalizacionTiempo.MAS_DOS -> tema.colorMasDos
                else -> tema.terminalTextoCodigo
            }
            Box(
                modifier = (if (desplazable) Modifier.width(88.dp) else Modifier.weight(1f))
                    .padding(horizontal = 4.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center,
            ) {
                TextoAjustado(
                    text = tiempoCompactoCronometro(tiempo.texto(largo = false)),
                    color = color,
                    fontSize = 14.5f,
                    fontWeight = if (esMejor) FontWeight.Bold else FontWeight.Medium,
                    fontFamily = mono,
                )
            }
        }
    }
}

@Composable
private fun ConsolaMetricasTerminal(
    state: RubikUiState,
    expandido: Boolean,
    onToggle: () -> Unit,
) {
    val tema = LocalTemaApp.current
    val mono = LocalMonoFont.current
    val tiempos = state.sesionActual.tiempos
    val estadoResumen = if (expandido) {
        textoApp(R.string.timer_a11y_expanded, "Expandido")
    } else {
        textoApp(R.string.timer_a11y_collapsed, "Contraído")
    }

    val metricasBase = remember(tiempos) {
        listOf(
            textoApp(R.string.practica_solves_a3b22, "Solves") to "${tiempos.size}",
            textoApp(R.string.practica_media_3b563, "Media") to formatoPromedio(mediaTotal(tiempos)),
            textoApp(R.string.practica_mejor_d802d, "Mejor") to (mejorTiempo(tiempos)?.texto(largo = false) ?: "—"),
            textoApp(R.string.practica_peor_ea991, "Peor") to (peorTiempo(tiempos)?.texto(largo = false) ?: "—"),
        )
    }
    val metricasExtra = remember(tiempos) {
        listOf(
            "Mo3" to formatoPromedio(mo3(tiempos)),
            "Ao5" to formatoPromedio(avg(tiempos, 5)),
            "Ao12" to formatoPromedio(avg(tiempos, 12)),
            "Ao50" to formatoPromedio(avg(tiempos, 50)),
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(tema.superficie)
            .semantics { stateDescription = estadoResumen }
            .clickable(onClick = onToggle)
            .animateContentSize(MotionSpecs.smoothSpring()),
    ) {
        FilaMetricasTerminal(metricasBase, esExtra = false, expandirIndicador = if (expandido) "−" else "+")
        AnimatedVisibility(
            visible = expandido,
            enter = fadeIn(tween(180)) + expandVertically(MotionSpecs.smoothSpring()),
            exit = fadeOut(tween(140)) + shrinkVertically(MotionSpecs.smoothSpring()),
        ) {
            Column {
                Box(Modifier.fillMaxWidth().height(1.dp).background(tema.terminalDivisorSuave))
                FilaMetricasTerminal(metricasExtra, esExtra = true, expandirIndicador = null)
            }
        }
    }
}

@Composable
private fun FilaMetricasTerminal(
    metricas: List<Pair<String, String>>,
    esExtra: Boolean,
    expandirIndicador: String?,
) {
    val tema = LocalTemaApp.current
    val mono = LocalMonoFont.current
    val escala = escalaMetricasCronometro()
    val porFila = if (cronometroEnDosColumnas()) 2 else 4
    val labelMejor = textoApp(R.string.practica_mejor_d802d, "Mejor")
    val labelPeor = textoApp(R.string.practica_peor_ea991, "Peor")
    val labelMedia = textoApp(R.string.practica_media_3b563, "Media")

    Column {
        metricas.chunked(porFila).forEachIndexed { filaIdx, fila ->
            if (filaIdx > 0) {
                Box(Modifier.fillMaxWidth().height(1.dp).background(tema.terminalDivisorSuave))
            }
            Box(Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                    fila.forEachIndexed { colIdx, (titulo, valor) ->
                        if (colIdx > 0) {
                            Box(Modifier.width(1.dp).fillMaxHeight().background(tema.terminalDivisorSuave))
                        }
                        val valorColor = when {
                            valor == "—" -> tema.textoTerciario
                            esExtra -> tema.terminalPurpura
                            titulo == labelMejor -> tema.colorMejor
                            titulo == labelPeor -> tema.colorPeligro
                            titulo == labelMedia -> tema.acento
                            else -> tema.texto
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 4.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = titulo.uppercase(),
                                fontFamily = mono,
                                fontSize = (9.5f * escala).sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.7.sp,
                                color = tema.textoSecundario,
                                maxLines = 1,
                            )
                            TextoAjustado(
                                text = tiempoCompactoCronometro(valor),
                                color = valorColor,
                                fontSize = 17f * escala,
                                fontWeight = FontWeight.Bold,
                                fontFamily = mono,
                            )
                        }
                    }
                }
                if (filaIdx == 0 && expandirIndicador != null) {
                    Text(
                        text = expandirIndicador,
                        fontFamily = mono,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = tema.textoTerciario,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 4.dp, end = 6.dp),
                    )
                }
            }
        }
    }
}
