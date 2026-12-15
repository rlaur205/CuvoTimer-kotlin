package org.example.project.ui.cronometro

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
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
import org.example.project.ui.components.tactilePressScale
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.ticket.TicketBarcodeDecorativo
import org.example.project.ui.ticket.colorearScrambleTicket
import org.example.project.ui.ticket.crearPathBoletoDentado
import org.example.project.ui.ticket.crearPathBoletoPerforadoHorizontal
import org.example.project.ui.ticket.crearPathTiraRifaHorizontal
import org.example.project.ui.ticket.fondoTicket
import org.example.project.ui.ticket.reciboDentadoDoble
import org.example.project.ui.ticket.tarjetaBoletoDentado
import org.example.project.ui.ticket.tarjetaBoletoPerforado
import org.example.project.ui.ticket.ticketBorde
import org.example.project.ui.ticket.ticketCoral
import org.example.project.ui.ticket.ticketCoralFondo
import org.example.project.ui.ticket.ticketHeroIndigo
import org.example.project.ui.ticket.ticketIndigo
import org.example.project.ui.ticket.ticketOro
import org.example.project.ui.ticket.ticketOroFondo
import org.example.project.ui.ticket.ticketSombra
import org.example.project.ui.ticket.ticketTalon
import org.example.project.ui.ticket.ticketTeal
import org.example.project.ui.ticket.ticketTealFondo
import org.example.project.ui.ticket.ticketTextoContraste
import org.example.project.ui.ticket.ticketVioleta
import org.example.project.ui.ticket.ticketNaranja
import org.example.project.viewmodel.EstadoScramble
import org.example.project.viewmodel.RubikUiState

/**
 * Cronómetro en diseño Ticket (Artefactos físicos de taquilla, sin parecido a Arcade):
 * - Cabecera unificada en boleto de control (talón coral + título + tira perforada de 3 cupones).
 * - Tira continua de rifa con extremos rasgados en zigzag para los 5 últimos tiempos.
 * - Hoja física de papel perforado (tractor-feed holes laterales) en el centro.
 * - Recibo térmico 2×2 itemizado con borde inferior dentado y talón desplegable.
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

        // Hoja física perforada (tractor-feed) dibujada DETRÁS de TimerArea para nunca tapar los dígitos
        val slotRect = ticketSlotRect
        if (slotRect != null && slotRect.width > 0f && slotRect.height > 0f && chromeAlpha > 0.02f) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = chromeAlpha },
            ) {
                translate(left = slotRect.left, top = slotRect.top) {
                    val slotSize = Size(slotRect.width, slotRect.height)
                    val paperPath = crearPathBoletoPerforadoHorizontal(
                        size = slotSize,
                        radiusPx = 14.dp.toPx(),
                        notchPx = 7.dp.toPx(),
                        notchRatioY = 0f,
                    )
                    translate(left = 1.5.dp.toPx(), top = 3.dp.toPx()) {
                        drawPath(paperPath, tema.ticketSombra)
                    }
                    drawPath(paperPath, tema.superficie)
                    drawPath(
                        paperPath,
                        tema.ticketBorde.copy(alpha = 0.60f),
                        style = Stroke(width = 1.1.dp.toPx()),
                    )

                    val marginX = 20.dp.toPx()
                    val dash = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 4.dp.toPx()), 0f)
                    val lineC = tema.ticketBorde.copy(alpha = 0.25f)
                    drawLine(lineC, Offset(marginX, 12.dp.toPx()), Offset(marginX, slotSize.height - 12.dp.toPx()), 1.dp.toPx(), pathEffect = dash)
                    drawLine(lineC, Offset(slotSize.width - marginX, 12.dp.toPx()), Offset(slotSize.width - marginX, slotSize.height - 12.dp.toPx()), 1.dp.toPx(), pathEffect = dash)

                    val holeR = 2.6.dp.toPx()
                    val holeStep = 20.dp.toPx()
                    val holeFill = tema.fondo
                    val holeStroke = tema.ticketBorde.copy(alpha = 0.55f)
                    var hy = 18.dp.toPx()
                    while (hy <= slotSize.height - 18.dp.toPx()) {
                        drawCircle(holeFill, radius = holeR, center = Offset(10.dp.toPx(), hy))
                        drawCircle(holeStroke, radius = holeR, center = Offset(10.dp.toPx(), hy), style = Stroke(0.9.dp.toPx()))
                        drawCircle(holeFill, radius = holeR, center = Offset(slotSize.width - 10.dp.toPx(), hy))
                        drawCircle(holeStroke, radius = holeR, center = Offset(slotSize.width - 10.dp.toPx(), hy), style = Stroke(0.9.dp.toPx()))
                        hy += holeStep
                    }
                }
            }
        }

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
            // Cabecera en silueta real de boleto: talón Coral con muescas + cuerpo + 3 cupones con borde derecho dentado
            val topBlocker = remember { MutableInteractionSource() }
            val ultimoId = sesion.tiempos.lastOrNull()?.id
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 6.dp)
                    .height(50.dp)
                    .graphicsLayer { alpha = chromeAlpha }
                    .then(
                        if (!enCurso) Modifier.clickable(interactionSource = topBlocker, indication = null, onClick = {})
                        else Modifier,
                    )
                    .drawBehind {
                        val w = size.width
                        val h = size.height
                        val cr = 10.dp.toPx()
                        val nr = 4.dp.toPx()
                        val td = 4.5.dp.toPx()
                        val teeth = 4
                        val stepY = h / teeth
                        val leftStubX = 66.dp.toPx().coerceAtMost(w * 0.25f)
                        val rightStripX = (w - td - 126.dp.toPx()).coerceAtLeast(leftStubX + 40.dp.toPx())

                        val path = Path().apply {
                            moveTo(cr, 0f)
                            lineTo(leftStubX - nr, 0f)
                            arcTo(Rect(leftStubX - nr, -nr, leftStubX + nr, nr), 180f, -180f, false)
                            lineTo(rightStripX - nr, 0f)
                            arcTo(Rect(rightStripX - nr, -nr, rightStripX + nr, nr), 180f, -180f, false)
                            lineTo(w - td, 0f)
                            for (i in 0 until teeth) {
                                lineTo(w, (i + 0.5f) * stepY)
                                lineTo(w - td, (i + 1) * stepY)
                            }
                            lineTo(rightStripX + nr, h)
                            arcTo(Rect(rightStripX - nr, h - nr, rightStripX + nr, h + nr), 0f, -180f, false)
                            lineTo(leftStubX + nr, h)
                            arcTo(Rect(leftStubX - nr, h - nr, leftStubX + nr, h + nr), 0f, -180f, false)
                            lineTo(cr, h)
                            quadraticTo(0f, h, 0f, h - cr)
                            lineTo(0f, cr)
                            quadraticTo(0f, 0f, cr, 0f)
                            close()
                        }

                        translate(left = 1.5.dp.toPx(), top = 2.5.dp.toPx()) {
                            drawPath(path, tema.ticketSombra)
                        }
                        clipPath(path) {
                            drawRect(color = tema.ticketCoral, topLeft = Offset.Zero, size = Size(leftStubX, h))
                            drawRect(color = tema.superficie, topLeft = Offset(leftStubX, 0f), size = Size(rightStripX - leftStubX, h))
                            drawRect(color = tema.ticketTalon, topLeft = Offset(rightStripX, 0f), size = Size(w - rightStripX, h))
                            // Pequeño agujero físico de perforación en el talón izquierdo
                            drawCircle(
                                color = tema.fondo.copy(alpha = 0.85f),
                                radius = 2.2.dp.toPx(),
                                center = Offset(8.dp.toPx(), h / 2f),
                            )
                        }
                        val dash = PathEffect.dashPathEffect(floatArrayOf(2.5.dp.toPx(), 2.5.dp.toPx()), 0f)
                        drawLine(
                            color = tema.ticketBorde.copy(alpha = 0.65f),
                            start = Offset(leftStubX, nr + 2.dp.toPx()),
                            end = Offset(leftStubX, h - nr - 2.dp.toPx()),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = dash,
                        )
                        drawLine(
                            color = tema.ticketBorde.copy(alpha = 0.65f),
                            start = Offset(rightStripX, nr + 2.dp.toPx()),
                            end = Offset(rightStripX, h - nr - 2.dp.toPx()),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = dash,
                        )
                        drawPath(path, tema.ticketBorde, style = Stroke(width = 1.15.dp.toPx()))
                    },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Talón izquierdo Coral con categoría
                Box(
                    modifier = Modifier
                        .width(66.dp)
                        .fillMaxHeight()
                        .padding(start = 10.dp, end = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = sesion.categoria.uppercase(),
                        fontFamily = FuenteTicket,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        letterSpacing = 0.8.sp,
                        color = tema.ticketTextoContraste(tema.ticketCoral),
                        maxLines = 1,
                        softWrap = false,
                    )
                }

                // Nombre de sesión al centro
                Text(
                    text = sesion.nombre,
                    fontFamily = FuenteTicket,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
                    letterSpacing = 0.4.sp,
                    color = tema.texto,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp),
                )

                // Tira de 3 cupones perforados a la derecha hasta el borde dentado
                Row(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(end = 4.5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CuponAccionHeader(
                        icon = AppIcons.Trophy,
                        contentDescription = textoApp(R.string.practica_competir_42506, "Competir"),
                        tint = tema.ticketOro,
                        enabled = !enCurso,
                        onClick = onCompetencia,
                    )
                    DivisorPunteadoCupon()
                    CuponAccionHeader(
                        icon = AppIcons.Trash,
                        contentDescription = textoApp(R.string.practica_eliminar_ultimo_tiempo_fcddd, "Eliminar último tiempo"),
                        tint = tema.ticketCoral,
                        enabled = ultimoId != null && !enCurso,
                        onClick = { if (ultimoId != null) borrarId = ultimoId },
                    )
                    DivisorPunteadoCupon()
                    DiagramaAnclado(state, scrambleListo && !enCurso) { abrir ->
                        CuponAccionHeader(
                            icon = AppIcons.CubeDiagram,
                            contentDescription = textoApp(R.string.practica_ver_diagrama_f8752, "Ver diagrama"),
                            tint = tema.ticketIndigo,
                            enabled = scrambleListo && !enCurso,
                            onClick = abrir,
                        )
                    }
                }
            }

            if (ajustes.mostrarScramble) {
                val scrambleBlocker = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .padding(top = 6.dp)
                        .graphicsLayer { alpha = chromeAlpha }
                        .then(
                            if (!enCurso) Modifier.clickable(interactionSource = scrambleBlocker, indication = null, onClick = {})
                            else Modifier,
                        )
                        .reciboDentadoDoble(
                            fondo = tema.superficie,
                            borde = tema.ticketBorde,
                            sombra = tema.ticketSombra,
                            dientes = 22,
                            altoDiente = 4.dp,
                            franjaSuperior = tema.ticketIndigo,
                            grosorBorde = 1.1.dp,
                        )
                        .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    when (state.estadoScramble) {
                        EstadoScramble.LISTO -> {
                            val scrollScramble = rememberScrollState()
                            SelectionContainer(
                                Modifier
                                    .heightIn(max = if (esMezclaLarga) 124.dp else 106.dp)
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
            } else if (sesion.tiempos.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .padding(top = 10.dp)
                        .graphicsLayer { alpha = chromeAlpha },
                ) {
                    TiraRifaRecientesTicket(state = state, mejorId = mejorId)
                }
            }

            // Escenario central: mide su rectángulo y dibuja solo el barcode abajo (el papel va detrás de TimerArea)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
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
                    },
            ) {
                if (chromeAlpha > 0.05f) {
                    TicketBarcodeDecorativo(
                        color = tema.ticketBorde.copy(alpha = 0.34f * chromeAlpha),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 14.dp)
                            .width(104.dp)
                            .height(10.dp),
                    )
                }
            }

            // Bloque inferior: tira de rifa (si scramble activo) + recibo térmico 2×2 itemizado
            val bottomBlocker = remember { MutableInteractionSource() }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .padding(bottom = 10.dp)
                    .graphicsLayer { alpha = chromeAlpha }
                    .then(
                        if (!enCurso) Modifier.clickable(interactionSource = bottomBlocker, indication = null, onClick = {})
                        else Modifier,
                    ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (ajustes.mostrarScramble && sesion.tiempos.isNotEmpty()) {
                    TiraRifaRecientesTicket(state = state, mejorId = mejorId)
                }

                val contentCol: @Composable () -> Unit = {
                    val stats = sesion.tiempos
                    val peorId = remember(stats) { peorTiempo(stats)?.id }
                    val media = remember(stats) { formatoPromedio(mediaTotal(stats)) }
                    val mejor = remember(stats, mejorId) { stats.firstOrNull { it.id == mejorId }?.texto(largo = true) ?: "—" }
                    val peor = remember(stats, peorId) { stats.firstOrNull { it.id == peorId }?.texto(largo = true) ?: "—" }

                    val heroBg = tema.ticketHeroIndigo
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .drawBehind {
                                val toothH = 4.5.dp.toPx()
                                val nr = 6.dp.toPx()
                                val path = crearPathBoletoDentado(
                                    size = size,
                                    radiusPx = 14.dp.toPx(),
                                    teethCount = 22,
                                    toothHeightPx = toothH,
                                    sideNotchPx = nr,
                                    sideNotchRatioY = if (expandido) 0.50f else 0f,
                                )
                                translate(left = 1.5.dp.toPx(), top = 3.dp.toPx()) {
                                    drawPath(path, tema.ticketSombra)
                                }
                                if (expandido) {
                                    val splitY = size.height * 0.50f
                                    clipPath(path) {
                                        drawRect(color = heroBg, topLeft = Offset.Zero, size = Size(size.width, splitY))
                                        drawRect(color = tema.superficie, topLeft = Offset(0f, splitY), size = Size(size.width, size.height - splitY))
                                    }
                                    val dash = PathEffect.dashPathEffect(floatArrayOf(4.5.dp.toPx(), 3.5.dp.toPx()), 0f)
                                    drawLine(
                                        color = Color.White.copy(alpha = 0.50f),
                                        start = Offset(nr + 3.dp.toPx(), splitY),
                                        end = Offset(size.width - nr - 3.dp.toPx(), splitY),
                                        strokeWidth = 1.dp.toPx(),
                                        pathEffect = dash,
                                    )
                                } else {
                                    drawPath(path, heroBg)
                                }
                                drawPath(path, tema.ticketBorde, style = Stroke(width = 1.15.dp.toPx()))
                            }
                            .clickable(
                                enabled = !enCurso,
                                role = Role.Button,
                                onClick = { expandido = !expandido },
                            )
                            .animateContentSize(MotionSpecs.snappySpring()),
                    ) {
                        // Fila 1 (2×4): Solves, Media, Mejor, Peor sobre fondo Índigo Real
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min)
                                .padding(
                                    start = 8.dp,
                                    end = 8.dp,
                                    top = 10.dp,
                                    bottom = if (expandido) 10.dp else 14.dp,
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SlotBoletoCronometro(
                                titulo = textoApp(R.string.practica_solves_a3b22, "Solves"),
                                valor = stats.size.toString(),
                                colorTitulo = Color(0xFFFDE68A),
                                colorValor = Color.White,
                                modifier = Modifier.weight(1f),
                            )
                            DivisorVerticalBoleto(Color.White.copy(alpha = 0.22f))
                            SlotBoletoCronometro(
                                titulo = textoApp(R.string.practica_media_3b563, "Media"),
                                valor = media,
                                colorTitulo = Color(0xFF93C5FD),
                                colorValor = Color.White,
                                modifier = Modifier.weight(1f),
                            )
                            DivisorVerticalBoleto(Color.White.copy(alpha = 0.22f))
                            SlotBoletoCronometro(
                                titulo = textoApp(R.string.practica_mejor_d802d, "Mejor"),
                                valor = mejor,
                                colorTitulo = Color(0xFF6EE7B7),
                                colorValor = Color(0xFF4ADE80),
                                modifier = Modifier.weight(1f),
                            )
                            DivisorVerticalBoleto(Color.White.copy(alpha = 0.22f))
                            SlotBoletoCronometro(
                                titulo = textoApp(R.string.practica_peor_ea991, "Peor"),
                                valor = peor,
                                colorTitulo = Color(0xFFFDA4AF),
                                colorValor = Color(0xFFFF758F),
                                modifier = Modifier.weight(1f),
                            )
                        }

                        // Fila 2 (2×4 expandida): MO3, AO5, AO12, AO50 sobre papel blanco/carbón
                        AnimatedVisibility(
                            visible = expandido,
                            enter = fadeIn(tween(150)) + expandVertically(MotionSpecs.snappySpring()),
                            exit = fadeOut(tween(110)) + shrinkVertically(MotionSpecs.snappySpring()),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min)
                                    .padding(start = 8.dp, end = 8.dp, top = 10.dp, bottom = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                val mo3Str = formatoPromedio(mo3(stats))
                                val ao5Str = formatoPromedio(avg(stats, 5))
                                val ao12Str = formatoPromedio(avg(stats, 12))
                                val ao50Str = formatoPromedio(avg(stats, 50))
                                SlotBoletoCronometro(
                                    titulo = "MO3",
                                    valor = mo3Str,
                                    colorTitulo = tema.ticketVioleta,
                                    colorValor = if (mo3Str == "—") tema.textoTerciario else tema.texto,
                                    modifier = Modifier.weight(1f),
                                )
                                DivisorVerticalBoleto(tema.ticketBorde.copy(alpha = 0.30f))
                                SlotBoletoCronometro(
                                    titulo = "AO5",
                                    valor = ao5Str,
                                    colorTitulo = tema.ticketIndigo,
                                    colorValor = if (ao5Str == "—") tema.textoTerciario else tema.texto,
                                    modifier = Modifier.weight(1f),
                                )
                                DivisorVerticalBoleto(tema.ticketBorde.copy(alpha = 0.30f))
                                SlotBoletoCronometro(
                                    titulo = "AO12",
                                    valor = ao12Str,
                                    colorTitulo = tema.ticketNaranja,
                                    colorValor = if (ao12Str == "—") tema.textoTerciario else tema.texto,
                                    modifier = Modifier.weight(1f),
                                )
                                DivisorVerticalBoleto(tema.ticketBorde.copy(alpha = 0.30f))
                                SlotBoletoCronometro(
                                    titulo = "AO50",
                                    valor = ao50Str,
                                    colorTitulo = tema.ticketTeal,
                                    colorValor = if (ao50Str == "—") tema.textoTerciario else tema.texto,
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
private fun DivisorPunteadoCupon() {
    val tema = LocalTemaApp.current
    Canvas(
        modifier = Modifier
            .width(1.dp)
            .fillMaxHeight()
            .padding(vertical = 8.dp),
    ) {
        val dash = PathEffect.dashPathEffect(floatArrayOf(2.5.dp.toPx(), 2.5.dp.toPx()), 0f)
        drawLine(
            color = tema.ticketBorde.copy(alpha = 0.55f),
            start = Offset(0f, 0f),
            end = Offset(0f, size.height),
            strokeWidth = 1.dp.toPx(),
            pathEffect = dash,
        )
    }
}

@Composable
private fun CuponAccionHeader(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .width(42.dp)
            .fillMaxHeight()
            .tactilePressScale(0.90f, interactionSource)
            .alpha(if (enabled) 1f else 0.35f)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(19.dp),
        )
    }
}

@Composable
private fun DivisorVerticalBoleto(color: Color) {
    Box(
        modifier = Modifier
            .width(1.dp)
            .fillMaxHeight()
            .padding(vertical = 4.dp)
            .background(color),
    )
}

@Composable
private fun SlotBoletoCronometro(
    titulo: String,
    valor: String,
    colorTitulo: Color,
    colorValor: Color,
    modifier: Modifier = Modifier,
) {
    val mono = FuenteMonoCuvo
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = titulo.uppercase(),
            fontFamily = FuenteTicket,
            fontWeight = FontWeight.Bold,
            fontSize = 11.5.sp,
            letterSpacing = 0.7.sp,
            color = colorTitulo,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
        BasicText(
            text = valor,
            style = TextStyle(
                fontFamily = mono,
                fontWeight = FontWeight.Black,
                fontSize = 21.sp,
                color = colorValor,
                textAlign = TextAlign.Center,
                fontFeatureSettings = "tnum",
            ),
            maxLines = 1,
            softWrap = false,
            autoSize = TextAutoSize.StepBased(
                minFontSize = 12.sp,
                maxFontSize = 21.sp,
            ),
        )
    }
}

/**
 * Tira continua de boletos de rifa conectados para los 5 últimos tiempos:
 * extremos izquierdo y derecho rasgados en zigzag, sin separación entre boletos.
 */
@Composable
private fun TiraRifaRecientesTicket(
    state: RubikUiState,
    mejorId: String?,
) {
    val tema = LocalTemaApp.current
    val mono = FuenteMonoCuvo
    val recientes = state.sesionActual.tiempos.takeLast(5)
    val count = recientes.size.coerceAtLeast(1)
    val mejorRecienteId = remember(recientes) { mejorTiempo(recientes)?.id }
    val peorRecienteId = remember(recientes) { peorTiempo(recientes)?.id }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(38.dp)
            .drawBehind {
                val td = 4.dp.toPx()
                val nr = 3.5.dp.toPx()
                val path = crearPathTiraRifaHorizontal(
                    size = size,
                    teethPerSide = 4,
                    toothDepthPx = td,
                    segmentos = count,
                    notchRadiusPx = nr,
                )
                translate(left = 1.dp.toPx(), top = 2.5.dp.toPx()) {
                    drawPath(path, tema.ticketSombra)
                }
                val innerW = (size.width - td * 2f).coerceAtLeast(1f)
                clipPath(path) {
                    drawRect(color = tema.superficie, topLeft = Offset.Zero, size = size)
                    recientes.forEachIndexed { idx, t ->
                        val esMejor = t.id == mejorRecienteId || t.id == mejorId
                        val esPeor = t.id == peorRecienteId && !esMejor
                        val bg = when {
                            esMejor -> tema.ticketTealFondo
                            esPeor || t.penalizacion == PenalizacionTiempo.DNF -> tema.ticketCoralFondo
                            t.penalizacion == PenalizacionTiempo.MAS_DOS -> tema.ticketOroFondo
                            else -> null
                        }
                        if (bg != null) {
                            val left = if (idx == 0) 0f else td + innerW * (idx.toFloat() / count)
                            val right = if (idx == count - 1) size.width else td + innerW * ((idx + 1).toFloat() / count)
                            drawRect(color = bg, topLeft = Offset(left, 0f), size = Size(right - left, size.height))
                        }
                    }
                }
                val dash = PathEffect.dashPathEffect(floatArrayOf(2.5.dp.toPx(), 2.5.dp.toPx()), 0f)
                for (i in 1 until count) {
                    val x = td + innerW * (i.toFloat() / count)
                    drawLine(
                        color = tema.ticketBorde.copy(alpha = 0.45f),
                        start = Offset(x, nr + 2.dp.toPx()),
                        end = Offset(x, size.height - nr - 2.dp.toPx()),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dash,
                    )
                }
                drawPath(path, tema.ticketBorde, style = Stroke(width = 1.1.dp.toPx()))
            }
            .padding(horizontal = 4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            recientes.forEach { t ->
                val esMejor = t.id == mejorRecienteId || t.id == mejorId
                val esPeor = t.id == peorRecienteId && !esMejor
                val colorTexto = when {
                    esMejor -> tema.ticketTeal
                    esPeor || t.penalizacion == PenalizacionTiempo.DNF -> tema.ticketCoral
                    t.penalizacion == PenalizacionTiempo.MAS_DOS -> tema.colorMasDos
                    else -> tema.texto
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(horizontal = 3.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    BasicText(
                        text = t.texto(largo = false),
                        style = TextStyle(
                            fontFamily = mono,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = colorTexto,
                            textAlign = TextAlign.Center,
                            fontFeatureSettings = "tnum",
                        ),
                        maxLines = 1,
                        softWrap = false,
                        autoSize = TextAutoSize.StepBased(
                            minFontSize = 10.sp,
                            maxFontSize = 14.sp,
                        ),
                    )
                }
            }
        }
    }
}


