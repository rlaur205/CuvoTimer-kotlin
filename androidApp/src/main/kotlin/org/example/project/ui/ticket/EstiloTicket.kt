package org.example.project.ui.ticket

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import org.example.project.theme.FuenteTicket
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaVisual
import org.example.project.ui.components.tactilePressScale

internal val TemaVisual.ticketTalon: Color
    get() = if (esOscuro) Color(0xFF1F2638) else Color(0xFFF1F5FA)

internal val TemaVisual.ticketBorde: Color
    get() = if (esOscuro) Color(0xFF334155) else Color(0xFF94A3B8)

internal val TemaVisual.ticketSombra: Color
    get() = if (esOscuro) Color(0xFF04060A) else Color(0xFF1E293B).copy(alpha = 0.14f)

internal val TemaVisual.ticketNaranja: Color
    get() = if (esOscuro) Color(0xFFFF7849) else Color(0xFFFF5A1F)

internal val TemaVisual.ticketNaranjaFondo: Color
    get() = if (esOscuro) Color(0xFF2D1912) else Color(0xFFFFF1EB)

internal val TemaVisual.ticketIndigo: Color
    get() = if (esOscuro) Color(0xFF7C8CFF) else Color(0xFF3B49DF)

internal val TemaVisual.ticketIndigoFondo: Color
    get() = if (esOscuro) Color(0xFF1A1E36) else Color(0xFFEEF0FF)

internal val TemaVisual.ticketTeal: Color
    get() = if (esOscuro) Color(0xFF2DD4BF) else Color(0xFF0D9488)

internal val TemaVisual.ticketTealFondo: Color
    get() = if (esOscuro) Color(0xFF102A27) else Color(0xFFE6FAF7)

internal val TemaVisual.ticketFucsia: Color
    get() = if (esOscuro) Color(0xFFFF4D94) else Color(0xFFE11D74)

internal val TemaVisual.ticketFucsiaFondo: Color
    get() = if (esOscuro) Color(0xFF2E1221) else Color(0xFFFDEBF3)

internal val TemaVisual.ticketOro: Color
    get() = if (esOscuro) Color(0xFFFACC15) else Color(0xFFCA8A04)

internal val TemaVisual.ticketOroFondo: Color
    get() = if (esOscuro) Color(0xFF2C250B) else Color(0xFFFEF9DB)

internal val TemaVisual.ticketVioleta: Color
    get() = if (esOscuro) Color(0xFFA78BFA) else Color(0xFF7C3AED)

internal val TemaVisual.ticketVioletaFondo: Color
    get() = if (esOscuro) Color(0xFF231B3A) else Color(0xFFF3EEFF)

internal fun TemaVisual.ticketTextoContraste(colorFondo: Color): Color =
    if (colorFondo.luminance() > 0.48f) Color(0xFF0F172A) else Color(0xFFFFFFFF)

internal fun TemaVisual.ticketParAcento(indice: Int): Pair<Color, Color> = when (indice % 6) {
    0 -> ticketIndigo to ticketIndigoFondo
    1 -> ticketNaranja to ticketNaranjaFondo
    2 -> ticketTeal to ticketTealFondo
    3 -> ticketFucsia to ticketFucsiaFondo
    4 -> ticketVioleta to ticketVioletaFondo
    else -> ticketOro to ticketOroFondo
}

/**
 * Fondo de escritorio de estudio para Ticket:
 * - Claro: gris pizarra frío (#E4E9F2) con micro-trama sutil de puntos.
 * - Oscuro: negro terciopelo VIP (#0D1017) con micro-trama sutil.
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
                Color(0xFF94A3B8).copy(alpha = 0.08f)
            } else {
                Color(0xFF334155).copy(alpha = 0.09f)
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
 * Recibo / Boleto con borde inferior dentado en zigzag y muescas laterales para la línea de corte.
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
    val ny = (h * sideNotchRatioY).coerceIn(cr + nr + 4f, h - toothHeightPx - nr - 4f)
    val teeth = teethCount.coerceAtLeast(6)
    val step = w / teeth
    val bottomBase = h - toothHeightPx

    return Path().apply {
        moveTo(cr, 0f)
        lineTo(w - cr, 0f)
        if (cr > 0f) quadraticTo(w, 0f, w, cr) else lineTo(w, 0f)
        if (nr > 0f) {
            lineTo(w, ny - nr)
            arcTo(Rect(w - nr, ny - nr, w + nr, ny + nr), -90f, -180f, false)
        }
        lineTo(w, bottomBase)
        for (i in teeth - 1 downTo 0) {
            lineTo((i + 0.5f) * step, h)
            lineTo(i * step, bottomBase)
        }
        if (nr > 0f) {
            lineTo(0f, ny + nr)
            arcTo(Rect(-nr, ny - nr, nr, ny + nr), 90f, -180f, false)
        }
        lineTo(0f, cr)
        if (cr > 0f) quadraticTo(0f, 0f, cr, 0f) else lineTo(0f, 0f)
        close()
    }
}

/**
 * Tarjeta estilo boleto de cine con esquinas mordidas cóncavas.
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
 * Tarjeta dentada inferior tipo recibo de taquilla con línea de corte superior al código de barras.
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
        sideNotchRatioY = ratioCorteY,
    )
    val sx = offsetSombraX.toPx()
    val sy = offsetSombraY.toPx()
    if (sx != 0f || sy != 0f) {
        translate(left = sx, top = sy) {
            drawPath(path, sombra)
        }
    }
    drawPath(path, fondo)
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
    if (grosorBorde > 0.dp) {
        drawPath(path, borde, style = Stroke(width = grosorBorde.toPx()))
    }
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
 * Botón táctil en forma de sello/boleto de cine con mordidas cóncavas.
 */
@Composable
internal fun TicketBotonBoletoCine(
    icon: ImageVector,
    contentDescription: String,
    colorFondo: Color,
    colorIcono: Color,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val tema = LocalTemaApp.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    Box(
        modifier = Modifier
            .size(42.dp)
            .offset(y = if (enabled && pressed) 1.5.dp else 0.dp)
            .tactilePressScale(0.95f, interactionSource)
            .alpha(if (enabled) 1f else 0.42f)
            .tarjetaBoletoCine(
                fondo = colorFondo,
                borde = tema.ticketBorde,
                sombra = tema.ticketSombra,
                muesca = 5.5.dp,
                grosorBorde = 1.2.dp,
                offsetSombraX = if (enabled && pressed) 0.5.dp else 1.5.dp,
                offsetSombraY = if (enabled && pressed) 1.dp else 2.5.dp,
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
            tint = colorIcono,
            modifier = Modifier.size(19.dp),
        )
    }
}

/**
 * Encabezado de sección estilo talón colorido + línea punteada perforada.
 */
@Composable
internal fun TicketEncabezadoSeccion(
    titulo: String,
    colorAcento: Color,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .tarjetaBoletoCine(
                    fondo = colorAcento,
                    borde = tema.ticketBorde,
                    sombra = tema.ticketSombra,
                    muesca = 4.dp,
                    grosorBorde = 1.dp,
                    offsetSombraX = 1.dp,
                    offsetSombraY = 2.dp,
                )
                .padding(horizontal = 12.dp, vertical = 5.dp),
        ) {
            Text(
                text = titulo.uppercase(),
                fontFamily = FuenteTicket,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                letterSpacing = 1.0.sp,
                color = tema.ticketTextoContraste(colorAcento),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Canvas(
            modifier = Modifier
                .weight(1f)
                .height(8.dp),
        ) {
            val y = size.height / 2f
            val dash = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()), 0f)
            drawLine(
                color = colorAcento.copy(alpha = 0.55f),
                start = Offset(0f, y),
                end = Offset((size.width - 10.dp.toPx()).coerceAtLeast(0f), y),
                strokeWidth = 1.2.dp.toPx(),
                pathEffect = dash,
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = colorAcento,
                radius = 3.dp.toPx(),
                center = Offset(size.width - 3.dp.toPx(), y),
            )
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
            token.startsWith("R") -> tema.ticketFucsia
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
