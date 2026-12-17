package org.example.project.ui.plano

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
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
import org.example.project.theme.FuentePlano
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaVisual
import org.example.project.ui.components.tactilePressScale

// =========================================================================
// PALETA DE CAPAS CAD DEL TEMA PLANO (Cianotipo Prusiano & Papel Milimetrado)
// =========================================================================

internal val TemaVisual.planoSuperficieProfunda: Color
    get() = if (esOscuro) Color(0xFF071838) else Color(0xFFD6E6FA)

internal val TemaVisual.planoHeroFondo: Color
    get() = if (esOscuro) Color(0xFF0D3475) else Color(0xFF1246A6)

internal val TemaVisual.planoBorde: Color
    get() = if (esOscuro) Color(0xFF4A8FF5) else Color(0xFF1A56C4)

internal val TemaVisual.planoBordeSuave: Color
    get() = planoBorde.copy(alpha = if (esOscuro) 0.34f else 0.28f)

internal val TemaVisual.planoCian: Color
    get() = if (esOscuro) Color(0xFF38E8FF) else Color(0xFF0369A1)

internal val TemaVisual.planoAmarillo: Color
    get() = if (esOscuro) Color(0xFFFFD84D) else Color(0xFFD97706)

internal val TemaVisual.planoCoral: Color
    get() = if (esOscuro) Color(0xFFFF6B7A) else Color(0xFFE11D48)

internal val TemaVisual.planoEsmeralda: Color
    get() = if (esOscuro) Color(0xFF3CE89E) else Color(0xFF047857)

internal val TemaVisual.planoNaranja: Color
    get() = if (esOscuro) Color(0xFFFF9B42) else Color(0xFFEA580C)

internal val TemaVisual.planoLila: Color
    get() = if (esOscuro) Color(0xFFC084FC) else Color(0xFF7C3AED)

internal fun TemaVisual.planoCapaColor(indice: Int): Color = when ((indice % 6 + 6) % 6) {
    0 -> planoCian
    1 -> planoAmarillo
    2 -> planoEsmeralda
    3 -> planoCoral
    4 -> planoNaranja
    else -> planoLila
}

internal fun TemaVisual.planoCapaFondo(color: Color): Color =
    color.copy(alpha = if (esOscuro) 0.16f else 0.11f)

internal fun TemaVisual.planoTextoContraste(colorFondo: Color): Color = textoSobre(colorFondo)

// =========================================================================
// GEOMETRÍA ARQUITECTÓNICA (Chaflán 45°, Retículas y Fondos Milimetrados)
// =========================================================================

internal fun crearPathChaflan(size: Size, chaflanPx: Float): Path {
    val w = size.width
    val h = size.height
    val c = chaflanPx.coerceAtMost(minOf(w, h) * 0.42f).coerceAtLeast(0f)
    return Path().apply {
        moveTo(c, 0f)
        lineTo(w - c, 0f)
        lineTo(w, c)
        lineTo(w, h - c)
        lineTo(w - c, h)
        lineTo(c, h)
        lineTo(0f, h - c)
        lineTo(0f, c)
        close()
    }
}

internal fun Modifier.fondoPlano(
    tema: TemaVisual,
    intentoActivo: Boolean = false,
): Modifier = drawBehind {
    drawRect(color = tema.fondo)
    if (intentoActivo) return@drawBehind

    val minorStep = 16.dp.toPx()
    val majorStep = 64.dp.toPx()
    val minorColor = tema.planoBorde.copy(alpha = if (tema.esOscuro) 0.16f else 0.15f)
    val majorColor = tema.planoBorde.copy(alpha = if (tema.esOscuro) 0.36f else 0.32f)
    val crossColor = tema.planoCian.copy(alpha = if (tema.esOscuro) 0.48f else 0.42f)

    var x = minorStep
    while (x < size.width) {
        drawLine(minorColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 0.85.dp.toPx())
        x += minorStep
    }
    var y = minorStep
    while (y < size.height) {
        drawLine(minorColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 0.85.dp.toPx())
        y += minorStep
    }

    val crossHalf = 4.5.dp.toPx()
    var mx = majorStep
    while (mx < size.width) {
        drawLine(majorColor, Offset(mx, 0f), Offset(mx, size.height), strokeWidth = 1.2.dp.toPx())
        var my = majorStep
        while (my < size.height) {
            drawLine(crossColor, Offset(mx - crossHalf, my), Offset(mx + crossHalf, my), strokeWidth = 1.4.dp.toPx())
            drawLine(crossColor, Offset(mx, my - crossHalf), Offset(mx, my + crossHalf), strokeWidth = 1.4.dp.toPx())
            my += majorStep
        }
        mx += majorStep
    }
    var my = majorStep
    while (my < size.height) {
        drawLine(majorColor, Offset(0f, my), Offset(size.width, my), strokeWidth = 1.2.dp.toPx())
        my += majorStep
    }

    // Reglas milimetradas pronunciadas en los márgenes izquierdo y derecho
    val tickStep = 8.dp.toPx()
    val tickColor = tema.planoBorde.copy(alpha = if (tema.esOscuro) 0.46f else 0.42f)
    var ty = tickStep
    var idx = 1
    while (ty < size.height) {
        val len = if (idx % 4 == 0) 10.dp.toPx() else 5.dp.toPx()
        drawLine(tickColor, Offset(0f, ty), Offset(len, ty), strokeWidth = 1.15.dp.toPx())
        drawLine(tickColor, Offset(size.width - len, ty), Offset(size.width, ty), strokeWidth = 1.15.dp.toPx())
        ty += tickStep
        idx++
    }
}

internal fun Modifier.placaChaflanPlano(
    fondo: Color,
    borde: Color,
    chaflan: Dp = 10.dp,
    grosorBorde: Dp = 1.6.dp,
    lineaPunteada: Boolean = false,
    dobleBorde: Boolean = false,
    acentoEsquina: Color? = null,
    tramaFondo: Color? = null,
): Modifier = drawBehind {
    val c = chaflan.toPx()
    val path = crearPathChaflan(size, c)
    drawPath(path, color = fondo)

    if (tramaFondo != null || acentoEsquina != null) {
        clipPath(path) {
            if (tramaFondo != null) {
                val paso = 8.dp.toPx()
                val h = size.height
                var x = -h
                while (x < size.width + h) {
                    drawLine(
                        color = tramaFondo,
                        start = Offset(x, h),
                        end = Offset(x + h, 0f),
                        strokeWidth = 0.9.dp.toPx(),
                    )
                    x += paso
                }
            }
            if (acentoEsquina != null) {
                val tri = Path().apply {
                    moveTo(size.width - c - 8.dp.toPx(), 0f)
                    lineTo(size.width, 0f)
                    lineTo(size.width, c + 8.dp.toPx())
                    close()
                }
                drawPath(tri, color = acentoEsquina)
            }
        }
    }

    val effect = if (lineaPunteada) {
        PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()), 0f)
    } else {
        null
    }
    drawPath(
        path = path,
        color = borde,
        style = Stroke(width = grosorBorde.toPx(), pathEffect = effect),
    )
    if (dobleBorde && !lineaPunteada) {
        val ins = 3.dp.toPx()
        val ic = (c - 1.5f).coerceAtLeast(2f)
        val inner = Path().apply {
            moveTo(ins + ic, ins)
            lineTo(size.width - ins - ic, ins)
            lineTo(size.width - ins, ins + ic)
            lineTo(size.width - ins, size.height - ins - ic)
            lineTo(size.width - ins - ic, size.height - ins)
            lineTo(ins + ic, size.height - ins)
            lineTo(ins, size.height - ins - ic)
            lineTo(ins, ins + ic)
            close()
        }
        drawPath(inner, color = borde.copy(alpha = 0.26f), style = Stroke(width = 0.85.dp.toPx()))
    }
}

internal fun Modifier.marcoCrucePlano(
    fondo: Color,
    borde: Color,
    colorEscuadra: Color,
    overshoot: Dp = 9.dp,
    largoEscuadra: Dp = 16.dp,
    grosorBorde: Dp = 1.3.dp,
): Modifier = drawBehind {
    val w = size.width
    val h = size.height
    val ov = overshoot.toPx()
    val esc = largoEscuadra.toPx().coerceAtMost(minOf(w, h) * 0.35f)
    val bw = grosorBorde.toPx()
    val ew = 2.8.dp.toPx()

    drawRect(color = fondo, topLeft = Offset.Zero, size = size)

    // Líneas prolongadas más allá de las 4 esquinas
    drawLine(borde, Offset(-ov, 0f), Offset(w + ov, 0f), strokeWidth = bw)
    drawLine(borde, Offset(-ov, h), Offset(w + ov, h), strokeWidth = bw)
    drawLine(borde, Offset(0f, -ov), Offset(0f, h + ov), strokeWidth = bw)
    drawLine(borde, Offset(w, -ov), Offset(w, h + ov), strokeWidth = bw)

    // 4 escuadras L en color de capa CAD + segundo trazo interior fino
    val ins = 3.5.dp.toPx()
    val escIn = esc * 0.55f
    val ewIn = 1.dp.toPx()
    val cIn = colorEscuadra.copy(alpha = 0.45f)

    drawLine(colorEscuadra, Offset(0f, 0f), Offset(esc, 0f), strokeWidth = ew)
    drawLine(colorEscuadra, Offset(0f, 0f), Offset(0f, esc), strokeWidth = ew)
    drawLine(cIn, Offset(ins, ins), Offset(ins + escIn, ins), strokeWidth = ewIn)
    drawLine(cIn, Offset(ins, ins), Offset(ins, ins + escIn), strokeWidth = ewIn)

    drawLine(colorEscuadra, Offset(w, 0f), Offset(w - esc, 0f), strokeWidth = ew)
    drawLine(colorEscuadra, Offset(w, 0f), Offset(w, esc), strokeWidth = ew)
    drawLine(cIn, Offset(w - ins, ins), Offset(w - ins - escIn, ins), strokeWidth = ewIn)
    drawLine(cIn, Offset(w - ins, ins), Offset(w - ins, ins + escIn), strokeWidth = ewIn)

    drawLine(colorEscuadra, Offset(0f, h), Offset(esc, h), strokeWidth = ew)
    drawLine(colorEscuadra, Offset(0f, h), Offset(0f, h - esc), strokeWidth = ew)
    drawLine(cIn, Offset(ins, h - ins), Offset(ins + escIn, h - ins), strokeWidth = ewIn)
    drawLine(cIn, Offset(ins, h - ins), Offset(ins, h - ins - escIn), strokeWidth = ewIn)

    drawLine(colorEscuadra, Offset(w, h), Offset(w - esc, h), strokeWidth = ew)
    drawLine(colorEscuadra, Offset(w, h), Offset(w, h - esc), strokeWidth = ew)
    drawLine(cIn, Offset(w - ins, h - ins), Offset(w - ins - escIn, h - ins), strokeWidth = ewIn)
    drawLine(cIn, Offset(w - ins, h - ins), Offset(w - ins, h - ins - escIn), strokeWidth = ewIn)
}

// =========================================================================
// COMPONENTES REUTILIZABLES DEL TEMA PLANO
// =========================================================================

@Composable
internal fun CotaSeccionPlano(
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
        // Testigo izquierdo + tick 45° + línea de cota
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 10.dp)
                .drawBehind {
                    val cy = size.height / 2f
                    val tick = 5.5.dp.toPx()
                    val witness = 8.dp.toPx()
                    drawLine(colorAcento, Offset(0f, cy - witness), Offset(0f, cy + witness), strokeWidth = 1.8.dp.toPx())
                    drawLine(colorAcento, Offset(-tick * 0.4f, cy + tick), Offset(tick * 0.8f, cy - tick), strokeWidth = 2.2.dp.toPx())
                    drawLine(tema.planoBorde.copy(alpha = 0.85f), Offset(0f, cy), Offset(size.width, cy), strokeWidth = 1.4.dp.toPx())
                },
        )
        Box(
            modifier = Modifier
                .placaChaflanPlano(
                    fondo = tema.planoCapaFondo(colorAcento),
                    borde = colorAcento,
                    chaflan = 7.dp,
                    grosorBorde = 1.5.dp,
                )
                .padding(horizontal = 14.dp, vertical = 5.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = titulo.uppercase(),
                fontFamily = FuentePlano,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                letterSpacing = 1.3.sp,
                color = colorAcento,
                maxLines = 1,
            )
        }
        // Línea de cota + tick 45° + testigo derecho
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 10.dp)
                .drawBehind {
                    val cy = size.height / 2f
                    val tick = 5.5.dp.toPx()
                    val witness = 8.dp.toPx()
                    drawLine(tema.planoBorde.copy(alpha = 0.85f), Offset(0f, cy), Offset(size.width, cy), strokeWidth = 1.4.dp.toPx())
                    drawLine(colorAcento, Offset(size.width - tick * 0.8f, cy + tick), Offset(size.width + tick * 0.4f, cy - tick), strokeWidth = 2.2.dp.toPx())
                    drawLine(colorAcento, Offset(size.width, cy - witness), Offset(size.width, cy + witness), strokeWidth = 1.8.dp.toPx())
                },
        )
    }
}

@Composable
internal fun PlanoSelloCategoria(
    texto: String,
    colorAcento: Color,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    Box(
        modifier = modifier
            .drawBehind {
                val c = 7.dp.toPx()
                val outer = crearPathChaflan(size, c)
                drawPath(outer, color = tema.planoCapaFondo(colorAcento))
                drawPath(outer, color = colorAcento, style = Stroke(width = 1.9.dp.toPx()))
                val ins = 3.dp.toPx()
                val inner = Path().apply {
                    val ic = (c - 1.5f).coerceAtLeast(2f)
                    moveTo(ins + ic, ins)
                    lineTo(size.width - ins - ic, ins)
                    lineTo(size.width - ins, ins + ic)
                    lineTo(size.width - ins, size.height - ins - ic)
                    lineTo(size.width - ins - ic, size.height - ins)
                    lineTo(ins + ic, size.height - ins)
                    lineTo(ins, size.height - ins - ic)
                    lineTo(ins, ins + ic)
                    close()
                }
                drawPath(inner, color = colorAcento.copy(alpha = 0.55f), style = Stroke(width = 1.dp.toPx()))
            }
            .padding(horizontal = 14.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = texto.uppercase(),
            fontFamily = FuentePlano,
            fontWeight = FontWeight.Bold,
            fontSize = 14.5.sp,
            letterSpacing = 1.sp,
            color = colorAcento,
            maxLines = 1,
        )
    }
}

@Composable
internal fun PlanoBotonHerramienta(
    icon: ImageVector,
    contentDescription: String,
    colorAcento: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .size(38.dp)
            .alpha(if (enabled) 1f else 0.36f)
            .tactilePressScale(0.92f, interactionSource)
            .placaChaflanPlano(
                fondo = if (enabled) tema.planoCapaFondo(colorAcento) else tema.planoSuperficieProfunda,
                borde = if (enabled) colorAcento else tema.planoBordeSuave,
                chaflan = 6.dp,
                grosorBorde = 1.2.dp,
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
            tint = if (enabled) colorAcento else tema.textoTerciario,
            modifier = Modifier.size(18.dp),
        )
    }
}

internal fun colorearScramblePlano(scramble: String, tema: TemaVisual): AnnotatedString {
    return buildAnnotatedString {
        var finAnterior = 0
        Regex("\\S+").findAll(scramble).forEachIndexed { idx, coincidencia ->
            if (idx > 0) {
                val separador = scramble.substring(finAnterior, coincidencia.range.first)
                append(if ('\n' in separador) '\n' else ' ')
            }
            finAnterior = coincidencia.range.last + 1
            val token = coincidencia.value
            val c = when (token.firstOrNull()?.uppercaseChar()) {
                'U', 'D' -> tema.planoAmarillo
                'R', 'L' -> tema.planoCian
                'F' -> tema.planoCoral
                'B' -> tema.planoEsmeralda
                else -> tema.texto
            }
            withStyle(SpanStyle(color = c)) { append(token) }
        }
    }
}

@Composable
internal fun PlanoTopHeader(
    titulo: String,
    modifier: Modifier = Modifier,
    subtitulo: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val tema = LocalTemaApp.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (leading != null) {
                leading()
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    fontFamily = FuentePlano,
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp,
                    color = tema.texto,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitulo.isNullOrBlank()) {
                    Text(
                        text = subtitulo,
                        fontFamily = FuenteMonoCuvo,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = tema.textoSecundario,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (trailing != null) {
                trailing()
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .drawBehind {
                    val cy = size.height / 2f
                    val tick = 4.dp.toPx()
                    drawLine(tema.planoBorde, Offset(0f, cy), Offset(size.width, cy), strokeWidth = 1.4.dp.toPx())
                    drawLine(tema.planoCian, Offset(0f, cy + tick), Offset(tick, cy - tick), strokeWidth = 2.dp.toPx())
                    drawLine(tema.planoCian, Offset(size.width - tick, cy + tick), Offset(size.width, cy - tick), strokeWidth = 2.dp.toPx())
                },
        )
    }
}

@Composable
internal fun PlanoBotonAccion(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = LocalTemaApp.current.planoCian,
    textColor: Color = LocalTemaApp.current.planoTextoContraste(containerColor),
    enabled: Boolean = true,
    icono: ImageVector? = null,
) {
    val tema = LocalTemaApp.current
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .alpha(if (enabled) 1f else 0.42f)
            .tactilePressScale(0.97f, interactionSource)
            .placaChaflanPlano(
                fondo = containerColor,
                borde = tema.planoBorde,
                chaflan = 8.dp,
                grosorBorde = 1.5.dp,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (icono != null) {
            Icon(icono, contentDescription = null, tint = textColor, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = texto.uppercase(),
            fontFamily = FuentePlano,
            fontWeight = FontWeight.Bold,
            fontSize = 14.5.sp,
            letterSpacing = 0.8.sp,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun PlanoEtiqueta(
    texto: String,
    colorAcento: Color,
    modifier: Modifier = Modifier,
    relleno: Boolean = false,
) {
    val tema = LocalTemaApp.current
    val bg = if (relleno) colorAcento else tema.planoCapaFondo(colorAcento)
    val fg = if (relleno) tema.planoTextoContraste(colorAcento) else colorAcento
    Box(
        modifier = modifier
            .placaChaflanPlano(
                fondo = bg,
                borde = colorAcento,
                chaflan = 5.dp,
                grosorBorde = 1.2.dp,
            )
            .padding(horizontal = 9.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = texto.uppercase(),
            fontFamily = FuentePlano,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            letterSpacing = 0.8.sp,
            color = fg,
            maxLines = 1,
        )
    }
}

@Composable
internal fun PlanoDivisorTecnico(modifier: Modifier = Modifier) {
    val tema = LocalTemaApp.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .drawBehind {
                val cy = size.height / 2f
                val tick = 3.dp.toPx()
                drawLine(tema.planoBordeSuave, Offset(0f, cy), Offset(size.width, cy), strokeWidth = 1.dp.toPx())
                drawLine(tema.planoBorde, Offset(0f, cy - tick), Offset(0f, cy + tick), strokeWidth = 1.2.dp.toPx())
                drawLine(tema.planoBorde, Offset(size.width, cy - tick), Offset(size.width, cy + tick), strokeWidth = 1.2.dp.toPx())
            },
    )
}
