package org.example.project.ui.compartir

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Paint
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
import org.example.project.ui.diario.diarioBermellon
import org.example.project.ui.diario.diarioCobalto
import org.example.project.ui.diario.diarioEsmeralda
import org.example.project.ui.diario.diarioOcre
import org.example.project.ui.diario.diarioReglaSuave
import org.example.project.ui.diario.diarioTextoSobreTinta
import org.example.project.ui.icons.drawIconoPuzzle
import org.example.project.ui.icons.estadoDiagrama

private const val MARGEN_D = 24f
private const val DERECHA_D = ANCHO - MARGEN_D
private const val ANCHO_PANEL_D = DERECHA_D - MARGEN_D
private const val CENTRO_D = ANCHO / 2f
private const val ALTO_CABECERA_D = 70f
private const val ALTO_FILA_D = 36f
private const val ALTO_FOOTER_D = 42f

internal class TarjetaDiario(
    context: Context,
    tema: TemaVisual,
    private val ajusteFuente: FuenteTimerAjuste,
) : LienzoTarjeta(context) {
    private val oscuro = tema.esOscuro
    private val fondo = tema.fondo.toArgb()
    private val superficie = tema.superficie.toArgb()
    private val linea = tema.linea.toArgb()
    private val reglaSuave = tema.diarioReglaSuave.toArgb()
    private val tinta = tema.texto.toArgb()
    private val secundario = tema.textoSecundario.toArgb()
    private val bermellon = tema.diarioBermellon.toArgb()
    private val ocre = tema.diarioOcre.toArgb()
    private val esmeralda = tema.diarioEsmeralda.toArgb()
    private val cobalto = tema.diarioCobalto.toArgb()
    private val textoSobreTinta = tema.diarioTextoSobreTinta.toArgb()
    private val mejor = tema.colorMejor.toArgb()
    private val peor = tema.colorPeligro.toArgb()
    private val masDos = tema.colorMasDos.toArgb()

    private val mono = fuente(R.font.jetbrains_mono_medium)
    private val monoBold = fuente(R.font.jetbrains_mono_bold)
    private val serifBold: Typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
    private val cifras: Typeface =
        if (ajusteFuente == FuenteTimerAjuste.PREDETERMINADO) serifBold else fuenteTimer(context, ajusteFuente)

    fun individual(tiempo: Tiempo, categoria: String): Bitmap {
        val mezcla = tiempo.scramble.trim()
        val layout = mezcla.takeIf { it.isNotEmpty() }?.let { layoutScramble(it, ANCHO_PANEL_D - 28f, tinta, mono) }
        val diagrama = if (layout != null) estadoDiagrama(mezcla, categoria) else null
        val altoDiagrama = if (diagrama == null) 0f else 170f
        val penalizacion = tiempo.penalizacion.takeUnless { it == PenalizacionTiempo.NINGUNA }
        val dnf = penalizacion == PenalizacionTiempo.DNF
        val altoHero = if (penalizacion != null) 144f else 124f
        val inicioDetalle = ALTO_CABECERA_D + altoHero + 14f
        val altoTextoRaw = layout?.let { it.height / ESCALA } ?: 0f
        val altoPanelRaw = if (layout == null) 0f else 42f + altoDiagrama + (if (diagrama == null) 12f else 20f) + altoTextoRaw + 16f
        val pie = (inicioDetalle + altoPanelRaw + 18f).coerceAtMost(920f - ALTO_FOOTER_D)

        return renderizar(pie + ALTO_FOOTER_D) {
            cabecera(categoria, tiempo.fechaEpochMillis)
            val colorValor = when (penalizacion) {
                PenalizacionTiempo.DNF -> peor
                PenalizacionTiempo.MAS_DOS -> masDos
                PenalizacionTiempo.NINGUNA, null -> tinta
            }
            val valorBase = if (dnf) "DNF" else valorIndividual(tiempo)
            resultado(valorBase, colorValor, ALTO_CABECERA_D + if (penalizacion != null) 78f else 86f)
            if (penalizacion != null) {
                selloPenalizacion(penalizacion, tiempo, ALTO_CABECERA_D + 96f)
            }
            if (layout != null) {
                val fondoPanel = RectF(MARGEN_D, inicioDetalle, DERECHA_D, pie - 16f)
                // Halftone-tinted offset shadow behind the clipping box
                caja(RectF(fondoPanel.left + 4f, fondoPanel.top + 4f, fondoPanel.right + 4f, fondoPanel.bottom + 4f), 8f, opacidad(linea, 0.22f))
                caja(fondoPanel, 8f, superficie, linea, grosor = 1.5f)
                caja(RectF(MARGEN_D, inicioDetalle, DERECHA_D, inicioDetalle + 30f), 0f, cobalto)
                lineaHorizontal(MARGEN_D, DERECHA_D, inicioDetalle + 30f, linea, 1.2f)
                texto(
                    context.getString(R.string.practica_scramble_8a789).uppercase(),
                    MARGEN_D + 12f,
                    inicioDetalle + 19.5f,
                    11f,
                    textoSobreTinta,
                    monoBold,
                    espaciado = 0.8f,
                )
                if (diagrama != null) {
                    dibujarDiagrama(
                        diagrama,
                        MARGEN_D + (ANCHO_PANEL_D - 220f) / 2f,
                        inicioDetalle + 40f,
                        220f,
                        154f,
                        oscuro,
                        opacidadCubo = if (oscuro) 0.90f else 0.85f,
                        opacidadBordeCubo = 0.30f,
                    )
                    lineaHorizontal(MARGEN_D, DERECHA_D, inicioDetalle + 40f + altoDiagrama, reglaSuave)
                }
                val arribaTexto = inicioDetalle + 40f + altoDiagrama + if (diagrama == null) 8f else 12f
                canvas.save()
                canvas.clipRect(MARGEN_D + 10f, arribaTexto, DERECHA_D - 10f, pie - 22f)
                dibujarScramble(layout, MARGEN_D + 14f, arribaTexto)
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
        val inicioDetalle = ALTO_CABECERA_D + altoHero + 12f
        val primeraFila = inicioDetalle + 36f
        val fin = primeraFila + ALTO_FILA_D * tiempos.size + 4f
        val pie = (fin + 18f).coerceAtMost(920f - ALTO_FOOTER_D)

        return renderizar(pie + ALTO_FOOTER_D) {
            cabecera(categoria, tiempos.lastOrNull()?.fechaEpochMillis)
            selloMetrica(titulo, esRecord, ALTO_CABECERA_D + 18f)
            val colorHero = when {
                valor == "DNF" -> peor
                esRecord -> mejor
                else -> tinta
            }
            resultado(valor, colorHero, ALTO_CABECERA_D + 108f)
            val panel = RectF(MARGEN_D, inicioDetalle, DERECHA_D, pie - 16f)
            caja(RectF(panel.left + 4f, panel.top + 4f, panel.right + 4f, panel.bottom + 4f), 8f, opacidad(linea, 0.22f))
            caja(panel, 8f, superficie, linea, grosor = 1.5f)
            caja(RectF(MARGEN_D, inicioDetalle, DERECHA_D, inicioDetalle + 30f), 0f, cobalto)
            lineaHorizontal(MARGEN_D, DERECHA_D, inicioDetalle + 30f, linea, 1.2f)
            texto(
                context.getString(R.string.practica_tiempos_ac0ac).uppercase(),
                MARGEN_D + 12f,
                inicioDetalle + 19.5f,
                11f,
                textoSobreTinta,
                monoBold,
                espaciado = 0.8f,
            )
            tiempos.forEachIndexed { i, tiempo ->
                val y = primeraFila + ALTO_FILA_D * i
                if (y + ALTO_FILA_D <= pie - 14f) {
                    if (i > 0) lineaHorizontal(MARGEN_D, DERECHA_D, y, reglaSuave)
                    fila(tiempo, i + 1, y, tiempo.id == extremos.mejor?.id, tiempo.id == extremos.peor?.id, descartarExtremos)
                }
            }
            firma(pie)
        }
    }

    override fun fondoTarjeta(alto: Float) {
        caja(RectF(0f, 0f, ANCHO, alto), 0f, fondo)
        // Subtle 3-column newsprint hairlines
        val col1 = ANCHO / 3f
        val col2 = (ANCHO * 2f) / 3f
        lineaVertical(col1, 0f, alto, opacidad(reglaSuave, 0.45f))
        lineaVertical(col2, 0f, alto, opacidad(reglaSuave, 0.45f))
        // Subtle paper flecks
        paint.color = opacidad(linea, if (oscuro) 0.06f else 0.04f)
        var y = 18f
        var x = 14f
        while (y < alto) {
            canvas.drawCircle(x, y, 0.8f, paint)
            x = (x + 53f) % (ANCHO - 16f) + 8f
            y += 27f
        }
    }

    private fun cabecera(categoria: String, fecha: Long?) {
        // Double-rule masthead
        lineaHorizontal(MARGEN_D, DERECHA_D, 14f, linea, 1.8f)
        lineaHorizontal(MARGEN_D, DERECHA_D, 18f, linea, 0.8f)

        // Category stamp badge on the left
        val anchoTab = (medir(categoria, 11.5f, monoBold) + 38f).coerceAtMost(130f)
        caja(RectF(MARGEN_D, 25f, MARGEN_D + anchoTab, 51f), 6f, bermellon, linea, grosor = 1.2f)
        dibujoCompose(MARGEN_D + 8f, 30f, 15f, 15f) { drawIconoPuzzle(categoria, Color(textoSobreTinta), 1.2f, 15f) }
        texto(categoria, MARGEN_D + 27f, 42f, 11.5f, textoSobreTinta, monoBold, maximo = anchoTab - 34f)

        // Masthead title & date
        texto("CUVOTIMER", CENTRO_D + 16f, 41f, 16f, tinta, serifBold, Paint.Align.CENTER, espaciado = 1.2f)
        texto(fechaCompartida(fecha), DERECHA_D, 41f, 10f, secundario, mono, Paint.Align.RIGHT, maximo = 135f)

        // 4-color CMYK press registration strip
        val anchoBarra = (ANCHO_PANEL_D - 24f) / 4f
        val colores = intArrayOf(bermellon, ocre, esmeralda, cobalto)
        val yReg = 58f
        colores.forEachIndexed { idx, color ->
            val left = MARGEN_D + idx * (anchoBarra + 8f)
            caja(RectF(left, yReg, left + anchoBarra, yReg + 3.5f), 2f, color)
        }
        lineaHorizontal(MARGEN_D, DERECHA_D, ALTO_CABECERA_D - 2f, reglaSuave, 1f)
    }

    private fun resultado(valor: String, color: Int, base: Float) {
        texto(
            valor, CENTRO_D, base, 64f, color, cifras, Paint.Align.CENTER,
            maximo = ANCHO_PANEL_D - 20f, escalaX = ajusteFuente.escalaHorizontal, caracteristicas = "tnum, zero",
        )
    }

    private fun selloPenalizacion(penalizacion: PenalizacionTiempo, tiempo: Tiempo, y: Float) {
        val etiqueta = penalizacion.titulo
        val base = if (tiempo.esDnfDeInspeccion) "" else "(${formatoTiempo(tiempo.tiempo).dropLast(1)})"
        val color = if (penalizacion == PenalizacionTiempo.DNF) peor else masDos
        val wEtiqueta = medir(etiqueta, 11.5f, monoBold)
        val wBase = if (base.isEmpty()) 0f else 8f + medir(base, 11.5f, mono)
        val wTotal = wEtiqueta + wBase + 18f
        val x = CENTRO_D - wTotal / 2f
        caja(RectF(x, y, x + wTotal, y + 24f), 6f, opacidad(color, 0.14f), linea, grosor = 1.2f)
        texto(etiqueta, x + 9f, y + 16f, 11.5f, color, monoBold)
        if (base.isNotEmpty()) {
            texto(base, x + 15f + wEtiqueta, y + 16f, 11.5f, secundario, mono, caracteristicas = "zero")
        }
    }

    private fun selloMetrica(titulo: String, esRecord: Boolean, y: Float) {
        val etiqueta = context.getString(R.string.compartir_record_personal)
        val wTitulo = medir(titulo, 11.5f, monoBold)
        val wRecord = if (esRecord) medir(etiqueta, 11.5f, monoBold) + 18f else 0f
        val wTotal = wTitulo + wRecord + 22f
        val x = CENTRO_D - wTotal / 2f
        val colorPill = if (esRecord) esmeralda else superficie
        val colorTxt = if (esRecord) textoSobreTinta else tinta
        caja(RectF(x, y, x + wTotal, y + 24f), 6f, colorPill, linea, grosor = 1.2f)
        texto(titulo, x + 11f, y + 16f, 11.5f, colorTxt, monoBold)
        if (esRecord) {
            estrella(x + 20f + wTitulo, y + 12f, textoSobreTinta, 8.5f)
            texto(etiqueta, x + 29f + wTitulo, y + 16f, 11.5f, textoSobreTinta, monoBold)
        }
    }

    private fun fila(tiempo: Tiempo, numero: Int, y: Float, esMejor: Boolean, esPeor: Boolean, descartar: Boolean) {
        val base = valorIndividual(tiempo)
        val valor = if (descartar && (esMejor || esPeor)) "($base)" else base
        val colorValor = when {
            descartar && esMejor -> mejor
            descartar && esPeor -> peor
            tiempo.penalizacion == PenalizacionTiempo.DNF -> peor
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
        texto("#$numero", MARGEN_D + 12f, baseline, 11.5f, secundario, mono, caracteristicas = "tnum")
        texto(valor, MARGEN_D + 52f, baseline, 14f, colorValor, serifBold, caracteristicas = "tnum, zero")
        if (tag != null) {
            texto(tag, DERECHA_D - 12f, baseline, 10.5f, colorValor, monoBold, Paint.Align.RIGHT)
        }
    }

    private fun firma(y: Float) {
        lineaHorizontal(MARGEN_D, DERECHA_D, y, linea, 1.2f)
        texto("CUVOTIMER · EDICIÓN PRENSA", CENTRO_D, y + 25f, 10.5f, secundario, monoBold, Paint.Align.CENTER, espaciado = 1.0f)
    }

    private fun lineaHorizontal(x1: Float, x2: Float, y: Float, color: Int, grosor: Float = 1f) {
        paint.color = color
        paint.strokeWidth = grosor
        canvas.drawLine(x1, y, x2, y, paint)
    }

    private fun lineaVertical(x: Float, y1: Float, y2: Float, color: Int, grosor: Float = 1f) {
        paint.color = color
        paint.strokeWidth = grosor
        canvas.drawLine(x, y1, x, y2, paint)
    }
}
