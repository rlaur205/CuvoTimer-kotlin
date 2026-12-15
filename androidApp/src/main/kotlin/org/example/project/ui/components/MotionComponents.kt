package org.example.project.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.example.project.theme.EstiloBloqueTema
import org.example.project.theme.TemaVisual

/**
 * Curvas y resortes unificados para que tanto Modo Retro (táctil, elástico, físico)
 * como Modo Normal (fluido, suave, preciso) se sientan vivos y nada toscos.
 */
object MotionSpecs {
    fun <T> snappySpring() = spring<T>(
        dampingRatio = 0.65f,
        stiffness = 620f,
    )

    fun <T> bouncySpring() = spring<T>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = 500f,
    )

    fun <T> smoothSpring() = spring<T>(
        dampingRatio = 0.82f,
        stiffness = 380f,
    )

    fun <T> colorTween() = tween<T>(
        durationMillis = 280,
        easing = FastOutSlowInEasing,
    )
}

/**
 * Transición suave de toda la paleta cuando el usuario cambia de tema o conmuta Modo Retro ↔ Modo Normal.
 */
@Composable
fun rememberAnimatedTemaVisual(target: TemaVisual): TemaVisual {
    if (LocalInspectionMode.current) return target

    val spec = MotionSpecs.colorTween<Color>()
    val fondo by animateColorAsState(target.fondo, spec)
    val superficie by animateColorAsState(target.superficie, spec)
    val linea by animateColorAsState(target.linea, spec)
    val acento by animateColorAsState(target.acento, spec)
    val texto by animateColorAsState(target.texto, spec)

    val bloquesAnimados = target.bloques.map { bloque ->
        val sup by animateColorAsState(bloque.superficie, spec)
        val acc by animateColorAsState(bloque.acento, spec)
        EstiloBloqueTema(sup, acc)
    }

    return TemaVisual(
        fondo = fondo,
        superficie = superficie,
        linea = linea,
        acento = acento,
        texto = texto,
        esOscuro = target.esOscuro,
        esRetro = target.esRetro,
        esHorizonte = target.esHorizonte,
        esPlumon = target.esPlumon,
        esTerminal = target.esTerminal,
        esDiario = target.esDiario,
        esArcade = target.esArcade,
        esTicket = target.esTicket,
        esPlano = target.esPlano,
        bloques = bloquesAnimados,
    )
}

/**
 * Escala táctil elástica al pulsar para botones y tarjetas del Modo Normal.
 */
fun Modifier.tactilePressScale(
    pressedScale: Float = 0.96f,
    interactionSource: MutableInteractionSource,
): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = MotionSpecs.snappySpring(),
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Estado físico de pulsación Neo-Brutalista: al presionar, la pieza se hunde hacia su sombra dura
 * y rebota suavemente al soltar.
 */
@Composable
fun rememberBrutalPressOffset(
    interactionSource: MutableInteractionSource,
    maxX: Dp,
    maxY: Dp,
    enabled: Boolean = true,
): Pair<Dp, Dp> {
    val pressed by interactionSource.collectIsPressedAsState()
    val active = pressed && enabled
    val dx by animateDpAsState(
        targetValue = if (active) maxX * 0.78f else 0.dp,
        animationSpec = MotionSpecs.snappySpring(),
    )
    val dy by animateDpAsState(
        targetValue = if (active) maxY * 0.78f else 0.dp,
        animationSpec = MotionSpecs.snappySpring(),
    )
    return dx to dy
}

/**
 * Animación de entrada suave (fade + micro-desplazamiento vertical) que no oculta nada en @Preview.
 */
fun Modifier.staggeredEntrance(
    index: Int = 0,
    delayPerItemMs: Int = 35,
): Modifier = composed {
    if (LocalInspectionMode.current) return@composed this
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        val delayMs = (index * delayPerItemMs).coerceAtMost(240)
        if (delayMs > 0) kotlinx.coroutines.delay(delayMs.toLong())
        progress.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.82f, stiffness = 420f),
        )
    }
    this.graphicsLayer {
        val v = progress.value
        alpha = v.coerceIn(0f, 1f)
        translationY = (1f - v) * 18f
    }
}

fun Modifier.clickableNoRipple(
    enabled: Boolean = true,
    onClick: () -> Unit,
): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    this.clickable(
        interactionSource = source,
        indication = null,
        enabled = enabled,
        onClick = onClick,
    )
}
