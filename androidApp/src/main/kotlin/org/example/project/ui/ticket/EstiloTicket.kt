package org.example.project.ui.ticket

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.theme.FuenteMonoCuvo
import org.example.project.theme.FuenteTicket
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaVisual
import org.example.project.ui.components.tactilePressScale

internal val TemaVisual.ticketTalon: Color
    get() = if (esOscuro) Color(0xFF242033) else Color(0xFFF1F7F4)

internal val TemaVisual.ticketBorde: Color
    get() = if (esOscuro) Color(0xFF3E3854) else Color(0xFF7D9C92)

internal val TemaVisual.ticketSombra: Color
    get() = if (esOscuro) Color(0xFF06040A) else Color(0xFF121A2B).copy(alpha = 0.14f)

internal val TemaVisual.ticketCoral: Color
    get() = if (esOscuro) Color(0xFFFF5C7A) else Color(0xFFE63956)

internal val TemaVisual.ticketCoralFondo: Color
    get() = if (esOscuro) Color(0xFF321824) else Color(0xFFFDECEF)

internal val TemaVisual.ticketNaranja: Color
    get() = if (esOscuro) Color(0xFFFF7B47) else Color(0xFFEE5A24)

internal val TemaVisual.ticketNaranjaFondo: Color
    get() = if (esOscuro) Color(0xFF331D15) else Color(0xFFFFF0EA)

internal val TemaVisual.ticketIndigo: Color
    get() = if (esOscuro) Color(0xFF7B8FFF) else Color(0xFF2E44C8)

internal val TemaVisual.ticketIndigoFondo: Color
    get() = if (esOscuro) Color(0xFF1C203D) else Color(0xFFEEF1FD)

internal val TemaVisual.ticketHeroIndigo: Color
    get() = if (esOscuro) Color(0xFF2A3372) else Color(0xFF2E44C8)

internal val TemaVisual.ticketTeal: Color
    get() = if (esOscuro) Color(0xFF2EE6A6) else Color(0xFF0B8E69)

internal val TemaVisual.ticketTealFondo: Color
    get() = if (esOscuro) Color(0xFF112C24) else Color(0xFFE6F8F2)

// Alias para mantener compatibilidad limpia con referencias existentes
internal val TemaVisual.ticketFucsia: Color
    get() = ticketCoral

internal val TemaVisual.ticketFucsiaFondo: Color
    get() = ticketCoralFondo

internal val TemaVisual.ticketOro: Color
    get() = if (esOscuro) Color(0xFFFFB830) else Color(0xFFD9820B)

internal val TemaVisual.ticketOroFondo: Color
    get() = if (esOscuro) Color(0xFF2E2212) else Color(0xFFFEF5E7)

internal val TemaVisual.ticketVioleta: Color
    get() = if (esOscuro) Color(0xFFC084FC) else Color(0xFF7334D9)

internal val TemaVisual.ticketVioletaFondo: Color
    get() = if (esOscuro) Color(0xFF26193A) else Color(0xFFF3ECFD)

internal fun TemaVisual.ticketTextoContraste(colorFondo: Color): Color =
    if (colorFondo.luminance() > 0.46f) Color(0xFF121A2B) else Color(0xFFFFFFFF)

internal fun TemaVisual.ticketParAcento(indice: Int): Pair<Color, Color> = when (indice % 6) {
    0 -> ticketTeal to ticketTealFondo
    1 -> ticketCoral to ticketCoralFondo
    2 -> ticketOro to ticketOroFondo
    3 -> ticketIndigo to ticketIndigoFondo
    4 -> ticketVioleta to ticketVioletaFondo
    else -> ticketNaranja to ticketNaranjaFondo
}

/**
 * Fondo de escritorio de estudio para Ticket:
 * - Claro: menta-jade fresco (#D7EBE4) con micro-trama sutil de puntos.
 * - Oscuro: ciruela-obsidiana aterciopelada (#110E19) con micro-trama sutil.
 */
@Composable
fun Modifier.fondoTicket(
    tema: TemaVisual,
    intentoActivo: Boolean = false,
): Modifier {
    if (!tema.esTicket) return this
    return this
        .background(tema.fondo)
        .drawBehind {
            if (intentoActivo) return@drawBehind
            val dotColor = if (tema.esOscuro) {
                Color(0xFFA69EC0).copy(alpha = 0.08f)
            } else {
                Color(0xFF2A5B4E).copy(alpha = 0.09f)
            }
            val step = 18.dp.toPx()
            val radius = 1.dp.toPx()
            var y = step * 0.5f
            while (y < size.height) {
                var x = step * 0.5f
                while (x < size.width) {
                    drawCircle(color = dotColor, radius = radius, center = Offset(x, y))
                    x += step
                }
                y += step
            }
        }
}

/**
 * Boleto de cine clásico: rectángulo con mordidas cóncavas en las 4 esquinas.
 */
internal fun crearPathBoletoCine(size: Size, notchPx: Float): Path {
    val w = size.width
    val h = size.height
    val r = notchPx.coerceAtMost(minOf(w, h) * 0.32f).coerceAtLeast(1f)
    return Path().apply {
        moveTo(r, 0f)
        lineTo(w - r, 0f)
        arcTo(Rect(w - r, -r, w + r, r), 180f, -90f, false)
        lineTo(w, h - r)
        arcTo(Rect(w - r, h - r, w + r, h + r), 270f, -90f, false)
        lineTo(r, h)
        arcTo(Rect(-r, h - r, r, h + r), 0f, -90f, false)
        lineTo(0f, r)
        arcTo(Rect(-r, -r, r, r), 90f, -90f, false)
        close()
    }
}

/**
 * Pase horizontal con esquinas redondeadas y muescas semicirculares laterales en [notchRatioY].
 */
internal fun crearPathBoletoPerforadoHorizontal(
    size: Size,
    radiusPx: Float,
    notchPx: Float,
    notchRatioY: Float,
): Path {
    val w = size.width
    val h = size.height
    val cr = radiusPx.coerceAtMost(minOf(w, h) * 0.3f).coerceAtLeast(0f)
    val nr = notchPx.coerceAtMost(h * 0.28f).coerceAtLeast(0f)
    val usarMuescas = notchRatioY > 0f && nr > 0f && h > (cr + nr) * 2f + 4f
    val ny = if (usarMuescas) {
        (h * notchRatioY).coerceIn(cr + nr + 2f, h - cr - nr - 2f)
    } else 0f

    return Path().apply {
        moveTo(cr, 0f)
        lineTo(w - cr, 0f)
        if (cr > 0f) quadraticTo(w, 0f, w, cr) else lineTo(w, 0f)
        if (usarMuescas) {
            lineTo(w, ny - nr)
            arcTo(Rect(w - nr, ny - nr, w + nr, ny + nr), -90f, -180f, false)
        }
        lineTo(w, h - cr)
        if (cr > 0f) quadraticTo(w, h, w - cr, h) else lineTo(w, h)
        lineTo(cr, h)
        if (cr > 0f) quadraticTo(0f, h, 0f, h - cr) else lineTo(0f, h)
        if (usarMuescas) {
            lineTo(0f, ny + nr)
            arcTo(Rect(-nr, ny - nr, nr, ny + nr), 90f, -180f, false)
        }
        lineTo(0f, cr)
        if (cr > 0f) quadraticTo(0f, 0f, cr, 0f) else lineTo(0f, 0f)
        close()
    }
}

/**
 * Mini-boleto de dos partes con muescas semicirculares superior e inferior en [notchRatioX].
 */
internal fun crearPathBoletoPerforadoVertical(
    size: Size,
    radiusPx: Float,
    notchPx: Float,
    notchRatioX: Float,
): Path {
    val w = size.width
    val h = size.height
    val cr = radiusPx.coerceAtMost(minOf(w, h) * 0.28f).coerceAtLeast(0f)
    val nr = notchPx.coerceAtMost(w * 0.16f).coerceAtLeast(0f)
    val usarMuescas = notchRatioX in 0.12f..0.88f && nr > 0f && w > (cr + nr) * 2f + 4f
    val nx = if (usarMuescas) {
        (w * notchRatioX).coerceIn(cr + nr + 2f, w - cr - nr - 2f)
    } else 0f

    return Path().apply {
        moveTo(cr, 0f)
        if (usarMuescas) {
            lineTo(nx - nr, 0f)
            arcTo(Rect(nx - nr, -nr, nx + nr, nr), 180f, -180f, false)
        }
        lineTo(w - cr, 0f)
        if (cr > 0f) quadraticTo(w, 0f, w, cr) else lineTo(w, 0f)
        lineTo(w, h - cr)
        if (cr > 0f) quadraticTo(w, h, w - cr, h) else lineTo(w, h)
        if (usarMuescas) {
            lineTo(nx + nr, h)
            arcTo(Rect(nx - nr, h - nr, nx + nr, h + nr), 0f, -180f, false)
        }
        lineTo(cr, h)
        if (cr > 0f) quadraticTo(0f, h, 0f, h - cr) else lineTo(0f, h)
        lineTo(0f, cr)
        if (cr > 0f) quadraticTo(0f, 0f, cr, 0f) else lineTo(0f, 0f)
        close()
    }
}

/**
 * Recibo / Boleto con borde inferior dentado en zigzag y muescas laterales opcionales.
 */
internal fun crearPathBoletoDentado(
    size: Size,
    radiusPx: Float,
    teethCount: Int,
    toothHeightPx: Float,
    sideNotchPx: Float,
    sideNotchRatioY: Float,
): Path {
    val w = size.width
    val h = size.height
    val cr = radiusPx.coerceAtMost(minOf(w, h) * 0.2f).coerceAtLeast(0f)
    val nr = sideNotchPx.coerceAtMost(h * 0.18f).coerceAtLeast(0f)
    val usarMuescas = sideNotchRatioY > 0f && nr > 0f && h > cr + toothHeightPx + nr * 2f + 8f
    val ny = if (usarMuescas) {
        (h * sideNotchRatioY).coerceIn(cr + nr + 4f, h - toothHeightPx - nr - 4f)
    } else 0f
    val teeth = teethCount.coerceAtLeast(6)
    val step = w / teeth
    val bottomBase = h - toothHeightPx

    return Path().apply {
        moveTo(cr, 0f)
        lineTo(w - cr, 0f)
        if (cr > 0f) quadraticTo(w, 0f, w, cr) else lineTo(w, 0f)
        if (usarMuescas) {
            lineTo(w, ny - nr)
            arcTo(Rect(w - nr, ny - nr, w + nr, ny + nr), -90f, -180f, false)
        }
        lineTo(w, bottomBase)
        for (i in teeth - 1 downTo 0) {
            lineTo((i + 0.5f) * step, h)
            lineTo(i * step, bottomBase)
        }
        if (usarMuescas) {
            lineTo(0f, ny + nr)
            arcTo(Rect(-nr, ny - nr, nr, ny + nr), 90f, -180f, false)
        }
        lineTo(0f, cr)
        if (cr > 0f) quadraticTo(0f, 0f, cr, 0f) else lineTo(0f, 0f)
        close()
    }
}

/**
 * Rollo de recibo térmico continuo con borde dentado en zigzag ARRIBA y ABAJO.
 */
internal fun crearPathBoletoDentadoDoble(
    size: Size,
    teethCount: Int,
    toothHeightPx: Float,
): Path {
    val w = size.width
    val h = size.height
    val teeth = teethCount.coerceAtLeast(6)
    val step = w / teeth
    val th = toothHeightPx.coerceAtMost(h * 0.18f).coerceAtLeast(1f)
    return Path().apply {
        moveTo(0f, th)
        for (i in 0 until teeth) {
            lineTo((i + 0.5f) * step, 0f)
            lineTo((i + 1) * step, th)
        }
        lineTo(w, h - th)
        for (i in teeth - 1 downTo 0) {
            lineTo((i + 0.5f) * step, h)
            lineTo(i * step, h - th)
        }
        close()
    }
}

/**
 * Tira continua de boletos de rifa conectados:
 * - Extremos izquierdo y derecho rasgados en zigzag.
 * - Muescas semicirculares superior e inferior dividiendo exactamente [segmentos] compartimentos.
 */
internal fun crearPathTiraRifaHorizontal(
    size: Size,
    teethPerSide: Int,
    toothDepthPx: Float,
    segmentos: Int,
    notchRadiusPx: Float,
): Path {
    val w = size.width
    val h = size.height
    val teeth = teethPerSide.coerceAtLeast(3)
    val td = toothDepthPx.coerceAtMost(w * 0.08f).coerceAtLeast(1f)
    val nr = notchRadiusPx.coerceAtMost(h * 0.16f).coerceAtLeast(1f)
    val segs = segmentos.coerceAtLeast(2)
    val innerW = (w - td * 2f).coerceAtLeast(1f)
    val stepY = h / teeth

    return Path().apply {
        moveTo(td, 0f)
        for (i in 1 until segs) {
            val nx = td + innerW * (i.toFloat() / segs)
            lineTo(nx - nr, 0f)
            arcTo(Rect(nx - nr, -nr, nx + nr, nr), 180f, -180f, false)
        }
        lineTo(w - td, 0f)
        for (i in 0 until teeth) {
            lineTo(w, (i + 0.5f) * stepY)
            lineTo(w - td, (i + 1) * stepY)
        }
        for (i in segs - 1 downTo 1) {
            val nx = td + innerW * (i.toFloat() / segs)
            lineTo(nx + nr, h)
            arcTo(Rect(nx - nr, h - nr, nx + nr, h + nr), 0f, -180f, false)
        }
        lineTo(td, h)
        for (i in teeth - 1 downTo 0) {
            lineTo(0f, (i + 0.5f) * stepY)
            lineTo(td, i * stepY)
        }
        close()
    }
}

/**
 * Tira continua de rifa horizontal con dientes en los extremos, muescas de corte y divisiones punteadas.
 */
@Composable
fun Modifier.tiraRifaHorizontal(
    fondo: Color,
    borde: Color,
    sombra: Color,
    segmentos: Int,
    dientesPorLado: Int = 5,
    profundidadDiente: Dp = 4.dp,
    muesca: Dp = 3.5.dp,
    grosorBorde: Dp = 1.1.dp,
    offsetSombraX: Dp = 1.dp,
    offsetSombraY: Dp = 2.5.dp,
): Modifier = this.drawBehind {
    val td = profundidadDiente.toPx()
    val nr = muesca.toPx()
    val path = crearPathTiraRifaHorizontal(
        size = size,
        teethPerSide = dientesPorLado,
        toothDepthPx = td,
        segmentos = segmentos,
        notchRadiusPx = nr,
    )
    val sx = offsetSombraX.toPx()
    val sy = offsetSombraY.toPx()
    if (sx != 0f || sy != 0f) {
        translate(left = sx, top = sy) {
            drawPath(path, sombra)
        }
    }
    drawPath(path, fondo)

    val innerW = (size.width - td * 2f).coerceAtLeast(1f)
    val dash = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 3.dp.toPx()), 0f)
    for (i in 1 until segmentos) {
        val x = td + innerW * (i.toFloat() / segmentos)
        drawLine(
            color = borde.copy(alpha = 0.45f),
            start = Offset(x, nr + 2.dp.toPx()),
            end = Offset(x, size.height - nr - 2.dp.toPx()),
            strokeWidth = 1.dp.toPx(),
            pathEffect = dash,
        )
    }

    if (grosorBorde > 0.dp) {
        drawPath(path, borde, style = Stroke(width = grosorBorde.toPx()))
    }
}

/**
 * Recibo térmico continuo con dientes arriba y abajo + franja superior de color opcional.
 */
@Composable
fun Modifier.reciboDentadoDoble(
    fondo: Color,
    borde: Color,
    sombra: Color,
    dientes: Int = 20,
    altoDiente: Dp = 4.5.dp,
    franjaSuperior: Color? = null,
    grosorBorde: Dp = 1.1.dp,
    offsetSombraX: Dp = 1.5.dp,
    offsetSombraY: Dp = 3.dp,
): Modifier = this.drawBehind {
    val th = altoDiente.toPx()
    val path = crearPathBoletoDentadoDoble(size, dientes, th)
    val sx = offsetSombraX.toPx()
    val sy = offsetSombraY.toPx()
    if (sx != 0f || sy != 0f) {
        translate(left = sx, top = sy) {
            drawPath(path, sombra)
        }
    }
    clipPath(path) {
        drawRect(color = fondo, topLeft = Offset.Zero, size = size)
        if (franjaSuperior != null) {
            drawRect(
                color = franjaSuperior,
                topLeft = Offset.Zero,
                size = Size(size.width, th + 3.5.dp.toPx()),
            )
        }
    }
    if (grosorBorde > 0.dp) {
        drawPath(path, borde, style = Stroke(width = grosorBorde.toPx()))
    }
}

/**
 * Tarjeta estilo boleto de cine con mordidas cóncavas en las 4 esquinas.
 */
@Composable
fun Modifier.tarjetaBoletoCine(
    fondo: Color,
    borde: Color,
    sombra: Color,
    muesca: Dp = 6.dp,
    grosorBorde: Dp = 1.2.dp,
    offsetSombraX: Dp = 1.5.dp,
    offsetSombraY: Dp = 3.dp,
    mostrarPerforacionPunto: Color? = null,
): Modifier = this.drawBehind {
    val path = crearPathBoletoCine(size, muesca.toPx())
    val sx = offsetSombraX.toPx()
    val sy = offsetSombraY.toPx()
    if (sx != 0f || sy != 0f) {
        translate(left = sx, top = sy) {
            drawPath(path, sombra)
        }
    }
    drawPath(path, fondo)
    if (grosorBorde > 0.dp) {
        drawPath(path, borde, style = Stroke(width = grosorBorde.toPx()))
    }
    if (mostrarPerforacionPunto != null) {
        drawCircle(
            color = mostrarPerforacionPunto,
            radius = 2.dp.toPx(),
            center = Offset(size.width - 7.dp.toPx(), size.height * 0.5f),
        )
    }
}

/**
 * Pase horizontal con muescas semicirculares laterales y línea punteada de corte opcional.
 */
@Composable
fun Modifier.tarjetaBoletoPerforado(
    fondo: Color,
    borde: Color,
    sombra: Color,
    radio: Dp = 14.dp,
    muesca: Dp = 7.dp,
    ratioCorteY: Float = 0.5f,
    mostrarPerforacion: Boolean = true,
    colorPerforacion: Color = borde.copy(alpha = 0.55f),
    grosorBorde: Dp = 1.2.dp,
    offsetSombraX: Dp = 1.5.dp,
    offsetSombraY: Dp = 3.5.dp,
): Modifier = this.drawBehind {
    val path = crearPathBoletoPerforadoHorizontal(size, radio.toPx(), muesca.toPx(), ratioCorteY)
    val sx = offsetSombraX.toPx()
    val sy = offsetSombraY.toPx()
    if (sx != 0f || sy != 0f) {
        translate(left = sx, top = sy) {
            drawPath(path, sombra)
        }
    }
    drawPath(path, fondo)
    if (mostrarPerforacion && ratioCorteY > 0f) {
        val nr = muesca.toPx()
        val cr = radio.toPx()
        val ny = (size.height * ratioCorteY).coerceIn(cr + nr + 2f, size.height - cr - nr - 2f)
        val dash = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()), 0f)
        drawLine(
            color = colorPerforacion,
            start = Offset(nr + 3.dp.toPx(), ny),
            end = Offset(size.width - nr - 3.dp.toPx(), ny),
            strokeWidth = 1.1.dp.toPx(),
            pathEffect = dash,
            cap = StrokeCap.Round,
        )
    }
    if (grosorBorde > 0.dp) {
        drawPath(path, borde, style = Stroke(width = grosorBorde.toPx()))
    }
}

/**
 * Boleto de dos partes (Talón izquierdo vibrante + Cuerpo principal nítido)
 * separado por muescas superior/inferior y línea punteada vertical.
 */
@Composable
fun Modifier.tarjetaBoletoDosPartes(
    colorTalon: Color,
    colorCuerpo: Color,
    colorBorde: Color,
    colorSombra: Color,
    ratioTalon: Float = 0.36f,
    radio: Dp = 12.dp,
    muesca: Dp = 5.5.dp,
    grosorBorde: Dp = 1.2.dp,
    offsetSombraX: Dp = 1.5.dp,
    offsetSombraY: Dp = 3.dp,
): Modifier = this.drawBehind {
    val path = crearPathBoletoPerforadoVertical(size, radio.toPx(), muesca.toPx(), ratioTalon)
    val sx = offsetSombraX.toPx()
    val sy = offsetSombraY.toPx()
    if (sx != 0f || sy != 0f) {
        translate(left = sx, top = sy) {
            drawPath(path, colorSombra)
        }
    }
    val splitX = size.width * ratioTalon
    clipPath(path) {
        drawRect(color = colorTalon, topLeft = Offset.Zero, size = Size(splitX, size.height))
        drawRect(color = colorCuerpo, topLeft = Offset(splitX, 0f), size = Size(size.width - splitX, size.height))
    }
    val nr = muesca.toPx()
    val dash = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.5.dp.toPx()), 0f)
    drawLine(
        color = colorBorde.copy(alpha = 0.7f),
        start = Offset(splitX, nr + 2.dp.toPx()),
        end = Offset(splitX, size.height - nr - 2.dp.toPx()),
        strokeWidth = 1.dp.toPx(),
        pathEffect = dash,
        cap = StrokeCap.Round,
    )
    if (grosorBorde > 0.dp) {
        drawPath(path, colorBorde, style = Stroke(width = grosorBorde.toPx()))
    }
}

/**
 * Tarjeta dentada inferior tipo recibo de taquilla con línea de corte opcional.
 */
@Composable
fun Modifier.tarjetaBoletoDentado(
    fondo: Color,
    borde: Color,
    sombra: Color,
    radio: Dp = 14.dp,
    dientes: Int = 18,
    altoDiente: Dp = 5.dp,
    muescaLateral: Dp = 6.5.dp,
    ratioCorteY: Float = 0.80f,
    mostrarPerforacion: Boolean = true,
    grosorBorde: Dp = 1.2.dp,
    offsetSombraX: Dp = 1.5.dp,
    offsetSombraY: Dp = 3.5.dp,
): Modifier = this.drawBehind {
    val path = crearPathBoletoDentado(
        size = size,
        radiusPx = radio.toPx(),
        teethCount = dientes,
        toothHeightPx = altoDiente.toPx(),
        sideNotchPx = muescaLateral.toPx(),
        sideNotchRatioY = if (mostrarPerforacion) ratioCorteY else 0f,
    )
    val sx = offsetSombraX.toPx()
    val sy = offsetSombraY.toPx()
    if (sx != 0f || sy != 0f) {
        translate(left = sx, top = sy) {
            drawPath(path, sombra)
        }
    }
    drawPath(path, fondo)
    if (mostrarPerforacion && ratioCorteY > 0f) {
        val nr = muescaLateral.toPx()
        val ny = (size.height * ratioCorteY).coerceIn(radio.toPx() + nr + 4f, size.height - altoDiente.toPx() - nr - 4f)
        val dash = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()), 0f)
        drawLine(
            color = borde.copy(alpha = 0.55f),
            start = Offset(nr + 3.dp.toPx(), ny),
            end = Offset(size.width - nr - 3.dp.toPx(), ny),
            strokeWidth = 1.1.dp.toPx(),
            pathEffect = dash,
            cap = StrokeCap.Round,
        )
    }
    if (grosorBorde > 0.dp) {
        drawPath(path, borde, style = Stroke(width = grosorBorde.toPx()))
    }
}

/**
 * Sello de goma circular inclinado con doble anillo concéntrico (sello de taquilla/aduana).
 */
@Composable
internal fun TicketSelloGomaCircular(
    texto: String,
    colorTinta: Color,
    rotacionGrados: Float = -8f,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(58.dp)
            .rotate(rotacionGrados)
            .drawBehind {
                val outerR = size.minDimension / 2f - 2.dp.toPx()
                val innerR = outerR - 4.5.dp.toPx()
                drawCircle(
                    color = colorTinta.copy(alpha = 0.10f),
                    radius = outerR,
                )
                drawCircle(
                    color = colorTinta,
                    radius = outerR,
                    style = Stroke(width = 2.dp.toPx()),
                )
                drawCircle(
                    color = colorTinta.copy(alpha = 0.72f),
                    radius = innerR,
                    style = Stroke(width = 1.dp.toPx()),
                )
                // Dos pequeños puntos en los arcos superior e inferior
                drawCircle(
                    color = colorTinta,
                    radius = 1.8.dp.toPx(),
                    center = Offset(size.width / 2f, center.y - innerR + 4.dp.toPx()),
                )
                drawCircle(
                    color = colorTinta,
                    radius = 1.8.dp.toPx(),
                    center = Offset(size.width / 2f, center.y + innerR - 4.dp.toPx()),
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = texto.uppercase(),
            fontFamily = FuenteTicket,
            fontWeight = FontWeight.Black,
            fontSize = 15.sp,
            letterSpacing = 0.6.sp,
            color = colorTinta,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Separador de sección exclusivo de Ticket:
 * Tijeras vectoriales a la izquierda + línea punteada de corte + sello centrado con puntos perforados.
 */
@Composable
internal fun TicketSeparadorCorte(
    titulo: String,
    colorAcento: Color,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Icono vectorial de tijeras en Canvas + línea punteada izquierda
        Canvas(
            modifier = Modifier
                .weight(1f)
                .height(14.dp),
        ) {
            val cy = size.height / 2f
            val r = 2.6.dp.toPx()
            val scColor = colorAcento.copy(alpha = 0.85f)
            // Anillos de las tijeras
            drawCircle(scColor, radius = r, center = Offset(r + 1.dp.toPx(), cy - 3.2.dp.toPx()), style = Stroke(1.3.dp.toPx()))
            drawCircle(scColor, radius = r, center = Offset(r + 1.dp.toPx(), cy + 3.2.dp.toPx()), style = Stroke(1.3.dp.toPx()))
            // Cuchillas cruzadas
            drawLine(scColor, Offset(r * 2f + 1.dp.toPx(), cy - 2.5.dp.toPx()), Offset(13.dp.toPx(), cy + 2.5.dp.toPx()), strokeWidth = 1.3.dp.toPx(), cap = StrokeCap.Round)
            drawLine(scColor, Offset(r * 2f + 1.dp.toPx(), cy + 2.5.dp.toPx()), Offset(13.dp.toPx(), cy - 2.5.dp.toPx()), strokeWidth = 1.3.dp.toPx(), cap = StrokeCap.Round)
            // Línea punteada de corte hacia el centro
            val startX = 17.dp.toPx()
            if (size.width > startX + 4.dp.toPx()) {
                val dash = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.5.dp.toPx()), 0f)
                drawLine(
                    color = colorAcento.copy(alpha = 0.55f),
                    start = Offset(startX, cy),
                    end = Offset(size.width, cy),
                    strokeWidth = 1.1.dp.toPx(),
                    pathEffect = dash,
                )
            }
        }

        // Sello centrado con puntos perforados laterales
        Row(
            modifier = Modifier
                .tarjetaBoletoCine(
                    fondo = tema.superficie,
                    borde = colorAcento,
                    sombra = tema.ticketSombra,
                    muesca = 4.dp,
                    grosorBorde = 1.2.dp,
                    offsetSombraX = 1.dp,
                    offsetSombraY = 2.dp,
                )
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(Modifier.size(5.dp).clip(CircleShape).background(colorAcento))
            Text(
                text = titulo.uppercase(),
                fontFamily = FuenteTicket,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
                letterSpacing = 0.9.sp,
                color = tema.texto,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Box(Modifier.size(5.dp).clip(CircleShape).background(colorAcento))
        }

        // Línea punteada derecha hasta punto final
        Canvas(
            modifier = Modifier
                .weight(1f)
                .height(14.dp),
        ) {
            val cy = size.height / 2f
            val dash = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.5.dp.toPx()), 0f)
            drawLine(
                color = colorAcento.copy(alpha = 0.55f),
                start = Offset(0f, cy),
                end = Offset((size.width - 7.dp.toPx()).coerceAtLeast(0f), cy),
                strokeWidth = 1.1.dp.toPx(),
                pathEffect = dash,
            )
            drawCircle(
                color = colorAcento,
                radius = 2.5.dp.toPx(),
                center = Offset(size.width - 2.5.dp.toPx(), cy),
            )
        }
    }
}

/**
 * Encabezado de sección compacto (usado en otras pantallas/ajustes cuando aplique).
 */
@Composable
internal fun TicketEncabezadoSeccion(
    titulo: String,
    colorAcento: Color,
    modifier: Modifier = Modifier,
) {
    TicketSeparadorCorte(titulo = titulo, colorAcento = colorAcento, modifier = modifier)
}

/**
 * Código de barras vectorial decorativo (sin texto inventado).
 */
@Composable
internal fun TicketBarcodeDecorativo(
    color: Color,
    modifier: Modifier = Modifier,
    vertical: Boolean = false,
) {
    val pattern = remember {
        floatArrayOf(
            2f, 1.5f, 1f, 2f, 3f, 1f, 1.5f, 2.5f, 1f, 1f,
            2.5f, 1.5f, 1.5f, 2f, 1f, 3f, 1.5f, 1f, 2f, 1.5f,
            1f, 2.5f, 1.5f, 1f, 2f, 1f, 3f, 1.5f, 1.5f, 2f,
            1f, 2.5f, 1f, 1.5f, 2f, 1f, 1.5f, 2f, 2.5f, 1f,
        )
    }
    Canvas(modifier = modifier) {
        if (vertical) {
            val totalUnits = pattern.sum()
            val unit = (size.height / totalUnits).coerceAtLeast(0.5f)
            var y = 0f
            pattern.forEachIndexed { idx, w ->
                val h = w * unit
                if (idx % 2 == 0) {
                    drawRect(color = color, topLeft = Offset(0f, y), size = Size(size.width, h))
                }
                y += h
            }
        } else {
            val totalUnits = pattern.sum()
            val unit = (size.width / totalUnits).coerceAtLeast(0.5f)
            var x = 0f
            pattern.forEachIndexed { idx, w ->
                val bw = w * unit
                if (idx % 2 == 0) {
                    drawRect(color = color, topLeft = Offset(x, 0f), size = Size(bw, size.height))
                }
                x += bw
            }
        }
    }
}

/**
 * Colorea cada movimiento del scramble con la paleta vibrante Ticket.
 */
internal fun colorearScrambleTicket(scramble: String, tema: TemaVisual): AnnotatedString = buildAnnotatedString {
    val tokens = scramble.split(" ")
    tokens.forEachIndexed { idx, token ->
        if (idx > 0) append(" ")
        val color = when {
            token.startsWith("U") -> tema.ticketNaranja
            token.startsWith("D") -> tema.ticketOro
            token.startsWith("R") -> tema.ticketCoral
            token.startsWith("L") -> tema.ticketTeal
            token.startsWith("F") -> tema.ticketIndigo
            token.startsWith("B") -> tema.ticketVioleta
            else -> tema.texto
        }
        withStyle(SpanStyle(color = color)) {
            append(token)
        }
    }
}

/**
 * Cabecera estándar de pantalla en estilo Ticket con regla punteada inferior.
 */
@Composable
internal fun TicketTopHeader(
    titulo: String,
    modifier: Modifier = Modifier,
    subtitulo: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    val tema = LocalTemaApp.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leading != null) {
                leading()
                Spacer(Modifier.width(10.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    fontFamily = FuenteTicket,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (leading != null) 24.sp else 30.sp,
                    letterSpacing = 0.4.sp,
                    color = tema.texto,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitulo.isNullOrBlank()) {
                    Text(
                        text = subtitulo,
                        fontFamily = FuenteMonoCuvo,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp,
                        color = tema.textoSecundario,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (trailing != null) {
                Spacer(Modifier.width(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    content = trailing,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        TicketDivisorPunteado()
    }
}

/**
 * Botón de icono táctil con silueta de boleto de cine.
 */
@Composable
internal fun TicketBotonIcono(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = LocalTemaApp.current.superficie,
    tint: Color = LocalTemaApp.current.texto,
    enabled: Boolean = true,
) {
    val tema = LocalTemaApp.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    Box(
        modifier = modifier
            .size(40.dp)
            .offset(y = if (enabled && pressed) 1.5.dp else 0.dp)
            .tactilePressScale(0.95f, interactionSource)
            .alpha(if (enabled) 1f else 0.42f)
            .tarjetaBoletoCine(
                fondo = containerColor,
                borde = tema.ticketBorde,
                sombra = tema.ticketSombra,
                muesca = 4.5.dp,
                grosorBorde = 1.1.dp,
                offsetSombraX = if (enabled && pressed) 0.5.dp else 1.dp,
                offsetSombraY = if (enabled && pressed) 1.dp else 2.dp,
            )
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

/**
 * Botón de acción principal en forma de boleto de cine con tipografía condensada.
 */
@Composable
internal fun TicketBotonAccion(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = LocalTemaApp.current.ticketCoral,
    contentColor: Color = LocalTemaApp.current.ticketTextoContraste(containerColor),
    enabled: Boolean = true,
    icono: ImageVector? = null,
) {
    val tema = LocalTemaApp.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    Row(
        modifier = modifier
            .offset(y = if (enabled && pressed) 1.5.dp else 0.dp)
            .tactilePressScale(0.97f, interactionSource)
            .alpha(if (enabled) 1f else 0.45f)
            .tarjetaBoletoCine(
                fondo = containerColor,
                borde = tema.ticketBorde,
                sombra = tema.ticketSombra,
                muesca = 5.5.dp,
                grosorBorde = 1.2.dp,
                offsetSombraX = if (enabled && pressed) 0.5.dp else 1.5.dp,
                offsetSombraY = if (enabled && pressed) 1.dp else 3.dp,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icono != null) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp),
            )
        }
        Text(
            text = texto.uppercase(),
            fontFamily = FuenteTicket,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            letterSpacing = 0.8.sp,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Etiqueta compacta estilo talón de boleto.
 */
@Composable
internal fun TicketEtiquetaBoleto(
    texto: String,
    colorFondo: Color,
    colorTexto: Color = LocalTemaApp.current.ticketTextoContraste(colorFondo),
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    Box(
        modifier = modifier
            .tarjetaBoletoCine(
                fondo = colorFondo,
                borde = tema.ticketBorde,
                sombra = tema.ticketSombra,
                muesca = 3.5.dp,
                grosorBorde = 1.dp,
                offsetSombraX = 0.5.dp,
                offsetSombraY = 1.5.dp,
            )
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = texto.uppercase(),
            fontFamily = FuenteTicket,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            letterSpacing = 0.7.sp,
            color = colorTexto,
            maxLines = 1,
            softWrap = false,
        )
    }
}

/**
 * Divisor horizontal punteado de corte.
 */
@Composable
internal fun TicketDivisorPunteado(modifier: Modifier = Modifier) {
    val tema = LocalTemaApp.current
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(2.dp),
    ) {
        val dash = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()), 0f)
        drawLine(
            color = tema.ticketBorde.copy(alpha = 0.45f),
            start = Offset(0f, size.height / 2f),
            end = Offset(size.width, size.height / 2f),
            strokeWidth = 1.dp.toPx(),
            pathEffect = dash,
        )
    }
}
