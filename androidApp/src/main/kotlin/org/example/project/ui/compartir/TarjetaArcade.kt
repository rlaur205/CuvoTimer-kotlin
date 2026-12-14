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
import org.example.project.theme.colorMasDos
import org.example.project.ui.arcade.arcadeAmarillo
import org.example.project.ui.arcade.arcadeCian
import org.example.project.ui.arcade.arcadeRojo
import org.example.project.ui.arcade.arcadeSombra
import org.example.project.ui.arcade.arcadeSuperficieProfunda
import org.example.project.ui.arcade.arcadeTextoSobreClaro
import org.example.project.ui.arcade.arcadeTextoSobreOscuro
import org.example.project.ui.arcade.arcadeVerde
import org.example.project.ui.icons.drawIconoPuzzle
import org.example.project.ui.icons.estadoDiagrama

private const val MARGEN_A = 24f
private const val DERECHA_A = ANCHO - MARGEN_A
private const val ANCHO_PANEL_A = DERECHA_A - MARGEN_A
private const val CENTRO_A = ANCHO / 2f
private const val ALTO_CABECERA_A = 70f
private const val ALTO_FILA_A = 36f
private const val ALTO_FOOTER_A = 42f

internal class TarjetaArcade(
    context: Context,
    tema: TemaVisual,
    private val ajusteFuente: FuenteTimerAjuste,
) : LienzoTarjeta(context) {
    private val oscuro = tema.esOscuro
    private val fondo = tema.fondo.toArgb()
    private val panelBg = tema.arcadeSuperficieProfunda.toArgb()
    private val linea = tema.linea.toArgb()
    private val sombra = tema.arcadeSombra.toArgb()
    private val tinta = tema.texto.toArgb()
    private val secundario = tema.textoSecundario.toArgb()
    private val amarillo = tema.arcadeAmarillo.toArgb()
    private val cian = tema.arcadeCian.toArgb()
    private val verde = tema.arcadeVerde.toArgb()
    private val rojo = tema.arcadeRojo.toArgb()
    private val masDos = tema.colorMasDos.toArgb()
    private val textoOscuro = tema.arcadeTextoSobreClaro.toArgb()
    private val textoClaro = tema.arcadeTextoSobreOscuro.toArgb()

    private val mono = fuente(R.font.jetbrains_mono_medium)
    private val monoBold = fuente(R.font.jetbrains_mono_bold)
    private val arcadeBold = fuente(R.font.silkscreen_bold)
    private val cifras: Typeface =
        if (ajusteFuente == FuenteTimerAjuste.PREDETERMINADO) monoBold else fuenteTimer(context, ajusteFuente)

    fun individual(tiempo: Tiempo, categoria: String): Bitmap {
        val mezcla = tiempo.scramble.trim()
        val layout = mezcla.takeIf { it.isNotEmpty() }?.let { layoutScramble(it, ANCHO_PANEL_A - 28f, tinta, mono) }
        val diagrama = if (layout != null) estadoDiagrama(mezcla, categoria) else null
        val altoDiagrama = if (diagrama == null) 0f else 170f
        val penalizacion = tiempo.penalizacion.takeUnless { it == PenalizacionTiempo.NINGUNA }
        val dnf = penalizacion == PenalizacionTiempo.DNF
        val altoHero = if (penalizacion != null) 144f else 124f
        val inicioDetalle = ALTO_CABECERA_A + altoHero + 14f
        val altoTextoRaw = layout?.let { it.height / ESCALA } ?: 0f
        val altoPanelRaw = if (layout == null) 0f else 42f + altoDiagrama + (if (diagrama == null) 12f else 20f) + altoTextoRaw + 16f
        val pie = (inicioDetalle + altoPanelRaw + 18f).coerceAtMost(920f - ALTO_FOOTER_A)

        return renderizar(pie + ALTO_FOOTER_A) {
            cabecera(categoria, tiempo.fechaEpochMillis)
            val colorValor = when (penalizacion) {
                PenalizacionTiempo.DNF -> rojo
                PenalizacionTiempo.MAS_DOS -> masDos
                PenalizacionTiempo.NINGUNA, null -> tinta
            }
            val valorBase = if (dnf) "DNF" else valorIndividual(tiempo)
            resultado(valorBase, colorValor, ALTO_CABECERA_A + if (penalizacion != null) 78f else 86f)
            if (penalizacion != null) {
                selloPenalizacion(penalizacion, tiempo, ALTO_CABECERA_A + 96f)
            }
            if (layout != null) {
                val panel = RectF(MARGEN_A, inicioDetalle, DERECHA_A, pie - 16f)
                cajaPixel(panel, 6f, panelBg, linea, dobleLinea = true)
                texto(
                    context.getString(R.string.practica_scramble_8a789).uppercase(),
                    MARGEN_A + 14f,
                    inicioDetalle + 23f,
                    10.5f,
                    cian,
                    arcadeBold,
                )
                lineaHorizontal(MARGEN_A + 8f, DERECHA_A - 8f, inicioDetalle + 32f, opacidad(linea, 0.55f), 1.2f)
                if (diagrama != null) {
                    dibujarDiagrama(
                        diagrama,
                        MARGEN_A + (ANCHO_PANEL_A - 220f) / 2f,
                        inicioDetalle + 40f,
                        220f,
                        154f,
                        oscuro,
                        opacidadCubo = if (oscuro) 0.92f else 0.88f,
                        opacidadBordeCubo = 0.35f,
                    )
                    lineaHorizontal(MARGEN_A + 8f, DERECHA_A - 8f, inicioDetalle + 40f + altoDiagrama, opacidad(linea, 0.45f))
                }
                val arribaTexto = inicioDetalle + 40f + altoDiagrama + if (diagrama == null) 8f else 12f
                canvas.save()
                canvas.clipRect(MARGEN_A + 12f, arribaTexto, DERECHA_A - 12f, pie - 22f)
                dibujarScramble(layout, MARGEN_A + 14f, arribaTexto)
                canvas.restore()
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
        val altoHero = 148f
        val inicioDetalle = ALTO_CABECERA_A + altoHero + 12f
        val primeraFila = inicioDetalle + 38f
        val fin = primeraFila + ALTO_FILA_A * tiempos.size + 4f
        val pie = (fin + 18f).coerceAtMost(920f - ALTO_FOOTER_A)

        return renderizar(pie + ALTO_FOOTER_A) {
            cabecera(categoria, tiempos.lastOrNull()?.fechaEpochMillis)
            selloMetrica(titulo, esRecord, ALTO_CABECERA_A + 18f)
            val colorHero = when {
                valor == "DNF" -> rojo
                esRecord -> verde
                else -> tinta
            }
            resultado(valor, colorHero, ALTO_CABECERA_A + 108f)
            val panel = RectF(MARGEN_A, inicioDetalle, DERECHA_A, pie - 16f)
            cajaPixel(panel, 6f, panelBg, linea, dobleLinea = true)
            texto(
                context.getString(R.string.practica_tiempos_ac0ac).uppercase(),
                MARGEN_A + 14f,
                inicioDetalle + 23f,
                10.5f,
                cian,
                arcadeBold,
            )
            lineaHorizontal(MARGEN_A + 8f, DERECHA_A - 8f, inicioDetalle + 32f, opacidad(linea, 0.55f), 1.2f)
            tiempos.forEachIndexed { i, tiempo ->
                val y = primeraFila + ALTO_FILA_A * i
                if (y + ALTO_FILA_A <= pie - 14f) {
                    if (i > 0) lineaHorizontal(MARGEN_A + 10f, DERECHA_A - 10f, y, opacidad(linea, 0.28f))
                    fila(tiempo, i + 1, y, tiempo.id == extremos.mejor?.id, tiempo.id == extremos.peor?.id, descartarExtremos)
                }
            }
            firma(pie)
        }
    }

    override fun fondoTarjeta(alto: Float) {
        caja(RectF(0f, 0f, ANCHO, alto), 0f, fondo)
        if (oscuro) {
            paint.color = opacidad(0xFF000000.toInt(), 0.14f)
            paint.strokeWidth = 1f
            var y = 0f
            while (y < alto) {
                canvas.drawLine(0f, y, ANCHO, y, paint)
                y += 4f
            }
        } else {
            paint.color = opacidad(linea, 0.08f)
            var x = 10f
            while (x < ANCHO) {
                var y = 10f
                while (y < alto) {
                    canvas.drawRect(x, y, x + 2f, y + 2f, paint)
                    y += 18f
                }
                x += 18f
            }
        }
    }

    private fun cabecera(categoria: String, fecha: Long?) {
        val anchoTab = (medir(categoria.uppercase(), 11f, arcadeBold) + 38f).coerceAtMost(130f)
        cajaPixel(RectF(MARGEN_A, 20f, MARGEN_A + anchoTab, 48f), 3.5f, amarillo, sombra, dobleLinea = false)
        dibujoCompose(MARGEN_A + 8f, 26f, 15f, 15f) { drawIconoPuzzle(categoria, Color(textoOscuro), 1.2f, 15f) }
        texto(categoria.uppercase(), MARGEN_A + 27f, 38.5f, 11f, textoOscuro, arcadeBold, maximo = anchoTab - 34f)

        texto("CUVOTIMER", CENTRO_A + 16f, 38f, 15f, tinta, arcadeBold, Paint.Align.CENTER)
        texto(fechaCompartida(fecha), DERECHA_A, 38f, 10f, secundario, mono, Paint.Align.RIGHT, maximo = 135f)
        lineaHorizontal(MARGEN_A, DERECHA_A, ALTO_CABECERA_A - 4f, opacidad(linea, 0.45f), 1.5f)
    }

    private fun resultado(valor: String, color: Int, base: Float) {
        texto(
            valor, CENTRO_A, base, 62f, color, cifras, Paint.Align.CENTER,
            maximo = ANCHO_PANEL_A - 20f, escalaX = ajusteFuente.escalaHorizontal, caracteristicas = "tnum, zero",
        )
    }

    private fun selloPenalizacion(penalizacion: PenalizacionTiempo, tiempo: Tiempo, y: Float) {
        val etiqueta = penalizacion.titulo
        val base = if (tiempo.esDnfDeInspeccion) "" else "(${formatoTiempo(tiempo.tiempo).dropLast(1)})"
        val color = if (penalizacion == PenalizacionTiempo.DNF) rojo else masDos
        val wEtiqueta = medir(etiqueta, 11f, arcadeBold)
        val wBase = if (base.isEmpty()) 0f else 8f + medir(base, 11.5f, mono)
        val wTotal = wEtiqueta + wBase + 20f
        val x = CENTRO_A - wTotal / 2f
        cajaPixel(RectF(x, y, x + wTotal, y + 24f), 3f, panelBg, color, dobleLinea = false)
        texto(etiqueta, x + 10f, y + 16f, 11f, color, arcadeBold)
        if (base.isNotEmpty()) {
            texto(base, x + 16f + wEtiqueta, y + 16f, 11.5f, secundario, mono, caracteristicas = "zero")
        }
    }

    private fun selloMetrica(titulo: String, esRecord: Boolean, y: Float) {
        val etiqueta = context.getString(R.string.compartir_record_personal).uppercase()
        val wTitulo = medir(titulo.uppercase(), 11f, arcadeBold)
        val wRecord = if (esRecord) medir(etiqueta, 10.5f, arcadeBold) + 18f else 0f
        val wTotal = wTitulo + wRecord + 24f
        val x = CENTRO_A - wTotal / 2f
        val colorPill = if (esRecord) verde else panelBg
        val colorTxt = if (esRecord) textoOscuro else cian
        cajaPixel(RectF(x, y, x + wTotal, y + 25f), 3f, colorPill, if (esRecord) sombra else linea, dobleLinea = false)
        texto(titulo.uppercase(), x + 12f, y + 16.5f, 11f, colorTxt, arcadeBold)
        if (esRecord) {
            estrella(x + 21f + wTitulo, y + 12.5f, textoOscuro, 8f)
            texto(etiqueta, x + 30f + wTitulo, y + 16.5f, 10.5f, textoOscuro, arcadeBold)
        }
    }

    private fun fila(tiempo: Tiempo, numero: Int, y: Float, esMejor: Boolean, esPeor: Boolean, descartar: Boolean) {
        val base = valorIndividual(tiempo)
        val valor = if (descartar && (esMejor || esPeor)) "($base)" else base
        val colorValor = when {
            descartar && esMejor -> verde
            descartar && esPeor -> rojo
            tiempo.penalizacion == PenalizacionTiempo.DNF -> rojo
            tiempo.penalizacion == PenalizacionTiempo.MAS_DOS -> masDos
            else -> tinta
        }
        val tag = when {
            descartar && esMejor -> "BEST"
            descartar && esPeor -> "WORST"
            tiempo.penalizacion == PenalizacionTiempo.MAS_DOS -> "+2"
            else -> null
        }
        val baseline = y + 22f
        texto("#$numero", MARGEN_A + 14f, baseline, 11f, secundario, mono, caracteristicas = "tnum")
        texto(valor, MARGEN_A + 54f, baseline, 14f, colorValor, monoBold, caracteristicas = "tnum, zero")
        if (tag != null) {
            texto(tag, DERECHA_A - 14f, baseline, 10f, colorValor, arcadeBold, Paint.Align.RIGHT)
        }
    }

    private fun firma(y: Float) {
        lineaHorizontal(MARGEN_A, DERECHA_A, y, opacidad(linea, 0.45f), 1.5f)
        texto("CUVOTIMER · ARCADE EDITION", CENTRO_A, y + 25f, 10f, secundario, arcadeBold, Paint.Align.CENTER)
    }

    private fun crearPathPixel(r: RectF, p: Float): Path = Path().apply {
        val p2 = p * 2f
        moveTo(r.left + p2, r.top)
        lineTo(r.right - p2, r.top)
        lineTo(r.right - p2, r.top + p)
        lineTo(r.right - p, r.top + p)
        lineTo(r.right - p, r.top + p2)
        lineTo(r.right, r.top + p2)
        lineTo(r.right, r.bottom - p2)
        lineTo(r.right - p, r.bottom - p2)
        lineTo(r.right - p, r.bottom - p)
        lineTo(r.right - p2, r.bottom - p)
        lineTo(r.right - p2, r.bottom)
        lineTo(r.left + p2, r.bottom)
        lineTo(r.left + p2, r.bottom - p)
        lineTo(r.left + p, r.bottom - p)
        lineTo(r.left + p, r.bottom - p2)
        lineTo(r.left, r.bottom - p2)
        lineTo(r.left, r.top + p2)
        lineTo(r.left + p, r.top + p2)
        lineTo(r.left + p, r.top + p)
        lineTo(r.left + p2, r.top + p)
        close()
    }

    private fun cajaPixel(rect: RectF, paso: Float, fondoColor: Int, bordeColor: Int, dobleLinea: Boolean) {
        val shadowRect = RectF(rect.left + 2.5f, rect.top + 3.5f, rect.right + 2.5f, rect.bottom + 3.5f)
        paint.style = Paint.Style.FILL
        paint.color = sombra
        canvas.drawPath(crearPathPixel(shadowRect, paso), paint)

        val mainPath = crearPathPixel(rect, paso)
        paint.color = fondoColor
        canvas.drawPath(mainPath, paint)

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        paint.color = bordeColor
        canvas.drawPath(mainPath, paint)

        if (dobleLinea) {
            val innerRect = RectF(rect.left + 4.5f, rect.top + 4.5f, rect.right - 4.5f, rect.bottom - 4.5f)
            paint.strokeWidth = 1.1f
            paint.color = opacidad(bordeColor, 0.36f)
            canvas.drawPath(crearPathPixel(innerRect, paso * 0.72f), paint)
        }
        paint.style = Paint.Style.FILL
    }

    private fun lineaHorizontal(x1: Float, x2: Float, y: Float, color: Int, grosor: Float = 1f) {
        paint.color = color
        paint.strokeWidth = grosor
        canvas.drawLine(x1, y, x2, y, paint)
    }
}
