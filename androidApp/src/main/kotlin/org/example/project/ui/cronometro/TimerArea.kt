package org.example.project.ui.cronometro

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.example.project.domain.formatoTiempo
import org.example.project.model.FuenteTimerAjuste
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.Tiempo
import org.example.project.model.TimerState
import org.example.project.platform.KeepScreenOnEffect
import org.example.project.theme.LocalModoRetro
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaVisual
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
    onIniciar: (PenalizacionTiempo) -> Unit,
    onInspeccionDnf: () -> Unit,
    onDetener: (Double) -> Unit,
    modifier: Modifier = Modifier,
    retroFrameRect: Rect? = null,
    retroFrameAlpha: Float = 1f,
    avisosInspeccion: Boolean = false,
    marcaInspeccionExterna: TimeMark? = null,
    marcaResolucionExterna: TimeMark? = null,
    gestosHabilitados: Boolean = true,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    KeepScreenOnEffect(enabled = true)

    var estaPreparado by remember { mutableStateOf(false) }
    var presionando by remember { mutableStateOf(false) }
    var inspectionMark by remember { mutableStateOf<TimeMark?>(null) }
    var tiempoInspeccion by remember { mutableDoubleStateOf(0.0) }
    var startMark by remember { mutableStateOf<TimeMark?>(null) }
    var tiempoEnVivo by remember { mutableDoubleStateOf(0.0) }

    val currentRunning by rememberUpdatedState(timerState.estaCorriendo)
    val currentInspecting by rememberUpdatedState(timerState.enInspeccion)
    val currentInspeccionActiva by rememberUpdatedState(inspeccion15s)
    val currentHold by rememberUpdatedState(mantenerParaIniciar)
    val currentWaitMs by rememberUpdatedState((tiempoEspera * 1000.0).toLong().coerceAtLeast(100L))
    val currentOnIniciarInspeccion by rememberUpdatedState(onIniciarInspeccion)
    val currentOnIniciar by rememberUpdatedState(onIniciar)
    val currentOnInspeccionDnf by rememberUpdatedState(onInspeccionDnf)
    val currentOnDetener by rememberUpdatedState(onDetener)
    val currentMarcaInspeccion by rememberUpdatedState(marcaInspeccionExterna)
    val currentMarcaResolucion by rememberUpdatedState(marcaResolucionExterna)

    LaunchedEffect(timerState.enInspeccion, marcaInspeccionExterna) {
        if (timerState.enInspeccion) {
            val mark = marcaInspeccionExterna ?: inspectionMark ?: TimeSource.Monotonic.markNow().also { inspectionMark = it }
            var dnfDisparado = false
            while (!dnfDisparado) {
                withFrameNanos {
                    val elapsed = mark.elapsedNow().inWholeNanoseconds / 1_000_000_000.0
                    tiempoInspeccion = elapsed
                    if (elapsed >= 17.0) {
                        dnfDisparado = true
                    }
                }
                if (dnfDisparado) {
                    estaPreparado = false
                    presionando = false
                    currentOnInspeccionDnf()
                    break
                }
            }
        } else {
            inspectionMark = null
            tiempoInspeccion = 0.0
        }
    }

    LaunchedEffect(timerState.estaCorriendo, marcaResolucionExterna) {
        if (timerState.estaCorriendo) {
            val mark = marcaResolucionExterna ?: startMark ?: TimeSource.Monotonic.markNow().also { startMark = it }
            while (true) {
                withFrameNanos {
                    tiempoEnVivo = mark.elapsedNow().inWholeNanoseconds / 1_000_000_000.0
                }
            }
        } else {
            startMark = null
        }
    }

    val textoMostrado = when {
        timerState.estaCorriendo -> {
            if (ocultarTiempoCorriendo) "..." else formatoTiempo(tiempoEnVivo).dropLast(1)
        }
        timerState.enInspeccion -> {
            if (tiempoInspeccion >= 15.0) "+2" else tiempoInspeccion.toInt().toString()
        }
        else -> {
            resultadoEnReposo?.texto(largo = false)
                ?: formatoTiempo(timerState.tiempoTranscurrido).dropLast(1)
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

    Box(
        modifier = modifier
            .fillMaxWidth()
            .pointerInput(gestosHabilitados) {
                if (!gestosHabilitados) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = true)

                    if (currentRunning) {
                        val elapsed = (currentMarcaResolucion ?: startMark)?.elapsedNow()?.inWholeNanoseconds
                            ?.let { it / 1_000_000_000.0 }
                            ?: tiempoEnVivo
                        currentOnDetener(elapsed)
                        waitForUpOrCancellation()
                        return@awaitEachGesture
                    }

                    // En reposo con inspección de 15 s activa: un tap inicia la inspección
                    if (!currentInspecting && currentInspeccionActiva) {
                        var cancelled = false
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Main)
                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (change == null) {
                                cancelled = true
                                break
                            }
                            if (!change.pressed) break
                        }
                        if (!cancelled) {
                            inspectionMark = TimeSource.Monotonic.markNow()
                            tiempoInspeccion = 0.0
                            currentOnIniciarInspeccion()
                        }
                        return@awaitEachGesture
                    }

                    // Durante inspección o en reposo sin inspección: esperar tiempoEspera (si mantenerParaIniciar) y arrancar al soltar
                    val startedFromInspection = currentInspecting
                    presionando = true
                    estaPreparado = false
                    var holdJob: Job? = null
                    if (currentHold) {
                        holdJob = scope.launch {
                            delay(currentWaitMs)
                            if (!startedFromInspection || currentInspecting) {
                                estaPreparado = true
                            }
                        }
                    }

                    var cancelled = false
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Main)
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change == null) {
                            cancelled = true
                            break
                        }
                        if (!change.pressed) break
                    }

                    holdJob?.cancel()
                    val readyAtRelease = estaPreparado
                    estaPreparado = false
                    presionando = false

                    if (cancelled) return@awaitEachGesture

                    // Si expiró a DNF (> 17 s) mientras mantenía pulsado, no arrancar el solve
                    val inspeccionTranscurrida = currentMarcaInspeccion?.elapsedNow()?.inWholeNanoseconds
                        ?.let { it / 1_000_000_000.0 } ?: tiempoInspeccion
                    if (startedFromInspection && (!currentInspecting || inspeccionTranscurrida >= 17.0)) {
                        return@awaitEachGesture
                    }

                    if (!currentHold || readyAtRelease) {
                        val penInspeccion = if (startedFromInspection && inspeccionTranscurrida >= 15.0) {
                            PenalizacionTiempo.MAS_DOS
                        } else {
                            PenalizacionTiempo.NINGUNA
                        }
                        startMark = TimeSource.Monotonic.markNow()
                        tiempoEnVivo = 0.0
                        currentOnIniciar(penInspeccion)
                    }
                }
            },
        contentAlignment = if (retro && retroFrameRect != null) Alignment.TopStart else Alignment.Center,
    ) {
        val monoFont = LocalMonoFont.current
        val timerTextStyle = fuenteTimer.textStyle(
            sizeSp = tamanoEfectivo,
            weightOverride = if (fuenteTimer == FuenteTimerAjuste.PREDETERMINADO) {
                if (retro) FontWeight.ExtraBold else FontWeight.Bold
            } else null,
            monoFontOverride = monoFont,
        ).let { base ->
            if (retro && fuenteTimer == FuenteTimerAjuste.PREDETERMINADO) {
                base.copy(fontFamily = monoFont, letterSpacing = (-2).sp)
            } else base
        }

        if (retro && retroFrameRect != null && retroFrameRect.width > 0f && retroFrameRect.height > 0f) {
            val frameWidthDp = with(density) { retroFrameRect.width.toDp() }
            val frameHeightDp = with(density) { retroFrameRect.height.toDp() }
            val cardShape = RoundedCornerShape(24.dp)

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
                    style = timerTextStyle,
                    color = colorDigitos,
                    maxLines = 1,
                    softWrap = false,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .graphicsLayer {
                            scaleX = digitScale
                            scaleY = digitScale
                        },
                )
            }
        } else {
            Text(
                text = textoMostrado,
                style = timerTextStyle,
                color = colorDigitos,
                maxLines = 1,
                softWrap = false,
                textAlign = TextAlign.Center,
                modifier = Modifier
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
                onInspeccionDnf = {},
                onDetener = {},
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
