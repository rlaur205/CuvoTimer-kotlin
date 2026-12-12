package org.example.project.ui.compartir

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color as Tinta
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.res.ResourcesCompat
import org.example.project.R
import org.example.project.domain.exportacion.extremosParaCompartir
import org.example.project.domain.formatoTiempo
import org.example.project.model.FuenteTimerAjuste
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.Tiempo
import org.example.project.theme.BloqueTema
import org.example.project.theme.TemaVisual
import org.example.project.ui.icons.drawIconoPuzzle
import org.example.project.ui.icons.estadoDiagrama

private const val IZQUIERDA = 44f
private const val DERECHA = ANCHO - IZQUIERDA

/** Layout de exportación de Clásico en las mismas unidades de diseño que SwiftUI. */
internal class TarjetaClasica(
    context: Context,
    tema: TemaVisual,
    private val fuenteTimer: FuenteTimerAjuste,
) : LienzoTarjeta(context) {
    private val oscuro = tema.esOscuro
    private val fondo = tema.fondo.toArgb()
    private val superficie = tema.superficie.toArgb()
    private val linea = tema.linea.toArgb()
    private val texto = tema.texto.toArgb()
    private val acento = tema.acento.toArgb()
    private val record = tema.estilo(BloqueTema.RECORDS).acento.toArgb()
    private val promedio = tema.estilo(BloqueTema.PROMEDIOS).acento.toArgb()
    private val mejor = tema.colorMejor.toArgb()
    private val peligro = tema.colorPeligro.toArgb()
    private val advertencia = 0xFFF09E24.toInt()
    private val redondaMedia = fuente(R.font.nunito_bold)
    private val redondaNegrita = fuente(R.font.nunito_extrabold)
    private val monoMedia = fuente(R.font.jetbrains_mono_medium)
    private val monoSeminegrita = fuente(R.font.jetbrains_mono_semibold)
    private val monoNegrita = fuente(R.font.jetbrains_mono_bold)
    private val fuenteResultado = fuenteTimer(context, fuenteTimer)

    fun individual(tiempo: Tiempo, categoria: String): Bitmap {
        val scramble = tiempo.scramble.trim()
        val layout = scramble.takeIf { it.isNotEmpty() }?.let {
            layoutScramble(it, 300f, opacidad(texto, .92f), monoMedia)
        }
        val diagrama = if (layout != null) estadoDiagrama(scramble, categoria) else null
        val dnf = tiempo.penalizacion == PenalizacionTiempo.DNF
        val penalizacion = tiempo.penalizacion.takeUnless { it == PenalizacionTiempo.NINGUNA }
        val inicioScramble = 222.4f + if (penalizacion != null) 34.4f else 0f
        val altoDiagrama = if (diagrama != null) 222f else 0f
        val pie = if (layout == null) inicioScramble else inicioScramble + altoDiagrama + 49f + layout.height / ESCALA + 20f

        return renderizar(pie + 95f) {
            cabecera(categoria, tiempo.fechaEpochMillis)
            caja(RectF(192f, 93.4f, 228f, 96.9f), 1.75f, opacidad(acento, .65f))
            resultado(valorIndividual(tiempo), 181.3f, 76f, dnf, -2f)

            if (penalizacion != null) {
                val color = if (dnf) peligro else advertencia
                val etiqueta = penalizacion.titulo
                val tiempoBase = if (tiempo.esDnfDeInspeccion) "" else "(${formatoTiempo(tiempo.tiempo).dropLast(1)})"
                val anchoEtiqueta = medir(etiqueta, 12f, redondaNegrita)
                val anchoBase = if (tiempoBase.isEmpty()) 0f else 6f + medir(tiempoBase, 12f, monoSeminegrita)
                val x = (ANCHO - anchoEtiqueta - anchoBase - 24f) / 2
                caja(RectF(x, 212.4f, ANCHO - x, 236.8f), 12.2f, opacidad(color, if (oscuro) .18f else .12f), opacidad(color, .45f))
                texto(etiqueta, x + 12f, 228.7f, 12f, color, redondaNegrita)
                texto(tiempoBase, x + 18f + anchoEtiqueta, 228.7f, 12f, opacidad(texto, .72f), monoSeminegrita, caracteristicas = "zero")
            }

            if (layout != null) {
                val pieScramble = pie - 20f
                panel(inicioScramble, pieScramble, if (oscuro) .50f else .65f)
                if (diagrama != null) {
                    dibujarDiagrama(
                        diagrama, 62f, inicioScramble + 18f, 296f, 185f, oscuro,
                        opacidadCubo = .90f, opacidadBordeCubo = .52f,
                    )
                    divisor(inicioScramble + 221f)
                }
                subtitulo(context.getString(R.string.practica_scramble_aaead), 60f, inicioScramble + altoDiagrama + 26f)
                dibujarScramble(layout, 60f, inicioScramble + altoDiagrama + 35f)
            }
            pieMarca(pie)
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
        val inicioLista = 232.7f
        val finLista = inicioLista + 42f + 52f * tiempos.size
        val pie = finLista + 18f
        return renderizar(pie + 95.5f) {
            cabecera(categoria, tiempos.lastOrNull()?.fechaEpochMillis)
            metricas(titulo, esRecord)
            resultado(valor, 196f, 72f, valor == "DNF", -1.8f)
            panel(inicioLista, finLista, if (oscuro) .52f else .62f)
            subtitulo(context.getString(R.string.practica_tiempos_ac0ac), 58f, inicioLista + 24f)
            tiempos.forEachIndexed { indice, tiempo ->
                filaTiempo(
                    tiempo, indice + 1, inicioLista + 36.5f + 52f * indice,
                    tiempo.id == extremos.mejor?.id, tiempo.id == extremos.peor?.id, descartarExtremos,
                )
            }
            pieMarca(pie)
        }
    }

    override fun fondoTarjeta(alto: Float) {
        val pagina = RectF(0f, 0f, ANCHO, alto)
        degradado(pagina, 0f, intArrayOf(fondo, superficie))
        resplandor(pagina, ANCHO, 0f, 320f, opacidad(acento, if (oscuro) .24f else .17f))
        resplandor(pagina, 0f, alto, 300f, opacidad(record, if (oscuro) .22f else .16f))

        paint.color = opacidad(texto, .055f)
        var y = 9f
        while (y < alto) {
            var x = 9f
            while (x < ANCHO) {
                canvas.drawCircle(x, y, 1.1f, paint)
                x += 18f
            }
            y += 18f
        }

        val tarjeta = RectF(20f, 20f, ANCHO - 20f, alto - 20f)
        sombra(tarjeta, 28f, 20f, 10f, if (oscuro) .45f else .10f)
        caja(tarjeta, 28f, superficie)
        degradado(tarjeta, 28f, intArrayOf(superficie, opacidad(superficie, .94f), opacidad(acento, .06f)))
        val borde = RectF(tarjeta).apply { inset(.6f, .6f) }
        degradado(borde, 27.4f, intArrayOf(opacidad(acento, .48f), opacidad(linea, .35f), opacidad(record, .32f)), 1.2f)
    }

    private fun cabecera(categoria: String, fecha: Long?) {
        val fechaFormateada = fechaCompartida(fecha)
        val espacioFecha = medir(fechaFormateada, 12f, redondaMedia).coerceAtMost(170f)
        val anchoCategoria = (medir(categoria, 13f, redondaNegrita) + 46f).coerceAtMost(DERECHA - IZQUIERDA - espacioFecha - 8f)
        caja(RectF(IZQUIERDA, 44f, IZQUIERDA + anchoCategoria, 73f), 14.5f, opacidad(acento, if (oscuro) .20f else .12f), opacidad(acento, .30f))
        dibujoCompose(55f, 50f, 17f, 17f) { drawIconoPuzzle(categoria, Color(acento), 1.25f, 17f) }
        texto(categoria, 79f, 63.2f, 13f, acento, redondaNegrita, maximo = anchoCategoria - 46f)
        texto(fechaFormateada, DERECHA, 63.1f, 12f, opacidad(texto, .62f), redondaMedia,
            Paint.Align.RIGHT, maximo = DERECHA - IZQUIERDA - anchoCategoria - 8f, escalaX = 1.055f)
    }

    private fun metricas(titulo: String, esRecord: Boolean) {
        val etiqueta = context.getString(R.string.compartir_record_personal)
        val anchoTitulo = medir(titulo, 13f, redondaNegrita, .6f) + 22f
        val anchoRecord = if (esRecord) medir(etiqueta, 12f, redondaNegrita) + 38f else 0f
        val separacion = if (esRecord) 8f else 0f
        val x = (ANCHO - anchoTitulo - anchoRecord - separacion) / 2
        caja(RectF(x, 91f, x + anchoTitulo, 115f), 12f, opacidad(acento, if (oscuro) .18f else .12f))
        texto(titulo, x + anchoTitulo / 2, 107.6f, 13f, acento, redondaNegrita, Paint.Align.CENTER, espaciado = .6f)
        if (esRecord) {
            val inicio = x + anchoTitulo + 8f
            caja(RectF(inicio, 91f, inicio + anchoRecord, 115f), 12f, opacidad(record, if (oscuro) .20f else .14f), opacidad(record, .40f))
            trofeo(inicio + 11f, 97.5f, record)
            texto(etiqueta, inicio + 27f, 107.3f, 12f, record, redondaNegrita)
        }
    }

    private fun resultado(valor: String, base: Float, tamano: Float, dnf: Boolean, tracking: Float) {
        val color = when {
            dnf -> peligro
            oscuro -> Tinta.WHITE
            else -> texto
        }
        val predeterminada = fuenteTimer == FuenteTimerAjuste.PREDETERMINADO
        val proporcion = if (tamano == 76f) 1.10f else 1.14f
        if (!oscuro) paint.setShadowLayer(18f, 0f, 10f, opacidad(Tinta.BLACK, .075f))
        texto(valor, ANCHO / 2, base, tamano, color, fuenteResultado, Paint.Align.CENTER,
            maximo = DERECHA - IZQUIERDA, espaciado = if (predeterminada) tracking else 0f,
            escalaX = if (predeterminada) proporcion else fuenteTimer.escalaHorizontal, caracteristicas = "tnum")
        paint.clearShadowLayer()
    }

    private fun filaTiempo(tiempo: Tiempo, numero: Int, y: Float, esMejor: Boolean, esPeor: Boolean, descartar: Boolean) {
        val extremo = when {
            esMejor -> mejor
            esPeor -> peligro
            else -> null
        }
        val relleno = when {
            extremo == null -> opacidad(superficie, if (oscuro) .72f else .90f)
            oscuro -> opacidad(extremo, .16f)
            else -> opacidad(extremo, if (esMejor) .11f else .10f)
        }
        val rect = RectF(58f, y, 362f, y + 44f)
        if (!oscuro) sombra(rect, 13f, 16f, 8f, .045f)
        caja(rect, 13f, relleno, opacidad(extremo ?: linea, .45f))

        paint.color = if (extremo == null) opacidad(linea, if (oscuro) .35f else .30f) else opacidad(extremo, if (oscuro) .24f else .16f)
        canvas.drawCircle(83f, y + 22f, 13f, paint)
        texto(numero.toString(), 83f, y + 26f, 12f, extremo ?: opacidad(texto, .75f), monoNegrita, Paint.Align.CENTER)

        val destacar = extremo != null
        val base = valorIndividual(tiempo)
        val valor = if (descartar && destacar) "($base)" else base
        val dnf = tiempo.penalizacion == PenalizacionTiempo.DNF
        val fuente = if (destacar) monoNegrita else monoSeminegrita
        texto(valor, 106f, y + 28.5f, 19f, if (dnf) peligro else texto, fuente, maximo = 143f, escalaX = 1.04f, caracteristicas = "zero")

        if (tiempo.penalizacion == PenalizacionTiempo.MAS_DOS) {
            val x = 116f + (medir(valor, 19f, fuente) * 1.04f).coerceAtMost(143f)
            val ancho = medir("+2", 10.5f, redondaNegrita) + 12f
            caja(RectF(x, y + 13.5f, x + ancho, y + 30.5f), 8.5f, opacidad(advertencia, if (oscuro) .22f else .14f))
            texto("+2", x + ancho / 2, y + 25.8f, 10.5f, advertencia, redondaNegrita, Paint.Align.CENTER)
        }

        if (extremo != null) {
            val nombre = context.getString(if (esMejor) R.string.practica_mejor_d802d else R.string.practica_peor_ea991)
            val x = 350f - medir(nombre, 11f, redondaNegrita) - if (esMejor) 32f else 18f
            caja(RectF(x, y + 11.5f, 350f, y + 32.5f), 10.5f, opacidad(extremo, if (oscuro) .22f else .14f))
            if (esMejor) estrella(x + 15f, y + 22f, extremo)
            texto(nombre, 341f, y + 25.7f, 11f, extremo, redondaNegrita, Paint.Align.RIGHT)
        }
    }

    private fun panel(inicio: Float, fin: Float, alpha: Float) {
        val rect = RectF(IZQUIERDA, inicio, DERECHA, fin)
        if (!oscuro) sombra(rect, 20f, 18f, 9f, .045f)
        caja(rect, 20f, opacidad(fondo, alpha), opacidad(linea, .50f))
    }

    private fun divisor(y: Float) {
        paint.color = opacidad(linea, .45f)
        canvas.drawRect(IZQUIERDA, y, DERECHA, y + 1f, paint)
    }

    private fun subtitulo(valor: String, x: Float, base: Float) {
        texto(valor.uppercase(context.resources.configuration.locales[0]), x, base, 10.5f, acento, redondaNegrita, espaciado = 1.4f)
    }

    private fun pieMarca(y: Float) {
        divisor(y)
        val arriba = y + 15f
        val rect = RectF(44f, arriba, 80f, arriba + 36f)
        caja(rect, 10f, opacidad(acento, if (oscuro) .16f else .12f), opacidad(acento, .42f), 1.2f)
        for (fila in 0..2) {
            for (columna in 0..2) {
                val x = 52.9f + columna * 6.72f
                val celda = arriba + 8.9f + fila * 6.72f
                caja(RectF(x, celda, x + 4.7f, celda + 4.7f), 1.2f,
                    opacidad(acento, if (fila == 1 && columna == 1) .45f else 1f))
            }
        }

        texto(context.getString(R.string.compartir_generado_por), 92f, arriba + 11.5f, 10.5f, opacidad(texto, .58f), redondaMedia)
        texto(context.getString(R.string.app_name), 92f, arriba + 30.5f, 16f, texto, redondaNegrita)
        for ((i, color) in listOf(acento, promedio, record).withIndex()) {
            paint.color = color
            canvas.drawCircle(346.5f + 13f * i, arriba + 18f, 3.5f, paint)
        }
    }

    private fun trofeo(x: Float, y: Float, color: Int) {
        canvas.save()
        canvas.translate(x, y)
        val copa = Path().apply {
            moveTo(2.2f, 0f)
            lineTo(8.8f, 0f)
            lineTo(8.8f, 1f)
            lineTo(11f, 1f)
            cubicTo(11f, 4.2f, 9.5f, 5.5f, 7.9f, 5.7f)
            quadTo(7.4f, 6.8f, 6.1f, 7.1f)
            lineTo(6.1f, 9f)
            lineTo(8f, 9.6f)
            lineTo(8f, 10.7f)
            lineTo(3f, 10.7f)
            lineTo(3f, 9.6f)
            lineTo(4.9f, 9f)
            lineTo(4.9f, 7.1f)
            quadTo(3.6f, 6.8f, 3.1f, 5.7f)
            cubicTo(1.5f, 5.5f, 0f, 4.2f, 0f, 1f)
            lineTo(2.2f, 1f)
            close()
        }
        paint.color = color
        canvas.drawPath(copa, paint)
        canvas.restore()
    }

    private fun sombra(rect: RectF, radio: Float, difusion: Float, y: Float, alpha: Float) {
        paint.color = Tinta.TRANSPARENT
        paint.setShadowLayer(difusion, 0f, y, opacidad(Tinta.BLACK, alpha))
        canvas.drawRoundRect(rect, radio, radio, paint)
        paint.clearShadowLayer()
    }

    private fun degradado(rect: RectF, radio: Float, colores: IntArray, trazo: Float = 0f) {
        paint.color = Tinta.WHITE
        paint.shader = LinearGradient(rect.left, rect.top, rect.right, rect.bottom, colores, null, Shader.TileMode.CLAMP)
        if (trazo > 0f) {
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = trazo
        }
        canvas.drawRoundRect(rect, radio, radio, paint)
        paint.shader = null
        paint.style = Paint.Style.FILL
    }

    private fun resplandor(rect: RectF, x: Float, y: Float, radio: Float, color: Int) {
        paint.shader = RadialGradient(x, y, radio, intArrayOf(color, color, opacidad(color, 0f)),
            floatArrayOf(0f, 10f / radio, 1f), Shader.TileMode.CLAMP)
        canvas.drawRect(rect, paint)
        paint.shader = null
    }
}

internal fun fuenteTimer(context: Context, ajuste: FuenteTimerAjuste): Typeface {
    val peso = if (ajuste == FuenteTimerAjuste.PREDETERMINADO) 900 else ajuste.weight.weight
    val recurso = when (ajuste) {
        FuenteTimerAjuste.SF_REDONDEADA_MEDIA -> R.font.nunito_medium
        FuenteTimerAjuste.DIN_ALTERNATE -> R.font.barlow_bold
        FuenteTimerAjuste.DIN_CONDENSED -> R.font.barlow_condensed_bold
        FuenteTimerAjuste.AVENIR_NEXT, FuenteTimerAjuste.AVENIR_NEXT_MEDIA, FuenteTimerAjuste.AVENIR_CONDENSED -> R.font.google_sans_medium
        FuenteTimerAjuste.FUTURA -> R.font.jost_medium
        else -> null
    }
    val familia = when (ajuste) {
        FuenteTimerAjuste.SF_MONO, FuenteTimerAjuste.MENLO -> "monospace"
        FuenteTimerAjuste.NEW_YORK -> "serif"
        FuenteTimerAjuste.SF_LIGERA -> "sans-serif-light"
        FuenteTimerAjuste.HELVETICA_FINA -> "sans-serif-thin"
        FuenteTimerAjuste.PREDETERMINADO -> "sans-serif-black"
        else -> "sans-serif"
    }
    val tipo = recurso?.let { ResourcesCompat.getFont(context, it) }
    if (Build.VERSION.SDK_INT >= 28) {
        return Typeface.create(tipo ?: Typeface.create(familia, Typeface.NORMAL), peso, false)
    }
    return tipo ?: Typeface.create(familia, if (peso >= 700 && ajuste != FuenteTimerAjuste.PREDETERMINADO) Typeface.BOLD else Typeface.NORMAL)
}
