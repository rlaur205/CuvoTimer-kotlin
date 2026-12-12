package org.example.project.ui.compartir

import android.content.Context
import android.graphics.Bitmap
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import org.example.project.R
import org.example.project.domain.exportacion.extremosParaCompartir
import org.example.project.domain.formatoTiempo
import org.example.project.model.PenalizacionTiempo
import org.example.project.model.Tiempo
import org.example.project.theme.TemaVisual
import org.example.project.ui.icons.drawIconoPuzzle
import org.example.project.ui.icons.estadoDiagrama

private const val IZQUIERDA = 40f
private const val DERECHA = ANCHO - IZQUIERDA
private const val INICIO_BANNER = 86f
private const val ALTO_FILA = 42f
private const val PASO_FILA = ALTO_FILA + 8f

internal class TarjetaRetro(context: Context, tema: TemaVisual) : LienzoTarjeta(context) {
    private val oscuro = tema.esOscuro
    private val fondo = tema.fondo.toArgb()
    private val papel = tema.superficie.toArgb()
    private val colorTexto = tema.texto.toArgb()
    private val linea = tema.linea.toArgb()
    private val sombra = tema.sombraBrutal.toArgb()
    private val tinta = tema.retroTintaOscura.toArgb()
    private val secundario = if (oscuro) 0xFFC3C3C3.toInt() else 0xFF53574F.toInt()
    private val lavanda = tema.retroLila.toArgb()
    private val amarillo = tema.retroAmarillo.toArgb()
    private val naranja = tema.retroNaranja.toArgb()
    private val coral = tema.retroCoral.toArgb()
    private val menta = tema.retroMenta.toArgb()
    private val lima = tema.retroLima.toArgb()
    private val monoMedia = fuente(R.font.jetbrains_mono_medium)
    private val monoSeminegrita = fuente(R.font.jetbrains_mono_semibold)
    private val monoNegrita = fuente(R.font.jetbrains_mono_bold)
    private val monoPesada = fuente(R.font.jetbrains_mono_extrabold)
    private val marca = Typeface.create("sans-serif-black", Typeface.NORMAL)
    private val guiones = DashPathEffect(floatArrayOf(5f, 4f), 0f)

    fun individual(tiempo: Tiempo, categoria: String): Bitmap {
        val scramble = tiempo.scramble.trim()
        val layout = scramble.takeIf { it.isNotEmpty() }?.let { layoutScramble(it, 312f, colorTexto, monoMedia) }
        val diagrama = if (layout != null) estadoDiagrama(scramble, categoria) else null
        val hayPenalizacion = tiempo.penalizacion != PenalizacionTiempo.NINGUNA
        val finBanner = 192f + if (hayPenalizacion) 30f else 0f
        val colorBanner = when (tiempo.penalizacion) {
            PenalizacionTiempo.DNF -> coral
            PenalizacionTiempo.MAS_DOS -> naranja
            PenalizacionTiempo.NINGUNA -> amarillo
        }
        val inicioCaja = finBanner + 50.4f
        val altoDiagrama = if (diagrama != null) 204.4f else 0f
        val finCaja = inicioCaja + altoDiagrama + 26.4f + (layout?.height ?: 0) / ESCALA
        val pie = if (layout == null) finBanner + 18f else finCaja + 18f

        return renderizar(pie + 91.4f) {
            cabecera(categoria, tiempo.fechaEpochMillis)
            cajaConSombra(RectF(IZQUIERDA, INICIO_BANNER, DERECHA, finBanner), 16f, colorBanner, 1.8f, 3.5f)
            resultado(valorIndividual(tiempo), 161f, 62f)
            if (hayPenalizacion) selloPenalizacion(tiempo, 180f)
            if (layout != null) {
                selloSeccion(mayusculas(context.getString(R.string.practica_scramble_aaead)), finBanner + 18f)
                caja(RectF(IZQUIERDA, inicioCaja, DERECHA, finCaja), 14f,
                    if (oscuro) 0xFF0F0F0F.toInt() else fondo, linea, 1.6f)
                if (diagrama != null) {
                    dibujarDiagrama(
                        diagrama, 54f, inicioCaja + 14f, 312f, 175f, oscuro,
                        opacidadCubo = .90f, opacidadBordeCubo = .52f,
                    )
                    lineaPunteada(inicioCaja + 203f)
                }
                dibujarScramble(layout, 54f, inicioCaja + altoDiagrama + 14f)
            }
            pieTalon(pie)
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
        val primeraFila = 283.2f
        val finLista = primeraFila + tiempos.size * PASO_FILA - 8f
        val pie = finLista + 18f
        return renderizar(pie + 91.4f) {
            cabecera(categoria, tiempos.lastOrNull()?.fechaEpochMillis)
            cajaConSombra(RectF(IZQUIERDA, INICIO_BANNER, DERECHA, 232.8f), 16f,
                if (valor == "DNF") coral else amarillo, 1.8f, 3.5f)
            sellosPromedio(mayusculas(titulo), esRecord)
            resultado(valor, 199.4f, 64f)
            selloSeccion(mayusculas(context.getString(R.string.practica_tiempos_ac0ac)), 250.8f)
            tiempos.forEachIndexed { indice, tiempo ->
                fila(
                    tiempo, indice + 1, primeraFila + indice * PASO_FILA,
                    tiempo.id == extremos.mejor?.id, tiempo.id == extremos.peor?.id, descartarExtremos,
                )
            }
            pieTalon(pie)
        }
    }

    override fun fondoTarjeta(alto: Float) {
        canvas.drawColor(fondo)
        paint.color = opacidad(linea, if (oscuro) .16f else .11f)
        var y = 7f
        var xInicial = 0f
        while (y < alto) {
            var x = xInicial
            while (x < ANCHO) {
                canvas.drawCircle(x, y, 1.4f, paint)
                x += 14f
            }
            xInicial = 7f - xInicial
            y += 14f
        }
        cajaConSombra(RectF(20f, 20f, ANCHO - 20f, alto - 20f), 20f, papel, 2f, 5f)
    }

    private fun cabecera(categoria: String, fecha: Long?) {
        val nombre = mayusculas(categoria)
        val fechaFormateada = fechaCompartida(fecha)
        val espacioFecha = medir(fechaFormateada, 11.5f, monoSeminegrita).coerceAtMost(205f)
        val ancho = (42f + medir(nombre, 12f, monoPesada) * 1.04f).coerceAtMost(DERECHA - IZQUIERDA - espacioFecha - 8f)
        cajaConSombra(RectF(IZQUIERDA, 40f, IZQUIERDA + ancho, 68f), 9f, lavanda, 1.6f, 2f)
        dibujoCompose(50f, 46f, 16f, 16f) { drawIconoPuzzle(categoria, Color(tinta), 1.35f, 16f) }
        texto(nombre, 72f, 58.3f, 12f, tinta, monoPesada, maximo = ancho - 42f, escalaX = 1.04f)
        texto(fechaFormateada, DERECHA, 58.4f, 11.5f, secundario, monoSeminegrita, Paint.Align.RIGHT,
            maximo = DERECHA - IZQUIERDA - ancho - 8f, escalaX = 1.065f, caracteristicas = "zero")
    }

    private fun resultado(valor: String, base: Float, tamano: Float) {
        canvas.save()
        canvas.scale(1f, .965f, ANCHO / 2, base)
        textoPesado(.65f) {
            texto(valor, ANCHO / 2, base, tamano, tinta, monoPesada, Paint.Align.CENTER,
                maximo = DERECHA - IZQUIERDA - 28f, escalaX = 1.047f, caracteristicas = "zero")
        }
        canvas.restore()
    }

    private fun selloPenalizacion(tiempo: Tiempo, y: Float) {
        val etiqueta = tiempo.penalizacion.titulo
        val original = if (tiempo.esDnfDeInspeccion) "" else "(${formatoTiempo(tiempo.tiempo).dropLast(1)})"
        val anchoEtiqueta = medir(etiqueta, 12f, monoPesada)
        val anchoOriginal = if (original.isEmpty()) 0f else 6f + medir(original, 11.5f, monoNegrita)
        val ancho = 20f + anchoEtiqueta + anchoOriginal
        val x = (ANCHO - ancho) / 2
        canvas.save()
        canvas.rotate(-2f, ANCHO / 2, y + 11f)
        cajaConSombra(RectF(x, y, x + ancho, y + 22f), 7f, if (oscuro) lima else papel, 1.6f, 2f)
        texto(etiqueta, x + 10f, y + 15.4f, 12f, tinta, monoPesada)
        texto(original, x + 16f + anchoEtiqueta, y + 15.4f, 11.5f, tinta, monoNegrita, caracteristicas = "zero")
        canvas.restore()
    }

    private fun sellosPromedio(titulo: String, esRecord: Boolean) {
        val x = IZQUIERDA + 14f
        val y = INICIO_BANNER + 14f
        val ancho = medir(titulo, 12f, monoPesada) + 18f
        caja(RectF(x, y, x + ancho, y + 22.4f), 7f, papel, linea, 1.5f)
        texto(titulo, x + 9f, y + 15.4f, 12f, colorTexto, monoPesada)
        if (esRecord) {
            val inicio = x + ancho + 8f
            val fin = inicio + medir("PB", 12f, monoPesada) + 32f
            canvas.save()
            canvas.rotate(-2f, (inicio + fin) / 2, y + 11.2f)
            cajaConSombra(RectF(inicio, y, fin, y + 22.4f), 7f, lima, 1.5f, 2f)
            estrella(inicio + 14f, y + 11.2f, tinta, 10f)
            texto("PB", inicio + 23f, y + 15.4f, 12f, tinta, monoPesada)
            canvas.restore()
        }
    }

    private fun selloSeccion(etiqueta: String, y: Float) {
        val ancho = medir(etiqueta, 12f, monoPesada) * 1.075f + (etiqueta.length - 1) + 15f
        caja(RectF(IZQUIERDA, y, IZQUIERDA + ancho, y + 22.4f), 7f, menta, linea, 1.6f)
        texto(etiqueta, IZQUIERDA + 7f, y + 15.4f, 12f, tinta, monoPesada, espaciado = 1f, escalaX = 1.075f)
    }

    private fun fila(tiempo: Tiempo, numero: Int, y: Float, esMejor: Boolean, esPeor: Boolean, descartar: Boolean) {
        val extremo = esMejor || esPeor
        val fondoFila = when {
            esMejor -> menta
            esPeor -> coral
            oscuro -> 0xFF141414.toInt()
            else -> fondo
        }
        val color = if (extremo) tinta else colorTexto
        cajaConSombra(RectF(IZQUIERDA, y, DERECHA, y + ALTO_FILA), 12f, fondoFila, 1.6f, 2f)
        caja(RectF(51f, y + 9f, 75f, y + 33f), 6f, papel, linea, 1.3f)
        texto(numero.toString(), 63f, y + 25.3f, 12f, colorTexto, monoPesada, Paint.Align.CENTER)

        val tiempoVisible = valorIndividual(tiempo)
        val valor = if (extremo && descartar) "($tiempoVisible)" else tiempoVisible
        val escalaFila = 1.075f
        textoPesado(.45f) {
            texto(valor, 85f, y + 27.8f, 19f, color, monoPesada, maximo = 153f,
                escalaX = escalaFila, caracteristicas = "zero")
        }
        if (tiempo.penalizacion == PenalizacionTiempo.MAS_DOS) {
            val x = 95f + (medir(valor, 19f, monoPesada) * escalaFila).coerceAtMost(153f)
            val ancho = medir("+2", 10f, monoPesada) + 10f
            caja(RectF(x, y + 13f, x + ancho, y + 29f), 5f, naranja, linea, 1.2f)
            texto("+2", x + ancho / 2, y + 24.6f, 10f, tinta, monoPesada, Paint.Align.CENTER)
        }
        if (extremo) {
            val etiqueta = mayusculas(context.getString(if (esMejor) R.string.practica_mejor_d802d else R.string.practica_peor_ea991))
            val fin = DERECHA - 11f
            val ancho = medir(etiqueta, 10.5f, monoPesada) * 1.06f + if (esMejor) 28f else 14f
            val inicio = fin - ancho
            caja(RectF(inicio, y + 11f, fin, y + 31f), 6f, if (esMejor) lima else papel, linea, 1.3f)
            if (esMejor) estrella(inicio + 12.7f, y + 21f, tinta, 11f)
            val colorEtiqueta = if (esMejor) tinta else colorTexto
            texto(etiqueta, fin - 7f, y + 24.6f, 10.5f, colorEtiqueta, monoPesada, Paint.Align.RIGHT, escalaX = 1.06f)
        }
    }

    private fun pieTalon(y: Float) {
        lineaPunteada(y)
        val arriba = y + 15.4f
        cajaConSombra(RectF(40f, arriba, 76f, arriba + 36f), 9f, lima, 1.6f, 2f)
        for (fila in 0..2) {
            for (columna in 0..2) {
                val x = 49.1f + columna * 6.48f
                val celda = arriba + 9.1f + fila * 6.48f
                caja(RectF(x, celda, x + 4.54f, celda + 4.54f), 1.2f,
                    opacidad(tinta, if (fila == 1 && columna == 1) .45f else 1f))
            }
        }
        val etiqueta = mayusculas(context.getString(R.string.compartir_generado_por))
        texto(etiqueta, 88f, arriba + 10.1f, 9.5f, secundario, monoPesada, espaciado = 1.15f, escalaX = 1.04f)
        texto(context.getString(R.string.app_name), 88f, arriba + 30.4f, 19.8f, colorTexto, marca, espaciado = -.8f)
        for ((indice, color) in listOf(lima, amarillo, coral).withIndex()) {
            val x = 337f + 16f * indice
            caja(RectF(x, arriba + 12.5f, x + 11f, arriba + 23.5f), 3f, color, linea, 1.3f)
        }
    }

    private inline fun textoPesado(grosor: Float, dibujar: () -> Unit) {
        paint.style = Paint.Style.FILL_AND_STROKE
        paint.strokeWidth = grosor
        paint.strokeJoin = Paint.Join.ROUND
        dibujar()
        paint.style = Paint.Style.FILL
    }

    private fun lineaPunteada(y: Float) {
        paint.color = opacidad(linea, .65f)
        paint.strokeWidth = 1.4f
        paint.pathEffect = guiones
        canvas.drawLine(IZQUIERDA, y + .7f, DERECHA, y + .7f, paint)
        paint.pathEffect = null
    }

    private fun cajaConSombra(rect: RectF, radio: Float, relleno: Int, borde: Float, desplazamiento: Float) {
        val detras = RectF(rect).apply { offset(desplazamiento, desplazamiento) }
        caja(detras, radio, sombra)
        caja(rect, radio, relleno, linea, borde)
    }

    private fun mayusculas(texto: String): String = texto.uppercase(context.resources.configuration.locales[0])
}
