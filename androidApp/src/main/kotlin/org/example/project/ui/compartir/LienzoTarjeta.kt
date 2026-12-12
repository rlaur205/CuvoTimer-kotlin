package org.example.project.ui.compartir

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as Tinta
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.icu.text.DateFormat
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.content.res.ResourcesCompat
import org.example.project.domain.NxNCubeState
import org.example.project.domain.formatoTiempo
import org.example.project.model.Tiempo
import org.example.project.ui.icons.drawEstadoDiagrama
import java.util.Date
import kotlin.math.roundToInt

internal const val ANCHO = 420f
internal const val ESCALA = 5f

internal abstract class LienzoTarjeta(protected val context: Context) {
    protected val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG)
    protected lateinit var canvas: Canvas
        private set

    protected abstract fun fondoTarjeta(alto: Float)

    protected fun renderizar(alto: Float, contenido: () -> Unit): Bitmap {
        require(alto <= 920f) { "El resultado es demasiado largo para crear una imagen" }
        val bitmap = Bitmap.createBitmap((ANCHO * ESCALA).roundToInt(), (alto * ESCALA).roundToInt(), Bitmap.Config.ARGB_8888)
        try {
            canvas = Canvas(bitmap)
            canvas.scale(ESCALA, ESCALA)
            fondoTarjeta(alto)
            contenido()
            return bitmap
        } catch (error: Throwable) {
            bitmap.recycle()
            throw error
        }
    }

    protected fun fechaCompartida(fecha: Long?): String {
        if (fecha == null) return ""
        val locale = context.resources.configuration.locales[0]
        return DateFormat.getInstanceForSkeleton("yMMMdjm", locale).format(Date(fecha))
    }

    protected fun dibujarDiagrama(
        estado: Any, x: Float, y: Float, ancho: Float, alto: Float, oscuro: Boolean,
        opacidadCubo: Float = if (oscuro) .72f else .22f,
        opacidadBordeCubo: Float = .105f,
    ) {
        if (estado is NxNCubeState) {
            diagramaCubo(estado, y, alto, opacidadCubo, opacidadBordeCubo)
        } else {
            dibujoCompose(x, y, ancho, alto) {
                drawEstadoDiagrama(estado, Color(0xFF1F242D))
            }
        }
    }

    protected fun dibujarScramble(layout: StaticLayout, x: Float, y: Float) {
        canvas.save()
        canvas.translate(x, y)
        canvas.scale(1f / ESCALA, 1f / ESCALA)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun diagramaCubo(cubo: NxNCubeState, top: Float, alto: Float, opacidadCubo: Float, opacidadBorde: Float) {
        val caras = listOf(Triple(0, 1, 0), Triple(4, 0, 1), Triple(2, 1, 1),
            Triple(1, 2, 1), Triple(5, 3, 1), Triple(3, 1, 2))
        val colores = intArrayOf(0xFFFAFAFA.toInt(), 0xFFFF211F.toInt(), 0xFF50CE54.toInt(),
            0xFFF9FA23.toInt(), 0xFFFFB73C.toInt(), 0xFF426EED.toInt())
        val escala = alto / 185f
        val cara = 57.8f * escala
        val paso = 61.5f * escala
        val lado = cara / cubo.n
        val xInicial = (ANCHO - (paso * 3 + cara)) / 2
        for ((indice, x, y) in caras) {
            for (fila in 0 until cubo.n) {
                for (columna in 0 until cubo.n) {
                    val izquierda = xInicial + x * paso + columna * lado
                    val arriba = top + 1.7f * escala + y * paso + fila * lado
                    val rect = RectF(izquierda, arriba, izquierda + lado, arriba + lado)
                    paint.color = opacidad(colores[cubo.sticker(indice, fila, columna)], opacidadCubo)
                    canvas.drawRect(rect, paint)
                    paint.color = opacidad(Tinta.BLACK, opacidadBorde)
                    paint.style = Paint.Style.STROKE
                    paint.strokeWidth = .75f * escala
                    canvas.drawRect(rect, paint)
                    paint.style = Paint.Style.FILL
                }
            }
        }
    }

    protected fun dibujoCompose(
        x: Float,
        y: Float,
        ancho: Float,
        alto: Float,
        dibujo: DrawScope.() -> Unit,
    ) {
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr,
            androidx.compose.ui.graphics.Canvas(canvas), Size(ancho, alto)) {
            drawContext.transform.translate(x, y)
            dibujo()
        }
    }

    protected fun estrella(x: Float, y: Float, color: Int, tamano: Float = 12f) {
        val path = Path()
        for (i in 0..9) {
            val angulo = Math.PI * (i / 5.0 - .5)
            val radio = tamano * if (i % 2 == 0) .5f else .225f
            val px = x + radio * kotlin.math.cos(angulo).toFloat()
            val py = y + radio * kotlin.math.sin(angulo).toFloat()
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        paint.color = color
        canvas.drawPath(path, paint)
    }

    protected fun layoutScramble(scramble: String, ancho: Float, tintaTexto: Int, fuente: Typeface): StaticLayout {
        val tamano = when {
            scramble.length <= 70 -> 14.5f
            scramble.length <= 150 -> 12.8f
            else -> 11.2f
        }
        val tinta = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = tintaTexto
            typeface = fuente
            fontFeatureSettings = "zero"
            textSize = tamano * ESCALA
            textScaleX = 1.035f
        }
        return StaticLayout.Builder.obtain(scramble, 0, scramble.length, tinta, (ancho * ESCALA).roundToInt())
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setIncludePad(false)
            .setLineSpacing(2f * ESCALA, 1f)
            .build()
    }

    protected fun caja(rect: RectF, radio: Float, color: Int, borde: Int? = null, grosor: Float = 1f) {
        paint.color = color
        canvas.drawRoundRect(rect, radio, radio, paint)
        if (borde != null) {
            val interior = RectF(rect).apply { inset(grosor / 2, grosor / 2) }
            paint.color = borde
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = grosor
            canvas.drawRoundRect(interior, radio - grosor / 2, radio - grosor / 2, paint)
            paint.style = Paint.Style.FILL
        }
    }

    protected fun medir(valor: String, tamano: Float, fuente: Typeface, espaciado: Float = 0f): Float {
        paint.typeface = fuente
        paint.textSize = tamano
        return paint.measureText(valor) + espaciado * (valor.length - 1).coerceAtLeast(0)
    }

    protected fun texto(
        valor: String, x: Float, base: Float, tamano: Float, color: Int, fuente: Typeface,
        alineacion: Paint.Align = Paint.Align.LEFT, maximo: Float = Float.MAX_VALUE,
        espaciado: Float = 0f, escalaX: Float = 1f, caracteristicas: String? = null,
    ) {
        if (valor.isEmpty()) return
        paint.color = color
        paint.fontFeatureSettings = caracteristicas
        paint.textScaleX = escalaX
        val ancho = medir(valor, tamano, fuente, espaciado)
        val escala = (maximo / ancho).coerceAtMost(1f)
        val izquierda = when (alineacion) {
            Paint.Align.LEFT -> x
            Paint.Align.CENTER -> x - ancho * escala / 2
            Paint.Align.RIGHT -> x - ancho * escala
        }
        canvas.save()
        canvas.translate(izquierda, base)
        canvas.scale(escala, escala)
        if (espaciado == 0f) {
            canvas.drawText(valor, 0f, 0f, paint)
        } else {
            for (i in valor.indices) {
                val avance = if (i == 0) 0f else paint.measureText(valor, 0, i)
                canvas.drawText(valor, i, i + 1, avance + i * espaciado, 0f, paint)
            }
        }
        canvas.restore()
        paint.textScaleX = 1f
        paint.fontFeatureSettings = null
    }

    protected fun fuente(recurso: Int): Typeface = ResourcesCompat.getFont(context, recurso) ?: Typeface.DEFAULT_BOLD

    protected fun valorIndividual(tiempo: Tiempo): String =
        tiempo.segundosValidos?.let { formatoTiempo(it).dropLast(1) } ?: "DNF"

    protected fun opacidad(color: Int, alpha: Float): Int =
        (color and 0x00FFFFFF) or ((Tinta.alpha(color) * alpha).roundToInt() shl 24)
}
