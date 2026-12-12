package org.example.project.ui.horizonte

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import org.example.project.R
import org.example.project.theme.TemaVisual

@Composable
fun Modifier.fondoHorizonte(tema: TemaVisual, intentoActivo: Boolean = false): Modifier {
    if (!tema.esHorizonte) return background(tema.fondo)
    val textura = ImageBitmap.imageResource(R.drawable.horizonte_textura_pincel)
    val colores = if (tema.esOscuro) {
        listOf(Color(0xFF0B112E), Color(0xFF10153B), Color(0xFF18133B), Color(0xFF1F113B), Color(0xFF241242))
    } else {
        listOf(Color(0xFFF0B9A7), Color(0xFFF5D2B5), Color(0xFFE3C6CB), Color(0xFFCFBCE0), Color(0xFFC6B0DC))
    }
    return drawWithCache {
        val gradiente = Brush.verticalGradient(
            0f to colores[0], 0.26f to colores[1], 0.5f to colores[2], 0.72f to colores[3], 1f to colores[4],
        )
        val lado = 256.dp.roundToPx().coerceAtLeast(1)
        val alpha = if (intentoActivo) {
            if (tema.esOscuro) .34f else .28f
        } else if (tema.esOscuro) .86f else .72f
        val tamano = IntSize(lado, lado)
        onDrawBehind {
            drawRect(brush = gradiente)
            for (y in 0 until size.height.toInt() step lado) {
                for (x in 0 until size.width.toInt() step lado) {
                    val posicion = IntOffset(x, y)
                    drawImage(textura, dstOffset = posicion, dstSize = tamano,
                        alpha = alpha, blendMode = BlendMode.Overlay, filterQuality = FilterQuality.Medium)
                    drawImage(textura, dstOffset = posicion, dstSize = tamano,
                        alpha = alpha * .72f, blendMode = BlendMode.Softlight, filterQuality = FilterQuality.Medium)
                }
            }
        }
    }
}
