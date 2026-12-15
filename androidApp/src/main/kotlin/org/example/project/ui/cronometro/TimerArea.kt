package org.example.project.ui.cronometro

import android.view.HapticFeedbackConstants

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.ui.MotionDurationScale
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.example.project.R
import org.example.project.platform.textoApp
import org.example.project.domain.formatoTiempo
import org.example.project.model.FuenteTimerAjuste
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.PrecisionAjuste
import org.example.project.model.Tiempo
import org.example.project.model.TimerState
import org.example.project.platform.KeepScreenOnEffect
import org.example.project.theme.LocalModoRetro
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaVisual
import org.example.project.theme.colorMasDos
import org.example.project.theme.estiloCronometro
import org.example.project.theme.familiaTitulos
import org.example.project.ui.plumon.circuloPlumon
import org.example.project.ui.plumon.trazoPlumon
import org.example.project.ui.components.MotionSpecs
import org.example.project.ui.components.PreviewSampleData
import org.example.project.ui.components.TimeCuberTheme
import kotlin.math.abs
import kotlin.time.TimeMark
import kotlin.time.TimeSource

@Composable
fun TimerArea(
    timerState: TimerState,
    inspeccion15s: Boolean,
    ocultarTiempoCorriendo: Boolean,
    mantenerParaIniciar: Boolean,
    tiempoEspera: Double,
    colorListo: Color,
    tamanoTimer: Double,
    fuenteTimer: FuenteTimerAjuste,
    resultadoEnReposo: Tiempo?,
    onIniciarInspeccion: () -> Unit,
    onIniciar: () -> Unit,
    onDetener: () -> Unit,
    modifier: Modifier = Modifier,
    retroFrameRect: Rect? = null,
    retroFrameAlpha: Float = 1f,
    terminalFrameRect: Rect? = null,
    terminalFrameAlpha: Float = 1f,
    avisosInspeccion: Boolean = false,
    marcaInspeccionExterna: TimeMark? = null,
    marcaResolucionExterna: TimeMark? = null,
    gestosHabilitados: Boolean = true,
    desplazamientoDigitos: Dp = 0.dp,
    mostrarRecordPersonal: Boolean = false,
    destacarResultado: Boolean = false,
    precision: PrecisionAjuste = PrecisionAjuste.CENTESIMAS,
    vibracion: Boolean = true,
    etiquetaReposo: String? = null,
    altoDigitos: Dp? = null,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val accessibilityView = LocalView.current

    KeepScreenOnEffect(enabled = true)

    var estaPreparado by remember { mutableStateOf(false) }
    var presionando by remember { mutableStateOf(false) }
    var tiempoInspeccion by remember { mutableDoubleStateOf(0.0) }
    var tiempoEnVivo by remember { mutableDoubleStateOf(0.0) }

    var transicionPendiente by remember { mutableStateOf(false) }
    var esperaTransicion by remember { mutableStateOf<Job?>(null) }
    LaunchedEffect(timerState.estaCorriendo, timerState.enInspeccion) {
        esperaTransicion?.cancel()
        esperaTransicion = null
        transicionPendiente = false
    }
    fun solicitarTransicion(accion: () -> Unit): Boolean {
        if (transicionPendiente) return false
        esperaTransicion?.cancel()
        transicionPendiente = true
        accion()
        esperaTransicion = scope.launch {
            delay(600)
            transicionPendiente = false
            esperaTransicion = null
        }
        return true
    }

    val currentGestosHabilitados by rememberUpdatedState(gestosHabilitados)
    val currentVibracion by rememberUpdatedState(vibracion)
    val currentRunning by rememberUpdatedState(timerState.estaCorriendo)
    val currentInspecting by rememberUpdatedState(timerState.enInspeccion)
    val currentInspeccionActiva by rememberUpdatedState(inspeccion15s)
    val currentHold by rememberUpdatedState(mantenerParaIniciar)
    val currentWaitMs by rememberUpdatedState((tiempoEspera * 1000.0).toLong().coerceAtLeast(100L))
    val currentOnIniciarInspeccion by rememberUpdatedState(onIniciarInspeccion)
    val currentOnIniciar by rememberUpdatedState(onIniciar)
    val currentOnDetener by rememberUpdatedState(onDetener)
    val currentMarcaResolucion by rememberUpdatedState(marcaResolucionExterna)

    fun detener() = solicitarTransicion {
        currentOnDetener()
        if (currentVibracion) accessibilityView.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
    }
    fun iniciarInspeccion() = solicitarTransicion { currentOnIniciarInspeccion() }
    fun iniciar() = solicitarTransicion { currentOnIniciar() }

    LaunchedEffect(marcaInspeccionExterna) {
        tiempoInspeccion = 0.0
        val marca = marcaInspeccionExterna ?: return@LaunchedEffect
        while (true) {
            withFrameNanos {
                tiempoInspeccion = marca.elapsedNow().inWholeNanoseconds / 1_000_000_000.0
            }
        }
    }

    LaunchedEffect(marcaResolucionExterna) {
        tiempoEnVivo = 0.0
        val marca = marcaResolucionExterna ?: return@LaunchedEffect
        while (true) {
            withFrameNanos {
                tiempoEnVivo = marca.elapsedNow().inWholeNanoseconds / 1_000_000_000.0
            }
        }
    }

    fun lectura(segundos: Double): String {
        val completo = formatoTiempo(segundos)
        return if (precision == PrecisionAjuste.MILESIMAS) completo else completo.dropLast(1)
    }

    val progresoRecord = remember { Animatable(0f) }
    val subrayadoResultado = remember { Animatable(0f) }
    LaunchedEffect(resultadoEnReposo?.id, timerState.enCurso, mostrarRecordPersonal, destacarResultado) {
        progresoRecord.snapTo(0f)
        subrayadoResultado.snapTo(0f)
        if (timerState.enCurso || resultadoEnReposo == null) return@LaunchedEffect
        if (mostrarRecordPersonal) {
            progresoRecord.animateTo(1f, tween(650))
        } else if (destacarResultado) {
            subrayadoResultado.animateTo(1f, tween(250, easing = LinearOutSlowInEasing))
            if (coroutineContext[MotionDurationScale]?.scaleFactor != 0f) {
                delay(700)
                subrayadoResultado.animateTo(0f, tween(450, easing = LinearOutSlowInEasing))
            }
        }
    }

    val textoMostrado = when {
        timerState.estaCorriendo -> {
            if (ocultarTiempoCorriendo) "..." else lectura(tiempoEnVivo)
        }
        timerState.enInspeccion -> {
            if (tiempoInspeccion >= 15.0) "15 +2" else tiempoInspeccion.toInt().toString()
        }
        else -> {
            resultadoEnReposo?.texto(largo = false, precision = precision)
                ?: lectura(timerState.tiempoTranscurrido)
        }
    }

    val tamanoEfectivo = remember(tamanoTimer, textoMostrado.length) {
        val base = tamanoTimer.toFloat()
        val factor = when {
            textoMostrado.length >= 8 -> 0.68f
            textoMostrado.length >= 6 -> 0.84f
            else -> 1.0f
        }
        (base * factor).coerceIn(28f, 100f)
    }

    val digitScale by animateFloatAsState(
        targetValue = when {
            estaPreparado && !timerState.estaCorriendo -> 1.04f
            timerState.estaCorriendo -> 1.03f
            else -> 1.0f
        },
        animationSpec = MotionSpecs.smoothSpring(),
    )

    val colorAviso = if (inspeccion15s && avisosInspeccion && timerState.enInspeccion) {
        when (tiempoInspeccion.toInt()) {
            8 -> if (tema.esOscuro) Color(0xFFFFA652) else Color(0xFFA64D08)
            12 -> if (tema.esOscuro) Color(0xFFFF8086) else Color(0xFFB4232C)
            else -> null
        }
    } else null

    val colorDigitos by animateColorAsState(
        targetValue = when {
            timerState.estaCorriendo -> tema.texto
            colorAviso != null -> colorAviso
            estaPreparado -> colorListo
            presionando && (!currentInspeccionActiva || timerState.enInspeccion) && currentHold ->
                tema.texto.copy(alpha = 0.48f)
            timerState.enInspeccion && tiempoInspeccion >= 15.0 -> tema.colorPeligro
            else -> tema.texto
        },
        animationSpec = tween(90),
    )

    val accionAccesible = when {
        timerState.estaCorriendo -> textoApp(R.string.timer_a11y_stop, "Detener cronómetro")
        timerState.enInspeccion || !inspeccion15s -> textoApp(R.string.timer_a11y_start, "Iniciar cronómetro")
        else -> textoApp(R.string.timer_a11y_inspect, "Iniciar inspección")
    }
    val descripcionAccesible = when {
        timerState.estaCorriendo -> textoApp(R.string.timer_a11y_running, "Cronómetro en marcha")
        timerState.enInspeccion -> textoApp(R.string.timer_a11y_inspecting, "Inspección en curso")
        else -> textoApp(R.string.timer_a11y_result, "Cronómetro, %1\$s", textoMostrado)
    }

    val consultarTiempo = textoApp(R.string.timer_a11y_read_time, "Consultar tiempo")
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clearAndSetSemantics {
                role = Role.Button
                contentDescription = descripcionAccesible
                if (!timerState.enCurso && etiquetaReposo != null) stateDescription = etiquetaReposo
                if (!gestosHabilitados) disabled()
                if (timerState.estaCorriendo && !ocultarTiempoCorriendo) {
                    customActions = listOf(CustomAccessibilityAction(consultarTiempo) {
                        val elapsed = currentMarcaResolucion?.elapsedNow()?.inWholeNanoseconds
                            ?.let { it / 1_000_000_000.0 } ?: tiempoEnVivo
                        accessibilityView.announceForAccessibility(lectura(elapsed))
                        true
                    })
                }
                onClick(label = accionAccesible) {
                    when {
                        !currentGestosHabilitados -> false
                        currentRunning -> detener()
                        !currentInspecting && currentInspeccionActiva -> iniciarInspeccion()
                        else -> iniciar()
                    }
                }
            }
            .pointerInput(gestosHabilitados) {
                if (!gestosHabilitados) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = true)
                    if (currentRunning) {
                        val up = waitForUpOrCancellation()
                        if (up != null && (up.position - down.position).getDistance() <= viewConfiguration.touchSlop &&
                            currentRunning && currentGestosHabilitados
                        ) detener()
                        return@awaitEachGesture
                    }

                    val abrirInspeccion = !currentInspecting && currentInspeccionActiva
                    val desdeInspeccion = abrirInspeccion || currentInspecting
                    val mantener = currentHold
                    if (currentInspecting && !mantener) {
                        iniciar()
                        waitForUpOrCancellation()
                        return@awaitEachGesture
                    }
                    if (abrirInspeccion) {
                        if (!iniciarInspeccion() || !mantener) {
                            waitForUpOrCancellation()
                            return@awaitEachGesture
                        }
                    }

                    presionando = true
                    estaPreparado = false
                    val contacto = TimeSource.Monotonic.markNow()
                    val esperaMs = currentWaitMs
                    val holdJob = if (mantener) scope.launch {
                        delay(esperaMs)
                        if (currentGestosHabilitados && (!desdeInspeccion || currentInspecting)) {
                            estaPreparado = true
                            if (currentVibracion) accessibilityView.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                        }
                    } else null

                    val solto = try {
                        waitForUpOrCancellation() != null
                    } finally {
                        holdJob?.cancel()
                        estaPreparado = false
                        presionando = false
                    }
                    if (!solto || !currentGestosHabilitados) return@awaitEachGesture
                    if (mantener && contacto.elapsedNow().inWholeMilliseconds < esperaMs) return@awaitEachGesture

                    if (desdeInspeccion && !currentInspecting) return@awaitEachGesture
                    iniciar()

                }
            },
        contentAlignment = if ((retro && retroFrameRect != null) || ((tema.esTerminal || tema.esDiario || tema.esArcade || tema.esTicket || tema.esPlano) && terminalFrameRect != null)) Alignment.TopStart else Alignment.Center,
    ) {
        val monoFont = LocalMonoFont.current
        val estiloIlustrado = tema.esPlumon || tema.esHorizonte
        val timerTextStyle = fuenteTimer.estiloCronometro(
            tema,
            if (retro || estiloIlustrado || tema.esTerminal || tema.esDiario || tema.esArcade || tema.esTicket || tema.esPlano) tamanoTimer.toFloat() else tamanoEfectivo,
            monoFont,
        )

        if (retro && retroFrameRect != null && retroFrameRect.width > 0f && retroFrameRect.height > 0f) {
            val frameWidthDp = with(density) { retroFrameRect.width.toDp() }
            val frameHeightDp = with(density) { retroFrameRect.height.toDp() }
            val cardShape = RoundedCornerShape(24.dp)
            val textMeasurer = rememberTextMeasurer()
            val measured = textMeasurer.measure(
                text = AnnotatedString(textoMostrado),
                style = timerTextStyle,
                softWrap = false,
                maxLines = 1,
            ).size
            val availableWidth = (retroFrameRect.width - with(density) { 20.dp.toPx() }).coerceAtLeast(1f)
            val availableHeight = (retroFrameRect.height - with(density) { 12.dp.toPx() }).coerceAtLeast(1f)
            val fittedScale = minOf(
                1f,
                availableWidth / (measured.width * digitScale).coerceAtLeast(1f),
                availableHeight / (measured.height * digitScale).coerceAtLeast(1f),
            )
            val fittedTextStyle = timerTextStyle.copy(fontSize = timerTextStyle.fontSize * fittedScale)

            Box(
                modifier = Modifier
                    .offset { IntOffset(retroFrameRect.left.roundToInt(), retroFrameRect.top.roundToInt()) }
                    .size(width = frameWidthDp, height = frameHeightDp),
                contentAlignment = Alignment.Center,
            ) {
                // Marco Neo-Brutalista del cronómetro: se desvanece limpiamente al iniciar sin mover los dígitos
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = retroFrameAlpha }
                        .padding(end = 2.dp, bottom = 4.dp)
                        .drawBehind {
                            val r = 24.dp.toPx()
                            drawRoundRect(
                                color = tema.sombraBrutal,
                                topLeft = Offset(2.dp.toPx(), 4.dp.toPx()),
                                size = size,
                                cornerRadius = CornerRadius(r, r),
                            )
                        }
                        .clip(cardShape)
                        .background(tema.superficie)
                        .border(1.8.dp, tema.bordeBrutal, cardShape),
                )

                Text(
                    text = textoMostrado,
                    style = fittedTextStyle,
                    color = colorDigitos,
                    maxLines = 1,
                    softWrap = false,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .padding(horizontal = 10.dp)
                        .offset(y = if (timerState.enCurso || frameHeightDp < 84.dp) 0.dp else (-6).dp)
                        .graphicsLayer {
                            scaleX = digitScale
                            scaleY = digitScale
                        },
                )
            }
        } else if ((tema.esTerminal || tema.esDiario || tema.esArcade || tema.esTicket || tema.esPlano) && terminalFrameRect != null && terminalFrameRect.width > 0f && terminalFrameRect.height > 0f) {
            val frameWidthDp = with(density) { terminalFrameRect.width.toDp() }
            val frameHeightDp = with(density) { terminalFrameRect.height.toDp() }
            val penalizacion = resultadoEnReposo?.penalizacion
                ?.takeUnless { timerState.enCurso || it == PenalizacionTiempo.NINGUNA }
            val textoTerminal = when (penalizacion) {
                PenalizacionTiempo.DNF -> "DNF"
                PenalizacionTiempo.MAS_DOS -> textoMostrado.removeSuffix("+")
                PenalizacionTiempo.NINGUNA, null -> textoMostrado
            }
            val colorTextoTerminal = when {
                !timerState.enCurso && penalizacion == PenalizacionTiempo.DNF -> tema.colorPeligro
                else -> colorDigitos
            }

            val textMeasurer = rememberTextMeasurer()
            val measured = textMeasurer.measure(
                text = AnnotatedString(textoTerminal),
                style = timerTextStyle,
                softWrap = false,
                maxLines = 1,
            ).size
            val availableWidth = (terminalFrameRect.width - with(density) { 32.dp.toPx() }).coerceAtLeast(1f)
            val availableHeight = (terminalFrameRect.height - with(density) { 40.dp.toPx() }).coerceAtLeast(1f)
            val fittedScale = minOf(
                1f,
                availableWidth / (measured.width * digitScale).coerceAtLeast(1f),
                availableHeight / (measured.height * digitScale).coerceAtLeast(1f),
            )
            val fittedTextStyle = timerTextStyle.copy(fontSize = timerTextStyle.fontSize * fittedScale)

            Box(
                modifier = Modifier
                    .offset { IntOffset(terminalFrameRect.left.roundToInt(), terminalFrameRect.top.roundToInt()) }
                    .size(width = frameWidthDp, height = frameHeightDp),
                contentAlignment = Alignment.Center,
            ) {
                // Dígitos principales centrados sin salto
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 16.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (tema.esArcade) {
                            Text(
                                text = textoTerminal,
                                style = fittedTextStyle,
                                color = if (tema.esOscuro) Color(0xFF060818) else Color(0xFF151738).copy(alpha = 0.28f),
                                maxLines = 1,
                                softWrap = false,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .offset(x = 3.dp, y = 4.dp)
                                    .graphicsLayer {
                                        scaleX = digitScale
                                        scaleY = digitScale
                                    },
                            )
                        }
                        Text(
                            text = textoTerminal,
                            style = fittedTextStyle,
                            color = colorTextoTerminal,
                            maxLines = 1,
                            softWrap = false,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.graphicsLayer {
                                scaleX = digitScale
                                scaleY = digitScale
                            },
                        )
                    }

                    if (presionando && currentHold && !timerState.estaCorriendo) {
                        Box(
                            modifier = Modifier
                                .size(width = if (estaPreparado) 72.dp else 36.dp, height = 2.dp)
                                .background(if (estaPreparado) colorListo else tema.textoSecundario),
                        )
                    } else if (!timerState.enCurso && (penalizacion != null || mostrarRecordPersonal)) {
                        val mostrarBadgePenalizacion = penalizacion != null && !((tema.esTicket || tema.esPlano) && penalizacion == PenalizacionTiempo.DNF)
                        if (mostrarBadgePenalizacion || mostrarRecordPersonal) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (mostrarBadgePenalizacion && penalizacion != null) {
                                    val dnf = penalizacion == PenalizacionTiempo.DNF
                                    val c = if (dnf) tema.colorPeligro else tema.colorMasDos
                                    Text(
                                        text = if (dnf) "DNF" else "+2",
                                        fontFamily = monoFont,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = c,
                                        modifier = Modifier
                                            .background(c.copy(alpha = 0.14f))
                                            .border(1.dp, c.copy(alpha = 0.5f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                                if (mostrarRecordPersonal) {
                                    Text(
                                        text = "PB",
                                        fontFamily = monoFont,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = tema.colorMejor,
                                        modifier = Modifier
                                            .background(tema.colorMejor.copy(alpha = 0.14f))
                                            .border(1.dp, tema.colorMejor.copy(alpha = 0.5f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // Barra de progreso de inspección pegada al borde inferior (0 dp)
                if (timerState.enInspeccion) {
                    val frac = (tiempoInspeccion / 15.0).toFloat().coerceIn(0f, 1f)
                    val barColor = when {
                        tiempoInspeccion >= 12.0 -> tema.colorPeligro
                        tiempoInspeccion >= 8.0 -> tema.colorMasDos
                        else -> tema.acento
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(tema.linea),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(frac)
                                .height(2.dp)
                                .background(barColor),
                        )
                    }
                }
            }
        } else if (estiloIlustrado) {
            val penalizacion = resultadoEnReposo?.penalizacion
                ?.takeUnless { timerState.enCurso || it == PenalizacionTiempo.NINGUNA }
            val texto = if (tema.esPlumon && penalizacion == PenalizacionTiempo.MAS_DOS) {
                textoMostrado.removeSuffix("+")
            } else textoMostrado
            Column(
                modifier = Modifier.offset(y = desplazamientoDigitos)
                    .then(if (altoDigitos != null) Modifier.heightIn(max = altoDigitos) else Modifier)
                    .padding(horizontal = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    BasicText(
                        text = texto,
                        style = timerTextStyle.copy(color = colorDigitos, textAlign = TextAlign.Center),
                        maxLines = 1,
                        softWrap = false,
                        autoSize = TextAutoSize.StepBased(
                            minFontSize = timerTextStyle.fontSize * .42f,
                            maxFontSize = timerTextStyle.fontSize,
                            stepSize = .5.sp,
                        ),
                        modifier = Modifier
                            .then(if (mostrarRecordPersonal && !timerState.enCurso) {
                                Modifier.circuloPlumon(tema.colorMejor, 3.4.dp) { progresoRecord.value }
                            } else Modifier)
                            .padding(horizontal = if (tema.esPlumon) 23.dp else 12.dp, vertical = if (altoDigitos == null) 8.dp else 2.dp)
                            .graphicsLayer {
                                scaleX = digitScale
                                scaleY = digitScale
                            },
                    )
                    if (mostrarRecordPersonal && !timerState.enCurso && progresoRecord.value >= .85f) {
                        Row(
                            modifier = Modifier.align(Alignment.TopEnd).padding(end = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("★", color = tema.colorMasDos, fontSize = 13.sp)
                            Text("PB", color = tema.colorMejor, fontFamily = tema.familiaTitulos,
                                fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                        }
                    }
                    if (tema.esHorizonte && destacarResultado && !timerState.enCurso) {
                        Box(
                            Modifier.align(Alignment.BottomCenter).size(36.dp, 2.dp)
                                .graphicsLayer { alpha = subrayadoResultado.value }
                                .background(tema.acento, RoundedCornerShape(2.dp)),
                        )
                    }
                }
                if (penalizacion != null) {
                    val dnf = penalizacion == PenalizacionTiempo.DNF
                    val color = if (dnf) tema.colorPeligro else tema.colorMasDos
                    Text(
                        if (dnf) "× DNF" else "+2",
                        color = color,
                        fontFamily = tema.familiaTitulos,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                    if (tema.esPlumon) Box(Modifier.size(if (dnf) 42.dp else 24.dp, 4.dp).trazoPlumon(color))
                }
                if (!timerState.enCurso && etiquetaReposo != null) {
                    val forma = RoundedCornerShape(12.dp)
                    Text(
                        etiquetaReposo,
                        color = tema.acento,
                        textAlign = TextAlign.Center,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp)
                            .then(if (tema.esHorizonte) Modifier.background(tema.superficie, forma).border(.8.dp, tema.linea, forma) else Modifier)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                    if (tema.esPlumon) Box(Modifier.size(72.dp, 3.dp).trazoPlumon(tema.acento, 1.8.dp))
                }
            }
        } else {
            BasicText(
                text = textoMostrado,
                style = timerTextStyle.copy(color = colorDigitos, textAlign = TextAlign.Center),
                maxLines = 1,
                softWrap = false,
                autoSize = TextAutoSize.StepBased(
                    minFontSize = timerTextStyle.fontSize * .42f,
                    maxFontSize = timerTextStyle.fontSize,
                    stepSize = .5.sp,
                ),
                modifier = Modifier
                    .offset(y = desplazamientoDigitos)
                    .then(if (altoDigitos != null) Modifier.heightIn(max = altoDigitos) else Modifier)
                    .padding(horizontal = 16.dp)
                    .graphicsLayer {
                        scaleX = digitScale
                        scaleY = digitScale
                    },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TimerAreaRetroPreview() {
    TimeCuberTheme(TemaVisual.RetroClaro) {
        Box(modifier = Modifier.background(TemaVisual.RetroClaro.fondo).height(260.dp)) {
            TimerArea(
                timerState = TimerState(estaCorriendo = false, tiempoTranscurrido = 11.87),
                inspeccion15s = true,
                ocultarTiempoCorriendo = false,
                mantenerParaIniciar = true,
                tiempoEspera = 0.5,
                colorListo = Color(0xFF16A34A),
                tamanoTimer = 72.0,
                fuenteTimer = FuenteTimerAjuste.PREDETERMINADO,
                resultadoEnReposo = PreviewSampleData.tiemposDemo.last(),
                onIniciarInspeccion = {},
                onIniciar = {},
                onDetener = {},
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
