package org.example.project.ui.compartir

import android.content.Context
import android.graphics.Bitmap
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
import org.example.project.ui.plano.planoAmarillo
import org.example.project.ui.plano.planoBorde
import org.example.project.ui.plano.planoBordeSuave
import org.example.project.ui.plano.planoCian
import org.example.project.ui.plano.planoCoral
import org.example.project.ui.plano.planoEsmeralda
import org.example.project.ui.plano.planoHeroFondo
import org.example.project.ui.plano.planoSuperficieProfunda

private const val MARGEN_P = 24f
private const val DERECHA_P = ANCHO - MARGEN_P
private const val ANCHO_CARD_P = DERECHA_P - MARGEN_P
private const val CENTRO_P = ANCHO / 2f
private const val ALTO_FILA_P = 34f
private const val ALTO_PIE_P = 42f
private const val CHAFLAN_P = 14f

internal class TarjetaPlano(
    context: Context,
    tema: TemaVisual,
    private val ajusteFuente: FuenteTimerAjuste,
) : LienzoTarjeta(context) {
    private val oscuro = tema.esOscuro
    private val fondo = tema.fondo.toArgb()
    private val superficie = tema.superficie.toArgb()
    private val superficieProf = tema.planoSuperficieProfunda.toArgb()
    private val heroFondo = tema.planoHeroFondo.toArgb()
    private val borde = tema.planoBorde.toArgb()
    private val bordeSuave = tema.planoBordeSuave.toArgb()
    private val tinta = tema.texto.toArgb()
    private val secundario = tema.textoSecundario.toArgb()
    private val cian = tema.planoCian.toArgb()
    private val amarillo = tema.planoAmarillo.toArgb()
    private val coral = tema.planoCoral.toArgb()
    private val esmeralda = tema.planoEsmeralda.toArgb()
    private val blanco = 0xFFFFFFFF.toInt()

    private val mono = fuente(R.font.jetbrains_mono_medium)
    private val monoBold = fuente(R.font.jetbrains_mono_bold)
    private val planoBold = fuente(R.font.barlow_condensed_bold)
    private val cifras: Typeface =
        if (ajusteFuente == FuenteTimerAjuste.PREDETERMINADO) monoBold else fuenteTimer(context, ajusteFuente)

    fun individual(tiempo: Tiempo, categoria: String): Bitmap {
        val mezcla = tiempo.scramble.trim()
        val layout = mezcla.takeIf { it.isNotEmpty() }?.let { layoutScramble(it, ANCHO_CARD_P - 36f, tinta, mono) }
        val diagrama = if (layout != null) estadoDiagrama(mezcla, categoria) else null
        val altoDiagrama = if (diagrama == null) 0f else 164f
        val penalizacion = tiempo.penalizacion.takeUnless { it == PenalizacionTiempo.NINGUNA }
        val dnf = penalizacion == PenalizacionTiempo.DNF
        val yCorte = if (penalizacion != null) 216f else 196f
        val altoTextoRaw = layout?.let { it.height / ESCALA } ?: 0f
        val altoDetalle = if (layout == null) 24f else 42f + altoDiagrama + (if (diagrama == null) 10f else 18f) + altoTextoRaw + 16f
        val yPie = (yCorte + altoDetalle).coerceAtMost(920f - ALTO_PIE_P - 20f)
        val altoTotal = (yPie + ALTO_PIE_P + 20f).coerceAtMost(920f)

        return renderizar(altoTotal) {
            dibujarMarcoPlano(MARGEN_P, 20f, DERECHA_P, yPie + ALTO_PIE_P, yCorte)
            dibujarCabeceraPlano(categoria, tiempo.fechaEpochMillis, 20f)

            val valorBase = if (dnf) "DNF" else valorIndividual(tiempo)
            val colorHero = when (penalizacion) {
                PenalizacionTiempo.DNF -> 0xFFFF8F9B.toInt()
                PenalizacionTiempo.MAS_DOS -> 0xFFFFD875.toInt()
                else -> blanco
            }
            texto(
                valorBase,
                CENTRO_P,
                if (penalizacion != null) 148f else 156f,
                60f,
                colorHero,
                cifras,
                Paint.Align.CENTER,
                maximo = ANCHO_CARD_P - 32f,
                escalaX = ajusteFuente.escalaHorizontal,
                caracteristicas = "tnum, zero",
            )
            if (penalizacion != null) {
                dibujarEtiquetaPenalizacion(penalizacion, tiempo, 170f)
            }

            if (layout != null) {
                dibujarCotaSeccion(context.getString(R.string.practica_scramble_8a789).uppercase(), yCorte + 24f, cian)
                if (diagrama != null) {
                    dibujarDiagrama(
                        diagrama,
                        MARGEN_P + (ANCHO_CARD_P - 216f) / 2f,
                        yCorte + 38f,
                        216f,
                        150f,
                        oscuro,
                        opacidadCubo = if (oscuro) 0.90f else 0.88f,
                        opacidadBordeCubo = 0.30f,
                    )
                }
                val arribaTexto = yCorte + 38f + altoDiagrama + if (diagrama == null) 6f else 10f
                canvas.save()
                canvas.clipRect(MARGEN_P + 16f, arribaTexto, DERECHA_P - 16f, yPie - 6f)
                dibujarScramble(layout, MARGEN_P + 18f, arribaTexto)
                canvas.restore()
            }

            dibujarPieTecnico(yPie, yPie + ALTO_PIE_P)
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
        val yCorte = 206f
        val primeraFila = yCorte + 42f
        val finFilas = primeraFila + ALTO_FILA_P * tiempos.size + 12f
        val yPie = finFilas.coerceAtMost(920f - ALTO_PIE_P - 20f)
        val altoTotal = (yPie + ALTO_PIE_P + 20f).coerceAtMost(920f)

        return renderizar(altoTotal) {
            dibujarMarcoPlano(MARGEN_P, 20f, DERECHA_P, yPie + ALTO_PIE_P, yCorte)
            dibujarCabeceraPlano(categoria, tiempos.lastOrNull()?.fechaEpochMillis, 20f)

            texto(
                titulo.uppercase(),
                MARGEN_P + 20f,
                104f,
                15f,
                0xFFB9D7F5.toInt(),
                planoBold,
            )
            if (esRecord) {
                val pbLabel = context.getString(R.string.compartir_record_personal).uppercase()
                val wTag = medir(pbLabel, 11f, planoBold) + 20f
                val tagLeft = DERECHA_P - 20f - wTag
                dibujarPlacaChaflan(tagLeft, 114f, DERECHA_P - 20f, 142f, 6f, opacidad(esmeralda, 0.22f), esmeralda, 1.5f)
                texto(pbLabel, tagLeft + wTag / 2f, 132f, 11f, 0xFF7CEEC8.toInt(), planoBold, Paint.Align.CENTER)
            }
            val colorHero = when {
                valor == "DNF" -> 0xFFFF8F9B.toInt()
                esRecord -> 0xFF7CEEC8.toInt()
                else -> blanco
            }
            texto(
                valor,
                if (esRecord) MARGEN_P + 20f else CENTRO_P,
                164f,
                58f,
                colorHero,
                cifras,
                if (esRecord) Paint.Align.LEFT else Paint.Align.CENTER,
                maximo = if (esRecord) ANCHO_CARD_P - 132f else ANCHO_CARD_P - 32f,
                escalaX = ajusteFuente.escalaHorizontal,
                caracteristicas = "tnum, zero",
            )

            dibujarCotaSeccion(context.getString(R.string.practica_tiempos_ac0ac).uppercase(), yCorte + 24f, cian)
            tiempos.forEachIndexed { i, t ->
                val y = primeraFila + ALTO_FILA_P * i
                if (y + ALTO_FILA_P <= yPie - 6f) {
                    if (i > 0) {
                        paint.color = opacidad(bordeSuave, 0.7f)
                        paint.strokeWidth = 1f
                        canvas.drawLine(MARGEN_P + 16f, y, DERECHA_P - 16f, y, paint)
                    }
                    dibujarFilaTiempo(t, i + 1, y, t.id == extremos.mejor?.id, t.id == extremos.peor?.id, descartarExtremos)
                }
            }

            dibujarPieTecnico(yPie, yPie + ALTO_PIE_P)
        }
    }

    override fun fondoTarjeta(alto: Float) {
        caja(RectF(0f, 0f, ANCHO, alto), 0f, fondo)
        val pasoMenor = 12f
        val pasoMayor = 60f
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 0.8f
        paint.color = opacidad(bordeSuave, if (oscuro) 0.45f else 0.55f)
        var x = 0f
        while (x <= ANCHO) {
            canvas.drawLine(x, 0f, x, alto, paint)
            x += pasoMenor
        }
        var y = 0f
        while (y <= alto) {
            canvas.drawLine(0f, y, ANCHO, y, paint)
            y += pasoMenor
        }
        paint.strokeWidth = 1.1f
        paint.color = opacidad(borde, if (oscuro) 0.22f else 0.20f)
        x = 0f
        while (x <= ANCHO) {
            canvas.drawLine(x, 0f, x, alto, paint)
            y = 0f
            while (y <= alto) {
                canvas.drawLine(x - 4f, y, x + 4f, y, paint)
                canvas.drawLine(x, y - 4f, x, y + 4f, paint)
                y += pasoMayor
            }
            x += pasoMayor
        }
        paint.style = Paint.Style.FILL
    }

    private fun dibujarMarcoPlano(left: Float, top: Float, right: Float, bottom: Float, yCorte: Float) {
        val cuerpo = pathChaflan(left, top, right, bottom, CHAFLAN_P)
        paint.style = Paint.Style.FILL
        paint.color = superficie
        canvas.drawPath(cuerpo, paint)

        canvas.save()
        canvas.clipPath(cuerpo)
        paint.color = heroFondo
        canvas.drawRect(left, top, right, yCorte, paint)
        paint.color = superficieProf
        canvas.drawRect(left, bottom - ALTO_PIE_P, right, bottom, paint)
        canvas.restore()

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.8f
        paint.color = borde
        canvas.drawPath(cuerpo, paint)

        // Escuadras de plano en las 4 esquinas exteriores
        val ov = 8f
        val arm = 18f
        paint.strokeWidth = 2.4f
        paint.color = cian
        canvas.drawLine(left - ov, top + arm, left - ov, top, paint)
        canvas.drawLine(left - ov, top, left + arm, top - ov, paint)
        paint.color = amarillo
        canvas.drawLine(right + ov, top + arm, right + ov, top, paint)
        canvas.drawLine(right + ov, top, right - arm, top - ov, paint)
        paint.color = esmeralda
        canvas.drawLine(left - ov, bottom - arm, left - ov, bottom, paint)
        canvas.drawLine(left - ov, bottom, left + arm, bottom + ov, paint)
        paint.color = coral
        canvas.drawLine(right + ov, bottom - arm, right + ov, bottom, paint)
        canvas.drawLine(right + ov, bottom, right - arm, bottom + ov, paint)
        paint.style = Paint.Style.FILL
    }

    private fun dibujarCabeceraPlano(categoria: String, fecha: Long?, top: Float) {
        val anchoTab = (medir(categoria.uppercase(), 12f, planoBold) + 42f).coerceAtMost(140f)
        dibujarPlacaChaflan(MARGEN_P + 18f, top + 16f, MARGEN_P + 18f + anchoTab, top + 44f, 6f, cian, cian, 1.4f)
        dibujoCompose(MARGEN_P + 26f, top + 22f, 15f, 15f) {
            drawIconoPuzzle(categoria, Color.White, 1.2f, 15f)
        }
        texto(categoria.uppercase(), MARGEN_P + 46f, top + 35f, 12f, blanco, planoBold, maximo = anchoTab - 36f)
        texto(
            fechaCompartida(fecha),
            DERECHA_P - 18f,
            top + 34f,
            10f,
            0xFFB9D7F5.toInt(),
            mono,
            Paint.Align.RIGHT,
            maximo = 160f,
        )
        paint.color = opacidad(blanco, 0.22f)
        paint.strokeWidth = 1f
        canvas.drawLine(MARGEN_P + 18f, top + 54f, DERECHA_P - 18f, top + 54f, paint)
    }

    private fun dibujarCotaSeccion(titulo: String, y: Float, acento: Int) {
        val wTexto = medir(titulo, 11.5f, planoBold) + 22f
        val xIzq = CENTRO_P - wTexto / 2f
        val xDer = CENTRO_P + wTexto / 2f
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.2f
        paint.color = opacidad(acento, 0.65f)
        canvas.drawLine(MARGEN_P + 18f, y - 4f, xIzq - 8f, y - 4f, paint)
        canvas.drawLine(xDer + 8f, y - 4f, DERECHA_P - 18f, y - 4f, paint)
        canvas.drawLine(MARGEN_P + 18f, y - 8f, MARGEN_P + 18f, y, paint)
        canvas.drawLine(DERECHA_P - 18f, y - 8f, DERECHA_P - 18f, y, paint)
        paint.style = Paint.Style.FILL
        dibujarPlacaChaflan(xIzq, y - 14f, xDer, y + 6f, 4f, opacidad(acento, 0.14f), acento, 1.2f)
        texto(titulo, CENTRO_P, y, 11.5f, acento, planoBold, Paint.Align.CENTER)
    }

    private fun dibujarEtiquetaPenalizacion(penalizacion: PenalizacionTiempo, tiempo: Tiempo, y: Float) {
        val etiqueta = penalizacion.titulo
        val base = if (tiempo.esDnfDeInspeccion) "" else "(${formatoTiempo(tiempo.tiempo).dropLast(1)})"
        val color = if (penalizacion == PenalizacionTiempo.DNF) coral else amarillo
        val wEtiqueta = medir(etiqueta, 11.5f, planoBold)
        val wBase = if (base.isEmpty()) 0f else 8f + medir(base, 11.5f, mono)
        val wTotal = wEtiqueta + wBase + 22f
        val x = CENTRO_P - wTotal / 2f
        dibujarPlacaChaflan(x, y, x + wTotal, y + 24f, 5f, color, color, 1.2f)
        texto(etiqueta, x + 11f, y + 16.5f, 11.5f, blanco, planoBold)
        if (base.isNotEmpty()) {
            texto(base, x + 17f + wEtiqueta, y + 16.5f, 11.5f, blanco, mono, caracteristicas = "zero")
        }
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
            descartar && esMejor -> esmeralda
            descartar && esPeor -> coral
            tiempo.penalizacion == PenalizacionTiempo.DNF -> coral
            tiempo.penalizacion == PenalizacionTiempo.MAS_DOS -> amarillo
            else -> tinta
        }
        val tag = when {
            descartar && esMejor -> "BEST"
            descartar && esPeor -> "WORST"
            tiempo.penalizacion == PenalizacionTiempo.MAS_DOS -> "+2"
            else -> null
        }
        val baseline = y + 22f
        texto("#$numero", MARGEN_P + 18f, baseline, 11.5f, secundario, mono, caracteristicas = "tnum")
        texto(valor, MARGEN_P + 58f, baseline, 14f, colorValor, monoBold, caracteristicas = "tnum, zero")
        if (tag != null) {
            val wTag = medir(tag, 10f, planoBold) + 14f
            dibujarPlacaChaflan(DERECHA_P - 18f - wTag, y + 7f, DERECHA_P - 18f, y + 26f, 4f, colorValor, colorValor, 1f)
            texto(tag, DERECHA_P - 18f - wTag / 2f, y + 20f, 10f, blanco, planoBold, Paint.Align.CENTER)
        }
    }

    private fun dibujarPieTecnico(yInicio: Float, yFin: Float) {
        paint.color = opacidad(borde, 0.55f)
        paint.strokeWidth = 1.2f
        canvas.drawLine(MARGEN_P, yInicio, DERECHA_P, yInicio, paint)
        texto("CUVOTIMER · CAD", MARGEN_P + 18f, yInicio + 26f, 11f, secundario, planoBold)
        texto("REV 1:1", DERECHA_P - 18f, yInicio + 26f, 10.5f, cian, monoBold, Paint.Align.RIGHT)
    }

    private fun dibujarPlacaChaflan(
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        chaflan: Float,
        fondoColor: Int,
        bordeColor: Int,
        grosor: Float,
    ) {
        val p = pathChaflan(left, top, right, bottom, chaflan)
        paint.style = Paint.Style.FILL
        paint.color = fondoColor
        canvas.drawPath(p, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = grosor
        paint.color = bordeColor
        canvas.drawPath(p, paint)
        paint.style = Paint.Style.FILL
    }

    private fun pathChaflan(left: Float, top: Float, right: Float, bottom: Float, c: Float): Path = Path().apply {
        moveTo(left + c, top)
        lineTo(right - c, top)
        lineTo(right, top + c)
        lineTo(right, bottom - c)
        lineTo(right - c, bottom)
        lineTo(left + c, bottom)
        lineTo(left, bottom - c)
        lineTo(left, top + c)
        close()
    }
}
