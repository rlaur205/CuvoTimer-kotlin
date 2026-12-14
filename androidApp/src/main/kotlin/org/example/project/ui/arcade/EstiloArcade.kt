package org.example.project.ui.arcade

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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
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
import org.example.project.theme.FuenteArcade
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaVisual

internal val TemaVisual.arcadeSuperficieProfunda: Color
    get() = if (esOscuro) Color(0xFF03061A) else Color(0xFFE6F2FF)

internal val TemaVisual.arcadeAmarillo: Color
    get() = if (esOscuro) Color(0xFFFFD93B) else Color(0xFFE59F00)

internal val TemaVisual.arcadeAmarilloFondo: Color
    get() = if (esOscuro) Color(0xFF241D0B) else Color(0xFFFFF5CC)

internal val TemaVisual.arcadeMagenta: Color
    get() = if (esOscuro) Color(0xFFFF44B7) else Color(0xFFD81E78)

internal val TemaVisual.arcadeMagentaFondo: Color
    get() = if (esOscuro) Color(0xFF2B0B26) else Color(0xFFFFD9EE)

internal val TemaVisual.arcadeCian: Color
    get() = if (esOscuro) Color(0xFF00F0FF) else Color(0xFF0086B8)

internal val TemaVisual.arcadeCianFondo: Color
    get() = if (esOscuro) Color(0xFF072438) else Color(0xFFD6F5FF)

internal val TemaVisual.arcadeRojo: Color
    get() = if (esOscuro) Color(0xFFFF3B4E) else Color(0xFFDC2638)

internal val TemaVisual.arcadeRojoFondo: Color
    get() = if (esOscuro) Color(0xFF2E0B18) else Color(0xFFFFDCE0)

internal val TemaVisual.arcadeVerde: Color
    get() = if (esOscuro) Color(0xFF2DFF6B) else Color(0xFF10963E)

internal val TemaVisual.arcadeVerdeFondo: Color
    get() = if (esOscuro) Color(0xFF07291A) else Color(0xFFD5F7E0)

internal val TemaVisual.arcadeNaranja: Color
    get() = if (esOscuro) Color(0xFFFF8A1F) else Color(0xFFD95C08)

internal val TemaVisual.arcadeNaranjaFondo: Color
    get() = if (esOscuro) Color(0xFF2B180A) else Color(0xFFFFE6D1)

internal val TemaVisual.arcadeAzul: Color
    get() = if (esOscuro) Color(0xFF4B7BFF) else Color(0xFF1F47D6)

internal val TemaVisual.arcadeAzulFondo: Color
    get() = if (esOscuro) Color(0xFF0C1A4A) else Color(0xFFDCE6FF)

internal val TemaVisual.arcadeSombra: Color
    get() = if (esOscuro) Color(0xFF02030D) else Color(0xFF14205C)

internal val TemaVisual.arcadeTextoSobreClaro: Color
    get() = Color(0xFF0E1642)

internal val TemaVisual.arcadeTextoSobreOscuro: Color
    get() = Color(0xFFFFFFFF)

internal fun TemaVisual.arcadeParAcento(indice: Int): Pair<Color, Color> = when (indice % 6) {
    0 -> arcadeCian to arcadeCianFondo
    1 -> arcadeAmarillo to arcadeAmarilloFondo
    2 -> arcadeMagenta to arcadeMagentaFondo
    3 -> arcadeVerde to arcadeVerdeFondo
    4 -> arcadeNaranja to arcadeNaranjaFondo
    else -> arcadeAzul to arcadeAzulFondo
}

/**
 * Fondo retro Arcade:
 * - Oscuro: cobalto profundo de medianoche Pac-Man con scanlines sutiles y estrellas pixeladas.
 * - Claro: cielo diurno estilo Mario con nubes escalonadas y trama de puntos sutil.
 */
@Composable
fun Modifier.fondoArcade(
    tema: TemaVisual,
    intentoActivo: Boolean = false,
): Modifier {
    if (!tema.esArcade) return this
    return this
        .background(tema.fondo)
        .drawBehind {
            val w = size.width
            val h = size.height
            val px = 2.5.dp.toPx()

            if (tema.esOscuro) {
                var y = 0f
                while (y < h) {
                    drawLine(
                        color = Color.Black.copy(alpha = if (intentoActivo) 0.04f else 0.09f),
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.dp.toPx(),
                    )
                    y += 4.dp.toPx()
                }
                if (!intentoActivo) {
                    val estrellas = listOf(
                        Triple(0.08f, 0.16f, Color(0xFFFFD93B)),
                        Triple(0.24f, 0.25f, Color(0xFFFFFFFF)),
                        Triple(0.84f, 0.18f, Color(0xFF00F0FF)),
                        Triple(0.91f, 0.32f, Color(0xFFFF44B7)),
                        Triple(0.14f, 0.49f, Color(0xFF00F0FF)),
                        Triple(0.79f, 0.53f, Color(0xFFFFD93B)),
                        Triple(0.06f, 0.72f, Color(0xFFFFFFFF)),
                        Triple(0.93f, 0.67f, Color(0xFF2DFF6B)),
                    )
                    estrellas.forEach { (fx, fy, col) ->
                        drawRect(col.copy(alpha = 0.50f), Offset(w * fx, h * fy), Size(px, px))
                    }
                    listOf(
                        Triple(0.16f, 0.36f, Color(0xFFFFD93B)),
                        Triple(0.87f, 0.42f, Color(0xFF00F0FF)),
                    ).forEach { (fx, fy, col) ->
                        val cx = w * fx
                        val cy = h * fy
                        val c = col.copy(alpha = 0.42f)
                        drawRect(c, Offset(cx - px, cy), Size(px, px))
                        drawRect(c, Offset(cx + px, cy), Size(px, px))
                        drawRect(c, Offset(cx, cy - px), Size(px, px))
                        drawRect(c, Offset(cx, cy + px), Size(px, px))
                    }
                }
            } else {
                val dotColor = tema.linea.copy(alpha = if (intentoActivo) 0.03f else 0.055f)
                val step = 18.dp.toPx()
                var gx = step * 0.5f
                while (gx < w) {
                    var gy = step * 0.5f
                    while (gy < h) {
                        drawRect(dotColor, Offset(gx, gy), Size(1.5.dp.toPx(), 1.5.dp.toPx()))
                        gy += step
                    }
                    gx += step
                }
                if (!intentoActivo) {
                    val cloudColor = Color.White.copy(alpha = 0.40f)
                    fun drawPixelCloud(cx: Float, cy: Float, u: Float) {
                        drawRect(cloudColor, Offset(cx - u * 2f, cy), Size(u * 4f, u))
                        drawRect(cloudColor, Offset(cx - u * 3f, cy + u), Size(u * 6f, u))
                        drawRect(cloudColor, Offset(cx - u, cy - u), Size(u * 2f, u))
                    }
                    drawPixelCloud(w * 0.16f, h * 0.25f, 7.dp.toPx())
                    drawPixelCloud(w * 0.82f, h * 0.36f, 6.dp.toPx())
                }
            }
        }
}

internal fun crearPathPixelRect(w: Float, h: Float, p: Float): Path = Path().apply {
    moveTo(p, 0f)
    lineTo(w - p, 0f)
    lineTo(w - p, p)
    lineTo(w, p)
    lineTo(w, h - p)
    lineTo(w - p, h - p)
    lineTo(w - p, h)
    lineTo(p, h)
    lineTo(p, h - p)
    lineTo(0f, h - p)
    lineTo(0f, p)
    lineTo(p, p)
    close()
}

internal fun crearPathCirculoPixel(w: Float, h: Float, p: Float): Path = Path().apply {
    val p2 = p * 2f
    moveTo(p2, 0f)
    lineTo(w - p2, 0f)
    lineTo(w - p2, p)
    lineTo(w - p, p)
    lineTo(w - p, p2)
    lineTo(w, p2)
    lineTo(w, h - p2)
    lineTo(w - p, h - p2)
    lineTo(w - p, h - p)
    lineTo(w - p2, h - p)
    lineTo(w - p2, h)
    lineTo(p2, h)
    lineTo(p2, h - p)
    lineTo(p, h - p)
    lineTo(p, h - p2)
    lineTo(0f, h - p2)
    lineTo(0f, p2)
    lineTo(p, p2)
    lineTo(p, p)
    lineTo(p2, p)
    close()
}

/**
 * Marco 100% pixelado 8-bit con esquinas redondeadas en 2 escalones de píxeles, sombra sólida y doble riel opcional.
 */
internal fun Modifier.marcoPixelArcade(
    fondo: Color,
    borde: Color,
    sombra: Color,
    paso: Dp = 3.dp,
    dobleLinea: Boolean = true,
    offsetSombraX: Dp = 2.dp,
    offsetSombraY: Dp = 4.dp,
): Modifier = this
    .padding(end = offsetSombraX, bottom = offsetSombraY)
    .drawBehind {
        val w = size.width
        val h = size.height
        val p = paso.toPx().coerceAtMost(minOf(w, h) * 0.22f)
        val sx = offsetSombraX.toPx()
        val sy = offsetSombraY.toPx()
        val stroke = 2.dp.toPx()

        if (sx > 0f || sy > 0f) {
            val shadowPath = crearPathCirculoPixel(w, h, p)
            shadowPath.translate(Offset(sx, sy))
            drawPath(shadowPath, color = sombra)
        }

        val boxPath = crearPathCirculoPixel(w, h, p)
        drawPath(boxPath, color = fondo)
        drawPath(boxPath, color = borde, style = Stroke(width = stroke))

        if (dobleLinea && w > 16f && h > 16f) {
            val inset = 4.5.dp.toPx()
            val innerW = (w - inset * 2f).coerceAtLeast(1f)
            val innerH = (h - inset * 2f).coerceAtLeast(1f)
            val innerP = (p * 0.72f).coerceAtMost(minOf(innerW, innerH) * 0.20f)
            val innerPath = crearPathCirculoPixel(innerW, innerH, innerP)
            innerPath.translate(Offset(inset, inset))
            drawPath(innerPath, color = borde.copy(alpha = 0.36f), style = Stroke(width = 1.1.dp.toPx()))
        }
    }

/**
 * Placa compacta pixelada (1 escalón) para insignias de métrica y botones pequeños ↗.
 */
internal fun Modifier.placaPixelArcade(
    fondo: Color,
    borde: Color,
    paso: Dp = 2.8.dp,
    grosorBorde: Dp = 1.4.dp,
): Modifier = this.drawBehind {
    val w = size.width
    val h = size.height
    val p = paso.toPx().coerceAtMost(minOf(w, h) * 0.28f)
    val path = crearPathPixelRect(w, h, p)
    if (fondo.alpha > 0f) {
        drawPath(path, color = fondo)
    }
    drawPath(path, color = borde, style = Stroke(width = grosorBorde.toPx()))
}

/**
 * Fondo de círculo pixelado 8-bit de 2 escalones con labio inferior 3D y brillo cuadrado.
 */
internal fun Modifier.botonCirculoPixelFondo(
    fondo: Color,
    borde: Color,
    sombra: Color,
    paso: Dp = 3.5.dp,
    lipY: Dp = 3.dp,
    brillo: Boolean = true,
): Modifier = this.drawBehind {
    val w = size.width
    val h = size.height
    val p = paso.toPx().coerceAtMost(minOf(w, h) * 0.2f)
    val lip = lipY.toPx()

    val shadowPath = crearPathCirculoPixel(w, h, p)
    shadowPath.translate(Offset(0f, lip))
    drawPath(shadowPath, color = sombra)

    val mainPath = crearPathCirculoPixel(w, h, p)
    drawPath(mainPath, color = fondo)

    if (brillo) {
        val shine = 3.5.dp.toPx()
        drawRect(
            color = Color.White.copy(alpha = 0.45f),
            topLeft = Offset(w * 0.25f, h * 0.22f),
            size = Size(shine, shine),
        )
    }

    drawPath(mainPath, color = borde, style = Stroke(width = 2.dp.toPx()))
}

/**
 * Pulsador arcade en círculo pixelado 8-bit (sin curvas suaves) con labio 3D y descenso al pulsar.
 */
@Composable
internal fun ArcadeBotonPixelCircular(
    icon: ImageVector,
    contentDescription: String,
    colorBoton: Color,
    colorIcono: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    enabled: Boolean = true,
) {
    val tema = LocalTemaApp.current
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val pressOffset = if (pressed && enabled) 2.dp else 0.dp
    val effectiveFill = if (enabled) colorBoton else tema.superficie
    val effectiveTint = if (enabled) colorIcono else tema.textoTerciario

    Box(
        modifier = modifier
            .size(size)
            .padding(bottom = if (pressed) 1.dp else 3.dp)
            .offset(y = pressOffset)
            .botonCirculoPixelFondo(
                fondo = effectiveFill,
                borde = tema.arcadeSombra,
                sombra = tema.arcadeSombra,
                paso = 3.5.dp,
                lipY = if (pressed) 1.dp else 3.dp,
                brillo = enabled,
            )
            .clickable(
                interactionSource = source,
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
            tint = effectiveTint,
            modifier = Modifier.size(size * 0.45f),
        )
    }
}

/**
 * Encabezado de sección estilo Pac-Man con placa pixelada y cadena de pellets cuadrados 8-bit.
 */
@Composable
internal fun ArcadeEncabezadoPellet(
    titulo: String,
    colorAcento: Color,
    colorTexto: Color,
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
                .marcoPixelArcade(
                    fondo = colorAcento,
                    borde = tema.arcadeSombra,
                    sombra = tema.arcadeSombra,
                    paso = 3.5.dp,
                    dobleLinea = false,
                    offsetSombraX = 2.dp,
                    offsetSombraY = 2.5.dp,
                )
                .padding(horizontal = 11.dp, vertical = 5.dp),
        ) {
            Text(
                text = titulo.uppercase(),
                fontFamily = FuenteArcade,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = colorTexto,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Canvas(
            modifier = Modifier
                .weight(1f)
                .height(6.dp),
        ) {
            val sq = 4.dp.toPx()
            val step = 10.dp.toPx()
            var x = 2.dp.toPx()
            val top = (size.height - sq) / 2f
            val pelletColor = colorAcento.copy(alpha = 0.65f)
            while (x + sq <= size.width) {
                drawRect(pelletColor, topLeft = Offset(x, top), size = Size(sq, sq))
                x += step
            }
        }
    }
}

/**
 * Colorea los giros de la mezcla con tintas arcade vibrantes por eje.
 */
internal fun colorearScrambleArcade(scramble: String, tema: TemaVisual): AnnotatedString {
    val tokens = scramble.split(" ")
    return buildAnnotatedString {
        tokens.forEachIndexed { idx, token ->
            if (idx > 0) append(" ")
            val c = token.firstOrNull()?.uppercaseChar()
            val color = when (c) {
                'U', 'D' -> tema.arcadeAmarillo
                'R', 'L' -> tema.arcadeCian
                'F', 'B' -> tema.arcadeMagenta
                else -> tema.arcadeVerde
            }
            withStyle(SpanStyle(color = color, fontWeight = FontWeight.Bold)) {
                append(token)
            }
        }
    }
}

internal fun TemaVisual.arcadeTextoContraste(fondo: Color): Color =
    if (fondo.luminance() > 0.45f) arcadeTextoSobreClaro else arcadeTextoSobreOscuro

/**
 * Cabecera superior estilo Arcade con tipografía Silkscreen y botones pixelados.
 */
@Composable
internal fun ArcadeTopHeader(
    titulo: String,
    modifier: Modifier = Modifier,
    subtitulo: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    val tema = LocalTemaApp.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(10.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = titulo.uppercase(),
                fontFamily = FuenteArcade,
                fontWeight = FontWeight.Bold,
                fontSize = if (leading != null) 20.sp else 25.sp,
                color = tema.texto,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitulo.isNullOrBlank()) {
                Text(
                    text = subtitulo,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = tema.textoSecundario,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (trailing != null) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = trailing,
            )
        }
    }
}

/**
 * Etiqueta compacta pixelada para insignias (categoría, PB, +2, DNF, rondas).
 */
@Composable
internal fun ArcadeEtiquetaPixel(
    texto: String,
    colorFondo: Color,
    colorTexto: Color,
    modifier: Modifier = Modifier,
    paso: Dp = 3.dp,
) {
    val tema = LocalTemaApp.current
    Box(
        modifier = modifier
            .marcoPixelArcade(
                fondo = colorFondo,
                borde = tema.arcadeSombra,
                sombra = tema.arcadeSombra,
                paso = paso,
                dobleLinea = false,
                offsetSombraX = 1.5.dp,
                offsetSombraY = 2.dp,
            )
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = texto.uppercase(),
            fontFamily = FuenteArcade,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = colorTexto,
            maxLines = 1,
            softWrap = false,
        )
    }
}

/**
 * Divisor horizontal de puntos cuadrados 8-bit.
 */
@Composable
internal fun ArcadeDivisorPellets(
    modifier: Modifier = Modifier,
    color: Color = LocalTemaApp.current.linea.copy(alpha = 0.45f),
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(4.dp),
    ) {
        val sq = 3.dp.toPx()
        val step = 9.dp.toPx()
        var x = 0f
        val top = (size.height - sq) / 2f
        while (x + sq <= size.width) {
            drawRect(color, topLeft = Offset(x, top), size = Size(sq, sq))
            x += step
        }
    }
}

/**
 * Botón de acción ancho estilo Arcade 3D con esquinas pixeladas y hundimiento al pulsar.
 */
@Composable
internal fun ArcadeBotonTextoPixel(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = LocalTemaApp.current.arcadeAmarillo,
    textColor: Color = LocalTemaApp.current.arcadeTextoContraste(containerColor),
    enabled: Boolean = true,
) {
    val tema = LocalTemaApp.current
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val pressOffset = if (pressed && enabled) 2.dp else 0.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.45f)
            .offset(y = pressOffset)
            .marcoPixelArcade(
                fondo = if (enabled) containerColor else tema.superficie,
                borde = tema.arcadeSombra,
                sombra = tema.arcadeSombra,
                paso = 4.5.dp,
                dobleLinea = false,
                offsetSombraX = 2.dp,
                offsetSombraY = if (pressed && enabled) 1.dp else 3.5.dp,
            )
            .height(48.dp)
            .clickable(
                interactionSource = source,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = texto.uppercase(),
            fontFamily = FuenteArcade,
            fontWeight = FontWeight.Bold,
            fontSize = 13.5.sp,
            color = if (enabled) textColor else tema.textoSecundario,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
