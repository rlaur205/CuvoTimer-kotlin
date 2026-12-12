package org.example.project.ui.compartir

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BlendMode
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import org.example.project.R
import org.example.project.domain.exportacion.extremosParaCompartir
import org.example.project.domain.formatoTiempo
import org.example.project.model.FuenteTimerAjuste
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.Tiempo
import org.example.project.theme.TemaVisual
import org.example.project.ui.icons.drawIconoPuzzle
import org.example.project.ui.icons.estadoDiagrama

private const val IZQUIERDA = 42f
private const val DERECHA = ANCHO - IZQUIERDA
private const val ANCHO_INTERIOR = DERECHA - IZQUIERDA
private const val CENTRO = ANCHO / 2
private const val INICIO_HERO = 91f
private const val ALTO_HERO = 158f
private const val INICIO_DETALLE = INICIO_HERO + ALTO_HERO + 18f
private const val ALTO_FILA = 42f
private val PARADAS_FONDO = floatArrayOf(0f, .26f, .5f, .72f, 1f)

private fun rgb(hex: Int): Int = 0xFF000000.toInt() or hex

internal class TarjetaHorizonte(
    context: Context,
    tema: TemaVisual,
    private val ajusteFuente: FuenteTimerAjuste,
) : LienzoTarjeta(context) {
    private val noche = tema.esOscuro
    private val papel = rgb(if (noche) 0x111631 else 0xFFFBF4)
    private val panel = rgb(if (noche) 0x191E40 else 0xF9EFE8)
    private val tinta = tema.texto.toArgb()
    private val secundario = tema.textoSecundario.toArgb()
    private val terciario = rgb(if (noche) 0x9EA6D1 else 0x635A7A)
    private val borde = tema.linea.toArgb()
    private val divisor = opacidad(rgb(if (noche) 0xC9C4FF else 0x2F234A), if (noche) .14f else .15f)
    private val acento = tema.acento.toArgb()
    private val mejor = tema.colorMejor.toArgb()
    private val peor = tema.colorPeligro.toArgb()
    private val advertencia = rgb(if (noche) 0xFFC55C else 0x964A00)
    private val tintaPaisaje = rgb(if (noche) 0xF5DFB7 else 0x3D1F39)
    private val serif = Typeface.create("serif", Typeface.BOLD)
    private val sans = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    private val mono = fuente(R.font.jetbrains_mono_medium)
    private val cifras = if (ajusteFuente == FuenteTimerAjuste.PREDETERMINADO) serif else fuenteTimer(context, ajusteFuente)

    fun individual(tiempo: Tiempo, categoria: String): Bitmap {
        val mezcla = tiempo.scramble.trim()
        val layout = mezcla.takeIf { it.isNotEmpty() }?.let { layoutScramble(it, 306f, tinta, mono) }
        val diagrama = if (layout != null) estadoDiagrama(mezcla, categoria) else null
        val altoDiagrama = if (diagrama == null) 0f else 185f
        val penalizacion = tiempo.penalizacion.takeUnless { it == PenalizacionTiempo.NINGUNA }
        val dnf = penalizacion == PenalizacionTiempo.DNF
        val pie = if (layout == null) INICIO_DETALLE else {
            val altoTexto = layout.height / ESCALA
            val rellenoTexto = if (diagrama == null) 9f else 13f
            INICIO_DETALLE + 52.4f + altoDiagrama + rellenoTexto + altoTexto + 18f
        }
        return renderizar(pie + 89f) {
            cabecera(categoria, tiempo.fechaEpochMillis)
            pintarPaisaje()
            resultado(valorIndividual(tiempo), dnf, penalizacion != null)
            if (penalizacion != null) selloPenalizacion(penalizacion, tiempo)
            if (layout != null) {
                caja(RectF(IZQUIERDA, INICIO_DETALLE, DERECHA, pie - 18f), 16f, panel, borde)
                texto(context.getString(R.string.practica_scramble_8a789), 57f, INICIO_DETALLE + 32f, 18f, tinta, serif)
                if (diagrama != null) {
                    dibujarDiagrama(
                        diagrama, 92.5f, INICIO_DETALLE + 47f, 235f, 166f, noche,
                        opacidadCubo = if (noche) .82f else .51f, opacidadBordeCubo = .21f,
                    )
                    linea(57f, 363f, INICIO_DETALLE + 222f)
                }
                val arriba = INICIO_DETALLE + 38f + altoDiagrama + if (diagrama == null) 9f else 13f
                dibujarScramble(layout, 57f, arriba)
            }
            firma(pie)
        }
    }

    fun promedio(
        titulo: String,
        valor: String,
        categoria: String,
        tiempos: List<Tiempo>,
        esRecord: Boolean,
        descartarExtremos: Boolean,
    ): Bitmap {
        val extremos = extremosParaCompartir(tiempos)
        val primeraFila = INICIO_DETALLE + 45f
        val fin = primeraFila + ALTO_FILA * tiempos.size + 14f
        val pie = fin + 18f
        return renderizar(pie + 89f) {
            cabecera(categoria, tiempos.lastOrNull()?.fechaEpochMillis)
            pintarPaisaje()
            selloMetrica(titulo, esRecord)
            resultado(valor, valor == "DNF", penalizado = false)
            caja(RectF(IZQUIERDA, INICIO_DETALLE, DERECHA, fin), 16f, panel, borde)
            texto(context.getString(R.string.practica_tiempos_ac0ac), 57f, INICIO_DETALLE + 32f, 18f, tinta, serif)
            tiempos.forEachIndexed { i, tiempo ->
                val y = primeraFila + ALTO_FILA * i
                if (i > 0) linea(57f, 363f, y - 1f)
                fila(tiempo, i + 1, y, tiempo.id == extremos.mejor?.id, tiempo.id == extremos.peor?.id, descartarExtremos)
            }
            firma(pie)
        }
    }

    override fun fondoTarjeta(alto: Float) {
        val rect = RectF(0f, 0f, ANCHO, alto)
        val colores = if (noche) intArrayOf(0x0B112E, 0x10153B, 0x18133B, 0x1F113B, 0x241242)
            else intArrayOf(0xF0B9A7, 0xF5D2B5, 0xE3C6CB, 0xCFBCE0, 0xC6B0DC)
        degradado(rect, colores, PARADAS_FONDO)
        textura(rect, .58f)
        textura(rect, .42f, suave = true)
        val hoja = RectF(20f, 20f, ANCHO - 20f, alto - 20f)
        paint.color = Color.Transparent.toArgb()
        paint.setShadowLayer(12f, 0f, 5f, 0x2B000000)
        canvas.drawRoundRect(hoja, 23f, 23f, paint)
        paint.clearShadowLayer()
        caja(hoja, 23f, papel, borde)
    }

    private fun cabecera(categoria: String, fecha: Long?) {
        val fechaTexto = fechaCompartida(fecha)
        val ancho = (medir(categoria, 14f, serif) + 43f).coerceAtMost(150f)
        caja(RectF(IZQUIERDA, 43f, IZQUIERDA + ancho, 72f), 14.5f, opacidad(acento, .09f), opacidad(acento, .30f))
        dibujoCompose(52f, 49f, 17f, 17f) { drawIconoPuzzle(categoria, Color(acento), 1.2f, 17f) }
        texto(categoria, 75f, 62.2f, 14f, acento, serif, maximo = ancho - 43f)
        texto(fechaTexto, DERECHA, 62f, 12f, secundario, sans, Paint.Align.RIGHT,
            maximo = DERECHA - IZQUIERDA - ancho - 18f)
    }

    private fun pintarPaisaje() {
        canvas.save()
        canvas.translate(IZQUIERDA, INICIO_HERO)
        val marco = RectF(0f, 0f, ANCHO_INTERIOR, ALTO_HERO)
        canvas.clipPath(Path().apply { addRoundRect(marco, 17f, 17f, Path.Direction.CW) })
        val coloresCielo = if (noche) intArrayOf(0x292C60, 0x613D74, 0x996182) else intArrayOf(0xB7A1CB, 0xF4BEAE, 0xFFE0A3)
        val coloresPaisaje = if (noche) intArrayOf(0xFFDDA4, 0x674973, 0x473960, 0x2B2851) else intArrayOf(0xFFF2B9, 0xC9859B, 0x9C6C96, 0x674D7D)
        degradado(marco, coloresCielo)
        val astro = rgb(coloresPaisaje[0])
        paint.color = opacidad(astro, .26f)
        canvas.drawCircle(303.5f, 47.5f, 18.5f, paint)
        paint.color = astro
        canvas.drawCircle(303.5f, 47.5f, 12.5f, paint)
        if (noche) {
            paint.color = opacidad(astro, .9f)
            canvas.drawCircle(35f, 26f, 1f, paint)
            canvas.drawCircle(66f, 50f, 1f, paint)
            canvas.drawCircle(268f, 24f, 1f, paint)
        }
        colinas(103f, 62f, 107f, 139f, 129f, 224f, 151f, 103f, rgb(coloresPaisaje[1]))
        colinas(140f, 101f, 109f, 217f, 130f, 289f, 145f, 130f, rgb(coloresPaisaje[2]))
        colinas(145f, 83f, 157f, 173f, 153f, 249f, 148f, 143f, rgb(coloresPaisaje[3]))
        textura(marco, .69f, suave = true)
        canvas.restore()
        val bordeHero = RectF(IZQUIERDA, INICIO_HERO, DERECHA, INICIO_HERO + ALTO_HERO)
        caja(bordeHero, 17f, Color.Transparent.toArgb(), borde)
    }

    private fun colinas(
        inicioY: Float, controlX1: Float, controlY1: Float, centroX: Float, centroY: Float,
        controlX2: Float, controlY2: Float, finY: Float, color: Int,
    ) {
        val perfil = Path().apply {
            moveTo(0f, inicioY)
            quadTo(controlX1, controlY1, centroX, centroY)
            quadTo(controlX2, controlY2, ANCHO_INTERIOR, finY)
            lineTo(ANCHO_INTERIOR, ALTO_HERO)
            lineTo(0f, ALTO_HERO)
            close()
        }
        paint.color = color
        canvas.drawPath(perfil, paint)
    }

    private fun resultado(valor: String, dnf: Boolean, penalizado: Boolean) {
        texto(valor, CENTRO, INICIO_HERO + if (penalizado) 88f else 98f, 72f,
            if (dnf) peor else tintaPaisaje, cifras, Paint.Align.CENTER, maximo = 246f,
            escalaX = ajusteFuente.escalaHorizontal, caracteristicas = "tnum")
    }

    private fun selloMetrica(titulo: String, esRecord: Boolean) {
        val etiqueta = context.getString(R.string.compartir_record_personal)
        val anchoTitulo = medir(titulo, 12f, sans)
        val anchoRecord = if (esRecord) medir(etiqueta, 12f, sans) + 19f else 0f
        val ancho = anchoTitulo + anchoRecord + 22f
        val x = CENTRO - ancho / 2
        val y = INICIO_HERO + 13f
        caja(RectF(x, y, x + ancho, y + 23f), 11.5f, opacidad(papel, if (noche) .70f else .58f))
        texto(titulo, x + 11f, y + 15.5f, 12f, tintaPaisaje, sans)
        if (esRecord) {
            estrella(x + 20.5f + anchoTitulo, y + 11.5f, tintaPaisaje, 9f)
            texto(etiqueta, x + 30f + anchoTitulo, y + 15.5f, 12f, tintaPaisaje, sans)
        }
    }

    private fun selloPenalizacion(penalizacion: PenalizacionTiempo, tiempo: Tiempo) {
        val etiqueta = penalizacion.titulo
        val base = if (tiempo.esDnfDeInspeccion) "" else "(${formatoTiempo(tiempo.tiempo).dropLast(1)})"
        val anchoEtiqueta = medir(etiqueta, 12f, sans)
        val ancho = anchoEtiqueta + 18f + if (base.isEmpty()) 0f else 6f + medir(base, 12f, mono)
        val x = CENTRO - ancho / 2
        val y = INICIO_HERO + 107f
        caja(RectF(x, y, x + ancho, y + 23f), 11.5f, papel)
        texto(etiqueta, x + 9f, y + 15.5f, 12f, if (penalizacion == PenalizacionTiempo.DNF) peor else advertencia, sans)
        texto(base, x + 15f + anchoEtiqueta, y + 15.5f, 12f, secundario, mono, caracteristicas = "zero")
    }

    private fun fila(tiempo: Tiempo, numero: Int, y: Float, esMejor: Boolean, esPeor: Boolean, descartar: Boolean) {
        val base = valorIndividual(tiempo)
        val valor = if (descartar && (esMejor || esPeor)) "($base)" else base
        val etiqueta = when {
            esMejor -> context.getString(R.string.practica_mejor_d802d)
            esPeor -> context.getString(R.string.practica_peor_ea991)
            else -> ""
        }
        val penalizado = tiempo.penalizacion == PenalizacionTiempo.MAS_DOS
        val anchoSello = if (etiqueta.isEmpty()) 0f else medir(etiqueta, 12f, sans) + 18f
        val espacio = 268f - anchoSello - if (penalizado) 40f else 8f
        texto(numero.toString(), 66f, y + 24.5f, 12f, terciario, sans, Paint.Align.CENTER)
        texto(valor, 85f, y + 28f, 22f, if (base == "DNF") peor else tinta, serif,
            maximo = espacio, caracteristicas = "tnum")
        if (penalizado) texto("+2", 95f + medir(valor, 22f, serif).coerceAtMost(espacio), y + 25f, 12f, advertencia, sans)
        if (anchoSello > 0f) {
            val color = if (esMejor) mejor else peor
            caja(RectF(363f - anchoSello, y + 10f, 363f, y + 31f), 10.5f, opacidad(color, .11f))
            texto(etiqueta, 354f, y + 24.5f, 12f, color, sans, Paint.Align.RIGHT)
        }
    }

    private fun firma(y: Float) {
        linea(IZQUIERDA, DERECHA, y)
        val arriba = y + 13f
        caja(RectF(IZQUIERDA, arriba, IZQUIERDA + 34f, arriba + 34f), 11f, opacidad(acento, if (noche) .22f else .14f), opacidad(acento, .45f), 1.2f)
        for (r in 0..2) {
            for (c in 0..2) {
                val x = IZQUIERDA + 8.7f + c * 6.1f
                val z = arriba + 8.7f + r * 6.1f
                caja(RectF(x, z, x + 4.3f, z + 4.3f), 1.2f, opacidad(acento, if (r == 1 && c == 1) .45f else 1f))
            }
        }
        texto(context.getString(R.string.compartir_generado_por), 86f, arriba + 13f, 10f, secundario, sans)
        texto(context.getString(R.string.app_name), 86f, arriba + 32f, 17f, tinta, serif)
    }

    private fun linea(l: Float, r: Float, y: Float) {
        paint.color = divisor
        canvas.drawRect(l, y, r, y + 1f, paint)
    }

    private fun degradado(rect: RectF, colores: IntArray, posiciones: FloatArray? = null) {
        paint.color = android.graphics.Color.WHITE
        paint.shader = LinearGradient(0f, rect.top, 0f, rect.bottom, colores.map(::rgb).toIntArray(), posiciones, Shader.TileMode.CLAMP)
        canvas.drawRect(rect, paint)
        paint.shader = null
    }

    private fun textura(rect: RectF, alpha: Float, suave: Boolean = false) {
        val imagen = BitmapFactory.decodeResource(context.resources, R.drawable.horizonte_textura_pincel) ?: return
        val pincel = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            this.alpha = (alpha * 255).toInt()
            if (Build.VERSION.SDK_INT >= 29) blendMode = if (suave) BlendMode.SOFT_LIGHT else BlendMode.OVERLAY
            else xfermode = PorterDuffXfermode(PorterDuff.Mode.OVERLAY)
        }
        try {
            canvas.save()
            canvas.clipRect(rect)
            var y = rect.top
            while (y < rect.bottom) {
                var x = rect.left
                while (x < rect.right) {
                    canvas.drawBitmap(imagen, null, RectF(x, y, x + 256f, y + 256f), pincel)
                    x += 256f
                }
                y += 256f
            }
            canvas.restore()
        } finally {
            imagen.recycle()
        }
    }
}
