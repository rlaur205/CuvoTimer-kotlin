package org.example.project.ui.compartir

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.PointF
import android.graphics.RectF
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import org.example.project.R
import org.example.project.domain.NxNCubeState
import org.example.project.domain.exportacion.extremosParaCompartir
import org.example.project.domain.formatoTiempo
import org.example.project.model.FuenteTimerAjuste
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.Tiempo
import org.example.project.theme.TemaVisual
import org.example.project.ui.icons.drawIconoPuzzle
import org.example.project.ui.icons.estadoDiagrama
import kotlin.math.sin

private const val IZQUIERDA = 44f
private const val DERECHA = ANCHO - IZQUIERDA
private const val CENTRO = ANCHO / 2
private const val ALTO_FILA = 46f

internal class TarjetaPlumon(
    context: Context,
    tema: TemaVisual,
    private val ajusteFuente: FuenteTimerAjuste,
) : LienzoTarjeta(context) {
    private val oscuro = tema.esOscuro
    private val papel = if (oscuro) 0xFF161E2A.toInt() else 0xFFFFFEF7.toInt()
    private val fondo = if (oscuro) 0xFF0D1420.toInt() else 0xFFEAF0FC.toInt()
    private val cuadricula = if (oscuro) 0xFF314057.toInt() else 0xFFD5E1FA.toInt()
    private val tinta = if (oscuro) 0xFFF5F3EA.toInt() else 0xFF172339.toInt()
    private val tintaLinea = if (oscuro) tinta else 0xFF151515.toInt()
    private val sec = if (oscuro) 0xFFB9C6DE.toInt() else 0xFF53627C.toInt()
    private val azul = if (oscuro) 0xFF8BBAFF.toInt() else 0xFF1B5FD9.toInt()
    private val amarillo = if (oscuro) 0xFF6A5631.toInt() else 0xFFFFE57E.toInt()
    private val mejor = tema.colorMejor.toArgb()
    private val peor = tema.colorPeligro.toArgb()
    private val dos = if (oscuro) 0xFFF6D58B.toInt() else 0xFF80510A.toInt()
    private val normal = fuente(R.font.nunito_bold)
    private val fuerte = fuente(R.font.nunito_extrabold)
    private val mono = fuente(R.font.jetbrains_mono_medium)
    private val cifras = if (ajusteFuente == FuenteTimerAjuste.PREDETERMINADO) fuerte else fuenteTimer(context, ajusteFuente)

    fun individual(tiempo: Tiempo, categoria: String): Bitmap {
        val scramble = tiempo.scramble.trim()
        val layout = scramble.takeIf { it.isNotEmpty() }?.let { layoutScramble(it, 294f, tinta, mono) }
        val diagrama = if (layout != null) estadoDiagrama(scramble, categoria) else null
        val penalizado = tiempo.penalizacion != PenalizacionTiempo.NINGUNA
        val inicio = if (penalizado) 244f else 210f
        val altoDiagrama = if (diagrama != null) 185f else 0f
        val fin = inicio + 23f + altoDiagrama + (layout?.height ?: 0) / ESCALA + 20f
        val pie = if (layout != null) fin + 23f else inicio + 5f

        return renderizar(pie + 93f) {
            cabecera(categoria, tiempo.fechaEpochMillis)
            resultado(valorIndividual(tiempo), tiempo.penalizacion == PenalizacionTiempo.DNF)
            if (penalizado) penalizacion(tiempo)
            if (layout != null) {
                val caja = RectF(IZQUIERDA, inicio, DERECHA, fin)
                val marco = contorno(caja, 11f, 3.1f)
                if (diagrama != null) {
                    canvas.save()
                    canvas.clipPath(marco)
                    papelCuadriculado(RectF(IZQUIERDA, inicio, DERECHA, inicio + altoDiagrama), 14f)
                    canvas.restore()
                    if (diagrama is NxNCubeState) cuboPlano(diagrama, inicio + 20f)
                    else dibujarDiagrama(diagrama, 63f, inicio + 20f, 294f, 153f, oscuro)
                    regla(IZQUIERDA + 12f, DERECHA - 12f, inicio + altoDiagrama, opacidad(tintaLinea, .38f), true)
                }
                trazar(marco, tintaLinea, 1.95f)
                tituloSeccion(context.getString(R.string.practica_scramble_8a789), inicio)
                dibujarScramble(layout, 63f, inicio + altoDiagrama + 20f)
            }
            pie(pie)
        }
    }

    fun promedio(
        titulo: String, valor: String, categoria: String, tiempos: List<Tiempo>,
        esRecord: Boolean, descartarExtremos: Boolean,
    ): Bitmap {
        val extremos = extremosParaCompartir(tiempos)
        val inicio = 210f
        val primeraFila = inicio + 19f
        val fin = primeraFila + ALTO_FILA * tiempos.size + 10f
        val pie = fin + 23f
        return renderizar(pie + 93f) {
            cabecera(categoria, tiempos.lastOrNull()?.fechaEpochMillis)
            resultado(valor, valor == "DNF", titulo, esRecord)
            trazar(contorno(RectF(IZQUIERDA, inicio, DERECHA, fin), 11f, 3.1f), tintaLinea, 1.95f)
            tituloSeccion(context.getString(R.string.practica_tiempos_ac0ac), inicio)
            tiempos.forEachIndexed { i, tiempo ->
                val y = primeraFila + ALTO_FILA * i
                if (i > 0) regla(59f, 361f, y, opacidad(tintaLinea, .31f), true)
                fila(tiempo, i + 1, y, tiempo.id == extremos.mejor?.id, tiempo.id == extremos.peor?.id, descartarExtremos)
            }
            pie(pie)
        }
    }

    override fun fondoTarjeta(alto: Float) {
        canvas.drawColor(fondo)
        papelCuadriculado(RectF(0f, 0f, ANCHO, alto), 16f)
        val hoja = RectF(20f, 20f, ANCHO - 20f, alto - 20f)
        val marco = contorno(hoja, 18f, 4.4f)
        rellenar(marco, papel)
        trazar(marco, tintaLinea, 2.1f)
    }

    private fun cabecera(categoria: String, fecha: Long?) {
        val fechaTexto = fechaCompartida(fecha)
        val icono = 17f
        val ancho = (42f + medir(categoria, 15f, fuerte)).coerceAtMost(150f)
        val marco = contorno(RectF(IZQUIERDA, 43f, IZQUIERDA + ancho, 75f), 10f, 1.9f)
        rellenar(marco, opacidad(azul, .085f))
        trazar(marco, tintaLinea, 1.5f)
        dibujoCompose(54f, 50.5f, icono, icono) { drawIconoPuzzle(categoria, Color(tintaLinea), 1.45f, icono) }
        texto(categoria, 76f, 64f, 15f, tinta, fuerte, maximo = ancho - 42f)
        texto(fechaTexto, DERECHA, 63.5f, 12.5f, sec, normal, Paint.Align.RIGHT,
            maximo = DERECHA - IZQUIERDA - ancho - 12f)
    }

    private fun resultado(valor: String, dnf: Boolean, metrica: String? = null, record: Boolean = false) {
        val clave = if (record) context.getString(R.string.compartir_record_personal) else ""
        if (metrica != null) {
            if (record) {
                val anchoMetrica = medir(metrica, 15f, fuerte)
                val anchoRecord = medir(clave, 13f, fuerte)
                val x = CENTRO - (anchoMetrica + anchoRecord + 29f) / 2
                texto(metrica, x, 105f, 15f, azul, fuerte)
                estrella(x + anchoMetrica + 15f, 100f, azul, 11f)
                texto(clave, x + anchoMetrica + 29f, 105f, 13f, sec, fuerte)
            } else {
                texto(metrica, CENTRO, 105f, 15f, azul, fuerte, Paint.Align.CENTER, espaciado = .25f)
            }
        }

        val tamano = 76f
        val escalaX = ajusteFuente.escalaHorizontal
        val ancho = (medir(valor, tamano, cifras) * escalaX).coerceIn(105f, 290f)
        val x = CENTRO - ancho / 2
        resaltador(x - 12f, CENTRO + ancho / 2 + 12f, 167f, if (dnf) opacidad(peor, .24f) else amarillo)
        texto(valor, CENTRO, 171f, tamano, if (dnf) peor else tinta, cifras, Paint.Align.CENTER,
            maximo = 290f, escalaX = escalaX, caracteristicas = "tnum")
        val derecha = CENTRO + ancho / 2 + 14f
        trazar(Path().apply {
            moveTo(derecha, 136f)
            quadTo(derecha + 6f, 131f, derecha + 8f, 127f)
            moveTo(derecha + 6f, 145f)
            quadTo(derecha + 12f, 143f, derecha + 15f, 141f)
        }, tintaLinea, 2f)
    }

    private fun penalizacion(tiempo: Tiempo) {
        val etiqueta = tiempo.penalizacion.titulo
        val original = if (tiempo.esDnfDeInspeccion) "" else "(${formatoTiempo(tiempo.tiempo).dropLast(1)})"
        val anchoEtiqueta = medir(etiqueta, 15f, fuerte)
        val ancho = anchoEtiqueta + if (original.isEmpty()) 0f else 7f + medir(original, 13f, mono)
        val x = CENTRO - ancho / 2
        val color = if (tiempo.penalizacion == PenalizacionTiempo.DNF) peor else dos
        texto(etiqueta, x, 209f, 15f, color, fuerte)
        texto(original, x + anchoEtiqueta + 7f, 209f, 13f, sec, mono, caracteristicas = "zero")
    }

    private fun fila(tiempo: Tiempo, numero: Int, y: Float, esMejor: Boolean, esPeor: Boolean, descartar: Boolean) {
        val base = valorIndividual(tiempo)
        val valor = if (descartar && (esMejor || esPeor)) "($base)" else base
        val penalizado = tiempo.penalizacion == PenalizacionTiempo.MAS_DOS
        val etiqueta = when {
            esMejor -> context.getString(R.string.practica_mejor_d802d)
            esPeor -> context.getString(R.string.practica_peor_ea991)
            else -> ""
        }
        val espacioEtiqueta = medir(etiqueta, 15f, fuerte).coerceAtMost(102f)
        val capacidad = 344f - 91f - espacioEtiqueta - if (penalizado) 40f else 15f
        val ancho = medir(valor, 23f, fuerte).coerceAtMost(capacidad)
        val marcador = if (esMejor) mejor else peor
        if (esMejor) {
            val fin = 91f + ancho + 11f
            trazar(Path().apply {
                moveTo(92f, y + 8f)
                cubicTo(110f, y - 2f, fin + 4f, y + 4f, fin, y + 21f)
                cubicTo(fin + 1f, y + 41f, 77f, y + 43f, 82f, y + 22f)
                quadTo(83f, y + 10f, 97f, y + 6f)
            }, marcador, 2.15f)
        }
        if (esPeor) {
            val derecha = 91f + ancho
            regla(88f, derecha + 4f, y + 34f, marcador)
            trazar(Path().apply {
                moveTo(derecha - ancho * .48f, y + 37.5f)
                quadTo(derecha - ancho * .18f, y + 36.7f, derecha + 1f, y + 36.2f)
            }, opacidad(marcador, .76f), 1.15f)
        }
        texto(numero.toString(), 65f, y + 28f, 14f, azul, fuerte, Paint.Align.CENTER)
        texto(valor, 91f, y + 29f, 23f, if (base == "DNF") peor else tinta, fuerte,
            maximo = capacidad, caracteristicas = "tnum")
        if (penalizado) texto("+2", 105f + ancho, y + 27f, 14f, dos, fuerte)
        if (esMejor) estrella(352f - espacioEtiqueta - 11f, y + 23f, marcador, 10f)
        texto(etiqueta, 352f, y + 28f, 15f, marcador, fuerte, Paint.Align.RIGHT, maximo = 102f)
    }

    private fun tituloSeccion(etiqueta: String, y: Float) {
        val ancho = medir(etiqueta, 17f, fuerte).coerceAtMost(277f)
        paint.color = papel
        canvas.drawRect(57f, y - 13f, 71f + ancho, y + 11f, paint)
        texto(etiqueta, 64f, y + 6f, 17f, azul, fuerte, maximo = 277f)
    }

    private fun pie(y: Float) {
        regla(IZQUIERDA, DERECHA, y, opacidad(tintaLinea, .55f))
        val arriba = y + 19f
        caja(RectF(44f, arriba, 84f, arriba + 38f), 11f, opacidad(azul, .10f))
        cuboLogo(53f, arriba + 5f)
        texto(context.getString(R.string.compartir_generado_por), 96f, arriba + 13f, 11f, sec, normal)
        texto(context.getString(R.string.app_name), 96f, arriba + 31f, 19f, tinta, fuerte)
        plumon(359f, arriba + 16f)
    }

    private fun plumon(x: Float, y: Float) {
        val trazo = Path().apply {
            moveTo(x - 20f, y + 18f)
            quadTo(x - 9f, y + 16f, x - 2f, y + 12f)
        }
        trazar(trazo, amarillo, 4.5f)
        canvas.save()
        canvas.translate(x, y)
        canvas.rotate(-38f)
        val cuerpo = contorno(RectF(-11f, -5f, 15f, 5f), 2f, .55f)
        rellenar(cuerpo, opacidad(azul, .11f))
        trazar(cuerpo, tintaLinea, 1.35f)
        trazar(Path().apply {
            moveTo(-11f, -3f)
            lineTo(-16f, -1.8f)
            lineTo(-17f, 1.4f)
            lineTo(-11f, 3f)
            moveTo(9f, -5f)
            quadTo(8f, 0f, 9f, 5f)
        }, tintaLinea, 1.35f)
        canvas.restore()
    }

    private fun cuboLogo(x: Float, y: Float) {
        canvas.save()
        canvas.translate(x, y)
        val a = PointF(0f, 7f)
        val b = PointF(11f, 1f)
        val c = PointF(22f, 7f)
        val d = PointF(11f, 13f)
        val e = PointF(0f, 20f)
        val f = PointF(11f, 26f)
        val g = PointF(22f, 20f)
        trazar(Path().apply {
            moveTo(a.x, a.y)
            lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(g.x, g.y)
            lineTo(f.x, f.y); lineTo(e.x, e.y); close()
            moveTo(a.x, a.y)
            lineTo(d.x, d.y); lineTo(c.x, c.y)
            moveTo(d.x, d.y)
            lineTo(f.x, f.y)
        }, tintaLinea, 1.65f)
        val caras = listOf(listOf(a, b, c, d), listOf(a, d, f, e), listOf(d, c, g, f))
        for ((p1, p2, p3, p4) in caras) {
            for (i in 1..2) {
                val t = i / 3f
                trazar(Path().apply {
                    moveTo(p1.x + (p2.x - p1.x) * t, p1.y + (p2.y - p1.y) * t)
                    lineTo(p4.x + (p3.x - p4.x) * t, p4.y + (p3.y - p4.y) * t)
                    moveTo(p1.x + (p4.x - p1.x) * t, p1.y + (p4.y - p1.y) * t)
                    lineTo(p2.x + (p3.x - p2.x) * t, p2.y + (p3.y - p2.y) * t)
                }, tintaLinea, .75f)
            }
        }
        canvas.restore()
    }

    private fun cuboPlano(cubo: NxNCubeState, y: Float) {
        val caras = listOf(Triple(0, 1, 0), Triple(4, 0, 1), Triple(2, 1, 1),
            Triple(1, 2, 1), Triple(5, 3, 1), Triple(3, 1, 2))
        val colores = intArrayOf(0xFFFFFDF4.toInt(), 0xFFF68E90.toInt(), 0xFF94D5AE.toInt(),
            0xFFFFE688.toInt(), 0xFFFFBB7C.toInt(), 0xFF91BBFA.toInt())
        val lado = 45f
        val paso = 50f
        val sticker = lado / cubo.n
        val x = (ANCHO - (paso * 3 + lado)) / 2
        val inclinaciones = floatArrayOf(-1.8f, .9f, -1.1f, 1.5f, -1.2f, 1.8f)
        val tintaCubo = 0xFF242424.toInt()
        for ((cara, col, fila) in caras) {
            val izquierda = x + col * paso
            val arriba = y + fila * paso
            val marco = contorno(RectF(izquierda, arriba, izquierda + lado, arriba + lado), 2.5f, .95f)
            // Las celdas comparten vértices para variar las divisiones sin abrir huecos entre colores.
            val vertices = Array(cubo.n + 1) { r ->
                Array(cubo.n + 1) { c ->
                    PointF(
                        izquierda + c * sticker + if (c == 0 || c == cubo.n) 0f else sin(c * 1.7f + r + cara) * .7f,
                        arriba + r * sticker + if (r == 0 || r == cubo.n) 0f else sin(r * 1.6f + c + cara) * .7f,
                    )
                }
            }
            canvas.save()
            canvas.rotate(inclinaciones[cara], izquierda + lado / 2, arriba + lado / 2)
            canvas.save()
            canvas.clipPath(marco)
            for (r in 0 until cubo.n) {
                for (c in 0 until cubo.n) {
                    val p = vertices[r][c]
                    val q = vertices[r][c + 1]
                    val v = vertices[r + 1][c + 1]
                    val w = vertices[r + 1][c]
                    rellenar(Path().apply {
                        moveTo(p.x, p.y)
                        lineTo(q.x, q.y)
                        lineTo(v.x, v.y)
                        lineTo(w.x, w.y)
                        close()
                    }, colores[cubo.sticker(cara, r, c)])
                }
            }
            for (i in 1 until cubo.n) {
                trazar(lineaPorPuntos(vertices[i].asList()), opacidad(tintaCubo, .64f), .97f)
                trazar(lineaPorPuntos(vertices.map { it[i] }), opacidad(tintaCubo, .64f), .94f)
            }
            canvas.restore()
            trazar(marco, tintaCubo, 1.42f)
            canvas.restore()
        }
    }

    private fun lineaPorPuntos(puntos: List<PointF>): Path = Path().apply {
        moveTo(puntos.first().x, puntos.first().y)
        for (punto in puntos.drop(1)) lineTo(punto.x, punto.y)
    }

    private fun papelCuadriculado(rect: RectF, paso: Float) {
        paint.color = cuadricula
        paint.strokeWidth = .52f
        var y = rect.top + paso / 2
        while (y < rect.bottom) {
            canvas.drawLine(rect.left, y, rect.right, y, paint)
            y += paso
        }
        var x = rect.left + paso / 2
        while (x < rect.right) {
            canvas.drawLine(x, rect.top, x, rect.bottom, paint)
            x += paso
        }
    }

    private fun resaltador(l: Float, r: Float, y: Float, color: Int) {
        val trazo = Path().apply {
            moveTo(l + 4f, y - 12f)
            cubicTo(l + (r - l) * .14f, y - 16f, l + (r - l) * .29f, y - 9f, l + (r - l) * .45f, y - 13f)
            cubicTo(l + (r - l) * .65f, y - 17f, r - 41f, y - 10f, r - 2f, y - 17f)
            lineTo(r - 4f, y - 10f); lineTo(r, y - 6f); lineTo(r - 5f, y + 2f); lineTo(r - 2f, y + 5f)
            cubicTo(r - 34f, y + 8f, r - 69f, y + 2f, l + (r - l) * .50f, y + 6f)
            cubicTo(l + (r - l) * .34f, y + 10f, l + 18f, y + 5f, l, y + 11f)
            lineTo(l + 3f, y + 3f); lineTo(l + 1f, y - 2f)
            close()
        }
        rellenar(trazo, color)
        trazar(Path().apply {
            moveTo(l + 6f, y + 12f)
            cubicTo(l + 50f, y + 8f, r - 54f, y + 11f, r - 17f, y + 7f)
        }, opacidad(color, .8f), 1.5f)
    }

    private fun regla(l: Float, r: Float, y: Float, color: Int, punteada: Boolean = false) {
        val ancho = r - l
        val onda = if (punteada) 1.9f else if (ancho < 125f) 1.6f else 3.2f
        val camino = Path().apply {
            moveTo(l, y + onda * .35f)
            cubicTo(l + ancho * .21f, y - onda, l + ancho * .29f, y + onda, l + ancho * .48f, y + onda * .15f)
            cubicTo(l + ancho * .64f, y - onda * .9f, l + ancho * .79f, y + onda, r, y - onda * .4f)
        }
        if (punteada) {
            val medida = PathMeasure(camino, false)
            val segmento = Path()
            var distancia = 0f
            var i = 0
            while (distancia < medida.length) {
                val largo = 2.5f + 1.15f * sin(i * 1.7f + y)
                segmento.rewind()
                medida.getSegment(distancia, (distancia + largo).coerceAtMost(medida.length), segmento, true)
                trazar(segmento, color, .87f + .17f * sin(i * 2.2f))
                distancia += largo + 3.4f + .9f * sin(i * 2.1f)
                i++
            }
        } else {
            trazar(camino, color, if (ancho < 125f) 1.65f else 1.9f)
        }
    }

    private fun contorno(rect: RectF, radio: Float, onda: Float): Path = Path().apply {
        val (l, t, r, b) = listOf(rect.left, rect.top, rect.right, rect.bottom)
        val w = rect.width()
        val h = rect.height()
        moveTo(l + radio, t + onda * .47f)
        cubicTo(l + w * .26f, t - onda * 1.2f, l + w * .35f, t + onda * .9f, l + w * .51f, t - onda * .33f)
        cubicTo(l + w * .63f, t - onda * .88f, r - w * .24f, t + onda * 1.1f, r - radio, t)
        quadTo(r + onda, t - onda * .32f, r - onda * .24f, t + radio)
        cubicTo(r + onda * 1.3f, t + h * .28f, r - onda * .73f, t + h * .4f, r + onda * .30f, t + h * .55f)
        cubicTo(r + onda, t + h * .68f, r - onda * .95f, b - h * .19f, r, b - radio)
        quadTo(r + onda * .38f, b, r - radio, b + onda * .14f)
        cubicTo(r - w * .25f, b - onda, l + w * .64f, b + onda * 1.3f, l + w * .49f, b - onda * .04f)
        cubicTo(l + w * .33f, b - onda * 1.1f, l + w * .20f, b + onda * .45f, l + radio, b - onda * .25f)
        quadTo(l - onda, b + onda * .3f, l + onda * .18f, b - radio)
        cubicTo(l - onda * .85f, b - h * .25f, l + onda * .81f, b - h * .36f, l - onda * .13f, t + h * .47f)
        cubicTo(l - onda * 1.1f, t + h * .3f, l + onda * .74f, t + h * .19f, l, t + radio)
        quadTo(l - onda * .48f, t + onda * .1f, l + radio, t + onda * .47f)
        close()
    }

    private fun rellenar(path: Path, color: Int) {
        paint.color = color
        canvas.drawPath(path, paint)
    }

    /** La presión cambia a lo largo del mismo trazo y se repite al exportar. */
    private fun trazar(path: Path, color: Int, grosor: Float) {
        val medida = PathMeasure(path, false)
        val inicio = FloatArray(2)
        val fin = FloatArray(2)
        paint.color = color
        paint.strokeCap = Paint.Cap.ROUND
        do {
            val largo = medida.length
            if (largo <= 0f) continue
            medida.getPosTan(0f, inicio, null)
            var d = 0f
            while (d < largo) {
                val siguiente = (d + 1.8f).coerceAtMost(largo)
                medida.getPosTan(siguiente, fin, null)
                val presion = 1f + .22f * sin(d * .091f + largo * .17f) + .13f * sin(d * .29f + largo)
                paint.strokeWidth = grosor * presion
                canvas.drawLine(inicio[0], inicio[1], fin[0], fin[1], paint)
                inicio[0] = fin[0]
                inicio[1] = fin[1]
                d = siguiente
            }
        } while (medida.nextContour())
    }
}
