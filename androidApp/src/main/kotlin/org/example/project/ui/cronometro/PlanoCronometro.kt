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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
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
import org.example.project.domain.tiempoCompactoCronometro
import org.example.project.model.AjustesConfig
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.PuzzleCatalog
import org.example.project.platform.textoApp
import org.example.project.theme.FuenteMonoCuvo
import org.example.project.theme.FuentePlano
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.colorMasDos
import org.example.project.ui.components.MotionSpecs
import org.example.project.ui.icons.AppIcons
import org.example.project.ui.plano.PlanoBotonHerramienta
import org.example.project.ui.plano.colorearScramblePlano
import org.example.project.ui.plano.crearPathChaflan
import org.example.project.ui.plano.fondoPlano
import org.example.project.ui.plano.marcoCrucePlano
import org.example.project.ui.plano.placaChaflanPlano
import org.example.project.ui.plano.planoAmarillo
import org.example.project.ui.plano.planoBorde
import org.example.project.ui.plano.planoBordeSuave
import org.example.project.ui.plano.planoCian
import org.example.project.ui.plano.planoCoral
import org.example.project.ui.plano.planoEsmeralda
import org.example.project.ui.plano.planoHeroFondo
import org.example.project.ui.plano.planoLila
import org.example.project.ui.plano.planoNaranja
import org.example.project.ui.plano.planoSuperficieProfunda
import org.example.project.viewmodel.EstadoScramble
import org.example.project.viewmodel.RubikUiState

/**
 * Cronómetro en diseño Plano (Cianotipo Prusiano / Papel Milimetrado CAD):
 * - Cabecera cajetín arquitectónico con bloque cianotipo de categoría, sesión y 3 botones chaflanados.
 * - Scramble dentro de retícula CAD con líneas de extensión y escuadras.
 * - Escenario central con retícula arquitectónica prolongada, escuadras bicolores y línea de cota inferior.
 * - Regla calibrada de últimos 5 tiempos (arriba si scramble oculto, abajo si scramble visible).
 * - Cuadro de cotas 2×4 chaflanado (Fila 1 cianotipo hero + Fila 2 expandible).
 */
@Composable
internal fun PlanoCronometro(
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

    var rootTopLeft by remember { mutableStateOf(Offset.Zero) }
    var planoSlotRect by remember { mutableStateOf<Rect?>(null) }
    val chromeAlpha by animateFloatAsState(
        targetValue = if (enCurso) 0f else 1f,
        animationSpec = tween(180),
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .fondoPlano(tema, intentoActivo = enCurso)
            .onGloballyPositioned { coords ->
                rootTopLeft = coords.positionInRoot()
            },
    ) {
        val resumenDesplazable = cronometroEnDosColumnas() || maxHeight < 560.dp
        val altoResumen = maxHeight * if (resumenDesplazable) .30f else .42f

        // Retícula CAD del escenario central dibujada DETRÁS de TimerArea
        val slotRect = planoSlotRect
        if (slotRect != null && slotRect.width > 0f && slotRect.height > 0f && chromeAlpha > 0.02f) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = chromeAlpha },
            ) {
                translate(left = slotRect.left, top = slotRect.top) {
                    val w = slotRect.width
                    val h = slotRect.height
                    val ov = 10.dp.toPx()
                    val esc = 20.dp.toPx()
                    val bw = 1.35.dp.toPx()
                    val ew = 3.dp.toPx()
                    val ins = 4.dp.toPx()
                    val escIn = esc * 0.55f
                    val ewIn = 1.dp.toPx()

                    drawRect(
                        color = tema.superficie.copy(alpha = if (tema.esOscuro) 0.55f else 0.72f),
                        topLeft = Offset.Zero,
                        size = Size(w, h),
                    )

                    // Líneas de extensión arquitectónicas
                    drawLine(tema.planoBorde.copy(alpha = 0.85f), Offset(-ov, 0f), Offset(w + ov, 0f), strokeWidth = bw)
                    drawLine(tema.planoBorde.copy(alpha = 0.85f), Offset(-ov, h), Offset(w + ov, h), strokeWidth = bw)
                    drawLine(tema.planoBorde.copy(alpha = 0.85f), Offset(0f, -ov), Offset(0f, h + ov), strokeWidth = bw)
                    drawLine(tema.planoBorde.copy(alpha = 0.85f), Offset(w, -ov), Offset(w, h + ov), strokeWidth = bw)

                    // Escuadras de capa CAD + segundo trazo interior fino
                    drawLine(tema.planoCian, Offset(0f, 0f), Offset(esc, 0f), strokeWidth = ew)
                    drawLine(tema.planoCian, Offset(0f, 0f), Offset(0f, esc), strokeWidth = ew)
                    drawLine(tema.planoCian.copy(alpha = 0.45f), Offset(ins, ins), Offset(ins + escIn, ins), strokeWidth = ewIn)
                    drawLine(tema.planoCian.copy(alpha = 0.45f), Offset(ins, ins), Offset(ins, ins + escIn), strokeWidth = ewIn)

                    drawLine(tema.planoAmarillo, Offset(w, 0f), Offset(w - esc, 0f), strokeWidth = ew)
                    drawLine(tema.planoAmarillo, Offset(w, 0f), Offset(w, esc), strokeWidth = ew)
                    drawLine(tema.planoAmarillo.copy(alpha = 0.45f), Offset(w - ins, ins), Offset(w - ins - escIn, ins), strokeWidth = ewIn)
                    drawLine(tema.planoAmarillo.copy(alpha = 0.45f), Offset(w - ins, ins), Offset(w - ins, ins + escIn), strokeWidth = ewIn)

                    drawLine(tema.planoEsmeralda, Offset(0f, h), Offset(esc, h), strokeWidth = ew)
                    drawLine(tema.planoEsmeralda, Offset(0f, h), Offset(0f, h - esc), strokeWidth = ew)
                    drawLine(tema.planoEsmeralda.copy(alpha = 0.45f), Offset(ins, h - ins), Offset(ins + escIn, h - ins), strokeWidth = ewIn)
                    drawLine(tema.planoEsmeralda.copy(alpha = 0.45f), Offset(ins, h - ins), Offset(ins, h - ins - escIn), strokeWidth = ewIn)

                    drawLine(tema.planoCoral, Offset(w, h), Offset(w - esc, h), strokeWidth = ew)
                    drawLine(tema.planoCoral, Offset(w, h), Offset(w, h - esc), strokeWidth = ew)
                    drawLine(tema.planoCoral.copy(alpha = 0.45f), Offset(w - ins, h - ins), Offset(w - ins - escIn, h - ins), strokeWidth = ewIn)
                    drawLine(tema.planoCoral.copy(alpha = 0.45f), Offset(w - ins, h - ins), Offset(w - ins, h - ins - escIn), strokeWidth = ewIn)

                    // Arcos de compás arquitectónicos en esquinas opuestas
                    val arcR = 16.dp.toPx()
                    drawArc(
                        color = tema.planoCian.copy(alpha = 0.35f),
                        startAngle = 0f,
                        sweepAngle = 90f,
                        useCenter = false,
                        topLeft = Offset(-arcR, -arcR),
                        size = Size(arcR * 2, arcR * 2),
                        style = Stroke(width = 1.dp.toPx()),
                    )
                    drawArc(
                        color = tema.planoCoral.copy(alpha = 0.35f),
                        startAngle = 180f,
                        sweepAngle = 90f,
                        useCenter = false,
                        topLeft = Offset(w - arcR, h - arcR),
                        size = Size(arcR * 2, arcR * 2),
                        style = Stroke(width = 1.dp.toPx()),
                    )

                    // Marcas de eje central N/S/E/O con tick perpendicular en la punta
                    val ejeLen = 10.dp.toPx()
                    val tipTick = 3.dp.toPx()
                    val ejeColor = tema.planoCian.copy(alpha = 0.78f)
                    drawLine(ejeColor, Offset(w / 2f, 0f), Offset(w / 2f, ejeLen), strokeWidth = 1.6.dp.toPx())
                    drawLine(ejeColor, Offset(w / 2f - tipTick, ejeLen), Offset(w / 2f + tipTick, ejeLen), strokeWidth = 1.1.dp.toPx())
                    drawLine(ejeColor, Offset(w / 2f, h - ejeLen), Offset(w / 2f, h), strokeWidth = 1.6.dp.toPx())
                    drawLine(ejeColor, Offset(w / 2f - tipTick, h - ejeLen), Offset(w / 2f + tipTick, h - ejeLen), strokeWidth = 1.1.dp.toPx())
                    drawLine(ejeColor, Offset(0f, h / 2f), Offset(ejeLen, h / 2f), strokeWidth = 1.6.dp.toPx())
                    drawLine(ejeColor, Offset(ejeLen, h / 2f - tipTick), Offset(ejeLen, h / 2f + tipTick), strokeWidth = 1.1.dp.toPx())
                    drawLine(ejeColor, Offset(w - ejeLen, h / 2f), Offset(w, h / 2f), strokeWidth = 1.6.dp.toPx())
                    drawLine(ejeColor, Offset(w - ejeLen, h / 2f - tipTick), Offset(w - ejeLen, h / 2f + tipTick), strokeWidth = 1.1.dp.toPx())

                    // Línea de cota decorativa en el borde inferior del marco
                    val dimY = h - 12.dp.toPx()
                    val dimL = 22.dp.toPx()
                    val dimR = w - 22.dp.toPx()
                    if (dimR > dimL + 20f) {
                        val cotaColor = tema.planoBorde.copy(alpha = 0.65f)
                        drawLine(cotaColor, Offset(dimL, dimY), Offset(dimR, dimY), strokeWidth = 1.2.dp.toPx())
                        val witness = 5.dp.toPx()
                        val tick = 5.dp.toPx()
                        drawLine(cotaColor, Offset(dimL, dimY - witness), Offset(dimL, dimY + witness), strokeWidth = 1.3.dp.toPx())
                        drawLine(cotaColor, Offset(dimR, dimY - witness), Offset(dimR, dimY + witness), strokeWidth = 1.3.dp.toPx())
                        drawLine(tema.planoCian.copy(alpha = 0.85f), Offset(dimL - tick * 0.5f, dimY + tick), Offset(dimL + tick * 0.5f, dimY - tick), strokeWidth = 1.8.dp.toPx())
                        drawLine(tema.planoCian.copy(alpha = 0.85f), Offset(dimR - tick * 0.5f, dimY + tick), Offset(dimR + tick * 0.5f, dimY - tick), strokeWidth = 1.8.dp.toPx())
                    }
                }
            }
        }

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
            gestosHabilitados = scrambleListo || state.timerState.estaCorriendo,
            terminalFrameRect = planoSlotRect,
            terminalFrameAlpha = chromeAlpha,
            mostrarRecordPersonal = false,
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (dockBottomPadding > 0.dp) Modifier.navigationBarsPadding().padding(bottom = dockBottomPadding) else Modifier),
        ) {
            // Cabecera cajetín arquitectónico con bloque cianotipo de categoría
            val topBlocker = remember { MutableInteractionSource() }
            val ultimoId = sesion.tiempos.lastOrNull()?.id
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 6.dp)
                    .height(50.dp)
                    .graphicsLayer { alpha = chromeAlpha }
                    .then(
                        if (!enCurso) Modifier.clickable(interactionSource = topBlocker, indication = null, onClick = {})
                        else Modifier,
                    )
                    .placaChaflanPlano(
                        fondo = tema.superficie,
                        borde = tema.planoBorde,
                        chaflan = 10.dp,
                        grosorBorde = 1.6.dp,
                    )
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .placaChaflanPlano(
                            fondo = tema.planoHeroFondo,
                            borde = tema.planoCian,
                            chaflan = 7.dp,
                            grosorBorde = 1.4.dp,
                        )
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = sesion.categoria.uppercase(),
                        fontFamily = FuentePlano,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        letterSpacing = 0.8.sp,
                        color = Color.White,
                        maxLines = 1,
                        softWrap = false,
                    )
                }

                Text(
                    text = sesion.nombre,
                    fontFamily = FuentePlano,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = tema.texto,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp),
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PlanoBotonHerramienta(
                        icon = AppIcons.Trophy,
                        contentDescription = textoApp(R.string.practica_competir_42506, "Competir"),
                        colorAcento = tema.planoAmarillo,
                        enabled = !enCurso,
                        onClick = onCompetencia,
                    )
                    PlanoBotonHerramienta(
                        icon = AppIcons.Trash,
                        contentDescription = textoApp(R.string.practica_eliminar_ultimo_tiempo_fcddd, "Eliminar último tiempo"),
                        colorAcento = tema.planoCoral,
                        enabled = ultimoId != null && !enCurso,
                        onClick = { if (ultimoId != null) borrarId = ultimoId },
                    )
                    DiagramaAnclado(state, scrambleListo && !enCurso) { abrir ->
                        PlanoBotonHerramienta(
                            icon = AppIcons.CubeDiagram,
                            contentDescription = textoApp(R.string.practica_ver_diagrama_f8752, "Ver diagrama"),
                            colorAcento = tema.planoCian,
                            enabled = scrambleListo && !enCurso,
                            onClick = abrir,
                        )
                    }
                }
            }

            if (ajustes.mostrarScramble || !scrambleListo) {
                val scrambleBlocker = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 8.dp)
                        .graphicsLayer { alpha = chromeAlpha }
                        .then(
                            if (!enCurso) Modifier.clickable(interactionSource = scrambleBlocker, indication = null, onClick = {})
                            else Modifier,
                        )
                        .marcoCrucePlano(
                            fondo = tema.superficie,
                            borde = tema.planoBordeSuave,
                            colorEscuadra = tema.planoCian,
                            overshoot = 8.dp,
                            largoEscuadra = 14.dp,
                            grosorBorde = 1.3.dp,
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp),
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
                                    text = colorearScramblePlano(state.scrambleActual, tema),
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
                                    fontFamily = FuentePlano,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = tema.planoCian,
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
                                color = tema.planoCian,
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
                        .padding(horizontal = 16.dp)
                        .padding(top = 12.dp)
                        .graphicsLayer { alpha = chromeAlpha },
                ) {
                    ReglaRecientesPlano(state = state)
                }
            }

            // Escenario central: mide su rectángulo para TimerArea
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
                    .onGloballyPositioned { coords ->
                        val rect = coords.boundsInParent()
                        val rootOffset = coords.positionInRoot()
                        val localLeft = rootOffset.x - rootTopLeft.x
                        val localTop = rootOffset.y - rootTopLeft.y
                        planoSlotRect = Rect(
                            left = localLeft,
                            top = localTop,
                            right = localLeft + rect.width,
                            bottom = localTop + rect.height,
                        )
                    },
            )

            // Bloque inferior: regla de 5 recientes (si scramble visible) + cuadro de cotas 2×4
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
                if (ajustes.mostrarScramble && scrambleListo && sesion.tiempos.isNotEmpty()) {
                    ReglaRecientesPlano(state = state)
                }

                val contentCol: @Composable () -> Unit = {
                    val stats = sesion.tiempos
                    val media = remember(stats) { formatoPromedio(mediaTotal(stats)) }
                    val mejor = remember(stats) {
                        mejorTiempo(stats)?.let { tiempoCompactoCronometro(it.texto(largo = false)) } ?: "—"
                    }
                    val peor = remember(stats) {
                        peorTiempo(stats)?.let { tiempoCompactoCronometro(it.texto(largo = false)) } ?: "—"
                    }

                    val heroBg = tema.planoHeroFondo
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .drawBehind {
                                val path = crearPathChaflan(size, 11.dp.toPx())
                                if (expandido) {
                                    val splitY = size.height * 0.50f
                                    clipPath(path) {
                                        drawRect(color = heroBg, topLeft = Offset.Zero, size = Size(size.width, splitY))
                                        drawRect(color = tema.superficie, topLeft = Offset(0f, splitY), size = Size(size.width, size.height - splitY))
                                    }
                                    drawLine(
                                        color = tema.planoCian.copy(alpha = 0.78f),
                                        start = Offset(0f, splitY),
                                        end = Offset(size.width, splitY),
                                        strokeWidth = 1.5.dp.toPx(),
                                    )
                                } else {
                                    drawPath(path, color = heroBg)
                                }
                                drawPath(path, color = tema.planoBorde, style = Stroke(width = 1.6.dp.toPx()))
                            }
                            .clickable(
                                enabled = !enCurso,
                                role = Role.Button,
                                onClick = { expandido = !expandido },
                            )
                            .animateContentSize(MotionSpecs.snappySpring()),
                    ) {
                        // Fila 1 (2×4): Solves, Media, Mejor, Peor sobre cianotipo cobalto
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .drawBehind {
                                    val div = Color.White.copy(alpha = 0.24f)
                                    val sw = 1.dp.toPx()
                                    val padY = 6.dp.toPx()
                                    for (i in 1..3) {
                                        val x = size.width * (i / 4f)
                                        drawLine(div, Offset(x, padY), Offset(x, size.height - padY), strokeWidth = sw)
                                    }
                                }
                                .padding(start = 6.dp, end = 6.dp, top = 6.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SlotCotaCronometroPlano(
                                titulo = textoApp(R.string.practica_solves_a3b22, "Solves"),
                                valor = stats.size.toString(),
                                colorCapa = Color(0xFFFFD84D),
                                colorValor = Color.White,
                                modifier = Modifier.weight(1f),
                            )
                            SlotCotaCronometroPlano(
                                titulo = textoApp(R.string.practica_media_3b563, "Media"),
                                valor = media,
                                colorCapa = Color(0xFF38E8FF),
                                colorValor = Color.White,
                                modifier = Modifier.weight(1f),
                            )
                            SlotCotaCronometroPlano(
                                titulo = textoApp(R.string.practica_mejor_d802d, "Mejor"),
                                valor = mejor,
                                colorCapa = Color(0xFF3CE89E),
                                colorValor = Color(0xFF6EE7B7),
                                modifier = Modifier.weight(1f),
                            )
                            SlotCotaCronometroPlano(
                                titulo = textoApp(R.string.practica_peor_ea991, "Peor"),
                                valor = peor,
                                colorCapa = Color(0xFFFF6B7A),
                                colorValor = Color(0xFFFF9AA5),
                                modifier = Modifier.weight(1f),
                            )
                        }

                        // Fila 2 (2×4 expandida): MO3, AO5, AO12, AO50
                        AnimatedVisibility(
                            visible = expandido,
                            enter = fadeIn(tween(150)) + expandVertically(MotionSpecs.snappySpring()),
                            exit = fadeOut(tween(110)) + shrinkVertically(MotionSpecs.snappySpring()),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .drawBehind {
                                        val div = tema.planoBordeSuave
                                        val sw = 1.dp.toPx()
                                        val padY = 6.dp.toPx()
                                        for (i in 1..3) {
                                            val x = size.width * (i / 4f)
                                            drawLine(div, Offset(x, padY), Offset(x, size.height - padY), strokeWidth = sw)
                                        }
                                    }
                                    .padding(start = 6.dp, end = 6.dp, top = 6.dp, bottom = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                val mo3Str = formatoPromedio(mo3(stats))
                                val ao5Str = formatoPromedio(avg(stats, 5))
                                val ao12Str = formatoPromedio(avg(stats, 12))
                                val ao50Str = formatoPromedio(avg(stats, 50))
                                SlotCotaCronometroPlano(
                                    titulo = "MO3",
                                    valor = mo3Str,
                                    colorCapa = tema.planoLila,
                                    colorValor = if (mo3Str == "—") tema.textoTerciario else tema.texto,
                                    modifier = Modifier.weight(1f),
                                )
                                SlotCotaCronometroPlano(
                                    titulo = "AO5",
                                    valor = ao5Str,
                                    colorCapa = tema.planoCian,
                                    colorValor = if (ao5Str == "—") tema.textoTerciario else tema.texto,
                                    modifier = Modifier.weight(1f),
                                )
                                SlotCotaCronometroPlano(
                                    titulo = "AO12",
                                    valor = ao12Str,
                                    colorCapa = tema.planoNaranja,
                                    colorValor = if (ao12Str == "—") tema.textoTerciario else tema.texto,
                                    modifier = Modifier.weight(1f),
                                )
                                SlotCotaCronometroPlano(
                                    titulo = "AO50",
                                    valor = ao50Str,
                                    colorCapa = tema.planoEsmeralda,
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
            shape = RoundedCornerShape(6.dp),
            containerColor = tema.superficie,
            title = {
                Text(
                    textoApp(R.string.practica_eliminar_tiempo_b9cf2, "Eliminar tiempo"),
                    fontFamily = FuentePlano,
                    fontSize = 21.sp,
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
                        fontFamily = FuentePlano,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = tema.colorPeligro,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { borrarId = null }) {
                    Text(
                        textoApp(R.string.practica_cancelar_84760, "Cancelar").uppercase(),
                        fontFamily = FuentePlano,
                        fontSize = 14.sp,
                        color = tema.textoSecundario,
                    )
                }
            },
        )
    }
}

@Composable
private fun ReglaRecientesPlano(
    state: RubikUiState,
) {
    val tema = LocalTemaApp.current
    val mono = FuenteMonoCuvo
    val ultimos = state.sesionActual.tiempos.takeLast(5).asReversed()
    if (ultimos.isEmpty()) return
    val (mejores, peores) = remember(ultimos) { identificarMejorYPeorRecientes(ultimos) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .drawBehind {
                val path = crearPathChaflan(size, 7.dp.toPx())
                drawPath(path, color = tema.superficie)
                drawPath(path, color = tema.planoBorde, style = Stroke(width = 1.5.dp.toPx()))
                // Marcas milimetradas calibradas en el borde superior
                val step = 12.dp.toPx()
                var x = 10.dp.toPx()
                while (x < size.width - 10.dp.toPx()) {
                    drawLine(
                        color = tema.planoBordeSuave,
                        start = Offset(x, 0f),
                        end = Offset(x, 5.dp.toPx()),
                        strokeWidth = 1.dp.toPx(),
                    )
                    x += step
                }
                // Divisores verticales entre las celdas
                if (ultimos.size > 1) {
                    val slotW = size.width / ultimos.size
                    val padY = 6.dp.toPx()
                    for (i in 1 until ultimos.size) {
                        val dx = slotW * i
                        drawLine(tema.planoBordeSuave, Offset(dx, padY), Offset(dx, size.height - padY), strokeWidth = 1.dp.toPx())
                    }
                }
            }
            .padding(horizontal = 4.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ultimos.forEach { tiempo ->
            val esMejor = tiempo.id in mejores
            val esPeor = tiempo.id in peores
            val esDnf = tiempo.penalizacion == PenalizacionTiempo.DNF
            val esMasDos = tiempo.penalizacion == PenalizacionTiempo.MAS_DOS
            val barColor = when {
                esMejor -> tema.planoEsmeralda
                esDnf || esPeor -> tema.planoCoral
                esMasDos -> tema.colorMasDos
                else -> tema.planoBordeSuave
            }
            val textColor = when {
                esMejor -> tema.colorMejor
                esDnf || esPeor -> tema.colorPeligro
                esMasDos -> tema.colorMasDos
                else -> tema.texto
            }
            val texto = tiempoCompactoCronometro(tiempo.texto(largo = false))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 3.dp, vertical = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                BasicText(
                    text = texto,
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 1,
                    softWrap = false,
                    autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = 18.5.sp),
                    style = TextStyle(
                        fontFamily = mono,
                        fontSize = 18.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor,
                        textAlign = TextAlign.Center,
                        fontFeatureSettings = "tnum",
                    ),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 5.dp)
                        .height(2.5.dp)
                        .background(barColor),
                )
            }
        }
    }
}

@Composable
private fun SlotCotaCronometroPlano(
    titulo: String,
    valor: String,
    colorCapa: Color,
    colorValor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 3.dp, vertical = 1.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .background(colorCapa),
            )
            Text(
                text = titulo.uppercase(),
                fontFamily = FuentePlano,
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp,
                lineHeight = 13.sp,
                letterSpacing = 0.7.sp,
                color = colorCapa,
                maxLines = 1,
            )
        }
        BasicText(
            text = valor,
            modifier = Modifier.fillMaxWidth(),
            maxLines = 1,
            softWrap = false,
            autoSize = TextAutoSize.StepBased(minFontSize = 14.sp, maxFontSize = 22.5.sp),
            style = TextStyle(
                fontFamily = FuenteMonoCuvo,
                fontSize = 22.5.sp,
                fontWeight = FontWeight.Bold,
                color = colorValor,
                textAlign = TextAlign.Center,
                fontFeatureSettings = "tnum",
            ),
        )
    }
}
