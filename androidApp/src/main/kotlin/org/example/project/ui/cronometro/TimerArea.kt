package org.example.project.ui.cronometro

import android.view.HapticFeedbackConstants

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.ui.MotionDurationScale
import androidx.compose.animation.core.animateDpAsState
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
import org.example.project.ui.components.MotionSpecs
import org.example.project.theme.TemaVisual
import org.example.project.theme.colorMasDos
import org.example.project.theme.estiloCronometro
import org.example.project.theme.familiaTitulos
import org.example.project.ui.arcade.ArcadeEtiquetaPixel
import org.example.project.ui.arcade.arcadeSombra
import org.example.project.ui.arcade.arcadeVerde
import org.example.project.ui.diario.diarioEsmeralda
import org.example.project.ui.diario.diarioEsmeraldaFondo
import org.example.project.ui.plumon.circuloPlumon
import org.example.project.ui.plumon.trazoPlumon
import org.example.project.ui.components.PreviewSampleData
import org.example.project.ui.components.TimeCuberTheme
import androidx.compose.ui.layout.Layout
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
    marcaInspeccionExterna: TimeMark? = null,
    marcaResolucionExterna: TimeMark? = null,
    gestosHabilitados: Boolean = true,
    desplazamientoDigitos: Dp = 0.dp,
    mostrarRecordPersonal: Boolean = false,
    destacarResultado: Boolean = false,
    precision: PrecisionAjuste = PrecisionAjuste.CENTESIMAS,
    vibracion: Boolean = true,
    altoDigitos: Dp? = null,
    elevacionPorMetricas: Dp = 0.dp,
    onContacto: ((Boolean) -> Unit)? = null,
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
    val currentOnContacto by rememberUpdatedState(onContacto)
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

    val mostrarPB = mostrarRecordPersonal && !timerState.enCurso && resultadoEnReposo != null
    val animarTrazoRecord = tema.esPlumon && mostrarPB
    val progresoRecord = remember { Animatable(0f) }
    val subrayadoResultado = remember { Animatable(0f) }
    LaunchedEffect(resultadoEnReposo?.id, timerState.enCurso, animarTrazoRecord, destacarResultado) {
        progresoRecord.snapTo(0f)
        subrayadoResultado.snapTo(0f)
        if (timerState.enCurso || resultadoEnReposo == null) return@LaunchedEffect
        if (animarTrazoRecord) {
            progresoRecord.animateTo(1f, tween(650))
        } else if (destacarResultado) {
            subrayadoResultado.animateTo(1f, tween(250, easing = LinearOutSlowInEasing))
            if (coroutineContext[MotionDurationScale]?.scaleFactor != 0f) {
                delay(700)
                subrayadoResultado.animateTo(0f, tween(450, easing = LinearOutSlowInEasing))
            }
        }
    }

    val masDosInspeccion = timerState.enInspeccion && tiempoInspeccion >= 15.0
    val vistaDespejada = timerState.enCurso || (onContacto != null && presionando)
    // Compensa los diseños centrados y los resúmenes con altura limitada.
    val elevacionMetricas by animateDpAsState(
        targetValue = elevacionPorMetricas,
        animationSpec = MotionSpecs.smoothSpring(),
        label = "Elevación del cronómetro al expandir métricas",
    )
    val textoMostrado = when {
        timerState.estaCorriendo -> {
            if (ocultarTiempoCorriendo) "..." else lectura(tiempoEnVivo)
        }
        timerState.enInspeccion -> {
            if (masDosInspeccion) "15" else tiempoInspeccion.toInt().toString()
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

    val colorDigitos = when {
        timerState.estaCorriendo || !presionando || !gestosHabilitados -> tema.texto
        estaPreparado -> if (tema.esOscuro) Color(0xFFFFD45C) else Color(0xFF926100)
        else -> if (tema.esOscuro) Color(0xFF83EE9A) else Color(0xFF087338)
    }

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

                    if (!currentInspeccionActiva && !currentInspecting && !currentHold) {
                        iniciar()
                        waitForUpOrCancellation()
                        return@awaitEachGesture
                    }

                    val abrirInspeccion = !currentInspecting && currentInspeccionActiva
                    val desdeInspeccion = abrirInspeccion || currentInspecting
                    val mantener = currentHold
                    val contacto = TimeSource.Monotonic.markNow()
                    val esperaMs = currentWaitMs
                    presionando = true
                    estaPreparado = false
                    currentOnContacto?.invoke(true)
                    val solto = try {
                        if (currentInspecting && !mantener) {
                            iniciar()
                            waitForUpOrCancellation()
                            return@awaitEachGesture
                        }
                        if (abrirInspeccion && (!iniciarInspeccion() || !mantener)) {
                            waitForUpOrCancellation()
                            return@awaitEachGesture
                        }
                        val holdJob = if (mantener) scope.launch {
                            delay(esperaMs)
                            if (currentGestosHabilitados && (!desdeInspeccion || currentInspecting)) {
                                estaPreparado = true
                                if (currentVibracion) accessibilityView.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                            }
                        } else null
                        try {
                            waitForUpOrCancellation() != null
                        } finally {
                            holdJob?.cancel()
                        }
                    } finally {
                        estaPreparado = false
                        presionando = false
                        currentOnContacto?.invoke(false)
                    }
                    if (!solto || !currentGestosHabilitados) return@awaitEachGesture
                    if (mantener && contacto.elapsedNow().inWholeMilliseconds < esperaMs) return@awaitEachGesture
                    if (desdeInspeccion && !currentInspecting) return@awaitEachGesture
                    iniciar()

                }
            },
        contentAlignment = if (!vistaDespejada && (retroFrameRect != null || terminalFrameRect != null)) Alignment.TopStart else Alignment.Center,
    ) {
        val monoFont = LocalMonoFont.current
        val estiloIlustrado = tema.esPlumon || tema.esHorizonte
        val timerTextStyle = fuenteTimer.estiloCronometro(
            tema,
            if (retro || estiloIlustrado || tema.esTerminal || tema.esDiario || tema.esArcade || tema.esTicket || tema.esPlano) tamanoTimer.toFloat() else tamanoEfectivo,
            monoFont,
        )

        if (vistaDespejada) {
            Layout(content = {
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
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                if (masDosInspeccion) {
                    Text(
                        "+2",
                        color = if (tema.esOscuro) Color.Black else Color.White,
                        fontFamily = monoFont,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .background(if (tema.esOscuro) Color(0xFFFF858A) else Color(0xFFB32335), RoundedCornerShape(3.dp))
                            .padding(horizontal = 5.dp, vertical = 2.dp),
                    )
                }
            }) { measurables, constraints ->
                val sueltas = constraints.copy(minWidth = 0, minHeight = 0)
                val digitos = measurables.first().measure(sueltas)
                val aviso = measurables.getOrNull(1)?.measure(sueltas)
                layout(digitos.width, digitos.height) {
                    digitos.placeRelative(0, 0)
                    aviso?.placeRelative((digitos.width - aviso.width) / 2, -aviso.height - 18.dp.roundToPx())
                }
            }
        } else if (retro && retroFrameRect != null && retroFrameRect.width > 0f && retroFrameRect.height > 0f) {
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
            val margenVertical = if (mostrarPB) 34.dp else 12.dp
            val availableHeight = (retroFrameRect.height - with(density) { margenVertical.toPx() }).coerceAtLeast(1f)
            val fittedScale = minOf(
                1f,
                availableWidth / measured.width.coerceAtLeast(1),
                availableHeight / measured.height.coerceAtLeast(1),
            )
            val fittedTextStyle = timerTextStyle.copy(fontSize = timerTextStyle.fontSize * fittedScale)
            val margenRetro = 6.dp * ((frameHeightDp - 84.dp) / 16.dp).coerceIn(0f, 1f)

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

                Column(
                    modifier = Modifier.padding(horizontal = 10.dp).offset(y = -margenRetro - elevacionMetricas),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = textoMostrado,
                        style = fittedTextStyle,
                        color = colorDigitos,
                        maxLines = 1,
                        softWrap = false,
                        textAlign = TextAlign.Center,
                    )
                    if (mostrarPB) EtiquetaRecordCronometro(tema)
                }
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
                availableWidth / measured.width.coerceAtLeast(1),
                availableHeight / measured.height.coerceAtLeast(1),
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
                    modifier = Modifier.padding(horizontal = 16.dp).offset(y = -elevacionMetricas),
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
                                    .offset(x = 3.dp, y = 4.dp),
                            )
                        }
                        Text(
                            text = textoTerminal,
                            style = fittedTextStyle,
                            color = colorTextoTerminal,
                            maxLines = 1,
                            softWrap = false,
                            textAlign = TextAlign.Center,
                        )
                    }

                    if (penalizacion != null || mostrarPB) {
                        val mostrarBadgePenalizacion = penalizacion != null && !((tema.esTicket || tema.esPlano) && penalizacion == PenalizacionTiempo.DNF)
                        if (mostrarBadgePenalizacion || mostrarPB) {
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
                                if (mostrarPB && tema.esArcade) {
                                    ArcadeEtiquetaPixel(
                                        texto = "PB",
                                        colorFondo = if (tema.esOscuro) tema.arcadeVerde else Color(0xFF087332),
                                        colorTexto = if (tema.esOscuro) tema.arcadeSombra else Color.White,
                                    )
                                } else if (mostrarPB && tema.esPlano) {
                                    EtiquetaRecordCronometro(tema)
                                } else if (mostrarPB) {
                                    val colorPB = when {
                                        !tema.esDiario -> tema.colorMejor
                                        tema.esOscuro -> tema.diarioEsmeralda
                                        else -> Color(0xFF00543A)
                                    }
                                    val fondoPB = if (tema.esDiario) tema.diarioEsmeraldaFondo
                                        else tema.colorMejor.copy(alpha = 0.14f)
                                    val bordePB = if (tema.esDiario) tema.diarioEsmeralda
                                        else tema.colorMejor.copy(alpha = 0.5f)
                                    Text(
                                        text = "PB",
                                        fontFamily = monoFont,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colorPB,
                                        modifier = Modifier
                                            .background(fondoPB)
                                            .border(1.dp, bordePB)
                                            .padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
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
                modifier = Modifier.offset(y = desplazamientoDigitos - elevacionMetricas)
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
                            .then(if (animarTrazoRecord) {
                                Modifier.circuloPlumon(tema.colorMejor, 3.4.dp) { progresoRecord.value }
                            } else Modifier)
                            .padding(horizontal = if (tema.esPlumon) 23.dp else 12.dp, vertical = if (altoDigitos == null) 8.dp else 2.dp),
                    )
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
                if (mostrarPB) EtiquetaRecordCronometro(tema)
            }
        } else {
            Column(
                modifier = Modifier
                    .offset(y = desplazamientoDigitos - elevacionMetricas)
                    .then(if (altoDigitos != null) Modifier.heightIn(max = altoDigitos) else Modifier)
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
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
                )
                if (mostrarPB) EtiquetaRecordCronometro(tema)
            }
        }
    }
}

@Composable
private fun EtiquetaRecordCronometro(tema: TemaVisual) {
    val color = when {
        tema.esRetro -> tema.retroTintaOscura
        tema.esOscuro -> tema.colorMejor
        else -> Color(0xFF075238)
    }
    val forma = RoundedCornerShape(2.dp)
    Text(
        text = "PB",
        color = color,
        fontFamily = LocalMonoFont.current,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        maxLines = 1,
        modifier = Modifier
            .background(tema.colorMejorFondoSuave, forma)
            .border(1.dp, color.copy(alpha = 0.6f), forma)
            .padding(horizontal = 6.dp, vertical = 2.dp),
    )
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
