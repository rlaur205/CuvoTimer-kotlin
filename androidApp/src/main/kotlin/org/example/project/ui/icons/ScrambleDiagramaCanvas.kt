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
import org.example.project.domain.ScrambleGenerator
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
    Color(0xFF2CD35B), // 2: Verde (F)
    Color(0xFFFFF20A), // 3: Amarillo (D)
    Color(0xFFFF9D24), // 4: Naranja (L)
    Color(0xFF288DC9), // 5: Azul (B)
)

private val WcaMegaminxColors = arrayOf(
    Color(0xFFFAFAFA), Color(0xFFFF66CC), Color(0xFF8800DD), Color(0xFF888888),
    Color(0xFF008800), Color(0xFFF4F400), Color(0xFFE8D0A0), Color(0xFF99EF00),
    Color(0xFFFF2626), Color(0xFF3399FF), Color(0xFF253BF2), Color(0xFFFF8000),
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
    if (estado == null) {
        Box(modifier = modifier.padding(8.dp), contentAlignment = Alignment.Center) {
            Text(
                textoApp(R.string.practica_diagrama_no_disponible, "No se pudo dibujar esta mezcla."),
                color = tema.textoSecundario,
            )
        }
    } else {
        Canvas(modifier = modifier) { drawEstadoDiagrama(estado, bordeSticker) }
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
        "Megaminx" -> ScrambleGenerator.estadoMegaminx(scramble)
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
    val faceSize = min(maxFaceW, maxFaceH)
    if (faceSize < 12f) return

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
    val faceSize = min(maxFaceW, maxFaceH)
    if (faceSize <= 0f) return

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
    val centro = (a + b + c) / 3f
    fun interp(u: Float, v: Float): Offset {
        val punto = a * (1f - u - v) + b * u + c * v
        return centro + (punto - centro) * 0.93f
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

private const val ProporcionEsquinaSquare1 = 1.366f

private fun DrawScope.drawSquare1Net(sq1: Square1State, borderColor: Color) {
    val radio = min(size.width / 6.15f, size.height / 3.45f)
    val y = size.height / 2f - 0.18f * radio
    val contorno = borderColor.copy(alpha = 0.7f)
    drawSquare1Layer(sq1.top, Offset(size.width / 2f - 1.47f * radio, y), radio, 105.0, contorno)
    drawSquare1Layer(sq1.bottom, Offset(size.width / 2f + 1.47f * radio, y), radio, -105.0, contorno)

    val ancho = radio * 0.28f
    val x = (size.width - 12f * ancho) / 2f
    val yEcuador = size.height / 2f + radio * 1.40f
    sq1.coloresEcuador().forEachIndexed { tramo, colores ->
        colores.forEachIndexed { i, color ->
            val inicio = Offset(x + (6 * tramo + i) * ancho, yEcuador)
            val sector = Size(ancho, ancho * 0.62f)
            drawRect(WcaCubeColors[color], inicio, sector)
            drawRect(contorno, inicio, sector, style = Stroke(width = 1f))
        }
    }
}

private fun DrawScope.drawSquare1Layer(
    sectores: IntArray,
    centro: Offset,
    radio: Float,
    origen: Double,
    borde: Color,
) {
    fun punto(grados: Double, distancia: Float) = puntoPolar(centro, grados * PI / 180.0, distancia)

    val inicio = if (Square1State.mismaPieza(sectores.last(), sectores.first())) 1 else 0
    var i = inicio
    while (i < inicio + sectores.size) {
        val sector = sectores[i % sectores.size]
        val siguiente = sectores[(i + 1) % sectores.size]
        val esquina = Square1State.mismaPieza(sector, siguiente)
        val primero = origen + 30 * i
        val medio = primero + 30
        val ultimo = primero + if (esquina) 60 else 30
        val a = punto(primero, radio)
        val b = punto(ultimo, radio)
        val exterior = radio * 1.10f
        val c = punto(primero, exterior)
        val d = punto(ultimo, exterior)
        fun lateral(id: Int, vertices: List<Offset>) =
            pintarPegatina(WcaCubeColors[Square1State.lateral(id)], borde, 1.1f, vertices)

        val tapa = WcaCubeColors[Square1State.tapa(sector)]
        if (esquina) {
            val punta = punto(medio, radio * ProporcionEsquinaSquare1)
            val extremo = punto(medio, exterior * ProporcionEsquinaSquare1)
            pintarPegatina(tapa, borde, 1.3f, listOf(centro, a, punta, b))
            lateral(sector, listOf(a, c, extremo, punta))
            lateral(siguiente, listOf(punta, extremo, d, b))
        } else {
            pintarPegatina(tapa, borde, 1.3f, listOf(centro, a, b))
            lateral(sector, listOf(a, c, d, b))
        }
        i += if (esquina) 2 else 1
    }
}

private data class CaraMegaminx(val centro: Int, val lados: IntArray, val esquinas: IntArray)

// Índices locales del modelo del generador en sentido horario. El primer lado de
// una cara exterior toca la cara central de su grupo.
private val carasMegaminx = listOf(
    CaraMegaminx(0, intArrayOf(4, 1, 6, 10, 8), intArrayOf(5, 2, 3, 7, 9)),
    CaraMegaminx(0, intArrayOf(1, 4, 8, 10, 6), intArrayOf(3, 2, 5, 9, 7)),
    CaraMegaminx(3, intArrayOf(0, 4, 8, 10, 6), intArrayOf(2, 1, 5, 9, 7)),
    CaraMegaminx(3, intArrayOf(6, 10, 8, 4, 0), intArrayOf(2, 7, 9, 5, 1)),
    CaraMegaminx(5, intArrayOf(1, 9, 6, 10, 3), intArrayOf(0, 2, 7, 8, 4)),
    CaraMegaminx(5, intArrayOf(1, 3, 10, 6, 9), intArrayOf(2, 0, 4, 8, 7)),
    CaraMegaminx(8, intArrayOf(3, 10, 5, 9, 1), intArrayOf(0, 4, 7, 6, 2)),
    CaraMegaminx(8, intArrayOf(3, 1, 9, 5, 10), intArrayOf(4, 0, 2, 6, 7)),
    CaraMegaminx(9, intArrayOf(1, 10, 4, 8, 7), intArrayOf(0, 2, 5, 3, 6)),
    CaraMegaminx(9, intArrayOf(4, 10, 1, 7, 8), intArrayOf(3, 5, 2, 0, 6)),
    CaraMegaminx(10, intArrayOf(2, 7, 8, 5, 9), intArrayOf(1, 0, 6, 3, 4)),
    CaraMegaminx(10, intArrayOf(5, 8, 7, 2, 9), intArrayOf(4, 3, 6, 0, 1)),
)
private val gruposMegaminx = listOf(0 to intArrayOf(4, 2, 10, 5, 8), 3 to intArrayOf(7, 11, 6, 9, 1))

private fun DrawScope.drawMegaminxNet(mega: MegaminxState, borderColor: Color) {
    val radio = min(size.width / 11.1f, size.height / 5.5f)
    val distancia = radio * 1.66f
    gruposMegaminx.forEachIndexed { grupo, (cara, vecinas) ->
        val sentido = if (grupo == 0) -1f else 1f
        val centro = Offset(size.width / 2f + radio * 2.66f * sentido, size.height / 2f)
        val angulo = -PI / 2.0 * sentido
        drawPentagonFace(mega, cara, centro, radio, angulo, borderColor)
        vecinas.forEachIndexed { i, vecina ->
            val direccion = angulo + i * 2.0 * PI / 5.0
            drawPentagonFace(mega, vecina, puntoPolar(centro, direccion, distancia), radio, direccion + PI, borderColor)
        }
    }
}

private fun DrawScope.drawPentagonFace(
    mega: MegaminxState,
    indice: Int,
    centro: Offset,
    radio: Float,
    angulo: Double,
    borde: Color,
) {
    val cara = carasMegaminx[indice]
    val contorno = borde.copy(alpha = 0.65f)
    fun vertices(r: Float) = Array(5) { i -> puntoPolar(centro, angulo + (2 * i - 1) * PI / 5.0, r) }
    fun corte(a: Offset, b: Offset) = a + (b - a) * 0.31f
    fun pintar(pegatina: Int, puntos: List<Offset>) =
        pintarPegatina(WcaMegaminxColors[mega.stickers[indice * 11 + pegatina]], contorno, 1.1f, puntos)

    val fuera = vertices(radio)
    val dentro = vertices(radio * 0.45f)
    pintar(cara.centro, dentro.toList())
    for (i in fuera.indices) {
        val siguiente = (i + 1) % 5
        val anterior = (i + 4) % 5
        val a = corte(fuera[i], fuera[siguiente])
        val b = corte(fuera[siguiente], fuera[i])
        pintar(cara.esquinas[i], listOf(dentro[i], corte(fuera[i], fuera[anterior]), fuera[i], a))
        pintar(cara.lados[i], listOf(dentro[i], a, b, dentro[siguiente]))
    }
}

private fun puntoPolar(centro: Offset, angulo: Double, distancia: Float) =
    centro + Offset(cos(angulo).toFloat(), sin(angulo).toFloat()) * distancia

private fun DrawScope.pintarPegatina(color: Color, borde: Color, grosor: Float, puntos: List<Offset>) {
    val camino = Path().apply {
        moveTo(puntos[0].x, puntos[0].y)
        for (i in 1 until puntos.size) lineTo(puntos[i].x, puntos[i].y)
        close()
    }
    drawPath(camino, color)
    drawPath(camino, borde, style = Stroke(width = grosor))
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
