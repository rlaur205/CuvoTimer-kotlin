package org.example.project.ui.cronometro

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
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
import org.example.project.model.AjustesConfig
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.PuzzleCatalog
import org.example.project.platform.textoApp
import org.example.project.theme.FuenteMonoCuvo
import org.example.project.theme.FuenteTicket
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.colorMasDos
import org.example.project.ui.components.MotionSpecs
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.ticket.TicketBarcodeDecorativo
import org.example.project.ui.ticket.TicketBotonBoletoCine
import org.example.project.ui.ticket.colorearScrambleTicket
import org.example.project.ui.ticket.crearPathBoletoPerforadoHorizontal
import org.example.project.ui.ticket.fondoTicket
import org.example.project.ui.ticket.tarjetaBoletoCine
import org.example.project.ui.ticket.tarjetaBoletoDosPartes
import org.example.project.ui.ticket.tarjetaBoletoPerforado
import org.example.project.ui.ticket.ticketBorde
import org.example.project.ui.ticket.ticketFucsia
import org.example.project.ui.ticket.ticketFucsiaFondo
import org.example.project.ui.ticket.ticketIndigo
import org.example.project.ui.ticket.ticketNaranja
import org.example.project.ui.ticket.ticketOro
import org.example.project.ui.ticket.ticketOroFondo
import org.example.project.ui.ticket.ticketSombra
import org.example.project.ui.ticket.ticketTalon
import org.example.project.ui.ticket.ticketTeal
import org.example.project.ui.ticket.ticketTealFondo
import org.example.project.ui.ticket.ticketTextoContraste
import org.example.project.ui.ticket.ticketVioleta
import org.example.project.viewmodel.EstadoScramble
import org.example.project.viewmodel.RubikUiState

/**
 * Cronómetro en diseño Ticket (Pase / Boleto Coleccionable):
 * - Cabecera con talón de categoría en boleto de cine + 3 sellos de entrada.
 * - Mezcla en pase perforado horizontal de dos partes (talón índigo + cuerpo nítido).
 * - Tira de 5 talones de cine (arriba si mostrarScramble == false, abajo si == true).
 * - Marcador inferior en pase perforado con talón desglosable para Mo3/Ao5/Ao12/Ao50.
 */
@Composable
internal fun TicketCronometro(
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
    val mono = FuenteMonoCuvo
    val ajustes = state.ajustes
    val sesion = state.sesionActual
    val enCurso = state.timerState.enCurso
    val scrambleListo = state.estadoScramble == EstadoScramble.LISTO && state.scrambleActual.isNotEmpty()

    var borrarId by remember { mutableStateOf<String?>(null) }
    var expandido by remember { mutableStateOf(false) }

    val tamanoScrambleSp = ajustes.tamanoScramble.tamanoFuenteAjustado(sesion.categoria)
    val esMezclaLarga = PuzzleCatalog.esMezclaLarga(sesion.categoria)
    val mejorId = remember(sesion.tiempos) { mejorTiempo(sesion.tiempos)?.id }

    var rootTopLeft by remember { mutableStateOf(Offset.Zero) }
    var ticketSlotRect by remember { mutableStateOf<Rect?>(null) }
    val chromeAlpha by animateFloatAsState(
        targetValue = if (enCurso) 0f else 1f,
        animationSpec = tween(180),
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .fondoTicket(tema, intentoActivo = enCurso)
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
            gestosHabilitados = scrambleListo || state.timerState.estaCorriendo,
            terminalFrameRect = ticketSlotRect,
            terminalFrameAlpha = chromeAlpha,
            mostrarRecordPersonal = state.resultadoCronometro?.id?.let { it == mejorId } == true,
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (dockBottomPadding > 0.dp) Modifier.navigationBarsPadding().padding(bottom = dockBottomPadding) else Modifier),
        ) {
            val topBlocker = remember { MutableInteractionSource() }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp)
                    .graphicsLayer { alpha = chromeAlpha }
                    .then(
                        if (!enCurso) Modifier.clickable(interactionSource = topBlocker, indication = null, onClick = {})
                        else Modifier,
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .tarjetaBoletoCine(
                                fondo = tema.ticketNaranja,
                                borde = tema.ticketBorde,
                                sombra = tema.ticketSombra,
                                muesca = 4.5.dp,
                                grosorBorde = 1.dp,
                                offsetSombraX = 1.5.dp,
                                offsetSombraY = 2.5.dp,
                                mostrarPerforacionPunto = tema.ticketTextoContraste(tema.ticketNaranja).copy(alpha = 0.45f),
                            )
                            .padding(start = 11.dp, end = 14.dp, top = 5.dp, bottom = 5.dp),
                    ) {
                        Text(
                            text = sesion.categoria.uppercase(),
                            fontFamily = FuenteTicket,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            letterSpacing = 0.8.sp,
                            color = tema.ticketTextoContraste(tema.ticketNaranja),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = sesion.nombre,
                        fontFamily = FuenteTicket,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        letterSpacing = 0.4.sp,
                        color = tema.texto,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TicketBotonBoletoCine(
                        icon = AppIcons.Trophy,
                        contentDescription = textoApp(R.string.practica_competir_42506, "Competir"),
                        colorFondo = tema.ticketOro,
                        colorIcono = tema.ticketTextoContraste(tema.ticketOro),
                        enabled = !enCurso,
                        onClick = onCompetencia,
                    )
                    val ultimoId = sesion.tiempos.lastOrNull()?.id
                    TicketBotonBoletoCine(
                        icon = AppIcons.Trash,
                        contentDescription = textoApp(R.string.practica_eliminar_ultimo_tiempo_fcddd, "Eliminar último tiempo"),
                        colorFondo = tema.ticketFucsia,
                        colorIcono = tema.ticketTextoContraste(tema.ticketFucsia),
                        enabled = ultimoId != null && !enCurso,
                        onClick = { if (ultimoId != null) borrarId = ultimoId },
                    )
                    DiagramaAnclado(state, scrambleListo && !enCurso) { abrir ->
                        TicketBotonBoletoCine(
                            icon = AppIcons.CubeDiagram,
                            contentDescription = textoApp(R.string.practica_ver_diagrama_f8752, "Ver diagrama"),
                            colorFondo = tema.ticketIndigo,
                            colorIcono = tema.ticketTextoContraste(tema.ticketIndigo),
                            enabled = scrambleListo && !enCurso,
                            onClick = abrir,
                        )
                    }
                }
            }

            if (ajustes.mostrarScramble) {
                val scrambleBlocker = remember { MutableInteractionSource() }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 6.dp)
                        .height(IntrinsicSize.Min)
                        .graphicsLayer { alpha = chromeAlpha }
                        .then(
                            if (!enCurso) Modifier.clickable(interactionSource = scrambleBlocker, indication = null, onClick = {})
                            else Modifier,
                        )
                        .tarjetaBoletoDosPartes(
                            colorTalon = tema.ticketIndigo,
                            colorCuerpo = tema.superficie,
                            colorBorde = tema.ticketBorde,
                            colorSombra = tema.ticketSombra,
                            ratioTalon = 0.09f,
                            radio = 12.dp,
                            muesca = 5.dp,
                            grosorBorde = 1.2.dp,
                            offsetSombraX = 1.5.dp,
                            offsetSombraY = 3.dp,
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.09f)
                            .fillMaxHeight()
                            .padding(vertical = 12.dp, horizontal = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        TicketBarcodeDecorativo(
                            color = tema.ticketTextoContraste(tema.ticketIndigo).copy(alpha = 0.85f),
                            vertical = true,
                            modifier = Modifier
                                .width(10.dp)
                                .height(36.dp),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        when (state.estadoScramble) {
                            EstadoScramble.LISTO -> {
                                val scrollScramble = rememberScrollState()
                                SelectionContainer(
                                    Modifier
                                        .heightIn(max = if (esMezclaLarga) 128.dp else 110.dp)
                                        .verticalScroll(scrollScramble),
                                ) {
                                    Text(
                                        text = colorearScrambleTicket(state.scrambleActual, tema),
                                        textAlign = TextAlign.Center,
                                        style = ajustes.fuenteScramble.textStyle(
                                            sizeSp = tamanoScrambleSp,
                                            weightOverride = FontWeight.Bold,
                                            monoFontOverride = mono,
                                        ).copy(lineHeight = (tamanoScrambleSp * 1.38f).sp),
                                    )
                                }
                            }
                            EstadoScramble.ERROR -> Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = textoApp(R.string.practica_no_se_pudo_generar_la_mezcla_92453, "No se pudo generar la mezcla."),
                                    fontFamily = mono,
                                    fontSize = 12.sp,
                                    color = tema.colorPeligro,
                                )
                                TextButton(onClick = onNuevoScramble) {
                                    Text(
                                        text = textoApp(R.string.practica_reintentar_17965, "Reintentar").uppercase(),
                                        fontFamily = FuenteTicket,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = tema.ticketIndigo,
                                    )
                                }
                            }
                            EstadoScramble.PREPARANDO -> Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = tema.ticketIndigo,
                                )
                                Text(
                                    text = textoApp(R.string.practica_preparando_mezcla_e8da3, "Preparando mezcla…"),
                                    fontFamily = mono,
                                    fontSize = 12.sp,
                                    color = tema.textoSecundario,
                                )
                            }
                        }
                    }
                }
            } else if (sesion.tiempos.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 12.dp)
                        .graphicsLayer { alpha = chromeAlpha },
                ) {
                    RecientesTicketTalones(state = state, mejorId = mejorId)
                }
            }

            // Escenario central del cronómetro con contorno sutil de pase perforado
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .onGloballyPositioned { coords ->
                        val rect = coords.boundsInParent()
                        val rootOffset = coords.positionInRoot()
                        val localLeft = rootOffset.x - rootTopLeft.x
                        val localTop = rootOffset.y - rootTopLeft.y
                        ticketSlotRect = Rect(
                            left = localLeft,
                            top = localTop,
                            right = localLeft + rect.width,
                            bottom = localTop + rect.height,
                        )
                    }
                    .drawBehind {
                        if (chromeAlpha <= 0.02f) return@drawBehind
                        val strokeColor = tema.ticketBorde.copy(alpha = 0.36f * chromeAlpha)
                        val dash = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx()), 0f)
                        val path = crearPathBoletoPerforadoHorizontal(
                            size = size,
                            radiusPx = 16.dp.toPx(),
                            notchPx = 8.dp.toPx(),
                            notchRatioY = 0.5f,
                        )
                        drawPath(
                            path = path,
                            color = strokeColor,
                            style = Stroke(width = 1.1.dp.toPx(), pathEffect = dash),
                        )
                    },
            ) {
                if (chromeAlpha > 0.05f) {
                    TicketBarcodeDecorativo(
                        color = tema.ticketBorde.copy(alpha = 0.24f * chromeAlpha),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 14.dp)
                            .width(96.dp)
                            .height(10.dp),
                    )
                }
            }

            // Bloque inferior: 5 talones recientes (si scramble activo) + pase perforado de estadísticas
            val bottomBlocker = remember { MutableInteractionSource() }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 10.dp)
                    .graphicsLayer { alpha = chromeAlpha }
                    .then(
                        if (!enCurso) Modifier.clickable(interactionSource = bottomBlocker, indication = null, onClick = {})
                        else Modifier,
                    ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (ajustes.mostrarScramble && sesion.tiempos.isNotEmpty()) {
                    RecientesTicketTalones(state = state, mejorId = mejorId)
                }

                val contentCol: @Composable () -> Unit = {
                    val stats = sesion.tiempos
                    val peorId = remember(stats) { peorTiempo(stats)?.id }
                    val media = remember(stats) { formatoPromedio(mediaTotal(stats)) }
                    val mejor = remember(stats, mejorId) { stats.firstOrNull { it.id == mejorId }?.texto(largo = true) ?: "—" }
                    val peor = remember(stats, peorId) { stats.firstOrNull { it.id == peorId }?.texto(largo = true) ?: "—" }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .tarjetaBoletoPerforado(
                                fondo = tema.superficie,
                                borde = tema.ticketBorde,
                                sombra = tema.ticketSombra,
                                radio = 14.dp,
                                muesca = 6.5.dp,
                                ratioCorteY = if (expandido) 0.50f else 0f,
                                mostrarPerforacion = expandido,
                                colorPerforacion = tema.ticketBorde.copy(alpha = 0.6f),
                                grosorBorde = 1.2.dp,
                                offsetSombraX = 1.5.dp,
                                offsetSombraY = 3.5.dp,
                            )
                            .clickable(
                                enabled = !enCurso,
                                role = Role.Button,
                                onClick = { expandido = !expandido },
                            )
                            .animateContentSize(MotionSpecs.snappySpring())
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SlotPaseTicket(
                                titulo = textoApp(R.string.practica_solves_a3b22, "Solves"),
                                valor = stats.size.toString(),
                                colorAcento = tema.ticketOro,
                                modifier = Modifier.weight(1f),
                            )
                            DivisorVerticalTicket()
                            SlotPaseTicket(
                                titulo = textoApp(R.string.practica_media_3b563, "Media"),
                                valor = media,
                                colorAcento = tema.ticketIndigo,
                                modifier = Modifier.weight(1f),
                            )
                            DivisorVerticalTicket()
                            SlotPaseTicket(
                                titulo = textoApp(R.string.practica_mejor_d802d, "Mejor"),
                                valor = mejor,
                                colorAcento = tema.ticketTeal,
                                modifier = Modifier.weight(1f),
                            )
                            DivisorVerticalTicket()
                            SlotPaseTicket(
                                titulo = textoApp(R.string.practica_peor_ea991, "Peor"),
                                valor = peor,
                                colorAcento = tema.ticketFucsia,
                                modifier = Modifier.weight(1f),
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
                                    .background(tema.ticketTalon.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
                                    .padding(vertical = 6.dp)
                                    .height(IntrinsicSize.Min),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                SlotPaseTicket(
                                    titulo = "MO3",
                                    valor = formatoPromedio(mo3(stats)),
                                    colorAcento = tema.ticketVioleta,
                                    modifier = Modifier.weight(1f),
                                )
                                DivisorVerticalTicket()
                                SlotPaseTicket(
                                    titulo = "AO5",
                                    valor = formatoPromedio(avg(stats, 5)),
                                    colorAcento = tema.ticketIndigo,
                                    modifier = Modifier.weight(1f),
                                )
                                DivisorVerticalTicket()
                                SlotPaseTicket(
                                    titulo = "AO12",
                                    valor = formatoPromedio(avg(stats, 12)),
                                    colorAcento = tema.ticketNaranja,
                                    modifier = Modifier.weight(1f),
                                )
                                DivisorVerticalTicket()
                                SlotPaseTicket(
                                    titulo = "AO50",
                                    valor = formatoPromedio(avg(stats, 50)),
                                    colorAcento = tema.ticketTeal,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }

                if (resumenDesplazable && expandido) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = altoResumen)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        contentCol()
                    }
                } else {
                    contentCol()
                }
            }
        }
    }

    borrarId?.let { id ->
        AlertDialog(
            onDismissRequest = { borrarId = null },
            shape = RoundedCornerShape(16.dp),
            containerColor = tema.superficie,
            title = {
                Text(
                    textoApp(R.string.practica_eliminar_tiempo_b9cf2, "Eliminar tiempo"),
                    fontFamily = FuenteTicket,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = tema.texto,
                )
            },
            text = {
                val objetivo = sesion.tiempos.firstOrNull { it.id == id }
                if (objetivo != null) {
                    Text(objetivo.texto(largo = true), fontFamily = mono, color = tema.textoSecundario)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onBorrarUltimo(id)
                        borrarId = null
                    },
                ) {
                    Text(
                        textoApp(R.string.practica_eliminar_5b5c9, "Eliminar").uppercase(),
                        fontFamily = FuenteTicket,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = tema.colorPeligro,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { borrarId = null }) {
                    Text(
                        textoApp(R.string.practica_cancelar_84760, "Cancelar").uppercase(),
                        fontFamily = FuenteTicket,
                        fontSize = 16.sp,
                        color = tema.textoSecundario,
                    )
                }
            },
        )
    }
}

@Composable
private fun DivisorVerticalTicket() {
    val tema = LocalTemaApp.current
    Box(
        modifier = Modifier
            .width(1.dp)
            .fillMaxHeight()
            .padding(vertical = 4.dp)
            .background(tema.ticketBorde.copy(alpha = 0.45f)),
    )
}

@Composable
private fun RecientesTicketTalones(
    state: RubikUiState,
    mejorId: String?,
) {
    val tema = LocalTemaApp.current
    val mono = FuenteMonoCuvo
    val recientes = state.sesionActual.tiempos.takeLast(5)
    val mejorRecienteId = remember(recientes) { mejorTiempo(recientes)?.id }
    val peorRecienteId = remember(recientes) { peorTiempo(recientes)?.id }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        recientes.forEach { t ->
            val esMejor = t.id == mejorRecienteId || t.id == mejorId
            val esPeor = t.id == peorRecienteId && !esMejor
            val colorBorde = when {
                esMejor -> tema.ticketTeal
                esPeor || t.penalizacion == PenalizacionTiempo.DNF -> tema.ticketFucsia
                t.penalizacion == PenalizacionTiempo.MAS_DOS -> tema.colorMasDos
                else -> tema.ticketBorde
            }
            val fondo = when {
                esMejor -> tema.ticketTealFondo
                esPeor || t.penalizacion == PenalizacionTiempo.DNF -> tema.ticketFucsiaFondo
                t.penalizacion == PenalizacionTiempo.MAS_DOS -> tema.ticketOroFondo
                else -> tema.superficie
            }
            val colorTexto = when {
                esMejor -> tema.ticketTeal
                esPeor || t.penalizacion == PenalizacionTiempo.DNF -> tema.ticketFucsia
                t.penalizacion == PenalizacionTiempo.MAS_DOS -> tema.colorMasDos
                else -> tema.texto
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .tarjetaBoletoCine(
                        fondo = fondo,
                        borde = colorBorde,
                        sombra = tema.ticketSombra,
                        muesca = 4.5.dp,
                        grosorBorde = 1.2.dp,
                        offsetSombraX = 1.dp,
                        offsetSombraY = 2.dp,
                    )
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    text = t.texto(largo = false),
                    style = TextStyle(
                        fontFamily = mono,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = colorTexto,
                        textAlign = TextAlign.Center,
                        fontFeatureSettings = "tnum",
                    ),
                    maxLines = 1,
                    softWrap = false,
                    autoSize = TextAutoSize.StepBased(
                        minFontSize = 10.5.sp,
                        maxFontSize = 15.sp,
                    ),
                )
            }
        }
    }
}

@Composable
private fun SlotPaseTicket(
    titulo: String,
    valor: String,
    colorAcento: Color,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val mono = FuenteMonoCuvo
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Box(
            modifier = Modifier
                .width(18.dp)
                .height(3.dp)
                .background(colorAcento, RoundedCornerShape(1.5.dp)),
        )
        BasicText(
            text = valor,
            style = TextStyle(
                fontFamily = mono,
                fontWeight = FontWeight.Black,
                fontSize = 20.sp,
                color = tema.texto,
                textAlign = TextAlign.Center,
                fontFeatureSettings = "tnum",
            ),
            maxLines = 1,
            softWrap = false,
            autoSize = TextAutoSize.StepBased(
                minFontSize = 12.sp,
                maxFontSize = 20.sp,
            ),
        )
        Text(
            text = titulo.uppercase(),
            fontFamily = FuenteTicket,
            fontWeight = FontWeight.Bold,
            fontSize = 11.5.sp,
            letterSpacing = 0.6.sp,
            color = colorAcento,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
