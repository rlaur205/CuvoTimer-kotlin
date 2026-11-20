package org.example.project.ui.cronometro

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.example.project.domain.formatoTiempo
import org.example.project.model.FuenteTimerAjuste
import org.example.project.model.Tiempo
import org.example.project.model.TimerState
import org.example.project.platform.KeepScreenOnEffect
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import org.example.project.ui.components.PreviewSampleData
import org.example.project.ui.components.TimeCuberTheme
import kotlin.math.abs
import kotlin.time.TimeMark
import kotlin.time.TimeSource

@Composable
fun TimerArea(
    timerState: TimerState,
    mantenerParaIniciar: Boolean,
    tiempoEspera: Double,
    colorListo: Color,
    tamanoTimer: Double,
    fuenteTimer: FuenteTimerAjuste,
    resultadoEnReposo: Tiempo?,
    onIniciar: () -> Unit,
    onDetener: (Double) -> Unit,
    onAbrirPenalizacion: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val swipeThresholdPx = with(density) { 50.dp.toPx() }

    KeepScreenOnEffect(enabled = true)

    var estaPreparado by remember { mutableStateOf(false) }
    var presionando by remember { mutableStateOf(false) }
    var startMark by remember { mutableStateOf<TimeMark?>(null) }
    var tiempoEnVivo by remember { mutableDoubleStateOf(0.0) }

    val currentRunning by rememberUpdatedState(timerState.estaCorriendo)
    val currentHold by rememberUpdatedState(mantenerParaIniciar)
    val currentWaitMs by rememberUpdatedState((tiempoEspera * 1000.0).toLong().coerceAtLeast(100L))
    val currentOnIniciar by rememberUpdatedState(onIniciar)
    val currentOnDetener by rememberUpdatedState(onDetener)
    val currentOnPenalizacion by rememberUpdatedState(onAbrirPenalizacion)

    LaunchedEffect(timerState.estaCorriendo) {
        if (timerState.estaCorriendo) {
            val mark = startMark ?: TimeSource.Monotonic.markNow().also { startMark = it }
            while (true) {
                withFrameNanos {
                    tiempoEnVivo = mark.elapsedNow().inWholeNanoseconds / 1_000_000_000.0
                }
            }
        } else {
            startMark = null
        }
    }

    val textoMostrado = if (timerState.estaCorriendo) {
        formatoTiempo(tiempoEnVivo).dropLast(1)
    } else {
        resultadoEnReposo?.texto(largo = false)
            ?: formatoTiempo(timerState.tiempoTranscurrido).dropLast(1)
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

    val colorDigitos by animateColorAsState(
        targetValue = when {
            estaPreparado && !timerState.estaCorriendo -> colorListo
            presionando && currentHold && !timerState.estaCorriendo -> tema.acento
            else -> tema.texto
        },
        animationSpec = tween(90),
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)

                    if (currentRunning) {
                        val elapsed = startMark?.elapsedNow()?.inWholeNanoseconds
                            ?.let { it / 1_000_000_000.0 }
                            ?: tiempoEnVivo
                        currentOnDetener(elapsed)
                        waitForUpOrCancellation()
                        return@awaitEachGesture
                    }

                    presionando = true
                    estaPreparado = false
                    var holdJob: Job? = null
                    if (currentHold) {
                        holdJob = scope.launch {
                            delay(currentWaitMs)
                            estaPreparado = true
                        }
                    }

                    val startPos = down.position
                    var lastPos = startPos
                    var cancelled = false

                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Main)
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change == null) {
                            cancelled = true
                            break
                        }
                        lastPos = change.position
                        if (!change.pressed) break
                    }

                    holdJob?.cancel()
                    val readyAtRelease = estaPreparado
                    estaPreparado = false
                    presionando = false

                    if (cancelled) return@awaitEachGesture

                    val dx = lastPos.x - startPos.x
                    val dy = lastPos.y - startPos.y
                    val esDeslizamientoAbajo = dy >= swipeThresholdPx && dy > abs(dx)

                    if (esDeslizamientoAbajo && currentOnPenalizacion != null) {
                        currentOnPenalizacion?.invoke()
                        return@awaitEachGesture
                    }

                    if (!currentHold || readyAtRelease) {
                        startMark = TimeSource.Monotonic.markNow()
                        tiempoEnVivo = 0.0
                        currentOnIniciar()
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = textoMostrado,
                style = fuenteTimer.textStyle(
                    sizeSp = tamanoEfectivo,
                    weightOverride = if (fuenteTimer == FuenteTimerAjuste.PREDETERMINADO) FontWeight.Black else null,
                ),
                color = colorDigitos,
                maxLines = 1,
                softWrap = false,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp),
            )

            if (!timerState.estaCorriendo) {
                Spacer(Modifier.height(10.dp))
                val statusText = when {
                    estaPreparado -> "SUELTA PARA INICIAR"
                    presionando && mantenerParaIniciar -> "MANTÉN PULSADO…"
                    onAbrirPenalizacion != null -> "DESLIZA ABAJO · PENALIZAR"
                    mantenerParaIniciar -> "MANTÉN PARA INICIAR"
                    else -> "TOCA PARA INICIAR"
                }
                val pillBg = when {
                    estaPreparado -> colorListo
                    presionando && mantenerParaIniciar -> tema.acento.copy(alpha = 0.2f)
                    else -> tema.superficie
                }
                val pillText = when {
                    estaPreparado -> Color(0xFF121212)
                    else -> tema.textoSecundario
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(pillBg)
                        .border(1.3.dp, tema.bordeBrutal.copy(alpha = if (estaPreparado) 1f else 0.45f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = statusText,
                        color = pillText,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TimerAreaBrutalPreview() {
    TimeCuberTheme(TemaApp.CLARO) {
        Box(modifier = Modifier.background(TemaApp.CLARO.fondo).height(260.dp)) {
            TimerArea(
                timerState = TimerState(estaCorriendo = false, tiempoTranscurrido = 11.87),
                mantenerParaIniciar = true,
                tiempoEspera = 0.5,
                colorListo = Color(0xFF16A34A),
                tamanoTimer = 72.0,
                fuenteTimer = FuenteTimerAjuste.PREDETERMINADO,
                resultadoEnReposo = PreviewSampleData.tiemposDemo.last(),
                onIniciar = {},
                onDetener = {},
                onAbrirPenalizacion = {},
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
