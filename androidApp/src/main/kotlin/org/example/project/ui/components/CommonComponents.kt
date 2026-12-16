package org.example.project.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.Sesion
import org.example.project.model.Tiempo
import org.example.project.platform.SystemBarsEffect
import org.example.project.theme.EstiloBloqueTema
import org.example.project.theme.LocalModoRetro
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.FuenteArcade
import org.example.project.theme.FuenteMonoCuvo
import org.example.project.theme.FuenteRedondeada
import org.example.project.theme.FuenteTicket
import org.example.project.theme.TemaApp
import org.example.project.theme.TemaVisual
import org.example.project.ui.diario.DiarioEncabezadoSeccion
import org.example.project.ui.diario.DiarioSelloPrensa
import org.example.project.ui.diario.DiarioTopMasthead
import org.example.project.ui.diario.diarioBermellon
import org.example.project.ui.diario.diarioCiruela
import org.example.project.ui.ticket.TicketBotonAccion
import org.example.project.ui.ticket.TicketBotonIcono
import org.example.project.ui.ticket.TicketSeparadorCorte
import org.example.project.ui.ticket.TicketTopHeader
import org.example.project.ui.ticket.crearPathTiraRifaHorizontal
import org.example.project.ui.ticket.reciboDentadoDoble
import org.example.project.ui.ticket.tarjetaBoletoPerforado
import org.example.project.ui.ticket.ticketBorde
import org.example.project.ui.ticket.ticketCoral
import org.example.project.ui.ticket.ticketIndigo
import org.example.project.ui.ticket.ticketOro
import org.example.project.ui.ticket.ticketSombra
import org.example.project.ui.ticket.ticketTalon
import org.example.project.ui.ticket.ticketTeal
import org.example.project.ui.ticket.ticketTealFondo
import org.example.project.ui.ticket.ticketTextoContraste
import org.example.project.ui.ticket.ticketVioleta
import org.example.project.ui.diario.diarioCobalto
import org.example.project.ui.diario.diarioCobaltoFondo
import org.example.project.ui.diario.diarioEsmeralda
import org.example.project.ui.diario.diarioEsmeraldaFondo
import org.example.project.ui.diario.diarioOcre
import org.example.project.ui.diario.diarioTextoSobreOcre
import org.example.project.ui.diario.diarioTextoSobreTinta
import org.example.project.ui.diario.recortePrensaDiario
import org.example.project.ui.diario.rememberHalftoneDotBrush
import org.example.project.ui.arcade.ArcadeBotonPixelCircular
import org.example.project.ui.arcade.ArcadeBotonTextoPixel
import org.example.project.ui.arcade.ArcadeEncabezadoPellet
import org.example.project.ui.arcade.ArcadeTopHeader
import org.example.project.ui.arcade.arcadeAmarillo
import org.example.project.ui.arcade.arcadeCian
import org.example.project.ui.arcade.arcadeMagenta
import org.example.project.ui.arcade.arcadeRojo
import org.example.project.ui.arcade.arcadeSombra
import org.example.project.ui.arcade.arcadeSuperficieProfunda
import org.example.project.ui.arcade.arcadeTextoContraste
import org.example.project.ui.arcade.arcadeTextoSobreClaro
import org.example.project.ui.arcade.arcadeTextoSobreOscuro
import org.example.project.ui.arcade.arcadeVerde
import org.example.project.ui.arcade.arcadeVerdeFondo
import org.example.project.ui.arcade.botonCirculoPixelFondo
import org.example.project.ui.arcade.marcoPixelArcade
import org.example.project.ui.arcade.placaPixelArcade
import org.example.project.ui.icons.AppIcons
import org.example.project.R
import org.example.project.platform.textoApp
import org.example.project.ui.plumon.marcoPlumon
import org.example.project.ui.plumon.circuloPlumon
import org.example.project.ui.terminal.TerminalPaneHeader
import org.example.project.ui.terminal.TerminalToolbarButton
import org.example.project.ui.terminal.TerminalTopTabBar
import org.example.project.ui.terminal.terminalDivisorSuave
import org.example.project.ui.terminal.terminalElevado
import org.example.project.ui.plano.CotaSeccionPlano
import org.example.project.ui.plano.PlanoBotonAccion
import org.example.project.ui.plano.PlanoBotonHerramienta
import org.example.project.ui.plano.PlanoTopHeader
import org.example.project.ui.plano.crearPathChaflan
import org.example.project.ui.plano.marcoCrucePlano
import org.example.project.ui.plano.placaChaflanPlano
import org.example.project.ui.plano.planoAmarillo
import org.example.project.ui.plano.planoBorde
import org.example.project.ui.plano.planoBordeSuave
import org.example.project.ui.plano.planoCian
import org.example.project.ui.plano.planoEsmeralda
import org.example.project.ui.plano.planoLila
import org.example.project.ui.plano.planoNaranja
import org.example.project.ui.plano.planoSuperficieProfunda
import org.example.project.ui.plano.planoTextoContraste
import org.example.project.theme.FuentePlano

enum class AppTab(
    val tituloNormal: String,
    val tituloRetro: String,
    val icono: ImageVector,
    val iconoRetro: ImageVector,
    val iconoRelleno: ImageVector,
) {
    CRONOMETRO("Timer", "TIMER", AppIcons.Stopwatch, AppIcons.Stopwatch, AppIcons.NavigationStopwatchFilled),
    TIEMPOS("Tiempos", "TIEMPOS", AppIcons.NavigationTray, AppIcons.ListCard, AppIcons.NavigationTrayFilled),
    ESTADISTICAS("Stats", "STATS", AppIcons.ChartBar, AppIcons.NavigationChartFilled, AppIcons.NavigationChartFilled),
    SESIONES("Sesiones", "SESIONES", AppIcons.NavigationArchive, AppIcons.SessionsDeck, AppIcons.NavigationArchiveFilled),
    AJUSTES("Ajustes", "AJUSTES", AppIcons.NavigationSettings, AppIcons.Settings, AppIcons.NavigationSettingsFilled),
}

@Composable
fun TimeCuberTheme(
    tema: TemaVisual,
    modoRetro: Boolean = tema.esRetro,
    content: @Composable () -> Unit,
) {
    val animatedTema = rememberAnimatedTemaVisual(tema)
    SystemBarsEffect(isDarkTheme = tema.esOscuro)

    val colorScheme = if (tema.esOscuro) {
        darkColorScheme(
            primary = animatedTema.acento,
            onPrimary = animatedTema.textoSobreAcento,
            background = animatedTema.fondo,
            onBackground = animatedTema.texto,
            surface = animatedTema.superficie,
            onSurface = animatedTema.texto,
            surfaceVariant = animatedTema.superficie,
            onSurfaceVariant = animatedTema.textoSecundario,
            outline = animatedTema.linea,
            error = animatedTema.colorPeligro,
        )
    } else {
        lightColorScheme(
            primary = animatedTema.acento,
            onPrimary = animatedTema.textoSobreAcento,
            background = animatedTema.fondo,
            onBackground = animatedTema.texto,
            surface = animatedTema.superficie,
            onSurface = animatedTema.texto,
            surfaceVariant = animatedTema.superficie,
            onSurfaceVariant = animatedTema.textoSecundario,
            outline = animatedTema.linea,
            error = animatedTema.colorPeligro,
        )
    }

    val baseTypography = MaterialTheme.typography
    val chunkyTypography = remember(baseTypography, tema.esPlumon, tema.esTerminal) {
        val familia = when {
            tema.esPlumon -> FuenteRedondeada
            tema.esTerminal -> FuenteMonoCuvo
            else -> null
        }
        Typography(
            displayLarge = baseTypography.displayLarge.copy(fontFamily = familia, fontWeight = FontWeight.Bold),
            displayMedium = baseTypography.displayMedium.copy(fontFamily = familia, fontWeight = FontWeight.Bold),
            displaySmall = baseTypography.displaySmall.copy(fontFamily = familia, fontWeight = FontWeight.Bold),
            headlineLarge = baseTypography.headlineLarge.copy(fontFamily = familia, fontWeight = FontWeight.Bold),
            headlineMedium = baseTypography.headlineMedium.copy(fontFamily = familia, fontWeight = FontWeight.Bold),
            headlineSmall = baseTypography.headlineSmall.copy(fontFamily = familia, fontWeight = FontWeight.Bold),
            titleLarge = baseTypography.titleLarge.copy(fontFamily = familia, fontWeight = FontWeight.Bold),
            titleMedium = baseTypography.titleMedium.copy(fontFamily = familia, fontWeight = FontWeight.SemiBold),
            titleSmall = baseTypography.titleSmall.copy(fontFamily = familia, fontWeight = FontWeight.SemiBold),
            bodyLarge = baseTypography.bodyLarge.copy(fontFamily = familia, fontWeight = FontWeight.SemiBold),
            bodyMedium = baseTypography.bodyMedium.copy(fontFamily = familia, fontWeight = FontWeight.SemiBold),
            bodySmall = baseTypography.bodySmall.copy(fontFamily = familia, fontWeight = FontWeight.SemiBold),
            labelLarge = baseTypography.labelLarge.copy(fontFamily = familia, fontWeight = FontWeight.SemiBold),
            labelMedium = baseTypography.labelMedium.copy(fontFamily = familia, fontWeight = FontWeight.SemiBold),
            labelSmall = baseTypography.labelSmall.copy(fontFamily = familia, fontWeight = FontWeight.SemiBold),
        )
    }
    val baseShapes = MaterialTheme.shapes
    val themeShapes = remember(baseShapes, tema.esTerminal, tema.esDiario, tema.esArcade, tema.esTicket, tema.esPlano) {
        when {
            tema.esTerminal || tema.esArcade -> {
                val zero = RoundedCornerShape(0.dp)
                Shapes(
                    extraSmall = zero,
                    small = zero,
                    medium = zero,
                    large = zero,
                    extraLarge = zero,
                )
            }
            tema.esPlano -> Shapes(
                extraSmall = RoundedCornerShape(2.dp),
                small = RoundedCornerShape(4.dp),
                medium = RoundedCornerShape(4.dp),
                large = RoundedCornerShape(6.dp),
                extraLarge = RoundedCornerShape(6.dp),
            )
            tema.esDiario -> Shapes(
                extraSmall = RoundedCornerShape(4.dp),
                small = RoundedCornerShape(6.dp),
                medium = RoundedCornerShape(8.dp),
                large = RoundedCornerShape(12.dp),
                extraLarge = RoundedCornerShape(14.dp),
            )
            tema.esTicket -> Shapes(
                extraSmall = RoundedCornerShape(6.dp),
                small = RoundedCornerShape(10.dp),
                medium = RoundedCornerShape(14.dp),
                large = RoundedCornerShape(14.dp),
                extraLarge = RoundedCornerShape(16.dp),
            )
            else -> baseShapes
        }
    }

    CompositionLocalProvider(
        LocalTemaApp provides animatedTema,
        LocalModoRetro provides modoRetro,
        LocalMonoFont provides FuenteMonoCuvo,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = chunkyTypography,
            shapes = themeShapes,
            content = content,
        )
    }
}

@Composable
fun TimeCuberTheme(
    temaNormal: TemaApp,
    content: @Composable () -> Unit,
) = TimeCuberTheme(tema = TemaVisual.fromNormal(temaNormal), modoRetro = false, content = content)

// =========================================================================
// PRIMITIVAS NEO-BRUTALISTAS CON FÍSICA DE PULSACIÓN (MODO RETRO)
// =========================================================================

fun Modifier.brutalShadow(
    radius: Dp = 14.dp,
    shadowColor: Color,
    offsetX: Dp = 3.dp,
    offsetY: Dp = 3.5.dp,
): Modifier = this
    .padding(end = offsetX, bottom = offsetY)
    .drawBehind {
        val r = radius.toPx()
        drawRoundRect(
            color = shadowColor,
            topLeft = Offset(offsetX.toPx(), offsetY.toPx()),
            size = size,
            cornerRadius = CornerRadius(r, r),
        )
    }

/**
 * Tarjeta Neo-Brutalista: si es clicable, se hunde físicamente dentro de su sombra dura al pulsar
 * y rebota elásticamente al soltar.
 */
@Composable
fun BrutalCard(
    modifier: Modifier = Modifier,
    radius: Dp = 20.dp,
    containerColor: Color = LocalTemaApp.current.superficie,
    borderColor: Color = LocalTemaApp.current.bordeBrutal,
    shadowColor: Color = LocalTemaApp.current.sombraBrutal,
    borderWidth: Dp = 1.7.dp,
    shadowX: Dp = 2.dp,
    shadowY: Dp = 3.5.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(radius)
    val interactionSource = remember { MutableInteractionSource() }
    val (pressX, pressY) = rememberBrutalPressOffset(
        interactionSource = interactionSource,
        maxX = shadowX,
        maxY = shadowY,
        enabled = onClick != null,
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(end = shadowX, bottom = shadowY)
            .drawBehind {
                if (shadowX > 0.dp || shadowY > 0.dp) {
                    val r = radius.toPx()
                    drawRoundRect(
                        color = shadowColor,
                        topLeft = Offset(shadowX.toPx(), shadowY.toPx()),
                        size = size,
                        cornerRadius = CornerRadius(r, r),
                    )
                }
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset(x = pressX, y = pressY)
                .clip(shape)
                .background(containerColor)
                .border(borderWidth, borderColor, shape)
                .then(
                    if (onClick != null) {
                        Modifier.clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = onClick,
                        )
                    } else Modifier,
                ),
            content = content,
        )
    }
}

@Composable
fun BrutalBox(
    modifier: Modifier = Modifier,
    radius: Dp = 14.dp,
    containerColor: Color = LocalTemaApp.current.superficie,
    borderColor: Color = LocalTemaApp.current.bordeBrutal,
    shadowColor: Color = LocalTemaApp.current.sombraBrutal,
    borderWidth: Dp = 1.6.dp,
    shadowX: Dp = 1.8.dp,
    shadowY: Dp = 2.5.dp,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(radius)
    Box(
        modifier = modifier
            .then(
                if (shadowX > 0.dp || shadowY > 0.dp) {
                    Modifier.brutalShadow(radius = radius, shadowColor = shadowColor, offsetX = shadowX, offsetY = shadowY)
                } else Modifier,
            )
            .clip(shape)
            .background(containerColor)
            .border(borderWidth, borderColor, shape),
        contentAlignment = contentAlignment,
        content = content,
    )
}

@Composable
fun BrutalPillTag(
    texto: String,
    modifier: Modifier = Modifier,
    containerColor: Color = LocalTemaApp.current.retroLima,
    textColor: Color = LocalTemaApp.current.retroTintaOscura,
    shadowX: Dp = 0.dp,
    shadowY: Dp = 0.dp,
) {
    val tema = LocalTemaApp.current
    BrutalBox(
        modifier = modifier,
        radius = 9.dp,
        containerColor = containerColor,
        borderColor = tema.bordeBrutal,
        shadowColor = tema.sombraBrutal,
        borderWidth = 1.6.dp,
        shadowX = shadowX,
        shadowY = shadowY,
    ) {
        Text(
            text = texto.uppercase(),
            color = textColor,
            fontFamily = LocalMonoFont.current,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.9.sp,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun BrutalCenteredTagDivider(
    texto: String,
    modifier: Modifier = Modifier,
    tagColor: Color = LocalTemaApp.current.retroAmarillo,
    tagTextColor: Color = LocalTemaApp.current.retroTintaOscura,
) {
    val tema = LocalTemaApp.current
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(tema.bordeBrutal.copy(alpha = 0.28f)),
        )
        BrutalPillTag(
            texto = texto,
            containerColor = tagColor,
            textColor = tagTextColor,
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(tema.bordeBrutal.copy(alpha = 0.28f)),
        )
    }
}

@Composable
fun BrutalStampBadge(
    texto: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = LocalTemaApp.current.retroNaranja,
    textColor: Color = LocalTemaApp.current.retroTintaOscura,
    tiltDegrees: Float = -1.8f,
) {
    val tema = LocalTemaApp.current
    BrutalBox(
        modifier = modifier.rotate(tiltDegrees),
        radius = 18.dp,
        containerColor = backgroundColor,
        borderColor = tema.bordeBrutal,
        shadowColor = tema.sombraBrutal,
        borderWidth = 1.8.dp,
        shadowX = 2.dp,
        shadowY = 3.5.dp,
    ) {
        Text(
            text = texto.uppercase(),
            color = textColor,
            fontFamily = LocalMonoFont.current,
            fontSize = 14.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.6.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 15.dp, vertical = 8.dp),
        )
    }
}

/**
 * Botón cuadrado Neo-Brutalista con hundimiento físico en la sombra dura al presionar.
 */
@Composable
fun BrutalIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = LocalTemaApp.current.superficie,
    tint: Color = LocalTemaApp.current.retroTintaOscura,
    enabled: Boolean = true,
    iconRotation: Float = 0f,
    size: Dp = 46.dp,
) {
    val tema = LocalTemaApp.current
    val shape = RoundedCornerShape(14.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val (pressX, pressY) = rememberBrutalPressOffset(interactionSource, 2.dp, 3.dp, enabled)

    Box(
        modifier = modifier
            .padding(end = 2.dp, bottom = 3.dp)
            .drawBehind {
                val r = 14.dp.toPx()
                drawRoundRect(
                    color = if (enabled) tema.sombraBrutal else tema.sombraBrutal.copy(alpha = 0.3f),
                    topLeft = Offset(2.dp.toPx(), 3.dp.toPx()),
                    size = size.toPx().let { androidx.compose.ui.geometry.Size(it, it) },
                    cornerRadius = CornerRadius(r, r),
                )
            },
    ) {
        Box(
            modifier = Modifier
                .offset(x = pressX, y = pressY)
                .size(size)
                .clip(shape)
                .background(if (enabled) containerColor else containerColor.copy(alpha = 0.45f))
                .border(1.7.dp, if (enabled) tema.bordeBrutal else tema.bordeBrutal.copy(alpha = 0.4f), shape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    onClick = onClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (enabled) tint else tint.copy(alpha = 0.4f),
                modifier = Modifier.size(23.dp).graphicsLayer { rotationZ = iconRotation },
            )
        }
    }
}

@Composable
fun BrutalIconBadge(
    icon: ImageVector,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    iconTint: Color = Color(0xFFFAF7EE),
    size: Dp = 36.dp,
) {
    val tema = LocalTemaApp.current
    BrutalBox(
        modifier = modifier.size(size),
        radius = 10.dp,
        containerColor = backgroundColor,
        borderColor = tema.bordeBrutal,
        shadowColor = tema.sombraBrutal,
        borderWidth = 1.5.dp,
        shadowX = 2.dp,
        shadowY = 2.dp,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(size * 0.52f),
        )
    }
}

// =========================================================================
// PRIMITIVAS MINIMALISTAS (MODO NORMAL)
// =========================================================================

@Composable
fun MinimalCard(
    modifier: Modifier = Modifier,
    radius: Dp = 18.dp,
    containerColor: Color = LocalTemaApp.current.superficie,
    borderColor: Color = LocalTemaApp.current.linea.copy(alpha = 0.55f),
    content: @Composable ColumnScope.() -> Unit,
) {
    val tema = LocalTemaApp.current
    if (tema.esDiario) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .recortePrensaDiario(
                    tema = tema,
                    radio = 8.dp,
                    fondo = containerColor,
                    dobleFilete = false,
                    sombraOffset = 3.dp,
                ),
            content = content,
        )
        return
    }
    if (tema.esArcade) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .marcoPixelArcade(
                    fondo = containerColor,
                    borde = tema.linea,
                    sombra = tema.arcadeSombra,
                    paso = 5.5.dp,
                    dobleLinea = true,
                ),
            content = content,
        )
        return
    }

    if (tema.esTicket) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .tarjetaBoletoPerforado(
                    fondo = containerColor,
                    borde = tema.ticketBorde,
                    sombra = tema.ticketSombra,
                    radio = 14.dp,
                    muesca = 6.dp,
                    ratioCorteY = 0f,
                    mostrarPerforacion = false,
                    grosorBorde = 1.15.dp,
                    offsetSombraX = 1.5.dp,
                    offsetSombraY = 3.dp,
                ),
            content = content,
        )
        return
    }
    if (tema.esPlano) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .placaChaflanPlano(
                    fondo = containerColor,
                    borde = tema.planoBorde,
                    chaflan = 10.dp,
                    grosorBorde = 1.5.dp,
                ),
            content = content,
        )
        return
    }
    val resolvedRadius = if (tema.esTerminal) 0.dp else radius
    val resolvedBorder = if (tema.esTerminal) tema.linea else borderColor
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(resolvedRadius),
        color = containerColor,
        border = BorderStroke(1.dp, resolvedBorder),
        shadowElevation = 0.dp,
    ) {
        Column(content = content)
    }
}

@Composable
fun BloqueEstadisticoCard(
    estilo: EstiloBloqueTema,
    modifier: Modifier = Modifier,
    radius: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(radius)
    val gradiente = remember(estilo) {
        Brush.linearGradient(
            0.0f to estilo.superficie,
            0.72f to estilo.superficie,
            1.0f to estilo.acento.copy(alpha = 0.055f),
        )
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(estilo.superficie)
            .background(gradiente)
            .border(1.dp, estilo.borde, shape),
        content = content,
    )
}

@Composable
internal fun EtiquetaHorizonte(titulo: String, color: Color) {
    val tema = LocalTemaApp.current
    val forma = RoundedCornerShape(6.dp)
    Row(
        Modifier.background(tema.superficie, forma)
            .border(1.dp, color.copy(alpha = .38f), forma)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(5.dp).background(color, CircleShape))
        Text(titulo.uppercase(), color = color, fontSize = 11.sp,
            fontWeight = FontWeight.Bold, letterSpacing = .8.sp)
    }
}

@Composable
fun EncabezadoBloqueEstadistico(
    titulo: String,
    icono: ImageVector,
    estilo: EstiloBloqueTema,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(estilo.acento.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = estilo.acento,
                modifier = Modifier.size(14.dp),
            )
        }
        Text(
            text = titulo,
            color = estilo.acento,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.2).sp,
        )
    }
}

// =========================================================================
// COMPONENTES ADAPTATIVOS CON ANIMACIONES FLUIDAS (RETRO + NORMAL)
// =========================================================================

@Composable
fun AdaptiveCard(
    modifier: Modifier = Modifier,
    radius: Dp = 16.dp,
    containerColor: Color = LocalTemaApp.current.superficie,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    if (retro) {
        BrutalCard(
            modifier = modifier,
            radius = radius,
            containerColor = containerColor,
            onClick = onClick,
            content = content,
        )
    } else {
        val interactionSource = remember { MutableInteractionSource() }
        val clickMod = if (onClick != null) {
            Modifier
                .tactilePressScale(0.97f, interactionSource)
                .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
        } else Modifier
        if (tema.esTerminal) {
            val pressed by interactionSource.collectIsPressedAsState()
            val bg = if (onClick != null && pressed) tema.terminalElevado else containerColor
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .background(bg)
                    .border(1.dp, tema.linea)
                    .then(
                        if (onClick != null) {
                            Modifier.clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = onClick,
                            )
                        } else {
                            Modifier
                        },
                    ),
                content = content,
            )
        } else if (tema.esDiario) {
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .recortePrensaDiario(
                        tema = tema,
                        radio = 8.dp,
                        fondo = containerColor,
                        dobleFilete = false,
                        sombraOffset = 3.5.dp,
                    )
                    .then(clickMod),
                content = content,
            )
        } else if (tema.esArcade) {
            val pressed by interactionSource.collectIsPressedAsState()
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .offset(y = if (onClick != null && pressed) 1.5.dp else 0.dp)
                    .marcoPixelArcade(
                        fondo = containerColor,
                        borde = tema.linea,
                        sombra = tema.arcadeSombra,
                        paso = 5.5.dp,
                        dobleLinea = true,
                        offsetSombraX = 2.dp,
                        offsetSombraY = if (onClick != null && pressed) 2.dp else 4.dp,
                    )
                    .then(
                        if (onClick != null) {
                            Modifier.clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = onClick,
                            )
                        } else {
                            Modifier
                        },
                    ),
                content = content,
            )
        } else if (tema.esTicket) {
            val pressed by interactionSource.collectIsPressedAsState()
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .offset(y = if (onClick != null && pressed) 1.5.dp else 0.dp)
                    .tarjetaBoletoPerforado(
                        fondo = containerColor,
                        borde = tema.ticketBorde,
                        sombra = tema.ticketSombra,
                        radio = 14.dp,
                        muesca = 6.dp,
                        ratioCorteY = 0f,
                        mostrarPerforacion = false,
                        grosorBorde = 1.15.dp,
                        offsetSombraX = if (onClick != null && pressed) 0.5.dp else 1.5.dp,
                        offsetSombraY = if (onClick != null && pressed) 1.5.dp else 3.dp,
                    )
                    .then(
                        if (onClick != null) {
                            Modifier.clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = onClick,
                            )
                        } else {
                            Modifier
                        },
                    ),
                content = content,
            )
        } else if (tema.esPlano) {
            val interactionSource2 = remember { MutableInteractionSource() }
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .then(if (onClick != null) Modifier.tactilePressScale(0.98f, interactionSource2) else Modifier)
                    .placaChaflanPlano(
                        fondo = containerColor,
                        borde = tema.planoBorde,
                        chaflan = 10.dp,
                        grosorBorde = 1.5.dp,
                    )
                    .then(
                        if (onClick != null) {
                            Modifier.clickable(
                                interactionSource = interactionSource2,
                                indication = null,
                                onClick = onClick,
                            )
                        } else {
                            Modifier
                        },
                    ),
                content = content,
            )
        } else if (tema.esPlumon) {
            val shape = RoundedCornerShape(radius)
            Column(
                modifier.fillMaxWidth()
                    .background(containerColor, shape)
                    .marcoPlumon(tema.texto, 3.dp, radius)
                    .clip(shape)
                    .then(clickMod),
                content = content,
            )
        } else {
            MinimalCard(
                modifier = modifier.then(clickMod),
                radius = radius,
                containerColor = containerColor,
                content = content,
            )
        }
    }
}

@Composable
fun AdaptiveTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    if (tema.esTerminal) {
        TerminalTopTabBar(
            titulo = title,
            modifier = modifier,
            subtitulo = subtitle,
            leading = leading,
            trailing = trailing,
        )
        return
    }
    if (tema.esDiario) {
        DiarioTopMasthead(
            titulo = title,
            modifier = modifier,
            subtitulo = subtitle,
            leading = leading,
            trailing = trailing,
        )
        return
    }
    if (tema.esArcade) {
        ArcadeTopHeader(
            titulo = title,
            modifier = modifier,
            subtitulo = subtitle,
            leading = leading,
            trailing = trailing,
        )
        return
    }

    if (tema.esTicket) {
        TicketTopHeader(
            titulo = title,
            modifier = modifier,
            subtitulo = subtitle,
            leading = leading,
            trailing = trailing,
        )
        return
    }
    if (tema.esPlano) {
        PlanoTopHeader(
            titulo = title,
            modifier = modifier,
            subtitulo = subtitle,
            leading = leading,
            trailing = trailing?.let { tr -> { Row(verticalAlignment = Alignment.CenterVertically, content = tr) } },
        )
        return
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(if (retro) 10.dp else 8.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (retro) title.uppercase() else title,
                color = tema.texto,
                fontSize = if (retro) 22.sp else 24.sp,
                fontWeight = if (retro) FontWeight.Black else FontWeight.Bold,
                letterSpacing = if (retro) 0.6.sp else (-0.5).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = if (retro) subtitle.uppercase() else subtitle,
                    color = tema.textoSecundario,
                    fontFamily = if (retro) LocalMonoFont.current else FontFamily.Default,
                    fontSize = if (retro) 11.sp else 12.sp,
                    fontWeight = if (retro) FontWeight.Bold else FontWeight.SemiBold,
                    letterSpacing = if (retro) 0.8.sp else 0.sp,
                    maxLines = 1,
                )
            }
        }
        if (trailing != null) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(if (retro) 8.dp else 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = trailing,
            )
        }
    }
}

@Composable
fun AdaptiveIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    retroContainerColor: Color = LocalTemaApp.current.superficie,
    tint: Color = LocalTemaApp.current.texto,
    enabled: Boolean = true,
    iconRotation: Float = 0f,
    escala: Float = 1f,
) {
    if (LocalModoRetro.current) {
        BrutalIconButton(
            icon = icon,
            contentDescription = contentDescription,
            onClick = onClick,
            modifier = modifier,
            containerColor = retroContainerColor,
            tint = tint,
            enabled = enabled,
            iconRotation = iconRotation,
        )
    } else if (LocalTemaApp.current.esTerminal) {
        TerminalToolbarButton(
            icon = icon,
            contentDescription = contentDescription,
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            tint = tint,
            iconRotation = iconRotation,
        )
    } else if (LocalTemaApp.current.esDiario) {
        val tema = LocalTemaApp.current
        DiarioSelloPrensa(
            icon = icon,
            contentDescription = contentDescription,
            tint = tint,
            fillColor = if (tint == tema.texto) tema.superficie else tint.copy(alpha = if (tema.esOscuro) 0.18f else 0.12f),
            onClick = onClick,
            modifier = modifier.graphicsLayer { rotationZ = iconRotation },
            enabled = enabled,
        )
    } else if (LocalTemaApp.current.esArcade) {
        val tema = LocalTemaApp.current
        val esNeutral = tint == tema.texto || tint == tema.textoSecundario
        val colorBoton = if (esNeutral) tema.superficie else tint
        val colorIcono = if (esNeutral) tint else tema.arcadeTextoContraste(colorBoton)
        ArcadeBotonPixelCircular(
            icon = icon,
            contentDescription = contentDescription,
            colorBoton = colorBoton,
            colorIcono = colorIcono,
            onClick = onClick,
            modifier = modifier.graphicsLayer { rotationZ = iconRotation },
            size = 40.dp * escala,
            enabled = enabled,
        )
    } else if (LocalTemaApp.current.esTicket) {
        val tema = LocalTemaApp.current
        val esNeutral = tint == tema.texto || tint == tema.textoSecundario
        val colorBoton = if (esNeutral) tema.superficie else tint
        val colorIcono = if (esNeutral) tint else tema.ticketTextoContraste(colorBoton)
        TicketBotonIcono(
            icon = icon,
            contentDescription = contentDescription,
            onClick = onClick,
            modifier = modifier.graphicsLayer { rotationZ = iconRotation },
            containerColor = colorBoton,
            tint = colorIcono,
            enabled = enabled,
        )
    } else if (LocalTemaApp.current.esPlano) {
        val tema = LocalTemaApp.current
        val esNeutral = tint == tema.texto || tint == tema.textoSecundario
        val colorAcento = if (esNeutral) tema.planoCian else tint
        PlanoBotonHerramienta(
            icon = icon,
            contentDescription = contentDescription,
            colorAcento = colorAcento,
            enabled = enabled,
            onClick = onClick,
            modifier = modifier.graphicsLayer { rotationZ = iconRotation },
        )
    } else {
        val interactionSource = remember { MutableInteractionSource() }
        IconButton(
            onClick = onClick,
            enabled = enabled,
            interactionSource = interactionSource,
            modifier = modifier.size(40.dp * escala).tactilePressScale(0.88f, interactionSource),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (enabled) tint else tint.copy(alpha = 0.35f),
                modifier = Modifier.size(23.dp * escala).graphicsLayer { rotationZ = iconRotation },
            )
        }
    }
}

@Composable
fun AdaptiveSectionHeader(
    titulo: String,
    modifier: Modifier = Modifier,
    retroContainerColor: Color = LocalTemaApp.current.colorAmarilloBrutal,
) {
    val tema = LocalTemaApp.current
    if (LocalModoRetro.current) {
        BrutalPillTag(
            texto = titulo,
            modifier = modifier,
            containerColor = retroContainerColor,
            textColor = tema.textoSobre(retroContainerColor),
        )
    } else if (tema.esTerminal) {
        TerminalPaneHeader(
            titulo = titulo,
            modifier = modifier,
        )
    } else if (tema.esDiario) {
        DiarioEncabezadoSeccion(
            titulo = titulo,
            colorAcento = tema.diarioCobalto,
            colorTextoTab = tema.diarioTextoSobreTinta,
            modifier = modifier,
        )
    } else if (tema.esArcade) {
        ArcadeEncabezadoPellet(
            titulo = titulo,
            colorAcento = tema.arcadeCian,
            colorTexto = tema.arcadeTextoContraste(tema.arcadeCian),
            modifier = modifier,
        )
    } else if (tema.esTicket) {
        TicketSeparadorCorte(
            titulo = titulo,
            colorAcento = tema.ticketIndigo,
            modifier = modifier,
        )
    } else if (tema.esPlano) {
        CotaSeccionPlano(
            titulo = titulo,
            colorAcento = tema.planoCian,
            modifier = modifier,
        )
    } else {
        Text(
            text = titulo.uppercase(),
            color = tema.textoSecundario,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp,
            modifier = modifier.padding(horizontal = 6.dp),
        )
    }
}

@Composable
fun AdaptiveActionButton(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = LocalTemaApp.current.acento,
    textColor: Color = LocalTemaApp.current.textoSobreAcento,
    enabled: Boolean = true,
) {
    val tema = LocalTemaApp.current
    val interactionSource = remember { MutableInteractionSource() }
    if (LocalModoRetro.current) {
        val shape = RoundedCornerShape(14.dp)
        val (pressX, pressY) = rememberBrutalPressOffset(interactionSource, 3.dp, 4.dp, enabled)
        Box(
            modifier = modifier
                .fillMaxWidth()
                .alpha(if (enabled) 1f else .45f)
                .padding(end = 3.dp, bottom = 4.dp)
                .drawBehind {
                    val r = 14.dp.toPx()
                    drawRoundRect(
                        color = tema.sombraBrutal,
                        topLeft = Offset(3.dp.toPx(), 4.dp.toPx()),
                        size = size,
                        cornerRadius = CornerRadius(r, r),
                    )
                },
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(x = pressX, y = pressY)
                    .height(52.dp)
                    .clip(shape)
                    .background(containerColor)
                    .border(1.8.dp, tema.bordeBrutal, shape)
                    .clickable(interactionSource = interactionSource, indication = null, enabled = enabled, role = Role.Button, onClick = onClick),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = texto.uppercase(),
                    color = textColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.2.sp,
                )
            }
        }
    } else if (tema.esTerminal) {
        val pressed by interactionSource.collectIsPressedAsState()
        val borderColor = if (containerColor == tema.superficie) tema.linea else containerColor
        val fillColor = if (pressed && enabled && containerColor == tema.superficie) tema.terminalElevado else containerColor
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(48.dp)
                .alpha(if (enabled) 1f else 0.42f)
                .background(fillColor)
                .border(1.dp, borderColor)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = texto.uppercase(),
                color = textColor,
                fontFamily = LocalMonoFont.current,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    } else if (tema.esDiario) {
        val shape = RoundedCornerShape(6.dp)
        val pressed by interactionSource.collectIsPressedAsState()
        val isNeutral = containerColor == tema.superficie
        val borderColor = if (isNeutral) tema.linea.copy(alpha = 0.72f) else containerColor
        val fillColor = containerColor
        val effectiveTextColor = when {
            isNeutral -> tema.texto
            containerColor == tema.diarioOcre -> tema.diarioTextoSobreOcre
            else -> textColor
        }
        val halftone = rememberHalftoneDotBrush(
            color = (if (isNeutral) tema.linea else containerColor).copy(alpha = 0.38f),
            tilePx = 8,
            radiusRatio = 0.28f,
        )
        Box(
            modifier = modifier
                .fillMaxWidth()
                .alpha(if (enabled) 1f else 0.42f)
                .padding(end = 3.dp, bottom = 3.dp)
                .drawBehind {
                    val off = 3.dp.toPx()
                    val r = 6.dp.toPx()
                    drawRoundRect(
                        brush = halftone,
                        topLeft = Offset(off, off),
                        size = size,
                        cornerRadius = CornerRadius(r, r),
                    )
                }
                .height(50.dp)
                .graphicsLayer {
                    val s = if (pressed && enabled) 0.98f else 1f
                    scaleX = s
                    scaleY = s
                }
                .clip(shape)
                .background(fillColor)
                .border(1.5.dp, borderColor, shape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = texto.uppercase(),
                color = effectiveTextColor,
                fontFamily = LocalMonoFont.current,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    } else if (tema.esArcade) {
        ArcadeBotonTextoPixel(
            texto = texto,
            onClick = onClick,
            modifier = modifier,
            containerColor = containerColor,
            textColor = tema.arcadeTextoContraste(containerColor),
            enabled = enabled,
        )
    } else if (tema.esTicket) {
        TicketBotonAccion(
            texto = texto,
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            containerColor = containerColor,
            contentColor = tema.ticketTextoContraste(containerColor),
            enabled = enabled,
        )
    } else if (tema.esPlano) {
        PlanoBotonAccion(
            texto = texto,
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            containerColor = containerColor,
            textColor = tema.planoTextoContraste(containerColor),
            enabled = enabled,
        )
    } else {
        Button(
            onClick = onClick,
            enabled = enabled,
            interactionSource = interactionSource,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = containerColor,
                contentColor = textColor,
            ),
            modifier = modifier.fillMaxWidth().height(52.dp).tactilePressScale(0.97f, interactionSource),
        ) {
            Text(texto, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun AdaptiveSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    if (LocalModoRetro.current) {
        val interactionSource = remember { MutableInteractionSource() }
        val pressed by interactionSource.collectIsPressedAsState()
        val trackColor by animateColorAsState(
            targetValue = if (checked) tema.retroLima else tema.superficie,
            animationSpec = MotionSpecs.colorTween(),
        )
        val thumbOffset by animateDpAsState(
            targetValue = if (checked) 23.dp else 3.dp,
            animationSpec = MotionSpecs.bouncySpring(),
        )
        val thumbScale by animateFloatAsState(
            targetValue = if (pressed) 1.12f else 1f,
            animationSpec = MotionSpecs.snappySpring(),
        )
        val thumbColor by animateColorAsState(
            targetValue = if (checked) tema.retroTintaOscura else tema.texto,
            animationSpec = MotionSpecs.colorTween(),
        )

        Box(
            modifier = modifier
                .size(width = 52.dp, height = 30.dp)
                .clip(CircleShape)
                .background(trackColor)
                .border(1.7.dp, tema.bordeBrutal, CircleShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = { onCheckedChange(!checked) },
                )
                .padding(2.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(20.dp)
                    .graphicsLayer { scaleX = thumbScale; scaleY = thumbScale }
                    .clip(CircleShape)
                    .background(thumbColor),
            )
        }
    } else if (tema.esTerminal) {
        val interactionSource = remember { MutableInteractionSource() }
        val thumbOffset by animateDpAsState(
            targetValue = if (checked) 23.dp else 3.dp,
            animationSpec = MotionSpecs.snappySpring(),
        )
        Box(
            modifier = modifier
                .size(width = 48.dp, height = 26.dp)
                .background(if (checked) tema.acento.copy(alpha = 0.22f) else tema.fondo)
                .border(1.dp, if (checked) tema.acento else tema.linea)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Switch,
                    onClick = { onCheckedChange(!checked) },
                ),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(18.dp)
                    .background(if (checked) tema.acento else tema.textoSecundario),
            )
        }
    } else if (tema.esDiario) {
        val interactionSource = remember { MutableInteractionSource() }
        val thumbOffset by animateDpAsState(
            targetValue = if (checked) 23.dp else 3.dp,
            animationSpec = MotionSpecs.snappySpring(),
        )
        val shape = RoundedCornerShape(6.dp)
        val thumbShape = RoundedCornerShape(4.dp)
        Box(
            modifier = modifier
                .size(width = 48.dp, height = 26.dp)
                .clip(shape)
                .background(if (checked) tema.diarioEsmeraldaFondo else tema.fondo)
                .border(1.4.dp, if (checked) tema.diarioEsmeralda else tema.linea.copy(alpha = 0.65f), shape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Switch,
                    onClick = { onCheckedChange(!checked) },
                ),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(18.dp)
                    .clip(thumbShape)
                    .background(if (checked) tema.diarioEsmeralda else tema.textoSecundario),
            )
        }
    } else if (tema.esArcade) {
        val interactionSource = remember { MutableInteractionSource() }
        val thumbOffset by animateDpAsState(
            targetValue = if (checked) 23.dp else 3.dp,
            animationSpec = MotionSpecs.snappySpring(),
        )
        Box(
            modifier = modifier
                .size(width = 48.dp, height = 26.dp)
                .placaPixelArcade(
                    fondo = if (checked) tema.arcadeVerdeFondo else tema.arcadeSuperficieProfunda,
                    borde = if (checked) tema.arcadeVerde else tema.linea,
                    paso = 2.8.dp,
                    grosorBorde = 1.6.dp,
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Switch,
                    onClick = { onCheckedChange(!checked) },
                ),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(18.dp)
                    .placaPixelArcade(
                        fondo = if (checked) tema.arcadeVerde else tema.textoSecundario,
                        borde = tema.arcadeSombra,
                        paso = 2.dp,
                        grosorBorde = 1.2.dp,
                    ),
            )
        }
    } else if (tema.esTicket) {
        val interactionSource = remember { MutableInteractionSource() }
        val thumbOffset by animateDpAsState(
            targetValue = if (checked) 23.dp else 3.dp,
            animationSpec = MotionSpecs.bouncySpring(),
        )
        Box(
            modifier = modifier
                .size(width = 48.dp, height = 26.dp)
                .clip(CircleShape)
                .background(if (checked) tema.ticketTealFondo else tema.ticketTalon)
                .border(1.2.dp, if (checked) tema.ticketTeal else tema.ticketBorde, CircleShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Switch,
                    onClick = { onCheckedChange(!checked) },
                ),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(if (checked) tema.ticketTeal else tema.textoSecundario),
            )
        }
    } else if (tema.esPlano) {
        val interactionSource = remember { MutableInteractionSource() }
        val thumbOffset by animateDpAsState(
            targetValue = if (checked) 23.dp else 3.dp,
            animationSpec = MotionSpecs.bouncySpring(),
        )
        Box(
            modifier = modifier
                .size(width = 48.dp, height = 26.dp)
                .placaChaflanPlano(
                    fondo = if (checked) tema.planoCian.copy(alpha = 0.20f) else tema.planoSuperficieProfunda,
                    borde = if (checked) tema.planoCian else tema.planoBorde,
                    chaflan = 5.dp,
                    grosorBorde = 1.4.dp,
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Switch,
                    onClick = { onCheckedChange(!checked) },
                ),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(18.dp)
                    .placaChaflanPlano(
                        fondo = if (checked) tema.planoCian else tema.textoSecundario,
                        borde = if (checked) tema.planoCian else tema.planoBorde,
                        chaflan = 3.dp,
                        grosorBorde = 1.dp,
                    ),
            )
        }
    } else {
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            colors = SwitchDefaults.colors(
                checkedThumbColor = tema.textoSobreAcento,
                checkedTrackColor = tema.acento,
                uncheckedThumbColor = tema.textoSecundario,
                uncheckedTrackColor = tema.fondo,
                uncheckedBorderColor = tema.linea,
            ),
        )
    }
}

/**
 * Control segmentado con píldora deslizante física (spring) que se desplaza suavemente
 * al cambiar de opción en ambos modos.
 */
@Composable
fun <T> AdaptiveSegmentedControl(
    items: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    label: @Composable (T, Boolean) -> Unit,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    if (tema.esTerminal) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .height(40.dp)
                .background(tema.superficie)
                .border(1.dp, tema.linea),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { index, item ->
                if (index > 0) {
                    Box(Modifier.width(1.dp).fillMaxHeight().background(tema.terminalDivisorSuave))
                }
                val isSelected = item == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(if (isSelected) tema.fondo else tema.superficie)
                        .drawBehind {
                            if (isSelected) {
                                drawRect(
                                    color = tema.acento,
                                    size = androidx.compose.ui.geometry.Size(size.width, 2.dp.toPx()),
                                )
                            }
                        }
                        .clickableNoRipple { onSelect(item) },
                    contentAlignment = Alignment.Center,
                ) {
                    label(item, isSelected)
                }
            }
        }
        return
    }
    if (tema.esDiario) {
        val outerShape = RoundedCornerShape(6.dp)
        val selectedIndex = items.indexOf(selected).coerceAtLeast(0)
        BoxWithConstraints(
            modifier = modifier
                .clip(outerShape)
                .background(tema.superficie)
                .border(1.4.dp, tema.linea.copy(alpha = 0.68f), outerShape)
                .padding(3.dp)
                .height(38.dp),
        ) {
            val count = items.size.coerceAtLeast(1)
            val slotWidth = maxWidth / count
            val indicatorOffset by animateDpAsState(
                targetValue = slotWidth * selectedIndex,
                animationSpec = MotionSpecs.snappySpring(),
            )
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(slotWidth)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(tema.diarioBermellon),
            )
            Row(
                modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEach { item ->
                    val isSelected = item == selected
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickableNoRipple { onSelect(item) },
                        contentAlignment = Alignment.Center,
                    ) {
                        label(item, isSelected)
                    }
                }
            }
        }
        return
    }
    if (tema.esArcade) {
        val selectedIndex = items.indexOf(selected).coerceAtLeast(0)
        BoxWithConstraints(
            modifier = modifier
                .marcoPixelArcade(
                    fondo = tema.arcadeSuperficieProfunda,
                    borde = tema.linea,
                    sombra = tema.arcadeSombra,
                    paso = 4.dp,
                    dobleLinea = false,
                    offsetSombraX = 1.5.dp,
                    offsetSombraY = 2.5.dp,
                )
                .padding(4.dp)
                .height(38.dp),
        ) {
            val count = items.size.coerceAtLeast(1)
            val slotWidth = maxWidth / count
            val indicatorOffset by animateDpAsState(
                targetValue = slotWidth * selectedIndex,
                animationSpec = MotionSpecs.snappySpring(),
            )
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(slotWidth)
                    .fillMaxHeight()
                    .placaPixelArcade(
                        fondo = tema.arcadeAmarillo,
                        borde = tema.arcadeSombra,
                        paso = 2.8.dp,
                        grosorBorde = 1.4.dp,
                    ),
            )
            Row(
                modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEach { item ->
                    val isSelected = item == selected
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickableNoRipple { onSelect(item) },
                        contentAlignment = Alignment.Center,
                    ) {
                        label(item, isSelected)
                    }
                }
            }
        }
        return
    }

    if (tema.esPlano) {
        val selectedIndex = items.indexOf(selected).coerceAtLeast(0)
        BoxWithConstraints(
            modifier = modifier
                .placaChaflanPlano(
                    fondo = tema.planoSuperficieProfunda,
                    borde = tema.planoBorde,
                    chaflan = 6.dp,
                    grosorBorde = 1.4.dp,
                )
                .padding(3.dp)
                .height(38.dp),
        ) {
            val count = items.size.coerceAtLeast(1)
            val slotWidth = maxWidth / count
            val indicatorOffset by animateDpAsState(
                targetValue = slotWidth * selectedIndex,
                animationSpec = MotionSpecs.snappySpring(),
            )
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(slotWidth)
                    .fillMaxHeight()
                    .placaChaflanPlano(
                        fondo = tema.planoCian,
                        borde = tema.planoCian,
                        chaflan = 4.dp,
                        grosorBorde = 1.dp,
                    ),
            )
            Row(
                modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEach { item ->
                    val isSelected = item == selected
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickableNoRipple { onSelect(item) },
                        contentAlignment = Alignment.Center,
                    ) {
                        label(item, isSelected)
                    }
                }
            }
        }
        return
    }

    if (tema.esTicket) {
        val selectedIndex = items.indexOf(selected).coerceAtLeast(0)
        val count = items.size.coerceAtLeast(1)
        val animatedIndex by animateFloatAsState(
            targetValue = selectedIndex.toFloat(),
            animationSpec = MotionSpecs.snappySpring(),
        )
        Box(
            modifier = modifier
                .height(40.dp)
                .drawBehind {
                    val td = 4.dp.toPx()
                    val nr = 3.5.dp.toPx()
                    val path = crearPathTiraRifaHorizontal(
                        size = size,
                        teethPerSide = 4,
                        toothDepthPx = td,
                        segmentos = count,
                        notchRadiusPx = nr,
                    )
                    translate(left = 1.dp.toPx(), top = 2.dp.toPx()) {
                        drawPath(path, tema.ticketSombra)
                    }
                    val innerW = (size.width - td * 2f).coerceAtLeast(1f)
                    val slotW = innerW / count
                    clipPath(path) {
                        drawRect(color = tema.superficie, topLeft = Offset.Zero, size = size)
                        val activeLeft = td + slotW * animatedIndex
                        val bleedLeft = if (animatedIndex < 0.25f) 0f else activeLeft
                        val bleedRight = if (animatedIndex > count - 1.25f) size.width else activeLeft + slotW
                        drawRect(
                            color = tema.ticketCoral,
                            topLeft = Offset(bleedLeft, 0f),
                            size = androidx.compose.ui.geometry.Size(bleedRight - bleedLeft, size.height),
                        )
                    }
                    val dash = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                        floatArrayOf(2.5.dp.toPx(), 2.5.dp.toPx()),
                        0f,
                    )
                    for (i in 1 until count) {
                        val x = td + slotW * i
                        drawLine(
                            color = tema.ticketBorde.copy(alpha = 0.45f),
                            start = Offset(x, nr + 2.dp.toPx()),
                            end = Offset(x, size.height - nr - 2.dp.toPx()),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = dash,
                        )
                    }
                    drawPath(path, tema.ticketBorde, style = Stroke(width = 1.1.dp.toPx()))
                }
                .padding(horizontal = 4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEach { item ->
                    val isSelected = item == selected
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickableNoRipple { onSelect(item) },
                        contentAlignment = Alignment.Center,
                    ) {
                        label(item, isSelected)
                    }
                }
            }
        }
        return
    }
    val outerShape = RoundedCornerShape(12.dp)
    val selectedIndex = items.indexOf(selected).coerceAtLeast(0)

    val containerMod = if (retro) {
        modifier
            .brutalShadow(radius = 12.dp, shadowColor = tema.sombraBrutal, offsetX = 2.5.dp, offsetY = 3.dp)
            .clip(outerShape)
            .background(tema.superficie)
            .border(1.7.dp, tema.bordeBrutal, outerShape)
            .padding(4.dp)
    } else {
        modifier
            .clip(outerShape)
            .background(tema.fondo.copy(alpha = 0.75f))
            .border(1.dp, tema.linea.copy(alpha = 0.55f), outerShape)
            .padding(3.dp)
    }

    BoxWithConstraints(modifier = containerMod.height(40.dp)) {
        val count = items.size.coerceAtLeast(1)
        val slotWidth = maxWidth / count
        val indicatorOffset by animateDpAsState(
            targetValue = slotWidth * selectedIndex,
            animationSpec = MotionSpecs.snappySpring(),
        )
        val pillColor by animateColorAsState(
            targetValue = tema.acento,
            animationSpec = MotionSpecs.colorTween(),
        )

        // Píldora deslizante elástica
        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(slotWidth)
                .fillMaxHeight()
                .clip(RoundedCornerShape(if (retro) 8.dp else 9.dp))
                .background(pillColor),
        )

        Row(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEach { item ->
                val isSelected = item == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickableNoRipple { onSelect(item) },
                    contentAlignment = Alignment.Center,
                ) {
                    label(item, isSelected)
                }
            }
        }
    }
}

/**
 * Barra de navegación flotante tipo cápsula (Floating Pill Dock) con indicador deslizante elástico:
 * - Modo Retro: cápsula flotante Neo-Brutalista con sombra dura y selector invertido deslizante.
 * - Modo Normal: cápsula flotante minimalista elevada con píldora de acento deslizante e íconos limpios.
 */
@Composable
fun AdaptiveBottomBar(
    selectedTab: AppTab,
    onSelect: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val retro = LocalModoRetro.current
    val tabs = AppTab.entries
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)

    if (tema.esTerminal) {
        val dockShape = RoundedCornerShape(8.dp)
        val keycapShape = RoundedCornerShape(5.dp)
        val dockBlocker = remember { MutableInteractionSource() }
        Box(
            modifier = modifier
                .fillMaxWidth()
                .background(Color.Transparent)
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 10.dp,
                        shape = dockShape,
                        ambientColor = Color.Black.copy(alpha = if (tema.esOscuro) 0.55f else 0.14f),
                        spotColor = Color.Black.copy(alpha = if (tema.esOscuro) 0.65f else 0.16f),
                    )
                    .clip(dockShape)
                    .background(tema.superficie)
                    .border(1.dp, tema.linea, dockShape)
                    .clickable(interactionSource = dockBlocker, indication = null, onClick = {})
                    .height(58.dp)
                    .padding(4.dp),
            ) {
                val slotWidth = maxWidth / tabs.size
                val indicatorOffset by animateDpAsState(
                    targetValue = slotWidth * selectedIndex,
                    animationSpec = MotionSpecs.snappySpring(),
                )

                // Keycap deslizante estilo teclado mecánico / IDE command bar
                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffset)
                        .width(slotWidth)
                        .fillMaxHeight()
                        .clip(keycapShape)
                        .background(tema.fondo)
                        .border(1.dp, tema.linea, keycapShape)
                        .drawBehind {
                            drawRect(
                                color = tema.acento,
                                size = androidx.compose.ui.geometry.Size(size.width, 2.dp.toPx()),
                            )
                        },
                )

                Row(
                    modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    tabs.forEach { tab ->
                        val active = tab == selectedTab
                        val interactionSource = remember { MutableInteractionSource() }
                        val pressed by interactionSource.collectIsPressedAsState()
                        val iconScale by animateFloatAsState(
                            targetValue = if (pressed) 0.88f else 1f,
                            animationSpec = MotionSpecs.bouncySpring(),
                        )
                        val contentTint by animateColorAsState(
                            targetValue = if (active) tema.acento else tema.textoSecundario,
                            animationSpec = MotionSpecs.colorTween(),
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(keycapShape)
                                .selectable(
                                    selected = active,
                                    role = Role.Tab,
                                    interactionSource = interactionSource,
                                    indication = null,
                                    onClick = { onSelect(tab) },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = tab.icono,
                                contentDescription = when (tab) {
                                    AppTab.CRONOMETRO -> textoApp(R.string.practica_nav_timer, "Cronómetro")
                                    AppTab.TIEMPOS -> textoApp(R.string.practica_tiempos_ac0ac, "Tiempos")
                                    AppTab.ESTADISTICAS -> textoApp(R.string.practica_nav_stats, "Estadísticas")
                                    AppTab.SESIONES -> textoApp(R.string.practica_sesiones_c2c4a, "Sesiones")
                                    AppTab.AJUSTES -> textoApp(R.string.practica_nav_ajustes, "Ajustes")
                                },
                                tint = contentTint,
                                modifier = Modifier
                                    .size(23.dp)
                                    .graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                    },
                            )
                        }
                    }
                }
            }
        }
        return
    }

    if (tema.esArcade) {
        val dockBlocker = remember { MutableInteractionSource() }
        val tabColorTarget = when (selectedTab) {
            AppTab.CRONOMETRO -> tema.arcadeRojo
            AppTab.TIEMPOS -> tema.arcadeCian
            AppTab.ESTADISTICAS -> tema.arcadeAmarillo
            AppTab.SESIONES -> tema.arcadeVerde
            AppTab.AJUSTES -> tema.arcadeMagenta
        }
        val activeTabColor by animateColorAsState(
            targetValue = tabColorTarget,
            animationSpec = MotionSpecs.colorTween(),
        )
        Box(
            modifier = modifier
                .fillMaxWidth()
                .background(Color.Transparent)
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .marcoPixelArcade(
                        fondo = tema.superficie,
                        borde = tema.linea,
                        sombra = tema.arcadeSombra,
                        paso = 6.dp,
                        dobleLinea = true,
                        offsetSombraX = 2.dp,
                        offsetSombraY = 4.dp,
                    )
                    .clickable(interactionSource = dockBlocker, indication = null, onClick = {})
                    .height(60.dp)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            ) {
                val slotWidth = maxWidth / tabs.size
                val btnSize = 44.dp
                val indicatorOffset by animateDpAsState(
                    targetValue = slotWidth * selectedIndex + (slotWidth - btnSize) / 2,
                    animationSpec = MotionSpecs.snappySpring(),
                )
                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffset)
                        .align(Alignment.CenterStart)
                        .size(btnSize)
                        .padding(bottom = 2.dp)
                        .botonCirculoPixelFondo(
                            fondo = activeTabColor,
                            borde = tema.arcadeSombra,
                            sombra = tema.arcadeSombra,
                            paso = 3.5.dp,
                            lipY = 2.5.dp,
                            brillo = true,
                        ),
                )
                Row(
                    modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    tabs.forEach { tab ->
                        val active = tab == selectedTab
                        val interactionSource = remember { MutableInteractionSource() }
                        val pressed by interactionSource.collectIsPressedAsState()
                        val iconScale by animateFloatAsState(
                            targetValue = if (pressed) 0.86f else 1f,
                            animationSpec = MotionSpecs.bouncySpring(),
                        )
                        val activeTint = when (tab) {
                            AppTab.ESTADISTICAS -> tema.arcadeTextoSobreClaro
                            AppTab.TIEMPOS, AppTab.SESIONES -> if (tema.esOscuro) tema.arcadeTextoSobreClaro else tema.arcadeTextoSobreOscuro
                            else -> tema.arcadeTextoSobreOscuro
                        }
                        val contentTint by animateColorAsState(
                            targetValue = if (active) activeTint else tema.texto.copy(alpha = 0.78f),
                            animationSpec = MotionSpecs.colorTween(),
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .selectable(
                                    selected = active,
                                    role = Role.Tab,
                                    interactionSource = interactionSource,
                                    indication = null,
                                    onClick = { onSelect(tab) },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (active) tab.iconoRelleno else tab.icono,
                                contentDescription = when (tab) {
                                    AppTab.CRONOMETRO -> textoApp(R.string.practica_nav_timer, "Cronómetro")
                                    AppTab.TIEMPOS -> textoApp(R.string.practica_tiempos_ac0ac, "Tiempos")
                                    AppTab.ESTADISTICAS -> textoApp(R.string.practica_nav_stats, "Estadísticas")
                                    AppTab.SESIONES -> textoApp(R.string.practica_sesiones_c2c4a, "Sesiones")
                                    AppTab.AJUSTES -> textoApp(R.string.practica_nav_ajustes, "Ajustes")
                                },
                                tint = contentTint,
                                modifier = Modifier
                                    .size(22.dp)
                                    .graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                    },
                            )
                        }
                    }
                }
            }
        }
        return
    }

    if (tema.esPlano) {
        val dockBlocker = remember { MutableInteractionSource() }
        val tabColorTarget = when (selectedTab) {
            AppTab.CRONOMETRO -> tema.planoCian
            AppTab.TIEMPOS -> tema.planoAmarillo
            AppTab.ESTADISTICAS -> tema.planoEsmeralda
            AppTab.SESIONES -> tema.planoNaranja
            AppTab.AJUSTES -> tema.planoLila
        }
        val activeTabColor by animateColorAsState(
            targetValue = tabColorTarget,
            animationSpec = MotionSpecs.colorTween(),
        )
        Box(
            modifier = modifier
                .fillMaxWidth()
                .background(Color.Transparent)
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .drawBehind {
                        val c = 9.dp.toPx()
                        val path = crearPathChaflan(size, c)
                        drawPath(path, color = tema.superficie)
                        drawPath(path, color = tema.planoBorde, style = Stroke(width = 1.4.dp.toPx()))
                        // Ticks milimetrados en el borde inferior de la barra
                        val tickStep = 10.dp.toPx()
                        var tx = c + tickStep
                        var idx = 0
                        while (tx < size.width - c) {
                            val h = if (idx % 2 == 0) 4.dp.toPx() else 2.dp.toPx()
                            drawLine(
                                color = tema.planoBordeSuave,
                                start = Offset(tx, size.height - h),
                                end = Offset(tx, size.height),
                                strokeWidth = 0.8.dp.toPx(),
                            )
                            tx += tickStep
                            idx++
                        }
                    }
                    .clickable(interactionSource = dockBlocker, indication = null, onClick = {})
                    .padding(horizontal = 6.dp, vertical = 5.dp),
            ) {
                val slotWidth = maxWidth / tabs.size
                val indicatorOffset by animateDpAsState(
                    targetValue = slotWidth * selectedIndex,
                    animationSpec = MotionSpecs.snappySpring(),
                )
                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffset)
                        .width(slotWidth)
                        .fillMaxHeight()
                        .padding(horizontal = 2.dp)
                        .drawBehind {
                            val path = crearPathChaflan(size, 6.dp.toPx())
                            drawPath(path, color = activeTabColor)
                            drawCircle(
                                color = tema.planoTextoContraste(activeTabColor).copy(alpha = 0.55f),
                                radius = 1.6.dp.toPx(),
                                center = Offset(size.width / 2f, 5.dp.toPx()),
                            )
                        },
                )
                Row(
                    modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    tabs.forEach { tab ->
                        val active = tab == selectedTab
                        val interactionSource = remember { MutableInteractionSource() }
                        val pressed by interactionSource.collectIsPressedAsState()
                        val iconScale by animateFloatAsState(
                            targetValue = if (pressed) 0.86f else 1f,
                            animationSpec = MotionSpecs.bouncySpring(),
                        )
                        val activeTint = tema.planoTextoContraste(activeTabColor)
                        val contentTint by animateColorAsState(
                            targetValue = if (active) activeTint else tema.texto.copy(alpha = 0.72f),
                            animationSpec = MotionSpecs.colorTween(),
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .selectable(
                                    selected = active,
                                    role = Role.Tab,
                                    interactionSource = interactionSource,
                                    indication = null,
                                    onClick = { onSelect(tab) },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (active) tab.iconoRelleno else tab.icono,
                                contentDescription = when (tab) {
                                    AppTab.CRONOMETRO -> textoApp(R.string.practica_nav_timer, "Cronómetro")
                                    AppTab.TIEMPOS -> textoApp(R.string.practica_tiempos_ac0ac, "Tiempos")
                                    AppTab.ESTADISTICAS -> textoApp(R.string.practica_nav_stats, "Estadísticas")
                                    AppTab.SESIONES -> textoApp(R.string.practica_sesiones_c2c4a, "Sesiones")
                                    AppTab.AJUSTES -> textoApp(R.string.practica_nav_ajustes, "Ajustes")
                                },
                                tint = contentTint,
                                modifier = Modifier
                                    .size(22.dp)
                                    .graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                    },
                            )
                        }
                    }
                }
            }
        }
        return
    }

    if (tema.esTicket) {
        val dockBlocker = remember { MutableInteractionSource() }
        val tabColorTarget = when (selectedTab) {
            AppTab.CRONOMETRO -> tema.ticketCoral
            AppTab.TIEMPOS -> tema.ticketIndigo
            AppTab.ESTADISTICAS -> tema.ticketTeal
            AppTab.SESIONES -> tema.ticketOro
            AppTab.AJUSTES -> tema.ticketVioleta
        }
        val activeTabColor by animateColorAsState(
            targetValue = tabColorTarget,
            animationSpec = MotionSpecs.colorTween(),
        )
        val animatedIndex by animateFloatAsState(
            targetValue = selectedIndex.toFloat(),
            animationSpec = MotionSpecs.snappySpring(),
        )
        Box(
            modifier = modifier
                .fillMaxWidth()
                .background(Color.Transparent)
                .navigationBarsPadding()
                .padding(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .drawBehind {
                        val td = 5.dp.toPx()
                        val nr = 4.dp.toPx()
                        val path = crearPathTiraRifaHorizontal(
                            size = size,
                            teethPerSide = 6,
                            toothDepthPx = td,
                            segmentos = tabs.size,
                            notchRadiusPx = nr,
                        )
                        translate(left = 1.5.dp.toPx(), top = 3.dp.toPx()) {
                            drawPath(path, tema.ticketSombra)
                        }
                        val innerW = (size.width - td * 2f).coerceAtLeast(1f)
                        val slotW = innerW / tabs.size
                        clipPath(path) {
                            drawRect(color = tema.superficie, topLeft = Offset.Zero, size = size)
                            val activeLeft = td + slotW * animatedIndex
                            val bleedLeft = if (animatedIndex < 0.25f) 0f else activeLeft
                            val bleedRight = if (animatedIndex > tabs.size - 1.25f) size.width else activeLeft + slotW
                            drawRect(
                                color = activeTabColor,
                                topLeft = Offset(bleedLeft, 0f),
                                size = androidx.compose.ui.geometry.Size(bleedRight - bleedLeft, size.height),
                            )
                            // Pequeño punto de perforación física arriba del boleto activo
                            drawCircle(
                                color = tema.ticketTextoContraste(activeTabColor).copy(alpha = 0.45f),
                                radius = 1.8.dp.toPx(),
                                center = Offset(activeLeft + slotW / 2f, 6.5.dp.toPx()),
                            )
                        }
                        val dash = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                            floatArrayOf(3.dp.toPx(), 3.dp.toPx()),
                            0f,
                        )
                        val lineC = tema.ticketBorde.copy(alpha = 0.42f)
                        for (i in 1 until tabs.size) {
                            val x = td + slotW * i
                            drawLine(
                                color = lineC,
                                start = Offset(x, nr + 2.dp.toPx()),
                                end = Offset(x, size.height - nr - 2.dp.toPx()),
                                strokeWidth = 1.dp.toPx(),
                                pathEffect = dash,
                            )
                        }
                        drawPath(path, tema.ticketBorde, style = Stroke(width = 1.15.dp.toPx()))
                    }
                    .clickable(interactionSource = dockBlocker, indication = null, onClick = {})
                    .padding(horizontal = 5.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    tabs.forEach { tab ->
                        val active = tab == selectedTab
                        val interactionSource = remember { MutableInteractionSource() }
                        val pressed by interactionSource.collectIsPressedAsState()
                        val iconScale by animateFloatAsState(
                            targetValue = if (pressed) 0.86f else 1f,
                            animationSpec = MotionSpecs.bouncySpring(),
                        )
                        val activeTint = tema.ticketTextoContraste(activeTabColor)
                        val contentTint by animateColorAsState(
                            targetValue = if (active) activeTint else tema.texto.copy(alpha = 0.72f),
                            animationSpec = MotionSpecs.colorTween(),
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .selectable(
                                    selected = active,
                                    role = Role.Tab,
                                    interactionSource = interactionSource,
                                    indication = null,
                                    onClick = { onSelect(tab) },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (active) tab.iconoRelleno else tab.icono,
                                contentDescription = when (tab) {
                                    AppTab.CRONOMETRO -> textoApp(R.string.practica_nav_timer, "Cronómetro")
                                    AppTab.TIEMPOS -> textoApp(R.string.practica_tiempos_ac0ac, "Tiempos")
                                    AppTab.ESTADISTICAS -> textoApp(R.string.practica_nav_stats, "Estadísticas")
                                    AppTab.SESIONES -> textoApp(R.string.practica_sesiones_c2c4a, "Sesiones")
                                    AppTab.AJUSTES -> textoApp(R.string.practica_nav_ajustes, "Ajustes")
                                },
                                tint = contentTint,
                                modifier = Modifier
                                    .size(22.dp)
                                    .graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                    },
                            )
                        }
                    }
                }
            }
        }
        return
    }

    if (tema.esDiario) {
        val dockShape = RoundedCornerShape(percent = 50)
        val tabShape = RoundedCornerShape(percent = 50)
        val dockBlocker = remember { MutableInteractionSource() }
        val sectionColorTarget = when (selectedTab) {
            AppTab.CRONOMETRO -> tema.diarioBermellon
            AppTab.TIEMPOS -> tema.diarioCobalto
            AppTab.ESTADISTICAS -> tema.diarioEsmeralda
            AppTab.SESIONES -> tema.diarioOcre
            AppTab.AJUSTES -> tema.diarioCiruela
        }
        val activeTabColor by animateColorAsState(
            targetValue = sectionColorTarget,
            animationSpec = MotionSpecs.colorTween(),
        )
        val rimColor = tema.linea.copy(alpha = if (tema.esOscuro) 0.78f else 0.72f)
        val halftoneBrush = rememberHalftoneDotBrush(
            color = tema.linea.copy(alpha = if (tema.esOscuro) 0.52f else 0.30f),
            tilePx = 9,
            radiusRatio = 0.28f,
        )
        Box(
            modifier = modifier
                .fillMaxWidth()
                .background(Color.Transparent)
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 3.5.dp, bottom = 3.5.dp)
                    .drawBehind {
                        val off = 3.5.dp.toPx()
                        val r = size.minDimension / 2f
                        drawRoundRect(
                            brush = halftoneBrush,
                            topLeft = Offset(off, off),
                            size = size,
                            cornerRadius = CornerRadius(r, r),
                        )
                    }
                    .clip(dockShape)
                    .background(tema.superficie)
                    .border(1.6.dp, rimColor, dockShape)
                    .clickable(interactionSource = dockBlocker, indication = null, onClick = {}),
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .padding(horizontal = 5.dp, vertical = 5.dp),
                ) {
                    val slotWidth = maxWidth / tabs.size
                    val indicatorOffset by animateDpAsState(
                        targetValue = slotWidth * selectedIndex,
                        animationSpec = MotionSpecs.snappySpring(),
                    )

                    Box(
                        modifier = Modifier
                            .offset(x = indicatorOffset)
                            .width(slotWidth)
                            .fillMaxHeight()
                            .clip(tabShape)
                            .background(activeTabColor),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        tabs.forEach { tab ->
                            val active = tab == selectedTab
                            val interactionSource = remember { MutableInteractionSource() }
                            val pressed by interactionSource.collectIsPressedAsState()
                            val iconScale by animateFloatAsState(
                                targetValue = if (pressed) 0.88f else 1f,
                                animationSpec = MotionSpecs.bouncySpring(),
                            )
                            val activeContentTint = if (tab == AppTab.SESIONES) {
                                tema.diarioTextoSobreOcre
                            } else {
                                tema.diarioTextoSobreTinta
                            }
                            val contentTint by animateColorAsState(
                                targetValue = if (active) activeContentTint else tema.texto.copy(alpha = 0.76f),
                                animationSpec = MotionSpecs.colorTween(),
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(tabShape)
                                    .selectable(
                                        selected = active,
                                        role = Role.Tab,
                                        interactionSource = interactionSource,
                                        indication = null,
                                        onClick = { onSelect(tab) },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = tab.icono,
                                    contentDescription = when (tab) {
                                        AppTab.CRONOMETRO -> textoApp(R.string.practica_nav_timer, "Cronómetro")
                                        AppTab.TIEMPOS -> textoApp(R.string.practica_tiempos_ac0ac, "Tiempos")
                                        AppTab.ESTADISTICAS -> textoApp(R.string.practica_nav_stats, "Estadísticas")
                                        AppTab.SESIONES -> textoApp(R.string.practica_sesiones_c2c4a, "Sesiones")
                                        AppTab.AJUSTES -> textoApp(R.string.practica_nav_ajustes, "Ajustes")
                                    },
                                    tint = contentTint,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .graphicsLayer {
                                            scaleX = iconScale
                                            scaleY = iconScale
                                        },
                                )
                            }
                        }
                    }
                }
            }
        }
        return
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .navigationBarsPadding()
            .padding(
                start = if (retro) 16.dp else 18.dp,
                end = if (retro) 16.dp else 18.dp,
                top = 4.dp,
                bottom = if (tema.esPlumon) 6.dp else 10.dp,
            ),
        contentAlignment = Alignment.Center,
    ) {
        val dockRadius = when { tema.esPlumon -> 29.dp; retro -> 29.dp; else -> 30.dp }
        val dockShape = RoundedCornerShape(dockRadius)
        val innerPad = if (retro) 4.dp else 5.dp

        val dockModifier = if (tema.esPlumon) {
            Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 9.dp,
                    shape = dockShape,
                    clip = false,
                    ambientColor = Color.Black.copy(alpha = if (tema.esOscuro) .45f else .23f),
                    spotColor = Color.Black.copy(alpha = if (tema.esOscuro) .56f else .28f),
                )
                .background(tema.fondo, dockShape)
                .marcoPlumon(tema.texto, 3.7.dp, dockRadius)
        } else if (tema.esHorizonte) {
            val oscuro = tema.esOscuro
            val cristal = if (oscuro) Color(0xFF221D4A) else Color(0xFFFAEFFF)
            val sombra = if (oscuro) Color(0xFF050318) else Color(0xFF422857)
            Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 14.dp,
                    shape = dockShape,
                    ambientColor = sombra.copy(alpha = if (oscuro) .55f else .28f),
                    spotColor = sombra.copy(alpha = if (oscuro) .66f else .37f),
                )
                .clip(dockShape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            cristal.copy(alpha = if (oscuro) .93f else .89f),
                            cristal.copy(alpha = if (oscuro) .83f else .76f),
                        ),
                    ),
                )
                .border(
                    1.dp,
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = if (oscuro) .30f else .70f),
                            Color.White.copy(alpha = if (oscuro) .14f else .32f),
                        ),
                    ),
                    dockShape,
                )
        } else if (retro) {
            Modifier
                .fillMaxWidth()
                .brutalShadow(
                    radius = dockRadius,
                    shadowColor = tema.sombraBrutal,
                    offsetX = 2.dp,
                    offsetY = 4.dp,
                )
                .clip(dockShape)
                .background(tema.superficie)
                .border(1.8.dp, tema.bordeBrutal, dockShape)
        } else {
            Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 14.dp,
                    shape = dockShape,
                    ambientColor = Color.Black.copy(alpha = if (tema.esOscuro) 0.45f else 0.14f),
                    spotColor = Color.Black.copy(alpha = if (tema.esOscuro) 0.55f else 0.16f),
                )
                .clip(dockShape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            tema.superficie.copy(alpha = if (tema.esOscuro) .94f else .95f),
                            tema.superficie.copy(alpha = if (tema.esOscuro) .83f else .85f),
                        ),
                    ),
                )
                .border(1.dp, tema.linea.copy(alpha = if (tema.esOscuro) 0.5f else 0.65f), dockShape)
        }

        val dockBlocker = remember { MutableInteractionSource() }
        BoxWithConstraints(
            modifier = dockModifier
                .clickable(interactionSource = dockBlocker, indication = null, onClick = {})
                .height(if (retro || tema.esPlumon || tema.esHorizonte) 64.dp else 60.dp)
                .padding(innerPad),
        ) {
            val slotWidth = maxWidth / tabs.size
            val indicatorOffset by animateDpAsState(
                targetValue = slotWidth * selectedIndex,
                animationSpec = MotionSpecs.snappySpring(),
            )
            val indicatorShape = CircleShape

            val indicatorWidth = when {
                tema.esPlumon -> 44.dp
                else -> slotWidth
            }
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset + (slotWidth - indicatorWidth) / 2)
                    .align(Alignment.CenterStart)
                    .width(indicatorWidth)
                    .height(if (tema.esPlumon) 36.dp else 48.dp)
                    .then(
                        if (tema.esPlumon) {
                            Modifier.circuloPlumon(tema.acento, 2.3.dp)
                        } else {
                            Modifier.clip(indicatorShape).background(
                                when {
                                    retro -> tema.retroLima
                                    tema.esHorizonte -> Color(0xFF8272A4).copy(alpha = if (tema.esOscuro) 0.3f else 0.16f)
                                    else -> Color.Black.copy(alpha = if (tema.esOscuro) 0.28f else 0.06f)
                                },
                            )
                        },
                    ),
            )

            Row(
                modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEach { tab ->
                    val active = tab == selectedTab
                    val interactionSource = remember { MutableInteractionSource() }
                    val pressed by interactionSource.collectIsPressedAsState()

                    val iconScale by animateFloatAsState(
                        targetValue = when {
                            pressed -> 0.86f
                            active && retro -> 1.08f
                            else -> 1f
                        },
                        animationSpec = MotionSpecs.bouncySpring(),
                    )

                    val contentTint by animateColorAsState(
                        targetValue = when {
                            active && retro -> tema.retroTintaOscura
                            active && tema.esPlumon -> tema.acento
                            tema.esPlumon -> tema.texto.copy(alpha = .82f)
                            active -> tema.acento
                            retro -> tema.texto
                            else -> tema.texto
                        },
                        animationSpec = MotionSpecs.colorTween(),
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(indicatorShape)
                            .selectable(
                                selected = active,
                                role = Role.Tab,
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = { onSelect(tab) },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = when {
                                retro -> tab.iconoRetro
                                tema.esPlumon && tab == AppTab.ESTADISTICAS -> AppIcons.NavigationChart
                                tema.esPlumon -> tab.icono
                                else -> tab.iconoRelleno
                            },
                            contentDescription = when (tab) {
                                AppTab.CRONOMETRO -> textoApp(R.string.practica_nav_timer, "Cronómetro")
                                AppTab.TIEMPOS -> textoApp(R.string.practica_tiempos_ac0ac, "Tiempos")
                                AppTab.ESTADISTICAS -> textoApp(R.string.practica_nav_stats, "Estadísticas")
                                AppTab.SESIONES -> textoApp(R.string.practica_sesiones_c2c4a, "Sesiones")
                                AppTab.AJUSTES -> textoApp(R.string.practica_nav_ajustes, "Ajustes")
                            },
                            tint = contentTint,
                            modifier = Modifier
                                .size(if (tema.esPlumon) 26.dp else 28.dp)
                                .offset(y = if (retro && active) (-1).dp else 0.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdaptiveEmptyState(
    icon: ImageVector,
    titulo: String,
    descripcion: String,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    if (LocalModoRetro.current) {
        Box(
            modifier = modifier.fillMaxWidth().padding(horizontal = 24.dp).staggeredEntrance(),
            contentAlignment = Alignment.Center,
        ) {
            BrutalCard(radius = 16.dp) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    BrutalIconBadge(
                        icon = icon,
                        backgroundColor = tema.acento,
                        iconTint = tema.textoSobreAcento,
                        size = 48.dp,
                    )
                    Text(
                        text = titulo.uppercase(),
                        color = tema.texto,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.6.sp,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = descripcion,
                        color = tema.textoSecundario,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    } else if (tema.esTerminal) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 28.dp)
                .background(tema.superficie)
                .border(1.dp, tema.linea)
                .padding(horizontal = 24.dp, vertical = 28.dp)
                .staggeredEntrance(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(tema.fondo)
                    .border(1.dp, tema.linea),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, null, tint = tema.acento, modifier = Modifier.size(22.dp))
            }
            Text(
                text = titulo,
                color = tema.texto,
                fontFamily = LocalMonoFont.current,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = descripcion,
                color = tema.textoSecundario,
                fontFamily = LocalMonoFont.current,
                fontSize = 12.5.sp,
                lineHeight = 19.sp,
                textAlign = TextAlign.Center,
            )
        }
    } else if (tema.esDiario) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 28.dp)
                .recortePrensaDiario(tema, radio = 8.dp)
                .padding(horizontal = 24.dp, vertical = 28.dp)
                .staggeredEntrance(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(tema.diarioCobaltoFondo)
                    .border(1.4.dp, tema.diarioCobalto.copy(alpha = 0.65f), RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, null, tint = tema.diarioCobalto, modifier = Modifier.size(22.dp))
            }
            Text(
                text = titulo,
                color = tema.texto,
                fontFamily = FontFamily.Serif,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = descripcion,
                color = tema.textoSecundario,
                fontSize = 13.5.sp,
                lineHeight = 19.sp,
                textAlign = TextAlign.Center,
            )
        }
    } else if (tema.esArcade) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 28.dp)
                .marcoPixelArcade(
                    fondo = tema.arcadeSuperficieProfunda,
                    borde = tema.linea,
                    sombra = tema.arcadeSombra,
                    paso = 6.dp,
                    dobleLinea = true,
                )
                .padding(horizontal = 24.dp, vertical = 28.dp)
                .staggeredEntrance(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .botonCirculoPixelFondo(
                        fondo = tema.arcadeCian,
                        borde = tema.arcadeSombra,
                        sombra = tema.arcadeSombra,
                        paso = 3.5.dp,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, null, tint = tema.arcadeTextoContraste(tema.arcadeCian), modifier = Modifier.size(22.dp))
            }
            Text(
                text = titulo.uppercase(),
                color = tema.texto,
                fontFamily = FuenteArcade,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = descripcion,
                color = tema.textoSecundario,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                textAlign = TextAlign.Center,
            )
        }
    } else if (tema.esPlano) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 28.dp)
                .marcoCrucePlano(
                    fondo = tema.superficie,
                    borde = tema.planoBorde,
                    colorEscuadra = tema.planoCian,
                    overshoot = 8.dp,
                    largoEscuadra = 15.dp,
                    grosorBorde = 1.5.dp,
                )
                .padding(horizontal = 24.dp, vertical = 30.dp)
                .staggeredEntrance(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .placaChaflanPlano(
                        fondo = tema.planoCian.copy(alpha = 0.16f),
                        borde = tema.planoCian,
                        chaflan = 7.dp,
                        grosorBorde = 1.5.dp,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, null, tint = tema.planoCian, modifier = Modifier.size(22.dp))
            }
            Text(
                text = titulo.uppercase(),
                color = tema.texto,
                fontFamily = FuentePlano,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                textAlign = TextAlign.Center,
            )
            Text(
                text = descripcion,
                color = tema.textoSecundario,
                fontSize = 13.5.sp,
                lineHeight = 19.sp,
                textAlign = TextAlign.Center,
            )
        }
    } else if (tema.esTicket) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 28.dp)
                .reciboDentadoDoble(
                    fondo = tema.superficie,
                    borde = tema.ticketBorde,
                    sombra = tema.ticketSombra,
                    franjaSuperior = tema.ticketIndigo,
                )
                .padding(horizontal = 24.dp, vertical = 30.dp)
                .staggeredEntrance(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(tema.ticketIndigo.copy(alpha = 0.14f))
                    .border(1.5.dp, tema.ticketIndigo, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, null, tint = tema.ticketIndigo, modifier = Modifier.size(22.dp))
            }
            Text(
                text = titulo.uppercase(),
                color = tema.texto,
                fontFamily = FuenteTicket,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = descripcion,
                color = tema.textoSecundario,
                fontSize = 13.5.sp,
                lineHeight = 19.sp,
                textAlign = TextAlign.Center,
            )
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp, vertical = 48.dp)
                .staggeredEntrance(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(tema.acento.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, null, tint = tema.acento, modifier = Modifier.size(26.dp))
            }
            Text(
                text = titulo,
                color = tema.texto,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = descripcion,
                color = tema.textoSecundario,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

object PreviewSampleData {
    private const val BASE_EPOCH = 1_760_000_000_000L

    val tiemposDemo: List<Tiempo> = listOf(
        Tiempo("1", 15.84, "R U2 F' D L2 B R' U D2 F2 L' B2 U R2 D'", BASE_EPOCH - 900_000L, "3x3"),
        Tiempo("2", 14.21, "F2 D' L2 U R2 F2 U2 L2 D' B' L D R' U' F", BASE_EPOCH - 800_000L, "3x3"),
        Tiempo("3", 13.65, "U' B2 L2 F2 U' B2 D2 R2 U' L' D' F U' R B", BASE_EPOCH - 700_000L, "3x3"),
        Tiempo("4", 16.40, "L2 U' R2 D B2 R2 U2 F2 L' B D2 U F' R2 D", BASE_EPOCH - 600_000L, "3x3", PenalizacionTiempo.DNF),
        Tiempo("5", 14.25, "D2 R' U2 L F2 R' D2 B2 R B U' L2 D' F U2", BASE_EPOCH - 500_000L, "3x3", PenalizacionTiempo.MAS_DOS),
        Tiempo("6", 12.92, "B2 U2 F' L2 B' D2 R2 F' L2 D R F' U2 B2 L", BASE_EPOCH - 400_000L, "3x3"),
        Tiempo("7", 13.48, "R2 B' U2 F' D2 F R2 F2 D' L B2 U F2 L' U'", BASE_EPOCH - 300_000L, "3x3"),
        Tiempo("8", 11.87, "U R2 D' B2 U2 L2 U F2 R' B' D F U' R2 B2", BASE_EPOCH - 200_000L, "3x3"),
        Tiempo("9", 13.11, "F' U2 R2 D2 B' R2 D2 F L' U' R B' F2 L D", BASE_EPOCH - 100_000L, "3x3"),
    )

    val sesionesDemo: List<Sesion> = listOf(
        Sesion("s1", tiemposDemo, "Standard", "3x3"),
        Sesion("s2", tiemposDemo.take(3), "Rápido", "2x2"),
        Sesion("s3", emptyList(), "Ciegas", "3x3 BLD"),
        Sesion("s4", emptyList(), "Grandes", "7x7"),
        Sesion("s5", emptyList(), "Pyra", "Pyraminx"),
        Sesion("s6", emptyList(), "Sq1", "Square 1"),
    )
}
