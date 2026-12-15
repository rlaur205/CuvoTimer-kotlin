package org.example.project.ui.compartir

import android.content.Context
import android.graphics.Bitmap
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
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
import org.example.project.ui.ticket.ticketBorde
import org.example.project.ui.ticket.ticketCoral
import org.example.project.ui.ticket.ticketHeroIndigo
import org.example.project.ui.ticket.ticketIndigo
import org.example.project.ui.ticket.ticketOro
import org.example.project.ui.ticket.ticketTalon
import org.example.project.ui.ticket.ticketTeal

private const val MARGEN_T = 22f
private const val DERECHA_T = ANCHO - MARGEN_T
private const val ANCHO_CARD_T = DERECHA_T - MARGEN_T
private const val CENTRO_T = ANCHO / 2f
private const val ALTO_FILA_T = 34f
private const val ALTO_FOOTER_T = 56f

internal class TarjetaTicket(
    context: Context,
    tema: TemaVisual,
    private val ajusteFuente: FuenteTimerAjuste,
) : LienzoTarjeta(context) {
    private val oscuro = tema.esOscuro
    private val fondo = tema.fondo.toArgb()
    private val superficie = tema.superficie.toArgb()
    private val talon = tema.ticketTalon.toArgb()
    private val borde = tema.ticketBorde.toArgb()
    private val linea = tema.linea.toArgb()
    private val tinta = tema.texto.toArgb()
    private val secundario = tema.textoSecundario.toArgb()
    private val heroIndigo = tema.ticketHeroIndigo.toArgb()
    private val indigo = tema.ticketIndigo.toArgb()
    private val coral = tema.ticketCoral.toArgb()
    private val teal = tema.ticketTeal.toArgb()
    private val oro = tema.ticketOro.toArgb()
    private val blanco = 0xFFFFFFFF.toInt()

    private val mono = fuente(R.font.jetbrains_mono_medium)
    private val monoBold = fuente(R.font.jetbrains_mono_bold)
    private val ticketBold = fuente(R.font.barlow_condensed_bold)
    private val cifras: Typeface =
        if (ajusteFuente == FuenteTimerAjuste.PREDETERMINADO) monoBold else fuenteTimer(context, ajusteFuente)

    fun individual(tiempo: Tiempo, categoria: String): Bitmap {
        val mezcla = tiempo.scramble.trim()
        val layout = mezcla.takeIf { it.isNotEmpty() }?.let { layoutScramble(it, ANCHO_CARD_T - 36f, tinta, mono) }
        val diagrama = if (layout != null) estadoDiagrama(mezcla, categoria) else null
        val altoDiagrama = if (diagrama == null) 0f else 166f
        val penalizacion = tiempo.penalizacion.takeUnless { it == PenalizacionTiempo.NINGUNA }
        val dnf = penalizacion == PenalizacionTiempo.DNF
        val yPerf = if (penalizacion != null) 216f else 196f
        val altoTextoRaw = layout?.let { it.height / ESCALA } ?: 0f
        val altoDetalle = if (layout == null) 24f else 40f + altoDiagrama + (if (diagrama == null) 10f else 18f) + altoTextoRaw + 16f
        val pieCard = (yPerf + altoDetalle).coerceAtMost(920f - ALTO_FOOTER_T - 18f)
        val altoTotal = (pieCard + ALTO_FOOTER_T + 18f).coerceAtMost(920f)

        return renderizar(altoTotal) {
            dibujarBoletoBase(MARGEN_T, 20f, DERECHA_T, pieCard + ALTO_FOOTER_T, yPerf)
            dibujarCabeceraHero(categoria, tiempo.fechaEpochMillis, 20f, yPerf)

            val valorBase = if (dnf) "DNF" else valorIndividual(tiempo)
            val colorHero = when (penalizacion) {
                PenalizacionTiempo.DNF -> 0xFFFFB4C0.toInt()
                PenalizacionTiempo.MAS_DOS -> 0xFFFFE08A.toInt()
                else -> blanco
            }
            texto(
                valorBase,
                CENTRO_T,
                if (penalizacion != null) 148f else 156f,
                60f,
                colorHero,
                cifras,
                Paint.Align.CENTER,
                maximo = ANCHO_CARD_T - 32f,
                escalaX = ajusteFuente.escalaHorizontal,
                caracteristicas = "tnum, zero",
            )
            if (penalizacion != null) {
                dibujarSelloPenalizacion(penalizacion, tiempo, 170f)
            }

            if (layout != null) {
                texto(
                    context.getString(R.string.practica_scramble_8a789).uppercase(),
                    MARGEN_T + 18f,
                    yPerf + 26f,
                    12f,
                    indigo,
                    ticketBold,
                )
                if (diagrama != null) {
                    dibujarDiagrama(
                        diagrama,
                        MARGEN_T + (ANCHO_CARD_T - 216f) / 2f,
                        yPerf + 36f,
                        216f,
                        152f,
                        oscuro,
                        opacidadCubo = if (oscuro) 0.90f else 0.88f,
                        opacidadBordeCubo = 0.30f,
                    )
                }
                val arribaTexto = yPerf + 36f + altoDiagrama + if (diagrama == null) 6f else 10f
                canvas.save()
                canvas.clipRect(MARGEN_T + 16f, arribaTexto, DERECHA_T - 16f, pieCard - 6f)
                dibujarScramble(layout, MARGEN_T + 18f, arribaTexto)
                canvas.restore()
            }

            dibujarPieBarcode(pieCard, pieCard + ALTO_FOOTER_T)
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
        val yPerf = 206f
        val primeraFila = yPerf + 40f
        val finFilas = primeraFila + ALTO_FILA_T * tiempos.size + 12f
        val pieCard = finFilas.coerceAtMost(920f - ALTO_FOOTER_T - 18f)
        val altoTotal = (pieCard + ALTO_FOOTER_T + 18f).coerceAtMost(920f)

        return renderizar(altoTotal) {
            dibujarBoletoBase(MARGEN_T, 20f, DERECHA_T, pieCard + ALTO_FOOTER_T, yPerf)
            dibujarCabeceraHero(categoria, tiempos.lastOrNull()?.fechaEpochMillis, 20f, yPerf)

            texto(
                titulo.uppercase(),
                MARGEN_T + 20f,
                104f,
                15f,
                0xFFD4DCFF.toInt(),
                ticketBold,
            )
            if (esRecord) {
                dibujarSelloCircular(
                    texto = context.getString(R.string.compartir_record_personal).uppercase(),
                    cx = DERECHA_T - 54f,
                    cy = 136f,
                    radio = 30f,
                    colorTinta = 0xFF7CEEC8.toInt(),
                )
            }
            val colorHero = when {
                valor == "DNF" -> 0xFFFFB4C0.toInt()
                esRecord -> 0xFF7CEEC8.toInt()
                else -> blanco
            }
            texto(
                valor,
                if (esRecord) MARGEN_T + 20f else CENTRO_T,
                164f,
                58f,
                colorHero,
                cifras,
                if (esRecord) Paint.Align.LEFT else Paint.Align.CENTER,
                maximo = if (esRecord) ANCHO_CARD_T - 120f else ANCHO_CARD_T - 32f,
                escalaX = ajusteFuente.escalaHorizontal,
                caracteristicas = "tnum, zero",
            )

            texto(
                context.getString(R.string.practica_tiempos_ac0ac).uppercase(),
                MARGEN_T + 18f,
                yPerf + 26f,
                12f,
                indigo,
                ticketBold,
            )
            tiempos.forEachIndexed { i, t ->
                val y = primeraFila + ALTO_FILA_T * i
                if (y + ALTO_FILA_T <= pieCard - 6f) {
                    if (i > 0) {
                        paint.color = opacidad(borde, 0.25f)
                        paint.strokeWidth = 1f
                        canvas.drawLine(MARGEN_T + 16f, y, DERECHA_T - 16f, y, paint)
                    }
                    dibujarFilaTiempo(t, i + 1, y, t.id == extremos.mejor?.id, t.id == extremos.peor?.id, descartarExtremos)
                }
            }

            dibujarPieBarcode(pieCard, pieCard + ALTO_FOOTER_T)
        }
    }

    override fun fondoTarjeta(alto: Float) {
        caja(RectF(0f, 0f, ANCHO, alto), 0f, fondo)
        paint.color = opacidad(linea, if (oscuro) 0.14f else 0.18f)
        var x = 12f
        while (x < ANCHO) {
            var y = 12f
            while (y < alto) {
                canvas.drawCircle(x, y, 1.3f, paint)
                y += 16f
            }
            x += 16f
        }
    }

    private fun dibujarBoletoBase(left: Float, top: Float, right: Float, bottom: Float, yPerf: Float) {
        val radio = 14f
        val muesca = 8f
        val diente = 7f

        // Sombra sutil
        paint.style = Paint.Style.FILL
        paint.color = opacidad(0xFF000000.toInt(), if (oscuro) 0.35f else 0.12f)
        canvas.drawRoundRect(RectF(left + 2f, top + 4f, right + 2f, bottom), radio, radio, paint)

        // Cuerpo completo con borde inferior dentado
        val cuerpo = Path().apply {
            moveTo(left + radio, top)
            lineTo(right - radio, top)
            quadTo(right, top, right, top + radio)
            lineTo(right, yPerf - muesca)
            arcTo(RectF(right - muesca, yPerf - muesca, right + muesca, yPerf + muesca), -90f, -180f, false)
            lineTo(right, bottom - diente)
            var x = right
            while (x > left + 1f) {
                val xMid = (x - diente).coerceAtLeast(left)
                val xNext = (x - diente * 2f).coerceAtLeast(left)
                lineTo(xMid, bottom)
                lineTo(xNext, bottom - diente)
                x = xNext
            }
            lineTo(left, yPerf + muesca)
            arcTo(RectF(left - muesca, yPerf - muesca, left + muesca, yPerf + muesca), 90f, -180f, false)
            lineTo(left, top + radio)
            quadTo(left, top, left + radio, top)
            close()
        }

        paint.color = superficie
        canvas.drawPath(cuerpo, paint)

        // Mitad superior Indigo recortada al path
        canvas.save()
        canvas.clipPath(cuerpo)
        paint.color = heroIndigo
        canvas.drawRect(left, top, right, yPerf, paint)
        canvas.restore()

        // Contorno del boleto
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.5f
        paint.color = borde
        canvas.drawPath(cuerpo, paint)

        // Linea punteada de perforacion
        paint.color = opacidad(borde, 0.7f)
        paint.strokeWidth = 1.4f
        paint.pathEffect = DashPathEffect(floatArrayOf(6f, 5f), 0f)
        canvas.drawLine(left + muesca + 4f, yPerf, right - muesca - 4f, yPerf, paint)
        paint.pathEffect = null
        paint.style = Paint.Style.FILL
    }

    private fun dibujarCabeceraHero(categoria: String, fecha: Long?, top: Float, yPerf: Float) {
        val anchoTab = (medir(categoria.uppercase(), 12f, ticketBold) + 40f).coerceAtMost(135f)
        val pill = RectF(MARGEN_T + 18f, top + 16f, MARGEN_T + 18f + anchoTab, top + 44f)
        caja(pill, 7f, coral)
        dibujoCompose(pill.left + 8f, pill.top + 6f, 15f, 15f) {
            drawIconoPuzzle(categoria, Color.White, 1.2f, 15f)
        }
        texto(categoria.uppercase(), pill.left + 27f, pill.top + 19f, 12f, blanco, ticketBold, maximo = anchoTab - 34f)
        texto(
            fechaCompartida(fecha),
            DERECHA_T - 18f,
            top + 34f,
            10f,
            0xFFD4DCFF.toInt(),
            mono,
            Paint.Align.RIGHT,
            maximo = 160f,
        )
        paint.color = opacidad(blanco, 0.2f)
        paint.strokeWidth = 1f
        canvas.drawLine(MARGEN_T + 18f, top + 54f, DERECHA_T - 18f, top + 54f, paint)
    }

    private fun dibujarSelloPenalizacion(penalizacion: PenalizacionTiempo, tiempo: Tiempo, y: Float) {
        val etiqueta = penalizacion.titulo
        val base = if (tiempo.esDnfDeInspeccion) "" else "(${formatoTiempo(tiempo.tiempo).dropLast(1)})"
        val color = if (penalizacion == PenalizacionTiempo.DNF) coral else oro
        val wEtiqueta = medir(etiqueta, 11.5f, ticketBold)
        val wBase = if (base.isEmpty()) 0f else 8f + medir(base, 11.5f, mono)
        val wTotal = wEtiqueta + wBase + 22f
        val x = CENTRO_T - wTotal / 2f
        caja(RectF(x, y, x + wTotal, y + 24f), 6f, color)
        texto(etiqueta, x + 11f, y + 16.5f, 11.5f, blanco, ticketBold)
        if (base.isNotEmpty()) {
            texto(base, x + 17f + wEtiqueta, y + 16.5f, 11.5f, blanco, mono, caracteristicas = "zero")
        }
    }

    private fun dibujarSelloCircular(texto: String, cx: Float, cy: Float, radio: Float, colorTinta: Int) {
        canvas.save()
        canvas.rotate(-12f, cx, cy)
        paint.style = Paint.Style.STROKE
        paint.color = opacidad(colorTinta, 0.85f)
        paint.strokeWidth = 2f
        canvas.drawCircle(cx, cy, radio, paint)
        paint.strokeWidth = 1f
        canvas.drawCircle(cx, cy, radio - 4f, paint)
        paint.style = Paint.Style.FILL
        texto(texto, cx, cy + 4f, 10f, colorTinta, ticketBold, Paint.Align.CENTER, maximo = radio * 1.6f)
        canvas.restore()
    }

    private fun dibujarFilaTiempo(
        tiempo: Tiempo,
        numero: Int,
        y: Float,
        esMejor: Boolean,
        esPeor: Boolean,
        descartar: Boolean,
    ) {
        val base = valorIndividual(tiempo)
        val valor = if (descartar && (esMejor || esPeor)) "($base)" else base
        val colorValor = when {
            descartar && esMejor -> teal
            descartar && esPeor -> coral
            tiempo.penalizacion == PenalizacionTiempo.DNF -> coral
            tiempo.penalizacion == PenalizacionTiempo.MAS_DOS -> oro
            else -> tinta
        }
        val tag = when {
            descartar && esMejor -> "BEST"
            descartar && esPeor -> "WORST"
            tiempo.penalizacion == PenalizacionTiempo.MAS_DOS -> "+2"
            else -> null
        }
        val baseline = y + 22f
        texto("#$numero", MARGEN_T + 18f, baseline, 11.5f, secundario, mono, caracteristicas = "tnum")
        texto(valor, MARGEN_T + 58f, baseline, 14f, colorValor, monoBold, caracteristicas = "tnum, zero")
        if (tag != null) {
            val wTag = medir(tag, 10f, ticketBold) + 14f
            caja(RectF(DERECHA_T - 18f - wTag, y + 7f, DERECHA_T - 18f, y + 26f), 5f, colorValor)
            texto(tag, DERECHA_T - 18f - wTag / 2f, y + 20f, 10f, blanco, ticketBold, Paint.Align.CENTER)
        }
    }

    private fun dibujarPieBarcode(yInicio: Float, yFin: Float) {
        paint.color = opacidad(borde, 0.35f)
        paint.strokeWidth = 1f
        paint.pathEffect = DashPathEffect(floatArrayOf(4f, 4f), 0f)
        canvas.drawLine(MARGEN_T + 16f, yInicio, DERECHA_T - 16f, yInicio, paint)
        paint.pathEffect = null

        caja(RectF(MARGEN_T + 1f, yInicio + 1f, DERECHA_T - 1f, yFin - 8f), 0f, talon)
        texto("CUVOTIMER · TICKET", MARGEN_T + 18f, yInicio + 30f, 11f, secundario, ticketBold)

        val bars = intArrayOf(3, 1, 2, 1, 3, 2, 1, 1, 3, 1, 2, 2, 1, 3, 1, 2, 1, 2, 3, 1)
        var bx = DERECHA_T - 102f
        paint.color = opacidad(tinta, 0.72f)
        bars.forEachIndexed { idx, w ->
            if (idx % 2 == 0) {
                canvas.drawRect(bx, yInicio + 12f, bx + w * 2f, yInicio + 34f, paint)
            }
            bx += w * 2.2f
        }
    }
}
