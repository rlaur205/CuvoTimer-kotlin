package org.example.project.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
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
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import org.example.project.ui.icons.AppIcons

enum class AppTab(val titulo: String, val icono: ImageVector) {
    CRONOMETRO("TIMER", AppIcons.Stopwatch),
    TIEMPOS("LOGS", AppIcons.ListTray),
    ESTADISTICAS("STATS", AppIcons.ChartBar),
    SESIONES("CUBOS", AppIcons.Sessions),
    AJUSTES("CONFIG", AppIcons.Settings),
}

@Composable
fun TimeCuberTheme(
    tema: TemaApp,
    content: @Composable () -> Unit,
) {
    SystemBarsEffect(isDarkTheme = tema.esOscuro)

    val colorScheme = if (tema.esOscuro) {
        darkColorScheme(
            primary = tema.acento,
            onPrimary = tema.textoSobreAcento,
            background = tema.fondo,
            onBackground = tema.texto,
            surface = tema.superficie,
            onSurface = tema.texto,
            surfaceVariant = tema.superficie,
            onSurfaceVariant = tema.textoSecundario,
            outline = tema.bordeBrutal,
            error = tema.colorPeligro,
        )
    } else {
        lightColorScheme(
            primary = tema.acento,
            onPrimary = tema.textoSobreAcento,
            background = tema.fondo,
            onBackground = tema.texto,
            surface = tema.superficie,
            onSurface = tema.texto,
            surfaceVariant = tema.superficie,
            onSurfaceVariant = tema.textoSecundario,
            outline = tema.bordeBrutal,
            error = tema.colorPeligro,
        )
    }

    CompositionLocalProvider(LocalTemaApp provides tema) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content,
        )
    }
}

/**
 * Modificador central Neo-Brutalista: dibuja sombra dura sólida desplazada (sin blur)
 * y reserva el margen exacto para que nunca se recorte dentro de listas o grids.
 */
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

@Composable
fun BrutalCard(
    modifier: Modifier = Modifier,
    radius: Dp = 15.dp,
    containerColor: Color = LocalTemaApp.current.superficie,
    borderColor: Color = LocalTemaApp.current.bordeBrutal,
    shadowColor: Color = LocalTemaApp.current.sombraBrutal,
    borderWidth: Dp = 1.75.dp,
    shadowX: Dp = 3.dp,
    shadowY: Dp = 3.5.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(radius)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .brutalShadow(radius = radius, shadowColor = shadowColor, offsetX = shadowX, offsetY = shadowY)
            .clip(shape)
            .background(containerColor)
            .border(borderWidth, borderColor, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        content = content,
    )
}

@Composable
fun BrutalBox(
    modifier: Modifier = Modifier,
    radius: Dp = 12.dp,
    containerColor: Color = LocalTemaApp.current.superficie,
    borderColor: Color = LocalTemaApp.current.bordeBrutal,
    shadowColor: Color = LocalTemaApp.current.sombraBrutal,
    borderWidth: Dp = 1.6.dp,
    shadowX: Dp = 2.5.dp,
    shadowY: Dp = 3.dp,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(radius)
    Box(
        modifier = modifier
            .brutalShadow(radius = radius, shadowColor = shadowColor, offsetX = shadowX, offsetY = shadowY)
            .clip(shape)
            .background(containerColor)
            .border(borderWidth, borderColor, shape),
        contentAlignment = contentAlignment,
        content = content,
    )
}

/**
 * Etiqueta de sección estilo Droplert: cápsula en mayúsculas monoespaciada con borde y sombra dura.
 */
@Composable
fun BrutalPillTag(
    texto: String,
    modifier: Modifier = Modifier,
    containerColor: Color = LocalTemaApp.current.superficie,
    textColor: Color = LocalTemaApp.current.texto,
) {
    val tema = LocalTemaApp.current
    BrutalBox(
        modifier = modifier,
        radius = 8.dp,
        containerColor = containerColor,
        borderColor = tema.bordeBrutal,
        shadowColor = tema.sombraBrutal,
        borderWidth = 1.5.dp,
        shadowX = 2.dp,
        shadowY = 2.dp,
    ) {
        Text(
            text = texto.uppercase(),
            color = textColor,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.2.sp,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

/**
 * Separador centrado estilo `— [ ACTIVE · 6 ] —` de Droplert.
 */
@Composable
fun BrutalCenteredTagDivider(
    texto: String,
    modifier: Modifier = Modifier,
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
                .background(tema.bordeBrutal.copy(alpha = 0.25f)),
        )
        BrutalPillTag(texto = texto)
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(tema.bordeBrutal.copy(alpha = 0.25f)),
        )
    }
}

/**
 * Sello de marca / cabecera ligeramente inclinado (-1.5°) estilo `DROPLERT`.
 */
@Composable
fun BrutalStampBadge(
    texto: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = LocalTemaApp.current.acento,
    textColor: Color = LocalTemaApp.current.textoSobreAcento,
    tiltDegrees: Float = -1.5f,
) {
    val tema = LocalTemaApp.current
    BrutalBox(
        modifier = modifier.rotate(tiltDegrees),
        radius = 10.dp,
        containerColor = backgroundColor,
        borderColor = tema.bordeBrutal,
        shadowColor = tema.sombraBrutal,
        borderWidth = 1.8.dp,
        shadowX = 2.5.dp,
        shadowY = 3.dp,
    ) {
        Text(
            text = texto.uppercase(),
            color = textColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.1.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

/**
 * Botón cuadrado Neo-Brutalista (42dp) con borde y sombra dura, como `←`, `⋮`, `⚙`, `🔍`.
 */
@Composable
fun BrutalIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = LocalTemaApp.current.superficie,
    tint: Color = LocalTemaApp.current.texto,
    enabled: Boolean = true,
) {
    val tema = LocalTemaApp.current
    val shape = RoundedCornerShape(11.dp)
    Box(
        modifier = modifier
            .brutalShadow(
                radius = 11.dp,
                shadowColor = if (enabled) tema.sombraBrutal else tema.sombraBrutal.copy(alpha = 0.25f),
                offsetX = 2.dp,
                offsetY = 2.5.dp,
            )
            .size(40.dp)
            .clip(shape)
            .background(containerColor)
            .border(1.6.dp, if (enabled) tema.bordeBrutal else tema.bordeBrutal.copy(alpha = 0.35f), shape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) tint else tint.copy(alpha = 0.32f),
            modifier = Modifier.size(19.dp),
        )
    }
}

/**
 * Botón CTA ancho estilo `+ ADD ANOTHER` con sombra dura y tipografía bold en mayúsculas.
 */
@Composable
fun BrutalActionButton(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = LocalTemaApp.current.acento,
    textColor: Color = LocalTemaApp.current.textoSobreAcento,
) {
    val tema = LocalTemaApp.current
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .brutalShadow(radius = 14.dp, shadowColor = tema.sombraBrutal, offsetX = 3.dp, offsetY = 4.dp)
            .height(52.dp)
            .clip(shape)
            .background(containerColor)
            .border(1.8.dp, tema.bordeBrutal, shape)
            .clickable(onClick = onClick),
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

/**
 * Icono cuadrado colorido estilo Droplert (Settings / Notifications squircle con borde y sombra).
 */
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

/**
 * Interruptor Neo-Brutalista grueso estilo Droplert: pista con borde de tinta y pulgar circular sólido.
 */
@Composable
fun BrutalSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    activeTrackColor: Color = LocalTemaApp.current.acento,
) {
    val tema = LocalTemaApp.current
    val trackColor by animateColorAsState(
        targetValue = if (checked) activeTrackColor else tema.fondo,
        animationSpec = tween(160),
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        animationSpec = tween(160),
    )
    val thumbColor = if (checked) Color(0xFF141414) else tema.superficie

    Box(
        modifier = modifier
            .size(width = 50.dp, height = 28.dp)
            .clip(CircleShape)
            .background(trackColor)
            .border(1.8.dp, tema.bordeBrutal, CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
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
                .clip(CircleShape)
                .background(thumbColor)
                .border(1.5.dp, tema.bordeBrutal, CircleShape),
        )
    }
}

@Composable
fun BrutalTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    val tema = LocalTemaApp.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(10.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title.uppercase(),
                color = tema.texto,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.6.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle.uppercase(),
                    color = tema.textoSecundario,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    maxLines = 1,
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
 * Control segmentado Neo-Brutalista estilo `1D | 1W | 1M | 1Y` con pestaña activa invertida.
 */
@Composable
fun <T> BrutalSegmentedControl(
    items: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    label: @Composable (T, Boolean) -> Unit,
) {
    val tema = LocalTemaApp.current
    val outerShape = RoundedCornerShape(12.dp)
    Row(
        modifier = modifier
            .brutalShadow(radius = 12.dp, shadowColor = tema.sombraBrutal, offsetX = 2.5.dp, offsetY = 3.dp)
            .clip(outerShape)
            .background(tema.superficie)
            .border(1.7.dp, tema.bordeBrutal, outerShape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEach { item ->
            val isSelected = item == selected
            val bg by animateColorAsState(
                targetValue = if (isSelected) tema.rellenoInvertido else Color.Transparent,
                animationSpec = tween(140),
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(bg)
                    .clickable { onSelect(item) }
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                label(item, isSelected)
            }
        }
    }
}

/**
 * Barra inferior Neo-Brutalista: regla gruesa superior y pestaña activa en bloque invertido con sombra dura.
 */
@Composable
fun BrutalBottomBar(
    selectedTab: AppTab,
    onSelect: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(tema.superficie)
            .navigationBarsPadding(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(tema.bordeBrutal),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppTab.entries.forEach { tab ->
                val active = tab == selectedTab
                val bg = if (active) tema.rellenoInvertido else Color.Transparent
                val fg = if (active) tema.textoInvertido else tema.textoSecundario
                val itemShape = RoundedCornerShape(10.dp)

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .then(
                            if (active) {
                                Modifier
                                    .brutalShadow(radius = 10.dp, shadowColor = tema.sombraBrutal, offsetX = 2.dp, offsetY = 2.dp)
                                    .clip(itemShape)
                                    .background(bg)
                                    .border(1.5.dp, tema.bordeBrutal, itemShape)
                            } else {
                                Modifier.clip(itemShape)
                            },
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onSelect(tab) },
                        )
                        .padding(vertical = 7.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(
                            imageVector = tab.icono,
                            contentDescription = tab.titulo,
                            tint = fg,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = tab.titulo,
                            color = fg,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BrutalEmptyState(
    icon: ImageVector,
    titulo: String,
    descripcion: String,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    Box(
        modifier = modifier.fillMaxWidth().padding(horizontal = 24.dp),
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
