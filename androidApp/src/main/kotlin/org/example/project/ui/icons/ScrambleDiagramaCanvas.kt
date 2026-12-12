package org.example.project.ui.icons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.R
import org.example.project.platform.textoApp
import org.example.project.domain.FtoState
import org.example.project.domain.MegaminxState
import org.example.project.domain.NxNCubeState
import org.example.project.domain.PyraminxState
import org.example.project.domain.SkewbState
import org.example.project.domain.Square1State
import org.example.project.theme.LocalTemaApp
import org.example.project.theme.TemaApp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

// Paleta WCA de stickers limpia y moderna
private val WcaCubeColors = arrayOf(
    Color(0xFFFAFAFA), // 0: Blanco (U)
    Color(0xFFE53935), // 1: Rojo (R)
    Color(0xFF22C55E), // 2: Verde (F)
    Color(0xFFFACC15), // 3: Amarillo (D)
    Color(0xFFFB923C), // 4: Naranja (L)
    Color(0xFF2563EB), // 5: Azul (B)
)

private val WcaMegaminxColors = arrayOf(
    Color(0xFFFAFAFA), // 0: Blanco
    Color(0xFF22C55E), // 1: Verde
    Color(0xFFE53935), // 2: Rojo
    Color(0xFF2563EB), // 3: Azul
    Color(0xFFFACC15), // 4: Amarillo
    Color(0xFFA855F7), // 5: Morado
    Color(0xFF94A3B8), // 6: Gris
    Color(0xFFF472B6), // 7: Rosa
    Color(0xFFFB923C), // 8: Naranja
    Color(0xFF38BDF8), // 9: Celeste
    Color(0xFF84CC16), // 10: Lima
    Color(0xFFFEF08A), // 11: Crema
)

/**
 * Dibuja el estado del puzzle en Canvas cuando se puede interpretar la mezcla completa.
 */
@Composable
fun ScrambleDiagramaCanvas(
    scramble: String,
    categoria: String,
    modifier: Modifier = Modifier,
) {
    val tema = LocalTemaApp.current
    val bordeSticker = if (tema.esOscuro) Color(0xFF0E0E11) else Color(0xFF1F242D)

    val estado = remember(scramble, categoria) { estadoDiagrama(scramble, categoria) }
    val puzzleVisor = when (categoria) {
        "Pyraminx" -> "pyraminx"
        "Square 1" -> "square1"
        else -> null
    }
    if (estado != null && puzzleVisor != null && !LocalInspectionMode.current) {
        VisorScramble(puzzleVisor, scramble, modifier) { espacio ->
            Canvas(modifier = espacio) { drawEstadoDiagrama(estado, bordeSticker) }
        }
    } else if (estado == null) {
        Box(modifier = modifier.padding(8.dp), contentAlignment = Alignment.Center) {
            Text(
                textoApp(R.string.practica_diagrama_no_disponible, "No se pudo dibujar esta mezcla."),
                color = tema.textoSecundario,
            )
        }
    } else {
        Canvas(modifier = modifier) {
            drawEstadoDiagrama(estado, bordeSticker)
        }
    }
}

internal fun estadoDiagrama(scramble: String, categoria: String): Any? =
    when (categoria) {
        "2x2" -> NxNCubeState(2).takeIf { it.applyScramble(scramble) }
        "3x3", "3x3 OH", "3x3 BLD" -> NxNCubeState(3).takeIf { it.applyScramble(scramble) }
        "4x4", "4x4 BLD" -> NxNCubeState(4).takeIf { it.applyScramble(scramble) }
        "5x5", "5x5 BLD" -> NxNCubeState(5).takeIf { it.applyScramble(scramble) }
        "6x6" -> NxNCubeState(6).takeIf { it.applyScramble(scramble) }
        "7x7" -> NxNCubeState(7).takeIf { it.applyScramble(scramble) }
        "Pyraminx" -> PyraminxState().takeIf { it.applyScramble(scramble) }
        "Skewb" -> SkewbState().takeIf { it.applyScramble(scramble) }
        "Square 1" -> Square1State().takeIf { it.applyScramble(scramble) }
        "Megaminx" -> MegaminxState().takeIf { it.applyScramble(scramble) }
        "FTO" -> FtoState().takeIf { it.applyScramble(scramble) }
        else -> null
    }

internal fun DrawScope.drawEstadoDiagrama(estado: Any, bordeSticker: Color) {
    when (estado) {
        is NxNCubeState -> drawNxNNet(estado, bordeSticker)
        is PyraminxState -> drawPyraminxNet(estado, bordeSticker)
        is SkewbState -> drawSkewbNet(estado, bordeSticker)
        is Square1State -> drawSquare1Net(estado, bordeSticker)
        is MegaminxState -> drawMegaminxNet(estado, bordeSticker)
        is FtoState -> drawFtoNet(estado, bordeSticker)
    }
}

internal fun DrawScope.drawScrambleDiagrama(scramble: String, categoria: String, bordeSticker: Color): Boolean {
    val estado = estadoDiagrama(scramble, categoria) ?: return false
    drawEstadoDiagrama(estado, bordeSticker)
    return true
}

private val FtoColors = arrayOf(
    Color(0xFFFAFAFA), Color(0xFF22C55E), Color(0xFF94A3B8), Color(0xFFFB923C),
    Color(0xFFFACC15), Color(0xFF2563EB), Color(0xFFE53935), Color(0xFFA855F7),
)

private fun DrawScope.drawFtoNet(fto: FtoState, borderColor: Color) {
    // The eight faces use the same unfolded orientation as the iOS FTO viewer.
    val vertices = listOf(
        Triple(Offset(608f, 568f), Offset(1088f, 88f), Offset(128f, 88f)),
        Triple(Offset(608f, 648f), Offset(128f, 1128f), Offset(1088f, 1128f)),
        Triple(Offset(1720f, 608f), Offset(1240f, 128f), Offset(1240f, 1088f)),
        Triple(Offset(1800f, 608f), Offset(2280f, 1088f), Offset(2280f, 128f)),
        Triple(Offset(1760f, 648f), Offset(1280f, 1128f), Offset(2240f, 1128f)),
        Triple(Offset(1760f, 568f), Offset(2240f, 88f), Offset(1280f, 88f)),
        Triple(Offset(648f, 608f), Offset(1128f, 1088f), Offset(1128f, 128f)),
        Triple(Offset(568f, 608f), Offset(88f, 128f), Offset(88f, 1088f)),
    )
    val scale = min(size.width / 2368f, size.height / 1216f)
    val origin = Offset((size.width - 2368f * scale) / 2f, (size.height - 1216f * scale) / 2f)

    vertices.forEachIndexed { face, (tip, left, right) ->
        fun point(row: Int, column: Int): Offset {
            val local = tip + (left - tip) * ((row - column) / 3f) + (right - tip) * (column / 3f)
            return origin + local * scale
        }
        for (row in 0..2) {
            for (column in 0..row) {
                val up = Path().apply {
                    moveTo(point(row, column).x, point(row, column).y)
                    lineTo(point(row + 1, column).x, point(row + 1, column).y)
                    lineTo(point(row + 1, column + 1).x, point(row + 1, column + 1).y)
                    close()
                }
                val index = face * 9 + row * row + column * 2
                drawPath(up, FtoColors[fto.stickers[index]])
                drawPath(up, borderColor, style = Stroke(width = 8f * scale))
                if (column < row) {
                    val down = Path().apply {
                        moveTo(point(row, column).x, point(row, column).y)
                        lineTo(point(row, column + 1).x, point(row, column + 1).y)
                        lineTo(point(row + 1, column + 1).x, point(row + 1, column + 1).y)
                        close()
                    }
                    drawPath(down, FtoColors[fto.stickers[index + 1]])
                    drawPath(down, borderColor, style = Stroke(width = 8f * scale))
                }
            }
        }
    }
}

private fun DrawScope.drawNxNNet(cube: NxNCubeState, borderColor: Color) {
    val n = cube.n
    val faceGap = 6f
    val maxFaceW = (size.width - faceGap * 3f) / 4f
    val maxFaceH = (size.height - faceGap * 2f) / 3f
    val faceSize = min(maxFaceW, maxFaceH).coerceAtLeast(12f)

    val totalW = faceSize * 4f + faceGap * 3f
    val totalH = faceSize * 3f + faceGap * 2f
    val originX = (size.width - totalW) / 2f
    val originY = (size.height - totalH) / 2f

    // Layout: [ , U, , ], [L, F, R, B], [ , D, , ]
    val positions = listOf(
        Triple(0, 1, 0), // U
        Triple(4, 0, 1), // L
        Triple(2, 1, 1), // F
        Triple(1, 2, 1), // R
        Triple(5, 3, 1), // B
        Triple(3, 1, 2), // D
    )

    val stickerGap = (faceSize / n * 0.10f).coerceIn(0.8f, 3.2f)
    val cellSize = (faceSize - stickerGap * (n - 1)) / n
    val radius = (cellSize * 0.16f).coerceIn(1f, 5f)
    val strokeWidth = if (n >= 6) 0.7f else 1.1f

    for ((faceIdx, gx, gy) in positions) {
        val fx = originX + gx * (faceSize + faceGap)
        val fy = originY + gy * (faceSize + faceGap)

        for (r in 0 until n) {
            for (c in 0 until n) {
                val sx = fx + c * (cellSize + stickerGap)
                val sy = fy + r * (cellSize + stickerGap)
                val color = WcaCubeColors[cube.sticker(faceIdx, r, c) % WcaCubeColors.size]
                drawRoundRect(
                    color = color,
                    topLeft = Offset(sx, sy),
                    size = Size(cellSize, cellSize),
                    cornerRadius = CornerRadius(radius, radius),
                )
                drawRoundRect(
                    color = borderColor.copy(alpha = 0.45f),
                    topLeft = Offset(sx, sy),
                    size = Size(cellSize, cellSize),
                    cornerRadius = CornerRadius(radius, radius),
                    style = Stroke(width = strokeWidth),
                )
            }
        }
    }
}

private fun DrawScope.drawSkewbNet(skewb: SkewbState, borderColor: Color) {
    val faceGap = 6f
    val maxFaceW = (size.width - faceGap * 3f) / 4f
    val maxFaceH = (size.height - faceGap * 2f) / 3f
    val faceSize = min(maxFaceW, maxFaceH).coerceAtLeast(16f)

    val totalW = faceSize * 4f + faceGap * 3f
    val totalH = faceSize * 3f + faceGap * 2f
    val originX = (size.width - totalW) / 2f
    val originY = (size.height - totalH) / 2f

    val positions = listOf(
        Triple(0, 1, 0), // U
        Triple(4, 0, 1), // L
        Triple(2, 1, 1), // F
        Triple(1, 2, 1), // R
        Triple(5, 3, 1), // B
        Triple(3, 1, 2), // D
    )

    for ((faceIdx, gx, gy) in positions) {
        val x0 = originX + gx * (faceSize + faceGap)
        val y0 = originY + gy * (faceSize + faceGap)
        val x1 = x0 + faceSize
        val y1 = y0 + faceSize
        val mx = x0 + faceSize / 2f
        val my = y0 + faceSize / 2f
        val f = skewb.faces[faceIdx]

        // 4 corner triangles + 1 center diamond
        val polys = listOf(
            f[0] to listOf(Offset(mx, y0), Offset(x1, my), Offset(mx, y1), Offset(x0, my)),
            f[1] to listOf(Offset(x0, y0), Offset(mx, y0), Offset(x0, my)),
            f[2] to listOf(Offset(mx, y0), Offset(x1, y0), Offset(x1, my)),
            f[3] to listOf(Offset(x1, my), Offset(x1, y1), Offset(mx, y1)),
            f[4] to listOf(Offset(x0, my), Offset(mx, y1), Offset(x0, y1)),
        )

        for ((colorIdx, pts) in polys) {
            val path = Path().apply {
                moveTo(pts[0].x, pts[0].y)
                for (i in 1 until pts.size) lineTo(pts[i].x, pts[i].y)
                close()
            }
            drawPath(path, color = WcaCubeColors[colorIdx % WcaCubeColors.size])
            drawPath(path, color = borderColor.copy(alpha = 0.65f), style = Stroke(width = 1.2f))
        }
    }
}

private fun DrawScope.drawPyraminxNet(pyra: PyraminxState, borderColor: Color) {
    // 4 equilateral triangles unfolded: F in center (pointing up), L on left (down), R on right (down), D below (down)
    val hRatio = sqrt(3f) / 2f
    val triSide = min(size.width / 2.25f, size.height / (2f * hRatio + 0.15f))
    val triH = triSide * hRatio
    val cx = size.width / 2f
    val topY = (size.height - triH * 2f) / 2f

    // F: pointing UP at center top
    drawPyraFace(
        stickers = pyra.faces[0],
        a = Offset(cx, topY),
        b = Offset(cx - triSide / 2f, topY + triH),
        c = Offset(cx + triSide / 2f, topY + triH),
        borderColor = borderColor,
    )
    // L: pointing DOWN to the left of F
    drawPyraFace(
        stickers = pyra.faces[1],
        a = Offset(cx - triSide / 2f, topY + triH),
        b = Offset(cx - triSide, topY),
        c = Offset(cx, topY),
        borderColor = borderColor,
    )
    // R: pointing DOWN to the right of F
    drawPyraFace(
        stickers = pyra.faces[2],
        a = Offset(cx + triSide / 2f, topY + triH),
        b = Offset(cx, topY),
        c = Offset(cx + triSide, topY),
        borderColor = borderColor,
    )
    // D: pointing DOWN directly below F
    drawPyraFace(
        stickers = pyra.faces[3],
        a = Offset(cx, topY + 2f * triH),
        b = Offset(cx + triSide / 2f, topY + triH),
        c = Offset(cx - triSide / 2f, topY + triH),
        borderColor = borderColor,
    )
}

private fun DrawScope.drawPyraFace(
    stickers: IntArray,
    a: Offset,
    b: Offset,
    c: Offset,
    borderColor: Color,
) {
    fun interp(u: Float, v: Float): Offset {
        val w = 1f - u - v
        return Offset(
            w * a.x + u * b.x + v * c.x,
            w * a.y + u * b.y + v * c.y,
        )
    }

    // 9 sub-triangles indexed 0..8
    val subTris = listOf(
        // row 0: 1 upright
        Triple(interp(0f, 0f), interp(1f / 3f, 0f), interp(0f, 1f / 3f)),
        // row 1: 3 triangles
        Triple(interp(1f / 3f, 0f), interp(2f / 3f, 0f), interp(1f / 3f, 1f / 3f)),
        Triple(interp(1f / 3f, 0f), interp(1f / 3f, 1f / 3f), interp(0f, 1f / 3f)),
        Triple(interp(0f, 1f / 3f), interp(1f / 3f, 1f / 3f), interp(0f, 2f / 3f)),
        // row 2: 5 triangles
        Triple(interp(2f / 3f, 0f), interp(1f, 0f), interp(2f / 3f, 1f / 3f)),
        Triple(interp(2f / 3f, 0f), interp(2f / 3f, 1f / 3f), interp(1f / 3f, 1f / 3f)),
        Triple(interp(1f / 3f, 1f / 3f), interp(2f / 3f, 1f / 3f), interp(1f / 3f, 2f / 3f)),
        Triple(interp(1f / 3f, 1f / 3f), interp(1f / 3f, 2f / 3f), interp(0f, 2f / 3f)),
        Triple(interp(0f, 2f / 3f), interp(1f / 3f, 2f / 3f), interp(0f, 1f)),
    )

    subTris.forEachIndexed { idx, (p1, p2, p3) ->
        val path = Path().apply {
            moveTo(p1.x, p1.y); lineTo(p2.x, p2.y); lineTo(p3.x, p3.y); close()
        }
        drawPath(path, color = WcaCubeColors[stickers[idx] % WcaCubeColors.size])
        drawPath(path, color = borderColor.copy(alpha = 0.65f), style = Stroke(width = 1.2f))
    }
}

private fun DrawScope.drawSquare1Net(sq1: Square1State, borderColor: Color) {
    val radius = min(size.width / 4.8f, size.height / 2.5f)
    val cy = size.height / 2f
    val leftCx = size.width / 2f - radius * 1.25f
    val rightCx = size.width / 2f + radius * 1.25f

    drawSquare1Layer(sq1.top, Offset(leftCx, cy), radius, sq1, borderColor)
    drawSquare1Layer(sq1.bottom, Offset(rightCx, cy), radius, sq1, borderColor)
}

private fun DrawScope.drawSquare1Layer(
    layer: IntArray,
    center: Offset,
    radius: Float,
    sq1: Square1State,
    borderColor: Color,
) {
    val sideColors = arrayOf(
        Color(0xFF22C55E), Color(0xFFE53935), Color(0xFF2563EB), Color(0xFFFB923C),
    )

    val inicio = if (layer.first() == layer.last()) 1 else 0
    var i = inicio
    while (i < inicio + layer.size) {
        val piece = layer[i % layer.size]
        val span = if (layer[(i + 1) % layer.size] == piece) 2 else 1
        val startDeg = -75f + i * 30f
        val endDeg = startDeg + span * 30f

        val topColor = if (sq1.isTopPiece(piece)) WcaCubeColors[0] else WcaCubeColors[3]
        val outerR = if (span == 2) radius * 1.12f else radius * 0.94f
        val innerR = radius * 0.78f

        fun polar(deg: Float, r: Float): Offset {
            val rad = deg * PI / 180.0
            return Offset(center.x + (r * cos(rad)).toFloat(), center.y + (r * sin(rad)).toFloat())
        }

        val pStart = polar(startDeg, innerR)
        val pEnd = polar(endDeg, innerR)
        val pMid = if (span == 2) polar((startDeg + endDeg) / 2f, outerR) else null

        val facePath = Path().apply {
            moveTo(center.x, center.y)
            lineTo(pStart.x, pStart.y)
            if (pMid != null) lineTo(pMid.x, pMid.y)
            lineTo(pEnd.x, pEnd.y)
            close()
        }
        drawPath(facePath, color = topColor)
        drawPath(facePath, color = borderColor.copy(alpha = 0.7f), style = Stroke(width = 1.2f))

        // Colored outer rim band representing the side sticker
        val rimOuter = outerR * 1.12f
        val rStart = polar(startDeg, innerR * 1.12f)
        val rEnd = polar(endDeg, innerR * 1.12f)
        val rMid = if (span == 2) polar((startDeg + endDeg) / 2f, rimOuter) else null

        val rimPath = Path().apply {
            moveTo(pStart.x, pStart.y)
            lineTo(rStart.x, rStart.y)
            if (rMid != null) lineTo(rMid.x, rMid.y)
            lineTo(rEnd.x, rEnd.y)
            lineTo(pEnd.x, pEnd.y)
            if (pMid != null) lineTo(pMid.x, pMid.y)
            close()
        }
        drawPath(rimPath, color = sideColors[piece % sideColors.size])
        drawPath(rimPath, color = borderColor.copy(alpha = 0.65f), style = Stroke(width = 1f))

        i += span
    }
}

private fun DrawScope.drawMegaminxNet(mega: MegaminxState, borderColor: Color) {
    // Two 6-pentagon flowers side-by-side: U(0)+ring(1..5) on left, D(11)+ring(6..10) on right
    val r = min(size.width / 7.8f, size.height / 4.4f)
    val dist = r * 1.72f
    val cy = size.height / 2f
    val leftCx = size.width / 2f - r * 1.95f
    val rightCx = size.width / 2f + r * 1.95f

    // Left flower: center = 0, ring = 1..5
    drawPentagonFace(mega.faces[0], Offset(leftCx, cy), r, -PI / 2.0, borderColor)
    for (k in 0 until 5) {
        val angle = -PI / 2.0 + k * (2.0 * PI / 5.0) + PI / 5.0
        val cx = leftCx + (dist * cos(angle)).toFloat()
        val cy2 = cy + (dist * sin(angle)).toFloat()
        drawPentagonFace(mega.faces[1 + k], Offset(cx, cy2), r * 0.92f, angle + PI, borderColor)
    }

    // Right flower: center = 11, ring = 6..10
    drawPentagonFace(mega.faces[11], Offset(rightCx, cy), r, PI / 2.0, borderColor)
    for (k in 0 until 5) {
        val angle = PI / 2.0 + k * (2.0 * PI / 5.0) + PI / 5.0
        val cx = rightCx + (dist * cos(angle)).toFloat()
        val cy2 = cy + (dist * sin(angle)).toFloat()
        drawPentagonFace(mega.faces[6 + k], Offset(cx, cy2), r * 0.92f, angle + PI, borderColor)
    }
}

private fun DrawScope.drawPentagonFace(
    stickers: IntArray,
    center: Offset,
    radius: Float,
    startAngle: Double,
    borderColor: Color,
) {
    val step = 2.0 * PI / 5.0
    val outer = List(5) { i ->
        val a = startAngle + i * step
        Offset(center.x + (radius * cos(a)).toFloat(), center.y + (radius * sin(a)).toFloat())
    }
    val inner = List(5) { i ->
        val a = startAngle + i * step
        Offset(center.x + (radius * 0.45f * cos(a)).toFloat(), center.y + (radius * 0.45f * sin(a)).toFloat())
    }

    // Center pentagon (sticker 0)
    val centerPath = Path().apply {
        moveTo(inner[0].x, inner[0].y)
        for (i in 1 until 5) lineTo(inner[i].x, inner[i].y)
        close()
    }
    drawPath(centerPath, color = WcaMegaminxColors[stickers[0] % WcaMegaminxColors.size])
    drawPath(centerPath, color = borderColor.copy(alpha = 0.6f), style = Stroke(width = 0.9f))

    // 5 corner + 5 edge trapezoids around the center
    for (i in 0 until 5) {
        val next = (i + 1) % 5
        val midOuter = Offset((outer[i].x + outer[next].x) / 2f, (outer[i].y + outer[next].y) / 2f)
        val prev = (i + 4) % 5
        val prevMidOuter = Offset((outer[prev].x + outer[i].x) / 2f, (outer[prev].y + outer[i].y) / 2f)

        // Corner kite (sticker 1 + i)
        val cornerPath = Path().apply {
            moveTo(inner[i].x, inner[i].y)
            lineTo(prevMidOuter.x, prevMidOuter.y)
            lineTo(outer[i].x, outer[i].y)
            lineTo(midOuter.x, midOuter.y)
            close()
        }
        drawPath(cornerPath, color = WcaMegaminxColors[stickers[1 + i] % WcaMegaminxColors.size])
        drawPath(cornerPath, color = borderColor.copy(alpha = 0.6f), style = Stroke(width = 0.8f))

        // Edge triangle/quad (sticker 6 + i)
        val edgePath = Path().apply {
            moveTo(inner[i].x, inner[i].y)
            lineTo(midOuter.x, midOuter.y)
            lineTo(inner[next].x, inner[next].y)
            close()
        }
        drawPath(edgePath, color = WcaMegaminxColors[stickers[6 + i] % WcaMegaminxColors.size])
        drawPath(edgePath, color = borderColor.copy(alpha = 0.6f), style = Stroke(width = 0.8f))
    }
}

@Preview(showBackground = true)
@Composable
private fun ScrambleDiagramaPreview() {
    Column(
        modifier = Modifier.background(TemaApp.AZUL_NOCHE.fondo).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                ScrambleDiagramaCanvas(
                    scramble = "R U2 F' D L2 B R' U D2 F",
                    categoria = "3x3",
                    modifier = Modifier.width(150.dp).height(110.dp),
                )
                Text("3×3", color = TemaApp.AZUL_NOCHE.texto, fontSize = 11.sp)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                ScrambleDiagramaCanvas(
                    scramble = "U L' R B' U' R L b u'",
                    categoria = "Pyraminx",
                    modifier = Modifier.width(150.dp).height(110.dp),
                )
                Text("Pyraminx", color = TemaApp.AZUL_NOCHE.texto, fontSize = 11.sp)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                ScrambleDiagramaCanvas(
                    scramble = "(1,0) / (3,-3) / (-1,2) / (0,-3) /",
                    categoria = "Square 1",
                    modifier = Modifier.width(150.dp).height(110.dp),
                )
                Text("Square-1", color = TemaApp.AZUL_NOCHE.texto, fontSize = 11.sp)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                ScrambleDiagramaCanvas(
                    scramble = "R++ D-- R++ D++ U R-- D++ U'",
                    categoria = "Megaminx",
                    modifier = Modifier.width(150.dp).height(110.dp),
                )
                Text("Megaminx", color = TemaApp.AZUL_NOCHE.texto, fontSize = 11.sp)
            }
        }
    }
}
