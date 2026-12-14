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
import org.example.project.ui.icons.drawIconoPuzzle
import org.example.project.ui.icons.estadoDiagrama
import org.example.project.ui.terminal.terminalDivisorSuave
import org.example.project.ui.terminal.terminalElevado
import org.example.project.ui.terminal.terminalOro

private const val MARGEN_X = 24f
private const val DERECHA_T = ANCHO - MARGEN_X
private const val ANCHO_PANEL = DERECHA_T - MARGEN_X
private const val CENTRO_T = ANCHO / 2f
private const val ALTO_TAB_BAR = 44f
private const val INICIO_CONTENIDO = ALTO_TAB_BAR
private const val ALTO_FILA_T = 38f
private const val ALTO_FOOTER_T = 46f

internal class TarjetaTerminal(
    context: Context,
    tema: TemaVisual,
    private val ajusteFuente: FuenteTimerAjuste,
) : LienzoTarjeta(context) {
    private val oscuro = tema.esOscuro
    private val fondo = tema.fondo.toArgb()
    private val superficie = tema.superficie.toArgb()
    private val elevado = tema.terminalElevado.toArgb()
    private val linea = tema.linea.toArgb()
    private val divisor = tema.terminalDivisorSuave.toArgb()
    private val tinta = tema.texto.toArgb()
    private val secundario = tema.textoSecundario.toArgb()
    private val acento = tema.acento.toArgb()
    private val oro = tema.terminalOro.toArgb()
    private val mejor = tema.colorMejor.toArgb()
    private val peor = tema.colorPeligro.toArgb()
    private val masDos = tema.colorMasDos.toArgb()

    private val mono = fuente(R.font.jetbrains_mono_medium)
    private val monoBold = fuente(R.font.jetbrains_mono_bold)
    private val cifras = if (ajusteFuente == FuenteTimerAjuste.PREDETERMINADO) monoBold else fuenteTimer(context, ajusteFuente)

    fun individual(tiempo: Tiempo, categoria: String): Bitmap {
        val mezcla = tiempo.scramble.trim()
        val layout = mezcla.takeIf { it.isNotEmpty() }?.let { layoutScramble(it, ANCHO_PANEL - 28f, tinta, mono) }
        val diagrama = if (layout != null) estadoDiagrama(mezcla, categoria) else null
        val altoDiagrama = if (diagrama == null) 0f else 172f
        val penalizacion = tiempo.penalizacion.takeUnless { it == PenalizacionTiempo.NINGUNA }
        val dnf = penalizacion == PenalizacionTiempo.DNF
        val altoHero = if (penalizacion != null) 148f else 128f
        val inicioDetalle = INICIO_CONTENIDO + altoHero + 16f
        val altoTextoRaw = layout?.let { it.height / ESCALA } ?: 0f
        val altoPanelRaw = if (layout == null) 0f else 42f + altoDiagrama + (if (diagrama == null) 12f else 22f) + altoTextoRaw + 16f
        val pie = (inicioDetalle + altoPanelRaw + 18f).coerceAtMost(920f - ALTO_FOOTER_T)

        return renderizar(pie + ALTO_FOOTER_T) {
            cabecera(categoria, tiempo.fechaEpochMillis)
            val colorValor = when (penalizacion) {
                PenalizacionTiempo.DNF -> peor
                PenalizacionTiempo.MAS_DOS -> masDos
                PenalizacionTiempo.NINGUNA, null -> tinta
            }
            val valorBase = if (dnf) "DNF" else valorIndividual(tiempo)
            resultado(valorBase, colorValor, INICIO_CONTENIDO + if (penalizacion != null) 80f else 88f)
            if (penalizacion != null) {
                selloPenalizacion(penalizacion, tiempo, INICIO_CONTENIDO + 98f)
            }
            if (layout != null) {
                val fondoPanel = RectF(MARGEN_X, inicioDetalle, DERECHA_T, pie - 18f)
                caja(fondoPanel, 0f, superficie, linea)
                caja(RectF(MARGEN_X, inicioDetalle, DERECHA_T, inicioDetalle + 32f), 0f, elevado, linea)
                caja(RectF(MARGEN_X, inicioDetalle + 9f, MARGEN_X + 3f, inicioDetalle + 23f), 0f, acento)
                texto(context.getString(R.string.practica_scramble_8a789).uppercase(), MARGEN_X + 12f, inicioDetalle + 20f, 11f, tinta, monoBold, espaciado = 0.8f)

                if (diagrama != null) {
                    dibujarDiagrama(
                        diagrama,
                        MARGEN_X + (ANCHO_PANEL - 220f) / 2f,
                        inicioDetalle + 42f,
                        220f,
                        156f,
                        oscuro,
                        opacidadCubo = if (oscuro) 0.90f else 0.78f,
                        opacidadBordeCubo = 0.28f,
                    )
                    lineaHorizontal(MARGEN_X, DERECHA_T, inicioDetalle + 42f + altoDiagrama, divisor)
                }
                val arribaTexto = inicioDetalle + 42f + altoDiagrama + if (diagrama == null) 8f else 12f
                canvas.save()
                canvas.clipRect(MARGEN_X + 10f, arribaTexto, DERECHA_T - 10f, pie - 24f)
                dibujarScramble(layout, MARGEN_X + 14f, arribaTexto)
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
        val altoHero = 152f
        val inicioDetalle = INICIO_CONTENIDO + altoHero + 14f
        val primeraFila = inicioDetalle + 38f
        val fin = primeraFila + ALTO_FILA_T * tiempos.size + 4f
        val pie = (fin + 18f).coerceAtMost(920f - ALTO_FOOTER_T)

        return renderizar(pie + ALTO_FOOTER_T) {
            cabecera(categoria, tiempos.lastOrNull()?.fechaEpochMillis)
            selloMetrica(titulo, esRecord, INICIO_CONTENIDO + 20f)
            val colorHero = when {
                valor == "DNF" -> peor
                esRecord -> mejor
                else -> tinta
            }
            resultado(valor, colorHero, INICIO_CONTENIDO + 112f)
            caja(RectF(MARGEN_X, inicioDetalle, DERECHA_T, pie - 18f), 0f, superficie, linea)
            caja(RectF(MARGEN_X, inicioDetalle, DERECHA_T, inicioDetalle + 32f), 0f, elevado, linea)
            caja(RectF(MARGEN_X, inicioDetalle + 9f, MARGEN_X + 3f, inicioDetalle + 23f), 0f, oro)
            texto(context.getString(R.string.practica_tiempos_ac0ac).uppercase(), MARGEN_X + 12f, inicioDetalle + 20f, 11f, tinta, monoBold, espaciado = 0.8f)

            tiempos.forEachIndexed { i, tiempo ->
                val y = primeraFila + ALTO_FILA_T * i
                if (y + ALTO_FILA_T <= pie - 14f) {
                    if (i > 0) lineaHorizontal(MARGEN_X, DERECHA_T, y, divisor)
                    fila(tiempo, i + 1, y, tiempo.id == extremos.mejor?.id, tiempo.id == extremos.peor?.id, descartarExtremos)
                }
            }
            firma(pie)
        }
    }

    override fun fondoTarjeta(alto: Float) {
        caja(RectF(0f, 0f, ANCHO, alto), 0f, fondo, linea)
    }

    private fun cabecera(categoria: String, fecha: Long?) {
        caja(RectF(0f, 0f, ANCHO, ALTO_TAB_BAR), 0f, superficie, linea)
        val anchoTab = (medir(categoria, 12.5f, monoBold) + 46f).coerceAtMost(190f)
        caja(RectF(0f, 0f, anchoTab, ALTO_TAB_BAR), 0f, fondo)
        caja(RectF(0f, 0f, anchoTab, 2.5f), 0f, acento)
        lineaVertical(anchoTab, 0f, ALTO_TAB_BAR, linea)
        dibujoCompose(12f, 14f, 16f, 16f) { drawIconoPuzzle(categoria, Color(oro), 1.2f, 16f) }
        texto(categoria, 34f, 26.5f, 12.5f, oro, monoBold, maximo = anchoTab - 42f)
        texto(fechaCompartida(fecha), DERECHA_T, 26f, 11f, secundario, mono, Paint.Align.RIGHT, maximo = DERECHA_T - anchoTab - 16f)
    }

    private fun resultado(valor: String, color: Int, base: Float) {
        texto(
            valor, CENTRO_T, base, 64f, color, cifras, Paint.Align.CENTER,
            maximo = ANCHO_PANEL - 20f, escalaX = ajusteFuente.escalaHorizontal, caracteristicas = "tnum, zero",
        )
    }

    private fun selloPenalizacion(penalizacion: PenalizacionTiempo, tiempo: Tiempo, y: Float) {
        val etiqueta = penalizacion.titulo
        val base = if (tiempo.esDnfDeInspeccion) "" else "(${formatoTiempo(tiempo.tiempo).dropLast(1)})"
        val color = if (penalizacion == PenalizacionTiempo.DNF) peor else masDos
        val wEtiqueta = medir(etiqueta, 11.5f, monoBold)
        val wBase = if (base.isEmpty()) 0f else 8f + medir(base, 11.5f, mono)
        val wTotal = wEtiqueta + wBase + 18f
        val x = CENTRO_T - wTotal / 2f
        caja(RectF(x, y, x + wTotal, y + 24f), 0f, opacidad(color, 0.14f), opacidad(color, 0.65f))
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
        val x = CENTRO_T - wTotal / 2f
        val colorBorde = if (esRecord) mejor else acento
        caja(RectF(x, y, x + wTotal, y + 24f), 0f, superficie, colorBorde)
        texto(titulo, x + 11f, y + 16f, 11.5f, if (esRecord) mejor else acento, monoBold)
        if (esRecord) {
            estrella(x + 20f + wTitulo, y + 12f, mejor, 8.5f)
            texto(etiqueta, x + 29f + wTitulo, y + 16f, 11.5f, mejor, monoBold)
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
        val baseline = y + 23f
        texto("#$numero", MARGEN_X + 12f, baseline, 11.5f, secundario, mono, caracteristicas = "tnum")
        texto(valor, MARGEN_X + 52f, baseline, 14f, colorValor, monoBold, caracteristicas = "tnum, zero")
        if (tag != null) {
            texto(tag, DERECHA_T - 12f, baseline, 10.5f, colorValor, monoBold, Paint.Align.RIGHT)
        }
    }

    private fun firma(y: Float) {
        caja(RectF(0f, y, ANCHO, y + ALTO_FOOTER_T), 0f, superficie, linea)
        texto("CuvoTimer", MARGEN_X, y + 27f, 12.5f, acento, monoBold)
    }

    private fun lineaHorizontal(x1: Float, x2: Float, y: Float, color: Int) {
        paint.color = color
        paint.strokeWidth = 1f
        canvas.drawLine(x1, y, x2, y, paint)
    }

    private fun lineaVertical(x: Float, y1: Float, y2: Float, color: Int) {
        paint.color = color
        paint.strokeWidth = 1f
        canvas.drawLine(x, y1, x, y2, paint)
    }
}
