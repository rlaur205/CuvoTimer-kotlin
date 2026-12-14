package org.example.project.ui.diario

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.theme.LocalMonoFont
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaVisual
import kotlin.random.Random

internal val TemaVisual.diarioBermellon: Color
    get() = if (esOscuro) Color(0xFFFF6B5B) else Color(0xFFD93829)

internal val TemaVisual.diarioBermellonFondo: Color
    get() = if (esOscuro) Color(0xFF3C201D) else Color(0xFFFCE0DC)

internal val TemaVisual.diarioCobalto: Color
    get() = if (esOscuro) Color(0xFF6EA8FF) else Color(0xFF1E56C5)

internal val TemaVisual.diarioCobaltoFondo: Color
    get() = if (esOscuro) Color(0xFF1B2B44) else Color(0xFFDCE8FF)

internal val TemaVisual.diarioEsmeralda: Color
    get() = if (esOscuro) Color(0xFF45D49B) else Color(0xFF147D54)

internal val TemaVisual.diarioEsmeraldaFondo: Color
    get() = if (esOscuro) Color(0xFF173428) else Color(0xFFD6F4E7)

internal val TemaVisual.diarioOcre: Color
    get() = if (esOscuro) Color(0xFFFFC247) else Color(0xFFD98E04)

internal val TemaVisual.diarioOcreFondo: Color
    get() = if (esOscuro) Color(0xFF3A2D15) else Color(0xFFFFEFC4)

internal val TemaVisual.diarioCiruela: Color
    get() = if (esOscuro) Color(0xFFEA7EC2) else Color(0xFF963484)

internal val TemaVisual.diarioCiruelaFondo: Color
    get() = if (esOscuro) Color(0xFF341E30) else Color(0xFFF7DFF0)

internal val TemaVisual.diarioPetroleo: Color
    get() = if (esOscuro) Color(0xFF4ED3DF) else Color(0xFF0E7C86)

internal val TemaVisual.diarioPetroleoFondo: Color
    get() = if (esOscuro) Color(0xFF163135) else Color(0xFFD9F3F5)

internal val TemaVisual.diarioTerracota: Color
    get() = if (esOscuro) Color(0xFFFF8F52) else Color(0xFFDC5B24)

internal val TemaVisual.diarioTerracotaFondo: Color
    get() = if (esOscuro) Color(0xFF3C2418) else Color(0xFFFFE4D4)

internal val TemaVisual.diarioReglaSuave: Color
    get() = if (esOscuro) Color(0xFF3E352C) else Color(0xFFCBBBA2)

internal val TemaVisual.diarioTextoSobreTinta: Color
    get() = if (esOscuro) Color(0xFF171411) else Color.White

internal val TemaVisual.diarioTextoSobreOcre: Color
    get() = Color(0xFF171310)

internal fun TemaVisual.diarioParAcento(indice: Int): Pair<Color, Color> = when (indice % 6) {
    0 -> diarioTerracota to diarioTerracotaFondo
    1 -> diarioCiruela to diarioCiruelaFondo
    2 -> diarioCobalto to diarioCobaltoFondo
    3 -> diarioPetroleo to diarioPetroleoFondo
    4 -> diarioEsmeralda to diarioEsmeraldaFondo
    else -> diarioOcre to diarioOcreFondo
}

/**
 * Caché de texturas físicas de imprenta (grano de papel prensa + tramas Ben-Day).
 */
private object DiarioPatternCache {
    private val grainCache = HashMap<Boolean, ShaderBrush>(2)
    private val halftoneCache = object : LinkedHashMap<Long, ShaderBrush>(32, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Long, ShaderBrush>?): Boolean = size > 48
    }

    @Synchronized
    fun newsprintGrain(esOscuro: Boolean): ShaderBrush {
        return grainCache.getOrPut(esOscuro) {
            val size = 256
            val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = AndroidCanvas(bmp)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            val rng = Random(if (esOscuro) 4219 else 1731)

            // Micro-fibras cruzadas orgánicas de papel prensa (sin círculos grandes)
            paint.strokeWidth = 1.2f
            repeat(320) {
                val x = rng.nextInt(size).toFloat()
                val y = rng.nextInt(size).toFloat()
                val len = rng.nextInt(4, 14).toFloat()
                val dy = (rng.nextFloat() - 0.5f) * 6f
                val isDark = rng.nextBoolean()
                paint.color = if (esOscuro) {
                    if (isDark) android.graphics.Color.argb(rng.nextInt(14, 28), 0, 0, 0)
                    else android.graphics.Color.argb(rng.nextInt(9, 18), 220, 206, 188)
                } else {
                    if (isDark) android.graphics.Color.argb(rng.nextInt(12, 24), 76, 64, 48)
                    else android.graphics.Color.argb(rng.nextInt(14, 28), 255, 253, 248)
                }
                canvas.drawLine(x, y, x + len, y + dy, paint)
            }

            // Líneas sutiles de papel verjurado (laid paper)
            paint.strokeWidth = 0.8f
            for (y in 0 until size step 4) {
                paint.color = if (esOscuro) {
                    android.graphics.Color.argb(10, 255, 244, 226)
                } else {
                    android.graphics.Color.argb(11, 70, 58, 42)
                }
                canvas.drawLine(0f, y.toFloat(), size.toFloat(), y.toFloat(), paint)
            }

            // Motas notorias de pulpa de papel prensa reciclado
            repeat(2200) {
                val x = rng.nextInt(size).toFloat()
                val y = rng.nextInt(size).toFloat()
                val isDarkSpeck = rng.nextFloat() < 0.65f
                val alpha = if (esOscuro) {
                    if (isDarkSpeck) rng.nextInt(20, 48) else rng.nextInt(14, 34)
                } else {
                    if (isDarkSpeck) rng.nextInt(22, 54) else rng.nextInt(22, 46)
                }
                paint.color = if (isDarkSpeck) {
                    android.graphics.Color.argb(alpha, 38, 30, 20)
                } else {
                    android.graphics.Color.argb(alpha, 255, 252, 244)
                }
                val r = if (rng.nextFloat() < 0.78f) 1.0f else 1.6f
                canvas.drawCircle(x, y, r, paint)
            }

            // Fibras de celulosa cortas horizontales y diagonales
            paint.strokeWidth = 1.05f
            repeat(180) {
                val x = rng.nextInt(size).toFloat()
                val y = rng.nextInt(size).toFloat()
                val len = rng.nextInt(6, 18).toFloat()
                val alpha = if (esOscuro) rng.nextInt(14, 28) else rng.nextInt(18, 36)
                paint.color = if (esOscuro) {
                    android.graphics.Color.argb(alpha, 225, 210, 190)
                } else {
                    android.graphics.Color.argb(alpha, 62, 50, 36)
                }
                canvas.drawLine(x, y, x + len, y + (rng.nextFloat() - 0.5f) * 3.5f, paint)
            }

            val imageBitmap: ImageBitmap = bmp.asImageBitmap()
            ShaderBrush(ImageShader(imageBitmap, TileMode.Repeated, TileMode.Repeated))
        }
    }

    @Synchronized
    fun halftoneDots(color: Color, tilePx: Int = 10, radiusRatio: Float = 0.27f): ShaderBrush {
        val key = (color.toArgb().toLong() shl 16) or ((tilePx and 0xFF).toLong() shl 8) or ((radiusRatio * 100).toInt() and 0xFF).toLong()
        return halftoneCache.getOrPut(key) {
            val bmp = Bitmap.createBitmap(tilePx, tilePx, Bitmap.Config.ARGB_8888)
            val canvas = AndroidCanvas(bmp)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = color.toArgb()
            }
            val r = tilePx * radiusRatio
            val q1 = tilePx * 0.25f
            val q3 = tilePx * 0.75f
            // Patrón escalonado clásico de trama Ben-Day
            canvas.drawCircle(q1, q1, r, paint)
            canvas.drawCircle(q3, q3, r, paint)
            val imageBitmap: ImageBitmap = bmp.asImageBitmap()
            ShaderBrush(ImageShader(imageBitmap, TileMode.Repeated, TileMode.Repeated))
        }
    }
}

@Composable
internal fun rememberNewsprintGrainBrush(esOscuro: Boolean): ShaderBrush =
    remember(esOscuro) { DiarioPatternCache.newsprintGrain(esOscuro) }

@Composable
internal fun rememberHalftoneDotBrush(
    color: Color,
    tilePx: Int = 10,
    radiusRatio: Float = 0.27f,
): ShaderBrush = remember(color, tilePx, radiusRatio) {
    DiarioPatternCache.halftoneDots(color, tilePx, radiusRatio)
}

/**
 * Fondo físico de periódico impreso: papel prensa granulado + 3 columnas + pliegue central sutil.
 */
@Composable
internal fun Modifier.fondoPapelDiario(tema: TemaVisual): Modifier {
    val grainBrush = rememberNewsprintGrainBrush(tema.esOscuro)
    val colLine = tema.linea.copy(alpha = if (tema.esOscuro) 0.11f else 0.09f)
    val foldDark = Color.Black.copy(alpha = if (tema.esOscuro) 0.22f else 0.06f)
    val foldLight = Color.White.copy(alpha = if (tema.esOscuro) 0.04f else 0.35f)
    return this
        .background(tema.fondo)
        .drawBehind {
            drawRect(brush = grainBrush, size = size)
            val stroke = 0.9.dp.toPx()
            val col1 = size.width / 3f
            val col2 = (size.width * 2f) / 3f
            drawLine(colLine, Offset(col1, 0f), Offset(col1, size.height), strokeWidth = stroke)
            drawLine(colLine, Offset(col2, 0f), Offset(col2, size.height), strokeWidth = stroke)

            // Pliegue central sutil de periódico doblado
            val mid = size.width / 2f
            val foldW = 1.dp.toPx()
            drawLine(foldDark, Offset(mid - foldW * 0.5f, 0f), Offset(mid - foldW * 0.5f, size.height), strokeWidth = foldW)
            drawLine(foldLight, Offset(mid + foldW * 0.5f, 0f), Offset(mid + foldW * 0.5f, size.height), strokeWidth = foldW)
        }
}

/**
 * Recorte editorial de prensa con sombra de puntos Ben-Day desplazada y doble filete de tinta.
 */
@Composable
internal fun Modifier.recortePrensaDiario(
    tema: TemaVisual,
    radio: Dp = 6.dp,
    fondo: Color = tema.superficie,
    colorBorde: Color = tema.linea.copy(alpha = if (tema.esOscuro) 0.80f else 0.72f),
    colorTrama: Color = tema.linea.copy(alpha = if (tema.esOscuro) 0.50f else 0.28f),
    dobleFilete: Boolean = true,
    sombraOffset: Dp = 4.dp,
): Modifier {
    val halftoneBrush = rememberHalftoneDotBrush(colorTrama, tilePx = 9, radiusRatio = 0.28f)
    val shape = RoundedCornerShape(radio)
    val innerColor = colorBorde.copy(alpha = colorBorde.alpha * 0.28f)
    return this
        .padding(end = sombraOffset, bottom = sombraOffset)
        .drawBehind {
            val off = sombraOffset.toPx()
            val r = radio.toPx()
            drawRoundRect(
                brush = halftoneBrush,
                topLeft = Offset(off, off),
                size = size,
                cornerRadius = CornerRadius(r, r),
            )
        }
        .clip(shape)
        .background(fondo)
        .border(1.5.dp, colorBorde, shape)
        .drawBehind {
            if (dobleFilete) {
                val inset = 3.dp.toPx()
                val r = (radio - 2.dp).coerceAtLeast(1.dp).toPx()
                drawRoundRect(
                    color = innerColor,
                    topLeft = Offset(inset, inset),
                    size = Size((size.width - inset * 2f).coerceAtLeast(1f), (size.height - inset * 2f).coerceAtLeast(1f)),
                    cornerRadius = CornerRadius(r, r),
                    style = Stroke(width = 0.7.dp.toPx()),
                )
            }
        }
}

/**
 * Borde inferior dentado estilo recorte de periódico rasgado.
 */
internal fun Modifier.bordeRasgadoInferior(
    fondo: Color,
    borde: Color,
    toothWidth: Dp = 9.dp,
    toothHeight: Dp = 4.5.dp,
): Modifier = this.drawBehind {
    val tw = toothWidth.toPx()
    val th = toothHeight.toPx()
    val count = (size.width / tw).toInt().coerceAtLeast(6)
    val step = size.width / count
    val baseY = size.height - th
    val path = Path().apply {
        moveTo(0f, baseY)
        for (i in 0 until count) {
            val xMid = i * step + step / 2f
            val xEnd = (i + 1) * step
            lineTo(xMid, size.height)
            lineTo(xEnd, baseY)
        }
        lineTo(size.width, 0f)
        lineTo(0f, 0f)
        close()
    }
    drawPath(path, color = fondo)
    val edgePath = Path().apply {
        moveTo(0f, baseY)
        for (i in 0 until count) {
            val xMid = i * step + step / 2f
            val xEnd = (i + 1) * step
            lineTo(xMid, size.height)
            lineTo(xEnd, baseY)
        }
    }
    drawPath(edgePath, color = borde, style = Stroke(width = 1.2.dp.toPx()))
}

/**
 * Ranura punteada de aviso clasificado para métricas aún vacías.
 */
internal fun Modifier.ranuraPunteadaDiario(
    tema: TemaVisual,
    radio: Dp = 6.dp,
): Modifier {
    val shape = RoundedCornerShape(radio)
    val dashColor = tema.linea.copy(alpha = if (tema.esOscuro) 0.52f else 0.32f)
    return this
        .clip(shape)
        .background(tema.superficie.copy(alpha = if (tema.esOscuro) 0.52f else 0.66f))
        .drawBehind {
            val r = radio.toPx()
            drawRoundRect(
                color = dashColor,
                cornerRadius = CornerRadius(r, r),
                style = Stroke(
                    width = 1.1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 7f), 0f),
                ),
            )
        }
}

/**
 * Marcas sutiles de corte tipográfico de imprenta en las 4 esquinas.
 */
internal fun Modifier.marcasCortePrensa(color: Color): Modifier = this.drawBehind {
    val tick = 7.dp.toPx()
    val inset = 7.dp.toPx()
    val sw = 1.dp.toPx()
    drawLine(color, Offset(inset, inset), Offset(inset + tick, inset), sw)
    drawLine(color, Offset(inset, inset), Offset(inset, inset + tick), sw)
    drawLine(color, Offset(size.width - inset - tick, inset), Offset(size.width - inset, inset), sw)
    drawLine(color, Offset(size.width - inset, inset), Offset(size.width - inset, inset + tick), sw)
    drawLine(color, Offset(inset, size.height - inset), Offset(inset + tick, size.height - inset), sw)
    drawLine(color, Offset(inset, size.height - inset - tick), Offset(inset, size.height - inset), sw)
    drawLine(color, Offset(size.width - inset - tick, size.height - inset), Offset(size.width - inset, size.height - inset), sw)
    drawLine(color, Offset(size.width - inset, size.height - inset - tick), Offset(size.width - inset, size.height - inset), sw)
}

/**
 * Doble filete clásico de periódico (grueso sobre fino).
 */
@Composable
internal fun MastheadDobleReglaDiario(
    modifier: Modifier = Modifier,
    gruesoArriba: Boolean = true,
) {
    val tema = LocalTemaApp.current
    val tinta = tema.linea.copy(alpha = if (tema.esOscuro) 0.78f else 0.85f)
    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(if (gruesoArriba) 2.5.dp else 0.9.dp)
                .background(tinta),
        )
        Spacer(Modifier.height(2.5.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(if (gruesoArriba) 0.9.dp else 2.5.dp)
                .background(tinta),
        )
    }
}

/**
 * Barra CMYK de registro de prensa con dianas ⊕ en los extremos.
 */
@Composable
internal fun BarraPrensaRegistroDiario(modifier: Modifier = Modifier) {
    val tema = LocalTemaApp.current
    val segShape = RoundedCornerShape(1.5.dp)
    val ink = tema.linea.copy(alpha = if (tema.esOscuro) 0.65f else 0.55f)
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text("⊕", fontSize = 10.sp, color = ink, fontWeight = FontWeight.Bold)
            Box(Modifier.weight(1f).height(4.dp).clip(segShape).background(tema.diarioBermellon))
            Box(Modifier.weight(1f).height(4.dp).clip(segShape).background(tema.diarioOcre))
            Box(Modifier.weight(1f).height(4.dp).clip(segShape).background(tema.diarioEsmeralda))
            Box(Modifier.weight(1f).height(4.dp).clip(segShape).background(tema.diarioCobalto))
            Text("⊕", fontSize = 10.sp, color = ink, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(3.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.9.dp)
                .background(tema.linea.copy(alpha = if (tema.esOscuro) 0.58f else 0.45f)),
        )
    }
}

/**
 * Sello impreso editorial (6.dp) con placa Ben-Day desplazada detrás.
 */
@Composable
internal fun DiarioSelloPrensa(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    fillColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale = if (pressed) 0.90f else 1f
    val shape = RoundedCornerShape(6.dp)
    val halftoneBrush = rememberHalftoneDotBrush(tint.copy(alpha = 0.45f), tilePx = 7, radiusRatio = 0.30f)

    Box(
        modifier = modifier
            .size(40.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.35f
            }
            .padding(end = 2.5.dp, bottom = 2.5.dp)
            .drawBehind {
                val off = 2.5.dp.toPx()
                val r = 6.dp.toPx()
                drawRoundRect(
                    brush = halftoneBrush,
                    topLeft = Offset(off, off),
                    size = size,
                    cornerRadius = CornerRadius(r, r),
                )
            }
            .clip(shape)
            .background(fillColor)
            .border(1.4.dp, tint.copy(alpha = 0.72f), shape)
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
            tint = tint,
            modifier = Modifier.size(18.dp),
        )
    }
}

/**
 * Banda superior de color de periódico con textura sutil de trama Ben-Day en el borde.
 */
@Composable
internal fun DiarioBandaHalftone(
    etiqueta: String,
    colorBanda: Color,
    textoBanda: Color,
    modifier: Modifier = Modifier,
) {
    val mono = LocalMonoFont.current
    val dotOverlay = rememberHalftoneDotBrush(textoBanda.copy(alpha = 0.14f), tilePx = 8, radiusRatio = 0.24f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(colorBanda)
            .drawBehind {
                // Franja sutil Ben-Day en el tercio inferior de la banda
                val stripH = size.height * 0.35f
                drawRect(
                    brush = dotOverlay,
                    topLeft = Offset(0f, size.height - stripH),
                    size = Size(size.width, stripH),
                )
            }
            .padding(horizontal = 10.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = etiqueta.uppercase(),
            fontFamily = mono,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp,
            letterSpacing = 1.sp,
            color = textoBanda,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Cabecera de sección de suplemento de periódico: regla gruesa + pestaña sólida + tira Ben-Day de color.
 */
@Composable
internal fun DiarioEncabezadoSeccion(
    titulo: String,
    colorAcento: Color,
    colorTextoTab: Color,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val halftoneBrush = rememberHalftoneDotBrush(colorAcento.copy(alpha = 0.55f), tilePx = 8, radiusRatio = 0.28f)
    val ink = tema.linea.copy(alpha = if (tema.esOscuro) 0.72f else 0.75f)
    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(ink),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(3.dp))
                    .background(colorAcento)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Text(
                    text = titulo.uppercase(),
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    letterSpacing = 0.8.sp,
                    color = colorTextoTab,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(10.dp),
            ) {
                drawRect(brush = halftoneBrush, size = size)
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.9.dp)
                .background(tema.diarioReglaSuave),
        )
    }
}

/**
 * Cabecera reutilizable de periódico para todas las pantallas secundarias de Diario.
 */
@Composable
internal fun DiarioTopMasthead(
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
            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leading != null) {
                leading()
                Spacer(modifier = Modifier.width(10.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Black,
                    fontSize = 28.sp,
                    letterSpacing = (-0.6).sp,
                    color = tema.texto,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitulo.isNullOrBlank()) {
                    Text(
                        text = subtitulo,
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = tema.textoSecundario,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (trailing != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    content = trailing,
                )
            }
        }
        BarraPrensaRegistroDiario()
    }
}

/**
 * Tirador editorial para hojas modales de Diario.
 */
@Composable
internal fun DiarioDragHandle(modifier: Modifier = Modifier) {
    val tema = LocalTemaApp.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 4.dp, start = 20.dp, end = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(width = 44.dp, height = 4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(tema.linea.copy(alpha = if (tema.esOscuro) 0.72f else 0.45f)),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.9.dp)
                .background(tema.diarioReglaSuave),
        )
    }
}

/**
 * Sello impreso compacto (4.dp) para etiquetas e insignias de estado.
 */
@Composable
internal fun DiarioEtiquetaImpresa(
    texto: String,
    colorFondo: Color,
    colorTexto: Color,
    modifier: Modifier = Modifier,
) {
    val mono = LocalMonoFont.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(colorFondo)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(
            text = texto.uppercase(),
            fontFamily = mono,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 10.sp,
            letterSpacing = 0.7.sp,
            color = colorTexto,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

internal fun colorearScrambleDiario(
    scramble: String,
    tema: TemaVisual,
): AnnotatedString = buildAnnotatedString {
    val tokens = scramble.split(" ")
    tokens.forEachIndexed { idx, token ->
        if (idx > 0) append(" ")
        val upper = token.uppercase()
        val color = when {
            upper.startsWith("R") || upper.startsWith("L") -> tema.diarioCobalto
            upper.startsWith("U") || upper.startsWith("D") -> tema.diarioBermellon
            upper.startsWith("F") || upper.startsWith("B") -> tema.diarioEsmeralda
            else -> tema.diarioOcre
        }
        withStyle(SpanStyle(color = color)) {
            append(token)
        }
    }
}
