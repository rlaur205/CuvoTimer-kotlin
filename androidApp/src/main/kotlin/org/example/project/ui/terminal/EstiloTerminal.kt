package org.example.project.ui.terminal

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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaVisual

internal val TemaVisual.terminalElevado: Color
    get() = if (esOscuro) Color(0xFF2C313C) else Color(0xFFE0E2E7)

internal val TemaVisual.terminalDivisorSuave: Color
    get() = if (esOscuro) Color(0xFF323842) else Color(0xFFDADCE2)

internal val TemaVisual.terminalPurpura: Color
    get() = if (esOscuro) Color(0xFFC678DD) else Color(0xFFA626A4)

internal val TemaVisual.terminalCian: Color
    get() = if (esOscuro) Color(0xFF56B6C2) else Color(0xFF0184BC)

internal val TemaVisual.terminalOro: Color
    get() = if (esOscuro) Color(0xFFE5C07B) else Color(0xFFC18401)

internal val TemaVisual.terminalTextoCodigo: Color
    get() = if (esOscuro) Color(0xFFABB2BF) else Color(0xFF383A42)

/**
 * Fondo plano mate estilo One Dark Pro / Atom One Light (sin degradados ni ruido).
 */
@Composable
fun Modifier.fondoTerminal(
    tema: TemaVisual,
    @Suppress("UNUSED_PARAMETER") intentoActivo: Boolean = false,
): Modifier {
    if (!tema.esTerminal) return this
    return background(tema.fondo)
}

/**
 * Botón plano rectangular (0 dp) integrado en la barra superior del editor.
 */
@Composable
internal fun TerminalToolbarButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = LocalTemaApp.current.texto,
    iconRotation: Float = 0f,
) {
    val tema = LocalTemaApp.current
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    Box(
        modifier = modifier
            .width(44.dp)
            .height(46.dp)
            .background(if (pressed && enabled) tema.terminalElevado else tema.superficie)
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
            tint = if (enabled) tint else tint.copy(alpha = 0.30f),
            modifier = Modifier
                .size(19.dp)
                .then(if (iconRotation != 0f) Modifier.graphicsLayer { rotationZ = iconRotation } else Modifier),
        )
    }
}

/**
 * Botón de texto plano (0 dp) integrado en la barra superior del editor.
 */
@Composable
internal fun TerminalToolbarTextButton(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = LocalTemaApp.current.texto,
    enabled: Boolean = true,
) {
    val tema = LocalTemaApp.current
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    Box(
        modifier = modifier
            .height(46.dp)
            .background(if (pressed && enabled) tema.terminalElevado else tema.superficie)
            .clickable(
                interactionSource = source,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = texto,
            color = if (enabled) tint else tint.copy(alpha = 0.35f),
            fontFamily = LocalMonoFont.current,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

/**
 * Barra superior estilo pestaña de IDE compartida entre pantallas Terminal.
 */
@Composable
internal fun TerminalTopTabBar(
    titulo: String,
    modifier: Modifier = Modifier,
    subtitulo: String? = null,
    badge: String? = null,
    badgeColor: Color = LocalTemaApp.current.terminalOro,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    val tema = LocalTemaApp.current
    val mono = LocalMonoFont.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(tema.superficie)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leading != null) {
                leading()
                Box(Modifier.width(1.dp).fillMaxHeight().background(tema.linea))
            }
            Row(
                modifier = Modifier
                    .widthIn(max = 260.dp)
                    .fillMaxHeight()
                    .background(tema.fondo)
                    .drawBehind {
                        drawRect(color = tema.acento, size = Size(size.width, 2.dp.toPx()))
                    }
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(verticalArrangement = Arrangement.Center) {
                    Text(
                        text = titulo,
                        color = tema.texto,
                        fontFamily = mono,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!subtitulo.isNullOrBlank()) {
                        Text(
                            text = subtitulo,
                            color = tema.textoSecundario,
                            fontFamily = mono,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (!badge.isNullOrBlank()) {
                    Text(
                        text = badge,
                        color = badgeColor,
                        fontFamily = mono,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                }
            }
            Box(Modifier.width(1.dp).fillMaxHeight().background(tema.linea))
            Spacer(Modifier.weight(1f))
            if (trailing != null) {
                Box(Modifier.width(1.dp).fillMaxHeight().background(tema.linea))
                Row(
                    modifier = Modifier.fillMaxHeight(),
                    verticalAlignment = Alignment.CenterVertically,
                    content = trailing,
                )
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(tema.linea))
    }
}

/**
 * Cabecera plana de panel dividido con barra vertical de acento de 2.5 dp.
 */
@Composable
internal fun TerminalPaneHeader(
    titulo: String,
    modifier: Modifier = Modifier,
    acento: Color = LocalTemaApp.current.acento,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    val tema = LocalTemaApp.current
    Column(modifier = modifier.fillMaxWidth().background(tema.terminalElevado)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f, fill = false),
            ) {
                Box(
                    modifier = Modifier
                        .width(2.5.dp)
                        .height(12.dp)
                        .background(acento),
                )
                Text(
                    text = titulo.uppercase(),
                    color = tema.texto,
                    fontFamily = LocalMonoFont.current,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (trailing != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    content = trailing,
                )
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(tema.linea))
    }
}

/**
 * Resaltado de sintaxis One Dark Pro para notación de cubos.
 */
internal fun colorearScrambleOneDark(
    scramble: String,
    tema: TemaVisual,
): AnnotatedString = buildAnnotatedString {
    var finAnterior = 0
    Regex("\\S+").findAll(scramble).forEachIndexed { idx, coincidencia ->
        if (idx > 0) {
            val separador = scramble.substring(finAnterior, coincidencia.range.first)
            append(if ('\n' in separador) '\n' else ' ')
        }
        finAnterior = coincidencia.range.last + 1
        val token = coincidencia.value
        val color = when {
            token.contains('2') -> tema.terminalOro
            token.contains('\'') || token.contains('′') -> tema.terminalPurpura
            token.contains('w') ||
                token.contains('/') ||
                token.contains('(') ||
                token.contains(')') ||
                token.startsWith("x", ignoreCase = true) ||
                token.startsWith("y", ignoreCase = true) ||
                token.startsWith("z", ignoreCase = true) -> tema.terminalCian
            else -> tema.terminalTextoCodigo
        }
        withStyle(SpanStyle(color = color)) {
            append(token)
        }
    }
}
